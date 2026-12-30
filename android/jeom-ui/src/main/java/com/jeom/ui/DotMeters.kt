// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.content.Context
import android.util.AttributeSet
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ProgressBar
import java.util.Calendar
import java.util.GregorianCalendar
import kotlin.math.abs
import kotlin.math.roundToInt

private fun AccessibilityNodeInfo.progress(top: Float, value: Float) {
    className = ProgressBar::class.java.name
    rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, top, value)
}

/** 실시간 그래프. push()로 값을 넣으면 왼쪽으로 흐릅니다. */
class DotLiveView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val rows: Int
    private val history: FloatArray

    /** 그래프의 아래 끝과 위 끝 */
    var low = 0f
        set(value) { field = value; render() }
    var high = 100f
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotLiveView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotLiveView_jmRows, 13).coerceAtLeast(2)
        history = FloatArray(a.getInt(R.styleable.DotLiveView_jmCols, 44).coerceAtLeast(2)) { Float.NaN }
        low = a.getFloat(R.styleable.DotLiveView_jmMin, 0f)
        high = a.getFloat(R.styleable.DotLiveView_jmMax, 100f)
        val start = parseValues(a.getString(R.styleable.DotLiveView_jmValues))
        a.recycle()
        for (v in start) shift(v)
        render()
    }

    private fun shift(value: Float) {
        history.copyInto(history, 0, 1, history.size)
        history[history.size - 1] = value
    }

    fun push(value: Float) {
        shift(value)
        render()
    }

    fun clear() {
        history.fill(Float.NaN)
        render()
    }

    private fun render() = show(DotShapes.live(history, rows, low, high))
}

/** 방사형 그래프. 능력치, 평가, 균형을 보일 때 */
class DotRadarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val size: Int
    private val top: Float
    private val title: CharSequence?
    private var shown = FloatArray(0)

    /** 꼭짓점 이름. 화면 읽기 프로그램이 값과 함께 읽습니다. */
    var labels: List<String> = emptyList()
        set(value) { field = value; describe() }
    var values: FloatArray = FloatArray(0)
        set(value) {
            val from = shown
            field = value
            describe()
            if (from.size != value.size) { shown = value; render(); return }
            animateDots(420) { f -> shown = FloatArray(value.size) { from[it] + (value[it] - from[it]) * f }; render() }
        }

    /** 강조할 꼭짓점. 없으면 -1 */
    var markIndex = -1
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotRadarView, defStyleAttr, 0)
        size = a.getInt(R.styleable.DotRadarView_jmCols, 27).coerceAtLeast(9) or 1
        top = a.getFloat(R.styleable.DotRadarView_jmMax, 100f)
        title = contentDescription
        markIndex = a.getInt(R.styleable.DotRadarView_jmMarkIndex, -1)
        labels = splitItems(a.getString(R.styleable.DotRadarView_jmLabels))
        values = parseValues(a.getString(R.styleable.DotRadarView_jmValues))
        a.recycle()
    }

    private fun describe() {
        val list = values.indices.joinToString { i -> (labels.getOrElse(i) { (i + 1).toString() }) + " " + plain(values[i]) }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
    }

    private fun render() = show(DotShapes.radar(FloatArray(shown.size) { shown[it] / top }, size, markIndex))
}

/** 숫자가 있는 속도계. 단위는 아래에 TextView로 두세요. */
class DotSpeedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private val top: Float
    private var shown = 0f
    var value = 0f
        set(value) {
            val from = shown
            field = value
            animateDots(420) { shown = from + (value - from) * it; show(DotShapes.speed(shown, top, radius)) }
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSpeedView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotSpeedView_jmRadius, 15).coerceAtLeast(12)
        top = a.getFloat(R.styleable.DotSpeedView_jmMax, 180f)
        value = a.getFloat(R.styleable.DotSpeedView_jmValue, 0f)
        a.recycle()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.progress(top, value)
    }
}

/** 나침반. heading은 북쪽에서 시계 방향으로 잰 각도(0~360) */
class DotCompassView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    var heading = 0f
        set(value) {
            val next = ((value % 360f) + 360f) % 360f
            // 센서 값의 잔떨림은 넘깁니다
            if (abs(next - field) < 0.7f) return
            field = next
            render()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotCompassView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotCompassView_jmRadius, 12).coerceAtLeast(10)
        heading = a.getFloat(R.styleable.DotCompassView_jmValue, 0f)
        a.recycle()
        render()
    }

    private fun render() {
        val index = Math.floorMod((heading / 45f).roundToInt(), 8)
        contentDescription = context.getString(R.string.jm_heading, resources.getStringArray(R.array.jm_winds)[index], heading.roundToInt())
        show(DotShapes.compass(heading, radius))
    }
}

