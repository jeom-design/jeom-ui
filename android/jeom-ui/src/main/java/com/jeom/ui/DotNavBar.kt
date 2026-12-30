// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** 아이콘, 이름, 새 소식 점으로 된 한 칸 */
internal class NavItem(context: Context, icon: String, name: String, sideways: Boolean) {
    val root = LinearLayout(context)
    val picture = DotIconView(context)
    val label = TextView(context, null, 0, R.style.Jeom_Caption)
    val badge = View(context)

    init {
        root.orientation = if (sideways) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.isFocusable = true
        root.contentDescription = name
        picture.pitch = 2.4f * context.resources.displayMetrics.density
        picture.icon = icon
        label.text = name
        label.textSize = if (sideways) 14f else 12f
        label.maxLines = 1
        badge.setBackgroundResource(R.drawable.jm_bar_badge)
        badge.visibility = View.GONE
        val holder = FrameLayout(context)
        val wrap = FrameLayout.LayoutParams.WRAP_CONTENT
        holder.addView(picture, FrameLayout.LayoutParams(wrap, wrap, Gravity.CENTER))
        holder.addView(badge, FrameLayout.LayoutParams(context.dpi(7), context.dpi(7), Gravity.TOP or Gravity.END))
        root.addView(holder, LinearLayout.LayoutParams(context.dpi(34), context.dpi(24)))
        root.addView(label, LinearLayout.LayoutParams(wrap, wrap).apply { if (sideways) marginStart = context.dpi(6) else topMargin = context.dpi(4) })
        for (child in arrayOf<View>(picture, label, badge)) child.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun setBadge(visible: Boolean) {
        badge.visibility = if (visible) View.VISIBLE else View.GONE
        root.contentDescription = if (visible) root.context.getString(R.string.jm_new_badge, label.text) else label.text
    }
}

/**
 * 앱 아래쪽 바. add("home", "홈")을 차례로 부르세요. 세 개에서 다섯 개가 좋습니다.
 * 모양은 jmStyle로 고릅니다.
 */
class DotBottomBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    enum class Style {
        /** 아이콘과 이름. 고른 칸의 아이콘이 하늘색 */
        BAR,

        /** 떠 있는 알약. 고른 칸만 이름이 펼쳐집니다. */
        PILL,

        /** 위쪽 점줄에서 하늘색 점이 고른 칸으로 옮겨 갑니다. */
        LINE,

        /** 가운데에 큰 버튼이 있는 바. 버튼은 setAction으로 넣습니다. */
        CENTER,

        /** 아이콘만. 고른 아이콘 둘레에 점이 차례로 켜집니다. */
        RING,
    }

    private val list = ArrayList<NavItem>()
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private var mover: ValueAnimator? = null

    /** 고른 칸까지 옮겨 가는 중간 위치와 진행 정도(0~1) */
    private var at = 0f
    private var progress = 1f
    private var before = 0
    private var action: View? = null
    val style: Style
    var onSelect: ((Int) -> Unit)? = null
    var selected = 0
        set(value) {
            if (field == value) { refresh(); return }
            before = field
            field = value
            refresh()
            move()
        }

