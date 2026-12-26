// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** 점 좌표 목록. 간격 1을 기준으로 x, y를 번갈아 담습니다. */
class Dots {
    var data = FloatArray(64); private set
    var size = 0; private set

    fun add(x: Float, y: Float) {
        if (size + 2 > data.size) data = data.copyOf(data.size * 2)
        data[size++] = x
        data[size++] = y
    }

    fun add(x: Int, y: Int) = add(x.toFloat(), y.toFloat())
}

/** 한 번에 그릴 모양. 웹의 jeom.js와 같은 다섯 가지 상태를 씁니다. */
class DotShape(val w: Int, val h: Int) {
    /** 빈 자리(배경) */
    val off = Dots()

    /** 꺼진 조작 요소. 배경과 3:1 이상 차이 나는 색으로 그립니다. */
    val ctl = Dots()
    val dim = Dots()
    val on = Dots()
    val sky = Dots()
}

/** 글꼴, 아이콘, 그래프 모양 계산. 화면과 무관합니다. */
object DotCore {
    /** 점 지름 / 간격 */
    const val RATIO = 0.72f

    /** 7×11 한글 비트맵(한 글자 10바이트, 가~힣 순서). 뷰가 처음 만들어질 때 채워집니다. */
    @Volatile internal var hangul: ByteArray? = null

    // 5×7. 행 하나 = 32진수 한 자리(5비트)
    private val font = mapOf(
        '0' to "ehjlphe", '1' to "4c4444e", '2' to "eh1248v", '3' to "v2421he", '4' to "26aiv22",
        '5' to "vgu11he", '6' to "68guhhe", '7' to "v124888", '8' to "ehhehhe", '9' to "ehhf12c",
        'A' to "ehhhvhh", 'B' to "uhhuhhu", 'C' to "ehggghe", 'D' to "sihhhis", 'E' to "vgguggv",
        'F' to "vgguggg", 'G' to "ehgnhhf", 'H' to "hhhvhhh", 'I' to "e44444e", 'J' to "72222ic",
        'K' to "hikokih", 'L' to "ggggggv", 'M' to "hrllhhh", 'N' to "hhpljhh", 'O' to "ehhhhhe",
        'P' to "uhhuggg", 'Q' to "ehhhlid", 'R' to "uhhukih", 'S' to "fgge11u", 'T' to "v444444",
        'U' to "hhhhhhe", 'V' to "hhhhha4", 'W' to "hhhllla", 'X' to "hha4ahh", 'Y' to "hhha444",
        'Z' to "v1248gv", '%' to "op248j3", '+' to "044v440", '/' to "01248g0", '?' to "eh12404",
    )
    private val narrow = mapOf(
        ' ' to (3 to "0000000"), ':' to (1 to "0010100"), '.' to (1 to "0000001"),
        ',' to (2 to "0000012"), '-' to (3 to "0007000"), '°' to (3 to "7570000"),
        '!' to (1 to "1111101"), '\'' to (1 to "1100000"), '·' to (1 to "0001000"),
    )

