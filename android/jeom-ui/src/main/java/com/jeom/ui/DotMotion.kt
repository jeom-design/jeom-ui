// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

private fun dots() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
}

/**
 * 점으로 덮었다가 걷어 내는 화면 전환.
 * DotTransition.run(root) { 화면 바꾸기 }
 */
object DotTransition {
    /** 흩어짐, 위에서 아래로, 가운데에서 바깥으로 */
    enum class Style { SCATTER, WIPE, CIRCLE }

    fun run(host: ViewGroup, style: Style = Style.WIPE, millis: Long = 560L, color: Int = host.context.getColor(R.color.jm_dot_dim), onCovered: () -> Unit) {
        host.cue(DotSound.Fx.SWIPE)
        if (!motionOn() || host.width == 0 || host.height == 0) {
            onCovered()
            return
        }
        val cover = Cover(host.width, host.height, 14 * host.resources.displayMetrics.density, style.ordinal, color)
        host.overlay.add(cover)
        var swapped = false
        fun swap() {
            if (!swapped) onCovered()
            swapped = true
        }
        ValueAnimator.ofFloat(0f, 2f).apply {
            duration = millis
            interpolator = null
            addUpdateListener {
                val t = it.animatedValue as Float
                if (t >= 1f) swap()
                cover.progress = t
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    swap()
                    host.overlay.remove(cover)
                }
            })
            start()
        }
    }

    private class Cover(width: Int, height: Int, wanted: Float, private val style: Int, color: Int) : Drawable() {
        private val cols = max(1, (width / wanted).roundToInt())
        private val pitch = width.toFloat() / cols
        private val rows = ceil(height / pitch).toInt()
        private val order = FloatArray(cols * rows) { DotShapes.cover(style, it % cols, it / cols, cols, rows) }
        private val paint = dots()
        var progress = 0f
            set(value) { field = value; invalidateSelf() }

        init {
            paint.color = color
            setBounds(0, 0, width, height)
        }

        override fun draw(canvas: Canvas) {
            val showing = progress < 1f
            val t = if (showing) progress else progress - 1f
            for (i in order.indices) {
                // 칸마다 전체 시간의 1/3 동안 커지거나 작아집니다
                var grow = ((t - order[i] * 0.66f) / 0.34f).coerceIn(0f, 1f)
                if (!showing) grow = 1f - grow
                if (grow <= 0f) continue
                // 1.45배면 칸의 모서리까지 덮습니다
                paint.strokeWidth = pitch * 1.45f * grow
                canvas.drawPoint((i % cols + 0.5f) * pitch, (i / cols + 0.5f) * pitch, paint)
            }
        }

        override fun setAlpha(alpha: Int) = Unit
        override fun setColorFilter(colorFilter: ColorFilter?) = Unit

        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}

/** 남은 시간. 화면에서 사라져도 시간은 계속 갑니다. */
class DotCountdownView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private val radius: Int
    private var total = 0L
    private var left = 0L
    private var endAt = 0L
    private var shownText = ""
    override val essential get() = true
    override val interval get() = 50L

    /** 가고 있는지 */
    var counting = false
        private set

    /** 남은 초(올림) */
    val remaining get() = ((now() + 999) / 1000).toInt()

    /** 화면에 보일 때 불립니다. 숨어 있는 동안 끝났으면 다시 보일 때 불립니다. */
    var onFinish: (() -> Unit)? = null

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotCountdownView, defStyleAttr, 0)
        radius = a.getInt(R.styleable.DotCountdownView_jmRadius, 14).coerceAtLeast(12)
        total = a.getInt(R.styleable.DotCountdownView_jmCount, 60).coerceAtLeast(1) * 1000L
        a.recycle()
        left = total
        running = false
        render()
    }

    private fun now() = if (counting) max(0L, endAt - SystemClock.elapsedRealtime()) else left

    fun start(seconds: Int) {
        total = seconds.coerceAtLeast(1) * 1000L
        left = total
        resume()
    }

    fun resume() {
        if (counting || left <= 0L) return
        endAt = SystemClock.elapsedRealtime() + left
        counting = true
        running = true
    }

    fun pause() {
        left = now()
        counting = false
        running = false
        render()
    }

    override fun onTick() {
        render()
        if (counting && now() == 0L) {
            left = 0L
            counting = false
            running = false
            onFinish?.invoke()
        }
    }

    private fun render() {
        val s = remaining
        val text = if (s >= 60) "${s / 60}:${(s % 60).toString().padStart(2, '0')}" else s.toString()
        if (text != shownText) {
            shownText = text
            contentDescription = context.getString(R.string.jm_remaining, s / 60, s % 60)
        }
        show(DotShapes.countdown(now().toFloat() / total, text, radius))
    }
}

