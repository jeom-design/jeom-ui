/*! JEOM UI 2.0 — 도트 매트릭스 컴포넌트. 의존성 없음.
SPDX-License-Identifier: MIT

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
var ICONS = /*ICONS*/{"home": "0100280440821010820920920fe", "search": "070088104104104088074002001", "bell": "01007c0820820820821ff000038", "heart": "0000c61ef1ff1ff0fe07c038010", "play": "0800e00f80fe0ff0fe0f80e0080", "pause": "0000ee0ee0ee0ee0ee0ee0ee000", "plus": "0000100100100fe010010010000", "minus": "0000000000000fe000000000000", "check": "000001002104088050020000000", "close": "000082044028010028044082000", "arrow": "0100080040021ff002004008010", "sun": "01008203807c17d07c038082010", "rain": "0380440821010fe000092000048", "moon": "0380600c00c00c00e107e03c000", "music": "03f0210210210210e71ef0c6000", "wifi": "00007c082139044000010000000", "battery": "0001fe10217b17b17b1021fe000", "user": "03804404403800007c082101101", "settings": "00006019f06000000c1f300c000", "alert": "0100280280440540920821111ff", "camera": "0000701ff1391451451391ff000", "mic": "0380380380380ba08207c01007c", "chart": "0000060060360361b61b61b6000", "star": "0100100381ff0fe07c07c0c6082", "calendar": "0821ff1011ff1011551011511ff", "mail": "0001ff1831451291111011ff000", "lock": "07c0820821ff1011111111011ff", "trash": "0381ff0000fe0aa0aa0aa0aa0fe", "download": "0100100100920540380100001ff", "share": "0060060180c00c0018006006000", "pin": "07c082092082044044028010000", "eye": "00000007c08211108207c000000", "folder": "0000f010f1011011011011ff000", "phone": "07c04404404404404404405407c", "refresh": "07d0831071001010011c118217c", "up": "010038054092111010010010010", "menu": "0001ff0000001ff0000001ff000", "more": "0000000000db0db000000000000", "down": "000000101082044028010000000", "back": "008010020040080040020010008", "forward": "020010008004002004008010020", "next": "0820c20e20f20fa0f20e20c2082", "prev": "08208608e09e0be09e08e086082", "cloud": "0000380460c11011010fe000000", "snow": "0100540380921ff092038054010", "storm": "0380460810ff00001803c018010", "wind": "0000180041f80001fe001006000", "umbrella": "01007c0fe1ff010010010050020", "drop": "010010028044082082082044038", "temp": "03802802803803807c0fe0fe07c", "fire": "0100180380bc0de0fe0c6044038", "stop": "0000fe0fe0fe0fe0fe0fe0fe000", "record": "07c08213917d17d17d13908207c", "volume": "0200641e21e91e91e91e2064020", "mute": "0200601e01ea1e41ea1e0060020", "image": "1ff10114110510b1511a11011ff", "video": "0001fc1051071071071051fc000", "headphone": "07c0821011011831c71c7183000", "shuffle": "00000218704a03004a187002000", "repeat": "0040fe1041011011010410fe040", "chat": "0001ff1011551011ff060040000", "call": "1801c01c00c00c006603f01f006", "send": "1801601181061ff106118160180", "link": "0000000ee1011391010ee000000", "users": "0c61291290c60000ee111111000", "smile": "07c08212912910114513908207c", "laptop": "0000fe0820820820820fe0001ff", "monitor": "1ff1011011011011ff01001007c", "watch": "03803807c09209a08207c038038", "bluetooth": "000044082129155129082044000", "cpu": "0540fe1830ba1bb0ba1830fe054", "plug": "0440440fe082082044038010010", "bulb": "07c082082082044028038000038", "key": "0000000e011011f1120e2000000", "speaker": "0fe0920820ba0c60d60c60ba0fe", "printer": "07c0441ff1011051ff04404407c", "game": "0000fe1211751211390c6000000", "keyboard": "0000001ff1551011551391ff000", "car": "00007c0820821ff1451ff0c6000", "bus": "0fe1011ff1111111ff1451ff0c6", "train": "07c0fe0920920fe0c60fe044082", "plane": "01001003807c1ff010010038044", "flag": "0fe0fc0f80fc0fe080080080080", "compass": "07c08210511913913114108207c", "building": "0fe0820aa0820aa0820920921ff", "store": "0fe1ff1550aa0820ba0aa0aa0fe", "cart": "1800ff08108104207e000066066", "bag": "0380441ff1451011011011011ff", "card": "0001ff1011ff1ff1011611ff000", "gift": "0c60aa1ff1111ff0920920920fe", "coffee": "0480480001fc107105107088070", "food": "1531551551f5047041041041041", "pill": "0000000fe1f11f11f10fe000000", "dumbbell": "0000000821831ff183082000000", "bed": "00010010016017f1ff101101000", "book": "0001c71291111111111d7038000", "tree": "01003807c03807c0fe1ff010010", "leaf": "0070190210490520620440b8100", "cat": "10118317d10114510111108207c", "clock": "07c09211111111d10110108207c", "alarm": "18317d08211111111910108217d", "timer": "1ff0820fe07c0380540ba0fe1ff", "edit": "00200700e0140280500a00c0100", "copy": "07f0411fd1051051051071041fc", "save": "1fe14917910117d1451451451ff", "filter": "1ff101082044028028028030020", "upload": "0100380540920100100100001ff", "undo": "0400801fc08204100100100207c", "open": "1ef1031051091101011011011ff", "expand": "1c71011010000000001011011c7", "collapse": "0440441c70000000001c7044044", "scan": "1c71011010001ff0001011011c7", "arrow-left": "0100200400801ff080040020010", "arrow-down": "010010010010111092054038010", "eye-off": "10008007c0a211108a07c002001", "unlock": "07c0800801ff1011111111011ff", "info": "07c09210113111111113908207c", "help": "07c08213110911110111108207c", "code": "000000044092111092044000000", "terminal": "1ff10114112111112114d1011ff", "file": "0f808c08a08e0820ba0820ba0fe", "qr": "1d71451d70001550281c51521cb", "grid": "1ef1291291ef0001ef1291291ef", "list": "0001bf0000001bf0000001bf000", "bookmark": "0fe0820820820820820920aa0c6", "tag": "1f0108144102101082044028010", "trophy": "0fe1c71451c704403801001007c", "globe": "07c0921291ff1291ff12909207c", "zap": "01c0380700fe01c038070060040", "shield": "1ff101105109151121082044038", "like": "0180140241e71411411411421fe", "ai": "0100fe10114510117d1010fe000", "sparkle": "0200220770fa1fc0f8070020020", "up-small": "000000010028044082101000000"};

