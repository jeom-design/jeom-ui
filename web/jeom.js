/*! JEOM UI 3.0 — 도트 매트릭스 컴포넌트. 의존성 없음.

 * SPDX-License-Identifier: MIT

MIT License

Copyright (c) 2026 jeom-design
Copyright (c) 2026 JEOM UI contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
(function (root) {
'use strict';

/* ───────── 코어: 글꼴·배치 (DOM 없이 동작) ───────── */

// 5×7 글꼴. 한 글자 = 행 7개, 행 하나 = 32진수 한 자리(5비트, 왼쪽이 높은 자리)
var FONT = {
  '0':'ehjlphe','1':'4c4444e','2':'eh1248v','3':'v2421he','4':'26aiv22','5':'vgu11he','6':'68guhhe','7':'v124888','8':'ehhehhe','9':'ehhf12c',
  A:'ehhhvhh',B:'uhhuhhu',C:'ehggghe',D:'sihhhis',E:'vgguggv',F:'vgguggg',G:'ehgnhhf',H:'hhhvhhh',I:'e44444e',J:'72222ic',K:'hikokih',L:'ggggggv',M:'hrllhhh',
  N:'hhpljhh',O:'ehhhhhe',P:'uhhuggg',Q:'ehhhlid',R:'uhhukih',S:'fgge11u',T:'v444444',U:'hhhhhhe',V:'hhhhha4',W:'hhhllla',X:'hha4ahh',Y:'hhha444',Z:'v1248gv',
  '%':'op248j3','+':'044v440','/':'01248g0','?':'eh12404'
};
// 폭이 좁은 글자: [폭, 행]
var NARROW = {
  ' ':[3,'0000000'], ':':[1,'0010100'], '.':[1,'0000001'], ',':[2,'0000012'], '-':[3,'0007000'],
  '°':[3,'7570000'], '!':[1,'1111101'], "'":[1,'1100000'], '·':[1,'0001000']
};
// 9×9 아이콘. 행 하나 = 16진수 세 자리(9비트)
var ICONS = /*ICONS*/{"home": "0100280440821010820920920fe", "search": "070088104104104088074002001", "bell": "01007c0820820820821ff000038", "heart": "0000c61ef1ff1ff0fe07c038010", "play": "0800e00f80fe0ff0fe0f80e0080", "pause": "0000ee0ee0ee0ee0ee0ee0ee000", "plus": "0000100100100fe010010010000", "minus": "0000000000000fe000000000000", "check": "000001002104088050020000000", "close": "000082044028010028044082000", "arrow": "0100080040021ff002004008010", "sun": "01008203807c17d07c038082010", "rain": "0380440821010fe000092000048", "moon": "0380600c00c00c00e107e03c000", "music": "03f0210210210210e71ef0c6000", "wifi": "00007c082139044000010000000", "battery": "0001fe10217b17b17b1021fe000", "user": "03804404403800007c082101101", "settings": "00006019f06000000c1f300c000", "alert": "0100280280440540920821111ff", "camera": "0000701ff1391451451391ff000", "mic": "0380380380380ba08207c01007c", "chart": "0000060060360361b61b61b6000", "star": "0100100381ff0fe07c07c0c6082", "calendar": "0821ff1011ff1011551011511ff", "mail": "0001ff1831451291111011ff000", "lock": "07c0820821ff1011111111011ff", "trash": "0381ff0000fe0aa0aa0aa0aa0fe", "download": "0100100100920540380100001ff", "share": "0060060180c00c0018006006000", "pin": "07c082092082044044028010000", "eye": "00000007c08211108207c000000", "folder": "0000f010f1011011011011ff000", "phone": "07c04404404404404404405407c", "refresh": "07d0831071001010011c118217c", "up": "010038054092111010010010010", "menu": "0001ff0000001ff0000001ff000", "more": "0000000000db0db000000000000", "down": "000000101082044028010000000", "back": "008010020040080040020010008", "forward": "020010008004002004008010020", "next": "0820c20e20f20fa0f20e20c2082", "prev": "08208608e09e0be09e08e086082", "cloud": "0000380460c11011010fe000000", "snow": "0100540380921ff092038054010", "storm": "0380460810ff00001803c018010", "wind": "0000180041f80001fe001006000", "umbrella": "01007c0fe1ff010010010050020", "drop": "010010028044082082082044038", "temp": "03802802803803807c0fe0fe07c", "fire": "0100180380bc0de0fe0c6044038", "stop": "0000fe0fe0fe0fe0fe0fe0fe000", "record": "07c08213917d17d17d13908207c", "volume": "0200641e21e91e91e91e2064020", "mute": "0200601e01ea1e41ea1e0060020", "image": "1ff10114110510b1511a11011ff", "video": "0001fc1051071071071051fc000", "headphone": "07c0821011011831c71c7183000", "shuffle": "00000218704a03004a187002000", "repeat": "0040fe1041011011010410fe040", "chat": "0001ff1011551011ff060040000", "call": "1801c01c00c00c006603f01f006", "send": "1801601181061ff106118160180", "link": "0000000ee1011391010ee000000", "users": "0c61291290c60000ee111111000", "smile": "07c08212912910114513908207c", "laptop": "0000fe0820820820820fe0001ff", "monitor": "1ff1011011011011ff01001007c", "watch": "03803807c09209a08207c038038", "bluetooth": "010018054038010038054018010", "cpu": "0540fe1830ba1bb0ba1830fe054", "plug": "0440440fe082082044038010010", "bulb": "07c082082082044028038000038", "key": "0000000e011011f1120e2000000", "speaker": "0fe0920820ba0c60d60c60ba0fe", "printer": "07c0441ff1011051ff04404407c", "game": "0000fe1211751211390c6000000", "keyboard": "0000001ff1551011551391ff000", "car": "00007c0820821ff1451ff0c6000", "bus": "0fe1011ff1111111ff1451ff0c6", "train": "07c0fe0920920fe0c60fe044082", "plane": "01001003807c1ff010010038044", "flag": "0fe0fc0f80fc0fe080080080080", "compass": "07c08210511913913114108207c", "building": "0fe0820aa0820aa0820920921ff", "store": "0fe1ff1550aa0820ba0aa0aa0fe", "cart": "1800ff08108104207e000066066", "bag": "0380441ff1451011011011011ff", "card": "0001ff1011ff1ff1011611ff000", "gift": "0c60aa1ff1111ff0920920920fe", "coffee": "0480480001fc107105107088070", "food": "1531551551f5047041041041041", "pill": "0000000fe1f11f11f10fe000000", "dumbbell": "0000000821831ff183082000000", "bed": "00010010016017f1ff101101000", "book": "0001c71291111111111d7038000", "tree": "01003807c03807c0fe1ff010010", "leaf": "0070190210490520620440b8100", "cat": "10118317d10114510111108207c", "clock": "07c09211111111d10110108207c", "alarm": "18317d08211111111910108217d", "timer": "1ff0820fe07c0380540ba0fe1ff", "edit": "00200700e0140280500a00c0100", "copy": "07f0411fd1051051051071041fc", "save": "1fe14917910117d1451451451ff", "filter": "1ff101082044028028028030020", "upload": "0100380540920100100100001ff", "undo": "0400801fc08204100100100207c", "open": "1ef1031051091101011011011ff", "expand": "1c71011010000000001011011c7", "collapse": "0440441c70000000001c7044044", "scan": "1c71011010001ff0001011011c7", "arrow-left": "0100200400801ff080040020010", "arrow-down": "010010010010111092054038010", "eye-off": "10008007c0a211108a07c002001", "unlock": "07c0800801ff1011111111011ff", "info": "07c09210113111111113908207c", "help": "07c08213110911110111108207c", "code": "000000044092111092044000000", "terminal": "1ff10114112111112114d1011ff", "file": "0f808c08a08e0820ba0820ba0fe", "qr": "1d71451d70001550281c51521cb", "grid": "1ef1291291ef0001ef1291291ef", "list": "0001bf0000001bf0000001bf000", "bookmark": "0fe0820820820820820920aa0c6", "tag": "1f0108144102101082044028010", "trophy": "0fe1c71451c704403801001007c", "globe": "07c0921291ff1291ff12909207c", "zap": "01c0380700fe01c038070060040", "shield": "1ff101105109151121082044038", "like": "0180140241e71411411411421fe", "ai": "0100fe10114510117d1010fe000", "sparkle": "0200220770fa1fc0f8070020020", "up-small": "000000010028044082101000000", "sunrise": "00001008203807c17d0001ff07c", "moon-star": "0720c71821801801820c607c000", "rainbow": "00007c082139145155155000000", "fog": "0001fc00007f0001fc00007f000", "tornado": "1ff0000fe00007c00001c000010", "mountain": "01002804406c0aa0821011ff000", "wave": "0000c61290100c6129010000000", "flower": "0380440d61390d6044038010070", "sprout": "0001831450aa06c0100100100fe", "cactus": "0100381391391bb0fe0380380fe", "dog": "0fe1831ab1831bb0920ba044038", "bird": "0700881a808908708104203c028", "fish": "000079085123103085079000000", "rabbit": "0c60aa0aa0aa0440aa09208207c", "bug": "08204407c1550d61550540ba101", "paw": "06c06c1011bb07c0fe0fe06c000", "planet": "00307d0821051191610c217c180", "rewind": "0000110330770ff077033011000", "fast-forward": "0001101981dc1fe1dc198110000", "album": "07c08a1051391291391410a207c", "radio": "0060180601ff1051711751011ff", "podcast": "07c082139145155038010010038", "playlist": "1f00001f30041c400401c01c000", "equalizer": "0920920ba0921d2097092092000", "soundwave": "000010054054155054054010000", "mic-off": "0e00ea0e40ea1500e00400e0000", "film": "1ff1451c71451ff1451c71451ff", "photos": "07f0411fd10512715418c1fc000", "tv": "0440281ff1011011011011ff082", "subtitles": "0001ff10110117510115d1ff000", "cast": "1ff1010011c1021191051157000", "palette": "07c08212910114210c148084078", "sad": "07c08214514510113914508207c", "wink": "07c08214114d10114513908207c", "surprise": "07c08214510113912913908207c", "hand": "0280aa0aa0aa0fe0fe0fe07c038", "at": "07c08213514d14514d13608007c", "hash": "0440441ff0440440441ff044044", "quote": "0000000660880ee0ee0ee000000", "translate": "0c01201e012001d005007009011", "megaphone": "00601a1e21031031e205a046060", "chats": "1f810810f1b90a102103b002000", "call-end": "0000000fe1ff1c71c7000000000", "bell-off": "1100b804406405408c1fe032001", "mail-open": "01006c1831451291111011ff000", "user-plus": "07008808a0770020f8104104000", "crown": "0001111291ab1451011011ff000", "ghost": "07c0821291291011011011550aa", "tablet": "0fe0820820820820820820920fe", "mouse": "07c0920920fe08208208208207c", "usb": "07c05407c0fe0820820820820fe", "router": "0820820820821ff1011511ff082", "database": "0fe1011ff1011011ff1011010fe", "battery-low": "0001fe1031431431431031fe000", "remote": "07c04405404405404405404407c", "cctv": "0001f810e10e1f80400c0180000", "vacuum": "07c08213912913910117d08207c", "fridge": "0fe0820a20fe0a20a20820fe044", "washer": "1ff1651ff1391451551451391ff", "aircon": "0001ff10117d1ff000092124000", "fan": "07c0a212d11116908a07c01007c", "lamp": "07c0440821011ff01001001007c", "door": "0fe08208208208a0820820821ff", "sofa": "0000fe0821c714517d1011ff082", "taxi": "03807c0821011ff1451ff082000", "truck": "0001f810810e1091091ff0c60c6", "ship": "01007c0541ff1010820fe0001b6", "rocket": "0100280440540440c61451d7028", "steering": "07c0821011391ef13911109207c", "fuel": "0f808a0890f908d08b0880881fc", "parking": "1ff1011791451791411411011ff", "traffic": "07c07c07c04405404407c010010", "road": "028028054044054082092101111", "bridge": "0000440ee1551ff044044044000", "map": "0001c71391291291291c7038000", "route": "0c01200c004007c004006009006", "navigate": "00300f03d0f21e2014014018010", "ticket": "0001ff1210820a20821211ff000", "luggage": "0380280fe0aa0aa0aa0aa0fe044", "tent": "0100280280540540aa0aa1ff000", "anchor": "03802803807c01011119309207c", "school": "0180100380441d71011551551ff", "bank": "01007c1ff0aa0aa0aa0aa0001ff", "factory": "0c00c00c90db1ff1011551011ff", "castle": "1551ff0820820920aa0aa0aa1ff", "apple": "00c0100ee101101101082044038", "egg": "03804408208210110110108207c", "bread": "0060090150290520a41481100e0", "cheese": "00001c0621811ff1611651011ff", "pizza": "1ff1010b20b2044054028028010", "burger": "07c0aa1011ff0001ff1010fe000", "noodle": "00500a0140001ff101082044038", "cake": "0100100000fe0aa0fe0821ff000", "icecream": "0380440820820fe054028028010", "candy": "00018317d0c60920c617d183000", "water": "0060080fe0920fe08204404407c", "bottle": "0380380280440820ba0ba0820fe", "beer": "0b40fc0870ad0ad0ad0af0840fc", "wine": "0fe0820fe0fe07c01001001007c", "pulse": "0000200200501d7014008008000", "medical": "07c0441c71011011011c704407c", "hospital": "0fe0920ba0920820ba0aa0aa1ff", "tooth": "0c61391011010820920aa0aa044", "scale": "1ff17d1551391011011011011ff", "sleep": "00f00200400f1c00400801c0000", "run": "00c00c0780b00380240c4102000", "shoe": "0001801601181061011ff0fe000", "bike": "0000c604407c0d61291290c6000", "swim": "00007000b0130700001b6049000", "soccer": "07c08211113917d13910108207c", "basketball": "07c0921931551ff15519309207c", "target": "07c08213914515514513908207c", "medal": "1450aa0540380440920ba044038", "wallet": "0fc1021fe10210f10d10f1021fe", "coin": "07c08210115517d12910108207c", "receipt": "0fe0820ba0820ba0820820d60aa", "calculator": "0fe0ba0ba0820aa0820aa0820fe", "box": "1ff1111111ff1011011611011ff", "basket": "0280440821ff1010aa0aa08207c", "shirt": "0440ba1011011830820820820fe", "glasses": "0001011011831ef1391290c6000", "diamond": "07c0aa1ff0aa092054038010000", "bath": "0c01201001001ff1011010fe082", "broom": "0020040080100700f80ac1581b0", "pot": "0440ee06c0100fe08204404407c", "candle": "01002803801007c0440440440fe", "balloon": "078084084084048030020010020", "baby": "01007c08212910111108207c000", "puzzle": "0600601fc1071071041041fc000", "dice": "1ff1011451011111011451011ff", "scissors": "1010820440280100ee1291290c6", "hammer": "07e0fe0fe07c010010010010010", "wrench": "0821831830fe07c038038038038", "move": "0100380100921ff092010038010", "rotate": "03a04608e080082082044038000", "crop": "0400401fe04204204207f002002", "swap": "0400801ff0000001ff002004000", "sort": "0440e415404404404405504e044", "clipboard": "0380c60ba0820ba0820ba0820fe", "wand": "0050821c5088010022047082100", "eraser": "00c0120210620941080900601ff", "tap": "0400a00a00bc0aa18210208207c", "check-circle": "07c08210310514913110108207c", "login": "01f0010210111f901102100101f", "logout": "1f010010410213f1021041001f0", "power": "01005409211110110108207c000", "up-right": "00007e00200600a012022040080", "return": "0010010010410811ff080040000", "drag": "00006c06c00006c06c00006c06c", "file-text": "0fc0860820ba0820ba0820820fe", "folder-plus": "1e013f1011111391111011ff000", "archive": "1ff1011ff0820ba0820820fe000", "paperclip": "01c02205205205205204c040038", "layers": "01006c18306c1110c6038000000", "table": "1ff1211ff1211211ff1211211ff", "pie": "07409611711011f10110108207c", "trend": "00000f0030450a81100001ff000", "trend-down": "0001100a804500300f0001ff000", "branch": "0c60c60440480700400c00c0000", "server": "1ff1411011ff0001ff1411011ff", "briefcase": "0380281ff1011111ef1011011ff", "cap": "01007c1ff07c045045039000000", "password": "0001ff1011551011ff000000000", "fingerprint": "07c082139145155055154052090", "face-id": "183101044044010000145139183", "dislike": "1fe1421411411411e7024014018", "redo": "00400207f08210410010008007c", "zoom-in": "070088124174124088074002001", "zoom-out": "070088104174104088074002001"};

// 속이 찬 그림. 작게 쓸 때 점을 붙여 회색으로 뭉개지지 않게 합니다
var SOLID = ['play', 'pause', 'stop', 'next', 'prev', 'rewind', 'fast-forward', 'heart', 'star'];

var hangul = null; // 7×11 한글 비트맵 11,172자(한 글자 10바이트). jeom-hangul.js 를 넣으면 채워집니다.
function b64(s) {
  if (typeof atob === 'function') { var b = atob(s), a = new Uint8Array(b.length); for (var i = 0; i < b.length; i++) a[i] = b.charCodeAt(i); return a; }
  return new Uint8Array(Buffer.from(s, 'base64'));
}

/** 글자열을 점 좌표로 바꿉니다. → { dots:[[x, y, 글자번호]], w, h } */
function layout(text) {
  var chars = Array.from(String(text == null ? '' : text)), dots = [], x = 0;
  var tall = hangul && chars.some(isHangul), dy = tall ? 2 : 0;
  chars.forEach(function (ch, i) {
    if (hangul && isHangul(ch)) {
      var base = (ch.charCodeAt(0) - 0xAC00) * 10;
      for (var b = 0; b < 77; b++) if (hangul[base + (b >> 3)] >> (7 - (b & 7)) & 1) dots.push([x + b % 7, b / 7 | 0, i]);
      x += 8; return;
    }
    var up = ch.toUpperCase(), g = NARROW[ch] || [5, FONT[up] || FONT['?']];
    for (var r = 0; r < 7; r++) {
      var v = parseInt(g[1][r], 32);
      for (var c = 0; c < g[0]; c++) if (v >> (g[0] - 1 - c) & 1) dots.push([x + c, r + dy, i]);
    }
    x += g[0] + 1;
  });
  return { dots: dots, w: Math.max(0, x - 1), h: tall ? 11 : 7 };
}
function isHangul(ch) { var c = ch.charCodeAt(0); return c >= 0xAC00 && c <= 0xD7A3; }

function icon(name) {
  var s = ICONS[name], dots = [];
  if (s) for (var r = 0; r < 9; r++) { var v = parseInt(s.substr(r * 3, 3), 16); for (var c = 0; c < 9; c++) if (v >> (8 - c) & 1) dots.push([c, r]); }
  return { dots: dots, w: 9, h: 9 };
}
function n(v) { return +v.toFixed(2); }
/** 점 목록 → SVG path. 길이 0에 가까운 선 + 둥근 끝 = 점 */
function path(dots, p) {
  var s = '';
  for (var i = 0; i < dots.length; i++) s += 'M' + n((dots[i][0] + .5) * p) + ' ' + n((dots[i][1] + .5) * p) + 'h.01';
  return s;
}
function gridDots(w, h) { var o = []; for (var y = 0; y < h; y++) for (var x = 0; x < w; x++) o.push([x, y]); return o; }
/** 켜진 점을 뺀 나머지 격자 */
function rest(w, h, used) {
  var s = {}; used.forEach(function (d) { s[d[0] + ',' + d[1]] = 1; });
  return gridDots(w, h).filter(function (d) { return !s[d[0] + ',' + d[1]]; });
}

/* 그래프 모양: 모두 { w, h, off, ctl, dim, on, sky } 를 돌려줍니다.
   off = 빈 자리(배경), ctl = 꺼진 조작 요소(배경과 3:1 이상) */
