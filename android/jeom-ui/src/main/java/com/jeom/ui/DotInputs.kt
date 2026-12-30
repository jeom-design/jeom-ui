// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.os.SystemClock
import android.util.AttributeSet
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.SeekBar
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

private fun View.click() = performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)

/** 컴포넌트의 소리 신호. DotSound가 켜져 있을 때만 납니다. */
internal fun View.cue(fx: DotSound.Fx) = DotSound.cue(context, fx, this)

/** 화면 읽기 프로그램에서 값을 올리고 내릴 수 있게 합니다. */
private fun AccessibilityNodeInfo.adjustable(min: Float, max: Float, value: Float) {
    className = SeekBar::class.java.name
    rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, min, max, value)
    addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
}

/** 돌리는 다이얼. 가운데를 축으로 돌리면 한 칸마다 진동이 옵니다. */
class DotDial @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private var lastAngle = 0f
    private var turned = 0f
    val min: Float
    val max: Float
    val step: Float

    /** (값, 사용자가 움직였는지) */
    var onValueChange: ((Float, Boolean) -> Unit)? = null
    private var current = 0f
    var value: Float
        get() = current
        set(next) { update(next, false) }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotDial, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotDial_jmRadius, 13).coerceAtLeast(8)
        min = a.getFloat(R.styleable.DotDial_jmMin, 0f)
        max = a.getFloat(R.styleable.DotDial_jmMax, 100f)
        step = a.getFloat(R.styleable.DotDial_jmStep, 1f)
        current = a.getFloat(R.styleable.DotDial_jmValue, min).coerceIn(min, max)
        a.recycle()
        isFocusable = true
        render()
    }

    /** 끝에 닿은 소리는 다시 잡을 때까지 한 번만 */
    private var atEnd = false
    private val fraction get() = if (max > min) (current - min) / (max - min) else 0f

    private fun render() = show(DotShapes.dial(fraction, radius))

    private fun update(next: Float, fromUser: Boolean): Boolean {
        val past = (current <= min && next < min) || (current >= max && next > max)
        if (fromUser && past && !atEnd) cue(DotSound.Fx.LIMIT)
        atEnd = past
        val snapped = (min + ((next - min) / step).roundToInt() * step).coerceIn(min, max)
        if (snapped == current) return false
        current = snapped
        if (fromUser) { click(); cue(DotSound.Fx.TICK) }
        render()
        onValueChange?.invoke(current, fromUser)
        return true
    }

    private fun angle(event: MotionEvent) = (atan2(dotY(event) - radius, dotX(event) - radius) / (2 * PI)).toFloat()

    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable("super", super.onSaveInstanceState())
        putFloat("value", value)
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable("super"))
        value = bundle.getFloat("value")
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                lastAngle = angle(event)
                atEnd = false
                turned = fraction
            }
            MotionEvent.ACTION_MOVE -> {
                // 가운데를 지날 때 값이 튀지 않도록, 움직인 만큼만 더합니다
                val now = angle(event)
                var delta = now - lastAngle
                if (delta > 0.5f) delta -= 1f
                if (delta < -0.5f) delta += 1f
                lastAngle = now
                val raw = turned + delta / 0.75f
                turned = raw.coerceIn(0f, 1f)
                update(min + raw * (max - min), true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> Unit
            else -> return super.onTouchEvent(event)
        }
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> { if (event.repeatCount == 0) atEnd = false; update(value + step, true); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { if (event.repeatCount == 0) atEnd = false; update(value - step, true); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.adjustable(min, max, value)
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        val jump = max(step, (max - min) / 20f)
        return when (action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> isEnabled && update(value + jump, true)
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> isEnabled && update(value - jump, true)
            else -> super.performAccessibilityAction(action, arguments)
        }
    }
}

/** 굴려서 고르는 휠. 항목은 짧은 글자(숫자, 두세 글자 낱말)가 좋습니다. */
class DotWheelPicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private var cols = 0
    private var position = 0f
    private var startY = 0f
    private var startPosition = 0f
    private var moved = false
    private var velocity: VelocityTracker? = null

    /** 사용자가 골랐을 때만 불립니다. */
    var onSelect: ((Int) -> Unit)? = null
    var items: List<String> = emptyList()
        set(value) {
            field = value
            // 양옆 표시 자리까지. 폭은 가장 긴 항목에 맞춥니다
            cols = (value.maxOfOrNull { DotCore.text(it).w } ?: 0) + 8
            selected = selected
        }
    var selected = 0
        set(value) {
            field = value.coerceIn(0, max(0, items.size - 1))
            position = field.toFloat()
            render()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotWheelPicker, defStyleAttr, 0)
        items = splitItems(a.getString(R.styleable.DotWheelPicker_jmItems))
        selected = a.getInt(R.styleable.DotWheelPicker_jmSelected, 0)
        a.recycle()
        isFocusable = true
        isClickable = true
    }

    private fun render() {
        if (items.isNotEmpty()) show(DotShapes.wheel(items, position, cols))
    }

    /** 한 칸 넘어갈 때마다 눈금 소리를 냅니다. */
    private fun roll(to: Float) {
        if (to.roundToInt() != position.roundToInt()) cue(DotSound.Fx.TICK)
        position = to
    }

    private fun settle(to: Int): Boolean {
        if (items.isEmpty()) return false
        val target = to.coerceIn(0, items.size - 1)
        val before = selected
        val from = position
        // selected를 바로 바꾸면 그림이 튀므로 움직인 뒤에 맞춥니다
        animateDots(220) { f ->
            roll(from + (target - from) * f)
            render()
            if (f >= 1f && selected != target) {
                selected = target
                click()
                onSelect?.invoke(target)
            }
        }
        return target != before
    }

    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable("super", super.onSaveInstanceState())
        putInt("selected", selected)
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable("super"))
        selected = bundle.getInt("selected")
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled || items.isEmpty()) return false
        val row = DotShapes.wheelRow(items) * drawPitch
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                stopDots()
                startY = event.y
                startPosition = position
                moved = false
                velocity = VelocityTracker.obtain()
            }
            MotionEvent.ACTION_MOVE -> {
                if (abs(event.y - startY) > dp(6f)) moved = true
                if (moved && row > 0f) {
                    roll((startPosition - (event.y - startY) / row).coerceIn(-0.4f, items.size - 0.6f))
                    render()
                }
            }
            MotionEvent.ACTION_UP -> {
                velocity?.addMovement(event)
                velocity?.computeCurrentVelocity(1000)
                val fling = if (row > 0f) (velocity?.yVelocity ?: 0f) / row * 0.12f else 0f
                release()
                if (moved) settle((position - fling).roundToInt()) else performTap(event.y)
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                release()
                settle(position.roundToInt())
                return true
            }
        }
        velocity?.addMovement(event)
        return true
    }

    /** 위나 아래 항목을 누르면 그 항목으로 갑니다. */
    private fun performTap(y: Float) {
        val third = height / 3f
        settle(selected + if (y < third) -1 else if (y > third * 2) 1 else 0)
        performClick()
    }

    private fun release() {
        velocity?.recycle()
        velocity = null
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_DOWN -> if (selected < items.size - 1) { settle(selected + 1); return true }
            KeyEvent.KEYCODE_DPAD_UP -> if (selected > 0) { settle(selected - 1); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = NumberPicker::class.java.name
        info.text = items.getOrNull(selected)
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean = when (action) {
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> isEnabled && settle(selected + 1)
        AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> isEnabled && settle(selected - 1)
        else -> super.performAccessibilityAction(action, arguments)
    }
}

/** 밀어서 확인. 결제, 전원 끄기처럼 잘못 누르면 안 되는 일에 씁니다. */
class DotSlideButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private val cols: Int
    private var fraction = 0f
    private var frame = 0
    private var grab = -1f
    override val interval get() = 220L
    var confirmed = false
        private set
    var onConfirm: (() -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSlideButton, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotSlideButton_jmCols, 52).coerceAtLeast(24)
        a.recycle()
        isFocusable = true
        isClickable = true
        minimumHeight = dp(56f).toInt()
        render()
    }

    private fun render() = show(DotShapes.slide(fraction, cols, frame, confirmed))

    override fun onTick() {
        if (grab >= 0f || confirmed) return
        frame = (frame + 1) % 5
        render()
    }

    private fun confirm() {
        if (confirmed) return
        confirmed = true
        fraction = 1f
        running = false
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        cue(DotSound.Fx.HOLD)
        contentDescription?.let { announce(context.getString(R.string.jm_confirmed, it)) }
        render()
        onConfirm?.invoke()
    }

    private fun announce(text: CharSequence) {
        @Suppress("DEPRECATION")
        announceForAccessibility(text)
    }

    /** 처음으로 되돌립니다. */
    fun reset() {
        confirmed = false
        running = true
        val from = fraction
        animateDots(220) { fraction = from * (1 - it); render() }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled || confirmed) return false
        val x = dotX(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // 손잡이를 잡아야 시작합니다. 중간을 눌러서는 넘어가지 않습니다
                if (x > 13f) return false
                parent?.requestDisallowInterceptTouchEvent(true)
                grab = max(0f, x)
            }
            MotionEvent.ACTION_MOVE -> if (grab >= 0f) {
                fraction = ((x - grab) / (cols - 11)).coerceIn(0f, 1f)
                render()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                grab = -1f
                if (fraction > 0.92f && event.actionMasked == MotionEvent.ACTION_UP) confirm() else reset()
            }
        }
        return true
    }

    /** 키보드의 Enter와 화면 읽기 프로그램의 두 번 누르기 */
    override fun performClick(): Boolean {
        super.performClick()
        if (isEnabled) confirm()
        return true
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = Button::class.java.name
    }
}

