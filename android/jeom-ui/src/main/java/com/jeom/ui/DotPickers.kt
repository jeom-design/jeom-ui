// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.AttributeSet
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

internal fun Context.dpi(value: Int) = (value * resources.displayMetrics.density).toInt()

internal fun roundButton(context: Context, icon: String, label: Int, onClick: () -> Unit) = ImageButton(context).apply {
    setBackgroundResource(R.drawable.jm_btn_soft)
    setImageDrawable(DotIconDrawable(context, icon))
    contentDescription = context.getString(label)
    setOnClickListener { onClick() }
}

/** 손잡이가 두 개인 범위 슬라이더 */
class DotRangeSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val label: CharSequence?
    private var holdHigh = false
    val min: Float
    val max: Float
    val step: Float
    var low = 0f
        private set
    var high = 0f
        private set

    /** (최솟값, 최댓값) */
    var onRangeChange: ((Float, Float) -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotRangeSlider, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotRangeSlider_jmCols, 28).coerceAtLeast(2)
        min = a.getFloat(R.styleable.DotRangeSlider_jmMin, 0f)
        max = a.getFloat(R.styleable.DotRangeSlider_jmMax, 100f)
        step = a.getFloat(R.styleable.DotRangeSlider_jmStep, 1f)
        val first = a.getFloat(R.styleable.DotRangeSlider_jmLow, min)
        val second = a.getFloat(R.styleable.DotRangeSlider_jmHigh, max)
        a.recycle()
        label = contentDescription
        isFocusable = true
        minimumHeight = dp(48f).toInt()
        setRange(first, second)
    }

    fun setRange(first: Float, second: Float) {
        low = snap(minOf(first, second))
        high = snap(maxOf(first, second))
        render()
    }

    private fun snap(v: Float) = (min + ((v - min) / step).roundToInt() * step).coerceIn(min, max)
    private fun column(v: Float) = if (max > min) ((v - min) / (max - min) * (cols - 1)).roundToInt() else 0
    private fun name(v: Float) = if (v == v.toInt().toFloat()) v.toInt().toString() else v.toString()

    private fun render() {
        val state = context.getString(R.string.jm_range, name(low), name(high))
        contentDescription = if (label.isNullOrEmpty()) state else "$label, $state"
        show(DotCore.range(column(low), column(high), cols))
    }

    private fun move(highThumb: Boolean, to: Float): Boolean {
        val next = snap(to)
        if (highThumb) {
            val v = next.coerceAtLeast(low)
            if (v == high) return false
            high = v
        } else {
            val v = next.coerceAtMost(high)
            if (v == low) return false
            low = v
        }
        render()
        onRangeChange?.invoke(low, high)
        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        val length = shapeWidth * drawPitch
        if (length <= 0f) return false
        val at = min + ((event.x - originX) / length).coerceIn(0f, 1f) * (max - min)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                holdHigh = if (low == high) at >= low else abs(at - high) <= abs(at - low)
                move(holdHigh, at)
            }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> move(holdHigh, at)
            else -> return super.onTouchEvent(event)
        }
        return true
    }

    /** 방향키는 마지막으로 잡은 손잡이를, 위아래 키는 손잡이를 바꿉니다. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val current = if (holdHigh) high else low
        if (isEnabled) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> { move(holdHigh, current + step); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { move(holdHigh, current - step); return true }
            KeyEvent.KEYCODE_SPACE -> { holdHigh = !holdHigh; return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        alpha = if (enabled) 1f else 0.4f
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (!isEnabled) return
        fun add(id: Int, text: Int) = info.addAction(AccessibilityNodeInfo.AccessibilityAction(id, context.getString(text)))
        add(R.id.jm_action_low_up, R.string.jm_low_up)
        add(R.id.jm_action_low_down, R.string.jm_low_down)
        add(R.id.jm_action_high_up, R.string.jm_high_up)
        add(R.id.jm_action_high_down, R.string.jm_high_down)
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean = when (action) {
        R.id.jm_action_low_up -> move(false, low + step)
        R.id.jm_action_low_down -> move(false, low - step)
        R.id.jm_action_high_up -> move(true, high + step)
        R.id.jm_action_high_down -> move(true, high - step)
        else -> super.performAccessibilityAction(action, arguments)
    }
}

/** 날짜. month는 1~12 */
data class DotDate(val year: Int, val month: Int, val day: Int) : Comparable<DotDate> {
    override fun compareTo(other: DotDate) = compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    override fun toString() = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    companion object {
        fun today(): DotDate = Calendar.getInstance().let {
            DotDate(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH))
        }

