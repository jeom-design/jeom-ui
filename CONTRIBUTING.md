# 기여 안내

기여해 주셔서 고맙습니다. 라이선스를 깨끗하게 지키기 위해 몇 가지만 확인해 주세요.

1. 보내신 코드, 아이콘, 문서는 [MIT 라이선스](LICENSE)로 공개되는 데 동의하는 것으로 봅니다.
2. 직접 만들었거나 공개할 권리가 있는 것만 보내 주세요. 다른 회사의 아이콘, 글꼴, 화면, 로고를 따라 그린 것과 효과음 사이트에서 받은 소리는 받지 않습니다.
3. 외부 자료를 넣을 때는 출처, 저작권자, 라이선스를 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)에 적어 주세요.
4. `jeom-hangul.js`와 `jeom_hangul.bin`은 OFL 1.1 파일입니다. 이 두 파일을 고치면 그 부분은 OFL 1.1로 공개됩니다.
5. 새 소스 파일 맨 위에는 `SPDX-License-Identifier: MIT`를 넣어 주세요.

아이콘은 `tools/icons.txt`에 9×9로 그리고 `python3 tools/build.py`를 실행하면 웹과 Android에 함께 들어갑니다. 소리는 `sound/README.md`의 "고치기"를 보세요.

## 배포 전 확인

- 외부 자료의 배포 허가와 상표 사용 범위를 별도로 확인하세요. 아이콘과 글자 데이터를 직접 그렸다면 출처를 커밋이나 기여 설명에 기록하세요.
- `python3 tools/build.py /path/to/Galmuri11-Condensed.bdf`는 [기록된 원본](THIRD_PARTY_NOTICES.md)과 일치할 때만 한글 데이터를 다시 만듭니다. 다른 버전을 사용할 때는 출처, 변환 규격, 허가 조건과 고지를 먼저 확인하세요.
- 라이선스가 변경되면 웹과 Android의 고지 파일, JS와 CSS 헤더, 문서도 함께 갱신하세요. `python3 tools/check_licenses.py`로 파일 누락과 데이터 불일치를 확인하세요. 이 검사는 저작권 소유 여부나 상표 사용 허가를 판정하지 않습니다.
