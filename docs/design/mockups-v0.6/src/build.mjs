// Chạy: node docs/design/mockups-v0.6/src/build.mjs
import { writeFileSync } from 'node:fs';
import list from './boss.mjs';
const out = new URL('../', import.meta.url);
for (const [file, title, body, , cls = ''] of list) for (const dark of [false, true]) writeFileSync(new URL(`${file}${dark ? '-toi' : ''}.html`, out), `<!doctype html>
<html lang="vi" data-theme="${dark ? 'dark' : 'light'}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>${title} | Wordnote</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Noto+Sans:wght@400&display=swap"><link rel="stylesheet" href="../mockups-v0.4/src/style.css"><link rel="stylesheet" href="src/boss.css"></head>
<body><div class="screen ${cls}">${typeof body === 'function' ? body(dark) : body}</div></body></html>
`);
writeFileSync(new URL('index.html', out), `<!doctype html>
<html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wordnote, mockup 0.6</title>
<style>body{margin:0 auto;padding:40px 24px 80px;max-width:1760px;background:#E4E4EA;color:#232327;font:16px/1.55 "Be Vietnam Pro",system-ui,sans-serif}h1{margin:0 0 8px;font-size:30px;line-height:1.25}p{margin:0;max-width:68ch}main{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,520px),1fr));gap:48px 28px;margin-top:40px}img{display:block;width:100%;height:auto;border-radius:20px}h2{margin:14px 0 4px;font-size:17px}figure{margin:0}figcaption p{color:#4C4C55;font-size:15px}figcaption a{color:inherit;text-underline-offset:3px;font-weight:600;font-size:14px;margin-right:14px}</style></head>
<body><h1>Wordnote, mockup 0.6</h1><p>Trò Đánh trùm. Các màn hình khác giữ nguyên theo mockup 0.5, 0.4 và 0.3.</p>
<main>${list.map(([f, t, , note]) => `<figure><img src="screens/${f}.png" alt="${t}, sáng và tối" width="836" height="915"><figcaption><h2>${t}</h2><p>${note}</p><a href="${f}.html">Mở bản sáng</a><a href="${f}-toi.html">Mở bản tối</a></figcaption></figure>`).join('')}</main></body></html>
`);
console.log(list.length, 'màn hình');
