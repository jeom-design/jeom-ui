/*! JEOM UI 3.0 사운드. jeom.js 다음에 넣습니다. 소리 파일은 sound/ 폴더에 있습니다.
    SPDX-FileCopyrightText: 2026 JEOM UI contributors | SPDX-License-Identifier: MIT

    Jeom.sound.enabled = true;          // 처음에는 꺼져 있습니다. 켜면 컴포넌트가 상황에 맞는 소리를 냅니다
    Jeom.sound.play('success');         // 직접 낼 때
    const bell = Jeom.sound.loop('ring_gori'); bell.stop();
    <button class="jm-btn" data-jm-sound="send">보내기</button>   다른 소리로
    <div data-jm-sound="off">…</div>                              이 안에서는 조용히
    <jm-switch data-jm-sound-toggle aria-label="효과음">          소리 설정 스위치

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
var Jeom = root.Jeom; if (!Jeom || typeof document === 'undefined') return;

var FX = 'tap tick hold key delete select limit pick drop open close swipe refresh on off success error warn like send receive lock unlock listen listen_end charge'.split(' ');
var LONG = 'noti_tok noti_jul noti_beonjim ring_gori ring_gyeokja ring_mulgyeol alarm_saebyeok alarm_maekbak alarm_yeoldusi'.split(' ');
// 한 번 조작에 소리는 하나만. 숫자가 큰 쪽이 남습니다
var RANK = { tap: 1, swipe: 2, select: 3, tick: 4, close: 5, open: 6 };
var KEY = 'jm-sound', here = document.currentScript && document.currentScript.src, local = location.protocol === 'file:';
var ctx = null, gain = null, ext = 'ogg', cache = {}, tags = {}, playing = new Set(), waiting = null, lastTick = 0, enabled = false, volume = 1;
try { enabled = localStorage.getItem(KEY) === '1'; } catch (x) { /* 저장이 막힌 곳 */ }
if (local) { var probe = document.createElement('audio'); if (!probe.canPlayType('audio/ogg; codecs=opus')) ext = 'wav'; }

function full(name) { name = String(name).replace(/^jeom_(fx_)?/, ''); if (FX.indexOf(name) >= 0) return 'jeom_fx_' + name; if (LONG.indexOf(name) >= 0) return 'jeom_' + name; console.warn('Jeom.sound: 없는 소리입니다: ' + name); return null; }
function url(id, e) { return Jeom.sound.path + e + '/' + id + '.' + e; }
function context() {
  if (!ctx) { ctx = new (root.AudioContext || root.webkitAudioContext)({ latencyHint: 'interactive' }); gain = ctx.createGain(); gain.gain.value = volume; gain.connect(ctx.destination); }
  if (ctx.state !== 'running') ctx.resume().catch(function () { /* 아직 누르기 전 */ });
  return ctx;
}
/** 파일을 받아 미리 풀어 둡니다. 오디오를 켜지 않고 풀 수 있어 첫 누름부터 바로 납니다 */
function get(id) {
  function read(e) {
    return fetch(url(id, e)).then(function (r) { if (!r.ok) throw new Error(r.status + ' ' + url(id, e)); return r.arrayBuffer(); }).then(function (b) {
      var o = new (root.OfflineAudioContext || root.webkitOfflineAudioContext)(1, 1, 48000); return new Promise(function (ok, no) { var p = o.decodeAudioData(b, ok, no); if (p && p.catch) p.catch(no); });
    });
  }
  return cache[id] || (cache[id] = read(ext).catch(function (x) { if (ext === 'wav') throw x; return read('wav').then(function (b) { ext = 'wav'; return b; }); }).catch(function (x) { delete cache[id]; throw x; })); // OGG를 못 읽는 브라우저는 WAV로
}