    init {
        setWillNotDraw(false)
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotBottomBar, defStyleAttr, 0)
        style = Style.values()[a.getInt(R.styleable.DotBottomBar_jmStyle, 0)]
        when (style) {
            Style.BAR -> setBackgroundResource(R.drawable.jm_bar)
            Style.PILL -> {
                setBackgroundResource(R.drawable.jm_nav_float)
                val pad = context.dpi(8)
                setPadding(pad, pad, pad, pad)
            }
            Style.LINE -> { setBackgroundResource(R.drawable.jm_nav_flat); setPadding(0, context.dpi(10), 0, 0) }
            // 바탕은 onDraw에서 그립니다. 위쪽 24dp는 튀어나온 버튼 자리입니다
            Style.CENTER -> setPadding(0, context.dpi(LIFT), 0, 0)
            Style.RING -> setBackgroundResource(R.drawable.jm_bar)
        }
        minimumHeight = context.dpi(if (style == Style.CENTER) 68 + LIFT else 68)
        val icons = splitItems(a.getString(R.styleable.DotBottomBar_jmIcons))
        splitItems(a.getString(R.styleable.DotBottomBar_jmItems)).forEachIndexed { i, name -> add(icons.getOrElse(i) { "home" }, name) }
        val center = a.getString(R.styleable.DotBottomBar_jmActionIcon)
        val start = a.getInt(R.styleable.DotBottomBar_jmSelected, 0)
        a.recycle()
        if (center != null) setAction(center, context.getString(R.string.jm_add)) {}
        selected = start
        before = start
        at = start.toFloat()
        progress = 1f
        mover?.cancel()
        spread()
    }

    fun add(icon: String, label: String): DotBottomBar {
        val index = list.size
        val item = NavItem(context, icon, label, style == Style.PILL)
        val pad = context.dpi(10)
        item.root.setPadding(0, pad, 0, pad)
        item.root.minimumHeight = context.dpi(if (style == Style.PILL) 48 else 58)
        item.root.setOnClickListener {
            if (selected != index) {
                selected = index
                cue(DotSound.Fx.SELECT)
                onSelect?.invoke(index)
            }
        }
        list.add(item)
        place()
        refresh()
        return this
    }

    /** 가운데 버튼(CENTER 모양에서만 보입니다) */
    fun setAction(icon: String, description: String, onClick: () -> Unit) {
        if (style != Style.CENTER) return
        action = ImageButton(context).apply {
            setBackgroundResource(R.drawable.jm_nav_action)
            setImageDrawable(DotIconDrawable(context, icon, context.getColor(R.color.jm_on_accent), 2.8f))
            contentDescription = description
            setOnClickListener { cue(DotSound.Fx.TAP); onClick() }
        }
        place()
    }

    /** 새 소식이 있다는 점 */
    fun setBadge(index: Int, visible: Boolean) { list.getOrNull(index)?.setBadge(visible) }

    /** 칸을 순서대로 놓습니다. 가운데 버튼은 반을 나눈 자리에 들어갑니다. */
    private fun place() {
        removeAllViews()
        list.forEachIndexed { i, item ->
            if (style == Style.CENTER && action != null && i == (list.size + 1) / 2) addAction()
            addView(item.root, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        }
        if (style == Style.CENTER && action != null && list.size < 2) addAction()
    }

    private fun addAction() {
        val button = action ?: return
        // 버튼을 바 위로 끌어올립니다. 자리는 위쪽 여백에 있어 잘리지 않습니다
        val holder = FrameLayout(context)
        holder.addView(button, FrameLayout.LayoutParams(context.dpi(56), context.dpi(56), Gravity.CENTER_HORIZONTAL or Gravity.TOP))
        addView(holder, LayoutParams(context.dpi(84), context.dpi(68 + LIFT)).apply { topMargin = -context.dpi(LIFT); gravity = Gravity.TOP })
    }

    private fun move() {
        mover?.cancel()
        val from = at
        val to = selected.toFloat()
        if (!motionOn() || !isAttachedToWindow || !isShown) {
            at = to
            progress = 1f
            spread()
            invalidate()
            return
        }
        mover = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 280
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener {
                progress = it.animatedValue as Float
                at = from + (to - from) * progress
                spread()
                invalidate()
            }
            start()
        }
    }

    /** 알약 모양: 고른 칸이 넓어지고 이름이 나타납니다. */
    private fun spread() {
        if (style != Style.PILL) return
        list.forEachIndexed { i, item ->
            val open = if (i == selected) progress else if (i == before) 1 - progress else 0f
            (item.root.layoutParams as LayoutParams).weight = 1f + open * 1.3f
            item.label.visibility = if (open > 0.6f) View.VISIBLE else View.GONE
            item.label.alpha = ((open - 0.6f) / 0.4f).coerceIn(0f, 1f)
        }
        requestLayout()
    }

    private fun refresh() {
        list.forEachIndexed { i, item ->
            val lit = i == selected
            item.root.isSelected = lit
            val quiet = context.getColor(R.color.jm_text_2)
            val strong = context.getColor(R.color.jm_text)
            when (style) {
                Style.PILL -> {
                    val ink = context.getColor(if (lit) R.color.jm_bg else R.color.jm_text_2)
                    item.picture.onColor = ink
                    item.label.setTextColor(ink)
                }
                Style.RING -> {
                    item.picture.onColor = if (lit) strong else quiet
                    item.label.visibility = View.GONE
                }
                // 점줄에 하늘색을 쓰므로 아이콘은 흰색으로 둡니다
                Style.LINE -> { item.picture.onColor = if (lit) strong else quiet; item.label.setTextColor(if (lit) strong else quiet) }
                else -> {
                    item.picture.accent = lit
                    item.picture.onColor = quiet
                    item.label.setTextColor(if (lit) strong else quiet)
                }
            }
        }
    }

    /** 칸의 가로 가운데 */
    private fun center(index: Int): Float = list.getOrNull(index)?.root?.let { it.left + it.width / 2f } ?: 0f

    /** 두 칸 사이의 위치 */
    private fun centerAt(position: Float): Float {
        val i = position.toInt().coerceIn(0, (list.size - 1).coerceAtLeast(0))
        val next = (i + 1).coerceAtMost((list.size - 1).coerceAtLeast(0))
        return center(i) + (center(next) - center(i)) * (position - i)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (list.isEmpty()) return
        when (style) {
            Style.PILL -> {
                val half = height / 2f
                fill.color = context.getColor(R.color.jm_text)
                val a = list[before.coerceIn(0, list.size - 1)].root
                val b = list[selected.coerceIn(0, list.size - 1)].root
                val left = a.left + (b.left - a.left) * progress
                val right = a.right + (b.right - a.right) * progress
                val tall = 24 * density
                canvas.drawRoundRect(left, half - tall, right, half + tall, tall, tall, fill)
            }
            Style.LINE -> {
                val pitch = 8 * density
                val count = (width / pitch).toInt()
                val x0 = (width - count * pitch) / 2 + pitch / 2
                val middle = centerAt(at)
                paint.strokeWidth = pitch * DotCore.RATIO
                for (i in 0 until count) {
                    val x = x0 + i * pitch
                    paint.color = context.getColor(if (abs(x - middle) < pitch * 2.5f) R.color.jm_accent else R.color.jm_dot_off)
                    canvas.drawPoint(x, 7 * density, paint)
                }
            }
            Style.CENTER -> {
                val top = LIFT * density
                fill.color = context.getColor(R.color.jm_surface)
                canvas.drawRect(0f, top, width.toFloat(), height.toFloat(), fill)
                fill.color = context.getColor(R.color.jm_line)
                canvas.drawRect(0f, top, width.toFloat(), top + density, fill)
                val holder = action?.parent as? View ?: return
                val cx = holder.left + holder.width / 2f
                val cy = 28 * density
                // 버튼이 앉을 자리를 바 안쪽만 파고, 점으로 테두리를 두릅니다
                fill.color = context.getColor(R.color.jm_bg)
                canvas.save()
                canvas.clipRect(0f, top, width.toFloat(), height.toFloat())
                canvas.drawCircle(cx, cy, 37 * density, fill)
                canvas.restore()
                paint.color = context.getColor(R.color.jm_control)
                paint.strokeWidth = 4 * density
                for (i in 0..16) {
                    val turn = (i / 16f * PI).toFloat()
                    val x = cx - cos(turn) * 37 * density
                    val y = cy + sin(turn) * 37 * density
                    if (y > top) canvas.drawPoint(x, y, paint)
                }
            }
            Style.RING -> {
                val item = list.getOrNull(selected)?.root ?: return
                val cx = center(selected)
                val cy = item.top + item.height / 2f
                val count = 24
                paint.color = context.getColor(R.color.jm_accent)
                paint.strokeWidth = 3.6f * density
                for (i in 0 until (count * progress).roundToInt()) {
                    val turn = (i.toFloat() / count * 2 * PI).toFloat()
                    canvas.drawPoint(cx + sin(turn) * 23 * density, cy - cos(turn) * 23 * density, paint)
                }
            }
            Style.BAR -> Unit
        }
    }

    override fun onDetachedFromWindow() {
        mover?.end()
        super.onDetachedFromWindow()
    }

    private companion object { const val LIFT = 24 }
}

