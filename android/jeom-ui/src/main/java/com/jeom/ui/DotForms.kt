// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.animation.ValueAnimator
import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.os.Parcelable
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.EditorInfo
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import kotlin.math.max

private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT

private fun EditText.onText(block: (String) -> Unit) = addTextChangedListener(object : TextWatcher {
    override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
    override fun afterTextChanged(text: Editable?) = block(text?.toString().orEmpty())
})

/** 두세 가지 중 하나를 고르는 묶음 버튼. 흰 바탕이 미끄러져 옮겨 갑니다. */
class DotSegmented @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private var at = 0f
    private var mover: ValueAnimator? = null
    var onSelect: ((Int) -> Unit)? = null
    var items: List<String> = emptyList()
        set(value) { field = value; build() }
    var selected = 0
        set(value) {
            val from = at
            mover?.cancel()
            field = value
            paint()
            if (!motionOn() || !isAttachedToWindow || !isShown) { at = value.toFloat(); invalidate(); return }
            mover = ValueAnimator.ofFloat(from, value.toFloat()).apply {
                duration = 180
                addUpdateListener { at = it.animatedValue as Float; invalidate() }
                start()
            }
        }

    init {
        setWillNotDraw(false)
        orientation = HORIZONTAL
        setBackgroundResource(R.drawable.jm_segment)
        val pad = context.dpi(4)
        setPadding(pad, pad, pad, pad)
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSegmented, defStyleAttr, 0)
        items = splitItems(a.getString(R.styleable.DotSegmented_jmItems))
        selected = a.getInt(R.styleable.DotSegmented_jmSelected, 0)
        a.recycle()
    }

    private fun build() {
        removeAllViews()
        items.forEachIndexed { i, name ->
            val part = TextView(context, null, 0, R.style.Jeom_Label)
            part.text = name
            part.textSize = 14f
            part.gravity = Gravity.CENTER
            part.isFocusable = true
            part.setOnClickListener {
                if (selected != i) {
                    selected = i
                    cue(DotSound.Fx.SELECT)
                    onSelect?.invoke(i)
                }
            }
            addView(part, LayoutParams(0, context.dpi(48), 1f))
        }
        paint()
    }

    private fun paint() {
        for (i in 0 until childCount) {
            val part = getChildAt(i) as TextView
            part.isSelected = i == selected
            part.setTextColor(context.getColor(if (i == selected) R.color.jm_bg else R.color.jm_text_2))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val first = getChildAt(0) ?: return
        val left = first.left + at * first.width
        fill.color = context.getColor(R.color.jm_text)
        val r = first.height / 2f
        canvas.drawRoundRect(left, first.top.toFloat(), left + first.width, first.top + first.height.toFloat(), r, r, fill)
    }
}

/** 칩 묶음. 자리가 모자라면 다음 줄로 넘어갑니다. */
class DotChipGroup @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : ViewGroup(context, attrs, defStyleAttr) {
    private val gap = context.dpi(8)
    private var changing = false

    /** true면 여러 개를 고릅니다. */
    val multiple: Boolean
    var onChange: ((Set<Int>) -> Unit)? = null
    var items: List<String> = emptyList()
        set(value) { field = value; build() }

