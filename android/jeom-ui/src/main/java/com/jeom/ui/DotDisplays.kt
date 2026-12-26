// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.content.Context
import android.util.AttributeSet
import android.view.accessibility.AccessibilityNodeInfo
import android.animation.ValueAnimator
import android.widget.ProgressBar

/** 도트 글자. 숫자, 영문, 한글을 씁니다. */
class DotTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    var text: String = ""
        set(value) {
            if (field == value) return
            val old = field
            field = value
            contentDescription = value
            animateDots(260) { show(DotCore.change(old, value, it, mark, showGrid)) }
        }

    /** 하늘색으로 칠할 글자 범위. 없으면 null */
    var mark: IntRange? = null
        set(value) { field = value; update() }
    var showGrid = false
        set(value) { field = value; update() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotTextView, defStyleAttr, 0)
        showGrid = a.getBoolean(R.styleable.DotTextView_jmGrid, false)
        val start = a.getInt(R.styleable.DotTextView_jmMarkStart, -1)
        if (start >= 0) mark = start..a.getInt(R.styleable.DotTextView_jmMarkEnd, start)
        text = a.getString(R.styleable.DotTextView_android_text).orEmpty()
        a.recycle()
    }

    private fun update() = show(DotCore.text(text, mark, showGrid))
}

/** 9×9 도트 아이콘. 이름은 DotCore.icons 참고 */
class DotIconView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    var icon: String = ""
        set(value) { field = value; show(DotCore.icon(value, accent)) }
    var accent = false
        set(value) { field = value; show(DotCore.icon(icon, value)) }

    // 작은 아이콘은 점을 키워 또렷하게
    override val dotRatio get() = if (drawPitch < dp(3f)) DotCore.smallRatio(icon) else DotCore.RATIO

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotIconView, defStyleAttr, 0)
        accent = a.getBoolean(R.styleable.DotIconView_jmAccent, false)
        icon = a.getString(R.styleable.DotIconView_jmIcon).orEmpty()
        a.recycle()
    }
}

/** 막대그래프 */
class DotBarsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private var shown = FloatArray(0)
    var values: FloatArray = FloatArray(0)
        set(value) {
            val from = shown
            field = value
            if (from.size != value.size) { shown = value; update(); return }
            animateDots(420) { f -> shown = FloatArray(value.size) { i -> from[i] + (value[i] - from[i]) * f }; update() }
        }

    /** 강조할 막대 번호. 없으면 -1 */
    var markIndex = -1
        set(value) { field = value; update() }
    private val rows: Int
    private val bar: Int
    private val gap: Int
    private val top: Float

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotBarsView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotBarsView_jmRows, 8)
        bar = a.getInt(R.styleable.DotBarsView_jmBar, 1)
        gap = a.getInt(R.styleable.DotBarsView_jmGap, 0)
        top = a.getFloat(R.styleable.DotBarsView_jmMax, 0f)
        markIndex = a.getInt(R.styleable.DotBarsView_jmMarkIndex, -1)
        values = parseValues(a.getString(R.styleable.DotBarsView_jmValues))
        a.recycle()
    }

    private fun update() = show(DotCore.bars(shown, rows, bar, gap, markIndex, if (top > 0f) top else values.maxOrNull() ?: 0f))
}

/** 선그래프. 마지막 값이 하늘색입니다. */
class DotLineView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val rows: Int
    private val low: Float?
    private val high: Float?
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; show(DotCore.line(value, rows, low, high)) }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotLineView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotLineView_jmRows, 8)
        low = if (a.hasValue(R.styleable.DotLineView_jmMin)) a.getFloat(R.styleable.DotLineView_jmMin, 0f) else null
        high = if (a.hasValue(R.styleable.DotLineView_jmMax)) a.getFloat(R.styleable.DotLineView_jmMax, 0f) else null
        values = parseValues(a.getString(R.styleable.DotLineView_jmValues))
        a.recycle()
    }
}

/** 가로 진행 막대 */
class DotMeterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val rows: Int
    private val top: Float
    private var shown = 0f
    var value = 0f
        set(value) {
            val from = shown
            field = value
            animateDots(420) { shown = from + (value - from) * it; show(DotCore.meter(shown, top, cols, rows)) }
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotMeterView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotMeterView_jmCols, 24)
        rows = a.getInt(R.styleable.DotMeterView_jmRows, 1)
        top = a.getFloat(R.styleable.DotMeterView_jmMax, 100f)
        value = a.getFloat(R.styleable.DotMeterView_jmValue, 0f)
        a.recycle()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = ProgressBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, top, value)
    }
}

/** 원형 진행률 */
class DotRingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val count: Int
    private val radius: Int
    private val top: Float
    private var shown = 0f
    var value = 0f
        set(value) {
            val from = shown
            field = value
            animateDots(420) { shown = from + (value - from) * it; show(DotCore.ring(shown, top, count, radius)) }
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotRingView, defStyleAttr, 0)
        count = a.getInt(R.styleable.DotRingView_jmCount, 44)
        radius = a.getInt(R.styleable.DotRingView_jmRadius, 9)
        top = a.getFloat(R.styleable.DotRingView_jmMax, 100f)
        value = a.getFloat(R.styleable.DotRingView_jmValue, 0f)
        a.recycle()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = ProgressBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, top, value)
    }
}

/** 달력, 연간 기록. 값은 -1 빈칸, 0 꺼짐, 1 흐림, 2 켜짐 */
class DotHeatView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    var levels: IntArray = IntArray(0)
        set(value) { field = value; show(DotCore.heat(value, cols, markIndex)) }
    var markIndex = -1
        set(value) { field = value; show(DotCore.heat(levels, cols, value)) }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotHeatView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotHeatView_jmCols, 7).coerceAtLeast(1)
        markIndex = a.getInt(R.styleable.DotHeatView_jmMarkIndex, -1)
        levels = parseValues(a.getString(R.styleable.DotHeatView_jmValues)).map { it.toInt() }.toIntArray()
        a.recycle()
    }
}

/** 불러오는 중. 기기에서 애니메이션을 끄면 멈춘 그림을 보여 줍니다. */
class DotLoaderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private var frame = 4
    private val tick = object : Runnable {
        override fun run() {
            if (!isShown || !animationsOn()) return
            frame = (frame + 1) % 9
            show(DotCore.loader(frame))
            postOnAnimationDelayed(this, 90)
        }
    }

    init {
        if (contentDescription == null) contentDescription = context.getString(R.string.jm_loading)
        show(DotCore.loader(frame))
    }

    private fun animationsOn() =
        android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        removeCallbacks(tick)
        if (isVisible) postOnAnimation(tick)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}