        /** "2026-12-18". 형식이 다르면 null */
        fun parse(text: String?): DotDate? {
            val p = text.orEmpty().split('-').map { it.toIntOrNull() ?: return null }
            if (p.size != 3 || p[1] !in 1..12 || p[2] !in 1..31) return null
            return DotDate(p[0], p[1], p[2])
        }
    }
}

/** 달력. 흰 원이 고른 날, 하늘색 점이 오늘 */
class DotCalendarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val title = DotTextView(context)
    private val previous: View
    private val next: View
    private val body = LinearLayout(context)
    private val week = resources.getStringArray(R.array.jm_week)
    private var year: Int
    private var month: Int

    /** 고를 수 있는 처음과 끝. 없으면 null */
    var minDate: DotDate? = null
        set(value) { field = value; render() }
    var maxDate: DotDate? = null
        set(value) { field = value; render() }
    var onDateChange: ((DotDate) -> Unit)? = null
    var date: DotDate? = null
        set(value) {
            field = value
            if (value != null) { year = value.year; month = value.month }
            render()
        }

    init {
        val today = DotDate.today()
        year = today.year
        month = today.month
        orientation = VERTICAL
        body.orientation = VERTICAL
        title.pitch = context.dpi(4).toFloat()
        previous = roundButton(context, "back", R.string.jm_prev_month) { turn(-1) }
        next = roundButton(context, "forward", R.string.jm_next_month) { turn(1) }
        val head = LinearLayout(context)
        head.gravity = Gravity.CENTER_VERTICAL
        val size = context.dpi(48)
        val holder = android.widget.FrameLayout(context)
        holder.addView(title, android.widget.FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL))
        head.addView(holder, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        head.addView(previous, LayoutParams(size, size))
        head.addView(next, LayoutParams(size, size).apply { marginStart = context.dpi(6) })
        addView(head, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(body, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dpi(12) })
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotCalendarView, defStyleAttr, 0)
        date = DotDate.parse(a.getString(R.styleable.DotCalendarView_jmDate))
        a.recycle()
    }

    private fun turn(by: Int) {
        val c = GregorianCalendar(year, month - 1 + by, 1)
        year = c.get(Calendar.YEAR)
        month = c.get(Calendar.MONTH) + 1
        render()
    }

    private fun cell(text: String) = TextView(context).apply {
        this.text = text
        gravity = Gravity.CENTER
        textSize = 14f
    }

    private fun render() {
        val first = GregorianCalendar(year, month - 1, 1)
        val count = first.getActualMaximum(Calendar.DAY_OF_MONTH)
        val lead = first.get(Calendar.DAY_OF_WEEK) - 1
        val today = DotDate.today()
        title.text = String.format(Locale.US, "%d.%02d", year, month)
        title.contentDescription = context.getString(R.string.jm_month, year, month)
        val low = minDate
        val high = maxDate
        usable(previous, low == null || DotDate(year, month, 1) > low)
        usable(next, high == null || DotDate(year, month, count) < high)
        body.removeAllViews()
        val names = LinearLayout(context)
        for (name in week) names.addView(cell(name).apply {
            textSize = 13f
            setTextColor(context.getColor(R.color.jm_text_2))
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LayoutParams(0, context.dpi(32), 1f))
        body.addView(names)
        var row = LinearLayout(context)
        for (slot in 0 until (lead + count + 6) / 7 * 7) {
            if (slot % 7 == 0) {
                row = LinearLayout(context)
                body.addView(row)
            }
            val number = slot - lead + 1
            val view: View = if (number !in 1..count) View(context) else dayCell(DotDate(year, month, number), slot % 7, today)
            row.addView(view, LayoutParams(0, context.dpi(48), 1f))
        }
    }

    private fun dayCell(day: DotDate, weekday: Int, today: DotDate) = cell(day.day.toString()).apply {
        val low = minDate
        val high = maxDate
        val picked = day == date
        val spoken = context.getString(R.string.jm_day, day.month, day.day, week[weekday])
        contentDescription = if (day == today) spoken + ", " + context.getString(R.string.jm_today) else spoken
        isSelected = picked
        isEnabled = (low == null || day >= low) && (high == null || day <= high)
        alpha = if (isEnabled) 1f else 0.4f
        setTextColor(context.getColor(if (picked) R.color.jm_bg else R.color.jm_text))
        background = DayDrawable(context, picked, day == today)
        setOnClickListener {
            if (day != date) {
                date = day
                onDateChange?.invoke(day)
            }
        }
    }

    private fun usable(view: View, usable: Boolean) {
        view.isEnabled = usable
        view.alpha = if (usable) 1f else 0.4f
    }
}