    /** 고른 칩 번호 */
    var checked: Set<Int>
        get() = (0 until childCount).filter { (getChildAt(it) as CheckBox).isChecked }.toSet()
        set(value) {
            changing = true
            for (i in 0 until childCount) (getChildAt(i) as CheckBox).isChecked = i in value
            changing = false
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotChipGroup, defStyleAttr, 0)
        multiple = a.getBoolean(R.styleable.DotChipGroup_jmMultiple, false)
        items = splitItems(a.getString(R.styleable.DotChipGroup_jmItems))
        if (a.hasValue(R.styleable.DotChipGroup_jmSelected)) checked = setOf(a.getInt(R.styleable.DotChipGroup_jmSelected, 0))
        a.recycle()
    }

    private fun build() {
        removeAllViews()
        items.forEachIndexed { i, name ->
            val chip = CheckBox(context, null, 0, R.style.Jeom_Chip)
            chip.text = name
            chip.setOnCheckedChangeListener { _, on -> if (!changing) picked(i, on) }
            addView(chip, LayoutParams(WRAP, WRAP))
        }
    }

    private fun picked(index: Int, on: Boolean) {
        // 하나만 고를 때는 고른 칩을 다시 눌러도 꺼지지 않습니다
        if (!multiple) checked = setOf(index)
        if (multiple || on) { cue(DotSound.Fx.SELECT); onChange?.invoke(checked) }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val limit = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) Int.MAX_VALUE else MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        val spec = if (limit == Int.MAX_VALUE) MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED) else MeasureSpec.makeMeasureSpec(max(0, limit), MeasureSpec.AT_MOST)
        var x = 0
        var y = 0
        var row = 0
        var widest = 0
        for (i in 0 until childCount) {
            val chip = getChildAt(i)
            chip.measure(spec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            if (x > 0 && x + chip.measuredWidth > limit) { x = 0; y += row + gap; row = 0 }
            x += chip.measuredWidth
            widest = max(widest, x)
            x += gap
            row = max(row, chip.measuredHeight)
        }
        setMeasuredDimension(resolveSize(widest + paddingLeft + paddingRight, widthMeasureSpec), resolveSize(y + row + paddingTop + paddingBottom, heightMeasureSpec))
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val limit = right - left - paddingLeft - paddingRight
        var x = 0
        var y = 0
        var row = 0
        for (i in 0 until childCount) {
            val chip = getChildAt(i)
            if (x > 0 && x + chip.measuredWidth > limit) { x = 0; y += row + gap; row = 0 }
            chip.layout(paddingLeft + x, paddingTop + y, paddingLeft + x + chip.measuredWidth, paddingTop + y + chip.measuredHeight)
            x += chip.measuredWidth + gap
            row = max(row, chip.measuredHeight)
        }
    }
}

/** 검색 칸. 글자가 있으면 지우기 버튼이 나옵니다. */
class DotSearchBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val clear: View

    /** 글자를 바꾸거나 힌트를 넣을 때 씁니다. */
    val input = EditText(context)
    var onQuery: ((String) -> Unit)? = null

    /** 키보드의 검색 버튼 */
    var onSearch: ((String) -> Unit)? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundResource(R.drawable.jm_search)
        setPaddingRelative(context.dpi(18), 0, context.dpi(4), 0)
        val picture = DotIconView(context)
        picture.pitch = 2.2f * resources.displayMetrics.density
        picture.icon = "search"
        picture.onColor = context.getColor(R.color.jm_text_2)
        picture.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(picture, LayoutParams(WRAP, WRAP))
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotSearchBar, defStyleAttr, 0)
        input.hint = a.getString(R.styleable.DotSearchBar_android_hint) ?: context.getString(R.string.jm_search)
        a.recycle()
        input.background = null
        input.textSize = 16f
        input.setTextColor(context.getColor(R.color.jm_text))
        input.setHintTextColor(context.getColor(R.color.jm_text_3))
        input.isSingleLine = true
        input.isSaveEnabled = false
        input.imeOptions = EditorInfo.IME_ACTION_SEARCH
        input.setPaddingRelative(context.dpi(14), 0, 0, 0)
        addView(input, LayoutParams(0, context.dpi(52), 1f))
        clear = roundButton(context, "close", R.string.jm_clear) { input.setText("") }
        clear.setBackgroundResource(R.drawable.jm_btn_plain)
        clear.visibility = View.INVISIBLE
        addView(clear, LayoutParams(context.dpi(48), context.dpi(48)))
        input.onText {
            clear.visibility = if (it.isEmpty()) View.INVISIBLE else View.VISIBLE
            onQuery?.invoke(it)
        }
        input.setOnEditorActionListener { _, action, _ ->
            if (action != EditorInfo.IME_ACTION_SEARCH) false else { onSearch?.invoke(input.text.toString()); true }
        }
    }

    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable("super", super.onSaveInstanceState())
        putString("text", input.text.toString())
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable("super"))
        input.setText(bundle.getString("text"))
    }
}

