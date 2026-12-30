// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT
// JEOM Sound: 사운드를 악보에서 합성합니다. 외부 샘플과 라이브러리를 쓰지 않습니다.
// 실행: node sound/tools/build.mjs  →  web/sound/wav/*.wav, web/sound/score.js
import { writeFileSync, mkdirSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const ROOT = new URL('../../web/sound/', import.meta.url);
const SR = 48000;
const STEP = 0.09;      // jm-loader가 한 칸 움직이는 시간
const FILL = 0.72;      // 점 지름 / 간격 = 음 길이 / 간격
const SKY = 86;         // 하늘색 점은 언제나 D6
const TAU = Math.PI * 2;
const hz = (m) => 440 * 2 ** ((m - 69) / 12);
const db = (x) => 10 ** (x / 20);

/* ───────── 음색 ───────── */

let seed = 1;
const noise = () => { seed = (seed * 16807) % 2147483647; return seed / 1073741823.5 - 1; };

class Mix {
  // loop면 끝을 넘친 울림이 처음으로 돌아와 이음매가 없습니다
  constructor(sec, loop) { this.n = Math.round(sec * SR); this.loop = loop; this.L = new Float64Array(this.n); this.R = new Float64Array(this.n); this.send = new Float64Array(this.n); }
  add(t, dur, pan, wet, fn) {
    const at = Math.round(t * SR), len = Math.round(dur * SR), a = (pan + 1) * Math.PI / 4, l = Math.cos(a) * Math.SQRT2, r = Math.sin(a) * Math.SQRT2;
    for (let i = 0; i < len; i++) {
      let k = at + i;
      if (k >= this.n) { if (!this.loop) break; k %= this.n; }
      const v = fn(i / SR), x = Array.isArray(v) ? v[0] : v, y = Array.isArray(v) ? v[1] : v;
      this.L[k] += x * l; this.R[k] += y * r; this.send[k] += (x + y) / 2 * wet;
    }
  }
}

const VOICE = {
  // 점: 둥근 말렛. 간격의 72%에서 멈춰 점 사이에 빈틈이 생깁니다
  dot(m, t, e) {
    const f = hz(e.n), gate = (e.g ?? 1) * STEP * FILL, tau = 0.2 * Math.sqrt(440 / f), v = e.v ?? .7;
    let ph = 0;
    m.add(t, gate + .22, e.p ?? 0, e.w ?? .22, (x) => {
      ph += TAU * f * (1 + .35 * Math.exp(-x / .0025)) / SR;
      const a = Math.min(1, x / .0015), rel = x < gate ? 1 : Math.exp(-(x - gate) / .032);
      const body = Math.sin(ph) * Math.exp(-x / tau) + .16 * Math.sin(2 * ph) * Math.exp(-x / (tau * .5));
      const wood = .2 * Math.sin(3.93 * ph) * Math.exp(-x / .03) + (f < 1500 ? .06 * Math.sin(9.1 * ph) * Math.exp(-x / .009) : 0);
      return v * a * rel * (body + wood + .1 * noise() * Math.exp(-x / .0018));
    });
  },
  // 하늘색 점: 유리 종. 이 음만 길게 울립니다
  sky(m, t, e) {
    const f = hz(SKY), v = (e.v ?? .7) * .8, ring = e.r ?? .42;
    const P = [[.5, .22, .8], [1, 1, 1], [2, .3, .6], [3.01, .16, .34], [5.42, .07, .12]];
    m.add(t, ring * 7, e.p ?? 0, .4, (x) => {
      const a = Math.min(1, x / .002); let l = 0, r = 0;
      for (const [k, g, d] of P) { const q = g * Math.exp(-x / (ring * d)); l += q * Math.sin(TAU * f * k * x * .9994); r += q * Math.sin(TAU * f * k * x * 1.0006); }
      return [v * a * l, v * a * r];
    });
  },
  // 꺼진 점: 겨우 들리는 자리 표시
  off(m, t, e) {
    const v = (e.v ?? 1) * .035;
    m.add(t, .02, e.p ?? 0, .1, (x) => v * Math.min(1, x / .0005) * Math.exp(-x / .0025) * (Math.sin(TAU * 2350 * x) + .5 * noise()));
  },
  // 낮은 받침음. 휴대폰 스피커에서도 들리도록 배음을 더합니다
  low(m, t, e) {
    const f = hz(e.n), gate = (e.g ?? 3) * STEP * FILL, v = (e.v ?? .5) * .6;
    m.add(t, gate + .3, 0, .08, (x) => v * Math.min(1, x / .004) * (x < gate ? 1 : Math.exp(-(x - gate) / .05)) * Math.exp(-x / .5)
      * (Math.sin(TAU * f * x) + .45 * Math.sin(TAU * 2 * f * x) + .2 * Math.sin(TAU * 3 * f * x) * Math.exp(-x / .15)));
  },
  // 물결 아래 깔리는 부드러운 화음
  pad(m, t, e) {
    const f = hz(e.n), len = e.g * STEP, v = (e.v ?? .5) * .16;
    m.add(t, len, e.p ?? 0, .35, (x) => { const a = Math.sin(Math.PI * x / len) ** 1.2; return [v * a * (Math.sin(TAU * f * x * .9985) + .25 * Math.sin(TAU * 2 * f * x)), v * a * (Math.sin(TAU * f * x * 1.0015) + .25 * Math.sin(TAU * 2.002 * f * x))]; });
  },
  // 알람용 신호음: 홀수 배음, 72%에서 또렷하게 끊깁니다
  beep(m, t, e) {
    const f = hz(e.n), gate = (e.g ?? 2) * STEP * FILL, v = (e.v ?? .7) * .62;
    m.add(t, gate + .05, e.p ?? 0, .12, (x) => {
      let s = 0; for (const [k, g] of [[1, 1], [2, .12], [3, .34], [5, .17], [7, .08]]) s += g * Math.sin(TAU * f * k * x);
      return v * Math.min(1, x / .003) * (x < gate ? 1 : Math.exp(-(x - gate) / .007)) * s;
    });
  },
};

/* ───────── 방: 짧고 어두운 잔향 ───────── */

function room(m, size, wet) {
  if (!wet) return;
  const out = [m.L, m.R], laps = m.loop ? 2 : 1;   // 두 바퀴째를 쓰면 잔향도 이음매가 없습니다
  out.forEach((ch, c) => {
    const combs = [1116, 1188, 1277, 1356, 1422, 1491].map((d) => ({ b: new Float64Array(Math.round((d + c * 23) * 1.088)), i: 0, s: 0 }));
    const alls = [556, 441, 341].map((d) => ({ b: new Float64Array(Math.round((d + c * 23) * 1.088)), i: 0 }));
    for (let lap = 0; lap < laps; lap++) for (let k = 0; k < m.n; k++) {
      let y = 0; const x = m.send[k];
      for (const q of combs) { const o = q.b[q.i]; q.s = o * .62 + q.s * .38; q.b[q.i] = x + q.s * size; q.i = (q.i + 1) % q.b.length; y += o; }
      for (const q of alls) { const o = q.b[q.i], z = y + o * .5; q.b[q.i] = z; q.i = (q.i + 1) % q.b.length; y = o - z * .5; }
      if (lap === laps - 1) ch[k] += y * wet * .25;
    }
  });
}

/* ───────── 악보 ───────── */

const ev = [];                                    // 지금 쓰는 악보
const put = (k, s, o = {}) => ev.push({ k, s, ...o });
const take = () => ev.splice(0).sort((a, b) => a.s - b.s);
const grid = (mask, from, every, on, offV) => [...mask].forEach((c, i) => c === '.' ? offV !== 0 && put('off', from + i * every, { v: offV ?? 1 }) : on(i, from + i * every));

function tok() { put('dot', 0, { n: 81, v: .75, g: 1.6 }); put('off', 1); put('sky', 2, { v: .8, r: .3 }); return take(); }

function jul() { [74, 78, 81, 83].forEach((n, i) => put('dot', i, { n, v: .5 + i * .09, p: -.45 + i * .25 })); put('sky', 4, { v: .8, p: .35, r: .32 }); return take(); }

function beonjim() {
  put('sky', 0, { v: .8, r: .34 });
  [[2, 81, -.3], [3, 78, .4], [5, 76, -.6], [8, 74, .75]].forEach(([s, n, p], i) => put('dot', s, { n, p, v: .6 * .74 ** i, g: 1.4, w: .3 + i * .1 }));
  [4, 6, 7].forEach((s) => put('off', s)); return take();
}

// 로고의 점 12개를 한 바퀴 돕니다. 점의 높이가 음높이, 좌우가 소리의 좌우입니다
function gori() {
  const D = [86, 83, 81, 78, 76, 74, 71, 74, 76, 78, 81, 83], G = [86, 83, 81, 79, 76, 74, 71, 74, 76, 79, 81, 83], A = [86, 83, 81, 76, 74, 71, 69, 71, 74, 76, 81, 83];
  [[D, 50, 'x..x..x..x..'], [D, 50, 'x.x.x.x.x.x.'], [G, 55, 'xxxxxxxxxxxx'], [A, 57, 'xxxxxxxxxxx.'], [D, 50, 'xx.xx.xx.xx.'], [D, 59, 'xx.xx.xx.xx.'], [G, 55, 'xxxxxxxxxxxx'], [A, 57, 'x.xx.xx.x...']].forEach(([c, b, mask], bar) => {
    const at = bar * 24;
    grid(mask, at, 2, (i, s) => i ? put('dot', s, { n: c[i], v: i % 3 ? .46 : .64, g: 1.8, p: .7 * Math.sin(TAU * i / 12) }) : put('sky', s, { v: .72 }));
    if (bar > 0) { put('low', at, { n: b, v: .55, g: 6 }); put('low', at + 12, { n: b + (bar % 2 ? 7 : 0), v: .42, g: 5 }); }
    if (bar > 3 && bar < 7) [6, 18].forEach((s) => put('dot', at + s, { n: b + 12, v: .3, g: 2 }));
  });
  return take();
}

// 16칸 격자. 하늘색은 두 마디에 한 번
function gyeokja() {
  const CH = { D: [50, 62, 66, 69], G: [55, 62, 67, 71], A: [57, 64, 69, 73], B: [59, 62, 66, 71] };
  const m1 = { 0: 78, 3: 81, 6: 83, 10: 81, 12: 78 }, m2 = { 0: 76, 3: 78, 6: 81, 8: SKY, 14: 83 }, m3 = { 0: 79, 3: 83, 6: 81, 10: 79, 12: 74 }, m4 = { 0: 76, 3: 81, 6: 83, 8: SKY, 13: 81, 14: 83 };
  const m5 = { 0: 81, 2: 83, 5: 81, 8: 78, 11: 76, 14: 78 }, m6 = { 0: 81, 3: 78, 6: 76, 8: SKY, 12: 81 }, end = { 0: 81, 3: 83, 8: SKY };
  [['D', m1], ['D', m2], ['G', m3], ['A', m4], ['B', m5], ['D', m6], ['G', m3], ['A', m4], ['B', m5], ['G', m6], ['A', m1], ['D', end]].forEach(([c, mel], bar) => {
    const at = bar * 16, ch = CH[c], last = bar === 11;
    for (let i = 0; i < 16; i++) mel[i] === SKY ? put('sky', at + i, { v: .7, p: .2, r: last ? .2 : .42 }) : mel[i] ? put('dot', at + i, { n: mel[i], v: i % 8 ? .6 : .72, g: 1.5, p: .15 }) : put('off', at + i);
    if (bar > 1 && !last) grid('..x..x.x..x..x.x', at, 1, (i, s) => put('dot', s, { n: ch[1 + (i * 7 + bar) % 3], v: .26, g: 1, p: i % 2 ? -.55 : .55 }), 0);
    (last ? [0] : [0, 6, 10]).forEach((s) => put('low', at + s, { n: ch[0], v: s ? .5 : .68, g: s === 6 ? 2 : 3 }));
  });
  return take();
}

function mulgyeol() {
  const W = [[[62, 66, 69, 74, 76, 78, 81], [62, 69, 78]], [[59, 62, 66, 71, 74, 78, 81], [59, 66, 74]], [[55, 62, 67, 71, 74, 76, 79], [55, 62, 71]], [[57, 64, 69, 71, 76, 78, 83], [57, 64, 71]]];
  for (let bar = 0; bar < 8; bar++) {
    const at = bar * 24, [up, pad] = W[bar % 4], wave = [...up, ...up.slice(1, -1).reverse()];
    pad.forEach((n, i) => put('pad', at, { n, g: 24, v: bar === 7 ? .4 : .62, p: (i - 1) * .5 }));
    wave.forEach((n, i) => {
      const h = Math.sin(Math.PI * i / 12), s = at + i * 2;
      if (bar === 7 && i > 8) return put('off', s);
      if (i === 6 && bar % 2 === 0) return put('sky', s, { v: .6, r: .55 });
      put('dot', s, { n, v: .2 + .38 * h, g: 2.4, p: -.6 * Math.cos(Math.PI * i / 6), w: .4 });
    });
  }
  return take();
}

// 한 바퀴마다 켜진 점이 늘어납니다
function saebyeok() {
  const N = [62, 66, 69, 71, 74, 76, 78, 81, 78, 81, 83, 81];
  [1, 2, 3, 4, 6, 6, 12, 12].forEach((count, bar) => {
    const at = bar * 24, gap = 12 / count;
    for (let i = 0; i < 12; i++) {
      const s = at + i * 2;
      if (!i) put('sky', s, { v: .8, r: .5 });
      else if (i % gap === 0) { put('dot', s, { n: N[i], v: .62 + bar * .03, g: 2, p: .5 * Math.sin(TAU * i / 12) }); if (bar > 4) put('beep', s, { n: N[i], v: .16 + (bar - 5) * .06, g: 1.6 }); }
      else put('off', s, { v: 1.4 });
    }
    (bar % 2 ? [57, 64, 71] : [62, 66, 69]).forEach((n, i) => put('pad', at, { n, g: 24, v: .5 + bar * .06, p: (i - 1) * .5 }));
  });
  return take();
}

function maekbak() {
  for (let bar = 0; bar < 8; bar++) {
    const at = bar * 16, hits = bar < 4 ? [0, 2, 4] : [0, 1, 2, 3, 4], sky = 6;
    for (let i = 0; i < 16; i++) if (i === sky) { put('beep', at + i, { n: 81, v: .55, g: 2 }); put('sky', at + i, { v: .85, r: .3 }); }
      else if (hits.includes(i)) put('beep', at + i, { n: bar % 4 === 3 ? 78 : 74, v: .8, g: bar < 4 ? 2 : 1 });
      else if (i % 2 === 0) put('off', at + i, { v: 1.4 });
  }
  return take();
}

// 점 12개를 세고 12시에 울립니다
function yeoldusi() {
  const N = [62, 62, 64, 64, 66, 66, 69, 69, 71, 71, 74, 76];
  for (let c = 0; c < 3; c++) {
    const at = c * 48;
    N.forEach((n, i) => { put('dot', at + i * 2, { n: n + (i % 2 ? 0 : 7), v: .42 + i * .035, g: 1, p: i % 2 ? .4 : -.4 }); if (c) put('dot', at + i * 2 + 1, { n, v: .16 + c * .08 + i * .01, g: .8 }); });
    put('sky', at + 24, { v: .95, r: .6 });
    [24, 28, 32, 36].forEach((s, j) => [74, 78, 81].forEach((n, i) => { put('dot', at + s, { n, v: .55, g: 3, p: (i - 1) * .4 }); put('beep', at + s, { n, v: .24 - j * .015, g: 2.4, p: (i - 1) * .4 }); }));
    [26, 30, 34, 38, 40, 42, 44, 46].forEach((s) => put('off', at + s, { v: 1.4 }));
  }
  return take();
}

// 효과음 재료. blip: 음높이가 a에서 b로 미끄러지는 작은 점, thud: 손끝에 닿는 낮은 울림
function blip(m, t, a, b, glide, tau, v, click = .1) {
  let p = 0; m.add(t, tau * 8 + .01, 0, .12, (x) => { p += TAU * (b + (a - b) * Math.exp(-x / glide)) / SR; return v * Math.min(1, x / .0009) * Math.exp(-x / tau) * (Math.sin(p) + .14 * Math.sin(2 * p) + click * noise() * Math.exp(-x / .0012)); });
}
function thud(m, t, f, v, tau = .03) {
  let p = 0; m.add(t, tau * 7, 0, .06, (x) => { p += TAU * f * (1 + 1.6 * Math.exp(-x / .007)) / SR; return v * Math.min(1, x / .001) * (Math.tanh(1.8 * Math.sin(p) * Math.exp(-x / tau)) + .12 * noise() * Math.exp(-x / .0018)); });
}
// 점을 줄지어 뿌립니다. at(0~1)이 간격, tone(0~1)이 높이, vol(0~1)이 세기
const spray = (m, n, sec, at, tone, vol, tau = .012) => { for (let i = 0; i < n; i++) { const k = n > 1 ? i / (n - 1) : 0, f = tone(k); blip(m, at(k) * sec, f * 1.15, f, .003, tau, vol(k), .05); } };

/* 효과음은 박자 대신 손끝의 시간(초)에 맞춥니다 */
const FX = {
  tap(m) { let p = 0; m.add(0, .07, 0, 0, (x) => { p += TAU * (430 + 520 * Math.exp(-x / .004)) / SR; return Math.min(1, x / .0008) * (Math.sin(p) * Math.exp(-x / .011) + .22 * Math.sin(2.7 * p) * Math.exp(-x / .004) + .16 * noise() * Math.exp(-x / .0012)); }); },
  tick(m) { m.add(0, .03, 0, 0, (x) => Math.min(1, x / .0004) * (Math.sin(TAU * 2350 * x) * Math.exp(-x / .0032) + .4 * Math.sin(TAU * 1175 * x) * Math.exp(-x / .005) + .2 * noise() * Math.exp(-x / .0008))); },
  on(m) { VOICE.dot(m, 0, { n: 81, v: .5, g: .5 }); VOICE.sky(m, .06, { v: .62, r: .09 }); },
  off(m) { VOICE.dot(m, 0, { n: 81, v: .5, g: .5 }); VOICE.dot(m, .06, { n: 74, v: .55, g: .8 }); },
  hold(m) {
    let p = 0; m.add(0, .2, 0, .1, (x) => { p += TAU * (95 + 210 * Math.exp(-x / .014)) / SR; return .95 * Math.min(1, x / .001) * Math.tanh(1.9 * Math.sin(p) * Math.exp(-x / .045)) + .12 * noise() * Math.min(1, x / .0005) * Math.exp(-x / .002); });
    VOICE.dot(m, .02, { n: 74, v: .3, g: .8 }); VOICE.sky(m, .09, { v: .5, r: .2 });
  },

  // 만지기
  key(m) { blip(m, 0, 1500, 980, .003, .008, 1, .2); },
  delete(m) { blip(m, 0, 1250, 880, .004, .008, .7, .2); blip(m, .034, 800, 440, .007, .012, 1, .16); },
  select(m) { blip(m, 0, 1000, hz(78), .003, .009, .6); blip(m, .038, 1300, hz(83), .003, .014, 1); },
  limit(m) { thud(m, 0, 245, 1, .009); thud(m, .058, 215, .5, .009); },
  pick(m) { blip(m, 0, 290, 720, .03, .032, 1, .06); },
  drop(m) { blip(m, 0, 700, 270, .018, .024, .8, .06); thud(m, .045, 130, .8, .02); },

  // 화면
  open(m) { const N = [74, 78, 81, 83, 88]; spray(m, 5, .15, (k) => 1 - (1 - k) ** .6, (k) => hz(N[Math.round(k * 4)]), (k) => .55 + .45 * k, .022); },
  close(m) { const N = [83, 81, 78, 74]; spray(m, 4, .1, (k) => k ** .8, (k) => hz(N[Math.round(k * 3)]), (k) => 1 - .45 * k, .015); },
  swipe(m) { spray(m, 12, .13, (k) => k, (k) => 700 + 1500 * k, (k) => .15 + .85 * Math.sin(Math.PI * k) ** 2, .006); },
  refresh(m) { [81, 78, 74, 78, 81].forEach((n, i) => VOICE.dot(m, i * .075, { n, v: .35 + .06 * i, g: .7 })); },

  // 결과
  success(m) { VOICE.low(m, 0, { n: 62, v: .4, g: 2 }); VOICE.dot(m, 0, { n: 78, v: .5, g: .9 }); VOICE.dot(m, .08, { n: 81, v: .58, g: .9 }); VOICE.sky(m, .16, { v: .75, r: .26 }); },
  error(m) { for (const [t, v] of [[0, .8], [.115, 1]]) { thud(m, t, 165, .6 * v, .03); VOICE.dot(m, t, { n: 62, v: .55 * v, g: .7 }); VOICE.dot(m, t, { n: 68, v: .3 * v, g: .7 }); } },
  warn(m) { [0, .1, .2].forEach((t, i) => VOICE.beep(m, t, { n: 76, v: .4 + i * .08, g: .75 })); },
  like(m) { blip(m, 0, 420, 1050, .022, .028, .8, .05); VOICE.sky(m, .07, { v: .55, r: .14 }); blip(m, .15, 2700, hz(98), .002, .02, .16); blip(m, .205, 3300, hz(102), .002, .02, .11); },

  // 대화와 기기
  send(m) { spray(m, 7, .13, (k) => k ** .7, (k) => 440 * 2 ** (k * 1.32), (k) => .25 + .4 * k, .011); VOICE.dot(m, .15, { n: 83, v: .7, g: .9 }); },
  receive(m) { VOICE.sky(m, 0, { v: .6, r: .1 }); VOICE.dot(m, .1, { n: 78, v: .6, g: 1.2 }); },
  lock(m) { blip(m, 0, 1900, 1500, .003, .005, .5, .4); thud(m, .055, 190, 1, .026); blip(m, .055, 900, 740, .003, .008, .5, .3); },
  unlock(m) { thud(m, 0, 210, .7, .016); blip(m, 0, 900, 740, .003, .007, .5, .3); blip(m, .05, 1700, 2100, .003, .005, .4, .3); VOICE.sky(m, .09, { v: .5, r: .16 }); },
  listen(m) { VOICE.dot(m, 0, { n: 74, v: .6, g: 1.3 }); VOICE.sky(m, .13, { v: .55, r: .2 }); },
  listen_end(m) { VOICE.dot(m, 0, { n: 74, v: .55, g: 1.3 }); VOICE.dot(m, .13, { n: 62, v: .7, g: 1.6 }); },
  charge(m) { [62, 66, 69, 74, 78, 81].forEach((n, i) => VOICE.dot(m, i * .05, { n, v: .3 + i * .06, g: .5 })); VOICE.sky(m, .3, { v: .7, r: .32 }); },
};

/* ───────── 목록 ───────── */

// lufs: 가장 크게 들리는 0.4초의 목표 크기. peak: 넘지 않을 최대치(dBFS)
const LIST = [
  { id: 'jeom_noti_tok', kind: 'noti', name: '톡', desc: '점 하나에 이어 하늘색 점 하나. 메시지처럼 자주 오는 알림에 씁니다.', score: tok, sec: 1.5, unit: 1, cols: 12, lufs: -15, room: [.72, .5] },
  { id: 'jeom_noti_jul', kind: 'noti', name: '줄', desc: '막대가 차오르듯 네 점이 오르고 끝에 하늘색이 켜집니다. 완료와 달성에 씁니다.', score: jul, sec: 1.7, unit: 1, cols: 12, lufs: -15, room: [.72, .5] },
  { id: 'jeom_noti_beonjim', kind: 'noti', name: '번짐', desc: '하늘색이 먼저 켜지고 점들이 좌우로 흩어집니다. 놓치면 안 되는 소식에 씁니다.', score: beonjim, sec: 2, unit: 1, cols: 12, lufs: -15, room: [.8, .7] },
  { id: 'jeom_ring_gori', kind: 'ring', name: '고리', desc: '로고의 점 12개를 한 바퀴씩 돕니다. 점의 높이가 음높이이고, 12시에 하늘색이 울립니다.', score: gori, steps: 192, unit: 2, cols: 48, lufs: -13, room: [.76, .5] },
  { id: 'jeom_ring_gyeokja', kind: 'ring', name: '격자', desc: '16칸 격자에 엇갈려 찍는 리듬. 셋 가운데 가장 경쾌합니다.', score: gyeokja, steps: 192, unit: 1, cols: 48, lufs: -13, room: [.66, .4] },
  { id: 'jeom_ring_mulgyeol', kind: 'ring', name: '물결', desc: '점이 오르내리며 세기도 함께 출렁입니다. 가장 조용한 벨소리입니다.', score: mulgyeol, steps: 192, unit: 2, cols: 48, lufs: -15, room: [.84, .8] },
  { id: 'jeom_alarm_saebyeok', kind: 'alarm', name: '새벽', desc: '점 하나로 시작해 바퀴마다 점이 늘어 12개가 모두 켜집니다. 천천히 깨웁니다.', score: saebyeok, steps: 192, unit: 2, cols: 48, lufs: -13, room: [.78, .5] },
  { id: 'jeom_alarm_maekbak', kind: 'alarm', name: '맥박', desc: '또렷한 신호음이 끊어 울리다가 절반부터 빨라집니다. 확실히 깨워야 할 때 씁니다.', score: maekbak, steps: 128, unit: 1, cols: 32, lufs: -10, room: [.6, .25] },
  { id: 'jeom_alarm_yeoldusi', kind: 'alarm', name: '열두 시', desc: '점 12개를 세고 12시에 화음이 울립니다. 타이머와 일정 알람에 어울립니다.', score: yeoldusi, steps: 144, unit: 1, cols: 48, lufs: -12, room: [.76, .45] },
  { id: 'jeom_fx_tap', kind: 'fx', name: '누르기', desc: '일반 버튼을 누를 때', fx: 'tap', group: 'touch', icon: 'tap', sec: .08, peak: -9 },
  { id: 'jeom_fx_tick', kind: 'fx', name: '눈금', desc: '다이얼, 휠, 슬라이더가 한 칸 움직일 때', fx: 'tick', group: 'touch', icon: 'steering', sec: .04, peak: -14 },
  { id: 'jeom_fx_on', kind: 'fx', name: '켜기', desc: '스위치와 체크가 켜질 때. 하늘색 음으로 올라갑니다.', fx: 'on', group: 'result', icon: 'check', sec: .5, peak: -10, room: [.5, .2] },
  { id: 'jeom_fx_off', kind: 'fx', name: '끄기', desc: '꺼질 때. 하늘색 없이 내려갑니다.', fx: 'off', group: 'result', icon: 'close', sec: .32, peak: -10, room: [.5, .2] },
  { id: 'jeom_fx_hold', kind: 'fx', name: '꾹', desc: '길게 누르기와 밀어서 확인이 끝났을 때', fx: 'hold', group: 'touch', icon: 'hand', sec: .9, peak: -7, room: [.6, .35] },
  { id: 'jeom_fx_key', kind: 'fx', name: '키', desc: '키패드와 비밀번호 숫자를 누를 때', fx: 'key', group: 'touch', icon: 'keyboard', sec: 0.08, peak: -11 },
  { id: 'jeom_fx_delete', kind: 'fx', name: '지우기', desc: '한 글자씩 지울 때', fx: 'delete', group: 'touch', icon: 'eraser', sec: 0.15, peak: -11 },
  { id: 'jeom_fx_select', kind: 'fx', name: '고르기', desc: '칩, 묶음 버튼, 탭에서 하나를 고를 때', fx: 'select', group: 'touch', icon: 'list', sec: 0.18, peak: -11 },
  { id: 'jeom_fx_limit', kind: 'fx', name: '끝', desc: '다이얼과 슬라이더가 끝에 닿아 더 안 움직일 때', fx: 'limit', group: 'touch', icon: 'forward', sec: 0.18, peak: -9 },
  { id: 'jeom_fx_pick', kind: 'fx', name: '들기', desc: '길게 눌러 끌기 시작할 때', fx: 'pick', group: 'touch', icon: 'up', sec: 0.28, peak: -10 },
  { id: 'jeom_fx_drop', kind: 'fx', name: '놓기', desc: '끌던 것을 내려놓을 때', fx: 'drop', group: 'touch', icon: 'drag', sec: 0.25, peak: -9 },
  { id: 'jeom_fx_open', kind: 'fx', name: '열기', desc: '아래 창, 메뉴, 접힌 칸이 열릴 때', fx: 'open', group: 'screen', icon: 'expand', sec: 0.38, peak: -12, room: [0.5, 0.25] },
  { id: 'jeom_fx_close', kind: 'fx', name: '닫기', desc: '열린 창이 닫힐 때', fx: 'close', group: 'screen', icon: 'collapse', sec: 0.26, peak: -13, room: [0.5, 0.2] },
  { id: 'jeom_fx_swipe', kind: 'fx', name: '넘기기', desc: '쪽을 넘기거나 화면이 바뀔 때', fx: 'swipe', group: 'screen', icon: 'swap', sec: 0.2, peak: -15 },
  { id: 'jeom_fx_refresh', kind: 'fx', name: '새로고침', desc: '당겨서 새로고침이 걸렸을 때', fx: 'refresh', group: 'screen', icon: 'refresh', sec: 0.6, peak: -12, room: [0.5, 0.25] },
  { id: 'jeom_fx_success', kind: 'fx', name: '됐어요', desc: '저장, 결제, 전송이 끝났을 때', fx: 'success', group: 'result', icon: 'check-circle', sec: 1.1, peak: -9, room: [0.6, 0.4] },
  { id: 'jeom_fx_error', kind: 'fx', name: '틀림', desc: '비밀번호가 틀리거나 입력이 잘못됐을 때. 하늘색이 없습니다.', fx: 'error', group: 'result', icon: 'alert', sec: 0.45, peak: -9, room: [0.45, 0.15] },
  { id: 'jeom_fx_warn', kind: 'fx', name: '주의', desc: '지우기처럼 되돌릴 수 없는 일을 묻기 전', fx: 'warn', group: 'result', icon: 'shield', sec: 0.4, peak: -13, room: [0.45, 0.15] },
  { id: 'jeom_fx_like', kind: 'fx', name: '좋아요', desc: '하트, 별점, 저장 표시를 켤 때', fx: 'like', group: 'result', icon: 'heart', sec: 0.7, peak: -10, room: [0.6, 0.35] },
  { id: 'jeom_fx_send', kind: 'fx', name: '보내기', desc: '메시지나 글을 보낼 때', fx: 'send', group: 'talk', icon: 'send', sec: 0.45, peak: -11, room: [0.5, 0.3] },
  { id: 'jeom_fx_receive', kind: 'fx', name: '받기', desc: '열려 있는 대화에 새 말풍선이 올 때', fx: 'receive', group: 'talk', icon: 'mail', sec: 0.55, peak: -12, room: [0.55, 0.3] },
  { id: 'jeom_fx_lock', kind: 'fx', name: '잠금', desc: '화면이나 항목을 잠글 때', fx: 'lock', group: 'talk', icon: 'lock', sec: 0.28, peak: -9, room: [0.4, 0.12] },
  { id: 'jeom_fx_unlock', kind: 'fx', name: '풀림', desc: '패턴이나 비밀번호가 맞았을 때', fx: 'unlock', group: 'talk', icon: 'unlock', sec: 0.75, peak: -9, room: [0.55, 0.3] },
  { id: 'jeom_fx_listen', kind: 'fx', name: '듣기 시작', desc: '음성 입력이 켜질 때', fx: 'listen', group: 'talk', icon: 'mic', sec: 0.85, peak: -11, room: [0.6, 0.35] },
  { id: 'jeom_fx_listen_end', kind: 'fx', name: '듣기 끝', desc: '음성 입력이 꺼질 때', fx: 'listen_end', group: 'talk', icon: 'mic-off', sec: 0.6, peak: -11, room: [0.55, 0.3] },
  { id: 'jeom_fx_charge', kind: 'fx', name: '충전', desc: '충전기를 꽂았을 때', fx: 'charge', group: 'talk', icon: 'zap', sec: 1.3, peak: -10, room: [0.65, 0.4] },
];

/* ───────── 측정과 저장 ───────── */

function kweight(x) { // ITU-R BS.1770, 48kHz
  let y = x;
  for (const [b0, b1, b2, a1, a2] of [[1.53512485958697, -2.69169618940638, 1.19839281085285, -1.69065929318241, .73248077421585], [1, -2, 1, -1.99004745483398, .99007225036621]]) {
    const o = new Float64Array(y.length); let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
    for (let i = 0; i < y.length; i++) { const v = y[i], r = b0 * v + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2; x2 = x1; x1 = v; y2 = y1; y1 = r; o[i] = r; }
    y = o;
  }
  return y;
}
function loudest(L, R) {
  const a = kweight(L), b = kweight(R), w = SR * .4; let sum = 0, top = 0;
  for (let i = 0; i < a.length; i++) { sum += a[i] ** 2 + b[i] ** 2; if (i >= w) sum -= a[i - w] ** 2 + b[i - w] ** 2; if (sum > top) top = sum; }
  return -.691 + 10 * Math.log10(top / w);
}
const peakOf = (...c) => { let p = 0; for (const x of c) for (const v of x) if (Math.abs(v) > p) p = Math.abs(v); return p; };
// 무릎 위쪽만 둥글게 눌러 ceil을 절대 넘지 않습니다
const soft = (v, ceil) => { const k = ceil * .6, a = Math.abs(v); return a <= k ? v : Math.sign(v) * (k + (ceil - k) * Math.tanh((a - k) / (ceil - k))); };

function wav(chs) {
  const c = chs.length, n = chs[0].length, b = Buffer.alloc(44 + n * c * 2);
  b.write('RIFF', 0); b.writeUInt32LE(36 + n * c * 2, 4); b.write('WAVEfmt ', 8); b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(c, 22);
  b.writeUInt32LE(SR, 24); b.writeUInt32LE(SR * c * 2, 28); b.writeUInt16LE(c * 2, 32); b.writeUInt16LE(16, 34); b.write('data', 36); b.writeUInt32LE(n * c * 2, 40);
  for (let i = 0; i < n; i++) for (let k = 0; k < c; k++) b.writeInt16LE(Math.max(-32768, Math.min(32767, Math.round(chs[k][i] * 32767 + (noise() - noise()) * .25))), 44 + (i * c + k) * 2);
  return b;
}

mkdirSync(new URL('wav/', ROOT), { recursive: true });
const meta = [];
for (const s of LIST) {
  seed = 20261230;
  const loop = !!s.steps, sec = loop ? s.steps * STEP : s.sec, m = new Mix(sec, loop), score = s.score ? s.score() : [];
  for (const e of score) VOICE[e.k](m, e.s * STEP, e);
  if (s.fx) FX[s.fx](m);
  if (s.room) room(m, ...s.room);
  if (!loop) { const f = Math.round(Math.min(.25, sec * .3) * SR); for (let i = 0; i < f; i++) { const g = Math.sin(i / f * Math.PI / 2) ** 2; m.L[m.n - 1 - i] *= g; m.R[m.n - 1 - i] *= g; } }
  const ceil = db(s.kind === 'alarm' ? -1 : -2);
  const gain = s.fx ? db(s.peak) / peakOf(m.L, m.R) : db(s.lufs - loudest(m.L, m.R));
  for (const c of [m.L, m.R]) for (let i = 0; i < m.n; i++) c[i] = soft(c[i] * gain, ceil);
  writeFileSync(new URL(`wav/${s.id}.wav`, ROOT), wav(s.fx ? [m.L.map((v, i) => (v + m.R[i]) / 2)] : [m.L, m.R]));
  meta.push({ id: s.id, kind: s.kind, name: s.name, desc: s.desc, loop, sec: +sec.toFixed(3), group: s.group, icon: s.icon, unit: s.unit, cols: s.cols, ev: score.filter((e) => ['dot', 'sky', 'beep'].includes(e.k)).map((e) => [e.s, e.k === 'sky' ? SKY : e.n, e.k === 'sky' ? 2 : 1]) });
}
writeFileSync(new URL('score.js', ROOT), `// sound/tools/build.mjs가 만듭니다. 직접 고치지 마세요.\nconst JEOM_SOUND = ${JSON.stringify({ step: STEP, list: meta }).replace(/\{"id"/g, '\n{"id"')};\n`);
console.log(`${meta.length}개 저장: ${fileURLToPath(new URL('wav/', ROOT))}`);
