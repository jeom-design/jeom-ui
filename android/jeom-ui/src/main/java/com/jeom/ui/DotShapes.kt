// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** 격자 위에 겹쳐 칠하는 종이. 나중에 칠한 것이 위에 옵니다. */
class DotGrid(val w: Int, val h: Int, base: Int = NONE) {
    private val cells = IntArray(w * h) { base }

    operator fun get(x: Int, y: Int) = if (x in 0 until w && y in 0 until h) cells[y * w + x] else NONE

    operator fun set(x: Int, y: Int, layer: Int) {
        if (x in 0 until w && y in 0 until h) cells[y * w + x] = layer
    }

    fun line(x0: Int, y0: Int, x1: Int, y1: Int, layer: Int) {
        val steps = max(abs(x1 - x0), abs(y1 - y0))
        for (i in 0..steps) {
            val t = if (steps == 0) 0f else i.toFloat() / steps
            this[(x0 + (x1 - x0) * t).roundToInt(), (y0 + (y1 - y0) * t).roundToInt()] = layer
        }
    }

    fun disc(cx: Float, cy: Float, radius: Float, layer: Int) {
        for (y in 0 until h) for (x in 0 until w) {
            if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= radius * radius) this[x, y] = layer
        }
    }

    /** 다른 모양의 켜진 점을 (x, y)에 얹습니다. */
    fun stamp(shape: DotShape, x: Int, y: Int, layer: Int) {
        for (dots in arrayOf(shape.dim, shape.on, shape.sky)) for (k in 0 until dots.size step 2) {
            this[dots.data[k].roundToInt() + x, dots.data[k + 1].roundToInt() + y] = layer
        }
    }

    fun toShape(): DotShape {
        val shape = DotShape(w, h)
        for (y in 0 until h) for (x in 0 until w) shape.layer(cells[y * w + x])?.add(x, y)
        return shape
    }

    companion object {
        const val NONE = -1
        const val OFF = 0
        const val CTL = 1
        const val DIM = 2
        const val ON = 3
        const val SKY = 4
    }
}

internal fun DotShape.layer(index: Int): Dots? = when (index) {
    DotGrid.OFF -> off
    DotGrid.CTL -> ctl
    DotGrid.DIM -> dim
    DotGrid.ON -> on
    DotGrid.SKY -> sky
    else -> null
}

/** 3.0에서 더한 모양 계산. DotCore와 마찬가지로 화면과 무관합니다. */
object DotShapes {
    private val TAU = (PI * 2).toFloat()
    private const val OFF = DotGrid.OFF
    private const val CTL = DotGrid.CTL
    private const val DIM = DotGrid.DIM
    private const val ON = DotGrid.ON
    private const val SKY = DotGrid.SKY

    /** 12시에서 시계 방향으로 잰 각도(0~1)의 점 */
    private fun Dots.polar(cx: Float, cy: Float, turn: Float, radius: Float) {
        add(cx + sin(turn * TAU) * radius, cy - cos(turn * TAU) * radius)
    }

    /** 글자를 가운데에 얹습니다. */
    private fun DotShape.center(text: String, cx: Float, cy: Float, out: Dots = on) {
        val t = DotCore.text(text)
        val left = (cx - (t.w - 1) / 2f).roundToInt()
        val top = (cy - (t.h - 1) / 2f).roundToInt()
        for (k in 0 until t.on.size step 2) out.add(t.on.data[k] + left, t.on.data[k + 1] + top)
    }

    // ───────── 그래프와 계기판 ─────────

    /** 흐르는 그래프. 선 아래를 흐리게 채우고 맨 끝 값이 하늘색입니다. NaN은 빈칸 */
    fun live(values: FloatArray, rows: Int, low: Float, high: Float): DotShape {
        val grid = DotGrid(values.size, rows, OFF)
        val span = if (high > low) high - low else 1f
        var previous = -1
        for (x in values.indices) {
            if (values[x].isNaN()) { previous = -1; continue }
            val y = ((1 - (values[x] - low) / span) * (rows - 1)).roundToInt().coerceIn(0, rows - 1)
            for (k in y + 1 until rows) grid[x, k] = DIM
            if (previous >= 0) for (k in min(previous, y)..max(previous, y)) grid[x, k] = ON
            grid[x, y] = if (x == values.size - 1) SKY else ON
            previous = y
        }
        return grid.toShape()
    }

