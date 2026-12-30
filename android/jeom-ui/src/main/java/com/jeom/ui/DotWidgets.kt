// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Icon
import android.os.BatteryManager
import android.media.AudioAttributes
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/** 도트 모양의 다섯 색 */
class DotColors(val off: Int, val control: Int, val dim: Int, val on: Int, val accent: Int) {
    companion object {
        /** 지금 테마의 색 */
        fun of(context: Context) = DotColors(
            context.getColor(R.color.jm_dot_off), context.getColor(R.color.jm_control),
            context.getColor(R.color.jm_dot_dim), context.getColor(R.color.jm_dot_on), context.getColor(R.color.jm_accent),
        )

        /** 홈 화면 위젯. 배경화면과 테마가 바뀌어도 읽히도록 늘 어둡습니다. */
        fun widget(context: Context) = DotColors(
            context.getColor(R.color.jm_widget_off), context.getColor(R.color.jm_widget_control),
            context.getColor(R.color.jm_widget_dim), context.getColor(R.color.jm_widget_on), context.getColor(R.color.jm_widget_accent),
        )

        /** 알림 창. 밝은 배경과 어두운 배경 양쪽에서 보이는 색 */
        fun notification(context: Context) = context.getColor(R.color.jm_notification_dot).let {
            DotColors(context.getColor(R.color.jm_notification_off), it, it, it, it)
        }
    }
}

/** 도트 모양을 비트맵으로 그립니다. 위젯, 알림, 공유 이미지처럼 뷰를 못 쓰는 곳에 씁니다. */
object DotRender {
    fun bitmap(context: Context, shape: DotShape, pitchDp: Float, colors: DotColors = DotColors.of(context), ratio: Float = DotCore.RATIO): Bitmap {
        DotView.loadHangul(context)
        val p = pitchDp * context.resources.displayMetrics.density
        val bitmap = Bitmap.createBitmap(max(1, ceil(shape.w * p).toInt()), max(1, ceil(shape.h * p).toInt()), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = p * ratio
        fun draw(dots: Dots, color: Int) {
            paint.color = color
            for (k in 0 until dots.size step 2) canvas.drawPoint((dots.data[k] + 0.5f) * p, (dots.data[k + 1] + 0.5f) * p, paint)
        }
        draw(shape.off, colors.off)
        draw(shape.ctl, colors.control)
        draw(shape.dim, colors.dim)
        draw(shape.on, colors.on)
        draw(shape.sky, colors.accent)
        return bitmap
    }

    /** 도트 글자 비트맵 */
    fun text(context: Context, text: String, pitchDp: Float, colors: DotColors = DotColors.of(context), mark: IntRange? = null): Bitmap {
        DotView.loadHangul(context)
        return bitmap(context, DotCore.text(text, mark), pitchDp, colors)
    }

    /** 상태 표시줄과 빠른 설정에 쓰는 한 가지 색 아이콘 */
    fun icon(context: Context, name: String): Icon {
        val white = DotColors(0, 0, 0, -1, -1)
        return Icon.createWithBitmap(bitmap(context, DotCore.icon(name), 24f / 9f, white, DotCore.smallRatio(name)))
    }
}

/** 홈 화면 위젯의 바탕. 앱의 AndroidManifest.xml에 receiver로 등록해야 나타납니다. */
abstract class DotWidget : AppWidgetProvider() {
    protected abstract fun build(context: Context): RemoteViews

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, build(context))
    }

    /** 제목, 큰 그림, 작은 그림, 아래 글. 누르면 앱이 열립니다. */
    protected fun card(context: Context, label: String, main: Bitmap, sub: Bitmap? = null, foot: String = "", spoken: String = foot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.jm_widget_card)
        views.setTextViewText(R.id.jm_widget_label, label)
        views.setImageViewBitmap(R.id.jm_widget_main, main)
        views.setContentDescription(R.id.jm_widget_main, spoken)
        if (sub != null) views.setImageViewBitmap(R.id.jm_widget_sub, sub)
        views.setViewVisibility(R.id.jm_widget_sub, if (sub == null) View.GONE else View.VISIBLE)
        views.setTextViewText(R.id.jm_widget_foot, foot)
        views.setViewVisibility(R.id.jm_widget_foot, if (foot.isEmpty()) View.GONE else View.VISIBLE)
        openApp(context)?.let { views.setOnClickPendingIntent(R.id.jm_widget_root, it) }
        return views
    }

    protected fun openApp(context: Context): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        /** 놓여 있는 위젯을 모두 다시 그립니다. DotWidget.refresh(this, MyWidget::class.java) */
        fun refresh(context: Context, type: Class<out DotWidget>) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, type))
            if (ids.isEmpty()) return
            context.sendBroadcast(
                Intent(context, type).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
            )
        }

        internal fun store(context: Context) = context.getSharedPreferences("jeom_widgets", Context.MODE_PRIVATE)
    }
}