/**
 * 패턴 잠금. 입력한 순서만 넘기고 저장하지 않습니다.
 * 손으로 그리기 어려운 사람을 위해 DotKeypad를 함께 제공하세요.
 */
class DotPatternLock @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val path = ArrayList<Int>()
    private var drawing = false
    private val clearLater = Runnable { clear() }

    /** 점 번호 0~8(왼쪽 위부터). 네 개 이상 이었을 때만 불립니다. */
    var onPattern: ((List<Int>) -> Unit)? = null

    /** 네 개보다 적게 이었을 때 */
    var onTooShort: (() -> Unit)? = null

    init {
        if (contentDescription == null) contentDescription = context.getString(R.string.jm_pattern)
        render()
    }

    private fun render(x: Float = -1f, y: Float = -1f) = show(DotShapes.pattern(path, x, y))

    fun clear() {
        removeCallbacks(clearLater)
        path.clear()
        drawing = false
        render()
    }

    /** 틀렸을 때 좌우로 흔들고 지웁니다. */
    fun showError() {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        cue(DotSound.Fx.ERROR)
        if (motionOn()) {
            translationX = 0f
            animate().translationX(dp(8f)).setDuration(60).withEndAction {
                animate().translationX(-dp(8f)).setDuration(80).withEndAction {
                    animate().translationX(0f).setDuration(60).start()
                }.start()
            }.start()
        }
        removeCallbacks(clearLater)
        postDelayed(clearLater, 500)
    }

    private fun touch(x: Float, y: Float) {
        for (i in 0 until 9) {
            val dx = x - (3 + i % 3 * 8)
            val dy = y - (3 + i / 3 * 8)
            if (dx * dx + dy * dy > 10f || i in path) continue
            // 사이에 놓인 점도 함께 잇습니다
            path.lastOrNull()?.let { last ->
                val between = (last + i) / 2
                val straight = (last % 3 + i % 3) % 2 == 0 && (last / 3 + i / 3) % 2 == 0
                if (straight && between != last && between !in path) path.add(between)
            }
            path.add(i)
            click()
            cue(DotSound.Fx.KEY)
            return
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                clear()
                drawing = true
                touch(dotX(event), dotY(event))
                render()
            }
            MotionEvent.ACTION_MOVE -> if (drawing) {
                // 빠르게 그어도 놓치지 않도록 지나온 위치까지 봅니다
                for (h in 0 until event.historySize) {
                    touch((event.getHistoricalX(h) - originX) / drawPitch - 0.5f, (event.getHistoricalY(h) - originY) / drawPitch - 0.5f)
                }
                val x = dotX(event)
                val y = dotY(event)
                touch(x, y)
                render(x.coerceIn(0f, 22f), y.coerceIn(0f, 22f))
            }
            MotionEvent.ACTION_UP -> {
                drawing = false
                render()
                if (path.size >= 4) onPattern?.invoke(path.toList())
                else if (path.isNotEmpty()) {
                    onTooShort?.invoke()
                    postDelayed(clearLater, 400)
                }
            }
            MotionEvent.ACTION_CANCEL -> clear()
        }
        return true
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(clearLater)
        super.onDetachedFromWindow()
    }
}