/** 이름, 도움말, 글자 수가 있는 입력 칸. 오류는 점선 테두리와 아이콘, 문장으로 알립니다. */
class DotTextField @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val note = TextView(context, null, 0, R.style.Jeom_Caption)
    private val counter = TextView(context, null, 0, R.style.Jeom_Caption)
    private val limit: Int

    /** inputType, hint 등은 여기에 바로 넣으세요. */
    val input = EditText(context)
    var text: String
        get() = input.text.toString()
        set(value) { input.setText(value) }
    var onChange: ((String) -> Unit)? = null

    /** 평소에 보이는 설명 */
    var help: String = ""
        set(value) { field = value; refresh() }

    /** 오류 문장. null이면 오류가 없습니다. */
    var error: String? = null
        set(value) {
            if (value != null && value != field) cue(DotSound.Fx.ERROR)
            field = value
            refresh()
        }

    init {
        orientation = VERTICAL
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotTextField, defStyleAttr, 0)
        val label = TextView(context, null, 0, R.style.Jeom_Label)
        label.textSize = 14f
        label.text = a.getString(R.styleable.DotTextField_android_text).orEmpty()
        input.hint = a.getString(R.styleable.DotTextField_android_hint)
        limit = a.getInt(R.styleable.DotTextField_jmCount, 0)
        val first = a.getString(R.styleable.DotTextField_jmDescription).orEmpty()
        a.recycle()
        input.id = View.generateViewId()
        label.labelFor = input.id
        input.setBackgroundResource(R.drawable.jm_input)
        input.textSize = 16f
        input.setTextColor(context.getColor(R.color.jm_text))
        input.setHintTextColor(context.getColor(R.color.jm_text_3))
        input.minHeight = context.dpi(52)
        input.setPaddingRelative(context.dpi(16), 0, context.dpi(16), 0)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.isSaveEnabled = false
        if (limit > 0) input.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(limit))
        val foot = LinearLayout(context)
        foot.gravity = Gravity.CENTER_VERTICAL
        foot.minimumHeight = context.dpi(24)
        note.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        note.compoundDrawablePadding = context.dpi(10)
        foot.addView(note, LayoutParams(0, WRAP, 1f))
        foot.addView(counter, LayoutParams(WRAP, WRAP))
        addView(label, LayoutParams(MATCH, WRAP))
        addView(input, LayoutParams(MATCH, WRAP).apply { topMargin = context.dpi(8) })
        addView(foot, LayoutParams(MATCH, WRAP).apply { topMargin = context.dpi(6) })
        help = first
        input.onText {
            // 고치기 시작하면 오류를 치웁니다
            if (error != null) error = null
            refresh()
            onChange?.invoke(it)
        }
    }

    private fun refresh() {
        val wrong = error
        input.isActivated = wrong != null
        note.text = wrong ?: help
        note.setTextColor(context.getColor(if (wrong != null) R.color.jm_text else R.color.jm_text_2))
        val mark = if (wrong != null) DotIconDrawable(context, "alert", context.getColor(R.color.jm_text), 1.8f) else null
        note.setCompoundDrawablesRelativeWithIntrinsicBounds(mark, null, null, null)
        counter.text = if (limit > 0) "${input.text.length} / $limit" else ""
    }

    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable("super", super.onSaveInstanceState())
        putString("text", text)
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable("super"))
        text = bundle.getString("text").orEmpty()
    }
}