    /** 방사형 그래프. 값은 0~1, 세 개 이상. mark는 강조할 꼭짓점 */
    fun radar(values: FloatArray, size: Int, mark: Int = -1): DotShape {
        val grid = DotGrid(size, size)
        val n = values.size
        if (n < 3) return grid.toShape()
        val c = (size - 1) / 2f
        fun px(i: Int, r: Float) = c + sin(TAU * i / n) * c * r
        fun py(i: Int, r: Float) = c - cos(TAU * i / n) * c * r
        // 다각형 안쪽인지: 모든 변의 같은 쪽에 있으면 안쪽(가운데에서 부챗살로 나눔)
        fun inside(x: Float, y: Float, radius: (Int) -> Float): Boolean {
            for (i in 0 until n) {
                val j = (i + 1) % n
                val ax = px(i, radius(i)) - c
                val ay = py(i, radius(i)) - c
                val bx = px(j, radius(j)) - c
                val by = py(j, radius(j)) - c
                val d = ax * by - ay * bx
                if (abs(d) < 0.0001f) continue
                val u = ((x - c) * by - (y - c) * bx) / d
                val v = (ax * (y - c) - ay * (x - c)) / d
                if (u >= -0.001f && v >= -0.001f && u + v <= 1.02f) return true
            }
            return false
        }
        fun value(i: Int) = values[i].coerceIn(0.04f, 1f)
        for (y in 0 until size) for (x in 0 until size) {
            if (inside(x.toFloat(), y.toFloat()) { value(it) }) grid[x, y] = DIM
            else if (inside(x.toFloat(), y.toFloat()) { 1f }) grid[x, y] = OFF
        }
        for (i in 0 until n) {
            val j = (i + 1) % n
            grid.line(px(i, value(i)).roundToInt(), py(i, value(i)).roundToInt(), px(j, value(j)).roundToInt(), py(j, value(j)).roundToInt(), ON)
        }
        if (mark in 0 until n) {
            val x = px(mark, value(mark)).roundToInt()
            val y = py(mark, value(mark)).roundToInt()
            grid[x, y] = SKY
            grid[x - 1, y] = SKY
            grid[x + 1, y] = SKY
            grid[x, y - 1] = SKY
            grid[x, y + 1] = SKY
        }
        return grid.toShape()
    }

    /** 속도계. 아래가 열린 호 두 줄과 가운데 숫자 */
    fun speed(value: Float, maxValue: Float, radius: Int): DotShape {
        val count = 45
        val shape = DotShape(radius * 2 + 1, (radius * 1.62f).roundToInt() + 1)
        val c = radius.toFloat()
        val fill = ((value / maxValue).coerceIn(0f, 1f) * count).roundToInt()
        for (i in 0 until count) {
            val turn = -1f / 3 + 2f / 3 * i / (count - 1)
            val out = if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.off
            out.polar(c, c, turn, c)
            out.polar(c, c, turn, c - 1.3f)
            if (i % 11 == 0) shape.ctl.polar(c, c, turn, c - 3.4f)
        }
        shape.center(value.roundToInt().toString(), c, c + 1)
        return shape
    }

    private val winds = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

    /** 방위 이름. 0 = 북 */
    fun wind(heading: Float) = winds[Math.floorMod((heading / 45f).roundToInt(), 8)]

    /** 나침반. 눈금판이 돌고, 북쪽이 하늘색입니다. */
    fun compass(heading: Float, radius: Int): DotShape {
        val shape = DotShape(radius * 2 + 1, radius * 2 + 4)
        val c = radius.toFloat()
        val cy = c + 3
        // 지금 향한 쪽을 가리키는 고정 표시
        shape.on.add(c - 1, 0f)
        shape.on.add(c, 0f)
        shape.on.add(c + 1, 0f)
        shape.on.add(c, 1f)
        for (i in 0 until 48) {
            val turn = i / 48f - heading / 360f
            val out = if (i == 0) shape.sky else if (i % 12 == 0) shape.on else if (i % 6 == 0) shape.ctl else shape.off
            out.polar(c, cy, turn, c)
            if (i % 12 == 0) {
                out.polar(c, cy, turn, c - 1.3f)
                out.polar(c, cy, turn, c - 2.6f)
            }
        }
        for (side in intArrayOf(-1, 1)) shape.sky.polar(c, cy, side / 48f - heading / 360f, c)
        shape.center(wind(heading), c, cy)
        return shape
    }

