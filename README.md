# JEOM UI 2.0
<img width="2048" height="746" alt="jeom-wordmark-dark-2048w" src="https://github.com/user-attachments/assets/3c030fc7-f766-40b1-9d2e-b171d726422a" />

블랙과 화이트, 하늘색 하나로 그리는 도트 매트릭스 디자인 시스템입니다. 웹(HTML·CSS·JS)과 Android(Kotlin, XML View)가 같은 글꼴, 아이콘, 색, 그래프 규칙을 씁니다.

[Website](https://jeom-design.github.io/) · [Documentation](https://jeom-design.github.io/start.html) · [Components](https://jeom-design.github.io/components.html)

## 2.0에서 달라진 점

- **꺼진 조작 요소가 보입니다.** 새 토큰 `control`이 배경과 3:1 이상 차이 납니다. 그래프의 빈 점은 그대로 `dot-off`입니다.
- **체크와 라디오에 표시가 생겼습니다.** 색을 구분하지 못해도 ✓와 가운데 점으로 압니다.
- **웹 폼에 값이 담깁니다.** `name`을 주면 스위치, 슬라이더, 범위, 수량, 별점, 날짜, 시간이 `<form>`으로 전송되고 `reset`도 됩니다.
- **새 컴포넌트:** 날짜, 시간, 범위, 값이 보이는 그래프, 화면 틀, 버튼 크기와 불러오는 중. Android에는 탭, 단계, 메뉴, 아래 창도 추가했습니다.
- **움직임:** 숫자, 스위치, 막대, 원, 계기판이 바뀔 때 점이 차례로 켜집니다. 기기의 동작 줄이기 설정을 따릅니다.

1.x에서 올릴 때: 수량은 `<div class="jm-stepper">` 대신 `<jm-stepper>`를 권합니다. 예전 마크업도 동작합니다. 그 밖의 이름은 그대로입니다.

## 규칙

1. 점 지름은 간격(pitch)의 72%입니다. 3 미만의 작은 아이콘만 92%로 키웁니다.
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

전체 컴포넌트와 마크업은 `web/components.html`에 있습니다. 필요한 부분을 복사해 쓰세요.

- 입력: `jm-check`(체크·라디오), `jm-stepper`, `jm-search`, `jm-drop`, `select.jm-input`, `textarea.jm-input`
- 안내: `jm-badge`, `jm-banner`, `jm-dialog`, `jm-sheet`, `jm-menu`, `data-tip`, `jm-empty`, `jm-skel`, `Jeom.toast('저장했어요', { icon: 'check' })`
- 이동: `jm-tabs`, `jm-path`, `jm-pages`, `jm-steps`, `jm-fold`
- 내용: `jm-table`, `jm-bubble`

창은 `<button data-jm-open="창id">`로 열고 창 안의 `data-jm-close` 단추로 닫습니다.

기본 CSS 클래스: `jm-btn`(`--accent`, `--line`, `--icon`), `jm-card`, `jm-chip`, `jm-seg`, `jm-input`, `jm-row`, `jm-nav`, `jm-toast`.

### 아이콘

9×9 격자 아이콘 134개가 있습니다. `web/icons.html`에서 한글이나 영문으로 찾고, 누르면 HTML이나 Android 코드가 복사됩니다.
직접 추가하려면 `tools/icons.txt`에 이름과 9줄 그림(`#`은 켜진 점)을 넣고 `python3 tools/build.py`를 실행하세요. 웹과 Android 코드에 함께 반영됩니다.
기존 `bluetooth` 키는 범용 무선 연결 도안을 표시합니다.

## Android

1. `android/jeom-ui` 폴더를 프로젝트에 복사하고 `settings.gradle.kts`에 `include(":jeom-ui")`를 더합니다.
2. 앱 `build.gradle.kts`에 `implementation(project(":jeom-ui"))`를 더합니다.
3. `setContentView(com.jeom.ui.R.layout.jm_sample)`로 예제 화면을 확인합니다. 추가 컴포넌트는 `jm_sample_components`에 있습니다.

최소 버전은 Android 7.0(API 24)이고 다른 라이브러리는 필요 없습니다.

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
뷰: `DotTextView`, `DotIconView`, `DotBarsView`, `DotLineView`, `DotMeterView`, `DotRingView`, `DotHeatView`, `DotLoaderView`, `DotSwitch`, `DotSlider`, `DotCheckBox`, `DotRadioButton`, `DotStepper`, `DotRatingView`, `DotPinView`, `DotGaugeView`, `DotWaveView`, `DotAvatarView`, `DotMarqueeView`, `DotRangeSlider`, `DotCalendarView`, `DotTimePicker`, `DotChartView`, `DotTabs`, `DotStepsView`.

```kotlin
calendar.onDateChange = { date -> title.text = date.toString() }   // 2026-12-18
range.onRangeChange = { low, high -> … }
DotMenu(this).add("share", "공유") { … }.add("trash", "지우기") { … }.show(button)
DotSheet(this).apply { setContentView(R.layout.my_sheet) }.show()
```

아이콘을 버튼이나 메뉴에 넣을 때는 `DotIconDrawable(context, "heart")`를 씁니다.
스타일: `Jeom.Card`, `Jeom.Button`, `Jeom.Button.Accent`, `Jeom.Button.Line`, `Jeom.Chip`, `Jeom.Input`, `Jeom.Title`, `Jeom.Body`, `Jeom.Caption`, `Jeom.Badge`, `Jeom.Badge.On`, `Jeom.Banner`, `Jeom.Bubble`, `Jeom.Bubble.Me`, `ThemeOverlay.Jeom.Dialog`, `Jeom.Button.Large`, `Jeom.Cell`, `Jeom.Cell.Head`, `Jeom.AppBarTitle`.

색은 기기의 어두운/밝은 설정을 따릅니다. `AppCompatActivity`를 쓴다면 앱에 이런 테마를 두세요.

```xml
<style name="Theme.MyApp" parent="Theme.AppCompat.DayNight.NoActionBar">
    <item name="android:windowBackground">@color/jm_bg</item>
    <item name="colorAccent">@color/jm_accent</item>
</style>
```

늘 어둡게 하려면 `AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)`.
Material Components 테마에서는 `<Button>`이 자체 배경을 쓰므로 `androidx.appcompat.widget.AppCompatButton`으로 바꿔 쓰세요.

## 라이선스와 배포

| 구분 | 적용 조건 |
|---|---|
| JEOM UI 코드, 문서, 영문·숫자 도트 글자, 아이콘 | [MIT](LICENSE) · 복사본이나 주요 부분을 배포할 때 저작권 및 허가 문구를 포함합니다. |
| 한글 데이터 `jeom-hangul.js`, `jeom_hangul.bin` | [SIL OFL 1.1](LICENSES/OFL-1.1-Galmuri.txt) · Galmuri11 Condensed 2.40.3을 변환했습니다. 글꼴 데이터와 수정본에는 OFL이 계속 적용됩니다. |

두 라이선스 모두 상업용 앱에 포함할 수 있습니다. 한글 글꼴 데이터는 단독으로 판매할 수 없습니다. JEOM UI가 사용하는 한글 데이터의 저작권자와 변환 방식은 [외부 자료와 출처](THIRD_PARTY_NOTICES.md)에 적혀 있습니다.

### 웹 배포

- `jeom.js`와 `jeom.css`는 각각 MIT 전문을, `jeom-hangul.js`는 한글 글꼴 저작권과 OFL 전문을 파일 첫머리에 포함합니다.
- 파일을 묶거나 압축할 때 이 주석을 유지하세요. 주석을 제거한다면 [web/licenses.txt](web/licenses.txt)를 배포물에 넣고 사용자가 열 수 있게 연결하세요. 데모 네 페이지는 이 파일을 링크합니다.
- 한글 도트가 필요 없으면 `jeom-hangul.js`를 생략할 수 있습니다. 글꼴 데이터가 없는 배포물에는 해당 OFL 고지가 필요하지 않습니다. MIT 고지는 유지하세요.

데모는 기기에 설치된 Geist, Noto Sans KR, 시스템 글꼴 순으로 표시합니다. 외부 글꼴을 자동으로 요청하지 않습니다. 이전 데모와 같은 웹 폰트를 사용하려면 [Google Fonts 안내](https://developers.google.com/fonts/docs/getting_started)를 참고하고 외부 요청에 대한 개인정보 처리 방침을 검토한 뒤 다음 줄을 `<head>`에 추가하세요.

```html
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Geist:wght@400;500;600&amp;family=Noto+Sans+KR:wght@400;500;600&amp;display=swap">
```

### Android 배포

[jeom_licenses.txt](android/jeom-ui/src/main/res/raw/jeom_licenses.txt)에 MIT와 OFL 전문이 있습니다. 앱의 오픈소스 라이선스 화면에서 다음과 같이 읽어 표시할 수 있습니다.

```kotlin
val notices = context.resources.openRawResource(com.jeom.ui.R.raw.jeom_licenses)
    .bufferedReader(Charsets.UTF_8).use { it.readText() }
licenseTextView.text = notices
```

리소스 축소를 사용하는 경우 `res/raw/com_jeom_ui_keep.xml`도 함께 복사하세요. 출시 빌드에서 고지 화면이 열리는지 확인하세요. 도트 한글을 빼려면 `res/raw/jeom_hangul.bin`의 경로와 이름을 유지하고 내용을 비우세요. 전체 저장소를 배포할 때는 포함된 각 파일의 고지를 그대로 유지하세요.

[기여 안내](CONTRIBUTING.md) · [출처 및 상표](THIRD_PARTY_NOTICES.md) · [웹과 Android의 라이선스 전문](web/licenses.txt)

*JEOM UI code is MIT-licensed. The Hangul bitmap data is derived from Galmuri11 Condensed (© 2019–2025 Lee Minseo) and is distributed under the SIL Open Font License 1.1.*