/** 심박. bpm에 맞춰 화면이 흐릅니다. 그림일 뿐 실제 심전도가 아닙니다. */
class DotPulseView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val rows: Int
    private var head = 30

    /** 분당 심박수. 0이면 멈춥니다. */
    var bpm = 72
        set(value) {
            field = value.coerceIn(0, 240)
            contentDescription = context.getString(R.string.jm_bpm, field)
            running = field > 0
        }

    /** 한 박자는 24칸 */
    override val interval get() = (60000L / bpm.coerceAtLeast(1) / BEAT).coerceAtLeast(16L)

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotPulseView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotPulseView_jmCols, 48).coerceAtLeast(12)
        rows = a.getInt(R.styleable.DotPulseView_jmRows, 17).coerceAtLeast(7)
        bpm = a.getInt(R.styleable.DotPulseView_jmBpm, 72)
        a.recycle()
        show(DotShapes.pulse(head, cols, rows, BEAT))
    }

    override fun onTick() {
        head = (head + 1) % (cols * BEAT)
        show(DotShapes.pulse(head, cols, rows, BEAT))
    }

    private companion object { const val BEAT = 24 }
}

/** 한 해 기록. 한 열이 한 주입니다. */
class DotYearView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    var year = 0
        private set

    /**
     * 날마다 0(없음)~3(많음). 1월 1일부터 채우고, 모자란 날은 0입니다.
     * today가 이 해에 있으면 하늘색으로 표시합니다.
     */
    fun setLevels(year: Int, levels: IntArray, today: DotDate? = DotDate.today()) {
        this.year = year
        val first = GregorianCalendar(year, 0, 1)
        val count = first.getActualMaximum(Calendar.DAY_OF_YEAR)
        val mark = if (today?.year == year) GregorianCalendar(year, today.month - 1, today.day).get(Calendar.DAY_OF_YEAR) - 1 else -1
        contentDescription = context.getString(R.string.jm_year_days, year, levels.count { it > 0 })
        show(DotShapes.year(IntArray(count) { levels.getOrElse(it) { 0 } }, first.get(Calendar.DAY_OF_WEEK) - 1, mark))
    }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotYearView, defStyleAttr, 0)
        val levels = parseValues(a.getString(R.styleable.DotYearView_jmValues)).map { it.toInt() }.toIntArray()
        a.recycle()
        setLevels(DotDate.today().year, levels)
    }
}

/** 비율 원그래프. 네 조각까지 구분됩니다. */
class DotDonutView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private val title: CharSequence?
    var labels: List<String> = emptyList()
        set(value) { field = value; describe() }
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; describe(); render() }

    /** 하늘색으로 칠할 조각. 없으면 -1 */
    var picked = -1
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotDonutView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotDonutView_jmRadius, 12).coerceAtLeast(6)
        title = contentDescription
        picked = a.getInt(R.styleable.DotDonutView_jmMarkIndex, -1)
        labels = splitItems(a.getString(R.styleable.DotDonutView_jmLabels))
        values = parseValues(a.getString(R.styleable.DotDonutView_jmValues))
        a.recycle()
    }

    private fun describe() {
        val total = values.sum()
        val list = if (total <= 0f) "" else values.indices.joinToString { i ->
            labels.getOrElse(i) { (i + 1).toString() } + " " + (values[i] / total * 100).roundToInt() + "%"
        }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
    }

    private fun render() = show(DotShapes.donut(values, picked, radius))
}

/** 배터리. charging이면 남은 칸이 차오르는 움직임을 보입니다. */
class DotBatteryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private var frame = 0
    override val interval get() = 140L

    /** 0~100 */
    var level = 0
        set(value) { field = value.coerceIn(0, 100); render() }
    var charging = false
        set(value) {
            if (value && !field && isAttachedToWindow) cue(DotSound.Fx.CHARGE)
            field = value
            frame = 0
            running = value
            render()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotBatteryView, defStyleAttr, 0)
        level = a.getFloat(R.styleable.DotBatteryView_jmValue, 0f).roundToInt()
        charging = a.getBoolean(R.styleable.DotBatteryView_jmCharging, false)
        a.recycle()
    }

    override fun onTick() {
        frame = (frame + 1) % (21 - level / 5).coerceAtLeast(2)
        show(DotShapes.battery(level / 100f, frame))
    }

    private fun render() {
        contentDescription = context.getString(if (charging) R.string.jm_battery_charging else R.string.jm_battery, level)
        show(DotShapes.battery(level / 100f, if (charging) frame else -1))
    }
}