/** 숫자 키패드. 위에 자릿수 표시가 붙습니다. 번호는 onComplete로만 넘기고 기록하지 않습니다. */
class DotKeypad @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val digits = StringBuilder()
    private val pin: DotPinView
    private val length: Int
    var onComplete: ((String) -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotKeypad, defStyleAttr, 0)
        length = a.getInt(R.styleable.DotKeypad_jmCount, 4).coerceIn(1, 12)
        a.recycle()
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        pin = DotPinView(context)
        pin.pitch = context.dpi(8).toFloat()
        pin.length = length
        addView(pin, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { bottomMargin = context.dpi(28) })
        for (row in listOf("123", "456", "789", " 0<")) {
            val line = LinearLayout(context)
            for (key in row) line.addView(key(key), LayoutParams(0, context.dpi(60), 1f).apply {
                val gap = context.dpi(4)
                setMargins(gap, gap, gap, gap)
            })
            addView(line, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        }
    }

    private fun key(key: Char): View {
        if (key == ' ') return View(context)
        if (key == '<') return roundButton(context, "back", R.string.jm_delete) { delete() }
        val number = DotTextView(context)
        number.pitch = context.dpi(3).toFloat()
        number.text = key.toString()
        number.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        return FrameLayout(context).apply {
            setBackgroundResource(R.drawable.jm_btn_soft)
            isFocusable = true
            contentDescription = key.toString()
            addView(number, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
            setOnClickListener { press(key) }
        }
    }

    private fun press(key: Char) {
        if (!isEnabled || digits.length >= length) return
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        cue(DotSound.Fx.KEY)
        digits.append(key)
        pin.filled = digits.length
        if (digits.length == length) {
            val code = digits.toString()
            // 마지막 점이 켜진 모습을 보여 준 뒤에 넘깁니다
            postDelayed({ onComplete?.invoke(code) }, 120)
        }
    }

    private fun delete() {
        if (digits.isEmpty()) return
        cue(DotSound.Fx.DELETE)
        digits.setLength(digits.length - 1)
        pin.filled = digits.length
    }

    fun clear() {
        digits.setLength(0)
        pin.filled = 0
    }
}