/** 옆에 세우는 바. 태블릿, 가로 화면, 차량 화면에서 하단 바 대신 씁니다. */
class DotNavRail @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val list = ArrayList<NavItem>()
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    var onSelect: ((Int) -> Unit)? = null
    var selected = 0
        set(value) { field = value; refresh() }

    init {
        setWillNotDraw(false)
        orientation = VERTICAL
        setBackgroundResource(R.drawable.jm_nav_flat)
        setPadding(0, context.dpi(12), 0, context.dpi(12))
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotNavRail, defStyleAttr, 0)
        val icons = splitItems(a.getString(R.styleable.DotNavRail_jmIcons))
        splitItems(a.getString(R.styleable.DotNavRail_jmItems)).forEachIndexed { i, name -> add(icons.getOrElse(i) { "home" }, name) }
        selected = a.getInt(R.styleable.DotNavRail_jmSelected, 0)
        a.recycle()
    }

    fun add(icon: String, label: String): DotNavRail {
        val index = list.size
        val item = NavItem(context, icon, label, false)
        item.root.setOnClickListener {
            if (selected != index) {
                selected = index
                cue(DotSound.Fx.SELECT)
                onSelect?.invoke(index)
            }
        }
        list.add(item)
        addView(item.root, LayoutParams(context.dpi(84), context.dpi(72)))
        refresh()
        return this
    }

    fun setBadge(index: Int, visible: Boolean) { list.getOrNull(index)?.setBadge(visible) }

    private fun refresh() {
        list.forEachIndexed { i, item ->
            val ink = context.getColor(if (i == selected) R.color.jm_text else R.color.jm_text_2)
            item.root.isSelected = i == selected
            item.picture.onColor = ink
            item.label.setTextColor(ink)
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pitch = 8 * density
        val item = list.getOrNull(selected)?.root
        val middle = if (item == null) -1000f else item.top + item.height / 2f
        val count = (height / pitch).toInt()
        val y0 = (height - count * pitch) / 2 + pitch / 2
        paint.strokeWidth = pitch * DotCore.RATIO
        for (i in 0 until count) {
            val y = y0 + i * pitch
            paint.color = context.getColor(if (abs(y - middle) < pitch * 2.5f) R.color.jm_accent else R.color.jm_dot_off)
            canvas.drawPoint(width - 6 * density, y, paint)
        }
    }
}
