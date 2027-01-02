# SPDX-FileCopyrightText: 2026 JEOM UI contributors
# SPDX-License-Identifier: MIT
"""Offline consistency checks for the JEOM UI source distribution."""
import base64
import hashlib
import re
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
WEB = ROOT / "web"
RAW = ROOT / "android/jeom-ui/src/main/res/raw"


def text(path):
    return path.read_text(encoding="utf-8").strip()


def check(condition, message):
    if not condition:
        raise SystemExit(f"FAIL: {message}")


def main():
    mit = text(ROOT / "LICENSE")
    ofl = text(ROOT / "LICENSES/OFL-1.1-Galmuri.txt")
    check("Permission is hereby granted" in mit and "THE SOFTWARE IS PROVIDED" in mit,
          "Incomplete MIT notice")
    check("Lee Minseo" in ofl and "SIL OPEN FONT LICENSE Version 1.1" in ofl
          and "OTHER DEALINGS IN THE FONT SOFTWARE." in ofl, "Incomplete Galmuri notice")
    for name in ("jeom.js", "jeom.css", "jeom-sound.js"):
        header = text(WEB / name).split("*/", 1)[0]
        check(mit in header and "SPDX-License-Identifier: MIT" in header, name)
    for path in (WEB / "licenses.txt", RAW / "jeom_licenses.txt"):
        notice = text(path)
        check(mit in notice and ofl in notice, path)
    for name in ("index", "layout", "components", "icons", "new", "sound"):
        check('href="licenses.txt"' in text(WEB / f"{name}.html"), name)
    keep = ElementTree.parse(RAW / "com_jeom_ui_keep.xml").getroot()
    check("@raw/jeom_licenses" in keep.get("{http://schemas.android.com/tools}keep", "").split(","),
          "Android resource keep rule")
    header, _, payload = text(WEB / "jeom-hangul.js").partition("*/")
    check(ofl in header and "SPDX-License-Identifier: OFL-1.1" in header, "Hangul OFL")
    match = re.fullmatch(r"Jeom\.useHangul\('([A-Za-z0-9+/=]+)'\);", payload.strip())
    check(match, "Hangul data format")
    bitmap = (RAW / "jeom_hangul.bin").read_bytes()
    check(len(bitmap) == 11172 * 10 and base64.b64decode(match[1], validate=True) == bitmap,
          "Web/Android Hangul mismatch")
    check(hashlib.sha256(bitmap).hexdigest() ==
          "487a08e9b9ed0972f12b782dee7b6f12df7977e8b439e05c78d31d2062fd3262",
          "Unexpected bitmap. Check the BDF version and attribution.")
    apache = text(ROOT / "LICENSES/Apache-2.0-Gradle.txt")
    check("Apache License" in apache and "Version 2.0" in apache and
          "END OF TERMS AND CONDITIONS" in apache, "Gradle Wrapper license")
    oggs = {p.stem: p for p in (WEB / "sound/ogg").glob("*.ogg")}
    wavs = {p.stem for p in (WEB / "sound/wav").glob("*.wav")}
    android = {p.stem: p for p in RAW.glob("*.ogg")}
    optional = {k for k in oggs if k.startswith(("jeom_alarm_", "jeom_ring_"))}
    check(len(oggs) == 35 and oggs.keys() == wavs, "Web sound inventory")
    check(len(optional) == 6 and android.keys() == oggs.keys() - optional,
          "Android should include only effects and notifications")
    for key, path in android.items():
        check(path.read_bytes() == oggs[key].read_bytes(), "Sound mismatch: " + key)
    print("OK: MIT, OFL, Apache-2.0, 6 demos, Android notices, 11,172 glyphs, "
          "35 Web and 29 Android sounds")


if __name__ == "__main__":
    main()