    /** 9×9 아이콘 이름 → 16진수 27자리 */
    val icons: Map<String, String> = mapOf(
        "home" to "0100280440821010820920920fe",
        "search" to "070088104104104088074002001",
        "bell" to "01007c0820820820821ff000038",
        "heart" to "0000c61ef1ff1ff0fe07c038010",
        "play" to "0800e00f80fe0ff0fe0f80e0080",
        "pause" to "0000ee0ee0ee0ee0ee0ee0ee000",
        "plus" to "0000100100100fe010010010000",
        "minus" to "0000000000000fe000000000000",
        "check" to "000001002104088050020000000",
        "close" to "000082044028010028044082000",
        "arrow" to "0100080040021ff002004008010",
        "sun" to "01008203807c17d07c038082010",
        "rain" to "0380440821010fe000092000048",
        "moon" to "0380600c00c00c00e107e03c000",
        "music" to "03f0210210210210e71ef0c6000",
        "wifi" to "00007c082139044000010000000",
        "battery" to "0001fe10217b17b17b1021fe000",
        "user" to "03804404403800007c082101101",
        "settings" to "00006019f06000000c1f300c000",
        "alert" to "0100280280440540920821111ff",
        "camera" to "0000701ff1391451451391ff000",
        "mic" to "0380380380380ba08207c01007c",
        "chart" to "0000060060360361b61b61b6000",
        "star" to "0100100381ff0fe07c07c0c6082",
        "calendar" to "0821ff1011ff1011551011511ff",
        "mail" to "0001ff1831451291111011ff000",
        "lock" to "07c0820821ff1011111111011ff",
        "trash" to "0381ff0000fe0aa0aa0aa0aa0fe",
        "download" to "0100100100920540380100001ff",
        "share" to "0060060180c00c0018006006000",
        "pin" to "07c082092082044044028010000",
        "eye" to "00000007c08211108207c000000",
        "folder" to "0000f010f1011011011011ff000",
        "phone" to "07c04404404404404404405407c",
        "refresh" to "07d0831071001010011c118217c",
        "up" to "010038054092111010010010010",
        "menu" to "0001ff0000001ff0000001ff000",
        "more" to "0000000000db0db000000000000",
        "down" to "000000101082044028010000000",
        "back" to "008010020040080040020010008",
        "forward" to "020010008004002004008010020",
        "next" to "0820c20e20f20fa0f20e20c2082",
        "prev" to "08208608e09e0be09e08e086082",
        "cloud" to "0000380460c11011010fe000000",
        "snow" to "0100540380921ff092038054010",
        "storm" to "0380460810ff00001803c018010",
        "wind" to "0000180041f80001fe001006000",
        "umbrella" to "01007c0fe1ff010010010050020",
        "drop" to "010010028044082082082044038",
        "temp" to "03802802803803807c0fe0fe07c",
        "fire" to "0100180380bc0de0fe0c6044038",
        "stop" to "0000fe0fe0fe0fe0fe0fe0fe000",
        "record" to "07c08213917d17d17d13908207c",
        "volume" to "0200641e21e91e91e91e2064020",
        "mute" to "0200601e01ea1e41ea1e0060020",
        "image" to "1ff10114110510b1511a11011ff",
        "video" to "0001fc1051071071071051fc000",
        "headphone" to "07c0821011011831c71c7183000",
        "shuffle" to "00000218704a03004a187002000",
        "repeat" to "0040fe1041011011010410fe040",
        "chat" to "0001ff1011551011ff060040000",
        "call" to "1801c01c00c00c006603f01f006",
        "send" to "1801601181061ff106118160180",
        "link" to "0000000ee1011391010ee000000",
        "users" to "0c61291290c60000ee111111000",
        "smile" to "07c08212912910114513908207c",
        "laptop" to "0000fe0820820820820fe0001ff",
        "monitor" to "1ff1011011011011ff01001007c",
        "watch" to "03803807c09209a08207c038038",
        "bluetooth" to "000044082129155129082044000",
        "cpu" to "0540fe1830ba1bb0ba1830fe054",
        "plug" to "0440440fe082082044038010010",
        "bulb" to "07c082082082044028038000038",
        "key" to "0000000e011011f1120e2000000",
        "speaker" to "0fe0920820ba0c60d60c60ba0fe",
        "printer" to "07c0441ff1011051ff04404407c",
        "game" to "0000fe1211751211390c6000000",
        "keyboard" to "0000001ff1551011551391ff000",
        "car" to "00007c0820821ff1451ff0c6000",
        "bus" to "0fe1011ff1111111ff1451ff0c6",
        "train" to "07c0fe0920920fe0c60fe044082",
        "plane" to "01001003807c1ff010010038044",
        "flag" to "0fe0fc0f80fc0fe080080080080",
        "compass" to "07c08210511913913114108207c",
        "building" to "0fe0820aa0820aa0820920921ff",
        "store" to "0fe1ff1550aa0820ba0aa0aa0fe",
        "cart" to "1800ff08108104207e000066066",
        "bag" to "0380441ff1451011011011011ff",
        "card" to "0001ff1011ff1ff1011611ff000",
        "gift" to "0c60aa1ff1111ff0920920920fe",
        "coffee" to "0480480001fc107105107088070",
        "food" to "1531551551f5047041041041041",
        "pill" to "0000000fe1f11f11f10fe000000",
        "dumbbell" to "0000000821831ff183082000000",
        "bed" to "00010010016017f1ff101101000",
        "book" to "0001c71291111111111d7038000",
        "tree" to "01003807c03807c0fe1ff010010",
        "leaf" to "0070190210490520620440b8100",
        "cat" to "10118317d10114510111108207c",
        "clock" to "07c09211111111d10110108207c",
        "alarm" to "18317d08211111111910108217d",
        "timer" to "1ff0820fe07c0380540ba0fe1ff",
        "edit" to "00200700e0140280500a00c0100",
        "copy" to "07f0411fd1051051051071041fc",
        "save" to "1fe14917910117d1451451451ff",
        "filter" to "1ff101082044028028028030020",
        "upload" to "0100380540920100100100001ff",
        "undo" to "0400801fc08204100100100207c",
        "open" to "1ef1031051091101011011011ff",
        "expand" to "1c71011010000000001011011c7",
        "collapse" to "0440441c70000000001c7044044",
        "scan" to "1c71011010001ff0001011011c7",
        "arrow-left" to "0100200400801ff080040020010",
        "arrow-down" to "010010010010111092054038010",
        "eye-off" to "10008007c0a211108a07c002001",
        "unlock" to "07c0800801ff1011111111011ff",
        "info" to "07c09210113111111113908207c",
        "help" to "07c08213110911110111108207c",
        "code" to "000000044092111092044000000",
        "terminal" to "1ff10114112111112114d1011ff",
        "file" to "0f808c08a08e0820ba0820ba0fe",
        "qr" to "1d71451d70001550281c51521cb",
        "grid" to "1ef1291291ef0001ef1291291ef",
        "list" to "0001bf0000001bf0000001bf000",
        "bookmark" to "0fe0820820820820820920aa0c6",
        "tag" to "1f0108144102101082044028010",
        "trophy" to "0fe1c71451c704403801001007c",
        "globe" to "07c0921291ff1291ff12909207c",
        "zap" to "01c0380700fe01c038070060040",
        "shield" to "1ff101105109151121082044038",
        "like" to "0180140241e71411411411421fe",
        "ai" to "0100fe10114510117d1010fe000",
        "sparkle" to "0200220770fa1fc0f8070020020",
        "up-small" to "000000010028044082101000000",
    )