private class DayDrawable(context: Context, private val picked: Boolean, private val today: Boolean) : Drawable() {
    private val density = context.resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pickedColor = context.getColor(R.color.jm_text)
    private val todayColor = context.getColor(R.color.jm_accent)

    override fun draw(canvas: Canvas) {
        val x = bounds.exactCenterX()
        val y = bounds.exactCenterY()
        if (picked) {
            fill.color = pickedColor
            canvas.drawCircle(x, y, min(bounds.width() / 2f, 22 * density), fill)
        }
        if (today) {
            fill.color = todayColor
            canvas.drawCircle(x, y + 14 * density, 3 * density, fill)
        }
    }

    override fun setAlpha(alpha: Int) { fill.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { fill.colorFilter = colorFilter }

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/** 시와 분 고르기 */
class DotTimePicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val hourText = DotTextView(context)
    private val minuteText = DotTextView(context)
    private val minuteStep: Int
    var onTimeChange: ((Int, Int) -> Unit)? = null
    var hour = 0
        private set
    var minute = 0
        private set

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotTimePicker, defStyleAttr, 0)
        minuteStep = a.getInt(R.styleable.DotTimePicker_jmMinuteStep, 5).coerceIn(1, 30)
        val start = a.getString(R.styleable.DotTimePicker_jmTime).orEmpty().split(':').map { it.toIntOrNull() ?: 0 }
        a.recycle()
        val colon = DotTextView(context)
        colon.pitch = context.dpi(9).toFloat()
        colon.onColor = context.getColor(R.color.jm_accent)
        colon.text = ":"
        colon.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(column(hourText, R.string.jm_hour_up, R.string.jm_hour_down) { turn(it, 0) })
        addView(colon, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            marginStart = context.dpi(18)
            marginEnd = context.dpi(18)
        })
        addView(column(minuteText, R.string.jm_minute_up, R.string.jm_minute_down) { turn(0, it) })
        setTime(start.getOrElse(0) { 0 }, start.getOrElse(1) { 0 })
    }

    private fun column(text: DotTextView, up: Int, down: Int, turn: (Int) -> Unit) = LinearLayout(context).apply {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        text.pitch = context.dpi(9).toFloat()
        text.showGrid = true
        text.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        val button = LayoutParams(context.dpi(72), context.dpi(48))
        addView(roundButton(context, "up-small", up) { turn(1) }, button)
        addView(text, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dpi(14)
            bottomMargin = context.dpi(14)
        })
        addView(roundButton(context, "down", down) { turn(-1) }, LayoutParams(context.dpi(72), context.dpi(48)))
    }

    private fun turn(hours: Int, minutes: Int) {
        val m = when {
            minutes > 0 -> minute / minuteStep * minuteStep + minuteStep
            minutes < 0 -> (minute + minuteStep - 1) / minuteStep * minuteStep - minuteStep
            else -> minute
        }
        setTime(Math.floorMod(hour + hours, 24), Math.floorMod(m, 60))
        onTimeChange?.invoke(hour, minute)
    }

    fun setTime(hour: Int, minute: Int) {
        this.hour = hour.coerceIn(0, 23)
        this.minute = minute.coerceIn(0, 59)
        hourText.text = String.format(Locale.US, "%02d", this.hour)
        minuteText.text = String.format(Locale.US, "%02d", this.minute)
    }
}
