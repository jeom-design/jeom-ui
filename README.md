<picture>
  <source media="(prefers-color-scheme: dark)" srcset="brand/svg/jeom-wordmark-dark.svg">
  <img src="brand/svg/jeom-wordmark-light.svg" alt="JEOM UI 디자인 시스템 로고" width="320">
</picture>

<sub>JEOM UI 디자인 시스템의 로고입니다. 출처 표기와 소개용이며, 내 앱의 로고로는 쓰지 않습니다. [로고 사용 규칙](brand/README.md)</sub>

# JEOM UI 3.0

블랙과 화이트, 하늘색 하나로 그리는 도트 매트릭스 디자인 시스템입니다. 웹(HTML·CSS·JS)과 Android(Kotlin, XML View)가 같은 글꼴, 아이콘, 색, 그래프 규칙을 씁니다.

[Website](https://jeom-design.github.io/) · [Documentation](https://jeom-design.github.io/start.html) · [Components](https://jeom-design.github.io/components.html) · [JEOM for AI](https://jeom-design.github.io/ai.html)

[3.0 컴포넌트 데모](https://jeom-design.github.io/assets/jeom-ui/web/new.html) · [사운드 데모](https://jeom-design.github.io/assets/jeom-ui/web/sound.html) · [Android 라이브러리](android/jeom-ui)

## 영상으로 시작하기

<p align="center">
  <a href="https://jeom-design.github.io/assets/videos/overview-ko.mp4"><img src="docs/videos/overview-ko.svg" width="410" alt="▶ JEOM UI 3.0 한국어 소개 영상 · 06:41" /></a>
  <a href="https://jeom-design.github.io/assets/videos/overview-en.mp4"><img src="docs/videos/overview-en.svg" width="410" alt="▶ JEOM UI 3.0 English Overview · 06:32" /></a>
  <br />
  <a href="https://jeom-design.github.io/assets/videos/guide-web.mp4"><img src="docs/videos/guide-web.svg" width="410" alt="▶ Web 개발 가이드 · HTML, CSS, JS · 11:32" /></a>
  <a href="https://jeom-design.github.io/assets/videos/guide-android.mp4"><img src="docs/videos/guide-android.svg" width="410" alt="▶ Android 개발 가이드 · Kotlin, XML · 10:43" /></a>
</p>

<div align="center">

**챕터** &nbsp; [한국어](https://jeom-design.github.io/?lang=ko#keynote) · [English](https://jeom-design.github.io/?lang=en#keynote) · [Web](https://jeom-design.github.io/start.html#guide-web) · [Android](https://jeom-design.github.io/start.html#guide-android)

<sub>두 개발 가이드는 영어 음성과 한국어 자막으로 제공됩니다.</sub>

</div>

## 3.0에서 달라진 점

Android와 웹에 컴포넌트를 크게 늘렸습니다. 두 쪽이 같은 규칙으로 그립니다. 2.0에서 쓰던 이름과 속성은 그대로 동작합니다.

- **그래프와 계기판:** 실시간 그래프, 속도계, 방사형, 비율, 심박, 나침반, 수평계, 바늘 시계, 달, 한 해 기록, 배터리
- **손으로 조작하는 입력:** 다이얼, 휠, 밀어서 확인, 길게 누르기, 패턴 잠금, 키패드, 조이스틱, 이퀄라이저, 점 그리기
- **움직임과 화면 부품:** 화면 전환, 남은 시간, 음성, 사진을 점으로, 처리 중 버튼, 당겨서 새로고침, 위쪽·아래쪽 바, 안내, 쪽·자리 표시, 비어 있을 때
- **하단 바:** 다섯 가지 모양(기본, 떠 있는 알약, 점줄, 가운데 버튼, 점 고리)과 옆에 세우는 바
- **화면에 자주 쓰는 것:** 묶음 버튼, 칩, 검색 칸, 입력 칸, 목록 줄, 접었다 펴기, 시간 순서, 확인 창, 재생 바
- **그래프 더하기:** 한 줄 비율, 늘고 줄고, 잠, 최저와 최고, 점수판, 재생 중 표시, 표정
- **사운드:** 효과음 26개, 알림 3개, 벨소리 3개, 알람 3개. 켜면 컴포넌트가 상황에 맞는 소리를 스스로 냅니다
- **아이콘:** 134개에서 303개로. 음식, 건강과 운동 묶음이 생겼습니다. 웹에서도 똑같이 씁니다.
- **앱 밖:** 홈 화면 위젯 6개, 진행 알림, 빠른 설정 타일 (Android만. 웹에는 같은 모양의 카드와 타일이 있습니다)

웹에서는 `web/new.html`에서 새 요소를 만져 보고, `web/sound.html`에서 소리를 들어 볼 수 있습니다. 전체 목록은 [CHANGELOG.md](CHANGELOG.md)에 있습니다.

## 2.0에서 달라진 점

- **꺼진 조작 요소가 보입니다.** 새 토큰 `control`이 배경과 3:1 이상 차이 납니다. 그래프의 빈 점은 그대로 `dot-off`입니다.
- **체크와 라디오에 표시가 생겼습니다.** 색을 구분하지 못해도 ✓와 가운데 점으로 압니다.
- **웹 폼에 값이 담깁니다.** `name`을 주면 스위치, 슬라이더, 범위, 수량, 별점, 날짜, 시간이 `<form>`으로 전송되고 `reset`도 됩니다.
- **새 컴포넌트:** 날짜, 시간, 범위, 값이 보이는 그래프, 화면 틀, 버튼 크기와 불러오는 중. Android에는 탭, 단계, 메뉴, 아래 창도 추가했습니다.
- **움직임:** 숫자, 스위치, 막대, 원, 계기판이 바뀔 때 점이 차례로 켜집니다. 기기의 동작 줄이기 설정을 따릅니다.

1.x에서 올릴 때: 수량은 `<div class="jm-stepper">` 대신 `<jm-stepper>`를 권합니다. 예전 마크업도 동작합니다. 그 밖의 이름은 그대로입니다.

## 규칙

1. 점 지름은 간격(pitch)의 72%입니다. 간격이 3 미만인 아이콘은 일반형 92%, 채움형 115%로 그립니다.
2. 꺼진 점도 그립니다. 빈 격자가 목표와 남은 양을 보여 줍니다.
3. 하늘색은 카드 하나에 한 곳, 지금 값이나 켜진 상태에만 씁니다.
4. 누를 수 있는 것은 꺼져 있어도 `control` 색으로 그립니다.
5. 오류는 색이 아니라 점선 테두리와 경고 아이콘, 문장으로 알립니다.
6. 도트 글자는 숫자와 짧은 단어에만 씁니다. 읽는 글은 일반 글꼴입니다.

간격 단계: 3 · 4 · 6 · 8 · 10. 카드 모서리 24, 입력 14, 버튼은 알약 모양.

| 토큰 | 어둡게 | 밝게 |
|---|---|---|
| bg | #0A0A0B | #F1F1F3 |
| surface | #161618 | #FFFFFF |
| text / text-2 / text-3 | #F5F5F5 / #A6A6AD / #8A8A91 | #0A0A0B / #55555C / #6B6B72 |
| dot-off | #2A2A2E | #DEDEE2 |
| control | #6E6E75 | #88888F |
| accent-dim | #3F6A87 | #A9D5F2 |
| accent | #7EC8F8 | #2C94DC |

밝은 테마에서 하늘색 글씨가 필요하면 accent-text(#0F6CAB)를 쓰세요.

## 웹

`web/index.html`을 브라우저로 열면 데모가 나옵니다.

```html
<link rel="stylesheet" href="jeom.css">
<body class="jm">
  <jm-text value="09:38" pitch="8" grid></jm-text>
  <jm-bars values="3,5,8,4" rows="8" mark="2"></jm-bars>
  <jm-switch checked aria-label="알림"></jm-switch>
  <script src="jeom.js"></script>
  <script src="jeom-hangul.js"></script> <!-- 도트 한글을 쓸 때만, 약 150KB -->
</body>
```

| 요소 | 속성 |
|---|---|
| `jm-text` | value, pitch, grid, mark="시작-끝", tone="accent\|dim" |
| `jm-icon` | name, pitch, tone="accent" |
| `jm-bars` | values, rows, bar, gap, mark, max |
| `jm-line` | values, rows, min, max |
| `jm-meter` | value, max, cols, rows |
| `jm-ring` | value, max, count, radius |
| `jm-heat` | values(-1~2), cols, mark |
| `jm-switch` | checked, disabled / `change` 이벤트 |
| `jm-slider` | value, min, max, step, cols, disabled / `input`, `change` 이벤트 |
| `jm-loader` | pitch |
| `jm-gauge` | value, max, count, radius |
| `jm-wave` | values(0~1), rows, played |
| `jm-avatar` | name, accent |
| `jm-pin` | value(입력한 자릿수), length |
| `jm-rating` | value, max, icon, readonly / `change` 이벤트 |
| `jm-marquee` | value, cols |
| `jm-stepper` | name, value, min, max, step, disabled |
| `jm-range` | name, value="18,24", min, max, step, cols, disabled |
| `jm-date` | name, value="2026-12-18", min, max, disabled |
| `jm-time` | name, value="07:30", step(분), disabled |
| `jm-chart` | values, compare, labels, unit, rows, max |

`jm-text`, `jm-bars`, `jm-meter`, `jm-ring`, `jm-gauge`, `jm-chart`는 값이 바뀌면 움직입니다. `still`을 넣으면 바로 바뀌고, `grow`를 넣으면 처음에 0부터 자랍니다(`jm-text` 제외).

저장 버튼은 `Jeom.busy(버튼, true)`로 불러오는 중을 표시하고 `false`로 끝냅니다. 크기는 `jm-btn--sm`, `jm-btn--lg`입니다.
화면 틀은 `web/layout.html`에 있습니다: `jm-shell`, `jm-topbar`, `jm-side`, `jm-main`, `jm-foot`, `jm-appbar`.

테마는 `<html data-theme="light">` 또는 `"auto"`로 바꿉니다. 없으면 어두운 테마입니다.

2.0까지의 컴포넌트와 마크업은 `web/components.html`에 있습니다. 필요한 부분을 복사해 쓰세요.

- 입력: `jm-check`(체크·라디오), `jm-stepper`, `jm-search`, `jm-drop`, `select.jm-input`, `textarea.jm-input`
- 안내: `jm-badge`, `jm-banner`, `jm-dialog`, `jm-sheet`, `jm-menu`, `data-tip`, `jm-empty`, `jm-skel`, `Jeom.toast('저장했어요', { icon: 'check' })`
- 이동: `jm-tabs`, `jm-path`, `jm-pages`, `jm-steps`, `jm-fold`
- 내용: `jm-table`, `jm-bubble`

창은 `<button data-jm-open="창id">`로 열고 창 안의 `data-jm-close` 단추로 닫습니다.

기본 CSS 클래스: `jm-btn`(`--accent`, `--line`, `--icon`), `jm-card`, `jm-chip`, `jm-seg`, `jm-input`, `jm-row`, `jm-nav`, `jm-toast`.

### 3.0 요소

`web/new.html`에 모두 있습니다. 값은 속성으로 주고, 바뀌면 다시 그립니다. 크기는 모두 `pitch`(점 간격, px)로 정합니다.

| 요소 | Android | 속성과 메서드 |
|---|---|---|
| `jm-live` | `DotLiveView` | cols, rows, min, max / `push(값)`, `clear()` |
| `jm-speed` | `DotSpeedView` | value, max |
| `jm-radar` | `DotRadarView` | values, labels, max, mark |
| `jm-donut`, `jm-stack` | `DotDonutView`, `DotStackView` | values, labels, mark |
| `jm-pulse` | `DotPulseView` | bpm (그림일 뿐 실제 측정이 아닙니다) |
| `jm-compass` | `DotCompassView` | value(각도) |
| `jm-level` | `DotLevelView` | value="x,y"(-1~1) / `tilt(x, y)` |
| `jm-clock` | `DotClockView` | value="10:09", seconds="off" |
| `jm-moon` | `DotMoonView` | date, value(0~1) |
| `jm-year` | `DotYearView` | year, values(0~3) |
| `jm-battery` | `DotBatteryView` | value, charging |
| `jm-delta` | `DotDeltaView` | values, labels, rows, mark |
| `jm-sleep` | `DotSleepView` | values(0 깸, 1 렘, 2 얕은 잠, 3 깊은 잠) |
| `jm-span` | `DotSpanView` | lows, highs, labels, mark |
| `jm-score` | `DotScoreView` | home, away |
| `jm-playing` | `DotPlayingView` | paused |
| `jm-face` | `DotFaceView` | mood="calm\|happy\|surprised\|sad\|sleepy\|thinking\|love" |
| `jm-dial` | `DotDial` | name, value, min, max, step / `input`, `change` |
| `jm-wheel` | `DotWheelPicker` | name, items, value / `change` |
| `jm-slide` | `DotSlideButton` | `confirm`, `reset()` |
| `jm-hold` | `DotHoldButton` | icon, ms / `confirm`, `reset()` |
| `jm-pattern` | `DotPatternLock` | `pattern`(detail.path), `short`, `clear()`, `fail()` |
| `jm-keypad` | `DotKeypad` | length / `complete`(detail.value), `clear()` |
| `jm-joystick` | `DotJoystick` | `move`(detail.x, detail.y) |
| `jm-eq` | `DotEqualizer` | name, values(-1~1), labels / `input`, `change` |
| `jm-editor` | `DotEditor` | cols, rows, icon / `toText()`, `load()`, `clear()` |
| `jm-chips` | `DotChipGroup` | name, items, value, multiple / `change` |
| `jm-searchbar` | `DotSearchBar` | name, placeholder / `search`(detail.value) |
| `jm-textfield` | `DotTextField` | name, label, help, error, maxlength |
| `jm-countdown` | `DotCountdownView` | seconds / `start()`, `pause()`, `resume()`, `finish` |
| `jm-voice` | `DotVoiceView` | state="idle\|listening\|thinking\|speaking" / `push(0~1)` |
| `jm-image` | `DotImageView` | src, alt, cols / `show(이미지나 canvas)` |
| `jm-refresh` | `DotPullRefresh` | `refresh`, `start()`, `done()` |
| `jm-tabbar` | `DotBottomBar`, `DotNavRail` | variant, items, icons, selected, badge, hrefs, action / `change`, `action` |
| `jm-item` | `DotListRow` | icon, label, help, value, arrow, switch, checked, href |
| `jm-player` | `DotPlayerBar` | label, artist, value, playing / `toggle`, `next` |
| `jm-pager`, `jm-skeleton` | `DotPagerDots`, `DotSkeletonView` | count, value / cols, rows |

```html
<jm-tabbar class="jm-fixed" variant="pill" items="홈,검색,나" icons="home,search,user" badge="2"></jm-tabbar>
```

`variant`는 `bar`, `pill`, `line`, `center`, `ring`, `rail`입니다. `jm-fixed`를 붙이면 화면 아래에 고정됩니다. `badge`에는 새 소식 점을 찍을 칸의 번호(0부터)를 적습니다.

```js
Jeom.snack('메일을 보관했어요', { icon: 'mail', action: '되돌리기', onAction: undo });
const ok = await Jeom.confirm({ icon: 'trash', title: '사진을 지울까요?', action: '지우기' });
Jeom.transition(() => showNext(), { style: 'wipe' });              // 'circle', 'scatter'
Jeom.image(Jeom.shapes.battery(.6), { pitch: 8 }).toDataURL();     // 공유 이미지나 파비콘으로
```

나머지는 CSS 클래스입니다: `DotSegmented`는 `jm-seg`, `DotFold`는 `jm-fold`, `DotAppBar`는 `jm-appbar`, `DotEmptyView`는 `jm-empty`, `DotTimeline`은 `ol.jm-timeline`, `DotButton`은 `jm-btn`과 `Jeom.busy`.

- **웹에서 안 되는 것:** 웹 페이지는 휴대폰 홈 화면 위젯이나 빠른 설정 타일을 만들 수 없습니다. 같은 모양을 페이지 안에서 쓰도록 `jm-widget` 카드와 `jm-tile` 버튼을 넣었습니다. 진행 알림에 해당하는 웹 요소는 없습니다.
- **사진:** 다른 사이트의 사진은 그 서버가 허락해야(CORS) 점으로 바뀝니다. 안 되면 원본을 보여 줍니다.
- **잠금:** `jm-pattern`과 `jm-keypad`는 입력만 받습니다. 저장과 확인은 서버에서 하세요.

### 아이콘

9×9 격자 아이콘 303개가 있습니다. `web/icons.html`에서 한글이나 영문으로 찾고, 누르면 HTML이나 Android 코드가 복사됩니다.
직접 추가하려면 `tools/icons.txt`에 이름과 9줄 그림(`#`은 켜진 점)을 넣고 `python3 tools/build.py`를 실행하세요. 웹과 Android 코드에 함께 반영됩니다.

## Android

`android/jeom-ui`는 앱에 넣어 쓰는 라이브러리 모듈입니다. 실행할 수 있는 앱은 들어 있지 않습니다.
설정은 AGP 8.13.2, Kotlin 2.2.21, Gradle 8.14.3, JDK 17 이상, compileSdk 35에 맞춰 두었습니다.

### 내 앱에 넣기

1. `android/jeom-ui` 폴더를 프로젝트에 복사하고 `settings.gradle.kts`에 `include(":jeom-ui")`를 더합니다.
2. 앱 `build.gradle.kts`에 `implementation(project(":jeom-ui"))`를 더합니다.
3. AGP 9 이상을 쓰는 프로젝트라면 `jeom-ui/build.gradle.kts`에서 `id("org.jetbrains.kotlin.android")` 줄을 지우세요. Kotlin이 AGP에 들어 있습니다.

최소 버전은 Android 7.0(API 24)이고 다른 라이브러리는 필요 없습니다. 2.0 뷰의 XML 예제는 [`jm_sample_components.xml`](android/jeom-ui/src/main/res/layout/jm_sample_components.xml)에 있고, 3.0 뷰의 속성은 아래 표에 있습니다.

```xml
<com.jeom.ui.DotTextView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="8214"
    app:jmGrid="true" />
```

```kotlin
findViewById<DotSlider>(R.id.jm_slider).onValueChange = { value, _ ->
    ring.value = value
    percent.text = "${value.toInt()}%"
}
```

너비가 `match_parent`면 점 간격이 화면에 맞춰지고, `wrap_content`면 `jmPitch`를 그대로 씁니다.
2.0 뷰: `DotTextView`, `DotIconView`, `DotBarsView`, `DotLineView`, `DotMeterView`, `DotRingView`, `DotHeatView`, `DotLoaderView`, `DotSwitch`, `DotSlider`, `DotCheckBox`, `DotRadioButton`, `DotStepper`, `DotRatingView`, `DotPinView`, `DotGaugeView`, `DotWaveView`, `DotAvatarView`, `DotMarqueeView`, `DotRangeSlider`, `DotCalendarView`, `DotTimePicker`, `DotChartView`, `DotTabs`, `DotStepsView`.

```kotlin
calendar.onDateChange = { date -> title.text = date.toString() }   // 2026-12-18
range.onRangeChange = { low, high -> … }
DotMenu(this).add("share", "공유") { … }.add("trash", "지우기") { … }.show(button)
DotSheet(this).apply { setContentView(R.layout.my_sheet) }.show()
```

아이콘을 버튼이나 메뉴에 넣을 때는 `DotIconDrawable(context, "heart")`를 씁니다.
스타일: `Jeom.Card`, `Jeom.Button`, `Jeom.Button.Accent`, `Jeom.Button.Line`, `Jeom.Chip`, `Jeom.Input`, `Jeom.Title`, `Jeom.Body`, `Jeom.Caption`, `Jeom.Badge`, `Jeom.Badge.On`, `Jeom.Banner`, `Jeom.Bubble`, `Jeom.Bubble.Me`, `ThemeOverlay.Jeom.Dialog`, `Jeom.Button.Large`, `Jeom.Cell`, `Jeom.Cell.Head`, `Jeom.AppBarTitle`.

### 3.0 컴포넌트

| 뷰 | 주요 속성(XML) | 코드 |
|---|---|---|
| `DotLiveView` | jmCols, jmRows, jmMin, jmMax | `push(값)`, `clear()` |
| `DotSpeedView` | jmValue, jmMax, jmRadius | `value` |
| `DotRadarView` | jmValues, jmLabels, jmMax, jmMarkIndex | `values`, `labels` |
| `DotDonutView` | jmValues, jmLabels, jmMarkIndex | `values`, `picked` |
| `DotPulseView` | jmBpm, jmCols, jmRows | `bpm` |
| `DotCompassView`, `DotLevelView` | jmRadius | `heading`(0~360), `setTilt(x, y)` |
| `DotClockView`, `DotMoonView` | jmRadius, jmSeconds | `setDate(DotDate)`(달) |
| `DotYearView` | | `setLevels(연도, 0~3 배열)` |
| `DotBatteryView` | jmValue, jmCharging | `level`, `charging` |
| `DotDial` | jmValue, jmMin, jmMax, jmStep | `onValueChange` |
| `DotWheelPicker` | jmItems, jmSelected | `onSelect` |
| `DotSlideButton`, `DotHoldButton` | jmCols / jmIcon | `onConfirm`, `reset()` |
| `DotPatternLock` | | `onPattern`, `showError()`, `clear()` |
| `DotKeypad` | jmCount | `onComplete`, `clear()` |
| `DotJoystick`, `DotEqualizer` | jmRadius / jmValues, jmLabels | `onMove`, `onBandChange` |
| `DotEditor` | jmCols, jmRows, jmIcon | `load(아이콘)`, `toText()` |
| `DotCountdownView` | jmCount(초) | `start(초)`, `pause()`, `resume()`, `onFinish` |
| `DotVoiceView` | jmCols, jmRows | `state`, `push(0~1)` |
| `DotImageView` | android:src, jmCols | `setImageBitmap()` |
| `DotButton` | `style="@style/Jeom.Button"` | `busy` |
| `DotPullRefresh` | 안에 스크롤 뷰 하나 | `onRefresh`, `refreshing` |
| `DotBottomBar` | jmStyle, jmItems, jmIcons, jmActionIcon | `onSelect`, `setBadge()`, `setAction()` |
| `DotNavRail`, `DotAppBar` | jmItems, jmIcons / android:text | `onSelect`, `setBadge()` / `setBack()`, `setAction()` |
| `DotPagerDots`, `DotSkeletonView` | jmCount / jmCols, jmRows | `setPosition(쪽)` |
| `DotStackView`, `DotDeltaView` | jmValues, jmLabels, jmMarkIndex | `values` |
| `DotSpanView`, `DotSleepView` | jmLows, jmHighs / jmValues | `setRanges()`, `stages`(0~3) |
| `DotScoreView`, `DotPlayingView` | jmHome, jmAway | `setScore()` |
| `DotFaceView` | jmMood | `mood` |
| `DotSegmented`, `DotChipGroup` | jmItems, jmSelected, jmMultiple | `onSelect` / `checked`, `onChange` |
| `DotSearchBar` | android:hint | `onQuery`, `onSearch`, `input` |
| `DotTextField` | android:text(이름), android:hint, jmCount, jmDescription | `text`, `error`, `input` |
| `DotListRow` | jmIcon, android:text, jmDescription, jmValueText, jmTrailing | `value`, `checked`, `onCheckedChange` |
| `DotFold` | android:text, jmOpen, 안에 넣은 뷰 | `open`, `onOpen` |
| `DotTimeline` | | `steps`, `current` |
| `DotPlayerBar` | android:text, jmDescription, jmValue | `playing`, `progress`, `onToggle`, `onNext` |
| `DotEmptyView` | jmIcon, android:text, jmDescription | `setAction()` |

```kotlin
DotTransition.run(root, DotTransition.Style.CIRCLE) { showNextScreen() }
DotSnack.show(view, "메일을 보관했어요", "mail", "되돌리기") { undo() }
```

```kotlin
DotDialog(this).icon("trash").title("지울까요?").message("되돌릴 수 없습니다").action("지우기") { delete() }.show()
```

### 하단 바

```xml
<com.jeom.ui.DotBottomBar
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:jmStyle="center"
    app:jmActionIcon="plus"
    app:jmIcons="home,search,bookmark,user"
    app:jmItems="홈,검색,저장,나" />
```

| jmStyle | 모양 | 어울리는 곳 |
|---|---|---|
| `bar` | 아이콘과 이름 | 대부분의 앱 |
| `pill` | 떠 있는 알약, 고른 칸만 이름 | 지도, 사진 |
| `line` | 위쪽 점줄을 하늘색 점이 옮겨 감 | 기본보다 움직임을 주고 싶을 때 |
| `center` | 가운데 큰 버튼 | 글쓰기, 찍기 |
| `ring` | 아이콘만, 고른 아이콘을 점이 감쌈 | 누구나 아는 아이콘 |

`pill`은 좌우와 아래에 16dp쯤 띄워 놓으세요. `center`는 위쪽 24dp가 버튼이 튀어나오는 자리라 비어 보입니다. Android 15부터는 화면이 시스템 바 밑까지 그려지므로 그만큼의 여백은 앱에서 더합니다.

```kotlin
root.setOnApplyWindowInsetsListener { view, insets ->
    view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
    insets
}
```

패턴과 비밀번호는 값을 넘겨주기만 합니다. 앱에서 저장할 때는 원문 대신 안전한 방식(기기 인증, Keystore)을 쓰고 로그에 남기지 마세요.
`DotPatternLock`, `DotJoystick`, `DotEditor`는 화면 읽기 프로그램으로 쓰기 어려우니 다른 방법을 함께 제공하세요.

### 홈 화면 위젯

라이브러리에 넣어도 저절로 나타나지 않습니다. 쓸 것만 이어받아 매니페스트에 등록하세요.

```kotlin
class WeatherWidget : DotWeatherWidget()

DotWeatherWidget.update(this, WeatherWidget::class.java, "서울", 7, "rain", "약한 비")
```

```xml
<receiver android:name=".WeatherWidget" android:exported="false" android:label="날씨">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data android:name="android.appwidget.provider" android:resource="@xml/jm_widget_weather_info" />
</receiver>
```

`clock`, `date`, `battery`, `weather`, `goal`, `music`이 있습니다. 직접 만들려면 `DotWidget`을 이어받아 `card(...)`를 쓰세요. 뷰를 못 쓰는 곳에는 `DotRender.bitmap(context, DotCore.text("8214"), 6f)`로 그림을 만들어 넣습니다.

### 알림과 빠른 설정 타일

```kotlin
// Android 13부터는 POST_NOTIFICATIONS 권한을 먼저 받아야 합니다
DotNotification.channel(this, "progress", "진행 상황")
val notification = DotNotification.progress(this, "progress", "download", "사진 옮기는 중", "128장 중 82장", 82f, 128f)
getSystemService(NotificationManager::class.java).notify(1, notification)
```

```kotlin
class DotTile : DotTileService() {
    override val icon = "sparkle"
    override val title get() = "점 모드"
    private val store get() = getSharedPreferences("settings", Context.MODE_PRIVATE)
    override fun isOn() = store.getBoolean("dot_mode", false)
    override fun onToggle(on: Boolean) = store.edit().putBoolean("dot_mode", on).apply()
}
```

```xml
<service android:name=".DotTile" android:exported="true" android:label="점 모드"
    android:icon="@drawable/tile_icon"
    android:permission="android.permission.BIND_QUICK_SETTINGS_TILE">
    <intent-filter>
        <action android:name="android.service.quicksettings.action.QS_TILE" />
    </intent-filter>
</service>
```

`tile_icon`은 빠른 설정 편집 화면에 보이는 단색 아이콘입니다. 내 앱의 것을 넣으세요.

### 테마

색은 기기의 어두운/밝은 설정을 따릅니다. `AppCompatActivity`를 쓴다면 앱에 이런 테마를 두세요.

```xml
<style name="Theme.MyApp" parent="Theme.AppCompat.DayNight.NoActionBar">
    <item name="android:windowBackground">@color/jm_bg</item>
    <item name="colorAccent">@color/jm_accent</item>
</style>
```

늘 어둡게 하려면 `AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)`.
Material Components 테마에서는 `<Button>`이 자체 배경을 쓰므로 `androidx.appcompat.widget.AppCompatButton`으로 바꿔 쓰세요.

## 사운드

켜면 컴포넌트가 상황에 맞는 소리를 스스로 냅니다. 다이얼은 한 칸마다 눈금, 스위치는 켜기와 끄기, 입력 오류는 틀림 소리가 납니다. 처음에는 꺼져 있습니다.

```html
<script src="jeom-sound.js"></script>
<jm-switch data-jm-sound-toggle aria-label="효과음"></jm-switch>
```

```kotlin
DotSound.setEnabled(context, true)
```

직접 낼 때는 `Jeom.sound.play('success')`, `DotSound.play(context, DotSound.Fx.SUCCESS)`를 씁니다. 소리 목록과 자세한 사용법은 [sound/README.md](sound/README.md)에 있습니다.

## 라이선스

| 대상 | 라이선스 |
|---|---|
| 코드, 영문·숫자 도트 글꼴, 아이콘, 사운드, 문서 | [MIT](LICENSE) |
| 도트 한글 데이터(`jeom-hangul.js`, `jeom_hangul.bin`) | [SIL OFL 1.1](LICENSES/OFL-1.1-Galmuri.txt), Galmuri11 Condensed © 2019–2025 Lee Minseo |
| Gradle Wrapper | [Apache License 2.0](LICENSES/Apache-2.0-Gradle.txt) |
| JEOM UI 로고(`brand/`, 웹 아이콘, 데모 페이지의 로고) | MIT 아님. JEOM UI를 가리키는 출처 표기용, [로고 사용 규칙](brand/README.md) |

개인과 회사 모두 상업용으로 쓸 수 있습니다. 배포할 때는 이렇게 하세요.

- **웹:** [라이선스 전문](web/licenses.txt)을 함께 배포하세요. `jeom.js`, `jeom.css`, `jeom-sound.js`, `jeom-hangul.js` 맨 위의 `/*! … */` 주석을 지우지 마세요. 압축 도구가 주석을 지운다면 `LICENSE`와 `LICENSES` 폴더를 함께 배포하세요.
- **Android:** 앱의 "오픈소스 라이선스" 화면에서 `R.raw.jeom_licenses` 내용을 보여 주세요. MIT와 OFL 전문이 들어 있습니다.
- **도트 한글이 필요 없다면:** 웹은 `jeom-hangul.js`를 넣지 않으면 되고, Android에서는 한글 데이터를 사용하지 않는지 먼저 확인하세요.

데모 페이지는 Geist와 Noto Sans KR을 Google Fonts에서 불러오므로 방문자의 IP 주소가 Google로 전송됩니다. 실제 서비스에서는 글꼴을 직접 올려 쓰는 편이 좋습니다.

출처와 상표는 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), 참여 방법은 [CONTRIBUTING.md](CONTRIBUTING.md)에 있습니다.

*English: JEOM UI code, icons and sounds use MIT. Gradle Wrapper uses Apache-2.0. Separate terms apply to the JEOM logo (see brand/README.md). The Hangul bitmap data is a modified version of Galmuri11 Condensed (© 2019–2025 Lee Minseo) under the SIL Open Font License 1.1.*