    private fun isHangul(c: Char) = c in '\uAC00'..'\uD7A3'

    /** 배치된 글자. dots는 x, y, 글자번호를 차례로 담습니다. */
    private class Laid(val w: Int, val h: Int, val dots: IntArray)

    private fun lay(text: String): Laid {
        val bitmap = hangul
        val tall = bitmap != null && text.any { isHangul(it) }
        val dy = if (tall) 2 else 0
        val out = ArrayList<Int>()
        var x = 0
        text.forEachIndexed { index, c ->
            if (bitmap != null && isHangul(c)) {
                val base = (c.code - 0xAC00) * 10
                for (b in 0 until 77) {
                    if ((bitmap[base + (b shr 3)].toInt() shr (7 - (b and 7))) and 1 == 1) {
                        out.add(x + b % 7); out.add(b / 7); out.add(index)
                    }
                }
                x += 8
            } else {
                val (w, rows) = narrow[c] ?: (5 to (font[c.uppercaseChar()] ?: font.getValue('?')))
                for (r in 0 until 7) {
                    val bits = Character.digit(rows[r], 32)
                    for (k in 0 until w) if ((bits shr (w - 1 - k)) and 1 == 1) {
                        out.add(x + k); out.add(r + dy); out.add(index)
                    }
                }
                x += w + 1
            }
        }
        return Laid(max(0, x - 1), if (tall) 11 else 7, out.toIntArray())
    }