function bars(values, o) {
  var rows = o.rows, bw = o.bar, gap = o.gap, max = o.max || Math.max.apply(null, values.concat(1)), on = [], sky = [];
  var w = values.length * (bw + gap) - gap, off = [];
  values.forEach(function (v, i) {
    var h = Math.max(0, Math.min(rows, Math.round(v / max * rows)));
    if (v > 0 && h === 0) h = 1;
    for (var y = 0; y < rows; y++) for (var c = 0; c < bw; c++) {
      var d = [i * (bw + gap) + c, rows - 1 - y];
      (y < h ? (i === o.mark ? sky : on) : off).push(d);
    }
  });
  return { w: w, h: rows, off: off, dim: [], on: on, sky: sky };
}
function meter(value, max, cols, rows) {
  var fill = Math.max(0, Math.min(cols, Math.round(value / max * cols))), r = { w: cols, h: rows, off: [], dim: [], on: [], sky: [] };
  gridDots(cols, rows).forEach(function (d) { (d[0] < fill - 1 ? r.on : d[0] === fill - 1 ? r.sky : r.off).push(d); });
  return r;
}
function line(values, rows, min, max) {
  var lo = min == null ? Math.min.apply(null, values) : min, hi = max == null ? Math.max.apply(null, values) : max, on = [], dim = [], sky = [], prev = null;
  values.forEach(function (v, x) {
    var y = Math.round((1 - (v - lo) / ((hi - lo) || 1)) * (rows - 1)); y = Math.max(0, Math.min(rows - 1, y));
    if (prev !== null) for (var k = Math.min(prev, y) + 1; k < Math.max(prev, y); k++) dim.push([x, k]);
    (x === values.length - 1 ? sky : on).push([x, y]); prev = y;
  });
  return { w: values.length, h: rows, off: rest(values.length, rows, on.concat(dim, sky)), dim: dim, on: on, sky: sky };
}
function ring(value, max, count, radius) { // 좌표는 간격 1 기준
  var fill = Math.round(Math.max(0, Math.min(1, value / max)) * count), r = { w: radius * 2 + 1, h: radius * 2 + 1, off: [], dim: [], on: [], sky: [] };
  for (var i = 0; i < count; i++) {
    var a = i / count * Math.PI * 2 - Math.PI / 2, d = [radius + Math.cos(a) * radius, radius + Math.sin(a) * radius];
    (i < fill - 1 ? r.on : i === fill - 1 ? r.sky : r.off).push(d);
  }
  return r;
}
function heat(levels, cols, mark) {
  var r = { w: cols, h: Math.ceil(levels.length / cols), off: [], dim: [], on: [], sky: [] };
  levels.forEach(function (v, i) { var d = [i % cols, i / cols | 0]; if (v < 0) return; (i === mark ? r.sky : v >= 2 ? r.on : v >= 1 ? r.dim : r.off).push(d); });
  return r;
}
function knob(on, at) { // 스위치 9×5. at = 손잡이 위치 0~4 (움직이는 중간 모습)
  var x0 = at == null ? (on ? 4 : 0) : at, k = [], r = { w: 9, h: 5, off: [], ctl: [], dim: [], on: [], sky: [] };
  gridDots(5, 5).forEach(function (d) { if ((d[0] % 4) || (d[1] % 4)) k.push([d[0] + x0, d[1]]); });
  r[on ? 'sky' : 'on'] = k; r[on ? 'dim' : 'ctl'] = rest(9, 5, k.concat([[0, 0], [0, 4], [8, 0], [8, 4]])); return r;
}
/** 체크 7×7: 테두리 + ✓. round = 라디오(가운데 점), state 'mixed' = 일부 선택(가로줄) */
function check(state, round) {
  var r = { w: 7, h: 7, off: [], ctl: [], dim: [], on: [], sky: [] }, edge = state ? r.sky : r.ctl;
  gridDots(7, 7).forEach(function (d) {
    var a = Math.min(d[0], 6 - d[0]), b = Math.min(d[1], 6 - d[1]);
    if (round ? (a === 1 && b === 1) || (a === 0 && b > 1) || (b === 0 && a > 1) : a === 0 || b === 0) edge.push(d);
  });
  if (state && round) gridDots(3, 3).forEach(function (d) { r.on.push([d[0] + 2, d[1] + 2]); });
  else if (state === 'mixed') r.on.push([2, 3], [3, 3], [4, 3]);
  else if (state) r.on.push([1, 3], [2, 4], [3, 3], [4, 2], [5, 1]);
  return r;
}
/** 범위: a~b 칸 사이가 켜짐 */
function range(a, b, cols) {
  var r = { w: cols, h: 5, off: [], ctl: [], dim: [], on: [], sky: [] };
  for (var x = 0; x < cols; x++) { if (x === a || x === b) for (var y = 0; y < 5; y++) r.sky.push([x, y]); else (x > a && x < b ? r.on : r.ctl).push([x, 2]); }
  return r;
}

/** 계기판: 아래가 열린 240° 호. 안쪽 줄은 흐린 눈금 */
function gauge(value, max, count, radius) {
  var fill = Math.round(Math.max(0, Math.min(1, value / max)) * count), r = { w: radius * 2 + 1, h: Math.ceil(radius * 1.5) + 1, off: [], dim: [], on: [], sky: [] };
  for (var i = 0; i < count; i++) {
    var a = (150 + 240 * i / Math.max(1, count - 1)) * Math.PI / 180, c = Math.cos(a), q = Math.sin(a);
    (i < fill - 1 ? r.on : i === fill - 1 ? r.sky : r.off).push([radius + c * radius, radius + q * radius]);
    if (i % 5 === 0) r.dim.push([radius + c * (radius - 1.6), radius + q * (radius - 1.6)]);
  }
  return r;
}
/** 이름으로 만드는 좌우 대칭 7×7 얼굴 */
function avatar(name, accent) {
  var h = 2166136261, s = String(name), r = { w: 7, h: 7, off: [], dim: [], on: [], sky: [] };
  for (var i = 0; i < s.length; i++) { h ^= s.charCodeAt(i); h = Math.imul(h, 16777619); }
  for (var y = 0; y < 7; y++) for (var x = 0; x < 4; x++) {
    h ^= h << 13; h ^= h >>> 17; h ^= h << 5;
    var to = (h >>> 0) % 100 < 52 ? (accent ? r.sky : r.on) : r.off;
    to.push([x, y]); if (x < 3) to.push([6 - x, y]);
  }
  return r;
}
/** 가운데에서 위아래로 퍼지는 소리 파형. played 앞까지 밝게 */
function wave(values, rows, played) {
  var mid = (rows - 1) / 2, r = { w: values.length, h: rows, off: [], dim: [], on: [], sky: [] };
  values.forEach(function (v, x) {
    var k = Math.max(0, Math.round(v * mid));
    for (var y = 0; y < rows; y++) (Math.abs(y - mid) <= k ? (x === played ? r.sky : x < played ? r.on : r.dim) : r.off).push([x, y]);
  });
  return r;
}
/** 별점처럼 아이콘을 여러 개 늘어놓기 */
function rating(name, value, max) {
  var r = { w: max * 11 - 2, h: 9, off: [], ctl: [], dim: [], on: [], sky: [] };
  for (var i = 0; i < max; i++) icon(name).dots.forEach(function (d) { (i < value ? r.on : r.ctl).push([d[0] + i * 11, d[1]]); });
  return r;
}
/** 비밀번호 자리: 3×3 덩어리. 방금 넣은 자리가 하늘색 */
function pin(count, length) {
  var r = { w: length * 5 - 2, h: 3, off: [], ctl: [], dim: [], on: [], sky: [] };
  for (var i = 0; i < length; i++) gridDots(3, 3).forEach(function (d) { (i < count - 1 ? r.on : i === count - 1 ? r.sky : r.ctl).push([d[0] + i * 5, d[1]]); });
  return r;
}
/** 전광판: cols 폭의 창으로 글자가 왼쪽으로 흐릅니다 */
function marquee(text, cols, shift) {
  var t = layout(text), loop = t.w + cols, r = { w: cols, h: t.h, off: [], dim: [], on: [], sky: [] };
  t.dots.forEach(function (d) { var x = ((d[0] - shift) % loop + loop) % loop; if (x < cols) r.on.push([x, d[1]]); });
  r.off = rest(cols, t.h, r.on); return r;
}

/*<3.0 shapes>*/
/* ───────── 3.0 모양 계산: Android의 DotShapes.kt와 같은 결과를 냅니다 ───────── */
var shapes = (function () {
  var TAU = Math.PI * 2, OFF = 'off', CTL = 'ctl', DIM = 'dim', ON = 'on', SKY = 'sky', round = Math.round, MAX = Math.max, MIN = Math.min, ABS = Math.abs;
  function mod(a, b) { return (a % b + b) % b; }
  function clamp(v, a, b) { return MIN(b, MAX(a, v)); }
  function blank(w, h) { return { w: w, h: h, off: [], ctl: [], dim: [], on: [], sky: [] }; }
  function sum(a) { return a.reduce(function (x, y) { return x + y; }, 0); }
  /** 겹쳐 칠하는 종이. 나중에 칠한 것이 위에 옵니다 */
  function Grid(w, h, base) { this.w = w; this.h = h; this.c = new Array(w * h).fill(base || null); }
  Grid.prototype = {
    set: function (x, y, l) { if (x >= 0 && x < this.w && y >= 0 && y < this.h) this.c[y * this.w + x] = l; },
    line: function (x0, y0, x1, y1, l) { var n = MAX(ABS(x1 - x0), ABS(y1 - y0)); for (var i = 0; i <= n; i++) { var t = n ? i / n : 0; this.set(round(x0 + (x1 - x0) * t), round(y0 + (y1 - y0) * t), l); } },
    disc: function (cx, cy, r, l) { for (var y = 0; y < this.h; y++) for (var x = 0; x < this.w; x++) if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r) this.set(x, y, l); },
    shape: function () { var s = blank(this.w, this.h), w = this.w; this.c.forEach(function (l, i) { if (l) s[l].push([i % w, i / w | 0]); }); return s; }
  };
  /** 12시에서 시계 방향으로 잰 각도(0~1)의 점 */
  function polar(out, cx, cy, turn, r) { out.push([cx + Math.sin(turn * TAU) * r, cy - Math.cos(turn * TAU) * r]); }
  function center(s, text, cx, cy) { var t = layout(text), l = round(cx - (t.w - 1) / 2), p = round(cy - (t.h - 1) / 2); t.dots.forEach(function (d) { s.on.push([d[0] + l, d[1] + p]); }); return s; }
  /** 큰 값부터 흰색, 회색, 흐린 하늘색, 꺼진 색. 고른 것은 하늘색 */
  function ranked(values, picked) {
    var order = values.map(function (v, i) { return i; }).sort(function (a, b) { return values[b] - values[a] || a - b; });
    return values.map(function (v, i) { return i === picked ? SKY : [ON, CTL, DIM][order.indexOf(i)] || OFF; });
  }
  var WINDS = ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'], SPIRAL = [12, 13, 18, 17, 16, 11, 6, 7, 8, 9, 14, 19, 24, 23, 22, 21, 20, 15, 10, 5, 0, 1, 2, 3, 4];
  function beat(t) {
    return t < .12 ? 0 : t < .24 ? .16 * Math.sin((t - .12) / .12 * TAU / 2) : t < .32 ? 0 : t < .36 ? -.18 : t < .42 ? 1 : t < .48 ? -.42 : t < .58 ? 0 : t < .78 ? .3 * Math.sin((t - .58) / .2 * TAU / 2) : 0;
  }
  function mirror(values, rows, layer) {
    var g = new Grid(values.length * 2 - 1, rows), m = rows - 1 >> 1;
    values.forEach(function (v, i) { var r = round(clamp(v, 0, 1) * m); for (var k = -r; k <= r; k++) g.set(i * 2, m + k, layer(i)); }); return g.shape();
  }
  function tall(items) { return items.length ? MAX.apply(null, items.map(function (t) { return layout(t).h; })) : 7; }

  var S = {
    Grid: Grid,
    /** 흐르는 그래프. null이나 NaN은 빈칸 */
    live: function (values, rows, low, high) {
      var g = new Grid(values.length, rows, OFF), span = high > low ? high - low : 1, prev = -1;
      values.forEach(function (v, x) {
        if (v == null || isNaN(v)) { prev = -1; return; }
        var y = clamp(round((1 - (v - low) / span) * (rows - 1)), 0, rows - 1), k;
        for (k = y + 1; k < rows; k++) g.set(x, k, DIM);
        if (prev >= 0) for (k = MIN(prev, y); k <= MAX(prev, y); k++) g.set(x, k, ON);
        g.set(x, y, x === values.length - 1 ? SKY : ON); prev = y;
      }); return g.shape();
    },
    /** 방사형. 값은 0~1, 세 개 이상 */
    radar: function (values, size, mark) {
      var g = new Grid(size, size), n = values.length, c = (size - 1) / 2; if (n < 3) return g.shape();
      function px(i, r) { return c + Math.sin(TAU * i / n) * c * r; } function py(i, r) { return c - Math.cos(TAU * i / n) * c * r; }
      function val(i) { return clamp(values[i], .04, 1); } function one() { return 1; }
      function inside(x, y, rad) {
        for (var i = 0; i < n; i++) {
          var j = (i + 1) % n, ax = px(i, rad(i)) - c, ay = py(i, rad(i)) - c, bx = px(j, rad(j)) - c, by = py(j, rad(j)) - c, d = ax * by - ay * bx;
          if (ABS(d) < .0001) continue; var u = ((x - c) * by - (y - c) * bx) / d, v = (ax * (y - c) - ay * (x - c)) / d; if (u >= -.001 && v >= -.001 && u + v <= 1.02) return true;
        } return false;
      }
      for (var y = 0; y < size; y++) for (var x = 0; x < size; x++) if (inside(x, y, val)) g.set(x, y, DIM); else if (inside(x, y, one)) g.set(x, y, OFF);
      for (var i = 0; i < n; i++) { var j = (i + 1) % n; g.line(round(px(i, val(i))), round(py(i, val(i))), round(px(j, val(j))), round(py(j, val(j))), ON); }
      if (mark >= 0 && mark < n) { var mx = round(px(mark, val(mark))), my = round(py(mark, val(mark))); [[0, 0], [-1, 0], [1, 0], [0, -1], [0, 1]].forEach(function (d) { g.set(mx + d[0], my + d[1], SKY); }); }
      return g.shape();
    },
    speed: function (value, max, radius) {
      var s = blank(radius * 2 + 1, round(radius * 1.62) + 1), c = radius, fill = round(clamp(value / max, 0, 1) * 45);
      for (var i = 0; i < 45; i++) {
        var turn = -1 / 3 + 2 / 3 * i / 44, out = i < fill - 1 ? s.on : i === fill - 1 ? s.sky : s.off;
        polar(out, c, c, turn, c); polar(out, c, c, turn, c - 1.3); if (i % 11 === 0) polar(s.ctl, c, c, turn, c - 3.4);
      } return center(s, String(round(value)), c, c + 1);
    },
    wind: function (h) { return WINDS[mod(round(h / 45), 8)]; },
    compass: function (heading, radius) {
      var s = blank(radius * 2 + 1, radius * 2 + 4), c = radius, cy = c + 3; s.on.push([c - 1, 0], [c, 0], [c + 1, 0], [c, 1]);
      for (var i = 0; i < 48; i++) { var turn = i / 48 - heading / 360, out = !i ? s.sky : i % 12 === 0 ? s.on : i % 6 === 0 ? s.ctl : s.off; polar(out, c, cy, turn, c); if (i % 12 === 0) { polar(out, c, cy, turn, c - 1.3); polar(out, c, cy, turn, c - 2.6); } }
      [-1, 1].forEach(function (d) { polar(s.sky, c, cy, d / 48 - heading / 360, c); }); return center(s, S.wind(heading), c, cy);
    },
    pulse: function (head, cols, rows, beatCols) {
      var g = new Grid(cols, rows, OFF), at = mod(head, cols);
      function y(k) { return clamp(round((.68 - beat(mod(k, beatCols) / beatCols) * .62) * (rows - 1)), 0, rows - 1); }
      for (var x = 0; x < cols; x++) {
        if (x > at && x <= at + 3) continue;
        var lap = x <= at ? head - at : head - at - cols, now = y(lap + x), b = y(lap + x - 1), from = b < now ? b + 1 : b > now ? b - 1 : now;
        for (var k = MIN(from, now); k <= MAX(from, now); k++) g.set(x, k, x <= at ? ON : DIM);
      } g.set(at, y(head), SKY); return g.shape();
    },
    year: function (levels, first, mark) {
      var s = blank((levels.length + first + 6) / 7 | 0, 7);
      levels.forEach(function (v, i) { var k = i + first; s[i === mark ? SKY : v >= 3 ? ON : v === 2 ? CTL : v === 1 ? DIM : OFF].push([k / 7 | 0, k % 7]); }); return s;
    },
    donut: function (values, picked, radius) {
      var s = blank(radius * 2 + 1, radius * 2 + 1), total = sum(values), count = round(radius * 4.6), start = 0; if (total <= 0) return s;
      var ly = ranked(values, picked); values.forEach(function (v, i) {
        var from = round(start / total * count); start += v; var to = round(start / total * count);
        for (var k = from; k < (to - from > 1 && values.length > 1 ? to - 1 : to); k++) for (var r = 0; r < 3; r++) polar(s[ly[i]], radius, radius, (k + .5) / count, radius - r * 1.25);
      }); return s;
    },
    battery: function (f, frame) {
      var g = new Grid(26, 11), x, y; frame = frame == null ? -1 : frame;
      for (x = 0; x < 24; x++) for (y = 0; y < 11; y++) if ((x === 0 || x === 23) !== (y === 0 || y === 10)) g.set(x, y, CTL);
      for (y = 4; y <= 6; y++) g.set(25, y, CTL);
      var lit = f > 0 ? MAX(1, round(clamp(f, 0, 1) * 20)) : 0;
      for (x = 0; x < 20; x++) for (y = 2; y <= 8; y++) g.set(x + 2, y, x < lit - 1 ? ON : x === lit - 1 ? SKY : frame >= 0 && x >= lit && x < lit + frame ? DIM : OFF);
      return g.shape();
    },
    level: function (x, y, radius) {
      var g = new Grid(radius * 2 + 1, radius * 2 + 1), c = radius; g.disc(c, c, c + .3, OFF);
      for (var i = 0; i < 16; i++) g.set(round(c + Math.sin(TAU * i / 16) * 4), round(c - Math.cos(TAU * i / 16) * 4), CTL);
      var l = Math.hypot(x, y), k = (l > 1 ? 1 / l : 1) * (c - 2.3); g.disc(round(c + x * k), round(c + y * k), 2.3, l < .06 ? SKY : ON); return g.shape();
    },
    /** phase 0 그믐, .25 상현, .5 보름, .75 하현. 밝은 배경에서는 그늘을 진하게 그립니다 */
    moon: function (phase, radius, onDark) {
      var n = radius * 2 + 1, s = blank(n, n), c = radius, k = Math.cos(phase * TAU), R = (c + .35) * (c + .35); if (onDark == null) onDark = true;
      for (var y = 0; y < n; y++) for (var x = 0; x < n; x++) { var dx = x - c, dy = y - c; if (dx * dx + dy * dy > R) continue; var h = Math.sqrt(MAX(0, R - dy * dy)), lit = phase < .5 ? dx > k * h : dx < -k * h; (lit === onDark ? s.on : s.off).push([x, y]); }
      return s;
    },
    clock: function (h, m, sec, radius) {
      var s = blank(radius * 2 + 1, radius * 2 + 1), c = radius;
      for (var i = 0; i < 60; i++) polar(i === sec ? s.sky : i % 5 === 0 ? s.ctl : s.off, c, c, i / 60, c);
      function hand(turn, len) { for (var i = 0; i <= round(len); i++) polar(s.on, c, c, turn, i); }
      hand((h % 12 + m / 60) / 12, c * .5); hand(m / 60, c * .78); return s;
    },
    stack: function (values, picked, cols, rows) {
      var g = new Grid(cols, rows), total = sum(values), start = 0; if (total <= 0) return g.shape();
      var ly = ranked(values, picked); values.forEach(function (v, i) {
        var from = round(start / total * cols); start += v; var to = round(start / total * cols);
        for (var x = from; x < (to - from > 1 && i < values.length - 1 ? to - 1 : to); x++) for (var y = 0; y < rows; y++) g.set(x, y, ly[i]);
      }); return g.shape();
    },
    delta: function (values, half, mark) {
      var g = new Grid(MAX(0, values.length * 3 - 1), half * 2 + 1), top = MAX.apply(null, values.map(ABS).concat(.0001)); for (var x = 0; x < g.w; x++) g.set(x, half, CTL);
      values.forEach(function (v, i) {
        var r = round(ABS(v) / top * half), up = v >= 0; if (v !== 0 && !r) r = 1;
        for (var k = 1; k <= half; k++) for (var c = 0; c < 2; c++) { g.set(i * 3 + c, up ? half - k : half + k, k > r ? OFF : i === mark ? SKY : up ? ON : DIM); g.set(i * 3 + c, up ? half + k : half - k, OFF); }
      }); return g.shape();
    },
    sleep: function (stages) {
      var g = new Grid(stages.length, 15);
      for (var r = 0; r < 4; r++) for (var y = 0; y < 3; y++) for (var x = 0; x < stages.length; x++) g.set(x, r * 4 + y, OFF);
      stages.forEach(function (v, x) {
        var at = clamp(v, 0, 3), b = clamp(stages[MAX(0, x - 1)], 0, 3), y; if (b !== at) for (y = MIN(b, at) * 4 + 1; y <= MAX(b, at) * 4 + 1; y++) g.set(x, y, DIM);
        for (y = 0; y < 3; y++) g.set(x, at * 4 + y, at === 3 ? SKY : ON);
      }); return g.shape();
    },
    spans: function (lows, highs, cols, mark) {
      var n = MIN(lows.length, highs.length), g = new Grid(cols, MAX(0, n * 5 - 3)); if (!n) return g.shape();
      var low = MIN.apply(null, lows), span = MAX(.0001, MAX.apply(null, highs) - low);
      for (var i = 0; i < n; i++) { var a = round((lows[i] - low) / span * (cols - 1)), b = round((highs[i] - low) / span * (cols - 1)); for (var x = 0; x < cols; x++) for (var y = 0; y < 2; y++) g.set(x, i * 5 + y, x < a || x > b ? OFF : i === mark ? SKY : ON); }
      return g.shape();
    },
    playing: function (f) { var g = new Grid(7, 7); for (var i = 0; i < 4; i++) { var h = 2 + round((Math.sin(f * (.55 + i * .17) + i * 1.9) + 1) * 2.5); for (var y = 0; y < h; y++) g.set(i * 2, 6 - y, ON); } return g.shape(); },
    /** 표정. mood 0 차분, 1 기쁨, 2 놀람, 3 슬픔, 4 졸림, 5 생각, 6 좋아함 */
    face: function (mood, blink, step) {
      var g = new Grid(23, 13), EYES = [5, 15];
      function eye(dx, y, h) { EYES.forEach(function (l) { for (var x = 0; x < 3; x++) for (var k = 0; k < h; k++) if (!(h > 2 && x !== 1 && (k === 0 || k === h - 1))) g.set(l + dx + x, y + k, ON); }); }
      function put(a, l) { for (var k = 0; k < a.length; k += 2) g.set(a[k], a[k + 1], l || ON); }
      if (mood === 1) { EYES.forEach(function (l) { put([l - 1, 4, l, 3, l + 1, 2, l + 2, 3, l + 3, 4]); }); put([8, 8, 9, 9, 10, 10, 11, 10, 12, 10, 13, 9, 14, 8]); put([2, 7, 3, 7, 19, 7, 20, 7], SKY); }
      else if (mood === 2) { eye(0, 1, 6); put([10, 9, 11, 8, 12, 9, 10, 10, 11, 11, 12, 10]); }
      else if (mood === 3) { if (blink) eye(0, 5, 1); else eye(0, 3, 4); put([8, 11, 9, 10, 10, 9, 11, 9, 12, 9, 13, 10, 14, 11]); g.set(16, 8 + step % 4, SKY); }
      else if (mood === 4) { eye(0, 5, 1); put([10, 10, 11, 10, 12, 10]); var z = (step / 4 | 0) % 3; if (z) put([18, 0, 19, 0, 20, 0, 19, 1, 18, 2, 19, 2, 20, 2], SKY); if (z > 1) put([21, 4, 22, 4], SKY); }
      else if (mood === 5) { if (blink) eye(1, 3, 1); else eye(1, 1, 4); put([12, 10, 13, 10]); for (var i = 0; i < 3; i++) g.set(2 + i * 2, 10, i === (step / 3 | 0) % 3 ? SKY : CTL); }
      else if (mood === 6) { EYES.forEach(function (l) { put([l - 1, 2, l, 2, l + 2, 2, l + 3, 2, l - 1, 3, l, 3, l + 1, 3, l + 2, 3, l + 3, 3, l, 4, l + 1, 4, l + 2, 4, l + 1, 5], SKY); }); put([9, 9, 10, 10, 11, 10, 12, 10, 13, 9]); }
      else { if (blink) eye(0, 4, 1); else eye(0, 2, 5); put([9, 10, 10, 10, 11, 10, 12, 10, 13, 10]); }
      return g.shape();
    },

    dialTurn: function (f) { return -.375 + f * .75; },
    dial: function (f, radius) {
      var s = blank(radius * 2 + 1, round(radius * 1.75) + 1), c = radius, at = round(clamp(f, 0, 1) * 40), b = c - 3;
      for (var i = 0; i < 41; i++) polar(i <= at ? s.on : s.ctl, c, c, S.dialTurn(i / 40), c);
      gridDots(s.w, s.h).forEach(function (d) { if (Math.hypot(d[0] - c, d[1] - c) <= b + .2) s.off.push(d); });
      for (i = 0; i < 3; i++) polar(s.sky, c, c, S.dialTurn(clamp(f, 0, 1)), b - .4 - i * 1.05); return s;
    },
    wheelRow: function (items) { return tall(items) + 4; },
    wheel: function (items, position, cols) {
      var t = tall(items), row = t + 4, g = new Grid(cols, row * 3 - 2);
      items.forEach(function (it, i) { var a = i - position; if (ABS(a) > 2) return; var s = layout(it), y = round(row * (1 + a)) + 1 + (t - s.h >> 1), x = cols - s.w >> 1, l = ABS(a) < .5 ? ON : CTL; s.dots.forEach(function (d) { g.set(d[0] + x, d[1] + y, l); }); });
      [0, cols - 1].forEach(function (x) { for (var y = 0; y < t; y += 2) g.set(x, row + 1 + y, SKY); }); return g.shape();
    },
    slide: function (f, cols, frame, done) {
      var g = new Grid(cols, 11), left = round(clamp(f, 0, 1) * (cols - 11)), x;
      for (var i = 0; i < ((cols - 11) / 5 | 0); i++) { x = 13 + i * 5; if (x < left + 13 || x + 2 >= cols) continue; var l = i % 5 === mod(frame, 5) ? ON : CTL; g.set(x, 3, l); g.set(x + 1, 4, l); g.set(x + 2, 5, l); g.set(x + 1, 6, l); g.set(x, 7, l); }
      for (x = 0; x < left; x++) g.set(x, 5, DIM); g.disc(left + 5, 5, 5.4, done ? SKY : ON);
      icon(done ? 'check' : 'arrow').dots.forEach(function (d) { g.set(left + 1 + d[0], 1 + d[1], null); }); return g.shape();
    },
    pattern: function (path, fx, fy) {
      var g = new Grid(23, 23), last = path[path.length - 1]; function X(i) { return 3 + i % 3 * 8; } function Y(i) { return 3 + (i / 3 | 0) * 8; }
      for (var k = 1; k < path.length; k++) g.line(X(path[k - 1]), Y(path[k - 1]), X(path[k]), Y(path[k]), DIM);
      if (path.length && fx >= 0) g.line(X(last), Y(last), round(fx), round(fy), DIM);
      for (var i = 0; i < 9; i++) { var lit = path.indexOf(i) >= 0; g.disc(X(i), Y(i), lit ? 2.3 : 1, !lit ? CTL : i === last ? SKY : ON); } return g.shape();
    },
    joystick: function (x, y, radius, held) {
      var g = new Grid(radius * 2 + 1, radius * 2 + 1), c = radius; g.disc(c, c, c - 1.6, OFF); var kx = round(c + x * (c - 4)), ky = round(c + y * (c - 4)); g.disc(kx, ky, 4.3, ON); if (held) g.disc(kx, ky, 1, SKY);
      var s = g.shape(); for (var i = 0; i < radius * 5; i++) polar(s.ctl, c, c, i / (radius * 5), c); return s;
    },
    equalizer: function (values, rows, picked) {
      var g = new Grid(MAX(0, values.length * 6 - 3), rows), m = rows - 1 >> 1;
      values.forEach(function (v, i) { var x = i * 6 + 1, y = round((1 - clamp(v, -1, 1)) / 2 * (rows - 1)), k; for (k = 0; k < rows; k++) g.set(x, k, CTL); for (k = MIN(y, m); k <= MAX(y, m); k++) g.set(x, k, ON); for (k = -1; k < 2; k++) g.set(x + k, y, i === picked ? SKY : ON); }); return g.shape();
    },
    hold: function (f, name, radius) {
      var n = radius * 4, s = blank(radius * 2 + 1, radius * 2 + 1), fill = round(clamp(f, 0, 1) * n);
      for (var i = 0; i < n; i++) polar(i < fill - 1 ? s.on : i === fill - 1 ? s.sky : s.ctl, radius, radius, i / n, radius);
      icon(name).dots.forEach(function (d) { s.on.push([d[0] + radius - 4, d[1] + radius - 4]); }); return s;
    },
    editor: function (cells, cols) { var s = blank(cols, cells.length / cols); cells.forEach(function (v, i) { (v ? s.on : s.ctl).push([i % cols, i / cols | 0]); }); return s; },

    countdown: function (f, text, radius) { return center(ring(f, 1, radius * 4, radius), text, radius, radius); },
    voiceIdle: function (cols, rows) { return mirror(new Array(cols).fill(0), rows, function () { return CTL; }); },
    voice: function (values, rows, speaking) { return mirror(values, rows, function () { return speaking ? SKY : ON; }); },
    voiceThinking: function (cols, rows, frame) { var at = mod(frame, cols + 6) - 3, v = []; for (var i = 0; i < cols; i++) v.push(MAX(0, .55 - ABS(i - at) * .18)); return mirror(v, rows, function (i) { return i === at ? SKY : ABS(i - at) <= 3 ? ON : CTL; }); },
    pager: function (count, position) {
      var s = blank(MAX(0, count * 3 - 1) + 2, 1), at = clamp(position, 0, MAX(0, count - 1)), l = round(at * 3), i; for (i = l; i < l + 3; i++) s.sky.push([i, 0]);
      for (i = 0; i < count; i++) { var x = i <= at ? i * 3 : i * 3 + 2; if (x < l || x > l + 2) s.ctl.push([x, 0]); } return s;
    },
    skeleton: function (cols, rows, frame) {
      var s = blank(cols, MAX(1, rows * 3 - 1)), at = mod(frame, cols + s.h + 8) - 4;
      for (var r = 0; r < rows; r++) { var len = rows > 1 && r === rows - 1 ? cols * 3 / 5 | 0 : cols; for (var y = r * 3; y < r * 3 + 2; y++) for (var x = 0; x < len; x++) (ABS(x + y - at) <= 2 ? s.dim : s.off).push([x, y]); } return s;
    },
    pull: function (f) { var s = blank(5, 5), lit = round(clamp(f, 0, 1) * 25); SPIRAL.forEach(function (k, i) { (i < lit ? i ? s.on : s.sky : s.ctl).push([k % 5, k / 5 | 0]); }); return s; },
    /** 화면 전환에서 칸이 켜지는 차례(0~1). 0 흩어짐, 1 쓸어내림, 2 퍼짐 */
    cover: function (style, x, y, cols, rows) {
      var h = Math.imul(x, 374761393) + Math.imul(y, 668265263) | 0; h = Math.imul(h ^ h >>> 13, 1274126177); var z = ((h ^ h >>> 16) & 0xFFFF) / 65535;
      return style === 1 ? (y + z * 6) / (rows + 6) : style === 2 ? (Math.hypot(x - (cols - 1) / 2, y - (rows - 1) / 2) + z * 3) / (Math.hypot(cols, rows) / 2 + 3) : z;
    },
    month: function (days, first, today) { var s = blank(7, (days + first + 6) / 7 | 0); for (var d = 1; d <= days; d++) { var k = d - 1 + first; (d === today ? s.sky : d < today ? s.on : s.off).push([k % 7, k / 7 | 0]); } return s; }
  };
  return S;
})();
/*</3.0 shapes>*/