    /** 심전도 한 박자의 높이(-1~1). t는 0~1 */
    private fun beat(t: Float): Float = when {
        t < 0.12f -> 0f
        t < 0.24f -> 0.16f * sin((t - 0.12f) / 0.12f * TAU / 2)
        t < 0.32f -> 0f
        t < 0.36f -> -0.18f
        t < 0.42f -> 1f
        t < 0.48f -> -0.42f
        t < 0.58f -> 0f
        t < 0.78f -> 0.3f * sin((t - 0.58f) / 0.2f * TAU / 2)
        else -> 0f
    }

    /** 심박 화면. head까지 새로 그리고, 그 앞은 지난 박자가 흐리게 남습니다. */
    fun pulse(head: Int, cols: Int, rows: Int, beatCols: Int): DotShape {
        val grid = DotGrid(cols, rows, OFF)
        val at = Math.floorMod(head, cols)
        fun y(column: Int) = ((0.68f - beat(Math.floorMod(column, beatCols) / beatCols.toFloat()) * 0.62f) * (rows - 1)).roundToInt().coerceIn(0, rows - 1)
        for (x in 0 until cols) {
            if (x > at && x <= at + 3) continue
            val lap = if (x <= at) head - at else head - at - cols
            val now = y(lap + x)
            val before = y(lap + x - 1)
            val layer = if (x <= at) ON else DIM
            val from = if (before < now) before + 1 else if (before > now) before - 1 else now
            for (k in min(from, now)..max(from, now)) grid[x, k] = layer
        }
        grid[at, y(head)] = SKY
        return grid.toShape()
    }

    /** 한 해 기록. 한 열이 한 주, 위가 일요일. levels는 0~3, first는 첫날의 요일(0 = 일) */
    fun year(levels: IntArray, first: Int, mark: Int = -1): DotShape {
        val shape = DotShape((levels.size + first + 6) / 7, 7)
        for (i in levels.indices) {
            val slot = i + first
            val out = if (i == mark) shape.sky else if (levels[i] >= 3) shape.on else if (levels[i] == 2) shape.ctl else if (levels[i] == 1) shape.dim else shape.off
            out.add(slot / 7, slot % 7)
        }
        return shape
    }

    /** 비율 원그래프. 큰 조각부터 흰색, 회색, 흐린 하늘색, 꺼진 색이고 고른 조각은 하늘색입니다. */
    fun donut(values: FloatArray, picked: Int, radius: Int): DotShape {
        val shape = DotShape(radius * 2 + 1, radius * 2 + 1)
        val total = values.sum()
        if (total <= 0f) return shape
        val count = (radius * 4.6f).roundToInt()
        val c = radius.toFloat()
        val order = values.indices.sortedByDescending { values[it] }
        var start = 0f
        for (i in values.indices) {
            val from = (start / total * count).roundToInt()
            start += values[i]
            val to = (start / total * count).roundToInt()
            val rank = order.indexOf(i)
            val out = if (i == picked) shape.sky else if (rank == 0) shape.on else if (rank == 1) shape.ctl else if (rank == 2) shape.dim else shape.off
            // 조각 사이는 한 칸 비웁니다
            for (k in from until (if (to - from > 1 && values.size > 1) to - 1 else to)) for (ring in 0 until 3) {
                out.polar(c, c, (k + 0.5f) / count, c - ring * 1.25f)
            }
        }
        return shape
    }

    /** 배터리. 25×11, frame은 충전 중 움직임(없으면 -1) */
    fun battery(fraction: Float, frame: Int = -1): DotShape {
        val grid = DotGrid(26, 11)
        for (x in 0 until 24) for (y in 0 until 11) {
            val edgeX = x == 0 || x == 23
            val edgeY = y == 0 || y == 10
            if (edgeX != edgeY) grid[x, y] = CTL
        }
        for (y in 4..6) grid[25, y] = CTL
        val fill = (fraction.coerceIn(0f, 1f) * 20).roundToInt()
        val lit = if (fraction > 0f) max(1, fill) else 0
        for (x in 0 until 20) for (y in 2..8) {
            val charging = frame >= 0 && x >= lit && x < lit + frame
            grid[x + 2, y] = if (x < lit - 1) ON else if (x == lit - 1) SKY else if (charging) DIM else OFF
        }
        return grid.toShape()
    }

