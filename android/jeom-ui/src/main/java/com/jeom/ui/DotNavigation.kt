// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

private fun dotPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
}

/** 가로로 점을 한 줄 찍습니다. */
private fun Canvas.dotRow(from: Float, to: Float, y: Float, pitch: Float, paint: Paint) {
    paint.strokeWidth = pitch * DotCore.RATIO
    var x = from + pitch / 2
    while (x <= to - pitch / 2 + 0.5f) {
        drawPoint(x, y, paint)
        x += pitch
    }
}

/** 탭. 고른 탭 아래에 하늘색 점줄이 생깁니다. */
class DotTabs @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val paint = dotPaint()
    private val density = resources.displayMetrics.density
    var onSelect: ((Int) -> Unit)? = null
    var items: List<String> = emptyList()
        set(value) { field = value; build() }
    var selected = 0
        set(value) { field = value; refresh() }

    init {
        setWillNotDraw(false)
        orientation = HORIZONTAL
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotTabs, defStyleAttr, 0)
        selected = a.getInt(R.styleable.DotTabs_jmSelected, 0)
        items = splitItems(a.getString(R.styleable.DotTabs_jmItems))
        a.recycle()
    }

    private fun build() {
        removeAllViews()
        items.forEachIndexed { i, name ->
            val tab = TextView(context, null, 0, R.style.Jeom_Label)
            tab.text = name
            tab.gravity = Gravity.CENTER
            tab.isClickable = true
            tab.isFocusable = true
            tab.setOnClickListener {
                if (selected != i) {
                    selected = i
                    cue(DotSound.Fx.SELECT)
                    onSelect?.invoke(i)
                }
            }
            addView(tab, LayoutParams(LayoutParams.WRAP_CONTENT, context.dpi(48)).apply { marginEnd = context.dpi(24) })
        }
        refresh()
    }

    private fun refresh() {
        for (i in 0 until childCount) {
            val tab = getChildAt(i) as TextView
            tab.isSelected = i == selected
            tab.setTextColor(context.getColor(if (i == selected) R.color.jm_text else R.color.jm_text_2))
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = context.getColor(R.color.jm_line)
        paint.strokeWidth = density
        canvas.drawLine(0f, height - density / 2, width.toFloat(), height - density / 2, paint)
        val tab = getChildAt(selected) ?: return
        paint.color = context.getColor(R.color.jm_accent)
        canvas.dotRow(tab.left.toFloat(), tab.right.toFloat(), height - 3 * density, 6 * density, paint)
    }
}

/** 단계 표시. 지난 단계는 흰 점, 지금은 하늘색 */
class DotStepsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val paint = dotPaint()
    private val density = resources.displayMetrics.density
    var items: List<String> = emptyList()
        set(value) { field = value; build() }

    /** 지금 단계(0부터) */
    var current = 0
        set(value) { field = value; build() }

    init {
        setWillNotDraw(false)
        orientation = HORIZONTAL
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotStepsView, defStyleAttr, 0)
        current = a.getInt(R.styleable.DotStepsView_jmCurrent, 0)
        items = splitItems(a.getString(R.styleable.DotStepsView_jmItems))
        a.recycle()
    }

    private fun build() {
        removeAllViews()
        items.forEachIndexed { i, name ->
            val step = TextView(context, null, 0, if (i == current) R.style.Jeom_Label else R.style.Jeom_Caption)
            step.text = name
            step.textSize = 14f
            step.setPadding(0, context.dpi(20), 0, 0)
            step.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            addView(step, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        }
        contentDescription = items.getOrNull(current)?.let { context.getString(R.string.jm_step_state, items.size, current + 1, it) }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pitch = 8 * density
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            paint.color = context.getColor(if (i < current) R.color.jm_dot_on else if (i == current) R.color.jm_accent else R.color.jm_dot_off)
            canvas.dotRow(child.left.toFloat(), child.right - pitch / 2, paddingTop + pitch / 2, pitch, paint)
        }
    }
}

/**
 * 메뉴.
 * DotMenu(context).add("share", "공유") { … }.add("trash", "지우기") { … }.show(button)
 */
