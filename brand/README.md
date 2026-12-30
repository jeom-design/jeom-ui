# JEOM UI 로고

JEOM UI라는 **디자인 시스템을 나타내는 로고**입니다. 출처를 밝히거나 소개할 때 참고로 쓰도록 넣었습니다. JEOM UI로 만든 앱이나 웹의 로고가 아닙니다. 내 앱에는 내 로고를 쓰세요.

로고를 꼭 넣을 필요는 없습니다. JEOM UI를 쓸 때 필요한 것은 라이선스 문구를 함께 배포하는 것뿐입니다([README의 라이선스](../README.md#라이선스)). 밝히고 싶다면 정보 화면이나 페이지 아래에 심볼과 "JEOM UI로 만들었습니다"를 작게 두세요.

*This logo identifies the JEOM UI design system. It is here for attribution and reference, not as a logo for apps built with JEOM UI. Displaying it is optional.*

| 폴더 | 내용 |
|---|---|
| `svg/` | 워드마크, 심볼, 앱 아이콘. `dark`는 어두운 배경용, `light`는 밝은 배경용입니다. |
| `png/` | 배경이 투명한 워드마크(너비 2048)와 심볼(1024) |
| `app-icons/` | JEOM UI 예제 앱의 아이콘 1024, 512, 192, 180 |
| `favicons/` | JEOM UI 데모 페이지의 탭 아이콘 |
| `android/res/` | Android용 벡터 로고와 예제 앱의 아이콘 |

## 쓰는 법

1. 하늘색은 12시 점 하나에만 씁니다.
2. 파일에 들어 있는 여백까지 비워 둡니다.
3. 너비 96보다 좁은 자리에는 워드마크 대신 심볼을 씁니다.
4. 비율, 색, 점의 수를 바꾸지 않습니다.

**Android (JEOM UI 예제 앱용):** `android/res`를 앱 모듈의 `res`에 복사하고 매니페스트에 `android:icon="@mipmap/ic_launcher"`와 `android:roundIcon="@mipmap/ic_launcher_round"`를 넣습니다. 내 앱에는 복사하지 마세요. 앱 아이콘이 JEOM UI 로고로 바뀝니다. 출처를 표시할 때는 `drawable/jeom_symbol.xml` 하나만 복사하면 됩니다. `jeom_wordmark`와 `jeom_symbol`은 `jeom-ui` 모듈의 색을 쓰며 어두운 테마와 밝은 테마를 따라갑니다.

## 사용 권한

이 폴더의 로고와 `web/`의 `favicon.ico`, `icon.svg`, `apple-touch-icon.png`, 데모 페이지 안의 로고 그림, `android/sample`의 앱 아이콘은 **MIT 라이선스에 들어가지 않습니다.**

- 해도 되는 것: JEOM UI를 소개하거나 "JEOM UI로 만들었습니다"라고 밝힐 때 그대로 쓰기, 저장소를 수정 없이 다시 배포하기
- 하면 안 되는 것: 자기 제품이나 회사의 로고로 쓰기, 수정한 버전을 공식 JEOM UI처럼 보이게 하기

수정한 버전을 따로 배포한다면 로고를 자기 것으로 바꿔 주세요.

*The JEOM logo is not covered by the MIT License. You may use it unmodified to refer to JEOM UI; do not use it as your own brand. Forks should replace it.*

워드마크의 J, E, M은 Geist 글꼴(© 2024 The Geist Project Authors, SIL OFL 1.1)의 글자 모양을 윤곽선으로 바꾼 것입니다.