    /** 수평계. x, y는 -1~1, 가운데면 하늘색 */
    fun level(x: Float, y: Float, radius: Int): DotShape {
        val size = radius * 2 + 1
        val grid = DotGrid(size, size)
        val c = radius.toFloat()
        grid.disc(c, c, c + 0.3f, OFF)
        for (i in 0 until 16) grid[(c + sin(TAU * i / 16) * 4f).roundToInt(), (c - cos(TAU * i / 16) * 4f).roundToInt()] = CTL
        val length = sqrt(x * x + y * y)
        val shrink = if (length > 1f) 1f / length else 1f
        val reach = c - 2.3f
        val flat = length < 0.06f
        grid.disc((c + x * shrink * reach).roundToInt().toFloat(), (c + y * shrink * reach).roundToInt().toFloat(), 2.3f, if (flat) SKY else ON)
        return grid.toShape()
    }

    /**
     * 달 모양. phase 0 = 그믐, 0.25 = 상현, 0.5 = 보름, 0.75 = 하현.
     * 밝은 배경(onDark = false)에서는 그늘진 쪽을 진하게 그립니다. 그래야 보름달이 검게 보이지 않습니다.
     */
    fun moon(phase: Float, radius: Int, onDark: Boolean = true): DotShape {
        val size = radius * 2 + 1
        val shape = DotShape(size, size)
        val c = radius.toFloat()
        val k = cos(phase * TAU)
        for (y in 0 until size) for (x in 0 until size) {
            val dx = x - c
            val dy = y - c
            if (dx * dx + dy * dy > (c + 0.35f) * (c + 0.35f)) continue
            val half = sqrt(max(0f, (c + 0.35f) * (c + 0.35f) - dy * dy))
            val lit = if (phase < 0.5f) dx > k * half else dx < -k * half
            (if (lit == onDark) shape.on else shape.off).add(x, y)
        }
        return shape
    }

    /** 바늘 시계. 둘레의 하늘색 점이 초입니다(-1이면 없음). */
    fun clock(hour: Int, minute: Int, second: Int, radius: Int): DotShape {
        val shape = DotShape(radius * 2 + 1, radius * 2 + 1)
        val c = radius.toFloat()
        for (i in 0 until 60) {
            val out = if (i == second) shape.sky else if (i % 5 == 0) shape.ctl else shape.off
            out.polar(c, c, i / 60f, c)
        }
        hand(shape.on, c, (hour % 12 + minute / 60f) / 12f, c * 0.5f)
        hand(shape.on, c, minute / 60f, c * 0.78f)
        return shape
    }

    /** 가운데에서 뻗는 점 한 줄 */
    private fun hand(out: Dots, c: Float, turn: Float, length: Float) {
        for (i in 0..length.roundToInt()) out.polar(c, c, turn, i.toFloat())
    }

    // ───────── 입력 ─────────

    private const val DIAL_COUNT = 41

    /** 돌리는 다이얼. 아래 90도가 비어 있습니다. */
    fun dial(fraction: Float, radius: Int): DotShape {
        val shape = DotShape(radius * 2 + 1, (radius * 1.75f).roundToInt() + 1)
        val c = radius.toFloat()
        val at = (fraction.coerceIn(0f, 1f) * (DIAL_COUNT - 1)).roundToInt()
        for (i in 0 until DIAL_COUNT) {
            (if (i <= at) shape.on else shape.ctl).polar(c, c, dialTurn(i.toFloat() / (DIAL_COUNT - 1)), c)
        }
        val body = c - 3
        for (y in 0 until shape.h) for (x in 0 until shape.w) {
            val d = sqrt((x - c) * (x - c) + (y - c) * (y - c))
            if (d <= body + 0.2f) shape.off.add(x, y)
        }
        val turn = dialTurn(fraction.coerceIn(0f, 1f))
        for (i in 0 until 3) shape.sky.polar(c, c, turn, body - 0.4f - i * 1.05f)
        return shape
    }

    /** 다이얼 값(0~1)이 가리키는 각도 */
    fun dialTurn(fraction: Float) = -0.375f + fraction * 0.75f

