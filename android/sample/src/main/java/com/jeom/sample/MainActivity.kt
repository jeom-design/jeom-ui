// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.sample

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.jeom.ui.*
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/** 컴포넌트를 묶음별로 보여 주는 예제 앱 */
class MainActivity : Activity(), SensorEventListener {
    private lateinit var scroll: ScrollView
    private lateinit var bar: DotAppBar
    private lateinit var nav: DotBottomBar
    private val titles = listOf("그래프와 계기판", "손으로 조작하는 입력", "움직임과 화면 부품", "하단 바", "사운드, 위젯, 알림", "2.0 컴포넌트", "사운드")
    private var loop: DotSound.Loop? = null
    private var looping: DotListRow? = null
    private var compass: DotCompassView? = null
    private var level: DotLevelView? = null
    private var page = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        scroll = findViewById(R.id.scroll)
        bar = findViewById(R.id.bar)
        nav = findViewById(R.id.nav)
        padForSystemBars()
        DotSound.preload(this)
        val root = findViewById<android.view.ViewGroup>(R.id.root)
        nav.onSelect = { index -> DotTransition.run(root) { open(index) } }
        val refresh = findViewById<DotPullRefresh>(R.id.refresh)
        refresh.onRefresh = { refresh.postDelayed({ refresh.refreshing = false }, 1200) }
        page = savedInstanceState?.getInt("page") ?: 0
        nav.selected = if (page > 4) 4 else page
        open(page)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("page", page)
    }

    /** Android 15부터 화면이 시스템 바 밑까지 그려지므로 그만큼 띄웁니다. */
    @Suppress("DEPRECATION")
    private fun padForSystemBars() {
        val root = findViewById<View>(R.id.root)
        root.setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        if (Build.VERSION.SDK_INT >= 26) {
            val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            if (!night) root.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun open(index: Int) {
        stopLoop()
        page = index
        compass = null
        level = null
        bar.title = titles[index]
        scroll.removeAllViews()
        scroll.scrollTo(0, 0)
        when (index) {
            0 -> { layoutInflater.inflate(R.layout.page_charts, scroll); charts() }
            1 -> { layoutInflater.inflate(R.layout.page_inputs, scroll); inputs() }
            2 -> { layoutInflater.inflate(R.layout.page_motion, scroll); motion() }
            3 -> { layoutInflater.inflate(R.layout.page_nav, scroll); bars() }
            4 -> { layoutInflater.inflate(R.layout.page_widgets, scroll); widgets() }
            6 -> { layoutInflater.inflate(R.layout.page_sound, scroll); sounds() }
            else -> {
                // 2.0 예제는 ScrollView로 되어 있어 안쪽만 꺼내 씁니다
                val old = layoutInflater.inflate(com.jeom.ui.R.layout.jm_sample_components, scroll, false) as ScrollView
                val content = old.getChildAt(0)
                old.removeView(content)
                scroll.addView(content)
            }
        }
    }

    private fun charts() {
        val live = findViewById<DotLiveView>(R.id.live)
        var t = 0
        val feed = object : Runnable {
            override fun run() {
                if (!live.isAttachedToWindow) return
                live.push(50 + 28 * sin(t++ * 0.25f) + Random.nextFloat() * 16)
                live.postDelayed(this, 250)
            }
        }
        live.post(feed)
        compass = findViewById(R.id.compass)
        level = findViewById(R.id.level)
        val score = findViewById<DotScoreView>(R.id.score)
        findViewById<View>(R.id.score_up).setOnClickListener { score.setScore(score.home, score.away + 1) }
        // 기록이 없으므로 보기용 값을 만듭니다
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val random = Random(7)
        findViewById<DotYearView>(R.id.year).setLevels(DotDate.today().year, IntArray(today) { random.nextInt(4) })
    }

    private fun bars() {
        for (id in listOf(R.id.nav_bar, R.id.nav_pill, R.id.nav_line, R.id.nav_ring)) findViewById<DotBottomBar>(id).setBadge(2, true)
        val center = findViewById<DotBottomBar>(R.id.nav_center)
        center.setAction("plus", "새로 만들기") { DotSnack.show(center, "가운데 버튼을 눌렀어요", "plus") }
    }

    private fun inputs() {
        val field = findViewById<DotTextField>(R.id.field)
        findViewById<View>(R.id.field_check).setOnClickListener {
            if (field.text.isBlank()) field.error = "이름을 적어 주세요" else DotSnack.show(field, "저장했어요", "check")
        }
        val degrees = findViewById<DotTextView>(R.id.dial_text)
        findViewById<DotDial>(R.id.dial).onValueChange = { value, _ -> degrees.text = (if (value % 1f == 0f) value.toInt().toString() else value.toString()) + "°" }
        val slide = findViewById<DotSlideButton>(R.id.slide)
        slide.onConfirm = {
            DotSnack.show(slide, "확인했어요", "check")
            slide.postDelayed({ slide.reset() }, 1500)
        }
        val hold = findViewById<DotHoldButton>(R.id.hold)
        hold.onConfirm = {
            DotSnack.show(hold, "지웠어요", "trash", "되돌리기") { DotSnack.show(hold, "되돌렸어요", "undo") }
            hold.reset()
        }
        val pattern = findViewById<DotPatternLock>(R.id.pattern)
        val message = findViewById<TextView>(R.id.pattern_text)
        pattern.onTooShort = { message.text = "점을 네 개 이상 이어 주세요" }
        pattern.onPattern = { path ->
            message.text = "점 ${path.size}개를 이었어요"
            DotSound.play(this, DotSound.Fx.UNLOCK)
            pattern.postDelayed({ pattern.clear() }, 900)
        }
        val keypad = findViewById<DotKeypad>(R.id.keypad)
        // 예제라서 아무 번호나 받습니다. 실제 앱에서는 번호를 저장하거나 로그에 남기지 마세요
        keypad.onComplete = {
            DotSnack.show(keypad, "네 자리를 모두 눌렀어요", "check")
            keypad.clear()
        }
        val editor = findViewById<DotEditor>(R.id.editor)
        findViewById<View>(R.id.editor_clear).setOnClickListener { editor.clear() }
    }

    private fun motion() {
        val root = findViewById<android.view.ViewGroup>(R.id.root)
        val styles = mapOf(R.id.wipe to DotTransition.Style.WIPE, R.id.circle to DotTransition.Style.CIRCLE, R.id.scatter to DotTransition.Style.SCATTER)
        for ((id, style) in styles) findViewById<View>(id).setOnClickListener { DotTransition.run(root, style) {} }
        val countdown = findViewById<DotCountdownView>(R.id.countdown)
        val start = findViewById<DotButton>(R.id.countdown_start)
        start.setOnClickListener {
            if (countdown.counting) countdown.pause() else if (countdown.remaining == 0) countdown.start(90) else countdown.resume()
            start.text = if (countdown.counting) "멈춤" else "계속"
        }
        countdown.onFinish = { start.text = "다시"; DotSnack.show(countdown, "시간이 다 됐어요", "alarm") }
        voice()
        findViewById<DotImageView>(R.id.photo).setImageBitmap(scene())
        val save = findViewById<DotButton>(R.id.save)
        save.setOnClickListener {
            save.busy = true
            save.postDelayed({ save.busy = false; DotSnack.show(save, "저장했어요", "check") }, 1600)
        }
        val snack = findViewById<View>(R.id.snack)
        snack.setOnClickListener { DotSnack.show(snack, "메일을 보관했어요", "mail", "되돌리기") }
        val face = findViewById<DotFaceView>(R.id.face)
        findViewById<View>(R.id.face_next).setOnClickListener {
            val moods = DotFaceView.Mood.values()
            face.mood = moods[(face.mood.ordinal + 1) % moods.size]
        }
        findViewById<DotPlayerBar>(R.id.player).playing = true
        val timeline = findViewById<DotTimeline>(R.id.timeline)
        timeline.steps = listOf(
            DotTimeline.Step("오전 9:20", "주문 확인"), DotTimeline.Step("오후 1:05", "보냄", "예시 택배"),
            DotTimeline.Step("오후 3:40", "배송 중", "동네 물류 센터"), DotTimeline.Step("저녁 예정", "도착"),
        )
        timeline.current = 2
        findViewById<View>(R.id.dialog).setOnClickListener { view ->
            DotDialog(this).icon("trash").title("사진을 지울까요?").message("지우면 되돌릴 수 없습니다.")
                .action("지우기") { DotSnack.show(view, "지웠어요", "trash") }.show()
        }
        val pager = findViewById<DotPagerDots>(R.id.pager)
        var at = 0f
        val turn = object : Runnable {
            override fun run() {
                if (!pager.isAttachedToWindow) return
                at = (at + 0.04f) % 8f
                pager.setPosition(if (at > 4f) 8f - at else at)
                pager.postDelayed(this, 40)
            }
        }
        pager.post(turn)
        val empty = findViewById<DotEmptyView>(R.id.empty)
        empty.setAction("파일 더하기") { DotSnack.show(empty, "예제라서 더할 파일이 없어요") }
    }

    private fun voice() {
        val voice = findViewById<DotVoiceView>(R.id.voice)
        val label = findViewById<TextView>(R.id.voice_text)
        val names = listOf("대기 중", "듣는 중", "생각하는 중", "말하는 중")
        findViewById<View>(R.id.voice_next).setOnClickListener {
            val states = DotVoiceView.State.values()
            voice.state = states[(voice.state.ordinal + 1) % states.size]
            label.text = names[voice.state.ordinal]
        }
        DotSound.mute(findViewById(R.id.voice_next))
        // 마이크 대신 만든 값입니다
        val feed = object : Runnable {
            override fun run() {
                if (!voice.isAttachedToWindow) return
                voice.push(Random.nextFloat())
                voice.postDelayed(this, 110)
            }
        }
        voice.post(feed)
    }

    /** 사진 대신 쓸 그림. 밤하늘, 달, 언덕 */
    private fun scene(): Bitmap {
        val bitmap = Bitmap.createBitmap(560, 340, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (y in 0 until 340) {
            val g = 12 + y * 70 / 340
            paint.color = (0xFF shl 24) or (g shl 16) or (g shl 8) or g
            canvas.drawRect(0f, y.toFloat(), 560f, y + 1f, paint)
        }
        paint.color = 0xFFF4F4F4.toInt()
        canvas.drawCircle(400f, 100f, 58f, paint)
        paint.color = 0xFFC8C8C8.toInt()
        canvas.drawCircle(380f, 88f, 13f, paint)
        canvas.drawCircle(418f, 120f, 9f, paint)
        for (x in 0 until 560) {
            val far = 235 - 55 * sin(x / 560f * PI.toFloat() * 1.6f + 0.4f)
            val near = 290 - 40 * abs(sin(x / 560f * PI.toFloat() * 2.2f + 1.9f))
            paint.color = 0xFF8C8C8C.toInt()
            canvas.drawRect(x.toFloat(), far, x + 1f, 340f, paint)
            paint.color = 0xFF050505.toInt()
            canvas.drawRect(x.toFloat(), near, x + 1f, 340f, paint)
        }
        return bitmap
    }

    private fun widgets() {
        val kinds = mapOf(
            R.id.pin_clock to ClockWidget::class.java, R.id.pin_date to DateWidget::class.java, R.id.pin_battery to BatteryWidget::class.java,
            R.id.pin_weather to WeatherWidget::class.java, R.id.pin_goal to GoalWidget::class.java, R.id.pin_music to MusicWidget::class.java,
        )
        for ((id, type) in kinds) findViewById<View>(id).setOnClickListener { pin(it, type) }
        // 보기용 값
        DotWeatherWidget.update(this, WeatherWidget::class.java, "예시 지역", 7, "rain", "약한 비")
        DotGoalWidget.update(this, GoalWidget::class.java, "걸음", 8214, 10000, "걸음")
        DotMusicWidget.update(this, MusicWidget(), "새벽 산책", "예시 음악가", true, 0.4f)
        findViewById<View>(R.id.older).setOnClickListener { DotTransition.run(findViewById(R.id.root)) { open(5) } }
        findViewById<View>(R.id.sounds).setOnClickListener { DotTransition.run(findViewById(R.id.root)) { open(6) } }
        findViewById<View>(R.id.notify).setOnClickListener { sendNotification() }
    }

    private fun sounds() {
        val switch = findViewById<DotListRow>(R.id.sound_on)
        switch.checked = DotSound.isEnabled(this)
        switch.onCheckedChange = { on ->
            DotSound.setEnabled(this, on)
            // 켠 순간에는 아직 꺼져 있었으므로 직접 냅니다
            if (on) DotSound.play(this, DotSound.Fx.ON)
        }
        val size = findViewById<DotSlider>(R.id.sound_volume)
        size.value = DotSound.volume * 100
        size.onValueChange = { value, _ -> DotSound.volume = value / 100 }
        val list = findViewById<LinearLayout>(R.id.sound_list)
        for ((fx, text) in EFFECTS) {
            val row = DotListRow(this)
            row.title = text.first
            row.description = text.second
            row.value = fx.name.lowercase()
            row.isFocusable = true
            row.setOnClickListener { DotSound.play(this, fx, force = true) }
            list.addView(row)
        }
        val loops = findViewById<LinearLayout>(R.id.sound_loops)
        for ((sound, name) in LOOPS) {
            val row = DotListRow(this)
            row.title = name
            row.isFocusable = true
            row.setOnClickListener {
                val same = looping === row
                stopLoop()
                if (same) return@setOnClickListener
                loop = DotSound.loop(this, sound, alarm = name.startsWith("알람"))
                if (loop != null) { looping = row; row.value = "재생 중" }
            }
            loops.addView(row)
        }
        findViewById<View>(R.id.sound_notify).setOnClickListener { sendMessage() }
    }

    private fun stopLoop() {
        loop?.stop()
        loop = null
        looping?.value = ""
        looping = null
    }

    override fun onDestroy() {
        stopLoop()
        super.onDestroy()
    }

    private fun sendMessage() {
        if (!canNotify()) return
        DotNotification.channel(this, "message", "메시지", com.jeom.ui.R.raw.jeom_noti_tok)
        val notification = DotNotification.progress(this, "message", "chat", "새 메시지", "톡 소리로 알립니다", 1f, 1f, ongoing = false)
        getSystemService(NotificationManager::class.java).notify(2, notification)
    }

    private fun canNotify(): Boolean {
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return true
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), if (page == 6) 2 else 1)
        return false
    }

    private fun pin(button: View, type: Class<out DotWidget>) {
        val manager = AppWidgetManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= 26 && manager.isRequestPinAppWidgetSupported) manager.requestPinAppWidget(ComponentName(this, type), null, null)
        else DotSnack.show(button, "홈 화면을 길게 눌러 위젯을 더해 주세요")
    }

    private fun sendNotification() {
        if (!canNotify()) return
        DotNotification.channel(this, "progress", "진행 상황")
        val notification = DotNotification.progress(this, "progress", "download", "사진 옮기는 중", "128장 중 82장", 82f, 128f, ongoing = false)
        getSystemService(NotificationManager::class.java).notify(1, notification)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) { if (requestCode == 2) sendMessage() else sendNotification() }
    }

    // ───── 나침반과 수평계 ─────

    override fun onResume() {
        super.onResume()
        val sensors = getSystemService(SensorManager::class.java)
        sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        stopLoop()
        getSystemService(SensorManager::class.java).unregisterListener(this)
        super.onPause()
    }

    private val rotation = FloatArray(9)
    private val angles = FloatArray(3)

    override fun onSensorChanged(event: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(rotation, event.values)
        SensorManager.getOrientation(rotation, angles)
        compass?.heading = Math.toDegrees(angles[0].toDouble()).toFloat()
        // 30도 기울면 끝까지 갑니다. 물방울은 높은 쪽으로 움직입니다
        level?.setTilt(-angles[2] * 2, angles[1] * 2)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        val EFFECTS = listOf(
            DotSound.Fx.TAP to ("누르기" to "일반 버튼을 누를 때"),
            DotSound.Fx.TICK to ("눈금" to "다이얼, 휠, 슬라이더가 한 칸 움직일 때"),
            DotSound.Fx.HOLD to ("꾹" to "길게 누르기와 밀어서 확인이 끝났을 때"),
            DotSound.Fx.KEY to ("키" to "키패드와 비밀번호 숫자를 누를 때"),
            DotSound.Fx.DELETE to ("지우기" to "한 글자씩 지울 때"),
            DotSound.Fx.SELECT to ("고르기" to "칩, 묶음 버튼, 탭에서 하나를 고를 때"),
            DotSound.Fx.LIMIT to ("끝" to "다이얼과 슬라이더가 끝에 닿아 더 안 움직일 때"),
            DotSound.Fx.PICK to ("들기" to "길게 눌러 끌기 시작할 때"),
            DotSound.Fx.DROP to ("놓기" to "끌던 것을 내려놓을 때"),
            DotSound.Fx.OPEN to ("열기" to "아래 창, 메뉴, 접힌 칸이 열릴 때"),
            DotSound.Fx.CLOSE to ("닫기" to "열린 창이 닫힐 때"),
            DotSound.Fx.SWIPE to ("넘기기" to "쪽을 넘기거나 화면이 바뀔 때"),
            DotSound.Fx.REFRESH to ("새로고침" to "당겨서 새로고침이 걸렸을 때"),
            DotSound.Fx.ON to ("켜기" to "스위치와 체크가 켜질 때. 하늘색 음으로 올라갑니다."),
            DotSound.Fx.OFF to ("끄기" to "꺼질 때. 하늘색 없이 내려갑니다."),
            DotSound.Fx.SUCCESS to ("됐어요" to "저장, 결제, 전송이 끝났을 때"),
            DotSound.Fx.ERROR to ("틀림" to "비밀번호가 틀리거나 입력이 잘못됐을 때. 하늘색이 없습니다."),
            DotSound.Fx.WARN to ("주의" to "지우기처럼 되돌릴 수 없는 일을 묻기 전"),
            DotSound.Fx.LIKE to ("좋아요" to "하트, 별점, 저장 표시를 켤 때"),
            DotSound.Fx.SEND to ("보내기" to "메시지나 글을 보낼 때"),
            DotSound.Fx.RECEIVE to ("받기" to "열려 있는 대화에 새 말풍선이 올 때"),
            DotSound.Fx.LOCK to ("잠금" to "화면이나 항목을 잠글 때"),
            DotSound.Fx.UNLOCK to ("풀림" to "패턴이나 비밀번호가 맞았을 때"),
            DotSound.Fx.LISTEN to ("듣기 시작" to "음성 입력이 켜질 때"),
            DotSound.Fx.LISTEN_END to ("듣기 끝" to "음성 입력이 꺼질 때"),
            DotSound.Fx.CHARGE to ("충전" to "충전기를 꽂았을 때"),
        )
        val LOOPS = listOf(
            R.raw.jeom_ring_gori to "벨소리, 고리",
            R.raw.jeom_ring_gyeokja to "벨소리, 격자",
            R.raw.jeom_ring_mulgyeol to "벨소리, 물결",
            R.raw.jeom_alarm_saebyeok to "알람, 새벽",
            R.raw.jeom_alarm_maekbak to "알람, 맥박",
            R.raw.jeom_alarm_yeoldusi to "알람, 열두 시",
        )
    }
}