/** 음성 대화 상태. 듣는 중과 말하는 중에는 push()로 소리 크기를 넣어 주세요. */
class DotVoiceView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    enum class State { IDLE, LISTENING, THINKING, SPEAKING }

    private val rows: Int
    private val levels: FloatArray
    private var frame = 0
    private var loud = 0f
    override val interval get() = 60L
    var state = State.IDLE
        set(value) {
            if (value != field && value == State.LISTENING) cue(DotSound.Fx.LISTEN)
            else if (value != field && field == State.LISTENING) cue(DotSound.Fx.LISTEN_END)
            field = value
            levels.fill(0f)
            loud = 0f
            contentDescription = resources.getStringArray(R.array.jm_voice)[value.ordinal]
            running = value != State.IDLE
            render()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotVoiceView, defStyleAttr, 0)
        rows = a.getInt(R.styleable.DotVoiceView_jmRows, 13).coerceAtLeast(3) or 1
        levels = FloatArray(a.getInt(R.styleable.DotVoiceView_jmCols, 21).coerceAtLeast(5))
        a.recycle()
        accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
        state = State.IDLE
    }

    /** 소리 크기 0~1. 부르는 간격은 자유롭습니다. */
    fun push(level: Float) {
        loud = max(loud, level.coerceIn(0f, 1f))
        // 동작 줄이기를 켜도 소리가 들어오는지는 보여야 합니다
        if (!motionOn()) { levels.fill(loud); loud = 0f; render() }
    }

    override fun onTick() {
        frame++
        // 가운데에서 양옆으로 퍼집니다
        val middle = levels.size / 2
        for (i in levels.size - 1 downTo middle + 1) levels[i] = levels[i - 1] * 0.94f
        for (i in 0 until middle) levels[i] = levels[i + 1] * 0.94f
        levels[middle] = loud
        loud *= 0.5f
        render()
    }

    private fun render() = show(
        when (state) {
            State.IDLE -> DotShapes.voiceIdle(levels.size, rows)
            State.THINKING -> DotShapes.voiceThinking(levels.size, rows, frame)
            State.LISTENING -> DotShapes.voice(levels, rows, false)
            State.SPEAKING -> DotShapes.voice(levels, rows, true)
        },
    )
}

/** 페이지 표시. ViewPager의 onPageScrolled에서 setPosition을 부르세요. */
class DotPagerDots @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotView(context, attrs, defStyleAttr) {
    private var position = 0f
    var count = 1
        set(value) { field = value.coerceAtLeast(1); setPosition(position) }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotPagerDots, defStyleAttr, 0)
        count = a.getInt(R.styleable.DotPagerDots_jmCount, 3)
        a.recycle()
    }

    fun setPosition(position: Float) {
        this.position = position.coerceIn(0f, count - 1f)
        contentDescription = context.getString(R.string.jm_page, count, this.position.roundToInt() + 1)
        show(DotShapes.pager(count, this.position))
    }
}

/** 글이 오기 전의 빈자리 */
class DotSkeletonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : DotLoopView(context, attrs, defStyleAttr) {
    private val cols: Int
    private val lines: Int
    private var frame = 0
    override val interval get() = 45L

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSkeletonView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotSkeletonView_jmCols, 40).coerceAtLeast(4)
        lines = a.getInt(R.styleable.DotSkeletonView_jmRows, 3).coerceAtLeast(1)
        a.recycle()
        if (contentDescription == null) contentDescription = context.getString(R.string.jm_loading)
        show(DotShapes.skeleton(cols, lines, 0))
    }

    override fun onTick() {
        frame++
        show(DotShapes.skeleton(cols, lines, frame))
    }
}