    /** 휠. position은 고른 항목(움직이는 중에는 소수) */
    fun wheel(items: List<String>, position: Float, cols: Int): DotShape {
        val tall = items.maxOfOrNull { DotCore.text(it).h } ?: 7
        val row = tall + 4
        val grid = DotGrid(cols, row * 3 - 2)
        for (i in items.indices) {
            val away = i - position
            if (abs(away) > 2f) continue
            val shape = DotCore.text(items[i])
            val y = (row * (1 + away)).roundToInt() + 1 + (tall - shape.h) / 2
            grid.stamp(shape, (cols - shape.w) / 2, y, if (abs(away) < 0.5f) ON else CTL)
        }
        for (side in intArrayOf(0, cols - 1)) for (y in 0 until tall step 2) grid[side, row + 1 + y] = SKY
        return grid.toShape()
    }

    /** 휠 한 칸의 높이(점 수) */
    fun wheelRow(items: List<String>) = (items.maxOfOrNull { DotCore.text(it).h } ?: 7) + 4

    /** 밀어서 확인. 손잡이는 11×11, frame은 화살표가 흐르는 움직임 */
    fun slide(fraction: Float, cols: Int, frame: Int, done: Boolean): DotShape {
        val grid = DotGrid(cols, 11)
        val left = (fraction.coerceIn(0f, 1f) * (cols - 11)).roundToInt()
        // 손잡이 앞의 꺾쇠
        for (n in 0 until (cols - 11) / 5) {
            val x = 13 + n * 5
            if (x < left + 13 || x + 2 >= cols) continue
            val layer = if (n % 5 == Math.floorMod(frame, 5)) ON else CTL
            grid[x, 3] = layer
            grid[x + 1, 4] = layer
            grid[x + 2, 5] = layer
            grid[x + 1, 6] = layer
            grid[x, 7] = layer
        }
        for (x in 0 until left) grid[x, 5] = DIM
        grid.disc(left + 5f, 5f, 5.4f, if (done) SKY else ON)
        // 손잡이의 그림은 비워서 만듭니다
        val icon = DotCore.icon(if (done) "check" else "arrow").on
        for (k in 0 until icon.size step 2) grid[left + 1 + icon.data[k].toInt(), 1 + icon.data[k + 1].toInt()] = DotGrid.NONE
        return grid.toShape()
    }

    /** 패턴 잠금 3×3. path는 0~8, 손가락 위치는 점 좌표(없으면 -1) */
    fun pattern(path: List<Int>, fingerX: Float = -1f, fingerY: Float = -1f): DotShape {
        val grid = DotGrid(23, 23)
        fun x(i: Int) = 3 + i % 3 * 8
        fun y(i: Int) = 3 + i / 3 * 8
        for (k in 1 until path.size) grid.line(x(path[k - 1]), y(path[k - 1]), x(path[k]), y(path[k]), DIM)
        if (path.isNotEmpty() && fingerX >= 0f) grid.line(x(path.last()), y(path.last()), fingerX.roundToInt(), fingerY.roundToInt(), DIM)
        for (i in 0 until 9) {
            val lit = i in path
            grid.disc(x(i).toFloat(), y(i).toFloat(), if (lit) 2.3f else 1f, if (!lit) CTL else if (i == path.last()) SKY else ON)
        }
        return grid.toShape()
    }

    /** 조이스틱. x, y는 -1~1 */
    fun joystick(x: Float, y: Float, radius: Int, held: Boolean): DotShape {
        val size = radius * 2 + 1
        val c = radius.toFloat()
        val grid = DotGrid(size, size)
        grid.disc(c, c, c - 1.6f, OFF)
        val kx = (c + x * (c - 4)).roundToInt()
        val ky = (c + y * (c - 4)).roundToInt()
        grid.disc(kx.toFloat(), ky.toFloat(), 4.3f, ON)
        if (held) grid.disc(kx.toFloat(), ky.toFloat(), 1f, SKY)
        val shape = grid.toShape()
        val count = radius * 5
        for (i in 0 until count) shape.ctl.polar(c, c, i.toFloat() / count, c)
        return shape
    }

    /** 이퀄라이저. 값은 -1~1, 고른 대역의 손잡이가 하늘색 */
    fun equalizer(values: FloatArray, rows: Int, picked: Int): DotShape {
        val grid = DotGrid(max(0, values.size * 6 - 3), rows)
        val middle = (rows - 1) / 2
        for (i in values.indices) {
            val x = i * 6 + 1
            val y = ((1 - values[i].coerceIn(-1f, 1f)) / 2 * (rows - 1)).roundToInt()
            for (k in 0 until rows) grid[x, k] = CTL
            for (k in min(y, middle)..max(y, middle)) grid[x, k] = ON
            for (k in -1..1) grid[x + k, y] = if (i == picked) SKY else ON
        }
        return grid.toShape()
    }