    /**
     * 글자열을 점으로 바꿉니다.
     * @param mark 하늘색으로 칠할 글자 범위
     * @param grid 꺼진 점까지 담을지
     */
    fun text(text: String, mark: IntRange? = null, grid: Boolean = false): DotShape = change(text, text, 1f, mark, grid)

    /** old에서 text로 넘어가는 중간 모습. 바뀐 글자만 위에서 아래로 바뀝니다. fraction 0~1 */
    fun change(old: String, text: String, fraction: Float, mark: IntRange? = null, grid: Boolean = false): DotShape {
        val next = lay(text)
        val before = if (fraction >= 1f || old == text) null else lay(old)
        val shape = DotShape(next.w, next.h)
        val used = if (grid) BooleanArray(next.w * next.h) else null
        fun put(x: Int, y: Int, index: Int) {
            (if (mark != null && index in mark) shape.sky else shape.on).add(x, y)
            used?.set(y * next.w + x, true)
        }
        val sweep = if (before == null || before.h != next.h) next.h else (fraction * (next.h + 1)).toInt()
        val aligned = before != null && before.w == next.w && old.length == text.length
        fun kept(index: Int) = aligned && old[index] == text[index]
        for (k in next.dots.indices step 3) {
            if (next.dots[k + 1] < sweep || kept(next.dots[k + 2])) put(next.dots[k], next.dots[k + 1], next.dots[k + 2])
        }
        if (before != null && before.h == next.h) for (k in before.dots.indices step 3) {
            if (before.dots[k + 1] > sweep && before.dots[k] < next.w && !kept(before.dots[k + 2])) put(before.dots[k], before.dots[k + 1], before.dots[k + 2])
        }
        if (used != null) for (y in 0 until next.h) for (x in 0 until next.w) if (!used[y * next.w + x]) shape.off.add(x, y)
        return shape
    }

    /** 작은 아이콘의 점 비율. 속이 찬 그림은 점을 붙여 회색으로 보이지 않게 합니다. */
    fun smallRatio(name: String) = if (name in solid) 1.15f else 0.92f
    private val solid = setOf("play", "pause", "stop", "next", "prev", "heart", "star")

    fun icon(name: String, accent: Boolean = false): DotShape {
        val shape = DotShape(9, 9)
        val rows = icons[name] ?: return shape
        val out = if (accent) shape.sky else shape.on
        for (r in 0 until 9) {
            val bits = rows.substring(r * 3, r * 3 + 3).toInt(16)
            for (c in 0 until 9) if ((bits shr (8 - c)) and 1 == 1) out.add(c, r)
        }
        return shape
    }

    fun bars(values: FloatArray, rows: Int, bar: Int = 1, gap: Int = 0, mark: Int = -1, maxValue: Float = 0f): DotShape {
        val top = if (maxValue > 0f) maxValue else max(1f, values.maxOrNull() ?: 1f)
        val shape = DotShape(max(0, values.size * (bar + gap) - gap), rows)
        values.forEachIndexed { i, v ->
            var fill = (v / top * rows).roundToInt().coerceIn(0, rows)
            if (v > 0f && fill == 0) fill = 1
            for (y in 0 until rows) for (c in 0 until bar) {
                val out = if (y >= fill) shape.off else if (i == mark) shape.sky else shape.on
                out.add(i * (bar + gap) + c, rows - 1 - y)
            }
        }
        return shape
    }

    fun meter(value: Float, maxValue: Float, cols: Int, rows: Int): DotShape {
        val fill = (value / maxValue * cols).roundToInt().coerceIn(0, cols)
        val shape = DotShape(cols, rows)
        for (y in 0 until rows) for (x in 0 until cols) {
            (if (x < fill - 1) shape.on else if (x == fill - 1) shape.sky else shape.off).add(x, y)
        }
        return shape
    }

