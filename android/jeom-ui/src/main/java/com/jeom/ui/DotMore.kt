// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.animation.ValueAnimator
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
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RatingBar
import kotlin.math.ceil
import kotlin.math.min

/** 계기판. 가운데에 DotTextView를 겹쳐 쓰세요. */
class DotGaugeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val count: Int
    private val radius: Int
    private val limit: Float
    private var shown = 0f
    var value = 0f
        set(value) {
            val from = shown
            field = value
            animateDots(420) { shown = from + (value - from) * it; show(DotCore.gauge(shown, limit, count, radius)) }
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotGaugeView, defStyleAttr, 0)
        count = a.getInt(R.styleable.DotGaugeView_jmCount, 41).coerceAtLeast(2)
        radius = a.getInt(R.styleable.DotGaugeView_jmRadius, 11)
        limit = a.getFloat(R.styleable.DotGaugeView_jmMax, 100f)
        value = a.getFloat(R.styleable.DotGaugeView_jmValue, 0f)
        a.recycle()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = ProgressBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, limit, value)
    }
}

/** 이름으로 만드는 프로필 그림 */
class DotAvatarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    var accent = false
        set(value) { field = value; update() }
    var name: String = ""
        set(value) { field = value; update() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotAvatarView, defStyleAttr, 0)
        accent = a.getBoolean(R.styleable.DotAvatarView_jmAccent, false)
        name = a.getString(R.styleable.DotAvatarView_jmName).orEmpty()
        a.recycle()
    }

    private fun update() {
        contentDescription = name
        show(DotCore.avatar(name, accent))
    }
}

/** 소리 파형. 녹음 중에는 values를 계속 바꿔 주세요. */
class DotWaveView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val rows: Int
    var values: FloatArray = FloatArray(0)
        set(value) { field = value; show(DotCore.wave(value, rows, played)) }

    /** 재생 위치(열 번호). 없으면 -1 */
    var played = -1
        set(value) { field = value; show(DotCore.wave(values, rows, value)) }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotWaveView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotWaveView_jmRows, 9)
        played = a.getInt(R.styleable.DotWaveView_jmMarkIndex, -1)
        values = parseValues(a.getString(R.styleable.DotWaveView_jmValues))
        a.recycle()
    }
}

/** 비밀번호 자릿수 표시. 실제 번호는 받지도 저장하지도 않습니다. */
class DotPinView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    /** 자릿수 */
    var length = 4
        set(value) { field = value.coerceAtLeast(1); filled = min(filled, field) }
    var filled = 0
        set(value) { field = value.coerceIn(0, length); update() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotPinView, defStyleAttr, 0)
        length = a.getInt(R.styleable.DotPinView_jmCount, 4)
        a.recycle()
        accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
        update()
    }

    private fun update() {
        contentDescription = context.getString(R.string.jm_pin, length, filled)
        show(DotCore.pin(filled, length))
    }
}

/** 별점. jmIcon으로 다른 아이콘도 쓸 수 있습니다. */
class DotRatingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val count: Int
    private val iconName: String

    /** true면 보여 주기만 합니다. */
    var readOnly = false
        set(value) { field = value; isFocusable = !value }
    var onRatingChange: ((Int) -> Unit)? = null
    var rating = 0
        set(value) {
            field = value.coerceIn(0, count)
            show(DotCore.rating(iconName, field, count))
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotRatingView, defStyleAttr, 0)
        count = a.getInt(R.styleable.DotRatingView_jmCount, 5)
        iconName = a.getString(R.styleable.DotRatingView_jmIcon) ?: "star"
        readOnly = a.getBoolean(R.styleable.DotRatingView_jmReadOnly, false)
        rating = a.getInt(R.styleable.DotRatingView_jmRating, 0)
        a.recycle()
        minimumHeight = dp(48f).toInt()
    }

    private fun choose(next: Int): Boolean {
        if (readOnly || !isEnabled) return false
        val before = rating
        rating = next
        if (rating != before) { cue(if (rating > 0) DotSound.Fx.LIKE else DotSound.Fx.OFF); onRatingChange?.invoke(rating) }
        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (readOnly || !isEnabled) return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                val length = shapeWidth * drawPitch
                if (length > 0f) choose(ceil((event.x - originX) / length * count).toInt().coerceIn(1, count))
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val handled = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> choose(rating + 1)
            KeyEvent.KEYCODE_DPAD_LEFT -> choose(rating - 1)
            else -> false
        }
        return handled || super.onKeyDown(keyCode, event)
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = RatingBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0f, count.toFloat(), rating.toFloat())
        if (!readOnly && isEnabled) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
        }
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean = when (action) {
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> choose(rating + 1)
        AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> choose(rating - 1)
        else -> super.performAccessibilityAction(action, arguments)
    }
}

