# JEOM UI 사운드

JEOM UI 3.0의 소리 35개입니다. 효과음 26개, 알림 3개, 벨소리 3개, 알람 3개가 있습니다. `web/sound.html`에서 모두 들어 볼 수 있습니다.

켜기만 하면 컴포넌트가 상황에 맞는 소리를 스스로 냅니다. **처음에는 꺼져 있으니** 사용자가 켜고 끄는 설정을 함께 두세요.

## 웹

```html
<script src="jeom.js"></script>
<script src="jeom-sound.js"></script>   <!-- sound/ogg, sound/wav 폴더를 같은 곳에 둡니다 -->

<jm-switch data-jm-sound-toggle aria-label="효과음"></jm-switch>   <!-- 설정 스위치는 이 한 줄이면 됩니다 -->
```

```js
Jeom.sound.enabled = true;                 // 켜고 끄기. 다음에 열어도 그대로입니다
Jeom.sound.volume = .6;
Jeom.sound.play('success');                // 직접 낼 때. 꺼져 있으면 내지 않습니다
Jeom.sound.map.tap = false;                // 누르기 소리만 끄기. 'like'처럼 이름을 주면 바꿉니다

const alarm = Jeom.sound.loop('alarm_yeoldusi');   // 멈출 때까지 되풀이. 소리 설정과 상관없이 납니다
alarm.stop();
```

```html
<button class="jm-btn" data-jm-sound="send">보내기</button>   <!-- 이 버튼만 다른 소리로 -->
<section data-jm-sound="off">…</section>                      <!-- 이 안에서는 조용히 -->
```

`Jeom.toast`, `Jeom.snack`, `Jeom.confirm`, `Jeom.transition`에는 `{ sound: 'like' }`나 `{ sound: false }`를 줄 수 있습니다.

- 브라우저는 사용자가 페이지를 한 번 누르기 전에는 소리를 막습니다. 페이지가 열리자마자 나는 소리는 낼 수 없습니다.
- 파일을 더블클릭해 연 페이지에서도 소리가 나지만, 서버로 열 때보다 조금 늦을 수 있습니다.
- OGG를 못 읽는 오래된 Safari에서는 저절로 WAV를 씁니다. 그런 기기를 지원하지 않는다면 `sound/wav`는 올리지 않아도 됩니다.

## Android

효과음과 알림은 라이브러리에 들어 있습니다. 벨소리와 알람은 커서(6개에 약 1.5MB) 넣지 않았습니다. 필요한 것만 `android/sample/src/main/res/raw`에서 내 앱의 `res/raw`로 복사하세요.

```kotlin
DotSound.setEnabled(context, true)              // 켜고 끄기. 다음에 열어도 그대로입니다
DotSound.preload(context)                       // 앱을 열 때 부르면 첫 소리부터 늦지 않습니다
DotSound.play(context, DotSound.Fx.SUCCESS)     // 직접 낼 때
DotSound.set(sendButton, DotSound.Fx.SEND)      // 이 버튼만 다른 소리로
DotSound.mute(layout)                           // 이 안에서는 조용히
DotSound.map[DotSound.Fx.TAP] = null            // 누르기 소리만 끄기

val alarm = DotSound.loop(context, R.raw.jeom_alarm_yeoldusi, alarm = true)
alarm?.stop()                                   // 화면을 닫을 때 꼭 부르세요

DotNotification.channel(context, "message", "메시지", com.jeom.ui.R.raw.jeom_noti_tok)   // 소리가 나는 알림 채널
```

- 효과음은 기기의 시스템 소리 크기를 따르고, 무음이나 진동 모드에서는 나지 않습니다.
- 기기의 기본 터치음과 겹치지 않게 하려면 내 앱 테마에 `<item name="android:soundEffectsEnabled">false</item>`를 넣으세요. 예제 앱이 이렇게 합니다.
- 알림 채널은 한 번 만들면 코드로 소리를 바꿀 수 없습니다. 바꾸려면 채널 id를 새로 정하세요.

## 한 번에 하나만

버튼을 눌러 저장이 끝나면 누르기와 성공이 겹칩니다. 이럴 때는 더 중요한 소리 하나만 냅니다. `play`로 직접 낸 소리가 가장 먼저이고, 누르기가 가장 나중입니다. 다이얼과 슬라이더가 끝에 닿은 소리는 다시 잡을 때까지 한 번만 납니다.

## 소리 목록