/** 조이스틱. 놓으면 가운데로 돌아옵니다. */
class DotJoystick @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private var held = false
    var stickX = 0f
        private set
    var stickY = 0f
        private set

    /** 오른쪽과 아래가 +, -1~1 */
    var onMove: ((Float, Float) -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotJoystick, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotJoystick_jmRadius, 12).coerceAtLeast(9)
        a.recycle()
        isFocusable = true
        render()
    }

    private fun render() = show(DotShapes.joystick(stickX, stickY, radius, held))

    private fun move(x: Float, y: Float) {
        val length = sqrt(x * x + y * y)
        val shrink = if (length > 1f) 1f / length else 1f
        stickX = x * shrink
        stickY = y * shrink
        render()
        onMove?.invoke(stickX, stickY)
    }

    private fun release() {
        held = false
        val x = stickX
        val y = stickY
        animateDots(160) {
            stickX = x * (1 - it)
            stickY = y * (1 - it)
            render()
        }
        onMove?.invoke(0f, 0f)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                held = true
                val reach = radius - 4f
                move((dotX(event) - radius) / reach, (dotY(event) - radius) / reach)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> release()
        }
        return true
    }

    private fun direction(keyCode: Int): Pair<Float, Float>? = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_RIGHT -> 1f to 0f
        KeyEvent.KEYCODE_DPAD_LEFT -> -1f to 0f
        KeyEvent.KEYCODE_DPAD_DOWN -> 0f to 1f
        KeyEvent.KEYCODE_DPAD_UP -> 0f to -1f
        else -> null
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val (x, y) = direction(keyCode) ?: return super.onKeyDown(keyCode, event)
        if (!isEnabled) return false
        held = true
        if (event.repeatCount == 0) move(x, y)
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (direction(keyCode) == null) return super.onKeyUp(keyCode, event)
        release()
        return true
    }
}