/** 바늘 시계. 시스템이 바늘을 돌리므로 배터리를 쓰지 않습니다. */
open class DotClockWidget : DotWidget() {
    override fun build(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.jm_widget_clock)
        openApp(context)?.let { views.setOnClickPendingIntent(R.id.jm_widget_root, it) }
        return views
    }
}

/** 날짜와 이번 달. 30분마다 확인해 자정이 지나면 바뀝니다. */
open class DotDateWidget : DotWidget() {
    override fun build(context: Context): RemoteViews {
        val now = Calendar.getInstance()
        val day = now.get(Calendar.DAY_OF_MONTH)
        val month = now.get(Calendar.MONTH) + 1
        val week = context.resources.getStringArray(R.array.jm_week)[now.get(Calendar.DAY_OF_WEEK) - 1]
        val days = now.getActualMaximum(Calendar.DAY_OF_MONTH)
        now.set(Calendar.DAY_OF_MONTH, 1)
        val colors = DotColors.widget(context)
        return card(
            context, context.getString(R.string.jm_widget_month, month, week),
            DotRender.text(context, day.toString(), 7f, colors),
            DotRender.bitmap(context, DotShapes.month(days, now.get(Calendar.DAY_OF_WEEK) - 1, day), 8f, colors),
            spoken = context.getString(R.string.jm_day, month, day, week),
        )
    }
}

/** 기기 배터리. 30분마다 바뀝니다. */
open class DotBatteryWidget : DotWidget() {
    override fun build(context: Context): RemoteViews {
        val state = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val scale = state?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = ((state?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0) * 100f / max(1, scale)).roundToInt()
        val charging = (state?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val colors = DotColors.widget(context)
        return card(
            context, context.getString(R.string.jm_widget_battery),
            DotRender.text(context, "$percent%", 6f, colors),
            DotRender.bitmap(context, DotShapes.battery(percent / 100f), 4.6f, colors),
            context.getString(if (charging) R.string.jm_widget_charging else R.string.jm_widget_on_battery),
            context.getString(if (charging) R.string.jm_battery_charging else R.string.jm_battery, percent),
        )
    }
}

/** 날씨. 앱이 값을 넣어 주면 그립니다. */
open class DotWeatherWidget : DotWidget() {
    override fun build(context: Context): RemoteViews {
        val s = store(context)
        val temperature = if (s.contains("weather_t")) "${s.getInt("weather_t", 0)}°" else "-"
        val note = s.getString("weather_note", null) ?: context.getString(R.string.jm_widget_empty)
        val colors = DotColors.widget(context)
        return card(
            context, s.getString("weather_place", null) ?: context.getString(R.string.jm_widget_weather),
            DotRender.text(context, temperature, 7f, colors),
            DotRender.bitmap(context, DotCore.icon(s.getString("weather_icon", null) ?: "cloud"), 6f, colors),
            note, "$temperature $note",
        )
    }

    companion object {
        /** icon은 sun, cloud, rain, snow, storm, wind 등 */
        fun update(context: Context, type: Class<out DotWidget>, place: String, temperature: Int, icon: String, note: String) {
            store(context).edit().putString("weather_place", place).putInt("weather_t", temperature)
                .putString("weather_icon", icon).putString("weather_note", note).apply()
            refresh(context, type)
        }
    }
}

/** 목표까지 얼마나 왔는지. 걸음, 물, 공부 시간 등 */
open class DotGoalWidget : DotWidget() {
    override fun build(context: Context): RemoteViews {
        val s = store(context)
        val value = s.getInt("goal_value", 0)
        val top = max(1, s.getInt("goal_max", 100))
        val unit = s.getString("goal_unit", null).orEmpty()
        val colors = DotColors.widget(context)
        val foot = context.getString(R.string.jm_widget_goal, top, unit)
        return card(
            context, s.getString("goal_label", null) ?: context.getString(R.string.jm_widget_empty),
            DotRender.text(context, value.toString(), 6f, colors),
            DotRender.bitmap(context, DotCore.meter(value.toFloat(), top.toFloat(), 20, 4), 6f, colors),
            foot, "$value$unit, $foot",
        )
    }

    companion object {
        fun update(context: Context, type: Class<out DotWidget>, label: String, value: Int, max: Int, unit: String) {
            store(context).edit().putString("goal_label", label).putInt("goal_value", value)
                .putInt("goal_max", max).putString("goal_unit", unit).apply()
            refresh(context, type)
        }
    }
}

/** 음악. 재생 상태가 바뀔 때마다 update를 부르세요. */
open class DotMusicWidget : DotWidget() {
    override fun build(context: Context) = draw(context, null, null, null)