/** 설정 화면의 한 줄. 아이콘, 제목, 설명, 오른쪽 값이나 스위치 */
class DotListRow @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val label = TextView(context, null, 0, R.style.Jeom_Body)
    private val body = TextView(context, null, 0, R.style.Jeom_Caption)
    private val end = TextView(context, null, 0, R.style.Jeom_Caption)
    private val toggle: DotSwitch?
    var title: CharSequence
        get() = label.text
        set(value) { label.text = value }
    var description: CharSequence
        get() = body.text
        set(value) { body.text = value; body.visibility = if (value.isEmpty()) View.GONE else View.VISIBLE }

    /** 오른쪽에 보이는 지금 값 */
    var value: CharSequence
        get() = end.text
        set(value) { end.text = value; end.visibility = if (value.isEmpty()) View.GONE else View.VISIBLE }

    /** 스위치가 있는 줄에서만 씁니다. */
    var checked: Boolean
        get() = toggle?.isChecked ?: false
        set(value) { toggle?.isChecked = value }
    var onCheckedChange: ((Boolean) -> Unit)? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = context.dpi(64)
        setBackgroundResource(R.drawable.jm_row)
        setPaddingRelative(context.dpi(4), context.dpi(10), context.dpi(4), context.dpi(10))
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotListRow, defStyleAttr, 0)
        val icon = a.getString(R.styleable.DotListRow_jmIcon)
        val kind = a.getInt(R.styleable.DotListRow_jmTrailing, 0)
        title = a.getString(R.styleable.DotListRow_android_text).orEmpty()
        description = a.getString(R.styleable.DotListRow_jmDescription).orEmpty()
        value = a.getString(R.styleable.DotListRow_jmValueText).orEmpty()
        val on = a.getBoolean(R.styleable.DotListRow_android_checked, false)
        a.recycle()
        if (icon != null) addView(small(icon, R.color.jm_text), LayoutParams(WRAP, WRAP).apply { marginEnd = context.dpi(18) })
        val texts = LinearLayout(context)
        texts.orientation = VERTICAL
        texts.addView(label, LayoutParams(MATCH, WRAP))
        texts.addView(body, LayoutParams(MATCH, WRAP))
        addView(texts, LayoutParams(0, WRAP, 1f))
        addView(end, LayoutParams(WRAP, WRAP).apply { marginStart = context.dpi(12) })
        if (kind == ARROW) addView(small("forward", R.color.jm_text_2), LayoutParams(WRAP, WRAP).apply { marginStart = context.dpi(10) })
        toggle = if (kind != SWITCH) null else DotSwitch(context).also {
            it.pitch = 5.5f * resources.displayMetrics.density
            it.isChecked = on
            it.isClickable = false
            it.isFocusable = false
            it.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            addView(it, LayoutParams(WRAP, WRAP).apply { marginStart = context.dpi(12) })
        }
        if (kind == SWITCH) {
            isFocusable = true
            setOnClickListener {
                checked = !checked
                cue(if (checked) DotSound.Fx.ON else DotSound.Fx.OFF)
                onCheckedChange?.invoke(checked)
            }
        }
    }

    private fun small(name: String, color: Int) = DotIconView(context).apply {
        pitch = 2.4f * resources.displayMetrics.density
        icon = name
        onColor = context.getColor(color)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (toggle == null) return
        info.className = Switch::class.java.name
        info.isCheckable = true
        info.isChecked = checked
    }

    private companion object {
        const val ARROW = 1
        const val SWITCH = 2
    }
}

/** 접었다 펴는 묶음. 안에 넣은 뷰가 내용이 됩니다. */
class DotFold @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val head = LinearLayout(context)
    private val arrow = DotIconView(context)
    private val name: String
    var onOpen: ((Boolean) -> Unit)? = null
    var open = false
        set(value) { field = value; refresh() }

    init {
        orientation = VERTICAL
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotFold, defStyleAttr, 0)
        name = a.getString(R.styleable.DotFold_android_text).orEmpty()
        val start = a.getBoolean(R.styleable.DotFold_jmOpen, false)
        a.recycle()
        val label = TextView(context, null, 0, R.style.Jeom_Label)
        label.text = name
        label.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        arrow.pitch = 2.4f * resources.displayMetrics.density
        arrow.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        head.gravity = Gravity.CENTER_VERTICAL
        head.minimumHeight = context.dpi(56)
        head.isFocusable = true
        head.addView(label, LayoutParams(0, WRAP, 1f))
        head.addView(arrow, LayoutParams(WRAP, WRAP))
        head.setOnClickListener {
            open = !open
            cue(if (open) DotSound.Fx.OPEN else DotSound.Fx.CLOSE)
            onOpen?.invoke(open)
        }
        addView(head, LayoutParams(MATCH, WRAP))
        open = start
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        refresh()
    }

    private fun refresh() {
        arrow.icon = if (open) "up-small" else "down"
        head.contentDescription = context.getString(if (open) R.string.jm_opened else R.string.jm_closed, name)
        for (i in 1 until childCount) getChildAt(i).visibility = if (open) View.VISIBLE else View.GONE
    }
}