/** 사진을 점의 크기로 그립니다. 어두운 테마에서는 밝은 곳이, 밝은 테마에서는 어두운 곳이 큰 점입니다. */
class DotImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {
    private val paint = dots()
    private val offColor = context.getColor(R.color.jm_dot_off)
    private val onColor = context.getColor(R.color.jm_dot_on)
    private var levels = FloatArray(0)
    private var rows = 0
    private var bitmap: Bitmap? = null

    /** 가로 점 수. 많을수록 자세합니다. */
    var cols = 48
        set(value) { field = value.coerceIn(8, 160); build() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotImageView, defStyleAttr, 0)
        cols = a.getInt(R.styleable.DotImageView_jmCols, 48)
        val source = a.getResourceId(R.styleable.DotImageView_android_src, 0)
        a.recycle()
        if (source != 0) setImageResource(source)
    }

    fun setImageResource(id: Int) = setImageBitmap(BitmapFactory.decodeResource(resources, id))

    fun setImageBitmap(next: Bitmap?) {
        bitmap = next
        build()
    }

    private fun build() {
        val source = bitmap
        rows = 0
        levels = FloatArray(0)
        if (source != null && source.width > 0) {
            val high = max(1, (cols.toFloat() * source.height / source.width).roundToInt())
            // 절반씩 줄여야 가는 선이 사라지지 않습니다
            var small = if (source.config == Bitmap.Config.ARGB_8888) source else source.copy(Bitmap.Config.ARGB_8888, false)
            while (small.width > cols * 2 && small.height > high * 2) small = Bitmap.createScaledBitmap(small, small.width / 2, small.height / 2, true)
            small = Bitmap.createScaledBitmap(small, cols, high, true)
            val pixels = IntArray(cols * high)
            small.getPixels(pixels, 0, cols, 0, 0, cols, high)
            rows = high
            levels = toLevels(pixels, brightDots = Color.red(onColor) > 127)
        }
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val pad = paddingLeft + paddingRight
        val wanted = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) context.dpi(cols * 5) + pad else MeasureSpec.getSize(widthMeasureSpec)
        val high = (wanted - pad).coerceAtLeast(0).toFloat() / cols * rows + paddingTop + paddingBottom
        setMeasuredDimension(wanted, resolveSize(high.roundToInt(), heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (rows == 0) return
        val p = min((width - paddingLeft - paddingRight).toFloat() / cols, (height - paddingTop - paddingBottom).toFloat() / rows)
        if (p <= 0f) return
        val left = paddingLeft + (width - paddingLeft - paddingRight - p * cols) / 2
        for (i in levels.indices) {
            val lit = levels[i] > 0.02f
            paint.color = if (lit) onColor else offColor
            paint.strokeWidth = p * (if (lit) 0.2f + 0.72f * levels[i] else 0.2f)
            canvas.drawPoint(left + (i % cols + 0.5f) * p, paddingTop + (i / cols + 0.5f) * p, paint)
        }
    }

    internal companion object {
        /** 명암을 넓게 펴서 점 크기(0~1)로 바꿉니다. */
        fun toLevels(pixels: IntArray, brightDots: Boolean): FloatArray {
            val light = FloatArray(pixels.size) {
                val c = pixels[it]
                val gray = (0.2126f * (c shr 16 and 255) + 0.7152f * (c shr 8 and 255) + 0.0722f * (c and 255)) / 255f
                val alpha = (c ushr 24) / 255f
                (if (brightDots) gray else 1 - gray) * alpha
            }
            if (light.isEmpty()) return light
            val sorted = light.sortedArray()
            val low = sorted[(sorted.size * 0.02f).toInt()]
            val high = sorted[((sorted.size - 1) * 0.98f).toInt()]
            val span = max(0.08f, high - low)
            return FloatArray(light.size) { sqrt(((light[it] - low) / span).coerceIn(0f, 1f)) }
        }
    }
}

/** 불러오는 중을 보여 주는 버튼. style="@style/Jeom.Button"과 함께 씁니다. */
@SuppressLint("AppCompatCustomView")
class DotButton @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : Button(context, attrs) {
    private val paint = dots()
    private var frame = 4
    private var spoken: CharSequence? = null
    private val tick = object : Runnable {
        override fun run() {
            if (!busy || !isShown || !motionOn()) return
            frame = (frame + 1) % 9
            invalidate()
            postOnAnimationDelayed(this, 90)
        }
    }

