// Chạy: node docs/design/mockups-v0.4/src/build.mjs
import { writeFileSync, existsSync } from 'node:fs';
const load = async (f) => existsSync(new URL(f, import.meta.url)) ? (await import(f)).default : [];
const sets = [
  ['Bước 2: ôn và luyện tập', await load('./step2.mjs')],
  ['Bước 1: thiết kế lại phần đã làm', await load('./step1.mjs')],
  ['Bước 3 và 4: tra từ và đọc', await load('./step4.mjs')],
  ['Bước 5: Pomodoro', await load('./step5.mjs')],
  ['Bước 6: khởi đầu, bộ mẫu, cài đặt', await load('./step6.mjs')],
];
const out = new URL('../', import.meta.url);
for (const [, list] of sets) for (const [file, title, body, , cls = ''] of list) for (const dark of [false, true]) {
  writeFileSync(new URL(`${file}${dark ? '-toi' : ''}.html`, out), `<!doctype html>
<html lang="vi" data-theme="${dark ? 'dark' : 'light'}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>${title} | Wordnote</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Noto+Sans:wght@400&display=swap"><link rel="stylesheet" href="src/style.css"></head>
<body><div class="screen ${cls}">${typeof body === 'function' ? body(dark) : body}</div></body></html>
`);
}
const n = sets.reduce((a, [, l]) => a + l.length, 0);
writeFileSync(new URL('index.html', out), `<!doctype html>
<html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wordnote, mockup 0.4 chờ duyệt</title>
<style>body{margin:0 auto;padding:40px 24px 80px;max-width:1760px;background:#E4E4EA;color:#232327;font:16px/1.55 "Be Vietnam Pro",system-ui,sans-serif}h1{margin:0 0 8px;font-size:30px;line-height:1.25}h2{margin:64px 0 20px;font-size:22px}p{margin:0;max-width:68ch}nav{display:flex;flex-wrap:wrap;gap:8px;margin-top:20px}nav a{padding:10px 16px;border-radius:22px;background:#fff;font-weight:600;font-size:15px}main{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,520px),1fr));gap:48px 28px}img{display:block;width:100%;height:auto;border-radius:20px}h3{margin:14px 0 4px;font-size:17px}figure{margin:0}figcaption p{color:#4C4C55;font-size:15px}a{color:inherit;text-decoration:none}figcaption a{text-decoration:underline;text-underline-offset:3px;font-weight:600;font-size:14px;margin-right:14px}</style></head>
<body><h1>Wordnote, mockup 0.4 chờ duyệt</h1><p>${n} màn hình và trạng thái, mỗi hình gồm giao diện sáng và tối. Các màn hình đã có ở mockup 0.3 giữ nguyên. Bấm vào "Mở bản sáng" hoặc "Mở bản tối" để xem đúng cỡ và cuộn thử.</p>
<nav>${sets.map(([t], i) => `<a href="#b${i}">${t}</a>`).join('')}</nav>
${sets.map(([t, l], i) => `<h2 id="b${i}">${t}</h2><main>${l.map(([f, title, , note]) => `<figure><img src="../screens-v0.4/${f}.png" alt="${title}, sáng và tối" loading="lazy" width="836" height="915"><figcaption><h3>${title}</h3><p>${note}</p><a href="${f}.html">Mở bản sáng</a><a href="${f}-toi.html">Mở bản tối</a></figcaption></figure>`).join('')}</main>`).join('\n')}
</body></html>
`);
console.log(n, 'màn hình');