    /** 길게 누르기. 둘레가 차오르고 가운데에 아이콘 */
    fun hold(fraction: Float, icon: String, radius: Int): DotShape {
        val count = radius * 4
        val shape = DotShape(radius * 2 + 1, radius * 2 + 1)
        val c = radius.toFloat()
        val fill = (fraction.coerceIn(0f, 1f) * count).roundToInt()
        for (i in 0 until count) {
            (if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.ctl).polar(c, c, i.toFloat() / count, c)
        }
        val dots = DotCore.icon(icon).on
        for (k in 0 until dots.size step 2) shape.on.add(dots.data[k] + radius - 4, dots.data[k + 1] + radius - 4)
        return shape
    }

    /** 점 그리기 판. cells는 줄 순서 */
    fun editor(cells: BooleanArray, cols: Int): DotShape {
        val shape = DotShape(cols, cells.size / cols)
        for (i in cells.indices) (if (cells[i]) shape.on else shape.ctl).add(i % cols, i / cols)
        return shape
    }

    // ───────── 움직임과 화면 부품 ─────────

    /** 둘레가 줄어드는 남은 시간 */
    fun countdown(fraction: Float, text: String, radius: Int): DotShape {
        val shape = DotCore.ring(fraction, 1f, radius * 4, radius)
        shape.center(text, radius.toFloat(), radius.toFloat())
        return shape
    }

    /** 음성 상태의 막대. 값은 0~1, layer는 막대 색 */
    private fun mirror(values: FloatArray, rows: Int, layer: (Int) -> Int): DotShape {
        val grid = DotGrid(values.size * 2 - 1, rows)
        val middle = (rows - 1) / 2
        for (i in values.indices) {
            val reach = (values[i].coerceIn(0f, 1f) * middle).roundToInt()
            for (k in -reach..reach) grid[i * 2, middle + k] = layer(i)
        }
        return grid.toShape()
    }

    /** 가만히: 흐린 점 한 줄 */
    fun voiceIdle(cols: Int, rows: Int) = mirror(FloatArray(cols), rows) { CTL }

    fun voice(values: FloatArray, rows: Int, speaking: Boolean) = mirror(values, rows) { if (speaking) SKY else ON }

    /** 생각 중: 물결 하나가 지나갑니다. */
    fun voiceThinking(cols: Int, rows: Int, frame: Int): DotShape {
        val span = cols + 6
        val at = Math.floorMod(frame, span) - 3
        val values = FloatArray(cols) { max(0f, 0.55f - abs(it - at) * 0.18f) }
        return mirror(values, rows) { if (it == at) SKY else if (abs(it - at) <= 3) ON else CTL }
    }

    /** 페이지 표시. position은 소수도 됩니다. */
    fun pager(count: Int, position: Float): DotShape {
        val shape = DotShape(max(0, count * 3 - 1) + 2, 1)
        val at = position.coerceIn(0f, max(0, count - 1).toFloat())
        val left = (at * 3).roundToInt()
        for (x in left until left + 3) shape.sky.add(x, 0)
        for (i in 0 until count) {
            val x = if (i <= at) i * 3 else i * 3 + 2
            if (x < left || x > left + 2) shape.ctl.add(x, 0)
        }
        return shape
    }

    /** 자리 표시. 비스듬한 빛이 지나갑니다. 줄마다 길이를 다르게 둘 수 있습니다. */
    fun skeleton(cols: Int, rows: Int, frame: Int): DotShape {
        val shape = DotShape(cols, max(1, rows * 3 - 1))
        val at = Math.floorMod(frame, cols + shape.h + 8) - 4
        for (r in 0 until rows) {
            val length = if (rows > 1 && r == rows - 1) cols * 3 / 5 else cols
            for (y in r * 3..r * 3 + 1) for (x in 0 until length) {
                (if (abs(x + y - at) <= 2) shape.dim else shape.off).add(x, y)
            }
        }
        return shape
    }