var Jeom = {
  version: '3.0.0', RATIO: .72, SOLID: SOLID, icons: ICONS, layout: layout, icon: icon, path: path, grid: gridDots, rest: rest,
  bars: bars, meter: meter, line: line, ring: ring, heat: heat, knob: knob, gauge: gauge, avatar: avatar, wave: wave, rating: rating, pin: pin, marquee: marquee, check: check, range: range, shapes: shapes,
  useHangul: function (base64) { hangul = b64(base64); if (Jeom.refresh) Jeom.refresh(); }
};
root.Jeom = Jeom;
if (typeof module !== 'undefined' && module.exports) module.exports = Jeom;
if (typeof HTMLElement === 'undefined') return;

/* ───────── 웹 컴포넌트 ───────── */

var NS = 'http://www.w3.org/2000/svg', LAYERS = ['off', 'ctl', 'dim', 'on', 'sky'], calm = matchMedia('(prefers-reduced-motion: reduce)');

/* 움직임: 기기에서 '동작 줄이기'를 켜면 마지막 모습으로 바로 갑니다 */
function tween(h, ms, fn) {
  cancelAnimationFrame(h._raf);
  if (calm.matches || document.hidden || !h.isConnected) { fn(1); return; }
  var t0 = performance.now();
  (function step(now) { var k = Math.max(0, Math.min(1, (now - t0) / ms)); fn(k); if (k < 1) h._raf = requestAnimationFrame(step); })(t0);
}
/** 값이 바뀌면 지금 모습에서 새 값까지 미끄러집니다. grow 속성이 있으면 처음에 0부터 자랍니다 */
function glide(h, to, paint) {
  var from = h._now, same = h._to && h._to.join() === to.join(); h._to = to;
  if (same) { paint(h._now); return; }
  if (!from && h.hasAttribute('grow')) from = to.map(function () { return 0; });
  if (!from || from.length !== to.length || h.hasAttribute('still')) { cancelAnimationFrame(h._raf); h._now = to; paint(to); return; }
  tween(h, 420, function (k) { var e = 1 - Math.pow(1 - k, 3); h._now = k === 1 ? to : to.map(function (v, i) { return from[i] + (v - from[i]) * e; }); paint(h._now); });
}
/** 소리 신호. jeom-sound.js가 있고 켜져 있을 때만 납니다 */
function cue(name, h) { if (Jeom.sound) Jeom.sound.cue(name, h); }
/** 끝에 닿았을 때 한 번만 알립니다. 값이 바뀌거나 다시 잡으면 풀립니다 */
function edge(h, hit) { if (hit && !h._edge) cue('limit', h); h._edge = hit; }
/** 안내의 아이콘에 맞는 소리. 결과가 분명한 것만 냅니다 */
var NOTE = { check: 'success', 'check-circle': 'success', alert: 'warn' };
function note(o, h) { if (o.sound !== false && (o.sound || NOTE[o.icon])) cue(o.sound || NOTE[o.icon], h); }
function off(h) { return h.hasAttribute('disabled') || !!h._fd; }
function draw(host, shape, p, ratio) {
  var svg = host._svg, W = shape.w * p, H = shape.h * p;
  if (!svg) {
    svg = host._svg = document.createElementNS(NS, 'svg'); svg.setAttribute('aria-hidden', 'true');
    host._p = {}; LAYERS.forEach(function (k) { var e = document.createElementNS(NS, 'path'); e.setAttribute('class', 'jm-dot-' + k); host._p[k] = e; svg.appendChild(e); });
    host.textContent = ''; host.appendChild(svg);
  }
  svg.setAttribute('viewBox', '0 0 ' + n(W) + ' ' + n(H)); svg.setAttribute('width', n(W)); svg.setAttribute('height', n(H));
  LAYERS.forEach(function (k) { host._p[k].setAttribute('d', path(shape[k] || [], p)); host._p[k].setAttribute('stroke-width', n(p * (ratio || Jeom.RATIO))); });
}
// 점의 개수를 정하는 속성. 정수로 맞추고 너무 큰 값은 막습니다. 숫자가 아닌 값은 기본값(목록에서는 0)으로 봅니다
var SIZE = { cols: 512, rows: 512, radius: 128, count: 512, length: 64 };
function define(name, attrs, proto) {
  class E extends HTMLElement {
    static get formAssociated() { return !!proto.form; }
    constructor() { super(); if (proto.form && this.attachInternals) this._in = this.attachInternals(); }
    get form() { return this._in ? this._in.form : null; }
    formDisabledCallback(d) { this._fd = d; if (this._ready) this.render(); }
    formResetCallback() { var s = this, i = s._init || {}; ['value', 'values', 'checked'].forEach(function (a) { if (i[a] == null) s.removeAttribute(a); else s.setAttribute(a, i[a]); }); }
    static get observedAttributes() { return attrs.concat('pitch'); }
    connectedCallback() { live.add(this); if (!this._ready) { this._ready = true; this._init = { value: this.getAttribute('value'), values: this.getAttribute('values'), checked: this.getAttribute('checked') }; if (proto.init) proto.init.call(this); } this.render(); }
    disconnectedCallback() { live.delete(this); if (proto.stop) proto.stop.call(this); }
    attributeChangedCallback() { if (this._ready) this.render(); }
    num(a, d) { var v = parseFloat(this.getAttribute(a)); if (!isFinite(v)) return d; if (a === 'pitch') return v > 0 ? v : d; return SIZE[a] ? Math.max(1, Math.min(SIZE[a], Math.round(v))) : v; }
    list(a) { return (this.getAttribute(a) || '').split(',').filter(function (s) { return s.trim() !== ''; }).map(function (s) { var v = Number(s); return isFinite(v) ? v : 0; }); }
    label(t, role) { if (!this.hasAttribute('aria-hidden')) { this.setAttribute('role', role || 'img'); if (!this.hasAttribute('aria-label') || this._auto) { this._auto = true; this.setAttribute('aria-label', t); } } }
    render() { proto.render.call(this); if (this._in && this._in.setFormValue) this._in.setFormValue(off(this) ? null : proto.form.call(this)); }
  }
  (proto.props || []).forEach(function (k) {
    Object.defineProperty(E.prototype, k, { get: function () { return this.getAttribute(k); }, set: function (v) { v === false || v == null ? this.removeAttribute(k) : this.setAttribute(k, v === true ? '' : Array.isArray(v) ? v.join(',') : v); } });
  });
  if (proto.extend) proto.extend(E.prototype);
  if (!customElements.get(name)) customElements.define(name, E);
}
var live = new Set();
Jeom.refresh = function () { live.forEach(function (e) { e.render(); }); };

