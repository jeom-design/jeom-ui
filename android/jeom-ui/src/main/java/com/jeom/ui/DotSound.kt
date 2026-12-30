// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View

/**
 * 상황에 맞는 소리. 처음에는 꺼져 있고, 켜면 JEOM UI 컴포넌트가 스스로 소리를 냅니다.
 *
 * DotSound.setEnabled(context, true)               // 소리 설정. 다음에 열어도 그대로입니다
 * DotSound.play(context, DotSound.Fx.SUCCESS)      // 직접 낼 때
 * DotSound.set(button, DotSound.Fx.SEND)           // 이 버튼은 다른 소리로
 * DotSound.mute(layout)                            // 이 안에서는 조용히
 * val bell = DotSound.loop(context, R.raw.jeom_ring_gori); bell?.stop()
 *
 * 효과음은 시스템 소리 크기를 따르고, 무음이나 진동 모드에서는 나지 않습니다.
 */
object DotSound {
    /** rank: 한 번 조작에 소리는 하나만 냅니다. 숫자가 큰 쪽이 남습니다 */
    enum class Fx(internal val res: Int, internal val rank: Int = 8) {
        TAP(R.raw.jeom_fx_tap, 1), TICK(R.raw.jeom_fx_tick, 4), HOLD(R.raw.jeom_fx_hold), KEY(R.raw.jeom_fx_key), DELETE(R.raw.jeom_fx_delete),
        SELECT(R.raw.jeom_fx_select, 3), LIMIT(R.raw.jeom_fx_limit), PICK(R.raw.jeom_fx_pick), DROP(R.raw.jeom_fx_drop),
        OPEN(R.raw.jeom_fx_open, 6), CLOSE(R.raw.jeom_fx_close, 5), SWIPE(R.raw.jeom_fx_swipe, 2), REFRESH(R.raw.jeom_fx_refresh),
        ON(R.raw.jeom_fx_on), OFF(R.raw.jeom_fx_off), SUCCESS(R.raw.jeom_fx_success), ERROR(R.raw.jeom_fx_error), WARN(R.raw.jeom_fx_warn), LIKE(R.raw.jeom_fx_like),
        SEND(R.raw.jeom_fx_send), RECEIVE(R.raw.jeom_fx_receive), LOCK(R.raw.jeom_fx_lock), UNLOCK(R.raw.jeom_fx_unlock),
        LISTEN(R.raw.jeom_fx_listen), LISTEN_END(R.raw.jeom_fx_listen_end), CHARGE(R.raw.jeom_fx_charge),
    }

    private const val PREFS = "jeom_ui"
    private const val KEY = "sound"
    private val main = Handler(Looper.getMainLooper())
    private var saved: Boolean? = null
    private var pool: SoundPool? = null
    private val ids = HashMap<Fx, Int>()
    private val ready = HashSet<Int>()

    /** 아직 불러오는 중이라 기다리는 소리: 번호 → (낼 시각의 끝, 크기) */
    private val late = HashMap<Int, Pair<Long, Float>>()
    private var waiting: Fx? = null
    private var waitingRank = 0
    private var quiet = false
    private var lastTick = 0L

    /** 효과음 크기 0~1. 기기의 소리 크기에 곱해집니다. */
    var volume = 1f
        set(value) { field = value.coerceIn(0f, 1f) }

    /** 상황별로 바꾸거나 끕니다. DotSound.map[Fx.TAP] = null 이면 누르기 소리가 나지 않습니다. */
    val map = HashMap<Fx, Fx?>()