/** 시간 순서. 지난 일은 흰 점, 지금은 하늘색, 앞으로는 꺼진 점 */
class DotTimeline @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    class Step(val time: String, val title: String, val note: String = "")

    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    var steps: List<Step> = emptyList()
        set(value) { field = value; build() }

    /** 지금 단계. 모두 끝났으면 steps.size */
    var current = 0
        set(value) { field = value; build() }

    init {
        setWillNotDraw(false)
        orientation = VERTICAL
    }

    private fun build() {
        removeAllViews()
        steps.forEachIndexed { i, step ->
            val row = LinearLayout(context)
            row.orientation = VERTICAL
            row.setPaddingRelative(context.dpi(36), 0, 0, context.dpi(22))
            val time = TextView(context, null, 0, R.style.Jeom_Caption)
            time.text = step.time
            val title = TextView(context, null, 0, R.style.Jeom_Label)
            title.text = step.title
            title.setTextColor(context.getColor(if (i <= current) R.color.jm_text else R.color.jm_text_2))
            row.addView(time, LayoutParams(MATCH, WRAP))
            row.addView(title, LayoutParams(MATCH, WRAP))
            if (step.note.isNotEmpty()) {
                val note = TextView(context, null, 0, R.style.Jeom_Caption)
                note.text = step.note
                row.addView(note, LayoutParams(MATCH, WRAP))
            }
            val state = if (i < current) R.string.jm_done else if (i == current) R.string.jm_now else R.string.jm_later
            row.contentDescription = listOf(step.time, step.title, step.note, context.getString(state)).filter { it.isNotEmpty() }.joinToString()
            row.isFocusable = true
            addView(row, LayoutParams(MATCH, WRAP))
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val x = 10 * density
        for (i in 0 until childCount) {
            val y = getChildAt(i).top + 10 * density
            paint.strokeWidth = 13 * density
            paint.color = context.getColor(if (i < current) R.color.jm_dot_on else if (i == current) R.color.jm_accent else R.color.jm_control)
            canvas.drawPoint(x, y, paint)
            val next = getChildAt(i + 1) ?: continue
            paint.strokeWidth = 4 * density
            paint.color = context.getColor(if (i < current) R.color.jm_dot_on else R.color.jm_control)
            var dot = y + 14 * density
            while (dot < next.top + 2 * density) {
                canvas.drawPoint(x, dot, paint)
                dot += 7 * density
            }
        }
    }
}

/**
 * 확인 창.
 * DotDialog(this).icon("trash").title("지울까요?").message("되돌릴 수 없습니다").action("지우기") { … }.show()
 */
class DotDialog(context: Context) : Dialog(context, R.style.ThemeOverlay_Jeom_Dialog) {
    private val body = LinearLayout(context)
    private val buttons = LinearLayout(context)
    private var cancelText = context.getString(R.string.jm_cancel)

    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        body.orientation = LinearLayout.VERTICAL
        val pad = context.dpi(26)
        body.setPadding(pad, pad, pad, context.dpi(20))
    }

    fun icon(name: String): DotDialog {
        val picture = DotIconView(context)
        picture.pitch = context.dpi(4).toFloat()
        picture.icon = name
        picture.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        body.addView(picture, 0, LinearLayout.LayoutParams(WRAP, WRAP).apply { bottomMargin = context.dpi(18) })
        return this
    }

    private fun add(text: String, style: Int, top: Int) {
        val view = TextView(context, null, 0, style)
        view.text = text
        body.addView(view, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = context.dpi(top) })
    }

    fun title(text: String): DotDialog { add(text, R.style.Jeom_Subtitle, 0); return this }

    fun message(text: String): DotDialog { add(text, R.style.Jeom_Body, 8); return this }

    fun cancelLabel(text: String): DotDialog { cancelText = text; return this }

    /** 강조 버튼. 누르면 창이 닫힙니다. */
    fun action(text: String, onClick: () -> Unit): DotDialog {
        buttons.addView(button(text, R.drawable.jm_btn_primary, R.color.jm_bg) { dismiss(); onClick() }, LinearLayout.LayoutParams(0, WRAP, 1f).apply { marginStart = context.dpi(10) })
        return this
    }

    private fun button(text: String, background: Int, color: Int, onClick: () -> Unit) = DotButton(context).apply {
        this.text = text
        isAllCaps = false
        stateListAnimator = null
        setBackgroundResource(background)
        setTextColor(context.getColor(color))
        minHeight = context.dpi(48)
        setOnClickListener { onClick() }
    }

    override fun show() {
        if (buttons.parent == null) {
            buttons.addView(button(cancelText, R.drawable.jm_btn_line, R.color.jm_text) { cancel() }, 0, LinearLayout.LayoutParams(0, WRAP, 1f))
            body.addView(buttons, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = context.dpi(26) })
            setContentView(body)
        }
        super.show()
        // 되돌릴 수 없는 일을 묻기 전에
        body.cue(DotSound.Fx.WARN)
    }

    override fun dismiss() {
        if (isShowing) body.cue(DotSound.Fx.CLOSE)
        super.dismiss()
    }
}