    private fun draw(context: Context, previous: PendingIntent?, toggle: PendingIntent?, next: PendingIntent?): RemoteViews {
        val s = store(context)
        val playing = s.getBoolean("music_playing", false)
        val colors = DotColors.widget(context)
        val views = RemoteViews(context.packageName, R.layout.jm_widget_music)
        views.setTextViewText(R.id.jm_widget_label, s.getString("music_title", null) ?: context.getString(R.string.jm_widget_no_music))
        views.setTextViewText(R.id.jm_widget_foot, s.getString("music_artist", null).orEmpty())
        views.setImageViewBitmap(R.id.jm_widget_sub, DotRender.bitmap(context, DotCore.meter(s.getFloat("music_progress", 0f), 1f, 40, 1), 6f, colors))
        fun control(id: Int, icon: String, label: Int, intent: PendingIntent?) {
            views.setImageViewBitmap(id, DotRender.bitmap(context, DotCore.icon(icon), 2.8f, colors, DotCore.smallRatio(icon)))
            views.setContentDescription(id, context.getString(label))
            (intent ?: openApp(context))?.let { views.setOnClickPendingIntent(id, it) }
        }
        control(R.id.jm_widget_prev, "prev", R.string.jm_prev, previous)
        control(R.id.jm_widget_toggle, if (playing) "pause" else "play", if (playing) R.string.jm_pause else R.string.jm_play, toggle)
        control(R.id.jm_widget_next, "next", R.string.jm_next, next)
        openApp(context)?.let { views.setOnClickPendingIntent(R.id.jm_widget_root, it) }
        return views
    }

    companion object {
        /**
         * progress는 0~1. 버튼을 누르면 보낼 PendingIntent를 넣지 않으면 앱이 열립니다.
         * 기기를 다시 켠 뒤에는 앱이 update를 한 번 불러야 버튼이 다시 동작합니다.
         */
        fun update(
            context: Context, widget: DotMusicWidget, title: String, artist: String, playing: Boolean, progress: Float,
            previous: PendingIntent? = null, toggle: PendingIntent? = null, next: PendingIntent? = null,
        ) {
            store(context).edit().putString("music_title", title).putString("music_artist", artist)
                .putBoolean("music_playing", playing).putFloat("music_progress", progress).apply()
            val manager = AppWidgetManager.getInstance(context) ?: return
            manager.updateAppWidget(ComponentName(context, widget.javaClass), widget.draw(context, previous, toggle, next))
        }
    }
}

/** 도트 진행 막대가 있는 알림 */
object DotNotification {
    /** Android 8부터는 알림을 보내기 전에 채널이 있어야 합니다. 여러 번 불러도 괜찮습니다. */
    fun channel(context: Context, id: String, name: String) {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(id, name, NotificationManager.IMPORTANCE_LOW)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /**
     * 소리가 나는 채널. sound는 R.raw.jeom_noti_tok, jeom_noti_jul, jeom_noti_beonjim 가운데 하나
     * 채널을 한 번 만들면 코드로는 소리를 바꿀 수 없습니다. 바꾸려면 id를 새로 정하세요.
     */
    fun channel(context: Context, id: String, name: String, sound: Int) {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(id, name, NotificationManager.IMPORTANCE_DEFAULT)
        channel.setSound(
            DotSound.uri(context, sound),
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /**
     * 만든 알림은 NotificationManager.notify로 보내세요.
     * Android 13부터는 앱이 POST_NOTIFICATIONS 권한을 먼저 받아야 합니다.
     */
    fun progress(
        context: Context, channelId: String, icon: String, title: String, text: String,
        value: Float, max: Float, ongoing: Boolean = true, open: PendingIntent? = null,
    ): Notification {
        val percent = (value / max * 100).roundToInt().coerceIn(0, 100)
        val views = RemoteViews(context.packageName, R.layout.jm_notification)
        views.setTextViewText(R.id.jm_widget_label, title)
        views.setTextViewText(R.id.jm_widget_foot, text)
        views.setImageViewBitmap(R.id.jm_widget_sub, DotRender.bitmap(context, DotCore.meter(value, max, 40, 1), 7f, DotColors.notification(context)))
        views.setContentDescription(R.id.jm_widget_sub, "$percent%")
        @Suppress("DEPRECATION")
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, channelId) else Notification.Builder(context)
        return builder
            .setSmallIcon(DotRender.icon(context, icon))
            .setColor(context.getColor(R.color.jm_notification_dot))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.DecoratedCustomViewStyle())
            .setCustomContentView(views)
            .setOnlyAlertOnce(true)
            .setOngoing(ongoing)
            .setContentIntent(open)
            .build()
    }
}

/** 빠른 설정 타일. 켜고 끄는 것 하나를 맡습니다. */
abstract class DotTileService : TileService() {
    protected abstract val icon: String
    protected abstract val title: String
    protected abstract fun isOn(): Boolean
    protected abstract fun onToggle(on: Boolean)

    override fun onStartListening() {
        super.onStartListening()
        render()
    }

    override fun onClick() {
        super.onClick()
        onToggle(!isOn())
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        tile.icon = DotRender.icon(this, icon)
        tile.label = title
        tile.state = if (isOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