    /** 당겨서 새로고침. 가운데부터 소용돌이로 찹니다. */
    fun pull(fraction: Float): DotShape {
        val shape = DotShape(5, 5)
        val lit = (fraction.coerceIn(0f, 1f) * 25).roundToInt()
        for (i in spiral.indices) (if (i < lit) (if (i == 0) shape.sky else shape.on) else shape.ctl).add(spiral[i] % 5, spiral[i] / 5)
        return shape
    }

    private val spiral = intArrayOf(12, 13, 18, 17, 16, 11, 6, 7, 8, 9, 14, 19, 24, 23, 22, 21, 20, 15, 10, 5, 0, 1, 2, 3, 4)

    /** 화면 전환에서 칸이 켜지는 차례(0~1). style 0 흩어짐, 1 쓸어내림, 2 가운데에서 퍼짐 */
    fun cover(style: Int, x: Int, y: Int, cols: Int, rows: Int): Float {
        var h = x * 374761393 + y * 668265263
        h = (h xor (h ushr 13)) * 1274126177
        val noise = ((h xor (h ushr 16)) and 0xFFFF) / 65535f
        return when (style) {
            1 -> (y + noise * 6) / (rows + 6f)
            2 -> {
                val dx = (x - (cols - 1) / 2f)
                val dy = (y - (rows - 1) / 2f)
                val far = sqrt((cols * cols + rows * rows).toFloat()) / 2
                (sqrt(dx * dx + dy * dy) + noise * 3) / (far + 3)
            }
            else -> noise
        }
    }

    /** 이번 달의 지난 날. 위젯용, 한 줄 7칸 */
    fun month(days: Int, first: Int, today: Int): DotShape {
        val shape = DotShape(7, (days + first + 6) / 7)
        for (day in 1..days) {
            val slot = day - 1 + first
            (if (day == today) shape.sky else if (day < today) shape.on else shape.off).add(slot % 7, slot / 7)
        }
        return shape
    }

    // ───────── 더한 그래프 ─────────

    /** 한 줄 비율. 가장 큰 조각이 흰색, 고른 조각이 하늘색 */
    fun stack(values: FloatArray, picked: Int, cols: Int, rows: Int): DotShape {
        val grid = DotGrid(cols, rows)
        val total = values.sum()
        if (total <= 0f) return grid.toShape()
        val order = values.indices.sortedByDescending { values[it] }
        var start = 0f
        for (i in values.indices) {
            val from = (start / total * cols).roundToInt()
            start += values[i]
            val to = (start / total * cols).roundToInt()
            val rank = order.indexOf(i)
            val layer = if (i == picked) SKY else if (rank == 0) ON else if (rank == 1) CTL else if (rank == 2) DIM else OFF
            for (x in from until (if (to - from > 1 && i < values.size - 1) to - 1 else to)) for (y in 0 until rows) grid[x, y] = layer
        }
        return grid.toShape()
    }

    /** 0을 기준으로 위아래로 뻗는 막대. 아래쪽은 흐립니다. */
    fun delta(values: FloatArray, half: Int, mark: Int): DotShape {
        val grid = DotGrid(max(0, values.size * 3 - 1), half * 2 + 1)
        val top = max(0.0001f, values.maxOfOrNull { abs(it) } ?: 1f)
        for (x in 0 until grid.w) grid[x, half] = CTL
        for (i in values.indices) {
            var reach = (abs(values[i]) / top * half).roundToInt()
            if (values[i] != 0f && reach == 0) reach = 1
            val up = values[i] >= 0
            for (k in 1..half) for (c in 0..1) {
                grid[i * 3 + c, if (up) half - k else half + k] = if (k > reach) OFF else if (i == mark) SKY else if (up) ON else DIM
                grid[i * 3 + c, if (up) half + k else half - k] = OFF
            }
        }
        return grid.toShape()
    }

    /** 잠 단계. 0 깸, 1 렘, 2 얕은 잠, 3 깊은 잠. 깊은 잠이 하늘색 */
    fun sleep(stages: IntArray): DotShape {
        val grid = DotGrid(stages.size, 15)
        for (row in 0..3) for (y in 0..2) for (x in stages.indices) grid[x, row * 4 + y] = OFF
        for (x in stages.indices) {
            val at = stages[x].coerceIn(0, 3)
            val before = stages[max(0, x - 1)].coerceIn(0, 3)
            if (before != at) for (y in min(before, at) * 4 + 1..max(before, at) * 4 + 1) grid[x, y] = DIM
            for (y in 0..2) grid[x, at * 4 + y] = if (at == 3) SKY else ON
        }
        return grid.toShape()
    }