    fun isEnabled(context: Context): Boolean =
        saved ?: context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false).also { saved = it }

    fun setEnabled(context: Context, enabled: Boolean) {
        saved = enabled
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, enabled).apply()
        if (enabled) preload(context) else release()
    }

    /** 미리 불러 둡니다. 앱을 열 때 부르면 첫 소리부터 늦지 않습니다. 소리가 꺼져 있으면 아무 일도 하지 않습니다. */
    fun preload(context: Context) {
        if (isEnabled(context)) open(context)
    }

    private fun open(context: Context): SoundPool {
        pool?.let { return it }
        val made = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
        ).build()
        made.setOnLoadCompleteListener { _, id, status ->
            if (status != 0) return@setOnLoadCompleteListener
            ready.add(id)
            // 효과음은 늦게 나느니 안 나는 편이 낫습니다
            late.remove(id)?.let { (until, size) -> if (SystemClock.uptimeMillis() <= until) made.play(id, size, size, 1, 0, 1f) }
        }
        pool = made
        val app = context.applicationContext ?: context
        for (fx in Fx.values()) ids[fx] = made.load(app, fx.res, 1)
        return made
    }

    /** 직접 냅니다. 소리 설정이 꺼져 있으면 내지 않습니다. force면 설정과 상관없이 냅니다(설정 화면의 미리 듣기). */
    @JvmOverloads
    fun play(context: Context, fx: Fx, volume: Float = 1f, force: Boolean = false) {
        if (!force && !isEnabled(context)) return
        // 직접 낸 소리가 있으면 같은 조작에서 컴포넌트가 내려던 소리는 뺍니다
        waiting = null
        quiet = true
        main.post { quiet = false }
        start(context, fx, volume)
    }

    private fun start(context: Context, fx: Fx, volume: Float) {
        val pool = open(context)
        val id = ids[fx] ?: return
        val size = (volume * this.volume).coerceIn(0f, 1f)
        if (id in ready) pool.play(id, size, size, 1, 0, 1f) else late[id] = SystemClock.uptimeMillis() + 250 to size
    }

    /** 컴포넌트가 부릅니다. 같은 순간에 여러 번 불려도 하나만 납니다. 직접 만든 뷰에서도 쓸 수 있습니다. */
    @JvmOverloads
    fun cue(context: Context, fx: Fx, view: View? = null) {
        if (quiet || !isEnabled(context)) return
        if (map.containsKey(fx) && map[fx] == null) return
        val own = ownOf(view)
        if (own === MUTED) return
        val next = own as? Fx ?: map[fx] ?: fx
        val rank = if (own is Fx) 9 else fx.rank
        val before = waiting
        if (before != null && waitingRank >= rank) return
        waiting = next
        waitingRank = rank
        if (before == null) {
            val app = context.applicationContext ?: context
            main.post { flush(app) }
        }
    }

    private fun flush(context: Context) {
        val fx = waiting ?: return
        waiting = null
        if (!isEnabled(context)) return
        if (fx == Fx.TICK) {
            val now = SystemClock.uptimeMillis()
            if (now - lastTick < 28) return
            lastTick = now
        }
        start(context, fx, if (fx == Fx.TICK) 0.6f else 1f)
    }

    private val MUTED = Any()

    private fun ownOf(view: View?): Any? {
        var at: Any? = view
        while (at is View) {
            at.getTag(R.id.jm_sound)?.let { return it }
            at = at.parent
        }
        return null
    }

    /** 이 뷰는 언제나 이 소리를 냅니다. */
    fun set(view: View, fx: Fx) = view.setTag(R.id.jm_sound, fx)

    /** 이 뷰와 안에 든 뷰는 소리를 내지 않습니다. */
    fun mute(view: View) = view.setTag(R.id.jm_sound, MUTED)

    /** set과 mute를 되돌립니다. */
    fun clear(view: View) = view.setTag(R.id.jm_sound, null)

    /** 불러 둔 효과음을 내려놓습니다. 다음에 낼 때 다시 불러옵니다. */
    fun release() {
        waiting = null
        late.clear()
        ready.clear()
        ids.clear()
        pool?.release()
        pool = null
    }

    /** 멈출 때까지 되풀이하는 소리. stop()을 부르지 않으면 계속 납니다. */
    class Loop internal constructor(private var player: MediaPlayer?) {
        val playing get() = player != null

        fun setVolume(volume: Float) { player?.setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f)) }

        fun stop() {
            player?.let { it.stop(); it.release() }
            player = null
        }
    }

    /**
     * 벨소리와 알람. 소리 설정과 상관없이 나고, 화면을 닫을 때 stop()을 불러야 합니다.
     * alarm이 true면 알람 소리 크기를, 아니면 벨소리 크기를 따릅니다. 재생할 수 없으면 null
     */
    @JvmOverloads
    fun loop(context: Context, sound: Int, alarm: Boolean = false): Loop? {
        val attributes = AudioAttributes.Builder()
            .setUsage(if (alarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val session = (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.generateAudioSessionId() ?: 0
        val player = MediaPlayer.create(context, sound, attributes, session) ?: return null
        player.isLooping = true
        player.start()
        return Loop(player)
    }

    /** 알림 채널에 넣을 주소. 앱을 업데이트해도 바뀌지 않도록 번호 대신 이름을 씁니다. */
    fun uri(context: Context, sound: Int): Uri =
        Uri.parse("android.resource://${context.packageName}/raw/${context.resources.getResourceEntryName(sound)}")
}