    /** true면 글자 대신 점이 움직이고, 눌러도 반응하지 않습니다. 버튼 크기는 그대로입니다. */
    var busy = false
        set(value) {
            if (field == value) return
            field = value
            if (value) spoken = contentDescription
            contentDescription = if (value) context.getString(R.string.jm_busy, text) else spoken
            removeCallbacks(tick)
            if (value) postOnAnimation(tick)
            invalidate()
        }

    override fun performClick(): Boolean {
        if (busy) return true
        cue(DotSound.Fx.TAP)
        return super.performClick()
    }

    override fun onDraw(canvas: Canvas) {
        if (!busy) return super.onDraw(canvas)
        val pitch = 4 * resources.displayMetrics.density
        paint.strokeWidth = pitch * DotCore.RATIO
        paint.color = currentTextColor
        val shape = DotCore.loader(frame)
        val left = scrollX + (width - 5 * pitch) / 2
        val top = scrollY + (height - 5 * pitch) / 2
        for (layer in 0..4) {
            val dots = shape.layer(layer) ?: continue
            paint.alpha = when (layer) { DotGrid.OFF -> 50; DotGrid.DIM -> 110; else -> 255 }
            for (k in 0 until dots.size step 2) canvas.drawPoint(left + (dots.data[k] + 0.5f) * pitch, top + (dots.data[k + 1] + 0.5f) * pitch, paint)
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        removeCallbacks(tick)
        if (isVisible && busy) postOnAnimation(tick)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}

private class DotPullHeader(context: Context) : DotLoopView(context) {
    private var frame = 0
    override val interval get() = 90L
    var spinning = false
        set(value) { field = value; running = value; if (value) show(DotCore.loader(frame)) }

    init {
        running = false
        pitch = context.dpi(6).toFloat()
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setFraction(0f)
    }

    fun setFraction(fraction: Float) = show(DotShapes.pull(fraction))

    override fun onTick() {
        frame = (frame + 1) % 9
        show(DotCore.loader(frame))
    }
}

/** 당겨서 새로고침. 안에 ScrollView나 ListView를 하나 넣습니다. */
class DotPullRefresh @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {
    private val header = DotPullHeader(context)
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val rest = context.dpi(72).toFloat()
    private var startX = 0f
    private var startY = 0f
    private var pulling = false
    var onRefresh: (() -> Unit)? = null

    /** 다 불러왔으면 false로 바꾸세요. */
    var refreshing = false
        set(value) {
            if (field == value) return
            field = value
            header.spinning = value
            if (value) announce()
            slide(if (value) rest else 0f)
        }

    init {
        addView(header, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = context.dpi(21) })
        header.alpha = 0f
    }

    private val content: View? get() = (0 until childCount).map { getChildAt(it) }.firstOrNull { it !== header }

    private fun announce() {
        @Suppress("DEPRECATION")
        announceForAccessibility(context.getString(R.string.jm_loading))
    }

    private fun place(offset: Float) {
        content?.translationY = offset
        header.alpha = (offset / rest).coerceIn(0f, 1f)
    }

    private var slider: ValueAnimator? = null

    private fun slide(to: Float) {
        slider?.cancel()
        val from = content?.translationY ?: 0f
        if (!motionOn() || !isAttachedToWindow) { place(to); return }
        slider = ValueAnimator.ofFloat(from, to).apply {
            duration = 220
            addUpdateListener { place(it.animatedValue as Float) }
            start()
        }
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled || refreshing) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { startX = event.x; startY = event.y; pulling = false }
            MotionEvent.ACTION_MOVE -> return begins(event)
        }
        return false
    }

    /** 맨 위에서 아래로 당기기 시작했는지 */
    private fun begins(event: MotionEvent): Boolean {
        val dy = event.y - startY
        if (dy <= slop || dy <= abs(event.x - startX) || content?.canScrollVertically(-1) == true) return false
        slider?.cancel(); pulling = true
        startY = event.y
        parent?.requestDisallowInterceptTouchEvent(true)
        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled || refreshing) return super.onTouchEvent(event)
        if (!pulling) {
            // 안의 뷰가 터치를 받지 않을 때도 당길 수 있게 합니다
            if (event.actionMasked == MotionEvent.ACTION_DOWN) return true
            if (event.actionMasked != MotionEvent.ACTION_MOVE || !begins(event)) return true
        }
        // 당길수록 뻑뻑해집니다
        val raw = max(0f, event.y - startY)
        val offset = rest * 1.6f * (1 - 1 / (raw / (rest * 1.6f) + 1))
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                place(offset)
                header.setFraction(offset / rest)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                pulling = false
                if (offset >= rest && event.actionMasked == MotionEvent.ACTION_UP) refresh() else slide(0f)
            }
        }
        return true
    }

    private fun refresh() {
        refreshing = true
        cue(DotSound.Fx.REFRESH)
        onRefresh?.invoke()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (isEnabled && !refreshing) info.addAction(AccessibilityNodeInfo.AccessibilityAction(R.id.jm_action_refresh, context.getString(R.string.jm_refresh)))
    }

    override fun performAccessibilityAction(action: Int, arguments: android.os.Bundle?): Boolean {
        if (action != R.id.jm_action_refresh) return super.performAccessibilityAction(action, arguments)
        if (!refreshing) refresh()
        return true
    }
}

