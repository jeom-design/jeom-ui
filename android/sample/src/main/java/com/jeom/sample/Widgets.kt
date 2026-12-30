// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.sample

import android.content.Context
import com.jeom.ui.DotBatteryWidget
import com.jeom.ui.DotClockWidget
import com.jeom.ui.DotDateWidget
import com.jeom.ui.DotGoalWidget
import com.jeom.ui.DotMusicWidget
import com.jeom.ui.DotTileService
import com.jeom.ui.DotWeatherWidget

// 위젯은 앱마다 이렇게 한 줄씩 만들고 AndroidManifest.xml에 등록합니다.
class ClockWidget : DotClockWidget()
class DateWidget : DotDateWidget()
class BatteryWidget : DotBatteryWidget()
class WeatherWidget : DotWeatherWidget()
class GoalWidget : DotGoalWidget()
class MusicWidget : DotMusicWidget()

/** 빠른 설정 타일 예제. 켠 상태를 저장하기만 합니다. */
class DotTile : DotTileService() {
    override val icon = "sparkle"
    override val title get() = getString(R.string.tile_name)
    private val store get() = getSharedPreferences("sample", Context.MODE_PRIVATE)
    override fun isOn() = store.getBoolean("dot_mode", false)
    override fun onToggle(on: Boolean) = store.edit().putBoolean("dot_mode", on).apply()
}