/** 수평계. 기울기를 -1~1로 넣습니다. 수평이면 하늘색 */
class DotLevelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private var tiltX = 0f
    private var tiltY = 0f

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotLevelView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotLevelView_jmRadius, 10).coerceAtLeast(7)
        a.recycle()
        show(DotShapes.level(tiltX, tiltY, radius))
    }

    fun setTilt(x: Float, y: Float) {
        // 이전 값과 섞어 떨림을 줄입니다
        tiltX += (x.coerceIn(-1f, 1f) - tiltX) * 0.3f
        tiltY += (y.coerceIn(-1f, 1f) - tiltY) * 0.3f
        show(DotShapes.level(tiltX, tiltY, radius))
    }
}

/** 달 모양. 날짜를 주면 알아서 계산합니다(오차 하루 안팎). */
class DotMoonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int

    /** 0 = 그믐, 0.25 = 상현, 0.5 = 보름, 0.75 = 하현 */
    var phase = 0f
        set(value) {
            field = ((value % 1f) + 1f) % 1f
            contentDescription = resources.getStringArray(R.array.jm_moons)[(field * 8).roundToInt() % 8]
            show(DotShapes.moon(field, radius, onDark = onColor and 0xFF > 127))
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotMoonView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotMoonView_jmRadius, 9).coerceAtLeast(4)
        phase = if (a.hasValue(R.styleable.DotMoonView_jmValue)) a.getFloat(R.styleable.DotMoonView_jmValue, 0f) else phaseAt(System.currentTimeMillis())
        a.recycle()
    }

    fun setDate(date: DotDate) {
        phase = phaseAt(GregorianCalendar(date.year, date.month - 1, date.day, 12, 0).timeInMillis)
    }

    companion object {
        /** 2000년 1월 6일 18:14(UTC) 그믐에서 센 삭망월 */
        fun phaseAt(millis: Long): Float {
            val days = (millis - 947182440000L) / 86400000.0
            val turns = days / 29.530588853
            return (turns - Math.floor(turns)).toFloat()
        }
    }
}

/** 바늘 시계. 화면에 보이는 동안 스스로 갑니다. */
class DotClockView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private val radius: Int
    private val calendar = Calendar.getInstance()
    override val essential get() = true
    override val interval get() = 1000L - System.currentTimeMillis() % 1000L

    /** 초를 나타내는 하늘색 점 */
    var showSeconds = true
        set(value) { field = value; onTick() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotClockView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotClockView_jmRadius, 15).coerceAtLeast(8)
        showSeconds = a.getBoolean(R.styleable.DotClockView_jmSeconds, true)
        a.recycle()
        onTick()
    }

    override fun onTick() {
        calendar.timeZone = java.util.TimeZone.getDefault()
        calendar.timeInMillis = System.currentTimeMillis()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        contentDescription = context.getString(R.string.jm_clock, hour, minute)
        show(DotShapes.clock(hour, minute, if (showSeconds) calendar.get(Calendar.SECOND) else -1, radius))
    }
}

internal fun splitItems(text: String?) = text.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }

internal fun plain(v: Float) = if (v == v.toInt().toFloat()) v.toInt().toString() else v.toString()

/** 한 줄 비율. 저장 공간, 예산처럼 전체에서 차지하는 몫 */
class DotStackView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val rows: Int
    private val title: CharSequence?
    var labels: List<String> = emptyList()
        set(value) { field = value; render() }
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; render() }

    /** 하늘색으로 칠할 조각. 없으면 -1 */
    var picked = -1
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotStackView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotStackView_jmCols, 40).coerceAtLeast(4)
        rows = a.getInt(R.styleable.DotStackView_jmRows, 4).coerceAtLeast(1)
        title = contentDescription
        picked = a.getInt(R.styleable.DotStackView_jmMarkIndex, -1)
        labels = splitItems(a.getString(R.styleable.DotStackView_jmLabels))
        values = parseValues(a.getString(R.styleable.DotStackView_jmValues))
        a.recycle()
    }

    private fun render() {
        val total = values.sum()
        val list = if (total <= 0f) "" else values.indices.joinToString { i ->
            labels.getOrElse(i) { (i + 1).toString() } + " " + (values[i] / total * 100).roundToInt() + "%"
        }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
        show(DotShapes.stack(values, picked, cols, rows))
    }
}

