// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Checkable
import android.widget.SeekBar
import android.widget.Switch
import kotlin.math.roundToInt

/** 도트 스위치. 켜면 하늘색 */
class DotSwitch @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr), Checkable {
    private var on = false
    private var knobAt = 0f

    /** 사용자가 눌러서 바뀔 때만 불립니다. */
    var onCheckedChange: ((Boolean) -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSwitch, defStyleAttr, 0)
        on = a.getBoolean(R.styleable.DotSwitch_android_checked, false)
        a.recycle()
        isClickable = true
        isFocusable = true
        minimumWidth = dp(48f).toInt()
        minimumHeight = dp(48f).toInt()
        knobAt = if (on) 4f else 0f
        show(DotCore.knob(on))
    }

    override fun isChecked(): Boolean = on

    override fun setChecked(checked: Boolean) {
        if (on == checked) return
        on = checked
        val from = knobAt
        val to = if (checked) 4f else 0f
        animateDots(150) { knobAt = from + (to - from) * it; show(DotCore.knob(on, knobAt.roundToInt())) }
        sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
    }

    override fun toggle() { setChecked(!on) }

    override fun performClick(): Boolean {
        toggle()
        cue(if (on) DotSound.Fx.ON else DotSound.Fx.OFF)
        onCheckedChange?.invoke(on)
        super.performClick()
        return true
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = Switch::class.java.name
        info.isCheckable = true
        info.isChecked = on
    }

    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable("super", super.onSaveInstanceState())
        putBoolean("checked", on)
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable("super"))
        setChecked(bundle.getBoolean("checked"))
    }
}

/** 도트 슬라이더 */
class DotSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private val cols: Int
    val min: Float
    val max: Float
    val step: Float

    /** 값이 바뀔 때마다 (값, 사용자가 움직였는지) */
    var onValueChange: ((Float, Boolean) -> Unit)? = null
    private var current = 0f
    var value: Float
        get() = current
        set(next) = update(next, false)

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSlider, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotSlider_jmCols, 28).coerceAtLeast(2)
        min = a.getFloat(R.styleable.DotSlider_jmMin, 0f)
        max = a.getFloat(R.styleable.DotSlider_jmMax, 100f)
        step = a.getFloat(R.styleable.DotSlider_jmStep, 1f)
        current = a.getFloat(R.styleable.DotSlider_jmValue, min).coerceIn(min, max)
        a.recycle()
        isFocusable = true
        minimumHeight = dp(48f).toInt()
        render()
    }

    private fun render() = show(DotCore.slider(if (max > min) (value - min) / (max - min) else 0f, cols))

    /** 끝에 닿은 소리는 다시 잡을 때까지 한 번만 */
    private var atEnd = false

    private fun update(next: Float, fromUser: Boolean) {
        val past = (current <= min && next < min) || (current >= max && next > max)
        if (fromUser && past && !atEnd) cue(DotSound.Fx.LIMIT)
        atEnd = past
        val snapped = (min + ((next - min) / step).roundToInt() * step).coerceIn(min, max)
        if (snapped == current) return
        current = snapped
        if (fromUser) cue(DotSound.Fx.TICK)
        render()
        onValueChange?.invoke(value, fromUser)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { parent?.requestDisallowInterceptTouchEvent(true); atEnd = false }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> Unit
            else -> return super.onTouchEvent(event)
        }
        val length = shapeWidth * drawPitch
        if (length > 0f) update(min + (event.x - originX) / length * (max - min), true)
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
        info.className = SeekBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, min, max, value)
        if (isEnabled) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS)
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
        }
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        val jump = maxOf(step, (max - min) / 20f)
        if (isEnabled) when (action) {
            AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id -> {
                val next = arguments?.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, value) ?: return false
                update(next, true)
                return true
            }
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> { update(value + jump, true); return true }
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> { update(value - jump, true); return true }
        }
        return super.performAccessibilityAction(action, arguments)
    }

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
}