function start(id, o) {
  o = o || {}; var h = { name: id, stopped: false, stop: function () {} }, t0 = performance.now(), v = o.volume == null ? 1 : Math.max(0, Math.min(1, o.volume));
  function done() { if (h.stopped) return; h.stopped = true; playing.delete(h); if (o.onstop) o.onstop(); }
  playing.add(h);
  if (local) { // 파일을 더블클릭해 연 페이지에서는 fetch가 막혀 <audio>로 냅니다
    var set = tags[id] || (tags[id] = []), a = set.find(function (e) { return e.paused; }); if (!a) { a = new Audio(url(id, ext)); if (set.length < 6) set.push(a); }
    a.loop = !!o.loop; a.volume = v * volume; a.currentTime = 0; a.onended = done; h._v = v; h._a = a; h.stop = function () { a.pause(); done(); };
    Object.defineProperty(h, 'time', { get: function () { return h.stopped ? 0 : a.currentTime; } });
    h.ready = a.play().then(function () { return true; }, function () { done(); return false; }); return h;
  }
  h.stop = done; Object.defineProperty(h, 'time', { get: function () { return 0; }, configurable: true });
  h.ready = get(id).then(function (b) {
    // 효과음은 늦게 나느니 안 나는 편이 낫습니다
    if (h.stopped || (/_fx_/.test(id) && !o.force && performance.now() - t0 > 250)) { done(); return false; }
    var c = context(), s = c.createBufferSource(), g = c.createGain(), at = c.currentTime; s.buffer = b; s.loop = !!o.loop; g.gain.value = v; s.connect(g); g.connect(gain); s.onended = done; s.start();
    Object.defineProperty(h, 'time', { get: function () { return h.stopped ? 0 : (c.currentTime - at) % b.duration; } });
    h.stop = function () { if (h.stopped) return; g.gain.setTargetAtTime(0, c.currentTime, .015); s.stop(c.currentTime + .09); done(); }; return true;
  }, function () { done(); return false; });
  return h;
}
function flush() {
  var w = waiting; waiting = null; if (!w || !enabled || document.hidden) return;
  if (w.name === 'tick') { var t = performance.now(); if (t - lastTick < 28) return; lastTick = t; }
  start(full(w.name), { volume: w.name === 'tick' ? .6 : 1 });
}

Jeom.sound = {
  names: FX.concat(LONG),
  /** 소리 폴더. 이 파일 옆의 sound/가 기본입니다 */
  path: here ? here.replace(/[^/]*$/, 'sound/') : 'sound/',
  /** 상황별로 바꾸거나 끕니다. Jeom.sound.map.tap = false, Jeom.sound.map.success = 'like' */
  map: {},
  get enabled() { return enabled; },
  set enabled(v) { v = !!v; if (v !== enabled) { enabled = v; try { localStorage.setItem(KEY, v ? '1' : '0'); } catch (x) { /* 저장이 막힌 곳 */ } if (!v) waiting = null; sync(); document.dispatchEvent(new CustomEvent('jm-sound', { detail: { enabled: v } })); } if (v) this.load(); },
  get volume() { return volume; },
  set volume(v) { volume = Math.max(0, Math.min(1, +v || 0)); if (gain) gain.gain.value = volume; playing.forEach(function (h) { if (h._a) h._a.volume = h._v * volume; }); },
  /** 미리 받아 둡니다. 이름을 안 주면 효과음 전부(약 150KB) */
  load: function (names) { if (local) return Promise.resolve(); return Promise.all((names || FX).map(full).filter(Boolean).map(function (id) { return get(id).catch(function () { /* 다음에 다시 받습니다 */ }); })).then(function () {}); },
  /** 직접 냅니다. 소리 설정이 꺼져 있으면 내지 않습니다. { volume, force: true }로 설정과 상관없이 낼 수 있습니다 */
  play: function (name, o) { var id = full(name); if (!id || !(enabled || (o && o.force))) return { name: name, stopped: true, stop: function () {} }; waiting = null; quiet = true; setTimeout(function () { quiet = false; }); return start(id, o); },
  /** 멈출 때까지 되풀이합니다. 벨소리와 알람용이라 소리 설정과 상관없이 납니다 */
  loop: function (name, o) { var id = full(name); return id ? start(id, Object.assign({}, o, { loop: true, force: true })) : null; },
  stop: function () { Array.from(playing).forEach(function (h) { h.stop(); }); },
  /** 컴포넌트가 부릅니다. 같은 순간에 여러 번 불려도 하나만 납니다 */
  cue: function (name, h) {
    if (!enabled || quiet) return; var m = Jeom.sound.map[name], e = h && h.closest && h.closest('[data-jm-sound]'), own = e && e.getAttribute('data-jm-sound');
    if (own === 'off' || m === false) return; if (own) name = own; else if (m) name = m;
    var r = own ? 9 : RANK[name] || 8; if (waiting && waiting.rank >= r) return; if (!waiting) setTimeout(flush); waiting = { name: name, rank: r };
  }
};
var quiet = false, cue = Jeom.sound.cue;