/** 0에서 위아래로 뻗는 막대. 수입과 지출, 어제보다 늘고 준 양 */
class DotDeltaView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val half: Int
    private val title: CharSequence?
    var labels: List<String> = emptyList()
        set(value) { field = value; render() }
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; render() }
    var markIndex = -1
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotDeltaView, defStyleAttr, 0)
        half = a.getInt(R.styleable.DotDeltaView_jmRows, 6).coerceAtLeast(2)
        title = contentDescription
        markIndex = a.getInt(R.styleable.DotDeltaView_jmMarkIndex, -1)
        labels = splitItems(a.getString(R.styleable.DotDeltaView_jmLabels))
        values = parseValues(a.getString(R.styleable.DotDeltaView_jmValues))
        a.recycle()
    }

    private fun render() {
        val list = values.indices.joinToString { i -> labels.getOrElse(i) { (i + 1).toString() } + " " + plain(values[i]) }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
        show(DotShapes.delta(values, half, markIndex))
    }
}

/** 잠 단계 그래프. 0 깸, 1 렘, 2 얕은 잠, 3 깊은 잠 */
class DotSleepView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    /** 일정한 간격(예: 10분)으로 잰 단계 */
    var stages: IntArray = IntArray(0)
        set(value) {
            field = value
            val count = value.size.coerceAtLeast(1)
            contentDescription = context.getString(R.string.jm_sleep, value.count { it == 3 } * 100 / count, value.count { it == 0 } * 100 / count)
            show(DotShapes.sleep(value))
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSleepView, defStyleAttr, 0)
        stages = parseValues(a.getString(R.styleable.DotSleepView_jmValues)).map { it.toInt() }.toIntArray()
        a.recycle()
    }
}

/** 최저와 최고를 잇는 막대. 요일별 기온, 영업 시간처럼 */
class DotSpanView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private var lows = FloatArray(0)
    private var highs = FloatArray(0)
    private val title: CharSequence?
    var markIndex = -1
        set(value) { field = value; render() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSpanView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotSpanView_jmCols, 36).coerceAtLeast(4)
        title = contentDescription
        markIndex = a.getInt(R.styleable.DotSpanView_jmMarkIndex, -1)
        val low = parseValues(a.getString(R.styleable.DotSpanView_jmLows))
        val high = parseValues(a.getString(R.styleable.DotSpanView_jmHighs))
        a.recycle()
        setRanges(low, high)
    }

    fun setRanges(lows: FloatArray, highs: FloatArray) {
        this.lows = lows
        this.highs = highs
        render()
    }

    private fun render() {
        val list = (0 until minOf(lows.size, highs.size)).joinToString { context.getString(R.string.jm_range, plain(lows[it]), plain(highs[it])) }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
        show(DotShapes.spans(lows, highs, cols, markIndex))
    }
}

/** 점수판. 앞선 쪽이 하늘색입니다. */
class DotScoreView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    var home = 0
        private set
    var away = 0
        private set

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotScoreView, defStyleAttr, 0)
        home = a.getInt(R.styleable.DotScoreView_jmHome, 0)
        away = a.getInt(R.styleable.DotScoreView_jmAway, 0)
        a.recycle()
        describe()
        show(DotCore.text(text(), lead(), true))
    }

    private fun text() = "$home : $away"

    private fun lead(): IntRange? {
        val split = home.toString().length
        return if (home > away) 0 until split else if (away > home) split + 3 until text().length else null
    }

    private fun describe() { contentDescription = context.getString(R.string.jm_score, home, away) }

    fun setScore(home: Int, away: Int) {
        val old = text()
        this.home = home.coerceAtLeast(0)
        this.away = away.coerceAtLeast(0)
        describe()
        animateDots(260) { show(DotCore.change(old, text(), it, lead(), true)) }
    }
}

/** 재생 중 표시. 목록에서 지금 나오는 곡 옆에 둡니다. */
class DotPlayingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private var frame = 0
    override val interval get() = 110L

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        show(DotShapes.playing(frame))
    }

    override fun onTick() {
        frame++
        show(DotShapes.playing(frame))
    }
}

/** 표정. 음성 비서나 로봇의 얼굴로 씁니다. 가끔 눈을 깜빡입니다. */
class DotFaceView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    enum class Mood { CALM, HAPPY, SURPRISED, SAD, SLEEPY, THINKING, LOVE }

    private var step = 0
    override val interval get() = 140L
    var mood = Mood.CALM
        set(value) {
            field = value
            step = 0
            contentDescription = resources.getStringArray(R.array.jm_mood)[value.ordinal]
            render()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotFaceView, defStyleAttr, 0)
        mood = Mood.values()[a.getInt(R.styleable.DotFaceView_jmMood, 0)]
        a.recycle()
    }

    override fun onTick() {
        step = (step + 1) % 1200
        render()
    }

    private fun render() = show(DotShapes.face(mood.ordinal, step % 25 == 24, step))
}