/** 이퀄라이저. 값은 -1~1 */
class DotEqualizer @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val rows: Int
    private val title: CharSequence?
    var labels: List<String> = emptyList()
        set(value) { field = value; render() }
    var values: FloatArray = FloatArray(0)
        set(value) { field = value.copyOf(); picked = picked.coerceIn(0, max(0, value.size - 1)); render() }

    /** 지금 고른 대역. 하늘색으로 보입니다. */
    var picked = 0
        private set

    /** (대역 번호, 값) */
    var onBandChange: ((Int, Float) -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotEqualizer, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotEqualizer_jmRows, 17).coerceAtLeast(5) or 1
        title = contentDescription
        labels = splitItems(a.getString(R.styleable.DotEqualizer_jmLabels))
        values = parseValues(a.getString(R.styleable.DotEqualizer_jmValues))
        a.recycle()
        isFocusable = true
    }

    private fun render() {
        val band = labels.getOrElse(picked) { (picked + 1).toString() }
        val state = band + " " + ((values.getOrElse(picked) { 0f }) * 100).roundToInt()
        contentDescription = if (title.isNullOrEmpty()) state else "$title, $state"
        show(DotShapes.equalizer(values, rows, picked))
    }

    private fun change(band: Int, to: Float): Boolean {
        if (band !in values.indices) return false
        // 0 근처는 0에 붙습니다
        val next = if (abs(to) < 0.06f) 0f else to.coerceIn(-1f, 1f)
        val same = band == picked && next == values[band]
        picked = band
        values[band] = next
        render()
        if (!same) { cue(DotSound.Fx.TICK); onBandChange?.invoke(band, next) }
        return !same
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled || values.isEmpty()) return false
        val to = 1 - dotY(event) / (rows - 1) * 2
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                click()
                change(((dotX(event) - 1) / 6).roundToInt().coerceIn(0, values.size - 1), to)
            }
            MotionEvent.ACTION_MOVE -> change(picked, to)
        }
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled && values.isNotEmpty()) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> { change(picked, values[picked] + 0.125f); return true }
            KeyEvent.KEYCODE_DPAD_DOWN -> { change(picked, values[picked] - 0.125f); return true }
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (picked < values.size - 1) { picked++; render(); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> if (picked > 0) { picked--; render(); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (values.isEmpty()) return
        info.adjustable(-1f, 1f, values[picked])
        info.addAction(AccessibilityNodeInfo.AccessibilityAction(R.id.jm_action_next_band, context.getString(R.string.jm_next_band)))
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        if (values.isEmpty() || !isEnabled) return super.performAccessibilityAction(action, arguments)
        return when (action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> change(picked, values[picked] + 0.125f)
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> change(picked, values[picked] - 0.125f)
            R.id.jm_action_next_band -> { picked = (picked + 1) % values.size; render(); true }
            else -> super.performAccessibilityAction(action, arguments)
        }
    }
}