function sync() { document.querySelectorAll('[data-jm-sound-toggle]').forEach(function (s) { if (s.checked !== enabled) s.checked = enabled; }); }
if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', sync); else sync();
root.addEventListener('storage', function (e) { if (e.key === KEY && (e.newValue === '1') !== enabled) { enabled = e.newValue === '1'; sync(); if (enabled) Jeom.sound.load(); } });
// 브라우저는 사용자가 한 번 누른 뒤에만 소리를 냅니다. 누르는 순간 미리 깨워 둡니다
['pointerdown', 'keydown'].forEach(function (t) { document.addEventListener(t, function () { if (enabled && !local) context(); }, { capture: true, passive: true }); });

/* 컴포넌트의 이벤트를 듣습니다. 이 이벤트들은 사람이 조작했을 때만 옵니다 */
var CHANGE = { 'jm-chips': 'select', 'jm-tabbar': 'select', 'jm-date': 'select' }, TICK = /^jm-(dial|slider|range|time|stepper|eq|editor)$/;
document.addEventListener('change', function (e) {
  var t = e.target, n = t.localName; if (!n) return;
  if (t.hasAttribute('data-jm-sound-toggle')) Jeom.sound.enabled = t.checked;
  if (t.matches('.jm-seg')) cue('select', t); else if (n === 'jm-switch') cue(t.checked ? 'on' : 'off', t); else if (n === 'jm-rating') cue(+t.value > 0 ? 'like' : 'off', t); else if (CHANGE[n]) cue(CHANGE[n], t);
  else if (t.matches('.jm-tile')) cue(t.getAttribute('aria-pressed') === 'true' ? 'on' : 'off', t); else if (t.matches('.jm-check input[type=checkbox]')) cue(t.checked ? 'on' : 'off', t); else if (t.matches('.jm-check input[type=radio], select.jm-input')) cue('select', t);
});
document.addEventListener('input', function (e) { if (TICK.test(e.target.localName)) cue('tick', e.target); });
document.addEventListener('confirm', function (e) { if (/^jm-(slide|hold)$/.test(e.target.localName)) cue('hold', e.target); });
document.addEventListener('refresh', function (e) { if (e.target.localName === 'jm-refresh') cue('refresh', e.target); });
document.addEventListener('close', function (e) { if (e.target.matches && e.target.matches('.jm-dialog, .jm-sheet')) cue('close', e.target); }, true);
document.addEventListener('click', function (e) {
  var t = e.target, b; if (!t.closest) return;
  if ((b = t.closest('summary')) && b.closest('.jm-menu, .jm-fold')) cue(b.parentNode.open ? 'close' : 'open', b);
  else if ((b = t.closest('[data-jm-open]'))) cue('open', b);
  else if ((b = t.closest('.jm-tabs [role=tab], .jm-chip, .jm-nav a, .jm-nav button, .jm-pages a, .jm-pages button')) && !b.closest('jm-chips')) cue('select', b);
  else if ((b = t.closest('.jm-btn, .jm-round, .jm-turn, .jm-plain, .jm-tabbar__action, :is(a, button).jm-item__row, [data-jm-sound]:is(a, button)'))) { if (!b.disabled && b.getAttribute('aria-disabled') !== 'true') cue('tap', b); }
});
if (enabled) Jeom.sound.load();
})(typeof window !== 'undefined' ? window : this);
