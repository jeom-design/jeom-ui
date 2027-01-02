# 변경 기록

## 3.0.0 (2026-12-30)

정식 버전입니다.

### 추가 (Android)

- **그래프와 계기판 (18):** `DotLiveView` `DotSpeedView` `DotRadarView` `DotDonutView` `DotPulseView` `DotCompassView` `DotLevelView` `DotClockView` `DotMoonView` `DotYearView` `DotBatteryView` `DotStackView` `DotDeltaView` `DotSleepView` `DotSpanView` `DotScoreView` `DotPlayingView` `DotFaceView`
- **입력 (13):** `DotDial` `DotWheelPicker` `DotSlideButton` `DotHoldButton` `DotPatternLock` `DotKeypad` `DotJoystick` `DotEqualizer` `DotEditor` `DotSegmented` `DotChipGroup` `DotSearchBar` `DotTextField`
- **움직임과 화면 부품 (18):** `DotTransition` `DotCountdownView` `DotVoiceView` `DotImageView` `DotButton` `DotPullRefresh` `DotBottomBar`(모양 5가지) `DotNavRail` `DotAppBar` `DotSnack` `DotDialog` `DotPagerDots` `DotSkeletonView` `DotEmptyView` `DotListRow` `DotFold` `DotTimeline` `DotPlayerBar`
- **위젯과 알림 (8):** `DotClockWidget` `DotDateWidget` `DotBatteryWidget` `DotWeatherWidget` `DotGoalWidget` `DotMusicWidget` `DotNotification` `DotTileService`
- **도구:** `DotGrid` `DotShapes` `DotRender` `DotColors` `DotLoopView` `DotWidget`
- Gradle 설정

### 추가 (웹)

Android에 더한 컴포넌트를 웹에서도 씁니다. 보기는 `web/new.html`에 있습니다.

- **그래프와 계기판 (18):** `jm-live` `jm-speed` `jm-radar` `jm-donut` `jm-pulse` `jm-compass` `jm-level` `jm-clock` `jm-moon` `jm-year` `jm-battery` `jm-stack` `jm-delta` `jm-sleep` `jm-span` `jm-score` `jm-playing` `jm-face`
- **입력 (12):** `jm-dial` `jm-wheel` `jm-slide` `jm-hold` `jm-pattern` `jm-keypad` `jm-joystick` `jm-eq` `jm-editor` `jm-chips` `jm-searchbar` `jm-textfield`
- **움직임과 화면 부품 (9):** `jm-countdown` `jm-voice` `jm-image` `jm-refresh` `jm-tabbar`(모양 6가지) `jm-item` `jm-player` `jm-pager` `jm-skeleton`
- **함수:** `Jeom.snack` `Jeom.confirm` `Jeom.transition` `Jeom.image` `Jeom.shapes`
- **CSS:** `jm-timeline` `jm-widget` `jm-tile` `jm-fixed`
- 홈 화면 위젯, 알림, 빠른 설정 타일은 Android에서만 됩니다.

### 추가 (사운드)

- 소리 35개: 효과음 26, 알림 3, 벨소리 3, 알람 3. 모두 코드로 합성했습니다.
- **웹:** `jeom-sound.js`, `Jeom.sound`(`enabled` `volume` `play` `loop` `stop` `load` `map`), `data-jm-sound`, `data-jm-sound-toggle`. 데모는 `web/sound.html`
- **Android:** `DotSound`(`setEnabled` `preload` `play` `loop` `set` `mute` `map`), 소리가 나는 알림 채널 `DotNotification.channel(context, id, name, sound)`
- 소리 설정을 켜면 컴포넌트가 스스로 소리를 냅니다. 처음에는 꺼져 있어 2.0에서 올려도 갑자기 소리가 나지 않습니다.
- `Jeom.toast` `Jeom.snack` `Jeom.confirm` `Jeom.transition`의 `sound` 옵션
- 합성 도구 `sound/tools`

### 추가 (공통)

- 아이콘 169개를 더해 모두 303개
- JEOM UI를 나타내는 로고(`brand/`, 출처 표기용)와 데모 페이지의 탭 아이콘
- `LICENSE`, `THIRD_PARTY_NOTICES.md`, `CONTRIBUTING.md`, `LICENSES/`

### 변경

- 도트 한글을 Galmuri11 일반체에서 Condensed로 바꿨습니다. 글자 폭이 11칸에서 7칸으로 좁아졌습니다.
- `setEnabled(false)`면 `DotView`를 바탕으로 한 모든 뷰가 흐려집니다.
- `DotPinView.length`를 코드에서 바꿀 수 있습니다.
- `coffee`, `food`는 음식, `pill`, `dumbbell`은 건강과 운동 묶음으로 옮겼습니다. 이름은 그대로입니다.
- Kotlin 2.2에 맞춰 `kotlinOptions`를 `compilerOptions`로 바꿨습니다.

2.0의 Android 클래스와 웹 요소, 속성 이름은 그대로라 쓰던 코드를 고칠 필요가 없습니다.

### 고친 것

- **Android:** 센서나 계산에서 숫자가 아닌 값(NaN)이 들어와도 앱이 꺼지지 않습니다. 0으로 봅니다.
- **웹:** 숫자가 아닌 값은 기본값(목록에서는 0)으로 보고, `cols` `rows` 같은 크기에 0이나 소수를 줘도 그리기가 멈추지 않습니다.
- **웹:** 경로(`jm-path`)와 바닥글(`jm-foot`)의 링크를 누르기 쉽게 넓혔습니다.