/** 길게 누르면 둘레가 차고, 다 차면 확인됩니다. */
class DotHoldButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val radius: Int
    private var startedAt = 0L
    private var fraction = 0f

    /** 채우는 데 걸리는 시간(ms) */
    var holdMillis = 1200L
    var icon = "lock"
        set(value) { field = value; render() }
    var onConfirm: (() -> Unit)? = null
    private val fill = object : Runnable {
        override fun run() {
            fraction = ((SystemClock.uptimeMillis() - startedAt).toFloat() / holdMillis).coerceIn(0f, 1f)
            render()
            if (fraction >= 1f) confirm() else postOnAnimation(this)
        }
    }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotHoldButton, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotHoldButton_jmRadius, 12).coerceAtLeast(8)
        icon = a.getString(R.styleable.DotHoldButton_jmIcon) ?: "lock"
        a.recycle()
        isFocusable = true
        isClickable = true
        minimumWidth = dp(64f).toInt()
        minimumHeight = dp(64f).toInt()
    }

    private fun render() = show(DotShapes.hold(fraction, icon, radius))

    private fun confirm() {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        cue(DotSound.Fx.HOLD)
        onConfirm?.invoke()
    }

    /** 처음 모습으로 */
    fun reset() {
        removeCallbacks(fill)
        val from = fraction
        animateDots(200) { fraction = from * (1 - it); render() }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                startedAt = SystemClock.uptimeMillis()
                fraction = 0f
                removeCallbacks(fill)
                postOnAnimation(fill)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (fraction < 1f) reset()
        }
        return true
    }

    /** 키보드와 화면 읽기 프로그램에서는 누르기 한 번이 확인입니다. */
    override fun performClick(): Boolean {
        super.performClick()
        if (isEnabled) {
            fraction = 1f
            render()
            confirm()
        }
        return true
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = Button::class.java.name
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(fill)
        super.onDetachedFromWindow()
    }
}

/** 손가락으로 점을 찍는 그림판. 아이콘을 만들어 tools/icons.txt에 넣을 수 있습니다. */
class DotEditor @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val rows: Int
    private val cells: BooleanArray
    private var paint = true
    private var last = -1
    var onChange: (() -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotEditor, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotEditor_jmCols, 9).coerceIn(3, 32)
        rows = a.getInt(R.styleable.DotEditor_jmRows, 9).coerceIn(3, 32)
        cells = BooleanArray(cols * rows)
        a.getString(R.styleable.DotEditor_jmIcon)?.let { stamp(it) }
        a.recycle()
        render()
    }

    private fun render() = show(DotShapes.editor(cells, cols))

    private fun stamp(name: String) {
        val dots = DotCore.icon(name).on
        for (k in 0 until dots.size step 2) set(dots.data[k].toInt(), dots.data[k + 1].toInt(), true)
    }

    private fun set(x: Int, y: Int, lit: Boolean) {
        if (x in 0 until cols && y in 0 until rows) cells[y * cols + x] = lit
    }

    /** 아이콘을 불러와 고칩니다. */
    fun load(icon: String) {
        cells.fill(false)
        stamp(icon)
        render()
    }

    fun clear() {
        cells.fill(false)
        render()
        onChange?.invoke()
    }

    /** '#'은 켜진 점, '.'은 꺼진 점. tools/icons.txt와 같은 모양 */
    fun toText() = (0 until rows).joinToString("\n") { y ->
        (0 until cols).joinToString("") { x -> if (cells[y * cols + x]) "#" else "." }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        val x = dotX(event).roundToInt()
        val y = dotY(event).roundToInt()
        val at = if (x in 0 until cols && y in 0 until rows) y * cols + x else -1
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (at < 0) return false
                parent?.requestDisallowInterceptTouchEvent(true)
                // 켜진 점에서 시작하면 지우개가 됩니다
                paint = !cells[at]
                last = -1
            }
            MotionEvent.ACTION_MOVE -> Unit
            else -> return true
        }
        if (at >= 0 && at != last) {
            last = at
            if (cells[at] != paint) {
                cells[at] = paint
                cue(DotSound.Fx.TICK)
                render()
                onChange?.invoke()
            }
        }
        return true
    }
}