    /** 최저부터 최고까지. 한 줄에 하나 */
    fun spans(lows: FloatArray, highs: FloatArray, cols: Int, mark: Int): DotShape {
        val count = min(lows.size, highs.size)
        val grid = DotGrid(cols, max(0, count * 5 - 3))
        if (count == 0) return grid.toShape()
        val low = lows.min()
        val span = max(0.0001f, highs.max() - low)
        for (i in 0 until count) {
            val from = ((lows[i] - low) / span * (cols - 1)).roundToInt()
            val to = ((highs[i] - low) / span * (cols - 1)).roundToInt()
            for (x in 0 until cols) for (y in 0..1) grid[x, i * 5 + y] = if (x !in from..to) OFF else if (i == mark) SKY else ON
        }
        return grid.toShape()
    }

    /** 재생 중 표시. 막대 네 개가 제각각 움직입니다. */
    fun playing(frame: Int): DotShape {
        val grid = DotGrid(7, 7)
        for (i in 0 until 4) {
            val high = 2 + ((sin(frame * (0.55f + i * 0.17f) + i * 1.9f) + 1) * 2.5f).roundToInt()
            for (y in 0 until high) grid[i * 2, 6 - y] = ON
        }
        return grid.toShape()
    }

    /** 표정. 23×13. mood는 DotFaceView.Mood의 순서, step은 움직임 */
    fun face(mood: Int, blink: Boolean, step: Int): DotShape {
        val grid = DotGrid(23, 13)
        val eyes = intArrayOf(5, 15)
        fun eye(dx: Int, y: Int, h: Int) {
            for (left in eyes) for (x in 0..2) for (k in 0 until h) {
                val corner = h > 2 && x != 1 && (k == 0 || k == h - 1)
                if (!corner) grid[left + dx + x, y + k] = ON
            }
        }
        fun mouth(vararg points: Int) { for (k in points.indices step 2) grid[points[k], points[k + 1]] = ON }
        when (mood) {
            1 -> { // 기쁨
                for (left in eyes) { grid[left - 1, 4] = ON; grid[left, 3] = ON; grid[left + 1, 2] = ON; grid[left + 2, 3] = ON; grid[left + 3, 4] = ON }
                mouth(8, 8, 9, 9, 10, 10, 11, 10, 12, 10, 13, 9, 14, 8)
                for (x in intArrayOf(2, 3, 19, 20)) grid[x, 7] = SKY
            }
            2 -> { // 놀람
                eye(0, 1, 6)
                mouth(10, 9, 11, 8, 12, 9, 10, 10, 11, 11, 12, 10)
            }
            3 -> { // 슬픔
                if (blink) eye(0, 5, 1) else eye(0, 3, 4)
                mouth(8, 11, 9, 10, 10, 9, 11, 9, 12, 9, 13, 10, 14, 11)
                grid[16, 8 + step % 4] = SKY
            }
            4 -> { // 졸림
                eye(0, 5, 1)
                mouth(10, 10, 11, 10, 12, 10)
                val z = step / 4 % 3
                if (z > 0) { for (x in 18..20) { grid[x, 0] = SKY; grid[x, 2] = SKY }; grid[19, 1] = SKY }
                if (z > 1) { grid[21, 4] = SKY; grid[22, 4] = SKY }
            }
            5 -> { // 생각
                if (blink) eye(1, 3, 1) else eye(1, 1, 4)
                mouth(12, 10, 13, 10)
                for (i in 0 until 3) grid[2 + i * 2, 10] = if (i == step / 3 % 3) SKY else CTL
            }
            6 -> { // 좋아함
                for (left in eyes) {
                    for (x in intArrayOf(-1, 0, 2, 3)) grid[left + x, 2] = SKY
                    for (x in -1..3) grid[left + x, 3] = SKY
                    for (x in 0..2) grid[left + x, 4] = SKY
                    grid[left + 1, 5] = SKY
                }
                mouth(9, 9, 10, 10, 11, 10, 12, 10, 13, 9)
            }
            else -> {
                if (blink) eye(0, 4, 1) else eye(0, 2, 5)
                mouth(9, 10, 10, 10, 11, 10, 12, 10, 13, 10)
            }
        }
        return grid.toShape()
    }
}