/** 앱 위쪽 바. 뒤로 버튼, 가운데 제목, 오른쪽 버튼 하나 */
class DotAppBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {
    private val label = TextView(context, null, 0, R.style.Jeom_AppBarTitle)
    var title: CharSequence
        get() = label.text
        set(value) { label.text = value }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotAppBar, defStyleAttr, 0)
        title = a.getString(R.styleable.DotAppBar_android_text).orEmpty()
        a.recycle()
        label.maxLines = 1
        label.ellipsize = android.text.TextUtils.TruncateAt.END
        val side = context.dpi(64)
        addView(label, LayoutParams(LayoutParams.MATCH_PARENT, context.dpi(64)).apply { marginStart = side; marginEnd = side })
    }

    private fun button(icon: String, text: String, gravity: Int, onClick: () -> Unit) {
        val view = roundButton(context, icon, R.string.jm_back, onClick)
        view.contentDescription = text
        view.setBackgroundResource(R.drawable.jm_btn_plain)
        addView(view, LayoutParams(context.dpi(48), context.dpi(48), gravity or Gravity.CENTER_VERTICAL).apply { marginStart = context.dpi(8); marginEnd = context.dpi(8) })
    }

    fun setBack(onClick: () -> Unit) = button("back", context.getString(R.string.jm_back), Gravity.START, onClick)

    fun setAction(icon: String, description: String, onClick: () -> Unit) = button(icon, description, Gravity.END, onClick)
}

/** 화면 아래에 잠깐 나오는 안내. 되돌리기 같은 버튼을 하나 붙일 수 있습니다. */
object DotSnack {
    private var current: View? = null

