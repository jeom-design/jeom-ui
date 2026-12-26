# 외부 자료와 출처 (Third-Party Notices)

JEOM UI의 코드, 영문·숫자 도트 글꼴, 아이콘은 [MIT 라이선스](LICENSE)입니다.
아래 자료는 각자의 라이선스를 따릅니다.

*JEOM UI's code, Latin dot glyphs and icons are under the MIT License. The items below keep their own licenses.*

## 저장소에 들어 있는 것 (Bundled)

### Galmuri11 Condensed

| | |
|---|---|
| 저작권 | Copyright (c) 2019–2025 Lee Minseo (quiple@quiple.dev) |
| 출처 | [Galmuri 프로젝트](https://github.com/quiple/galmuri) · [npm galmuri 2.40.3](https://www.npmjs.com/package/galmuri/v/2.40.3) |
| 라이선스 | SIL Open Font License 1.1, 전문: [LICENSES/OFL-1.1-Galmuri.txt](LICENSES/OFL-1.1-Galmuri.txt) |
| 해당 파일 | `web/jeom-hangul.js`, `android/jeom-ui/src/main/res/raw/jeom_hangul.bin` |
| 바꾼 내용 | `Galmuri11-Condensed.bdf`의 한글 11,172자를 7×11 비트 데이터로 변환 (`tools/build.py`) |

- 두 파일은 수정한 뒤에도 **OFL 1.1로만** 배포할 수 있습니다. MIT로 바꿀 수 없습니다.
- 앱이나 웹에 넣어 배포하거나 판매할 수 있지만, 글꼴 데이터만 따로 팔 수는 없습니다.
- 출처 표기를 넘어 저작권자나 원저작자가 수정본을 홍보하거나 보증하는 것처럼 이름을 사용하려면 명시적인 서면 허가를 받으세요.

### 변환 원본 확인

원본은 npm 패키지 `galmuri@2.40.3`의 `dist/Galmuri11-Condensed.bdf`입니다. [공식 OFL 1.1](https://openfontlicense.org/open-font-license-official-text/)에 따라 변환본에도 같은 라이선스를 적용합니다. 한글 완성형 U+AC00부터 U+D7A3까지 글자당 10바이트에 저장했습니다. 웹의 Base64 데이터를 풀면 Android 바이너리와 동일합니다.

| 파일 | SHA-256 |
|---|---|
| 원본 BDF (LF) | `5c19d39413241e272810e115ee810feaea6c4b5684bfa3e17a98ef1cb3a7df63` |
| 변환한 한글 비트맵 | `487a08e9b9ed0972f12b782dee7b6f12df7977e8b439e05c78d31d2062fd3262` |

## 선택 가능한 글꼴 (Not bundled)

CSS는 아래 글꼴을 기기에서 찾습니다. 데모에는 이 글꼴 파일을 포함하지 않으며, 기본 설정으로는 Google Fonts에 연결하지 않습니다. 아래 글꼴을 직접 배포할 때는 실제 배포하는 버전의 저작권 문구 및 라이선스 전문을 함께 제공하고, 수정할 때는 예약된 글꼴 이름 조건을 확인하세요.

| 글꼴 | 저작권 | Google Fonts 배포본 라이선스 |
|---|---|---|
| Geist | Copyright 2024 The Geist Project Authors (https://github.com/vercel/geist-font.git) | [OFL 1.1](https://github.com/google/fonts/blob/main/ofl/geist/OFL.txt) |
| Noto Sans KR | Copyright 2014-2021 Adobe (http://www.adobe.com/), with Reserved Font Name 'Source' | [OFL 1.1](https://github.com/google/fonts/blob/main/ofl/notosanskr/OFL.txt) |

## 상표 (Trademarks)

JEOM UI의 라이선스는 제3자의 상표 사용권을 부여하지 않습니다. `bluetooth`는 호환성을 위해 유지한 아이콘 키이며 도안은 일반 무선 신호입니다. 공식 로고를 사용하려면 [Bluetooth SIG의 사용 조건](https://help.bluetooth.com/kb/hc/en-us/articles/14481283434637-where-can-the-bluetooth-trademarks-be-used)을 확인하세요.

Bluetooth® 워드마크 및 로고는 Bluetooth SIG, Inc.의 등록상표입니다. Android는 Google LLC의 상표입니다. [QR Code is a registered trademark of DENSO WAVE INCORPORATED.](https://www.qrcode.com/en/faq.html) 그 밖의 상표는 각 소유자에게 귀속됩니다. 해당 명칭은 식별을 위해 사용하며 각 회사의 후원이나 보증을 뜻하지 않습니다.