/** 작은 재생 바. 하단 바 위에 둡니다. */
class DotPlayerBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val label = TextView(context, null, 0, R.style.Jeom_Label)
    private val body = TextView(context, null, 0, R.style.Jeom_Caption)
    private val toggle: ImageButton
    private val line: DotMeterView
    private val moving = DotPlayingView(context)
    var title: CharSequence
        get() = label.text
        set(value) { label.text = value }
    var artist: CharSequence
        get() = body.text
        set(value) { body.text = value }
    var playing = false
        set(value) {
            field = value
            moving.running = value
            toggle.setImageDrawable(DotIconDrawable(context, if (value) "pause" else "play"))
            toggle.contentDescription = context.getString(if (value) R.string.jm_pause else R.string.jm_play)
        }

    /** 0~1 */
    var progress = 0f
        set(value) { field = value; line.value = value.coerceIn(0f, 1f) * 100 }

    /** 버튼을 누르면 바뀔 재생 상태가 옵니다. */
    var onToggle: ((Boolean) -> Unit)? = null
    var onNext: (() -> Unit)? = null

    init {
        orientation = VERTICAL
        setBackgroundResource(R.drawable.jm_player)
        setPadding(context.dpi(16), context.dpi(8), context.dpi(8), context.dpi(12))
        val row = LinearLayout(context)
        row.gravity = Gravity.CENTER_VERTICAL
        moving.pitch = 3.6f * resources.displayMetrics.density
        row.addView(moving, LayoutParams(WRAP, WRAP))
        val texts = LinearLayout(context)
        texts.orientation = VERTICAL
        label.maxLines = 1
        label.ellipsize = android.text.TextUtils.TruncateAt.END
        body.maxLines = 1
        body.ellipsize = android.text.TextUtils.TruncateAt.END
        texts.addView(label, LayoutParams(MATCH, WRAP))
        texts.addView(body, LayoutParams(MATCH, WRAP))
        row.addView(texts, LayoutParams(0, WRAP, 1f).apply { marginStart = context.dpi(16) })
        toggle = roundButton(context, "play", R.string.jm_play) {
            playing = !playing
            onToggle?.invoke(playing)
        }
        toggle.setBackgroundResource(R.drawable.jm_btn_plain)
        val next = roundButton(context, "next", R.string.jm_next) { onNext?.invoke() }
        next.setBackgroundResource(R.drawable.jm_btn_plain)
        row.addView(toggle, LayoutParams(context.dpi(48), context.dpi(48)))
        row.addView(next, LayoutParams(context.dpi(48), context.dpi(48)))
        addView(row, LayoutParams(MATCH, WRAP))
        val a = context.obtainStyledAttributes(attrs, R.styleable.DotPlayerBar, defStyleAttr, 0)
        title = a.getString(R.styleable.DotPlayerBar_android_text).orEmpty()
        artist = a.getString(R.styleable.DotPlayerBar_jmDescription).orEmpty()
        val start = a.getFloat(R.styleable.DotPlayerBar_jmValue, 0f)
        a.recycle()
        line = DotMeterView(context)
        addView(line, LayoutParams(MATCH, WRAP).apply { topMargin = context.dpi(6); marginEnd = context.dpi(8) })
        progress = start
        playing = false
    }
}