// <jm-text value="09:38" pitch="6" grid mark="0-1">  값이 바뀌면 바뀐 글자만 위에서 아래로 넘어갑니다(still로 끔)
define('jm-text', ['value', 'mark', 'grid', 'tone'], { props: ['value', 'mark'], render: function () {
  var s = this, v = s.getAttribute('value') || '', t = layout(v), m = (s.getAttribute('mark') || '').split('-').map(Number), old = s._t;
  var marked = s.hasAttribute('mark') && s.getAttribute('mark') !== '', to = m.length > 1 ? m[1] : m[0], tone = s.getAttribute('tone');
  function paint(dots) {
    var on = [], sky = []; dots.forEach(function (d) { (tone === 'accent' || (marked && d[2] >= m[0] && d[2] <= to) ? sky : on).push(d); });
    draw(s, { w: t.w, h: t.h, on: tone === 'dim' ? [] : on, dim: tone === 'dim' ? on : [], sky: sky, off: s.hasAttribute('grid') ? rest(t.w, t.h, dots) : [] }, s.num('pitch', 4));
  }
  s._t = { v: v, t: t }; if (!s.hasAttribute('aria-live') || !s.hasAttribute('aria-label')) s.label(v);
  if (!old || old.v === v || old.t.h !== t.h || s.hasAttribute('still')) { cancelAnimationFrame(s._raf); paint(t.dots); return; }
  var a = Array.from(old.v), b = Array.from(v), align = old.t.w === t.w && a.length === b.length;
  function kept(d) { return align && a[d[2]] === b[d[2]]; }
  tween(s, 260, function (k) {
    if (k === 1) { paint(t.dots); return; }
    var f = Math.floor(k * (t.h + 1));
    paint(t.dots.filter(function (d) { return kept(d) || d[1] < f; }).concat(old.t.dots.filter(function (d) { return !kept(d) && d[1] > f && d[0] < t.w; })));
  });
} });
// <jm-icon name="heart" pitch="2.5">
define('jm-icon', ['name', 'tone'], { props: ['name'], render: function () {
  var i = icon(this.getAttribute('name')), a = this.getAttribute('tone') === 'accent';
  draw(this, { w: 9, h: 9, on: a ? [] : i.dots, sky: a ? i.dots : [] }, this.num('pitch', 2.5), this.num('pitch', 2.5) < 3 ? (SOLID.indexOf(this.getAttribute('name')) >= 0 ? 1.15 : .92) : 0); // 작은 아이콘은 점을 키워 또렷하게(속이 찬 그림은 더 크게)
  if (this.hasAttribute('aria-label')) this.setAttribute('role', 'img'); else if (this._svg) this._svg.setAttribute('aria-hidden', 'true');
} });
// <jm-bars values="3,5,8" rows="8" bar="1" gap="0" mark="2" max="10">
define('jm-bars', ['values', 'rows', 'bar', 'gap', 'mark', 'max'], { props: ['values', 'mark'], render: function () {
  var s = this, v = s.list('values'), top = s.num('max', 0) || Math.max.apply(null, v.concat(1));
  glide(s, v, function (now) { draw(s, bars(now, { rows: s.num('rows', 8), bar: s.num('bar', 1), gap: s.num('gap', 0), mark: s.num('mark', -1), max: top }), s.num('pitch', 6)); });
  this.label('막대그래프 ' + v.join(', '));
} });
// <jm-line values="…" rows="10">
define('jm-line', ['values', 'rows', 'min', 'max'], { props: ['values'], render: function () {
  var v = this.list('values'); if (!v.length) return; draw(this, line(v, this.num('rows', 8), this.num('min', null), this.num('max', null)), this.num('pitch', 5));
  this.label('선그래프, 마지막 값 ' + v[v.length - 1]);
} });
// <jm-meter value="64" max="100" cols="24" rows="2">
define('jm-meter', ['value', 'max', 'cols', 'rows'], { props: ['value'], render: function () {
  var s = this, v = s.num('value', 0), m = s.num('max', 100); glide(s, [v], function (now) { draw(s, meter(now[0], m, s.num('cols', 24), s.num('rows', 1)), s.num('pitch', 6)); });
  this.label('진행률', 'progressbar'); this.setAttribute('aria-valuemin', 0); this.setAttribute('aria-valuemax', m); this.setAttribute('aria-valuenow', v);
} });
// <jm-ring value="72" max="100" count="40" radius="9">
define('jm-ring', ['value', 'max', 'count', 'radius'], { props: ['value'], render: function () {
  var s = this, v = s.num('value', 0), m = s.num('max', 100); glide(s, [v], function (now) { draw(s, ring(now[0], m, s.num('count', 40), s.num('radius', 8)), s.num('pitch', 6)); });
  this.label('진행률', 'progressbar'); this.setAttribute('aria-valuemin', 0); this.setAttribute('aria-valuemax', m); this.setAttribute('aria-valuenow', v);
} });
// <jm-heat values="0,1,2,-1" cols="7" mark="10">  -1 빈칸 · 0 꺼짐 · 1 흐림 · 2 켜짐
define('jm-heat', ['values', 'cols', 'mark'], { props: ['values', 'mark'], render: function () {
  draw(this, heat(this.list('values'), this.num('cols', 7), this.num('mark', -1)), this.num('pitch', 12)); this.label('도트 달력');
} });
// <jm-switch name="alarm" checked aria-label="알림">  폼에서는 켜졌을 때만 value(기본 on)를 보냅니다
define('jm-switch', ['checked', 'disabled'], { form: function () { return this.checked ? this.getAttribute('value') || 'on' : null; }, init: function () {
  var s = this; function flip() { if (off(s)) return; s.checked = !s.checked; s.dispatchEvent(new Event('input', { bubbles: true })); s.dispatchEvent(new Event('change', { bubbles: true })); }
  s.addEventListener('click', flip); s.addEventListener('keydown', function (e) { if (e.key === ' ' || e.key === 'Enter') { e.preventDefault(); flip(); } });
}, extend: function (p) { Object.defineProperty(p, 'checked', { get: function () { return this.hasAttribute('checked'); }, set: function (v) { this.toggleAttribute('checked', !!v); } }); },
render: function () {
  var s = this, on = s.checked, to = on ? 4 : 0, from = s._at == null ? to : s._at, p = s.num('pitch', 5.5);
  s.setAttribute('role', 'switch'); s.setAttribute('aria-checked', String(on)); s.tabIndex = off(s) ? -1 : 0; s.setAttribute('aria-disabled', String(off(s)));
  if (from === to) { s._at = to; draw(s, knob(on), p); return; }
  tween(s, 150, function (k) { s._at = k === 1 ? to : from + (to - from) * k; draw(s, knob(on, Math.round(s._at)), p); });
} });
// <jm-slider value="40" min="0" max="100" step="1" cols="28">  'input'·'change' 이벤트
define('jm-slider', ['value', 'min', 'max', 'cols', 'disabled'], { props: ['value'], form: function () { return String(this.num('value', 0)); }, init: function () {
  var s = this, drag = false;
  function set(v) { var lo = s.num('min', 0), hi = s.num('max', 100), st = s.num('step', 1), was = s.num('value', 0); if ((was <= lo && v < lo) || (was >= hi && v > hi)) { edge(s, true); return; } edge(s, false); v = Math.min(hi, Math.max(lo, lo + Math.round((v - lo) / st) * st)); v = +v.toFixed(6); if (v !== s.num('value', 0)) { s.value = v; s.dispatchEvent(new Event('input', { bubbles: true })); return true; } }
  function at(e) { var r = s._svg.getBoundingClientRect(), lo = s.num('min', 0); set(lo + (e.clientX - r.left) / r.width * (s.num('max', 100) - lo)); }
  function done() { if (drag) { drag = false; s.dispatchEvent(new Event('change', { bubbles: true })); } }
  s.addEventListener('pointerdown', function (e) { if (off(s)) return; drag = true; s._edge = false; s.setPointerCapture(e.pointerId); at(e); });
  s.addEventListener('pointermove', function (e) { if (drag) at(e); }); s.addEventListener('pointerup', done); s.addEventListener('pointercancel', done);
  s.addEventListener('keydown', function (e) {
    if (off(s)) return; if (!e.repeat) s._edge = false;
    var st = s.num('step', 1), v = s.num('value', 0), k = { ArrowRight: v + st, ArrowUp: v + st, ArrowLeft: v - st, ArrowDown: v - st, PageUp: v + st * 10, PageDown: v - st * 10, Home: s.num('min', 0), End: s.num('max', 100) }[e.key];
    if (k !== undefined) { e.preventDefault(); if (set(k)) s.dispatchEvent(new Event('change', { bubbles: true })); }
  });
}, render: function () {
  var lo = this.num('min', 0), hi = this.num('max', 100), v = this.num('value', 0), c = this.num('cols', 28), i = Math.round((v - lo) / ((hi - lo) || 1) * (c - 1));
  var s = { w: c, h: 5, off: [], ctl: [], dim: [], on: [], sky: [] };
  for (var x = 0; x < c; x++) { if (x === i) for (var y = 0; y < 5; y++) s.sky.push([x, y]); else (x < i ? s.on : s.ctl).push([x, 2]); }
  draw(this, s, this.num('pitch', 8)); this.setAttribute('role', 'slider'); this.tabIndex = off(this) ? -1 : 0;
  this.setAttribute('aria-valuemin', lo); this.setAttribute('aria-valuemax', hi); this.setAttribute('aria-valuenow', v);
} });
// <jm-loader> 5×5 물결
define('jm-loader', [], { stop: function () { clearInterval(this._t); }, render: function () {
  var s = this, f = 0, still = calm;
  function frame() {
    var r = { w: 5, h: 5, off: [], dim: [], on: [], sky: [] };
    gridDots(5, 5).forEach(function (d) { var k = (f - d[0] - d[1] + 18) % 9; (k === 0 ? r.sky : k === 1 ? r.on : k === 2 ? r.dim : r.off).push(d); });
    draw(s, r, s.num('pitch', 5));
  }
  clearInterval(s._t); f = 4; frame(); s.setAttribute('role', 'status'); if (!s.hasAttribute('aria-label')) s.setAttribute('aria-label', '불러오는 중');
  s._t = setInterval(function () { if (still.matches) { if (f !== 4) { f = 4; frame(); } return; } f = (f + 1) % 9; frame(); }, 90);
} });