웹은 앞의 `jeom_`과 `fx_`를 뺀 이름(`tap`, `noti_tok`)을, Android는 `DotSound.Fx.TAP`처럼 대문자를 씁니다.

### 알림

| 파일 | 이름 | 길이 | 쓰는 곳 |
|---|---|---|---|
| `jeom_noti_tok` | 톡 | 1.5초 | 메시지처럼 자주 오는 알림 |
| `jeom_noti_jul` | 줄 | 1.7초 | 완료, 목표 달성 |
| `jeom_noti_beonjim` | 번짐 | 2.0초 | 놓치면 안 되는 소식 |

### 벨소리

| 파일 | 이름 | 길이 | 느낌 |
|---|---|---|---|
| `jeom_ring_gori` | 고리 | 17.3초 | 로고의 점 12개를 한 바퀴씩 돕니다 |
| `jeom_ring_gyeokja` | 격자 | 17.3초 | 16칸 리듬. 가장 경쾌합니다 |
| `jeom_ring_mulgyeol` | 물결 | 17.3초 | 세기가 출렁입니다. 가장 조용합니다 |

### 알람

| 파일 | 이름 | 길이 | 느낌 |
|---|---|---|---|
| `jeom_alarm_saebyeok` | 새벽 | 17.3초 | 점 하나에서 12개까지 늘어납니다 |
| `jeom_alarm_maekbak` | 맥박 | 11.5초 | 또렷한 신호음이 절반부터 빨라집니다 |
| `jeom_alarm_yeoldusi` | 열두 시 | 13.0초 | 12번 세고 화음이 울립니다. 타이머에도 씁니다 |

벨소리와 알람은 끝과 처음이 이어지도록 만들었습니다. 반복 재생을 켜고 쓰세요.

### 터치 효과음

**만지기**

| 파일 | 이름 | 길이 | 쓰는 때 | 스스로 내는 곳 |
|---|---|---|---|---|
| `jeom_fx_tap` | 누르기 | 0.08초 | 일반 버튼을 누를 때 | `jm-btn` |
| `jeom_fx_tick` | 눈금 | 0.04초 | 다이얼, 휠, 슬라이더가 한 칸 움직일 때 | `jm-dial`, `jm-wheel`, `jm-slider`, `jm-range`, `jm-stepper`, `jm-time`, `jm-eq` |
| `jeom_fx_hold` | 꾹 | 0.9초 | 길게 누르기와 밀어서 확인이 끝났을 때 | `jm-hold`, `jm-slide`의 `confirm` |
| `jeom_fx_key` | 키 | 0.08초 | 키패드와 비밀번호 숫자를 누를 때 | `jm-keypad`, `jm-pattern` |
| `jeom_fx_delete` | 지우기 | 0.15초 | 한 글자씩 지울 때 | `jm-keypad`의 지우기 |
| `jeom_fx_select` | 고르기 | 0.18초 | 칩, 묶음 버튼, 탭에서 하나를 고를 때 | `jm-seg`, `jm-chips`, `jm-tabbar` |
| `jeom_fx_limit` | 끝 | 0.18초 | 다이얼과 슬라이더가 끝에 닿아 더 안 움직일 때 | `jm-dial`, `jm-slider`, `jm-stepper` |
| `jeom_fx_pick` | 들기 | 0.28초 | 길게 눌러 끌기 시작할 때 | 코드로 직접 |
| `jeom_fx_drop` | 놓기 | 0.25초 | 끌던 것을 내려놓을 때 | 코드로 직접 |

**화면**

| 파일 | 이름 | 길이 | 쓰는 때 | 스스로 내는 곳 |
|---|---|---|---|---|
| `jeom_fx_open` | 열기 | 0.38초 | 아래 창, 메뉴, 접힌 칸이 열릴 때 | `jm-sheet`, `jm-menu`, `jm-fold` |
| `jeom_fx_close` | 닫기 | 0.26초 | 열린 창이 닫힐 때 | `jm-sheet`, `jm-menu`, `jm-fold` |
| `jeom_fx_swipe` | 넘기기 | 0.2초 | 쪽을 넘기거나 화면이 바뀔 때 | `Jeom.transition` |
| `jeom_fx_refresh` | 새로고침 | 0.6초 | 당겨서 새로고침이 걸렸을 때 | `jm-refresh`의 `refresh` |

**상태와 결과**