class DotMenu(private val context: Context) {
    private val list = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.jm_menu)
    }
    private val popup = PopupWindow(list, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true).apply {
        elevation = 12 * context.resources.displayMetrics.density
        isOutsideTouchable = true
    }

    fun add(icon: String, label: String, onClick: () -> Unit): DotMenu {
        val row = TextView(context, null, 0, R.style.Jeom_Body)
        row.text = label
        row.gravity = Gravity.CENTER_VERTICAL
        row.setBackgroundResource(R.drawable.jm_menu_item)
        row.setPaddingRelative(context.dpi(12), 0, context.dpi(16), 0)
        row.compoundDrawablePadding = context.dpi(14)
        row.setCompoundDrawablesRelativeWithIntrinsicBounds(DotIconDrawable(context, icon), null, null, null)
        row.isFocusable = true
        row.setOnClickListener {
            picked = true
            list.cue(DotSound.Fx.SELECT)
            popup.dismiss()
            onClick()
        }
        list.addView(row, LinearLayout.LayoutParams(context.dpi(200), context.dpi(48)))
        return this
    }

    private var picked = false

    fun show(anchor: View) {
        picked = false
        anchor.cue(DotSound.Fx.OPEN)
        popup.setOnDismissListener { if (!picked) anchor.cue(DotSound.Fx.CLOSE) }
        popup.showAsDropDown(anchor, 0, context.dpi(8))
    }
}