// <jm-gauge value="62" max="100" count="41" radius="11">
define('jm-gauge', ['value', 'max', 'count', 'radius'], { props: ['value'], render: function () {
  var s = this, v = s.num('value', 0), m = s.num('max', 100); glide(s, [v], function (now) { draw(s, gauge(now[0], m, s.num('count', 41), s.num('radius', 11)), s.num('pitch', 8)); });
  this.label('계기판', 'meter'); this.setAttribute('aria-valuemin', 0); this.setAttribute('aria-valuemax', m); this.setAttribute('aria-valuenow', v);
} });
// <jm-avatar name="민지" accent>
define('jm-avatar', ['name', 'accent'], { props: ['name'], render: function () {
  draw(this, avatar(this.getAttribute('name') || '', this.hasAttribute('accent')), this.num('pitch', 5)); this.label(this.getAttribute('name') || '');
} });
// <jm-wave values="0.2,0.8,…" rows="9" played="12">
define('jm-wave', ['values', 'rows', 'played'], { props: ['values', 'played'], render: function () {
  draw(this, wave(this.list('values'), this.num('rows', 9), this.num('played', -1)), this.num('pitch', 5)); this.label('소리 파형');
} });
// <jm-pin value="2" length="4">  입력한 자릿수만 보여 줍니다
define('jm-pin', ['value', 'length'], { props: ['value'], render: function () {
  var v = this.num('value', 0), l = this.num('length', 4); draw(this, pin(v, l), this.num('pitch', 6)); this.label(l + '자리 중 ' + v + '자리 입력');
} });
// <jm-rating value="4" max="5" icon="star" aria-label="별점">  'change' 이벤트
define('jm-rating', ['value', 'max', 'icon', 'readonly', 'disabled'], { props: ['value'], form: function () { return String(this.num('value', 0)); }, init: function () {
  var s = this; function set(v) { v = Math.max(0, Math.min(s.num('max', 5), v)); if (off(s) || s.hasAttribute('readonly') || v === s.num('value', 0)) return; s.value = v; s.dispatchEvent(new Event('change', { bubbles: true })); }
  s.addEventListener('click', function (e) { var b = s._svg.getBoundingClientRect(); set(Math.ceil((e.clientX - b.left) / b.width * s.num('max', 5))); });
  s.addEventListener('keydown', function (e) { var d = { ArrowRight: 1, ArrowUp: 1, ArrowLeft: -1, ArrowDown: -1 }[e.key]; if (d) { e.preventDefault(); set(s.num('value', 0) + d); } });
}, render: function () {
  var v = this.num('value', 0), m = this.num('max', 5); draw(this, rating(this.getAttribute('icon') || 'star', v, m), this.num('pitch', 3));
  if (this.hasAttribute('readonly')) { this.label(m + '점 중 ' + v + '점'); return; }
  this.setAttribute('role', 'slider'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-valuemin', 0); this.setAttribute('aria-valuemax', m); this.setAttribute('aria-valuenow', v);
} });
// <jm-marquee value="다음 역은 서울역" cols="60">  누르면 멈추고 다시 누르면 흐릅니다
define('jm-marquee', ['value', 'cols'], { props: ['value'], init: function () {
  var s = this; function flip() { s._stop = !s._stop; s.setAttribute('aria-pressed', String(s._stop)); }
  s.setAttribute('role', 'button'); s.tabIndex = 0; s.setAttribute('aria-pressed', 'false');
  s.addEventListener('click', flip); s.addEventListener('keydown', function (e) { if (e.key === ' ' || e.key === 'Enter') { e.preventDefault(); flip(); } });
}, stop: function () { clearInterval(this._t); }, render: function () {
  var s = this, still = calm, x = 0;
  function frame() { draw(s, marquee(s.getAttribute('value') || '', s.num('cols', 48), x), s.num('pitch', 5)); }
  clearInterval(s._t); frame(); s.setAttribute('aria-label', (s.getAttribute('value') || '') + ', 눌러서 멈춤');
  s._t = setInterval(function () { if (s._stop || still.matches) return; x++; frame(); }, 80);
} });

/* ═════ 2.0 새 요소 ═════ */

function el(tag, attrs, kids) {
  var e = document.createElement(tag); Object.keys(attrs || {}).forEach(function (k) { if (attrs[k] != null) e.setAttribute(k, attrs[k]); });
  (kids || []).forEach(function (c) { e.append(c); }); return e;
}
function tell(h, last) { h.dispatchEvent(new Event('input', { bubbles: true })); if (last !== false) h.dispatchEvent(new Event('change', { bubbles: true })); }
function iconBtn(name, label, cls) { return el('button', { type: 'button', class: cls || 'jm-round', 'aria-label': label }, [el('jm-icon', { name: name, pitch: 2.2 })]); }
function two(v) { return (v < 10 ? '0' : '') + v; }

// <jm-stepper name="qty" value="3" min="0" max="20" step="1" aria-label="수량">
define('jm-stepper', ['value', 'min', 'max', 'disabled'], { props: ['value'], form: function () { return String(this.num('value', 0)); }, init: function () {
  var s = this, a = iconBtn('minus', '빼기'), b = iconBtn('plus', '더하기'); s._text = el('jm-text', { pitch: s.num('pitch', 5), 'aria-hidden': 'true' });
  function add(d) { var v = Math.min(s.num('max', 99), Math.max(s.num('min', 0), s.num('value', 0) + d * s.num('step', 1))); if (off(s)) return; if (v === s.num('value', 0)) { cue('limit', s); return; } s.value = v; tell(s); }
  a.tabIndex = b.tabIndex = -1; a.onclick = function () { add(-1); }; b.onclick = function () { add(1); }; s._a = a; s._b = b;
  s.classList.add('jm-stepper'); s.replaceChildren(a, s._text, b); s.setAttribute('role', 'spinbutton');
  s.addEventListener('keydown', function (e) { var d = { ArrowUp: 1, ArrowRight: 1, ArrowDown: -1, ArrowLeft: -1 }[e.key]; if (d) { e.preventDefault(); add(d); } });
}, render: function () {
  var v = this.num('value', 0), lo = this.num('min', 0), hi = this.num('max', 99), o = off(this); this._text.setAttribute('value', v); this.tabIndex = o ? -1 : 0;
  this._a.disabled = o || v <= lo; this._b.disabled = o || v >= hi; this.setAttribute('aria-valuemin', lo); this.setAttribute('aria-valuemax', hi); this.setAttribute('aria-valuenow', v);
} });

// <jm-range name="temp" value="18,24" min="14" max="28" step="1" cols="30" aria-label="희망 온도">
define('jm-range', ['value', 'min', 'max', 'cols', 'disabled'], { props: ['value'], form: function () { return this.pair().join(','); },
extend: function (p) {
  p.pair = function () { var v = this.list('value'); return [v[0] == null ? this.num('min', 0) : v[0], v[1] == null ? this.num('max', 100) : v[1]]; };
  p.move = function (i, v, last) {
    var lo = this.num('min', 0), hi = this.num('max', 100), st = this.num('step', 1), a = this.pair(), q = +(lo + Math.round((v - lo) / st) * st).toFixed(6);
    q = i ? Math.max(a[0], Math.min(hi, q)) : Math.min(a[1], Math.max(lo, q)); if (q === a[i]) return; a[i] = q; this.setAttribute('value', a.join(',')); tell(this, last);
  };
}, init: function () {
  var s = this, hold = -1; s.setAttribute('role', 'group');
  s._th = [0, 1].map(function (i) {
    var t = el('span', { role: 'slider', class: 'jm-thumb' });
    t.addEventListener('keydown', function (e) {
      if (off(s)) return; var st = s.num('step', 1), v = s.pair()[i];
      var k = { ArrowRight: v + st, ArrowUp: v + st, ArrowLeft: v - st, ArrowDown: v - st, PageUp: v + st * 5, PageDown: v - st * 5, Home: s.num('min', 0), End: s.num('max', 100) }[e.key];
      if (k !== undefined) { e.preventDefault(); s.move(i, k); }
    }); return t;
  });
  function at(e) { var b = s._svg.getBoundingClientRect(), c = s.num('cols', 28), lo = s.num('min', 0), k = ((e.clientX - b.left) / b.width * c - .5) / (c - 1); return lo + Math.max(0, Math.min(1, k)) * (s.num('max', 100) - lo); }
  s.addEventListener('pointerdown', function (e) {
    if (off(s)) return; var v = at(e), a = s.pair(); hold = a[0] === a[1] ? (v < a[0] ? 0 : 1) : Math.abs(v - a[0]) < Math.abs(v - a[1]) ? 0 : 1;
    s.setPointerCapture(e.pointerId); s.move(hold, v, false); s._th[hold].focus({ preventScroll: true }); e.preventDefault();
  });
  s.addEventListener('pointermove', function (e) { if (hold >= 0) s.move(hold, at(e), false); });
  ['pointerup', 'pointercancel'].forEach(function (t) { s.addEventListener(t, function () { if (hold >= 0) { hold = -1; s.dispatchEvent(new Event('change', { bubbles: true })); } }); });
}, render: function () {
  var s = this, lo = s.num('min', 0), hi = s.num('max', 100), c = s.num('cols', 28), a = s.pair(), x = a.map(function (v) { return Math.round((v - lo) / ((hi - lo) || 1) * (c - 1)); });
  draw(s, range(x[0], x[1], c), s.num('pitch', 8)); if (!s._th[0].parentNode) s.append(s._th[0], s._th[1]);
  s._th.forEach(function (t, i) {
    t.style.left = (x[i] + .5) / c * 100 + '%'; t.tabIndex = off(s) ? -1 : 0; t.setAttribute('aria-label', (s.getAttribute('aria-label') || '범위') + (i ? ' 최대' : ' 최소'));
    t.setAttribute('aria-valuemin', i ? a[0] : lo); t.setAttribute('aria-valuemax', i ? hi : a[1]); t.setAttribute('aria-valuenow', a[i]);
  });
} });

// <jm-time name="wake" value="07:30" step="5" aria-label="일어날 시간">  step = 분 간격
define('jm-time', ['value', 'step', 'disabled'], { props: ['value'], form: function () { return this.parts().map(two).join(':'); },
extend: function (p) {
  p.parts = function () { var m = /^(\d{1,2}):(\d{2})/.exec(this.getAttribute('value') || ''); return m ? [Math.min(23, +m[1]), Math.min(59, +m[2])] : [0, 0]; };
  p.turn = function (i, d) { if (off(this)) return; var a = this.parts(), st = i ? this.num('step', 5) : 1, lim = i ? 60 : 24, v = d > 0 ? Math.floor(a[i] / st) * st + st : Math.ceil(a[i] / st) * st - st; a[i] = (v + lim) % lim; this.value = a.map(two).join(':'); tell(this); };
}, init: function () {
  var s = this; s.setAttribute('role', 'group');
  s._u = [0, 1].map(function (i) {
    var up = iconBtn('up-small', (i ? '분' : '시') + ' 올리기', 'jm-turn'), dn = iconBtn('down', (i ? '분' : '시') + ' 내리기', 'jm-turn'), t = el('jm-text', { grid: '', pitch: s.num('pitch', 9), 'aria-hidden': 'true' });
    var b = el('div', { role: 'spinbutton', tabindex: 0, 'aria-label': i ? '분' : '시', 'aria-valuemin': 0, 'aria-valuemax': i ? 59 : 23 }, [t]);
    up.tabIndex = dn.tabIndex = -1; up.onclick = function () { s.turn(i, 1); }; dn.onclick = function () { s.turn(i, -1); };
    b.addEventListener('keydown', function (e) { var d = { ArrowUp: 1, ArrowDown: -1 }[e.key]; if (d) { e.preventDefault(); s.turn(i, d); } });
    return { box: el('div', { class: 'jm-time__col' }, [up, b, dn]), text: t, spin: b, btn: [up, dn] };
  });
  s.replaceChildren(s._u[0].box, el('jm-text', { value: ':', pitch: s.num('pitch', 9), tone: 'accent', 'aria-hidden': 'true' }), s._u[1].box);
}, render: function () {
  var a = this.parts(), o = off(this); this._u.forEach(function (u, i) { u.text.setAttribute('value', two(a[i])); u.spin.setAttribute('aria-valuenow', a[i]); u.spin.tabIndex = o ? -1 : 0; u.btn.forEach(function (b) { b.disabled = o; }); });
} });

// <jm-date name="day" value="2026-12-18" min="2026-12-01" max="2027-03-31">
var WEEK = ['일', '월', '화', '수', '목', '금', '토'];
function iso(d) { return d.getFullYear() + '-' + two(d.getMonth() + 1) + '-' + two(d.getDate()); }
function day(t) { var m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(t || ''); return m ? new Date(+m[1], +m[2] - 1, +m[3]) : null; }
define('jm-date', ['value', 'min', 'max', 'disabled'], { props: ['value'], form: function () { return this.getAttribute('value') || null; }, init: function () {
  var s = this; s.setAttribute('role', 'group'); if (!s.hasAttribute('aria-label')) s.setAttribute('aria-label', '날짜 고르기');
  s._head = el('jm-text', { pitch: 4, 'aria-live': 'polite' }); s._pv = iconBtn('back', '이전 달'); s._nx = iconBtn('forward', '다음 달'); s._grid = el('div', { class: 'jm-date__grid' });
  function month(d) { s._cur = new Date(s._cur.getFullYear(), s._cur.getMonth() + d, 1); s.render(); }
  s._pv.onclick = function () { month(-1); }; s._nx.onclick = function () { month(1); };
  s.replaceChildren(el('div', { class: 'jm-date__head' }, [s._head, el('div', {}, [s._pv, s._nx])]), s._grid);
  function focus(id) { var b = s._grid.querySelector('[value="' + id + '"]'); if (b) b.focus(); }
  s._grid.addEventListener('click', function (e) { var b = e.target.closest('button'), id = b && b.value; if (!b || b.disabled) return; if (s.value !== id) { s.value = id; tell(s); } focus(id); });
  s._grid.addEventListener('keydown', function (e) {
    var b = e.target.closest('button'), d = { ArrowLeft: -1, ArrowRight: 1, ArrowUp: -7, ArrowDown: 7 }[e.key], m = { PageUp: -1, PageDown: 1 }[e.key]; if (!b || (!d && !m)) return; e.preventDefault();
    var t = day(b.value); if (d) t.setDate(t.getDate() + d); else { var want = t.getDate(); t.setDate(1); t.setMonth(t.getMonth() + m); t.setDate(Math.min(want, new Date(t.getFullYear(), t.getMonth() + 1, 0).getDate())); }
    var id = iso(t); if ((s.getAttribute('min') && id < s.getAttribute('min')) || (s.getAttribute('max') && id > s.getAttribute('max'))) return;
    s._cur = t; s._foc = id; s.render(); focus(id);
  });
}, render: function () {
  var s = this, v = s.getAttribute('value') || '', now = iso(new Date()), lo = s.getAttribute('min') || '', hi = s.getAttribute('max') || '9999', o = off(s);
  if (s._last !== v) { s._last = v; s._cur = day(v) || s._cur; s._foc = v; } s._cur = s._cur || new Date();
  var y = s._cur.getFullYear(), m = s._cur.getMonth(), first = new Date(y, m, 1), last = new Date(y, m + 1, 0), ids = [];
  for (var i = 1; i <= last.getDate(); i++) ids.push(iso(new Date(y, m, i)));
  var open = ids.filter(function (d) { return d >= lo && d <= hi; }), stop = [s._foc, v, now, open[0]].find(function (d) { return open.indexOf(d) >= 0; });
  s._head.setAttribute('value', y + '.' + two(m + 1)); s._head.setAttribute('aria-label', y + '년 ' + (m + 1) + '월'); s._pv.disabled = o || iso(first) <= lo; s._nx.disabled = o || iso(last) >= hi;
  s._grid.replaceChildren.apply(s._grid, WEEK.map(function (w) { return el('span', { 'aria-hidden': 'true' }, [w]); }).concat(ids.map(function (d, k) {
    var b = el('button', { type: 'button', value: d, 'aria-label': (m + 1) + '월 ' + (k + 1) + '일 ' + WEEK[(first.getDay() + k) % 7] + '요일', 'aria-pressed': String(d === v), 'aria-current': d === now ? 'date' : null }, [String(k + 1)]);
    if (!k) b.style.gridColumnStart = first.getDay() + 1; b.disabled = o || open.indexOf(d) < 0; b.tabIndex = d === stop ? 0 : -1; return b;
  })));
} });

// <jm-chart values="3,5,8" compare="4,4,6" labels="월,화,수" unit="kWh" rows="10" aria-label="요일별 전력">
define('jm-chart', ['values', 'compare', 'labels', 'unit', 'rows', 'max'], { props: ['values', 'compare', 'labels'], init: function () {
  var s = this, plot = el('div', { class: 'jm-chart__plot', tabindex: 0, role: 'img' }); s._plot = plot; s._pick = -1;
  s._y = el('div', { class: 'jm-chart__y', 'aria-hidden': 'true' }); s._x = el('div', { class: 'jm-chart__x', 'aria-hidden': 'true' }); s._tip = el('div', { class: 'jm-chart__tip', role: 'status' }); s._key = el('div', { class: 'jm-chart__key' });
  s.replaceChildren(s._key, s._y, plot, s._x);
  function to(i) { if (i !== s._pick) { s._pick = i; s.paint(); } }
  plot.addEventListener('pointermove', function (e) { var b = plot.getBoundingClientRect(); to(Math.max(0, Math.min(s._n - 1, Math.floor((e.clientX - b.left) / b.width * s._n)))); });
  plot.addEventListener('pointerleave', function (e) { if (e.pointerType === 'mouse') to(-1); }); plot.addEventListener('blur', function () { to(-1); });
  plot.addEventListener('keydown', function (e) { var d = { ArrowRight: 1, ArrowLeft: -1 }[e.key]; if (d) { e.preventDefault(); to(s._pick < 0 ? (d > 0 ? 0 : s._n - 1) : (s._pick + d + s._n) % s._n); } else if (e.key === 'Escape') to(-1); });
}, extend: function (p) {
  p.paint = function () {
    var s = this, v = s._now || [], cnt = s._n, i = s._pick, r = s._rows, step = s._cmp ? 4 : 3, o = { w: cnt * step - 1, h: r, off: [], ctl: [], dim: [], on: [], sky: [] };
    function col(x, val, lit) { var h = val > 0 ? Math.max(1, Math.round(val / s._top * r)) : 0; for (var y = 0; y < r; y++) (y < h ? lit : o.off).push([x, r - 1 - y]); }
    for (var k = 0; k < cnt; k++) { var lit = k === i ? o.sky : o.on, x = k * step; if (s._cmp) col(x++, v[cnt + k], o.dim); col(x, v[k], lit); col(x + 1, v[k], lit); }
    var h = s._host || (s._host = { appendChild: function (c) { s._plot.appendChild(c); } }); draw(h, o, 6); h._svg.removeAttribute('height'); h._svg.setAttribute('width', '100%');
    s._tip.hidden = i < 0; if (i < 0) return; var u = s.getAttribute('unit') || '';
    s._tip.replaceChildren(el('b', {}, [s._lab[i] || String(i + 1)]), ' ' + s._to[i] + u, s._cmp ? el('span', {}, [' 지난번 ' + s._to[cnt + i] + u]) : '');
    s._tip.style.setProperty('--x', (i + .5) / cnt * 100 + '%'); s._tip.dataset.side = i < cnt / 3 ? 'left' : i >= cnt * 2 / 3 ? 'right' : ''; if (!s._tip.parentNode) s._plot.appendChild(s._tip);
  };
}, render: function () {
  var s = this, v = s.list('values'), c = s.list('compare'), u = s.getAttribute('unit') || ''; s._n = v.length; s._cmp = c.length === v.length && v.length > 0; s._rows = s.num('rows', 10); if (!v.length) return;
  s._lab = (s.getAttribute('labels') || '').split(',').map(function (t) { return t.trim(); });
  var raw = Math.max.apply(null, v.concat(s._cmp ? c : [])) || 1, pow = Math.pow(10, Math.floor(Math.log10(raw)));
  s._top = s.num('max', 0) || [1, 2, 3, 4, 5, 6, 8, 10].map(function (k) { return k * pow; }).find(function (k) { return k >= raw; }); if (s._pick >= s._n) s._pick = -1;
  s._y.replaceChildren.apply(s._y, [s._top, s._top / 2, 0].map(function (t) { return el('span', {}, [String(+t.toFixed(2))]); }));
  s._x.replaceChildren.apply(s._x, s._lab.map(function (t) { return el('span', {}, [t]); })); s._key.hidden = !s._cmp; s._key.replaceChildren(el('span', { class: 'on' }, ['이번']), el('span', {}, ['지난번']));
  s._plot.setAttribute('aria-label', (s.getAttribute('aria-label') || '그래프') + ': ' + v.map(function (t, i) { return (s._lab[i] || i + 1) + ' ' + t + u; }).join(', '));
  glide(s, s._cmp ? v.concat(c) : v, function () { s.paint(); });
} });

/** 버튼을 불러오는 중으로. Jeom.busy(버튼, true) → 끝나면 Jeom.busy(버튼, false) */
Jeom.busy = function (b, on) {
  var l = b.querySelector('jm-loader'); if (!!on === !!l) return; b.setAttribute('aria-busy', String(!!on));
  if (on) b.prepend(el('jm-loader', { pitch: 4, 'aria-label': '불러오는 중' })); else l.remove();
};
document.addEventListener('click', function (e) { var b = e.target.closest && e.target.closest('.jm-btn[aria-busy="true"]'); if (b) { e.preventDefault(); e.stopImmediatePropagation(); } }, true);

/** 화면 아래 알림. Jeom.toast('저장했어요', { icon: 'check', time: 3000 }) */
Jeom.toast = function (text, o) {
  o = o || {}; var box = document.querySelector('.jm-toasts');
  if (!box) { box = document.createElement('div'); box.className = 'jm-toasts'; box.setAttribute('role', 'status'); document.body.appendChild(box); }
  var t = document.createElement('div'), m = document.createElement('span'); t.className = 'jm-toast'; m.textContent = text;
  if (o.icon) { var i = document.createElement('jm-icon'); i.setAttribute('name', o.icon); i.setAttribute('pitch', '2.2'); t.appendChild(i); }
  t.appendChild(m); box.appendChild(t); note(o, t); setTimeout(function () { t.remove(); }, o.time || 3000); return t;
};

/* 세그먼트: <div class="jm-seg" role="radiogroup"><button role="radio" aria-checked="true">일</button>…</div> */
function pick(b) {
  var g = b.closest('.jm-seg'); g.querySelectorAll('[role=radio]').forEach(function (o) { o.setAttribute('aria-checked', String(o === b)); o.tabIndex = o === b ? 0 : -1; });
  g.dispatchEvent(new CustomEvent('change', { bubbles: true, detail: { value: b.value || b.textContent.trim() } }));
}
/* 탭: .jm-tabs[role=tablist] > button[role=tab][aria-controls=패널id] */
function tab(b) {
  b.closest('[role=tablist]').querySelectorAll('[role=tab]').forEach(function (o) {
    var on = o === b, p = document.getElementById(o.getAttribute('aria-controls')); o.setAttribute('aria-selected', String(on)); o.tabIndex = on ? 0 : -1; if (p) p.hidden = !on;
  });
}
document.addEventListener('click', function (e) {
  if (!e.target.closest) return;
  var t = e.target.closest('.jm-tabs [role=tab]'), s = e.target.closest('div.jm-stepper button'), o = e.target.closest('[data-jm-open]'), c = e.target.closest('[data-jm-close]');
  if (t) tab(t);
  if (s) { // 수량: .jm-stepper[data-min][data-max] > button[data-step] + jm-text + button[data-step]
    var g = s.closest('.jm-stepper'), n1 = g.querySelector('jm-text'), v = +n1.getAttribute('value') + +s.dataset.step, lo = +(g.dataset.min || 0), hi = +(g.dataset.max || 99);
    v = Math.min(hi, Math.max(lo, v)); n1.setAttribute('value', v);
    g.querySelectorAll('button').forEach(function (b) { var d = +b.dataset.step; b.disabled = d < 0 ? v <= lo : v >= hi; });
    g.dispatchEvent(new CustomEvent('change', { bubbles: true, detail: { value: v } }));
  }
  if (o) { var d = document.getElementById(o.dataset.jmOpen); if (d && d.showModal) d.showModal(); } // <dialog>
  if (c) c.closest('dialog').close();
  if (e.target.matches && e.target.matches('dialog.jm-dialog, dialog.jm-sheet')) e.target.close(); // 바깥을 누르면 닫힘
  document.querySelectorAll('details.jm-menu[open]').forEach(function (m) { if (!m.contains(e.target) || e.target.closest('.jm-menu__list')) m.open = false; });
});
document.addEventListener('keydown', function (e) {
  var b = e.target.closest && e.target.closest('.jm-tabs [role=tab]'), d = { ArrowRight: 1, ArrowLeft: -1 }[e.key];
  if (b && d) { e.preventDefault(); var a = Array.from(b.closest('[role=tablist]').querySelectorAll('[role=tab]')), t = a[(a.indexOf(b) + d + a.length) % a.length]; t.focus(); tab(t); }
  if (e.key === 'Escape') document.querySelectorAll('details.jm-menu[open]').forEach(function (m) { m.open = false; m.querySelector('summary').focus(); });
});
document.addEventListener('click', function (e) { var b = e.target.closest && e.target.closest('.jm-seg [role=radio]'); if (b && b.getAttribute('aria-checked') !== 'true') pick(b); });
document.addEventListener('keydown', function (e) {
  var b = e.target.closest && e.target.closest('.jm-seg [role=radio]'), d = { ArrowRight: 1, ArrowDown: 1, ArrowLeft: -1, ArrowUp: -1 }[e.key];
  if (!b || !d) return; e.preventDefault(); var a = Array.from(b.closest('.jm-seg').querySelectorAll('[role=radio]')), t = a[(a.indexOf(b) + d + a.length) % a.length]; t.focus(); pick(t);
});
/*<3.0 elements>*/
/* ═════ 3.0 새 요소 ═════ */

function lim(v, a, b) { return Math.max(a, Math.min(b, v)); }
function words(h, a) { return (h.getAttribute(a) || '').split(',').map(function (t) { return t.trim(); }).filter(Boolean); }
function fire(h, type, detail) { return h.dispatchEvent(new CustomEvent(type, { bubbles: true, cancelable: true, detail: detail })); }
/** 일정한 간격으로 그립니다. 보이지 않는 탭과 '동작 줄이기'에서는 쉽니다. must면 동작 줄이기에서도 갑니다 */
function every(h, ms, fn, must) { if (h._t && h._ms === ms) return; halt.call(h); h._ms = ms; h._t = setInterval(function () { if (!document.hidden && (must || !calm.matches)) fn(); }, ms); }
function halt() { clearInterval(this._t); this._t = 0; }
/** 누른 자리를 점 좌표로. 첫 점의 가운데가 0 */
function spot(h, e, w) { var b = h._svg.getBoundingClientRect(), p = b.width / w; return [(e.clientX - b.left) / p - .5, (e.clientY - b.top) / p - .5]; }
function buzz(ms) { try { if (navigator.vibrate && !calm.matches) navigator.vibrate(ms || 8); } catch (x) { /* 진동이 없는 기기 */ } }
function meterAria(s, max, v, role) { s.label(role === 'meter' ? '계기판' : '진행률', role || 'meter'); s.setAttribute('aria-valuemin', 0); s.setAttribute('aria-valuemax', max); s.setAttribute('aria-valuenow', v); }
/** 이름과 값을 이어 읽어 줍니다. aria-label은 제목으로 남습니다 */
function say(s, text) { if (s._title == null) s._title = s.getAttribute('aria-label') || ''; s.setAttribute('role', 'img'); s.setAttribute('aria-label', s._title ? s._title + ': ' + text : text); }
function named(s, v, i) { return (words(s, 'labels')[i] || i + 1) + ' ' + v; }
function share(s, v) { var t = v.reduce(function (a, b) { return a + b; }, 0) || 1; return v.map(function (x, i) { return named(s, Math.round(x / t * 100) + '%', i); }).join(', '); }
/** 끌기: down이 false를 돌려주면 시작하지 않습니다 */
function drag(s, down, move, up) {
  var id = null;
  s.addEventListener('pointerdown', function (e) { if (off(s) || id !== null || e.button > 0) return; if (down(e) === false) return; id = e.pointerId; try { s.setPointerCapture(id); } catch (x) { /* 이미 끝난 손가락 */ } });
  s.addEventListener('pointermove', function (e) { if (e.pointerId === id) move(e); });
  ['pointerup', 'pointercancel'].forEach(function (t) { s.addEventListener(t, function (e) { if (e.pointerId !== id) return; id = null; up(e, t === 'pointercancel'); }); });
}
function press(s, fn) { s.addEventListener('keydown', function (e) { if (!off(s) && (e.key === 'Enter' || e.key === ' ') && e.target === s) { e.preventDefault(); if (!e.repeat) fn(); } }); }

/* ── 그래프와 계기판 ── */

// <jm-live cols="48" rows="13" min="0" max="100">  live.push(값)
define('jm-live', ['cols', 'rows', 'min', 'max', 'values'], { props: ['values'], extend: function (p) {
  p.push = function (v) { this._h.push(+v); this._h.shift(); this.paint(); }; p.clear = function () { this._h.fill(NaN); this.paint(); };
  p.paint = function () { draw(this, shapes.live(this._h, this.num('rows', 13), this.num('min', 0), this.num('max', 100)), this.num('pitch', 6)); };
}, render: function () {
  var c = this.num('cols', 44), v = this.getAttribute('values') || '';
  if (!this._h || this._h.length !== c || this._v !== v) { this._v = v; var a = this.list('values').slice(-c); this._h = new Array(c - a.length).fill(NaN).concat(a); }
  this.paint(); this.label('실시간 그래프');
} });
// <jm-radar values="90,60,75" labels="힘,속도,기술" max="100" mark="0">
define('jm-radar', ['values', 'labels', 'max', 'mark', 'cols'], { props: ['values', 'mark'], render: function () {
  var s = this, v = s.list('values'), m = s.num('max', 100); glide(s, v, function (now) { draw(s, shapes.radar(now.map(function (x) { return x / m; }), s.num('cols', 27) | 1, s.num('mark', -1)), s.num('pitch', 6)); });
  say(s, v.map(function (x, i) { return named(s, x, i); }).join(', '));
} });
// <jm-speed value="72" max="180">
define('jm-speed', ['value', 'max', 'radius'], { props: ['value'], render: function () {
  var s = this, v = s.num('value', 0), m = s.num('max', 180); glide(s, [v], function (n1) { draw(s, shapes.speed(n1[0], m, s.num('radius', 15)), s.num('pitch', 7)); }); meterAria(s, m, v, 'meter');
} });
// <jm-compass value="318">  북쪽에서 시계 방향으로 잰 각도
var WIND_KO = ['북쪽', '북동쪽', '동쪽', '남동쪽', '남쪽', '남서쪽', '서쪽', '북서쪽'];
define('jm-compass', ['value', 'radius'], { props: ['value'], render: function () {
  var v = ((this.num('value', 0) % 360) + 360) % 360; draw(this, shapes.compass(v, this.num('radius', 12)), this.num('pitch', 7)); this.label(WIND_KO[Math.round(v / 45) % 8] + ', ' + Math.round(v) + '도');
} });
// <jm-pulse bpm="72">  그림일 뿐 실제 심전도가 아닙니다. 0이면 멈춥니다
define('jm-pulse', ['bpm', 'cols', 'rows'], { props: ['bpm'], stop: halt, render: function () {
  var s = this, b = s.num('bpm', 72), c = s.num('cols', 48); if (s._f == null) s._f = 30;
  function f() { draw(s, shapes.pulse(s._f, c, s.num('rows', 17), 24), s.num('pitch', 6)); } f(); s.label('분당 ' + b + '회');
  if (b > 0) every(s, Math.max(16, Math.round(60000 / b / 24)), function () { s._f = (s._f + 1) % (s.num('cols', 48) * 24); draw(s, shapes.pulse(s._f, s.num('cols', 48), s.num('rows', 17), 24), s.num('pitch', 6)); }); else halt.call(s);
} });
// <jm-year year="2026" values="0,1,3,…">  1월 1일부터 0(없음)~3(많음). 오늘은 하늘색
define('jm-year', ['year', 'values'], { props: ['values', 'year'], render: function () {
  var now = new Date(), y = this.num('year', now.getFullYear()), a = new Date(y, 0, 1), count = Math.round((new Date(y + 1, 0, 1) - a) / 864e5), v = this.list('values'), l = [];
  for (var i = 0; i < count; i++) l.push(v[i] || 0);
  var mark = now.getFullYear() === y ? Math.round((new Date(y, now.getMonth(), now.getDate()) - a) / 864e5) : -1;
  draw(this, shapes.year(l, a.getDay(), mark), this.num('pitch', 9)); this.label(y + '년, 기록한 날 ' + l.filter(Boolean).length + '일');
} });
// <jm-donut values="45,28,17,10" labels="앱,사진,영상,기타" mark="1">
define('jm-donut', ['values', 'labels', 'mark', 'radius'], { props: ['values', 'mark'], render: function () { var v = this.list('values'); draw(this, shapes.donut(v, this.num('mark', -1), this.num('radius', 12)), this.num('pitch', 7)); say(this, share(this, v)); } });
// <jm-battery value="64" charging>
define('jm-battery', ['value', 'charging'], { props: ['value'], stop: halt, render: function () {
  var s = this, v = lim(s.num('value', 0), 0, 100), c = s.hasAttribute('charging'); if (c && s._was === false) cue('charge', s); s._was = c; s._f = 0; draw(s, shapes.battery(v / 100, c ? 0 : -1), s.num('pitch', 6)); s.label('배터리 ' + v + '퍼센트' + (c ? ', 충전 중' : ''));
  if (c) every(s, 140, function () { var l = lim(s.num('value', 0), 0, 100); s._f = (s._f + 1) % Math.max(2, 21 - (l / 5 | 0)); draw(s, shapes.battery(l / 100, s._f), s.num('pitch', 6)); }); else halt.call(s);
} });
// <jm-level value="0.2,-0.1">  level.tilt(x, y)는 떨림을 줄여 줍니다
define('jm-level', ['value', 'radius'], { props: ['value'], extend: function (p) { p.tilt = function (x, y) { var a = this._a || [0, 0]; this._a = [a[0] + (lim(x, -1, 1) - a[0]) * .3, a[1] + (lim(y, -1, 1) - a[1]) * .3]; draw(this, shapes.level(this._a[0], this._a[1], this.num('radius', 10)), this.num('pitch', 7)); }; },
render: function () { var v = this.list('value'); this._a = [v[0] || 0, v[1] || 0]; draw(this, shapes.level(this._a[0], this._a[1], this.num('radius', 10)), this.num('pitch', 7)); this.label('기울기'); } });
/** 지금 테마의 켜진 점이 밝은지 */
function onDark(h) { var m = getComputedStyle(h).getPropertyValue('--jm-dot-on').trim(), c = /^#([0-9a-f]{6})$/i.exec(m); return c ? parseInt(c[1].slice(0, 2), 16) > 127 : true; }
var themed = new Set();
function retheme() { themed.forEach(function (h) { h.render(); }); }
new MutationObserver(retheme).observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme', 'class'] });
matchMedia('(prefers-color-scheme: light)').addEventListener('change', retheme);
// <jm-moon date="2026-12-24">  날짜가 없으면 지금, value로 0~1을 바로 줄 수도 있습니다
define('jm-moon', ['date', 'value', 'radius'], { props: ['date', 'value'], stop: function () { themed.delete(this); }, render: function () {
  themed.add(this); var d = day(this.getAttribute('date')), t; if (d) d.setHours(12); t = ((d || new Date()).getTime() - 947182440000) / 864e5 / 29.530588853;
  var v = this.hasAttribute('value') ? ((this.num('value', 0) % 1) + 1) % 1 : t - Math.floor(t);
  draw(this, shapes.moon(v, this.num('radius', 9), onDark(this)), this.num('pitch', 7)); this.label(['그믐', '초승달', '상현달', '차오르는 달', '보름달', '기우는 달', '하현달', '그믐달'][Math.round(v * 8) % 8]);
} });
// <jm-clock>  seconds="off"면 초를 숨깁니다. value="10:09"로 멈춘 시계도 됩니다
define('jm-clock', ['value', 'seconds', 'radius'], { props: ['value'], stop: halt, render: function () {
  var s = this, fixed = /^(\d+):(\d+)(?::(\d+))?/.exec(s.getAttribute('value') || '');
  function f() { var n1 = new Date(), a = fixed ? [+fixed[1], +fixed[2], fixed[3] ? +fixed[3] : -1] : [n1.getHours(), n1.getMinutes(), s.getAttribute('seconds') === 'off' ? -1 : n1.getSeconds()]; draw(s, shapes.clock(a[0], a[1], a[2], s.num('radius', 15)), s.num('pitch', 6)); s.label(a[0] + '시 ' + a[1] + '분'); }
  halt.call(s); f(); if (!fixed) every(s, 1000, f, true);
} });
// <jm-stack values="42,25,18" labels="앱,사진,영상" mark="1">
define('jm-stack', ['values', 'labels', 'mark', 'cols', 'rows'], { props: ['values', 'mark'], render: function () { var v = this.list('values'); draw(this, shapes.stack(v, this.num('mark', -1), this.num('cols', 40), this.num('rows', 4)), this.num('pitch', 7)); say(this, share(this, v)); } });
// <jm-delta values="3,-2,5" labels="월,화,수" rows="6" mark="2">
define('jm-delta', ['values', 'labels', 'mark', 'rows'], { props: ['values', 'mark'], render: function () { var s = this, v = s.list('values'); draw(s, shapes.delta(v, s.num('rows', 6), s.num('mark', -1)), s.num('pitch', 10)); say(s, v.map(function (x, i) { return named(s, x, i); }).join(', ')); } });
// <jm-sleep values="0,2,3,3,1">  0 깸, 1 렘, 2 얕은 잠, 3 깊은 잠
define('jm-sleep', ['values'], { props: ['values'], render: function () { var v = this.list('values'), c = v.length || 1; function pc(k) { return Math.floor(v.filter(function (x) { return x === k; }).length * 100 / c); } draw(this, shapes.sleep(v), this.num('pitch', 7)); this.label('깊은 잠 ' + pc(3) + '퍼센트, 깬 시간 ' + pc(0) + '퍼센트'); } });
// <jm-span lows="-3,-1" highs="4,6" labels="월,화" mark="0">
define('jm-span', ['lows', 'highs', 'labels', 'mark', 'cols'], { props: ['lows', 'highs', 'mark'], render: function () { var s = this, a = s.list('lows'), b = s.list('highs'); draw(s, shapes.spans(a, b, s.num('cols', 36), s.num('mark', -1)), s.num('pitch', 7)); say(s, a.slice(0, b.length).map(function (x, i) { return named(s, x + '부터 ' + b[i] + '까지', i); }).join(', ')); } });
// <jm-score home="2" away="1">  앞선 쪽이 하늘색
define('jm-score', ['home', 'away'], { props: ['home', 'away'], init: function () { this._x = el('jm-text', { grid: '', 'aria-hidden': 'true' }); this.replaceChildren(this._x); }, render: function () {
  var a = this.num('home', 0), b = this.num('away', 0), t = a + ' : ' + b, k = String(a).length, x = this._x; x.setAttribute('pitch', this.num('pitch', 9));
  if (a === b) x.removeAttribute('mark'); else x.setAttribute('mark', a > b ? '0-' + (k - 1) : k + 3 + '-' + (t.length - 1)); x.setAttribute('value', t); this.label(a + ' 대 ' + b);
} });
// <jm-playing>  목록에서 지금 나오는 곡 옆에. paused면 멈춥니다
define('jm-playing', ['paused'], { stop: halt, render: function () { var s = this; function f() { draw(s, shapes.playing(s._f), s.num('pitch', 3.6)); } s._f = s._f || 2; f(); s.setAttribute('aria-hidden', 'true'); if (s.hasAttribute('paused')) halt.call(s); else every(s, 110, function () { s._f++; draw(s, shapes.playing(s._f), s.num('pitch', 3.6)); }); } });
// <jm-face mood="happy">  calm happy surprised sad sleepy thinking love
var MOODS = ['calm', 'happy', 'surprised', 'sad', 'sleepy', 'thinking', 'love'];
define('jm-face', ['mood'], { props: ['mood'], stop: halt, render: function () {
  var s = this, m = Math.max(0, MOODS.indexOf(s.getAttribute('mood'))), k = 3; if (m === 4) k = 8;
  if (s._m !== m) { s._m = m; s._f = k; } function f() { draw(s, shapes.face(s._m, s._f % 25 === 24, s._f), s.num('pitch', 8)); } f(); s._paint = f;
  s.label(['차분한 얼굴', '기쁜 얼굴', '놀란 얼굴', '슬픈 얼굴', '졸린 얼굴', '생각하는 얼굴', '좋아하는 얼굴'][m]); every(s, 140, function () { s._f = (s._f + 1) % 1200; s._paint(); });
} });

/* ── 손으로 조작하는 입력 ── */

// <jm-dial name="temp" value="24" min="16" max="30" step="0.5" aria-label="희망 온도">
define('jm-dial', ['value', 'min', 'max', 'disabled', 'radius'], { props: ['value'], form: function () { return String(this.num('value', this.num('min', 0))); }, extend: function (p) {
  p.move = function (v) { var lo = this.num('min', 0), hi = this.num('max', 100), st = this.num('step', 1); var was = this.num('value', lo); if ((was <= lo && v < lo) || (was >= hi && v > hi)) { edge(this, true); return false; } v = +lim(lo + Math.round((v - lo) / st) * st, lo, hi).toFixed(6); if (v === was) return false; edge(this, false); this.value = v; buzz(); tell(this, false); return true; };
}, init: function () {
  var s = this, last, f, moved; function turn(e) { var r = s.num('radius', 13), d = spot(s, e, r * 2 + 1); return Math.atan2(d[1] - r, d[0] - r) / Math.PI / 2; }
  drag(s, function (e) { var lo = s.num('min', 0); last = turn(e); f = (s.num('value', lo) - lo) / ((s.num('max', 100) - lo) || 1); moved = s._edge = false; s.focus({ preventScroll: true }); },
    function (e) { var a = turn(e), d = a - last, q; if (d > .5) d--; if (d < -.5) d++; last = a; q = f + d / .75; f = lim(q, 0, 1); var lo = s.num('min', 0); if (s.move(lo + q * (s.num('max', 100) - lo))) moved = true; },
    function () { if (moved) s.dispatchEvent(new Event('change', { bubbles: true })); });
  s.addEventListener('keydown', function (e) {
    if (off(s)) return; var st = s.num('step', 1), lo = s.num('min', 0), hi = s.num('max', 100), v = s.num('value', lo), b = Math.max(st, (hi - lo) / 10), k = { ArrowRight: v + st, ArrowUp: v + st, ArrowLeft: v - st, ArrowDown: v - st, PageUp: v + b, PageDown: v - b, Home: lo, End: hi }[e.key];
    if (!e.repeat) s._edge = false; if (k !== undefined) { e.preventDefault(); if (s.move(k)) s.dispatchEvent(new Event('change', { bubbles: true })); }
  });
}, render: function () {
  var lo = this.num('min', 0), hi = this.num('max', 100), v = lim(this.num('value', lo), lo, hi); draw(this, shapes.dial((v - lo) / ((hi - lo) || 1), this.num('radius', 13)), this.num('pitch', 8));
  this.setAttribute('role', 'slider'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-valuemin', lo); this.setAttribute('aria-valuemax', hi); this.setAttribute('aria-valuenow', v);
} });

// <jm-wheel name="hour" items="05,06,07,08" value="07" aria-label="시">  값은 고른 항목의 글자
define('jm-wheel', ['items', 'value', 'disabled'], { props: ['value', 'items'], form: function () { return words(this, 'items')[this.index()] || null; }, extend: function (p) {
  p.index = function () { return Math.max(0, words(this, 'items').indexOf(this.getAttribute('value'))); };
  p.paint = function () { var it = words(this, 'items'); if (it.length) { if (this._k !== it.join()) { this._k = it.join(); this._c = Math.max.apply(null, it.map(function (t) { return layout(t).w; })) + 8; } draw(this, shapes.wheel(it, this._pos, this._c), this.num('pitch', 6)); } };
  /** 한 칸 넘어갈 때마다 눈금 소리 */
  p.roll = function (v) { if (Math.round(v) !== Math.round(this._pos)) cue('tick', this); this._pos = v; };
  p.settle = function (to) {
    var s = this, it = words(s, 'items'), from = s._pos; to = lim(to, 0, it.length - 1); if (!it.length) return;
    tween(s, 220, function (k) { s.roll(from + (to - from) * (1 - Math.pow(1 - k, 3))); if (k === 1) { s._pos = to; if (to !== s.index() || s.getAttribute('value') == null) { s._own = true; s.value = it[to]; s._own = false; buzz(); tell(s); } } s.paint(); });
  };
}, init: function () {
  var s = this, y0, p0, moved, lastY, lastT, speed; function row() { return shapes.wheelRow(words(s, 'items')) * s._svg.getBoundingClientRect().width / s._c; }
  drag(s, function (e) { cancelAnimationFrame(s._raf); y0 = lastY = e.clientY; lastT = e.timeStamp; speed = 0; p0 = s._pos; moved = false; s.focus({ preventScroll: true }); },
    function (e) { if (Math.abs(e.clientY - y0) > 5) moved = true; if (!moved) return; var dt = e.timeStamp - lastT; if (dt > 0) speed = (e.clientY - lastY) / dt; lastY = e.clientY; lastT = e.timeStamp; s.roll(lim(p0 - (e.clientY - y0) / row(), -.4, words(s, 'items').length - .6)); s.paint(); },
    function (e, stop) { if (stop) { s.settle(Math.round(s._pos)); return; } if (moved) { s.settle(Math.round(s._pos - (e.timeStamp - lastT < 80 ? speed * 120 / row() : 0))); return; } var b = s.getBoundingClientRect(), k = (e.clientY - b.top) / b.height; s.settle(s.index() + (k < 1 / 3 ? -1 : k > 2 / 3 ? 1 : 0)); });
  s.addEventListener('keydown', function (e) { if (off(s)) return; var i = s.index(), k = { ArrowDown: i + 1, ArrowUp: i - 1, Home: 0, End: 1e9 }[e.key]; if (k !== undefined) { e.preventDefault(); s.settle(k); } });
}, render: function () {
  var it = words(this, 'items'), i = this.index(); if (!this._own) { cancelAnimationFrame(this._raf); this._pos = i; } this.paint();
  this.setAttribute('role', 'spinbutton'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-valuemin', 0); this.setAttribute('aria-valuemax', Math.max(0, it.length - 1)); this.setAttribute('aria-valuenow', i); this.setAttribute('aria-valuetext', it[i] || '');
} });

// <jm-slide aria-label="밀어서 결제">  'confirm' 이벤트, reset()
define('jm-slide', ['cols', 'disabled'], { stop: halt, extend: function (p) {
  p.paint = function () { draw(this, shapes.slide(this._done, this.num('cols', 52), this._f, this.confirmed), this.num('pitch', 6)); };
  p.confirm = function () { if (this.confirmed) return; this.confirmed = true; this._done = 1; this.paint(); buzz(20); this.setAttribute('aria-disabled', 'true'); this._say.textContent = (this.getAttribute('aria-label') || '') + ', 확인됨'; fire(this, 'confirm'); };
  p.reset = function () { var s = this, from = s._done; s.confirmed = false; s.setAttribute('aria-disabled', String(off(s))); s._say.textContent = ''; tween(s, 220, function (k) { s._done = from * (1 - k); s.paint(); }); };
}, init: function () {
  var s = this, grab = 0, held = false; s._done = 0; s._f = 0; s.confirmed = false; s._say = el('span', { class: 'jm-hidden', role: 'status' });
  drag(s, function (e) { if (s.confirmed) return false; var x = spot(s, e, s.num('cols', 52))[0]; if (x > 13) return false; cancelAnimationFrame(s._raf); grab = Math.max(0, x); held = true; },
    function (e) { var c = s.num('cols', 52); s._done = lim((spot(s, e, c)[0] - grab) / (c - 11), 0, 1); s.paint(); }, function (e, stop) { held = false; if (s._done > .92 && !stop) s.confirm(); else s.reset(); });
  press(s, function () { s.confirm(); }); every(s, 220, function () { if (held || s.confirmed) return; s._f = (s._f + 1) % 5; s.paint(); });
  // 화면 읽기 프로그램은 끌기 대신 누르기를 보냅니다(좌표가 없는 클릭)
  s.addEventListener('click', function (e) { if (!off(s) && e.detail === 0) s.confirm(); });
}, render: function () { this.paint(); if (!this._say.parentNode) this.appendChild(this._say); this.setAttribute('role', 'button'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-disabled', String(off(this))); } });

// <jm-hold icon="trash" ms="1200" aria-label="길게 눌러 지우기">  'confirm' 이벤트
define('jm-hold', ['icon', 'radius', 'disabled'], { extend: function (p) {
  p.paint = function () { draw(this, shapes.hold(this._done, this.getAttribute('icon') || 'lock', this.num('radius', 12)), this.num('pitch', 6)); };
  p.reset = function () { var s = this, from = s._done; tween(s, 200, function (k) { s._done = from * (1 - k); s.paint(); }); };
}, init: function () {
  var s = this, t0, id; s._done = 0; function done() { s._done = 1; s.paint(); buzz(20); fire(s, 'confirm'); }
  function step() { s._done = Math.min(1, (performance.now() - t0) / s.num('ms', 1200)); s.paint(); if (s._done >= 1) { id = 0; done(); } else id = requestAnimationFrame(step); }
  drag(s, function () { cancelAnimationFrame(s._raf); t0 = performance.now(); s._done = 0; id = requestAnimationFrame(step); }, function () {}, function () { cancelAnimationFrame(id); if (s._done < 1) s.reset(); });
  s.addEventListener('contextmenu', function (e) { e.preventDefault(); }); press(s, done); s.addEventListener('click', function (e) { if (!off(s) && e.detail === 0) done(); });
}, render: function () { this.paint(); this.setAttribute('role', 'button'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-disabled', String(off(this))); } });

// <jm-pattern>  'pattern' 이벤트의 detail.path는 0~8. 저장하지 않습니다. 손으로만 그릴 수 있으니 jm-keypad를 함께 두세요
define('jm-pattern', ['disabled'], { extend: function (p) {
  p.paint = function (x, y) { draw(this, shapes.pattern(this._path, x == null ? -1 : x, y), this.num('pitch', 9)); };
  p.clear = function () { clearTimeout(this._late); this._path = []; this.paint(); };
  p.fail = function () { var s = this; buzz(30); cue('error', s); s.classList.remove('jm-shake'); void s.offsetWidth; s.classList.add('jm-shake'); clearTimeout(s._late); s._late = setTimeout(function () { s.classList.remove('jm-shake'); s.clear(); }, 500); };
}, stop: function () { clearTimeout(this._late); }, init: function () {
  var s = this; s._path = [];
  function touch(x, y) {
    for (var i = 0; i < 9; i++) {
      var dx = x - (3 + i % 3 * 8), dy = y - (3 + (i / 3 | 0) * 8), a = s._path; if (dx * dx + dy * dy > 10 || a.indexOf(i) >= 0) continue;
      if (a.length) { var l = a[a.length - 1], m = (l + i) / 2; if ((l % 3 + i % 3) % 2 === 0 && ((l / 3 | 0) + (i / 3 | 0)) % 2 === 0 && a.indexOf(m) < 0) a.push(m); }
      a.push(i); buzz(); cue('key', s); return;
    }
  }
  drag(s, function (e) { s.clear(); s.classList.remove('jm-shake'); var d = spot(s, e, 23); touch(d[0], d[1]); s.paint(); },
    function (e) { (e.getCoalescedEvents ? e.getCoalescedEvents() : []).concat(e).forEach(function (c) { var d = spot(s, c, 23); touch(d[0], d[1]); }); var q = spot(s, e, 23); s.paint(lim(q[0], 0, 22), lim(q[1], 0, 22)); },
    function (e, stop) { if (stop) { s.clear(); return; } s.paint(); if (s._path.length >= 4) fire(s, 'pattern', { path: s._path.slice() }); else if (s._path.length) { fire(s, 'short'); s._late = setTimeout(function () { s.clear(); }, 400); } });
}, render: function () { this.paint(); this.label('패턴 잠금. 점 네 개 이상을 이어 주세요'); } });

// <jm-keypad length="4">  다 누르면 'complete' 이벤트(detail.value). 번호는 속성에 남기지 않습니다. 키보드 숫자도 됩니다
define('jm-keypad', ['length', 'disabled'], { extend: function (p) { p.clear = function () { this._d = ''; this._pin.setAttribute('value', 0); }; }, init: function () {
  var s = this; s._d = ''; s._pin = el('jm-pin', { value: 0, pitch: 8, 'aria-live': 'polite' }); var box = el('div', { class: 'jm-keypad__keys' });
  function put(k) { var len = s.num('length', 4); if (off(s)) return; if (k === '<') { if (!s._d) return; s._d = s._d.slice(0, -1); } else if (s._d.length < len) s._d += k; else return; cue(k === '<' ? 'delete' : 'key', s); s._pin.setAttribute('value', s._d.length); if (k !== '<' && s._d.length === len) { var v = s._d; setTimeout(function () { fire(s, 'complete', { value: v }); }, 120); } }
  '123456789 0<'.split('').forEach(function (k) { if (k === ' ') { box.append(el('span')); return; } var b = k === '<' ? iconBtn('back', '지우기', 'jm-key') : el('button', { type: 'button', class: 'jm-key', 'aria-label': k }, [el('jm-text', { value: k, pitch: 3, 'aria-hidden': 'true' })]); b.onclick = function () { put(k); }; box.append(b); });
  s.replaceChildren(s._pin, box); s.setAttribute('role', 'group'); if (!s.hasAttribute('aria-label')) s.setAttribute('aria-label', '번호 입력');
  s.addEventListener('keydown', function (e) { if (/^\d$/.test(e.key)) { e.preventDefault(); put(e.key); } else if (e.key === 'Backspace') { e.preventDefault(); put('<'); } });
}, render: function () { var o = off(this); this._pin.setAttribute('length', this.num('length', 4)); this.querySelectorAll('button').forEach(function (b) { b.disabled = o; }); } });

// <jm-joystick aria-label="카메라 방향">  'move' 이벤트(detail.x, detail.y는 -1~1)
define('jm-joystick', ['radius', 'disabled'], { extend: function (p) {
  p.paint = function () { draw(this, shapes.joystick(this.x, this.y, this.num('radius', 12), this._on), this.num('pitch', 8)); };
  p.push = function (x, y) { var l = Math.hypot(x, y), k = l > 1 ? 1 / l : 1; cancelAnimationFrame(this._raf); this._on = true; this.x = x * k; this.y = y * k; this.paint(); fire(this, 'move', { x: this.x, y: this.y }); };
  p.release = function () { var s = this, x = s.x, y = s.y; s._on = false; tween(s, 160, function (k) { s.x = x * (1 - k); s.y = y * (1 - k); s.paint(); }); fire(s, 'move', { x: 0, y: 0 }); };
}, init: function () {
  var s = this, keys = {}; s.x = s.y = 0; function at(e) { var r = s.num('radius', 12), d = spot(s, e, r * 2 + 1); s.push((d[0] - r) / (r - 4), (d[1] - r) / (r - 4)); }
  drag(s, function (e) { s.focus({ preventScroll: true }); at(e); }, at, function () { s.release(); });
  var D = { ArrowRight: [1, 0], ArrowLeft: [-1, 0], ArrowDown: [0, 1], ArrowUp: [0, -1] };
  function sum() { var x = 0, y = 0, any = false; Object.keys(keys).forEach(function (k) { any = true; x += D[k][0]; y += D[k][1]; }); if (any) s.push(x, y); else if (s._on) s.release(); }
  s.addEventListener('keydown', function (e) { if (D[e.key] && !off(s)) { e.preventDefault(); if (!e.repeat) { keys[e.key] = 1; sum(); } } }); s.addEventListener('keyup', function (e) { if (keys[e.key]) { delete keys[e.key]; sum(); } }); s.addEventListener('blur', function () { keys = {}; sum(); });
}, render: function () { this.paint(); this.setAttribute('role', 'application'); this.setAttribute('aria-roledescription', '조이스틱'); this.tabIndex = off(this) ? -1 : 0; } });

// <jm-eq name="eq" values="0.6,0.3,-0.1" labels="60Hz,230Hz,910Hz">  -1~1. ←→로 대역, ↑↓로 값
define('jm-eq', ['values', 'labels', 'rows', 'disabled'], { props: ['values'], form: function () { return this.list('values').join(','); }, extend: function (p) {
  p.change = function (i, v) { var a = this.list('values'), same = i === this.picked; if (i < 0 || i >= a.length) return false; v = Math.abs(v) < .06 ? 0 : +lim(v, -1, 1).toFixed(3); this.picked = i; if (a[i] === v) { if (!same) this.render(); return false; } a[i] = v; this.values = a; tell(this, false); return true; };
}, init: function () {
  var s = this, moved; s.picked = 0; function to(e) { return 1 - spot(s, e, s.list('values').length * 6 - 3)[1] / ((s.num('rows', 17) | 1) - 1) * 2; }
  drag(s, function (e) { var n1 = s.list('values').length; if (!n1) return false; s.focus({ preventScroll: true }); moved = s.change(lim(Math.round((spot(s, e, n1 * 6 - 3)[0] - 1) / 6), 0, n1 - 1), to(e)); }, function (e) { if (s.change(s.picked, to(e))) moved = true; }, function () { if (moved) s.dispatchEvent(new Event('change', { bubbles: true })); });
  s.addEventListener('keydown', function (e) {
    if (off(s)) return; var a = s.list('values'), up = { ArrowUp: .125, ArrowDown: -.125 }[e.key], side = { ArrowRight: 1, ArrowLeft: -1 }[e.key]; if (!up && !side) return; e.preventDefault();
    if (side) { s.picked = lim(s.picked + side, 0, a.length - 1); s.render(); } else if (s.change(s.picked, a[s.picked] + up)) s.dispatchEvent(new Event('change', { bubbles: true }));
  });
}, render: function () {
  var a = this.list('values'), i = this.picked = lim(this.picked, 0, Math.max(0, a.length - 1)); draw(this, shapes.equalizer(a, this.num('rows', 17) | 1, i), this.num('pitch', 9));
  this.setAttribute('role', 'slider'); this.tabIndex = off(this) ? -1 : 0; this.setAttribute('aria-valuemin', -100); this.setAttribute('aria-valuemax', 100); this.setAttribute('aria-valuenow', Math.round((a[i] || 0) * 100)); this.setAttribute('aria-valuetext', named(this, Math.round((a[i] || 0) * 100), i));
} });

// <jm-editor cols="9" rows="9" icon="cat">  toText()는 tools/icons.txt와 같은 모양. 화살표로 옮기고 스페이스로 찍습니다
define('jm-editor', ['cols', 'rows', 'icon', 'disabled'], { extend: function (p) {
  p.size = function () { return [lim(this.num('cols', 9), 3, 32), lim(this.num('rows', 9), 3, 32)]; };
  p.load = function (name) { var z = this.size(), c = this.cells = new Array(z[0] * z[1]).fill(false); icon(name).dots.forEach(function (d) { if (d[0] < z[0] && d[1] < z[1]) c[d[1] * z[0] + d[0]] = true; }); this.paint(); };
  p.clear = function () { this.cells.fill(false); this.paint(); tell(this); };
  p.toText = function () { var w = this.size()[0], o = [], c = this.cells; for (var y = 0; y * w < c.length; y++) o.push(c.slice(y * w, y * w + w).map(function (v) { return v ? '#' : '.'; }).join('')); return o.join('\n'); };
  p.paint = function () { var z = this.size(), r = shapes.editor(this.cells, z[0]), c = this._cur; if (c != null) r.sky.push([c % z[0], c / z[0] | 0]); draw(this, r, this.num('pitch', 20)); };
}, init: function () {
  var s = this, lit, last; function at(e) { var z = s.size(), d = spot(s, e, z[0]), x = Math.round(d[0]), y = Math.round(d[1]); return x < 0 || y < 0 || x >= z[0] || y >= z[1] ? -1 : y * z[0] + x; }
  function put(i) { if (i < 0 || i === last) return; last = i; if (s.cells[i] !== lit) { s.cells[i] = lit; s.paint(); tell(s, false); } }
  drag(s, function (e) { var i = at(e); if (i < 0) return false; s._cur = null; lit = !s.cells[i]; last = -1; put(i); s.paint(); }, function (e) { put(at(e)); }, function () { s.dispatchEvent(new Event('change', { bubbles: true })); });
  s.addEventListener('keydown', function (e) {
    if (off(s)) return; var z = s.size(), c = s._cur == null ? 0 : s._cur, x = c % z[0], y = c / z[0] | 0, d = { ArrowRight: [1, 0], ArrowLeft: [-1, 0], ArrowDown: [0, 1], ArrowUp: [0, -1] }[e.key];
    if (d) { e.preventDefault(); s._cur = lim(y + d[1], 0, z[1] - 1) * z[0] + lim(x + d[0], 0, z[0] - 1); } else if (e.key === ' ' || e.key === 'Enter') { e.preventDefault(); s._cur = c; s.cells[c] = !s.cells[c]; tell(s); } else return;
    s.paint(); s.setAttribute('aria-valuetext', (s._cur / z[0] | 0) + 1 + '줄 ' + (s._cur % z[0] + 1) + '칸, ' + (s.cells[s._cur] ? '켜짐' : '꺼짐'));
  }); s.addEventListener('blur', function () { s._cur = null; s.paint(); });
}, render: function () { var z = this.size().join() + this.getAttribute('icon'); if (this._z !== z) { this._z = z; this.load(this.getAttribute('icon')); } else this.paint(); this.setAttribute('role', 'application'); this.setAttribute('aria-roledescription', '점 그리기 판'); this.tabIndex = off(this) ? -1 : 0; } });

// <jm-chips name="room" items="거실,침실,부엌" value="거실" multiple aria-label="방">
define('jm-chips', ['items', 'value', 'multiple', 'disabled'], { props: ['value', 'items'], form: function () { return this.getAttribute('value') || null; }, init: function () {
  var s = this; s.setAttribute('role', 'group'); s.addEventListener('click', function (e) {
    var b = e.target.closest('button'); if (!b || off(s)) return; var a = words(s, 'value'), t = b.value;
    if (s.hasAttribute('multiple')) a = words(s, 'items').filter(function (x) { return x === t ? a.indexOf(x) < 0 : a.indexOf(x) >= 0; }); else if (a[0] === t) return; else a = [t];
    s.value = a; tell(s);
  });
}, render: function () {
  var s = this, it = words(s, 'items'), a = words(s, 'value'); if (s._k !== it.join()) { s._k = it.join(); s.replaceChildren.apply(s, it.map(function (t) { return el('button', { type: 'button', class: 'jm-chip', value: t }, [t]); })); }
  s.querySelectorAll('button').forEach(function (b) { b.setAttribute('aria-pressed', String(a.indexOf(b.value) >= 0)); b.disabled = off(s); });
} });

// <jm-searchbar name="q" placeholder="기기나 장소 찾기">  안에 진짜 input이 있습니다. Enter를 누르면 'search' 이벤트
define('jm-searchbar', ['placeholder', 'disabled'], { extend: function (p) { Object.defineProperty(p, 'value', { get: function () { return this.input.value; }, set: function (v) { this.input.value = v; this._see(); } }); }, init: function () {
  var s = this, i = s.input = el('input', { class: 'jm-input', type: 'text', role: 'searchbox', enterkeyhint: 'search', autocomplete: 'off', name: s.getAttribute('name'), value: s.getAttribute('value'), 'aria-label': s.getAttribute('aria-label') || s.getAttribute('placeholder') || '검색' });
  s.removeAttribute('name'); s._x = iconBtn('close', '지우기', 'jm-search__clear'); s._see = function () { s._x.hidden = !i.value; };
  s._x.onclick = function () { i.value = ''; s._see(); i.focus(); tell(i); }; i.addEventListener('input', s._see); i.addEventListener('keydown', function (e) { if (e.key === 'Enter' && !e.isComposing) fire(s, 'search', { value: i.value }); else if (e.key === 'Escape' && i.value) { e.preventDefault(); s._x.click(); } });
  s.replaceChildren(el('div', { class: 'jm-search' }, [el('jm-icon', { name: 'search', pitch: 2.2 }), i, s._x])); s._see();
}, render: function () { this.input.placeholder = this.getAttribute('placeholder') || '검색'; this.input.disabled = off(this); } });

// <jm-textfield name="room" label="이름" help="집에서 부르는 이름" maxlength="12" error="…">
var uid = 0;
define('jm-textfield', ['label', 'help', 'error', 'placeholder', 'maxlength', 'disabled'], { props: ['label', 'help', 'error'], extend: function (p) { Object.defineProperty(p, 'value', { get: function () { return this.input.value; }, set: function (v) { this.input.value = v; this.render(); } }); }, init: function () {
  var s = this, id = 'jm-f' + ++uid, i = s.input = el('input', { class: 'jm-input', id: id, type: s.getAttribute('type') || 'text', name: s.getAttribute('name'), value: s.getAttribute('value'), required: s.hasAttribute('required') ? '' : null, autocomplete: s.getAttribute('autocomplete'), 'aria-describedby': id + 'h' });
  s.removeAttribute('name'); s._l = el('label', { for: id }); s._h = el('span', { id: id + 'h', 'aria-live': 'polite' }); s._i = el('jm-icon', { name: 'alert', pitch: 1.8 }); s._n = el('span', { class: 'end', 'aria-hidden': 'true' });
  s.replaceChildren(el('div', { class: 'jm-field' }, [s._l, i, el('div', { class: 'jm-help' }, [s._i, s._h, s._n])])); i.addEventListener('input', function () { if (s.hasAttribute('error')) s.removeAttribute('error'); else s.render(); });
}, render: function () {
  var s = this, e = s.getAttribute('error'); if (e && s._was != null && s._was !== e) cue('error', s); s._was = e || ''; var m = s.getAttribute('maxlength'), i = s.input; s._l.textContent = s.getAttribute('label') || ''; i.placeholder = s.getAttribute('placeholder') || ''; if (m > 0) i.maxLength = +m; else m = 0; i.disabled = off(s);
  if (e) i.setAttribute('aria-invalid', 'true'); else i.removeAttribute('aria-invalid'); s._i.hidden = !e; s._h.classList.toggle('jm-error', !!e); if (s._h.textContent !== (e || s.getAttribute('help') || '')) s._h.textContent = e || s.getAttribute('help') || ''; s._n.textContent = m ? i.value.length + ' / ' + m : '';
} });

/* ── 움직임과 화면 부품 ── */

// <jm-countdown seconds="90">  start(초), pause(), resume(), 'finish' 이벤트
define('jm-countdown', ['seconds', 'radius'], { stop: halt, extend: function (p) {
  p.left = function () { return this.counting ? Math.max(0, this._end - Date.now()) : this._left; };
  Object.defineProperty(p, 'remaining', { get: function () { return Math.ceil(this.left() / 1000); } });
  p.start = function (sec) { this._all = this._left = Math.max(1, sec || this.num('seconds', 60)) * 1000; this.counting = false; this.resume(); };
  p.resume = function () { if (this.counting || this._left <= 0) return; this._end = Date.now() + this._left; this.counting = true; this.go(); };
  p.pause = function () { this._left = this.left(); this.counting = false; halt.call(this); this.paint(); };
  p.go = function () { var s = this; if (s.counting) every(s, 50, function () { s.paint(); if (s.left() <= 0) { s._left = 0; s.counting = false; halt.call(s); s.paint(); fire(s, 'finish'); } }, true); };
  p.paint = function () { var n1 = this.remaining, t = n1 >= 60 ? (n1 / 60 | 0) + ':' + two(n1 % 60) : String(n1); draw(this, shapes.countdown(this.left() / this._all, t, this.num('radius', 14)), this.num('pitch', 7)); if (this._s !== t) { this._s = t; this.setAttribute('aria-label', (n1 / 60 | 0) + '분 ' + n1 % 60 + '초 남음'); } };
}, render: function () { var v = this.num('seconds', 60); if (this._v !== v) { this._v = v; this._all = this._left = v * 1000; this.counting = false; } this.setAttribute('role', 'timer'); this.paint(); this.go(); } });

// <jm-voice state="listening">  idle listening thinking speaking, voice.push(0~1)
define('jm-voice', ['state', 'cols', 'rows'], { props: ['state'], stop: halt, extend: function (p) {
  p.push = function (v) { this._loud = Math.max(this._loud || 0, lim(+v, 0, 1)); if (calm.matches) { this._lv.fill(this._loud); this._loud = 0; this.paint(); } };
  p.paint = function () { var k = this.getAttribute('state') || 'idle', c = this.num('cols', 21), r = this.num('rows', 13) | 1; draw(this, k === 'thinking' ? shapes.voiceThinking(c, r, this._f) : k === 'listening' || k === 'speaking' ? shapes.voice(this._lv, r, k === 'speaking') : shapes.voiceIdle(c, r), this.num('pitch', 6)); };
}, render: function () {
  var s = this, k = s.getAttribute('state') || 'idle', c = s.num('cols', 21), i = ['idle', 'listening', 'thinking', 'speaking'].indexOf(k); if (s._was != null && s._was !== k) { if (k === 'listening') cue('listen', s); else if (s._was === 'listening') cue('listen_end', s); } s._was = k; if (s._k !== k + c) { s._k = k + c; s._lv = new Array(c).fill(0); s._loud = 0; s._f = 0; }
  s.paint(); s.setAttribute('role', 'status'); s.setAttribute('aria-label', ['대기 중', '듣는 중', '생각하는 중', '말하는 중'][i] || '');
  if (i > 0) every(s, 60, function () { s._f++; var l = s._lv, m = l.length >> 1, j; for (j = l.length - 1; j > m; j--) l[j] = l[j - 1] * .94; for (j = 0; j < m; j++) l[j] = l[j + 1] * .94; l[m] = s._loud; s._loud *= .5; s.paint(); }); else halt.call(s);
} });

// <jm-pager count="5" value="2">  value는 소수도 됩니다(넘기는 중간)
define('jm-pager', ['count', 'value'], { props: ['value'], render: function () { var c = this.num('count', 3), v = lim(this.num('value', 0), 0, c - 1); draw(this, shapes.pager(c, v), this.num('pitch', 7)); this.label(c + '쪽 중 ' + (Math.round(v) + 1) + '쪽'); } });
// <jm-skeleton cols="40" rows="3">
define('jm-skeleton', ['cols', 'rows'], { stop: halt, render: function () { var s = this; function f() { draw(s, shapes.skeleton(s.num('cols', 40), s.num('rows', 3), s._f || 0), s.num('pitch', 7)); } f(); s.label('불러오는 중'); every(s, 45, function () { s._f = (s._f || 0) + 1; draw(s, shapes.skeleton(s.num('cols', 40), s.num('rows', 3), s._f), s.num('pitch', 7)); }); } });

// <jm-image src="photo.jpg" alt="언덕" cols="64">  다른 사이트의 사진은 그 서버가 허락해야(CORS) 점으로 바꿀 수 있고, 안 되면 원본을 보여 줍니다
define('jm-image', ['src', 'cols', 'alt'], { props: ['src'], stop: function () { themed.delete(this); }, extend: function (p) {
  /** img, canvas, video 등 그릴 수 있는 것을 바로 넘깁니다 */
  p.show = function (source) { this._img = source; this._lv = null; this.render(); };
  p.levels = function () {
    var g = this._img, w = g.naturalWidth || g.videoWidth || g.width, h = g.naturalHeight || g.videoHeight || g.height, c = lim(this.num('cols', 48), 8, 160), r = Math.max(1, Math.round(c * h / w)), cv = document.createElement('canvas'), x;
    // 절반씩 줄여야 가는 선이 사라지지 않습니다
    var cw = Math.max(c, Math.min(w, 1600)), ch = Math.max(r, Math.round(cw * h / w)); cv.width = cw; cv.height = ch; cv.getContext('2d', { willReadFrequently: true }).drawImage(g, 0, 0, cw, ch);
    while (cw > c * 2 && ch > r * 2) { var n2 = document.createElement('canvas'); n2.width = cw = cw >> 1; n2.height = ch = ch >> 1; n2.getContext('2d').drawImage(cv, 0, 0, cw, ch); cv = n2; }
    var f = document.createElement('canvas'); f.width = c; f.height = r; x = f.getContext('2d'); x.imageSmoothingQuality = 'high'; x.drawImage(cv, 0, 0, c, r); this._lv = { c: c, r: r, px: x.getImageData(0, 0, c, r).data };
  };
}, render: function () {
  var s = this, src = s.getAttribute('src'); themed.add(s); s.setAttribute('role', 'img'); s.setAttribute('aria-label', s.getAttribute('alt') || '');
  if (src && s._src !== src) { s._src = src; s._lv = s._img = null; var i = new Image(); i.crossOrigin = 'anonymous'; i.onload = function () { if (s._src === src) s.show(i); }; i.onerror = function () { if (s._src === src) s.replaceChildren(el('img', { src: src, alt: '' })); }; i.src = src; return; }
  if (!s._img) return; var c = lim(s.num('cols', 48), 8, 160); if (!s._lv || s._lv.c !== c) try { s.levels(); } catch (x) { s.replaceChildren(el('img', { src: src || '', alt: '' })); return; }
  var L = s._lv, bright = onDark(s), v = [], k; for (k = 0; k < L.c * L.r; k++) { var g = (.2126 * L.px[k * 4] + .7152 * L.px[k * 4 + 1] + .0722 * L.px[k * 4 + 2]) / 255; v.push((bright ? g : 1 - g) * L.px[k * 4 + 3] / 255); }
  var q = v.slice().sort(function (a, b) { return a - b; }), lo = q[q.length * .02 | 0], sp = Math.max(.08, q[(q.length - 1) * .98 | 0] - lo), P = 12, cv = s._cv || (s._cv = document.createElement('canvas')), css = getComputedStyle(s), x2; cv.width = L.c * P; cv.height = L.r * P; x2 = cv.getContext('2d');
  [0, 1].forEach(function (on) { x2.fillStyle = css.getPropertyValue(on ? '--jm-dot-on' : '--jm-dot-off').trim(); x2.beginPath(); v.forEach(function (y, i) { var l = Math.sqrt(lim((y - lo) / sp, 0, 1)); if ((l > .02) !== !!on) return; var cx = (i % L.c + .5) * P, cy = ((i / L.c | 0) + .5) * P, r = P * (on ? .2 + .72 * l : .2) / 2; x2.moveTo(cx + r, cy); x2.arc(cx, cy, r, 0, 7); }); x2.fill(); });
  if (cv.parentNode !== s) s.replaceChildren(cv);
} });

// <jm-refresh>스크롤되는 내용</jm-refresh>  맨 위에서 당기면 'refresh' 이벤트, 끝나면 done(). 마우스만 쓰는 사람을 위해 새로고침 버튼도 두세요
define('jm-refresh', [], { stop: halt, extend: function (p) {
  p.pull = function (y, slow) { this.style.setProperty('--pull', y + 'px'); this.classList.toggle('jm-slow', !!slow); this._hd.style.opacity = lim(y / 72, 0, 1); };
  p.start = function () { var s = this, f = 0; if (s.busy) return; s.busy = true; s.setAttribute('aria-busy', 'true'); s.pull(72, true); every(s, 90, function () { f = (f + 1) % 9; draw(s._hd, { w: 5, h: 5, off: gridDots(5, 5).filter(function (d) { return (f - d[0] - d[1] + 18) % 9 > 2; }), dim: gridDots(5, 5).filter(function (d) { return (f - d[0] - d[1] + 18) % 9 === 2; }), on: gridDots(5, 5).filter(function (d) { return (f - d[0] - d[1] + 18) % 9 === 1; }), sky: gridDots(5, 5).filter(function (d) { return (f - d[0] - d[1] + 18) % 9 === 0; }) }, 6); }); fire(s, 'refresh'); };
  p.done = function () { this.busy = false; halt.call(this); this.removeAttribute('aria-busy'); this.pull(0, true); };
}, init: function () {
  var s = this, y0 = null, x0, on = false; s._hd = el('div', { class: 'jm-refresh__head', 'aria-hidden': 'true' }); s.prepend(s._hd); draw(s._hd, shapes.pull(0), 6);
  s.addEventListener('touchstart', function (e) { y0 = s.busy || s.scrollTop > 0 || e.touches.length > 1 ? null : e.touches[0].clientY; x0 = e.touches[0].clientX; on = false; }, { passive: true });
  s.addEventListener('touchmove', function (e) {
    if (y0 === null) return; var d = e.touches[0].clientY - y0; if (!on) { if (d < 8 || d < Math.abs(e.touches[0].clientX - x0) || s.scrollTop > 0) { if (d < -8) y0 = null; return; } on = true; y0 += d; d = 0; }
    e.preventDefault(); var raw = Math.max(0, d), y = 115 * (1 - 1 / (raw / 115 + 1)); s._y = y; s.pull(y); draw(s._hd, shapes.pull(y / 72), 6);
  }, { passive: false });
  ['touchend', 'touchcancel'].forEach(function (t) { s.addEventListener(t, function () { if (!on) return; on = false; y0 = null; if (s._y >= 72 && t === 'touchend') s.start(); else s.pull(0, true); }); });
}, render: function () {} });

// <jm-tabbar variant="pill" items="홈,검색,나" icons="home,search,user" selected="0" badge="2" action="plus" action-label="새로 만들기">
//   variant: bar, pill, line, center, ring, rail(옆에 세우기). hrefs="…"를 주면 링크가 됩니다. 'change'(detail.index), 'action' 이벤트
define('jm-tabbar', ['items', 'icons', 'selected', 'badge', 'variant', 'hrefs', 'action'], { props: ['selected', 'badge'], extend: function (p) {
  p.mark = function () { // 점줄의 하늘색 다섯 점, 고리
    var s = this, v = s._var, b = s._b[s._i]; if (!b) return; if (v !== 'line' && v !== 'rail') return; var up = v === 'rail', a = b.getBoundingClientRect(), o = s.getBoundingClientRect(), mid = up ? a.top - o.top + a.height / 2 : a.left - o.left + a.width / 2, len = up ? o.height : o.width, st = (len % 8) / 2; if (!len) return;
    function put(m) { s._m.style[up ? 'top' : 'left'] = st + Math.round((m - 20 - st) / 8) * 8 + 'px'; } s.style.setProperty('--shift', st + 'px'); var from = s._mid == null ? mid : s._mid; s._mid = mid; if (from === mid || !s._go) { put(mid); return; } s._go = false; tween(s, 280, function (k) { put(from + (mid - from) * (1 - Math.pow(1 - k, 3))); });
  };
}, stop: function () { if (this._ro) this._ro.disconnect(); this._ro = null; }, init: function () {
  var s = this; s._m = el('span', { class: 'jm-tabbar__mark', 'aria-hidden': 'true' }); s.setAttribute('role', 'navigation'); if (!s.hasAttribute('aria-label')) s.setAttribute('aria-label', '주 메뉴');
  s.addEventListener('click', function (e) { if (e.target.closest('.jm-tabbar__action')) { fire(s, 'action'); return; } var b = e.target.closest('.jm-tabbar__item'), i = s._b.indexOf(b); if (i < 0 || i === s._i) return; if (!fire(s, 'change', { index: i, label: words(s, 'items')[i] })) return; if (!b.href) { s._go = true; s.selected = i; } });
}, render: function () {
  var s = this, it = words(s, 'items'), ic = words(s, 'icons'), hr = words(s, 'hrefs'), v = s.getAttribute('variant') || 'bar', bad = s.list('badge'), act = v === 'center' && s.getAttribute('action'), key = [it, ic, hr, v, act].join('|'); s._var = v; s._i = lim(s.num('selected', 0), 0, Math.max(0, it.length - 1));
  if (s._key !== key) {
    s._key = key; s._mid = null; s.dataset.variant = v; var half = Math.ceil(it.length / 2);
    s._b = it.map(function (t, i) { return el(hr[i] ? 'a' : 'button', { class: 'jm-tabbar__item', type: hr[i] ? null : 'button', href: hr[i] }, [el('span', { class: 'jm-tabbar__icon' }, [el('jm-icon', { name: ic[i] || 'home', pitch: 2.5 })]), el('span', { class: 'jm-tabbar__text' }, [t])]); });
    var kids = s._b.slice(); if (act) kids.splice(half, 0, el('span', { class: 'jm-tabbar__seat' }, [el('span', { class: 'jm-tabbar__notch', 'aria-hidden': 'true' }), el('button', { type: 'button', class: 'jm-tabbar__action', 'aria-label': s.getAttribute('action-label') || '더하기' }, [el('jm-icon', { name: act, pitch: 2.8 })])]));
    s.replaceChildren.apply(s, kids.concat(s._m));
    if (v === 'ring') s._b.forEach(function (b) { var g = el('span', { class: 'jm-tabbar__ring', 'aria-hidden': 'true' }); b.prepend(g); });
    if (act) { var nt = s.querySelector('.jm-tabbar__notch'), d = []; for (var i = 0; i < 17; i++) { var a = i / 16 * Math.PI; d.push('M' + n(42 - Math.cos(a) * 38) + ' ' + n(4 + Math.sin(a) * 38) + 'h.01'); } nt.innerHTML = '<svg width="84" height="50" viewBox="0 0 84 50"><circle cx="42" cy="4" r="38"></circle><path class="jm-dot-ctl" stroke-width="4" d="' + d.join('') + '"></path></svg>'; }
    if (s._ro) s._ro.disconnect(); if (typeof ResizeObserver !== 'undefined') { s._ro = new ResizeObserver(function () { s.mark(); }); s._ro.observe(s); }
  } else if (!s._ro && typeof ResizeObserver !== 'undefined') { s._ro = new ResizeObserver(function () { s.mark(); }); s._ro.observe(s); }
  s._b.forEach(function (b, i) {
    var on = i === s._i, dot = bad.indexOf(i) >= 0; if (on) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current'); b.classList.toggle('jm-new', dot); b.setAttribute('aria-label', it[i] + (dot ? ', 새 소식 있음' : ''));
    if (v === 'ring') { var g = b.firstChild; if (!on) { g.textContent = ''; g._svg = null; } else if (!g._svg) { g.isConnected; tween(g, 280, function (k) { var o = { w: 13, h: 13, on: [], sky: [] }; for (var j = 0; j < Math.round(24 * k); j++) { var t = j / 12 * Math.PI; o.sky.push([6 + Math.sin(t) * 6, 6 - Math.cos(t) * 6]); } draw(g, o, 4, .92); }); } }
  }); s.mark();
} });

// <jm-item icon="wifi" label="와이파이" help="…" value="우리집" arrow>  또는 switch checked. href를 주면 링크처럼 동작합니다
define('jm-item', ['icon', 'label', 'help', 'value', 'checked', 'arrow', 'switch', 'href', 'disabled'], { props: ['label', 'help', 'value'], extend: function (p) { Object.defineProperty(p, 'checked', { get: function () { return !!this._sw && this._sw.checked; }, set: function (v) { this.toggleAttribute('checked', !!v); } }); }, init: function () {
  var s = this; s.addEventListener('click', function (e) { if (s._sw && !off(s) && !s._sw.contains(e.target)) { s._sw.click(); } }); s.addEventListener('change', function (e) { if (e.target === s._sw) { s._own = true; s.toggleAttribute('checked', s._sw.checked); s._own = false; } });
}, render: function () {
  var s = this; if (s._own) return; var g = function (a) { return s.getAttribute(a); }, h = g('href'), kids = [];
  if (g('icon')) kids.push(el('jm-icon', { name: g('icon'), pitch: 2.4 })); kids.push(el('span', { class: 'jm-row__main' }, [g('label') || ''].concat(g('help') ? [el('span', { class: 'jm-caption' }, [g('help')])] : []))); if (g('value')) kids.push(el('span', { class: 'jm-caption' }, [g('value')]));
  s._sw = s.hasAttribute('switch') ? el('jm-switch', { checked: s.hasAttribute('checked') ? '' : null, name: g('name'), disabled: off(s) ? '' : null, 'aria-label': (g('label') || '') + (g('help') ? ', ' + g('help') : '') }) : null; if (s._sw) kids.push(s._sw); else if (s.hasAttribute('arrow')) kids.push(el('jm-icon', { name: 'forward', pitch: 2.4, class: 'jm-item__arrow' }));
  s.replaceChildren(h ? el('a', { class: 'jm-item__row', href: h }, kids) : s._sw ? el('div', { class: 'jm-item__row' }, kids) : s.hasAttribute('arrow') ? el('button', { type: 'button', class: 'jm-item__row' }, kids) : el('div', { class: 'jm-item__row' }, kids));
} });

// <jm-player label="새벽 산책" artist="예시 음악가" value="0.4" playing>  'toggle'(detail.playing), 'next' 이벤트
define('jm-player', ['label', 'artist', 'value', 'playing'], { props: ['label', 'artist', 'value'], extend: function (p) { Object.defineProperty(p, 'playing', { get: function () { return this.hasAttribute('playing'); }, set: function (v) { this.toggleAttribute('playing', !!v); } }); }, init: function () {
  var s = this; s._w = el('jm-playing', {}); s._l = el('span', { class: 'jm-label' }); s._a = el('span', { class: 'jm-caption' }); s._b = iconBtn('play', '재생', 'jm-plain'); s._m = el('jm-meter', { cols: 44, max: 1, value: 0, 'aria-label': '재생 위치' }); var nx = iconBtn('next', '다음 곡', 'jm-plain');
  s._b.onclick = function () { s.playing = !s.playing; fire(s, 'toggle', { playing: s.playing }); }; nx.onclick = function () { fire(s, 'next'); }; s.replaceChildren(el('div', { class: 'jm-player__top' }, [s._w, el('span', { class: 'jm-player__text' }, [s._l, s._a]), s._b, nx]), s._m);
}, render: function () { var on = this.playing, i = this._b.firstChild; this._l.textContent = this.getAttribute('label') || ''; this._a.textContent = this.getAttribute('artist') || ''; this._w.toggleAttribute('paused', !on); if (i.getAttribute('name') !== (on ? 'pause' : 'play')) i.setAttribute('name', on ? 'pause' : 'play'); this._b.setAttribute('aria-label', on ? '멈춤' : '재생'); this._m.setAttribute('value', lim(this.num('value', 0), 0, 1)); } });

/** 점으로 덮었다가 걷어 내는 화면 전환. Jeom.transition(() => 바꾸기(), { style: 'wipe' | 'circle' | 'scatter', target: 요소, time: 560 }) */
Jeom.transition = function (swap, o) {
  o = o || {}; if (o.sound !== false) cue(o.sound || 'swipe', o.target); var t = o.target, b = t ? t.getBoundingClientRect() : { left: 0, top: 0, width: innerWidth, height: innerHeight };
  if (calm.matches || document.hidden || !b.width || !b.height) { swap(); return Promise.resolve(); }
  var cv = document.createElement('canvas'), k = Math.min(2, devicePixelRatio || 1), c = Math.max(1, Math.round(b.width / 14)), p = b.width / c, r = Math.ceil(b.height / p), st = { scatter: 0, wipe: 1, circle: 2 }[o.style || 'wipe'], ord = gridDots(c, r).map(function (d) { return shapes.cover(st, d[0], d[1], c, r); }), x, done = false, ms = o.time || 560;
  cv.className = 'jm-cover'; cv.width = b.width * k; cv.height = b.height * k; cv.style.cssText = 'left:' + b.left + 'px;top:' + b.top + 'px;width:' + b.width + 'px;height:' + b.height + 'px'; x = cv.getContext('2d'); x.scale(k, k); x.fillStyle = o.color || getComputedStyle(t || document.body).getPropertyValue('--jm-dot-dim').trim() || '#3F6A87'; document.body.appendChild(cv);
  return new Promise(function (ok) {
    var t0 = performance.now(); function change() { if (!done) { done = true; try { swap(); } catch (e) { cv.remove(); throw e; } } }
    // 탭이 가려져 그림이 멈춰도 화면은 반드시 바뀝니다
    var safe = setTimeout(function () { change(); cv.remove(); ok(); }, ms * 2 + 400);
    (function f() { var a = Math.min(2, (performance.now() - t0) / ms * 2); if (a >= 1) change(); x.clearRect(0, 0, b.width, b.height); x.beginPath(); ord.forEach(function (q, i) { var g = lim(((a < 1 ? a : a - 1) - q * .66) / .34, 0, 1); if (a >= 1) g = 1 - g; if (g <= 0) return; var cx = (i % c + .5) * p, cy = ((i / c | 0) + .5) * p, rr = p * .725 * g; x.moveTo(cx + rr, cy); x.arc(cx, cy, rr, 0, 7); }); x.fill(); if (a < 2) requestAnimationFrame(f); else { clearTimeout(safe); cv.remove(); ok(); } })();
  });
};

/** 버튼이 있는 안내. Jeom.snack('메일을 보관했어요', { icon: 'mail', action: '되돌리기', onAction: fn }) */
Jeom.snack = function (text, o) {
  o = o || {}; var old = document.querySelector('.jm-snack'); if (old) old.remove(); var b = el('div', { class: 'jm-snack', role: 'status' }), t, bar = Array.from(document.querySelectorAll('jm-tabbar:not([variant=rail])')).find(function (n1) { var r = n1.getBoundingClientRect(); return r.height && Math.abs(r.bottom - innerHeight) < 30 && getComputedStyle(n1).position !== 'static'; });
  if (o.icon) b.append(el('jm-icon', { name: o.icon, pitch: 2.2 })); var m = el('span', { class: 'jm-snack__text' }); b.append(m); if (o.action) { var a = el('button', { type: 'button' }, [o.action]); a.onclick = function () { close(); if (o.onAction) o.onAction(); }; b.append(a); }
  function close() { clearTimeout(t); b.remove(); } function wait() { clearTimeout(t); t = setTimeout(close, o.time || (o.action ? 8000 : 4000)); }
  if (bar) b.style.bottom = innerHeight - bar.getBoundingClientRect().top + 12 + 'px'; document.body.appendChild(b); m.textContent = text; note(o, b); b.addEventListener('pointerenter', function () { clearTimeout(t); }); b.addEventListener('pointerleave', wait); b.addEventListener('focusin', function () { clearTimeout(t); }); b.addEventListener('focusout', wait); wait(); return { close: close, element: b };
};

/** 확인 창. const ok = await Jeom.confirm({ icon: 'trash', title: '지울까요?', message: '되돌릴 수 없습니다', action: '지우기' }) */
Jeom.confirm = function (o) {
  o = o || {}; var id = 'jm-d' + ++uid, d = el('dialog', { class: 'jm-dialog', 'aria-labelledby': id }), no = el('button', { type: 'button', class: 'jm-btn jm-btn--line' }, [o.cancel || '취소']), yes = el('button', { type: 'button', class: 'jm-btn' }, [o.action || '확인']);
  if (o.icon) d.append(el('jm-icon', { name: o.icon, pitch: 4 })); d.append(el('h2', { class: 'jm-subtitle', id: id, style: o.icon ? 'margin-top:18px' : null }, [o.title || ''])); if (o.message) d.append(el('p', { class: 'jm-dialog__message' }, [o.message])); d.append(el('div', { class: 'jm-dialog__foot' }, [no, yes])); document.body.append(d);
  return new Promise(function (ok) { var r = false; yes.onclick = function () { r = true; d.close(); }; no.onclick = function () { d.close(); }; d.addEventListener('close', function () { d.remove(); ok(r); }); d.showModal(); if (o.sound !== false) cue(o.sound || 'warn', d); });
};

/** 모양을 canvas에 그립니다. 공유 이미지, 파비콘, 알림 아이콘처럼 요소를 못 쓰는 곳에. Jeom.image(Jeom.shapes.battery(.6), { pitch: 8 }).toDataURL() */
Jeom.image = function (shape, o) {
  o = o || {}; var p = o.pitch || 8, cv = document.createElement('canvas'), x = cv.getContext('2d'), css = getComputedStyle(document.body), V = { off: '--jm-dot-off', ctl: '--jm-control', dim: '--jm-dot-dim', on: '--jm-dot-on', sky: '--jm-accent' }, c = o.colors || {}; cv.width = Math.ceil(shape.w * p); cv.height = Math.ceil(shape.h * p);
  if (o.background) { x.fillStyle = o.background; x.fillRect(0, 0, cv.width, cv.height); } if (shape.dots) shape = { on: shape.dots }; // layout()과 icon()의 결과도 됩니다
  LAYERS.forEach(function (l) { x.fillStyle = c[l] || css.getPropertyValue(V[l]).trim(); x.beginPath(); (shape[l] || []).forEach(function (d) { var a = (d[0] + .5) * p, b = (d[1] + .5) * p, r = p * (o.ratio || .72) / 2; x.moveTo(a + r, b); x.arc(a, b, r, 0, 7); }); x.fill(); }); return cv;
};
// 빠른 설정 타일: <button class="jm-tile" aria-pressed="true">
document.addEventListener('click', function (e) { var b = e.target.closest && e.target.closest('button.jm-tile[aria-pressed]'); if (b) { b.setAttribute('aria-pressed', String(b.getAttribute('aria-pressed') !== 'true')); b.dispatchEvent(new Event('change', { bubbles: true })); } });
/*</3.0 elements>*/
})(typeof window !== 'undefined' ? window : globalThis);
