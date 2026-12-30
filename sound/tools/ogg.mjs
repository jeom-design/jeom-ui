// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT
// wav/*.wav를 ogg/*.ogg(Opus)로 바꿉니다. 브라우저에 들어 있는 인코더를 써서 설치할 것이 없습니다.
// 실행: node sound/tools/ogg.mjs  →  나온 주소를 Chrome이나 Edge로 엽니다. 끝나면 저절로 종료됩니다.
import { createServer } from 'node:http';
import { readFileSync, readdirSync, writeFileSync, mkdirSync } from 'node:fs';

const WAV = new URL('../../web/sound/wav/', import.meta.url), OGG = new URL('../../web/sound/ogg/', import.meta.url), PORT = 4174;
// Android에도 같은 파일을 넣습니다. 효과음과 알림은 라이브러리에, 큰 벨소리와 알람은 예제 앱에
const raw = (n) => new URL(`../../android/${/_(ring|alarm)_/.test(n) ? 'sample' : 'jeom-ui'}/src/main/res/raw/${n}.ogg`, import.meta.url);
const names = readdirSync(WAV).filter((f) => f.endsWith('.wav')).map((f) => f.slice(0, -4));
mkdirSync(OGG, { recursive: true });

async function work(names) { // 브라우저에서 실행됩니다
  const say = (t) => { document.getElementById('log').textContent += t + '\n'; };
  const table = Array.from({ length: 256 }, (_, i) => { let r = i << 24; for (let k = 0; k < 8; k++) r = r & 0x80000000 ? (r << 1) ^ 0x04c11db7 : r << 1; return r >>> 0; });
  const page = (packets, granule, seq, flag) => {
    const lace = packets.flatMap((p) => [...Array(Math.floor(p.length / 255)).fill(255), p.length % 255]), b = new Uint8Array(27 + lace.length + packets.reduce((a, p) => a + p.length, 0)), v = new DataView(b.buffer);
    b.set([79, 103, 103, 83, 0, flag]); v.setBigUint64(6, BigInt(granule), true); v.setUint32(14, 0x4a454f4d, true); v.setUint32(18, seq, true); b[26] = lace.length; b.set(lace, 27);
    let at = 27 + lace.length, crc = 0; for (const p of packets) { b.set(p, at); at += p.length; }
    for (const x of b) crc = ((crc << 8) ^ table[(crc >>> 24) ^ x]) >>> 0;
    v.setUint32(22, crc, true); return b;
  };
  const report = [];
  for (const name of names) {
    const raw = await (await fetch('/wav/' + name)).arrayBuffer(), h = new DataView(raw), ch = h.getUint16(22, true), pcm = new Int16Array(raw, 44), n = pcm.length / ch, loop = /_(ring|alarm)_/.test(name);
    const packets = []; let head = null;
    const enc = new AudioEncoder({ error: (e) => { throw e; }, output: (c, m) => { if (m?.decoderConfig?.description) { const d = m.decoderConfig.description; head = new Uint8Array(d.buffer ? d.buffer.slice(d.byteOffset, d.byteOffset + d.byteLength) : d.slice(0)); } const p = new Uint8Array(c.byteLength); c.copyTo(p); packets.push(p); } });
    enc.configure({ codec: 'opus', sampleRate: 48000, numberOfChannels: ch, bitrate: ch === 2 ? 128000 : 96000 });
    const total = Math.ceil((n + 960) / 960) * 960, f = new Float32Array(total * ch); // 인코더 지연만큼 더 넣고 길이는 아래에서 정확히 자릅니다
    for (let i = 0; i < total; i++) for (let k = 0; k < ch; k++) f[i * ch + k] = i < n ? pcm[i * ch + k] / 32768 : loop ? pcm[(i - n) * ch + k] / 32768 : 0;
    enc.encode(new AudioData({ format: 'f32', sampleRate: 48000, numberOfFrames: total, numberOfChannels: ch, timestamp: 0, data: f })); await enc.flush(); enc.close();
    const skip = new DataView(head.buffer).getUint16(10, true), end = skip + n, use = packets.slice(0, Math.ceil(end / 960)), t = new TextEncoder().encode('JEOM UI'), tags = new Uint8Array(16 + t.length);
    tags.set(new TextEncoder().encode('OpusTags')); tags[8] = t.length; tags.set(t, 12);
    const out = [page([head], 0, 0, 2), page([tags], 0, 1, 0)];
    for (let i = 0, s = 2; i < use.length; i += 25, s++) { const last = i + 25 >= use.length; out.push(page(use.slice(i, i + 25), last ? end : (i + 25) * 960, s, last ? 4 : 0)); }
    const file = new Uint8Array(await new Blob(out).arrayBuffer());
    // 다시 풀어서 원본과 비교합니다
    const dec = await new OfflineAudioContext(ch, 48000, 48000).decodeAudioData(file.slice().buffer);
    let sig = 0, err = 0, pk = 0; const d = Array.from({ length: ch }, (_, k) => dec.getChannelData(k));
    for (let i = 0; i < Math.min(n, dec.length); i++) for (let k = 0; k < ch; k++) { const a = pcm[i * ch + k] / 32768, b = d[k][i]; sig += a * a; err += (a - b) ** 2; pk = Math.max(pk, Math.abs(b)); }
    const r = { name, 'KB': Math.round(file.length / 1024), '길이 차이(샘플)': dec.length - n, 'SNR(dB)': +(10 * Math.log10(sig / err)).toFixed(1), '피크(dB)': +(20 * Math.log10(pk)).toFixed(1), '이음매': +Math.abs(d[0][0] - d[0][dec.length - 1]).toFixed(4) };
    report.push(r); await fetch('/ogg/' + name, { method: 'POST', body: file }); say(JSON.stringify(r));
  }
  await fetch('/done', { method: 'POST', body: JSON.stringify(report) }); say('끝났습니다. 이 창을 닫아도 됩니다.');
}

const body = async (q) => { const a = []; for await (const c of q) a.push(c); return Buffer.concat(a); };
createServer(async (q, r) => {
  const [, dir, name] = q.url.split('/');
  if (q.method === 'GET' && !dir) return r.writeHead(200, { 'content-type': 'text/html; charset=utf-8' }).end(`<!doctype html><title>OGG 만들기</title><pre id="log"></pre><script>(${work})(${JSON.stringify(names)}).catch((e) => { document.getElementById('log').textContent += '실패: ' + e; });</script>`);
  if (q.method === 'GET' && dir === 'wav' && names.includes(name)) return r.writeHead(200).end(readFileSync(new URL(name + '.wav', WAV)));
  if (q.method === 'POST' && dir === 'ogg' && names.includes(name)) { const b = await body(q); writeFileSync(new URL(name + '.ogg', OGG), b); writeFileSync(raw(name), b); return r.writeHead(204).end(); }
  if (q.method === 'POST' && dir === 'done') { console.table(JSON.parse(await body(q))); r.writeHead(204).end(); return setTimeout(() => process.exit(0), 500); }
  r.writeHead(404).end();
}).listen(PORT, '127.0.0.1', () => console.log(`Chrome이나 Edge로 여세요: http://localhost:${PORT}/`));