// 속이 찬 그림. 작게 쓸 때 점을 붙여 회색으로 뭉개지지 않게 합니다
var SOLID = ['play', 'pause', 'stop', 'next', 'prev', 'heart', 'star'];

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
    var a = (150 + 240 * i / (count - 1)) * Math.PI / 180, c = Math.cos(a), q = Math.sin(a);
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

var Jeom = {
  version: '2.0.0', RATIO: .72, SOLID: SOLID, icons: ICONS, layout: layout, icon: icon, path: path, grid: gridDots, rest: rest,
  bars: bars, meter: meter, line: line, ring: ring, heat: heat, knob: knob, gauge: gauge, avatar: avatar, wave: wave, rating: rating, pin: pin, marquee: marquee, check: check, range: range,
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
function define(name, attrs, proto) {
  class E extends HTMLElement {
    static get formAssociated() { return !!proto.form; }
    constructor() { super(); if (proto.form && this.attachInternals) this._in = this.attachInternals(); }
    get form() { return this._in ? this._in.form : null; }
    formDisabledCallback(d) { this._fd = d; if (this._ready) this.render(); }
    formResetCallback() { var s = this, i = s._init || {}; ['value', 'checked'].forEach(function (a) { if (i[a] == null) s.removeAttribute(a); else s.setAttribute(a, i[a]); }); }
    static get observedAttributes() { return attrs.concat('pitch'); }
    connectedCallback() { live.add(this); if (!this._ready) { this._ready = true; this._init = { value: this.getAttribute('value'), checked: this.getAttribute('checked') }; if (proto.init) proto.init.call(this); } this.render(); }
    disconnectedCallback() { live.delete(this); if (proto.stop) proto.stop.call(this); }
    attributeChangedCallback() { if (this._ready) this.render(); }
    num(a, d) { var v = parseFloat(this.getAttribute(a)); return isNaN(v) ? d : v; }
    list(a) { return (this.getAttribute(a) || '').split(',').filter(function (s) { return s.trim() !== ''; }).map(Number); }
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
  function set(v) { var lo = s.num('min', 0), hi = s.num('max', 100), st = s.num('step', 1); v = Math.min(hi, Math.max(lo, lo + Math.round((v - lo) / st) * st)); v = +v.toFixed(6); if (v !== s.num('value', 0)) { s.value = v; s.dispatchEvent(new Event('input', { bubbles: true })); return true; } }
  function at(e) { var r = s._svg.getBoundingClientRect(), lo = s.num('min', 0); set(lo + (e.clientX - r.left) / r.width * (s.num('max', 100) - lo)); }
  function done() { if (drag) { drag = false; s.dispatchEvent(new Event('change', { bubbles: true })); } }
  s.addEventListener('pointerdown', function (e) { if (off(s)) return; drag = true; s.setPointerCapture(e.pointerId); at(e); });
  s.addEventListener('pointermove', function (e) { if (drag) at(e); }); s.addEventListener('pointerup', done); s.addEventListener('pointercancel', done);
  s.addEventListener('keydown', function (e) {
    if (off(s)) return;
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
  function add(d) { var v = Math.min(s.num('max', 99), Math.max(s.num('min', 0), s.num('value', 0) + d * s.num('step', 1))); if (off(s) || v === s.num('value', 0)) return; s.value = v; tell(s); }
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
  t.appendChild(m); box.appendChild(t); setTimeout(function () { t.remove(); }, o.time || 3000); return t;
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
})(typeof window !== 'undefined' ? window : globalThis);
