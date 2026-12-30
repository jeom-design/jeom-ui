# 외부 자료와 출처 (Third-Party Notices)

JEOM UI의 코드, 영문·숫자 도트 글꼴, 아이콘, 사운드는 [MIT 라이선스](LICENSE)입니다. 사운드는 외부 음원이나 샘플 없이 `sound/tools/build.mjs`로 합성했습니다.
JEOM UI를 나타내는 로고는 MIT가 아니라 [로고 사용 규칙](brand/README.md)을 따릅니다. 아래 자료는 각자의 라이선스를 따릅니다.

*JEOM UI's code, Latin dot glyphs, icons and sounds are under the MIT License; the JEOM logo is not (see brand/README.md). The items below keep their own licenses.*

## 저장소에 들어 있는 것 (Bundled)

### Galmuri11 Condensed

| | |
|---|---|
| 저작권 | Copyright (c) 2019–2025 Lee Minseo (quiple@quiple.dev) |
| 출처 | https://github.com/quiple/galmuri (npm `galmuri` 2.40.3) |
| 라이선스 | SIL Open Font License 1.1, 전문: [LICENSES/OFL-1.1-Galmuri.txt](LICENSES/OFL-1.1-Galmuri.txt) |
| 해당 파일 | `web/jeom-hangul.js`, `android/jeom-ui/src/main/res/raw/jeom_hangul.bin` |
| 바꾼 내용 | `Galmuri11-Condensed.bdf`의 한글 11,172자를 7×11 비트 데이터로 변환 (`tools/build.py`) |

- 두 파일은 수정한 뒤에도 **OFL 1.1로만** 배포할 수 있습니다. MIT로 바꿀 수 없습니다.
- 앱이나 웹에 넣어 배포하거나 판매할 수 있지만, 글꼴 데이터만 따로 팔 수는 없습니다.
- 원저작자 이름을 제품 홍보나 보증에 쓰지 마세요.

**왜 일반체가 아니라 Condensed인가요?**
원저작자는 일반체 Galmuri11의 한글 2,355자 등은 자신의 창작물이 아니며, Bold와 Condensed는 모든 글리프가 자신의 순수한 창작물이라고 [README](https://github.com/quiple/galmuri#readme)에 밝히고 있습니다. JEOM UI는 출처가 분명한 Condensed만 씁니다. 다른 글꼴로 바꾸거나 일반체를 다시 넣지 마세요.

### 변환 원본 확인

원본은 npm 패키지 `galmuri@2.40.3`의 `dist/Galmuri11-Condensed.bdf`입니다. [공식 OFL 1.1](https://openfontlicense.org/open-font-license-official-text/)에 따라 변환본에도 같은 라이선스를 적용합니다. 한글 완성형 U+AC00부터 U+D7A3까지 글자당 10바이트에 저장했습니다. 웹의 Base64 데이터를 풀면 Android 바이너리와 동일합니다.

| 파일 | SHA-256 |
|---|---|
| 원본 BDF (LF) | `5c19d39413241e272810e115ee810feaea6c4b5684bfa3e17a98ef1cb3a7df63` |
| 변환한 한글 비트맵 | `487a08e9b9ed0972f12b782dee7b6f12df7977e8b439e05c78d31d2062fd3262` |

### Gradle Wrapper

`android/gradlew`, `android/gradlew.bat`, `android/gradle/wrapper/gradle-wrapper.jar`는 Gradle(https://github.com/gradle/gradle)의 파일이며 Apache License 2.0을 따릅니다. 전문은 [LICENSES/Apache-2.0-Gradle.txt](LICENSES/Apache-2.0-Gradle.txt)에 있습니다. 고치지 않았고, 앱에는 들어가지 않습니다.

### 로고의 글자 모양

JEOM 워드마크의 J, E, M은 Geist(Copyright 2024 The Geist Project Authors, SIL OFL 1.1, https://github.com/vercel/geist-font)의 글자 모양을 윤곽선으로 바꿔 그린 것입니다. 글꼴 파일은 들어 있지 않습니다.

## 저장소에 들어 있지 않은 것 (Not bundled)

데모 페이지가 Google Fonts에서 불러오는 글꼴입니다. 글꼴 파일은 이 저장소에 없습니다.

| 글꼴 | 저작권 | 라이선스 | 출처 |
|---|---|---|---|
| Geist | Copyright 2024 The Geist Project Authors | OFL 1.1 | https://github.com/vercel/geist-font |
| Noto Sans KR | Copyright 2014-2021 Adobe, with Reserved Font Name 'Source' | OFL 1.1 | https://github.com/notofonts/noto-cjk |

글꼴 파일을 직접 받아 함께 배포한다면 각 글꼴의 저작권 문구와 OFL 전문도 넣어야 합니다.

## 상표 (Trademarks)

Android와 Google Fonts는 Google LLC의 상표입니다. Bluetooth 단어와 로고는 Bluetooth SIG, Inc.의 상표이고, QR 코드는 DENSO WAVE INCORPORATED의 등록상표입니다. 그 밖의 이름과 상표는 각 소유자의 것입니다.
`bluetooth`, `qr` 같은 아이콘은 기능을 나타내려고 넣은 것이며 상표 사용 권한을 주지 않습니다.
JEOM UI는 위 회사나 다른 어떤 회사와도 제휴, 후원, 보증 관계가 없습니다.
