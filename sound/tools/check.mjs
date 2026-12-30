// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT
// wav 폴더의 파일을 다시 읽어 크기, 클리핑, 끝 처리, 이음매를 검사합니다. 실행: node sound/tools/check.mjs
import { readFileSync, readdirSync } from 'node:fs';
const dir = new URL('../../web/sound/wav/', import.meta.url), dB = (x) => (x > 0 ? 20 * Math.log10(x) : -120).toFixed(1).padStart(7);
let bad = 0;
console.log('파일'.padEnd(24), 'ch  길이    피크    RMS   DC     첫·끝 이음매/최대 기울기  중심(Hz)');
const want = readFileSync(new URL('../../web/sound/score.js', import.meta.url), 'utf8').match(/"id"/g).length;
const files = readdirSync(dir).filter((f) => f.endsWith('.wav'));
for (const f of files) {
  const b = readFileSync(new URL(f, dir)), c = b.readUInt16LE(22), sr = b.readUInt32LE(24), n = (b.length - 44) / 2 / c;
  const x = new Float64Array(n); let pk = 0, clip = 0, sq = 0, dc = 0, slope = 0, d2 = 0;
  for (let i = 0; i < n; i++) { let s = 0; for (let k = 0; k < c; k++) { const v = b.readInt16LE(44 + (i * c + k) * 2) / 32768; pk = Math.max(pk, Math.abs(v)); if (Math.abs(v) > .999) clip++; s += v; } x[i] = s / c; sq += x[i] ** 2; dc += x[i]; }
  for (let i = 1; i < n; i++) { const d = x[i] - x[i - 1]; slope = Math.max(slope, Math.abs(d)); d2 += d * d; }
  const seam = Math.abs(x[0] - x[n - 1]), loop = /ring|alarm/.test(f), tail = Math.abs(x[n - 1]), ok = !clip && Math.abs(dc / n) < .002 && seam < slope * .5 && (loop ? Math.abs(x[0]) < .02 : tail < .001);
  if (!ok) bad++;
  console.log(f.padEnd(26), c, (n / sr).toFixed(2).padStart(6), dB(pk), dB(Math.sqrt(sq / n)), (dc / n).toFixed(5), seam.toFixed(5), '/', slope.toFixed(3), 'x0', x[0].toFixed(4), String(Math.round(Math.asin(Math.min(1, Math.sqrt(d2 / sq) / 2)) * sr / Math.PI)).padStart(6), ok ? '통과' : '확인 필요');
}
console.log(bad || files.length !== want ? `문제 ${bad}개, 파일 ${files.length}개` : `${want}개 모두 통과`); process.exitCode = bad || files.length !== want ? 1 : 0;
