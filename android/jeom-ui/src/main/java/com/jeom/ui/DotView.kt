// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.ceil
import kotlin.math.min

/**
 * 모든 도트 뷰의 바탕.
 * - 너비가 wrap_content면 jmPitch 간격 그대로 그리고, 자리가 모자라면 줄입니다.
 * - 너비가 match_parent이거나 고정값이면 그 너비에 맞춰 간격을 늘이거나 줄입니다.
 */
abstract class DotView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private var points = FloatArray(0)
    private var shape = DotShape(0, 0)
    private var defaultPitch = 5f
    private var animator: ValueAnimator? = null

    /** 점 사이 간격(px) */
    var pitch = 0f
        set(value) { field = value; requestLayout(); invalidate() }
    var offColor = 0
        set(value) { field = value; invalidate() }
    var controlColor = 0
        set(value) { field = value; invalidate() }
    var dimColor = 0
        set(value) { field = value; invalidate() }
    var onColor = 0
        set(value) { field = value; invalidate() }
    var accentColor = 0
        set(value) { field = value; invalidate() }

    /** 지금 그리는 간격(px). 배치가 끝난 뒤 정해집니다. */
    protected var drawPitch = 0f
        private set
    protected var originX = 0f
        private set
    protected val shapeWidth get() = shape.w
    protected open val dotRatio get() = DotCore.RATIO

    init {
        loadHangul(context)
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotView, defStyleAttr, 0)
        pitch = a.getDimension(R.styleable.DotView_jmPitch, dp(defaultPitch))
        offColor = a.getColor(R.styleable.DotView_jmOffColor, context.getColor(R.color.jm_dot_off))
        controlColor = a.getColor(R.styleable.DotView_jmControlColor, context.getColor(R.color.jm_control))
        dimColor = a.getColor(R.styleable.DotView_jmDimColor, context.getColor(R.color.jm_dot_dim))
        onColor = a.getColor(R.styleable.DotView_jmOnColor, context.getColor(R.color.jm_dot_on))
        accentColor = a.getColor(R.styleable.DotView_jmAccentColor, context.getColor(R.color.jm_accent))
        a.recycle()
    }

    protected fun dp(value: Float) = value * resources.displayMetrics.density

    /** 하위 뷰는 값이 바뀔 때마다 새 모양을 넘깁니다. */
    protected fun show(next: DotShape) {
        val resized = next.w != shape.w || next.h != shape.h
        shape = next
        if (resized) requestLayout()
        invalidate()
    }

    /**
     * 0~1로 움직이는 짧은 애니메이션. 화면에 없거나 기기에서 애니메이션을 껐으면 바로 1을 넘깁니다.
     */
    protected fun animateDots(millis: Long, onFrame: (Float) -> Unit) {
        animator?.cancel()
        val allowed = android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()
        if (!isAttachedToWindow || !isShown || !allowed) {
            onFrame(1f)
            return
        }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = millis
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { onFrame(it.animatedValue as Float) }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.end()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val padX = paddingLeft + paddingRight
        val padY = paddingTop + paddingBottom
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val availableWidth = (MeasureSpec.getSize(widthMeasureSpec) - padX).coerceAtLeast(0)
        var p = pitch
        if (shape.w > 0) {
            val fit = availableWidth.toFloat() / shape.w
            if (widthMode == MeasureSpec.EXACTLY) p = fit
            else if (widthMode == MeasureSpec.AT_MOST) p = min(p, fit)
        }
        if (shape.h > 0 && MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            p = min(p, (MeasureSpec.getSize(heightMeasureSpec) - padY).coerceAtLeast(0).toFloat() / shape.h)
        }
        drawPitch = p
        val w = maxOf(ceil(shape.w * p).toInt() + padX, suggestedMinimumWidth)
        val h = maxOf(ceil(shape.h * p).toInt() + padY, suggestedMinimumHeight)
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val p = drawPitch
        if (p <= 0f) return
        originX = paddingLeft + (width - paddingLeft - paddingRight - shape.w * p) / 2f
        val originY = paddingTop + (height - paddingTop - paddingBottom - shape.h * p) / 2f
        paint.strokeWidth = p * dotRatio
        drawDots(canvas, shape.off, offColor, p, originY)
        drawDots(canvas, shape.ctl, controlColor, p, originY)
        drawDots(canvas, shape.dim, dimColor, p, originY)
        drawDots(canvas, shape.on, onColor, p, originY)
        drawDots(canvas, shape.sky, accentColor, p, originY)
    }

    private fun drawDots(canvas: Canvas, dots: Dots, color: Int, p: Float, originY: Float) {
        if (dots.size == 0) return
        if (points.size < dots.size) points = FloatArray(dots.size)
        var i = 0
        while (i < dots.size) {
            points[i] = originX + (dots.data[i] + 0.5f) * p
            points[i + 1] = originY + (dots.data[i + 1] + 0.5f) * p
            i += 2
        }
        paint.color = color
        canvas.drawPoints(points, 0, dots.size, paint)
    }

    private companion object {
        const val HANGUL_BYTES = 11172 * 10

        fun loadHangul(context: Context) {
            if (DotCore.hangul != null) return
            val bytes = context.resources.openRawResource(R.raw.jeom_hangul).use { it.readBytes() }
            // 파일을 비워 두면 도트 한글 없이 동작합니다
            if (bytes.size == HANGUL_BYTES) DotCore.hangul = bytes
        }
    }
}

/** "1, 2, 3" → FloatArray */
internal fun parseValues(text: String?): FloatArray =
    text.orEmpty().split(',').mapNotNull { it.trim().toFloatOrNull() }.toFloatArray()