/** 아래에서 올라오는 창. DotSheet(this).apply { setContentView(R.layout.내용) }.show() */
class DotSheet(context: Context) : Dialog(context, R.style.ThemeOverlay_Jeom_Sheet) {
    private val panel = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.jm_sheet)
        setPadding(context.dpi(24), context.dpi(14), context.dpi(24), context.dpi(28))
        isClickable = true
    }

    override fun setContentView(layoutResID: Int) = setContentView(layoutInflater.inflate(layoutResID, panel, false))

    override fun setContentView(view: View) {
        panel.removeAllViews()
        val handle = DotMeterView(context)
        handle.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        handle.offColor = context.getColor(R.color.jm_control)
        panel.addView(handle, LinearLayout.LayoutParams(context.dpi(64), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = context.dpi(18)
        })
        panel.addView(view)
        (panel.parent as? ViewGroup)?.removeView(panel)
        val root = FrameLayout(context)
        root.setOnClickListener { cancel() }
        root.fitsSystemWindows = true
        root.addView(panel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        super.setContentView(root)
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun show() {
        super.show()
        panel.cue(DotSound.Fx.OPEN)
    }

    override fun dismiss() {
        if (isShowing) panel.cue(DotSound.Fx.CLOSE)
        super.dismiss()
    }
}

/** 눈금과 값 표시가 있는 막대그래프. 막대를 누르면 값이 나옵니다. */
class DotChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {
    private val density = resources.displayMetrics.density
    private val dots = dotPaint()
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rows: Int
    private val fixedTop: Float
    private val title: CharSequence?

    /** 눈금 글자 크기. 기기의 글자 크기 설정을 따릅니다. */
    private val small = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, 12f, resources.displayMetrics)
    /** 값 뒤에 붙는 단위 */
    var unit = ""
        set(value) { field = value; describe() }
    var labels: List<String> = emptyList()
        set(value) { field = value; describe() }
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; picked = -1; describe() }

    /** 지난번 값. values와 개수가 같을 때만 그립니다. */
    var compare: FloatArray = FloatArray(0)
        set(value) { field = value; describe() }

    /** 고른 막대. 없으면 -1 */
    var picked = -1
        set(value) { field = value; invalidate() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotChartView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotChartView_jmRows, 10).coerceAtLeast(2)
        fixedTop = a.getFloat(R.styleable.DotChartView_jmMax, 0f)
        title = contentDescription
        unit = a.getString(R.styleable.DotChartView_jmUnit).orEmpty()
        labels = splitItems(a.getString(R.styleable.DotChartView_jmLabels))
        values = parseValues(a.getString(R.styleable.DotChartView_jmValues))
        compare = parseValues(a.getString(R.styleable.DotChartView_jmCompare))
        a.recycle()
        isFocusable = true
    }

    private val hasCompare get() = values.isNotEmpty() && compare.size == values.size
    private fun number(v: Float) = if (v == v.toInt().toFloat()) v.toInt().toString() else v.toString()

    private fun describe() {
        val list = values.indices.joinToString { i -> labels.getOrElse(i) { (i + 1).toString() } + " " + number(values[i]) + unit }
        contentDescription = if (title.isNullOrEmpty()) list else "$title: $list"
        requestLayout()
        invalidate()
    }

    private fun top(): Float {
        if (fixedTop > 0f) return fixedTop
        val raw = max(values.maxOrNull() ?: 0f, if (hasCompare) compare.maxOrNull() ?: 0f else 0f).takeIf { it > 0f } ?: 1f
        val power = 10f.pow(floor(log10(raw)))
        return floatArrayOf(1f, 2f, 3f, 4f, 5f, 6f, 8f, 10f).map { it * power }.first { it >= raw - power * 0.001f }
    }

    private fun axisWidth(): Float {
        ink.textSize = small
        return max(ink.measureText(number(top())), ink.measureText(number(top() / 2))) + 12 * density
    }

    private fun pitch(width: Int): Float {
        val cols = values.size * (if (hasCompare) 4 else 3) - 1
        return if (cols <= 0) 0f else (width - paddingLeft - paddingRight - axisWidth()) / cols
    }

    /** 말풍선 자리 + 막대 + 이름 */
    private val tipSpace get() = small + 30 * density
    private val labelSpace get() = small + 12 * density

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val wanted = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) context.dpi(320) else MeasureSpec.getSize(widthMeasureSpec)
        val height = tipSpace + pitch(wanted) * rows + labelSpace + paddingTop + paddingBottom
        setMeasuredDimension(wanted, resolveSize(height.roundToInt(), heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val p = pitch(width)
        if (p <= 0f) return
        val left = paddingLeft + axisWidth()
        val ceiling = paddingTop + tipSpace
        val limit = top()
        val step = if (hasCompare) 4 else 3
        dots.strokeWidth = p * DotCore.RATIO
        fun column(x: Int, value: Float, lit: Int) {
            val fill = if (value > 0f) max(1, (value / limit * rows).roundToInt()) else 0
            for (y in 0 until rows) {
                dots.color = context.getColor(if (y < fill) lit else R.color.jm_dot_off)
                canvas.drawPoint(left + (x + 0.5f) * p, ceiling + (rows - y - 0.5f) * p, dots)
            }
        }
        ink.textSize = small
        for (i in values.indices) {
            var x = i * step
            val lit = if (i == picked) R.color.jm_accent else R.color.jm_dot_on
            if (hasCompare) column(x++, compare[i], R.color.jm_dot_dim)
            column(x, values[i], lit)
            column(x + 1, values[i], lit)
            ink.color = context.getColor(if (i == picked) R.color.jm_text else R.color.jm_text_2)
            ink.textAlign = Paint.Align.CENTER
            canvas.drawText(labels.getOrElse(i) { "" }, left + (i * step + (step - 1) / 2f) * p, ceiling + rows * p + labelSpace - 2 * density, ink)
        }
        ink.color = context.getColor(R.color.jm_text_2)
        ink.textAlign = Paint.Align.RIGHT
        listOf(limit to 0f, limit / 2 to 0.5f, 0f to 1f).forEach { (value, at) ->
            canvas.drawText(number(value), left - 10 * density, ceiling + p / 2 + (rows - 1) * p * at + small * 0.35f, ink)
        }
        if (picked in values.indices) drawTip(canvas, left + (picked * step + (step - 1) / 2f) * p, ceiling)
    }

    private fun drawTip(canvas: Canvas, center: Float, ceiling: Float) {
        val now = labels.getOrElse(picked) { "" } + " " + number(values[picked]) + unit
        val text = if (hasCompare) "$now / " + number(compare[picked]) + unit else now
        val half = ink.measureText(text) / 2 + 12 * density
        val x = center.coerceIn(half, max(half, width - half))
        val bottom = ceiling - 6 * density
        ink.color = context.getColor(R.color.jm_text)
        canvas.drawRoundRect(x - half, bottom - small - 14 * density, x + half, bottom, 10 * density, 10 * density, ink)
        ink.color = context.getColor(R.color.jm_bg)
        ink.textAlign = Paint.Align.CENTER
        canvas.drawText(text, x, bottom - 8 * density - small * 0.05f, ink)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (values.isEmpty()) return false
        val left = paddingLeft + axisWidth()
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE) {
            picked = ((event.x - left) / (width - paddingRight - left) * values.size).toInt().coerceIn(0, values.lastIndex)
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (values.isNotEmpty()) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> { picked = (picked + 1).coerceAtMost(values.lastIndex); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { picked = (picked - 1).coerceAtLeast(0); return true }
        }
        return super.onKeyDown(keyCode, event)
    }
}