    fun line(values: FloatArray, rows: Int, low: Float? = null, high: Float? = null): DotShape {
        val shape = DotShape(values.size, rows)
        if (values.isEmpty()) return shape
        val lo = low ?: values.min()
        val hi = high ?: values.max()
        val span = if (hi - lo == 0f) 1f else hi - lo
        val used = BooleanArray(values.size * rows)
        var previous = -1
        values.forEachIndexed { x, v ->
            val y = ((1 - (v - lo) / span) * (rows - 1)).roundToInt().coerceIn(0, rows - 1)
            if (previous >= 0) for (k in min(previous, y) + 1 until max(previous, y)) {
                shape.dim.add(x, k)
                used[k * values.size + x] = true
            }
            (if (x == values.lastIndex) shape.sky else shape.on).add(x, y)
            used[y * values.size + x] = true
            previous = y
        }
        for (y in 0 until rows) for (x in values.indices) if (!used[y * values.size + x]) shape.off.add(x, y)
        return shape
    }

    fun ring(value: Float, maxValue: Float, count: Int, radius: Int): DotShape {
        val fill = ((value / maxValue).coerceIn(0f, 1f) * count).roundToInt()
        val shape = DotShape(radius * 2 + 1, radius * 2 + 1)
        for (i in 0 until count) {
            val a = i.toDouble() / count * PI * 2 - PI / 2
            val out = if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.off
            out.add((radius + cos(a) * radius).toFloat(), (radius + sin(a) * radius).toFloat())
        }
        return shape
    }

    /** -1 빈칸, 0 꺼짐, 1 흐림, 2 켜짐 */
    fun heat(levels: IntArray, cols: Int, mark: Int = -1): DotShape {
        val shape = DotShape(cols, (levels.size + cols - 1) / cols)
        levels.forEachIndexed { i, v ->
            if (v >= 0) {
                val out = if (i == mark) shape.sky else if (v >= 2) shape.on else if (v == 1) shape.dim else shape.off
                out.add(i % cols, i / cols)
            }
        }
        return shape
    }

    /** 9×5 스위치. at은 손잡이 위치 0~4 (움직이는 중간 모습) */
    fun knob(on: Boolean, at: Int = if (on) 4 else 0): DotShape {
        val shape = DotShape(9, 5)
        for (y in 0 until 5) for (x in 0 until 9) {
            val c = x - at
            if (c in 0..4 && (c % 4 != 0 || y % 4 != 0)) (if (on) shape.sky else shape.on).add(x, y)
            else if (x % 8 != 0 || y % 4 != 0) (if (on) shape.dim else shape.ctl).add(x, y)
        }
        return shape
    }

    fun slider(fraction: Float, cols: Int): DotShape = range(-1, (fraction.coerceIn(0f, 1f) * (cols - 1)).roundToInt(), cols)

    /** 범위 슬라이더. low가 -1이면 손잡이 하나짜리 */
    fun range(low: Int, high: Int, cols: Int): DotShape {
        val shape = DotShape(cols, 5)
        for (x in 0 until cols) {
            if (x == low || x == high) {
                for (y in 0 until 5) shape.sky.add(x, y)
            } else {
                (if (x in low..high) shape.on else shape.ctl).add(x, 2)
            }
        }
        return shape
    }

    fun loader(frame: Int): DotShape {
        val shape = DotShape(5, 5)
        for (y in 0 until 5) for (x in 0 until 5) {
            val out = when ((frame - x - y + 18) % 9) { 0 -> shape.sky; 1 -> shape.on; 2 -> shape.dim; else -> shape.off }
            out.add(x, y)
        }
        return shape
    }

    /** 계기판: 아래가 열린 240° 호 */
    fun gauge(value: Float, maxValue: Float, count: Int, radius: Int): DotShape {
        val fill = ((value / maxValue).coerceIn(0f, 1f) * count).roundToInt()
        val shape = DotShape(radius * 2 + 1, ceil(radius * 1.5).toInt() + 1)
        for (i in 0 until count) {
            val a = (150 + 240.0 * i / (count - 1)) * PI / 180
            val out = if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.off
            out.add((radius + cos(a) * radius).toFloat(), (radius + sin(a) * radius).toFloat())
            if (i % 5 == 0) shape.dim.add((radius + cos(a) * (radius - 1.6)).toFloat(), (radius + sin(a) * (radius - 1.6)).toFloat())
        }
        return shape
    }