/** 전광판. 누르면 멈추고 다시 누르면 흐릅니다. */
class DotMarqueeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private var source = DotShape(0, 7)
    private var shift = 0
    var running = true
        private set
    var text: String = ""
        set(value) {
            field = value
            source = DotCore.text(value)
            shift = 0
            contentDescription = value
            show(DotCore.marquee(source, cols, shift))
        }
    private val tick = object : Runnable {
        override fun run() {
            val animate = android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()
            if (!running || !animate || !isShown) return
            shift = (shift + 1) % (source.w + cols)
            show(DotCore.marquee(source, cols, shift))
            postOnAnimationDelayed(this, 80)
        }
    }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotMarqueeView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotMarqueeView_jmCols, 48).coerceAtLeast(1)
        text = a.getString(R.styleable.DotMarqueeView_android_text).orEmpty()
        a.recycle()
        isClickable = true
        isFocusable = true
        minimumHeight = dp(48f).toInt()
    }

    override fun performClick(): Boolean {
        running = !running
        restart(running)
        super.performClick()
        return true
    }

    private fun restart(play: Boolean) {
        removeCallbacks(tick)
        if (play) postOnAnimation(tick)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        restart(isVisible && running)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}

/** 체크박스와 라디오 버튼의 7×7 도트 그림 */
class DotCheckDrawable(context: Context, private val round: Boolean) : Drawable() {
    private val pitch = 30f / 7f * context.resources.displayMetrics.density
    private val offColor = context.getColor(R.color.jm_control)
    private val litColor = context.getColor(R.color.jm_accent)
    private val markColor = context.getColor(R.color.jm_text)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = pitch * DotCore.RATIO
    }
    private val offShape = DotCore.check(false, round)
    private val onShape = DotCore.check(true, round)
    private var checked = false
    private var dotAlpha = 255

    override fun getIntrinsicWidth() = ceil(pitch * 7).toInt()
    override fun getIntrinsicHeight() = ceil(pitch * 7).toInt()
    override fun isStateful() = true

    override fun onStateChange(state: IntArray): Boolean {
        val next = android.R.attr.state_checked in state
        if (next == checked) return false
        checked = next
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        val shape = if (checked) onShape else offShape
        drawDots(canvas, shape.ctl, offColor)
        drawDots(canvas, shape.sky, litColor)
        drawDots(canvas, shape.on, markColor)
    }

    private fun drawDots(canvas: Canvas, dots: Dots, color: Int) {
        paint.color = color
        paint.alpha = dotAlpha
        for (i in 0 until dots.size step 2) {
            canvas.drawPoint(bounds.left + (dots.data[i] + 0.5f) * pitch, bounds.top + (dots.data[i + 1] + 0.5f) * pitch, paint)
        }
    }

    override fun setAlpha(alpha: Int) { dotAlpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/** 도트 체크박스. 쓰는 법은 일반 CheckBox와 같습니다. */
@SuppressLint("AppCompatCustomView")
class DotCheckBox @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : CheckBox(context, attrs) {
    init { useDots(this, false) }

    override fun performClick(): Boolean {
        val handled = super.performClick()
        cue(if (isChecked) DotSound.Fx.ON else DotSound.Fx.OFF)
        return handled
    }
}

/** 도트 라디오 버튼. RadioGroup 안에서 그대로 씁니다. */
@SuppressLint("AppCompatCustomView")
class DotRadioButton @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : RadioButton(context, attrs) {
    init { useDots(this, true) }

    override fun performClick(): Boolean {
        if (!isChecked) cue(DotSound.Fx.SELECT)
        return super.performClick()
    }
}

private fun useDots(button: android.widget.CompoundButton, round: Boolean) {
    val density = button.resources.displayMetrics.density
    button.buttonDrawable = DotCheckDrawable(button.context, round)
    button.setPaddingRelative((14 * density).toInt(), 0, 0, 0)
    button.minHeight = (48 * density).toInt()
    button.setTextColor(button.context.getColor(R.color.jm_text))
}

/** 수량 고르기 */
class DotStepper @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val low: Int
    private val high: Int
    private val number: DotTextView
    private val minus: View
    private val plus: View
    var onValueChange: ((Int) -> Unit)? = null
    var value = 0
        set(value) {
            field = value.coerceIn(low, high)
            number.text = field.toString()
            setUsable(minus, field > low)
            setUsable(plus, field < high)
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotStepper, defStyleAttr, 0)
        low = a.getFloat(R.styleable.DotStepper_jmMin, 0f).toInt()
        high = a.getFloat(R.styleable.DotStepper_jmMax, 99f).toInt()
        val start = a.getFloat(R.styleable.DotStepper_jmValue, low.toFloat()).toInt()
        a.recycle()
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundResource(R.drawable.jm_stepper)
        val pad = dp(4)
        setPadding(pad, pad, pad, pad)
        minus = button("minus", R.string.jm_minus, -1)
        number = DotTextView(context)
        number.pitch = dp(5).toFloat()
        number.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        plus = button("plus", R.string.jm_plus, 1)
        addView(minus, LayoutParams(dp(48), dp(48)))
        // 자릿수가 바뀌어도 단추가 움직이지 않도록 폭을 고정
        val middle = android.widget.FrameLayout(context)
        middle.addView(number, android.widget.FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        addView(middle, LayoutParams(dp(72), dp(48)))
        addView(plus, LayoutParams(dp(48), dp(48)))
        value = start
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun button(icon: String, label: Int, step: Int) = ImageButton(context).apply {
        setBackgroundResource(R.drawable.jm_btn_soft)
        setImageDrawable(DotIconDrawable(context, icon))
        contentDescription = context.getString(label)
        setOnClickListener {
            val before = value
            value += step
            if (value != before) { cue(DotSound.Fx.TICK); onValueChange?.invoke(value) }
        }
    }

    private fun setUsable(view: View, usable: Boolean) {
        view.isEnabled = usable
        view.alpha = if (usable) 1f else 0.4f
    }
}

/** 아이콘을 Drawable로 쓸 때. 버튼, 메뉴, TextView 옆 그림에 넣습니다. */
class DotIconDrawable @JvmOverloads constructor(
    context: Context, name: String, color: Int = context.getColor(R.color.jm_text), pitchDp: Float = 2.4f,
) : Drawable() {
    private val pitch = pitchDp * context.resources.displayMetrics.density
    private val dots = DotCore.icon(name).on
    private val ratio = DotCore.smallRatio(name)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    init { paint.color = color }

    override fun getIntrinsicWidth() = ceil(pitch * 9).toInt()
    override fun getIntrinsicHeight() = ceil(pitch * 9).toInt()

    override fun draw(canvas: Canvas) {
        val p = min(bounds.width(), bounds.height()) / 9f
        paint.strokeWidth = p * ratio
        for (i in 0 until dots.size step 2) {
            canvas.drawPoint(bounds.left + (dots.data[i] + 0.5f) * p, bounds.top + (dots.data[i + 1] + 0.5f) * p, paint)
        }
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