    /** 아이콘이 check면 성공, alert면 주의 소리가 함께 납니다(DotSound가 켜져 있을 때). */
    fun show(anchor: View, text: String, icon: String? = null, action: String? = null, onAction: (() -> Unit)? = null) {
        when (icon) {
            "check", "check-circle" -> anchor.cue(DotSound.Fx.SUCCESS)
            "alert" -> anchor.cue(DotSound.Fx.WARN)
        }
        val host = anchor.rootView.findViewById<ViewGroup>(android.R.id.content) ?: return
        val context = host.context
        dismiss()
        val bar = LinearLayout(context)
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundResource(R.drawable.jm_snack)
        bar.elevation = context.dpi(8).toFloat()
        bar.setPaddingRelative(context.dpi(20), context.dpi(4), context.dpi(if (action == null) 20 else 8), context.dpi(4))
        bar.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        val ink = context.getColor(R.color.jm_bg)
        val message = TextView(context, null, 0, R.style.Jeom_Body)
        message.setTextColor(ink)
        message.gravity = Gravity.CENTER_VERTICAL
        message.minHeight = context.dpi(48)
        message.text = text
        if (icon != null) {
            message.compoundDrawablePadding = context.dpi(14)
            message.setCompoundDrawablesRelativeWithIntrinsicBounds(DotIconDrawable(context, icon, ink, 2.2f), null, null, null)
        }
        bar.addView(message, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        if (action != null) {
            val button = TextView(context, null, 0, R.style.Jeom_Label)
            button.text = action
            button.setTextColor(ink)
            button.gravity = Gravity.CENTER
            button.minHeight = context.dpi(48)
            button.minWidth = context.dpi(48)
            button.setPaddingRelative(context.dpi(14), 0, context.dpi(14), 0)
            button.setBackgroundResource(R.drawable.jm_btn_plain)
            button.setOnClickListener {
                anchor.cue(DotSound.Fx.TAP)
                dismiss()
                onAction?.invoke()
            }
            bar.addView(button)
        }
        val margin = context.dpi(16)
        host.addView(bar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply {
            setMargins(margin, margin, margin, margin + bottomInset(host) + barHeight(host))
        })
        current = bar
        if (motionOn()) {
            bar.alpha = 0f
            bar.translationY = context.dpi(24).toFloat()
            bar.animate().alpha(1f).translationY(0f).setDuration(200).start()
        }
        // 누를 것이 있으면 더 오래 둡니다
        bar.postDelayed({ if (current === bar) dismiss() }, if (action == null) 4000 else 8000)
    }

    fun dismiss() {
        val bar = current ?: return
        current = null
        (bar.parent as? ViewGroup)?.removeView(bar)
    }

    /** 화면 맨 아래에 DotBottomBar가 있으면 가리지 않고 그 위에 놓습니다. */
    private fun barHeight(host: View, view: View = host): Int {
        if (view is DotBottomBar) {
            val top = IntArray(2)
            val base = IntArray(2)
            view.getLocationInWindow(top)
            host.getLocationInWindow(base)
            val gap = base[1] + host.height - bottomInset(host) - (top[1] + view.height)
            return if (view.isShown && gap in 0..host.context.dpi(24)) view.height + gap else 0
        }
        if (view !is ViewGroup) return 0
        for (i in 0 until view.childCount) barHeight(host, view.getChildAt(i)).let { if (it > 0) return it }
        return 0
    }

    /** 화면이 시스템 바 밑까지 그려질 때만 그만큼 올립니다. */
    @Suppress("DEPRECATION")
    private fun bottomInset(host: View): Int {
        val inset = host.rootWindowInsets?.systemWindowInsetBottom ?: 0
        val at = IntArray(2)
        host.getLocationInWindow(at)
        val below = host.rootView.height - (at[1] + host.height)
        return max(0, inset - below)
    }
}

/** 비어 있을 때. 큰 아이콘, 한 줄 설명, 버튼 하나 */
class DotEmptyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val picture = DotIconView(context)
    private val label = TextView(context, null, 0, R.style.Jeom_Subtitle)
    private val body = TextView(context, null, 0, R.style.Jeom_Caption)
    var icon: String
        get() = picture.icon
        set(value) { picture.icon = value }
    var title: CharSequence
        get() = label.text
        set(value) { label.text = value }
    var description: CharSequence
        get() = body.text
        set(value) {
            body.text = value
            body.visibility = if (value.isEmpty()) View.GONE else View.VISIBLE
        }

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        picture.pitch = context.dpi(8).toFloat()
        picture.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        label.gravity = Gravity.CENTER
        body.gravity = Gravity.CENTER
        addView(picture, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        addView(label, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dpi(24) })
        addView(body, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dpi(8) })
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotEmptyView, defStyleAttr, 0)
        icon = a.getString(R.styleable.DotEmptyView_jmIcon) ?: "search"
        title = a.getString(R.styleable.DotEmptyView_android_text).orEmpty()
        description = a.getString(R.styleable.DotEmptyView_jmDescription).orEmpty()
        a.recycle()
    }

    fun setAction(text: String, onClick: () -> Unit) {
        val button = DotButton(context)
        button.text = text
        button.isAllCaps = false
        button.stateListAnimator = null
        button.setBackgroundResource(R.drawable.jm_btn_primary)
        button.setTextColor(context.getColor(R.color.jm_bg))
        button.minHeight = context.dpi(48)
        button.setPaddingRelative(context.dpi(22), 0, context.dpi(22), 0)
        button.setOnClickListener { onClick() }
        addView(button, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dpi(24) })
    }
}