    /** 이름으로 만드는 좌우 대칭 그림. 웹의 jm-avatar와 같은 모양이 나옵니다. */
    fun avatar(name: String, accent: Boolean = false): DotShape {
        val shape = DotShape(7, 7)
        var h = 0x811C9DC5.toInt()
        for (c in name) h = (h xor c.code) * 16777619
        for (y in 0 until 7) for (x in 0 until 4) {
            h = h xor (h shl 13)
            h = h xor (h ushr 17)
            h = h xor (h shl 5)
            val lit = (h.toLong() and 0xFFFFFFFFL) % 100 < 52
            val out = if (!lit) shape.off else if (accent) shape.sky else shape.on
            out.add(x, y)
            if (x < 3) out.add(6 - x, y)
        }
        return shape
    }

    /** 소리 파형. 값은 0~1, played 앞까지 밝게 */
    fun wave(values: FloatArray, rows: Int, played: Int): DotShape {
        val shape = DotShape(values.size, rows)
        val mid = (rows - 1) / 2f
        values.forEachIndexed { x, v ->
            val reach = max(0, (v * mid).roundToInt())
            for (y in 0 until rows) {
                val out = when {
                    abs(y - mid) > reach -> shape.off
                    x == played -> shape.sky
                    x < played -> shape.on
                    else -> shape.dim
                }
                out.add(x, y)
            }
        }
        return shape
    }

    fun rating(iconName: String, value: Int, count: Int): DotShape {
        val shape = DotShape(count * 11 - 2, 9)
        val dots = icon(iconName).on
        for (i in 0 until count) {
            val out = if (i < value) shape.on else shape.ctl
            for (k in 0 until dots.size step 2) out.add(dots.data[k] + i * 11, dots.data[k + 1])
        }
        return shape
    }

    fun pin(count: Int, length: Int): DotShape {
        val shape = DotShape(length * 5 - 2, 3)
        for (i in 0 until length) {
            val out = if (i < count - 1) shape.on else if (i == count - 1) shape.sky else shape.ctl
            for (y in 0 until 3) for (x in 0 until 3) out.add(i * 5 + x, y)
        }
        return shape
    }

    /** 전광판 한 장면. source는 text()로 만든 모양 */
    fun marquee(source: DotShape, cols: Int, shift: Int): DotShape {
        val shape = DotShape(cols, source.h)
        val loop = source.w + cols
        val used = BooleanArray(cols * source.h)
        for (k in 0 until source.on.size step 2) {
            val x = Math.floorMod(source.on.data[k].toInt() - shift, loop)
            val y = source.on.data[k + 1].toInt()
            if (x < cols) {
                shape.on.add(x, y)
                used[y * cols + x] = true
            }
        }
        for (y in 0 until source.h) for (x in 0 until cols) if (!used[y * cols + x]) shape.off.add(x, y)
        return shape
    }

    /** 7×7 체크. 테두리 안에 ✓, round면 라디오(가운데 점) */
    fun check(checked: Boolean, round: Boolean): DotShape {
        val shape = DotShape(7, 7)
        val edge = if (checked) shape.sky else shape.ctl
        for (y in 0 until 7) for (x in 0 until 7) {
            val a = min(x, 6 - x)
            val b = min(y, 6 - y)
            val onEdge = if (round) (a == 1 && b == 1) || (a == 0 && b > 1) || (b == 0 && a > 1) else a == 0 || b == 0
            if (onEdge) edge.add(x, y)
        }
        if (checked && round) {
            for (y in 2..4) for (x in 2..4) shape.on.add(x, y)
        } else if (checked) {
            shape.on.add(1, 3); shape.on.add(2, 4); shape.on.add(3, 3); shape.on.add(4, 2); shape.on.add(5, 1)
        }
        return shape
    }
}