| 파일 | 이름 | 길이 | 쓰는 때 | 스스로 내는 곳 |
|---|---|---|---|---|
| `jeom_fx_on` | 켜기 | 0.5초 | 스위치와 체크가 켜질 때. 하늘색 음으로 올라갑니다 | `jm-switch`, `jm-check`, `jm-tile` |
| `jeom_fx_off` | 끄기 | 0.32초 | 꺼질 때. 하늘색 없이 내려갑니다 | `jm-switch`, `jm-check`, `jm-tile` |
| `jeom_fx_success` | 됐어요 | 1.1초 | 저장, 결제, 전송이 끝났을 때 | `Jeom.toast`, `Jeom.snack`의 check 아이콘 |
| `jeom_fx_error` | 틀림 | 0.45초 | 비밀번호가 틀리거나 입력이 잘못됐을 때. 하늘색이 없습니다 | `jm-pattern`의 `fail()`, `jm-textfield`의 error |
| `jeom_fx_warn` | 주의 | 0.4초 | 지우기처럼 되돌릴 수 없는 일을 묻기 전 | `Jeom.confirm` |
| `jeom_fx_like` | 좋아요 | 0.7초 | 하트, 별점, 저장 표시를 켤 때 | `jm-rating` |

**대화와 기기**

| 파일 | 이름 | 길이 | 쓰는 때 | 스스로 내는 곳 |
|---|---|---|---|---|
| `jeom_fx_send` | 보내기 | 0.45초 | 메시지나 글을 보낼 때 | 코드로 직접 |
| `jeom_fx_receive` | 받기 | 0.55초 | 열려 있는 대화에 새 말풍선이 올 때 | 코드로 직접 |
| `jeom_fx_lock` | 잠금 | 0.28초 | 화면이나 항목을 잠글 때 | 코드로 직접 |
| `jeom_fx_unlock` | 풀림 | 0.75초 | 패턴이나 비밀번호가 맞았을 때 | 코드로 직접 (`jm-pattern`, `jm-keypad` 다음에) |
| `jeom_fx_listen` | 듣기 시작 | 0.85초 | 음성 입력이 켜질 때 | `jm-voice`의 listening |
| `jeom_fx_listen_end` | 듣기 끝 | 0.6초 | 음성 입력이 꺼질 때 | `jm-voice`가 listening을 벗어날 때 |
| `jeom_fx_charge` | 충전 | 1.3초 | 충전기를 꽂았을 때 | `jm-battery`의 charging |

## 규칙

1. 점 하나는 짧은 음 하나입니다. 음 길이는 간격의 72%입니다.
2. 꺼진 점도 들립니다. 알림, 벨소리, 알람의 빈 박자에 아주 작은 틱이 있습니다.
3. 하늘색 점은 언제나 D6 종소리이고, 한 소절에 많아야 한 번 나옵니다.
4. 알림, 벨소리, 알람의 박자는 90ms 단위입니다. `jm-loader`가 한 칸 움직이는 시간입니다.
5. 켜짐, 성공, 풀림처럼 상태가 살아나면 하늘색 음이 나고, 꺼짐, 닫힘, 틀림에는 나지 않습니다.
6. 틀림은 낮은 소리 두 번, 주의는 중간 높이 세 번입니다. 높이뿐 아니라 횟수로도 구분합니다.

## 쓸 때 지킬 것

- 효과음에는 끄는 설정을 함께 두세요. 기본은 꺼짐을 권합니다.
- 소리로만 알리지 마세요. 화면 표시나 진동을 함께 씁니다.
- 모든 조작에 소리를 넣지 마세요. 결과를 알려야 하는 곳부터 넣고, 한 번 누를 때는 하나만 냅니다.
- `jeom_fx_tick`은 빠르게 이어지므로 음량을 더 낮춰도 좋습니다.
- 알람은 벨소리보다 크게 만들었습니다. 처음 들을 때 음량을 확인하세요.

## 고치기

Node.js만 있으면 됩니다. 저장소 맨 위 폴더에서 실행하세요.

```
node sound/tools/build.mjs    # 악보를 합성해 web/sound/wav와 score.js를 만듭니다
node sound/tools/check.mjs    # 클리핑, 끝 처리, 반복 이음매를 검사합니다
node sound/tools/ogg.mjs      # 나온 주소를 Chrome이나 Edge로 열면 웹과 Android의 OGG를 만듭니다
```

음은 `build.mjs`의 "악보", 음색은 "음색", 음량은 "목록"의 `lufs`와 `peak`에서 바꿉니다.

## 라이선스

[MIT](../LICENSE)입니다. 외부 음원이나 샘플 없이 코드로 합성했습니다. `build.mjs`를 실행하면 같은 파일이 그대로 나옵니다.
