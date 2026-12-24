// Kiểm tra tràn ngang, vùng chạm, tương phản và phần quan trọng bị che. Chạy: node docs/design/mockups-v0.5/src/check.mjs
import { execFile } from 'node:child_process';
import { mkdtempSync, readdirSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { promisify } from 'node:util';
const run = promisify(execFile), chrome = process.env.CHROME ?? '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const dir = new URL('../', import.meta.url), tmp = mkdtempSync(`${tmpdir()}/wn-`);
const files = readdirSync(dir).filter((f) => f.endsWith('.html') && f !== 'index.html');
const modes = [['412x915', 412, 915, 100], ['360x640', 360, 640, 100], ['360x780 chữ 200%', 360, 780, 200]];
function audit(doc, win, W, H, big) {
  const out = [], T = (e) => (e.getAttribute('aria-label') || e.textContent || e.tagName).trim().slice(0, 34);
  const live = (e) => !e.closest('[inert],[aria-hidden=true]') && e.getClientRects().length;
  const scroller = (e) => { for (let p = e.parentElement; p; p = p.parentElement) { const s = win.getComputedStyle(p); if (/auto|scroll|hidden/.test(s.overflowX) && p.scrollWidth > p.clientWidth && !p.classList.contains('screen') && !p.classList.contains('scroll')) return true; } return false; };
  const rgb = (c) => { const m = c.match(/[\d.]+/g).map(Number); return m.length < 4 ? [...m, 1] : m; };
  const lum = (c) => { const [r, g, b] = c.slice(0, 3).map((v) => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; }); return .2126 * r + .7152 * g + .0722 * b; };
  const bg = (e) => { for (let p = e; p; p = p.parentElement) { const c = rgb(win.getComputedStyle(p).backgroundColor); if (c[3] > .99) return c; } return [255, 255, 255]; };
  for (const e of doc.querySelectorAll('.screen *')) {
    if (!live(e) || e.closest('svg')) continue;
    const r = e.getBoundingClientRect();
    if ((r.right > W + 1 || r.left < -1) && !scroller(e)) out.push(`tràn ngang: ${T(e)} (${Math.round(r.right)})`);
    if (e.matches('button,a,[role=radio],[role=checkbox]') && (r.width < 47.5 || r.height < 47.5)) out.push(`vùng chạm ${Math.round(r.width)}x${Math.round(r.height)}: ${T(e)}`);
    if (e.matches('.btn,.chip,h1,h2,h3') && e.scrollWidth > e.clientWidth + 1 && win.getComputedStyle(e).display !== 'inline') out.push(`cắt chữ: ${T(e)}`);
    if (!big && [...e.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim())) {
      const a = lum(rgb(win.getComputedStyle(e).color)), b = lum(bg(e)), k = (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
      if (k < 4.5) out.push(`tương phản ${k.toFixed(2)}: ${T(e)}`);
    }
  }
  for (const e of doc.querySelectorAll('.foot .btn.primary, .foot .btn.off, .dlg .btn')) { if (!live(e)) continue; const r = e.getBoundingClientRect(); if (r.bottom > H + 1 && !e.closest('.dlg')) out.push(`nút nằm ngoài màn hình: ${T(e)}`); }
  const keep = [...doc.querySelectorAll('.keep')]; if (!big) keep.push(...doc.querySelectorAll('.scroll .acts > :first-child'));
  for (const e of keep) { if (!live(e)) continue; const box = e.closest('.body,.scroll').getBoundingClientRect(), r = e.getBoundingClientRect(); const field = e.closest('.body')?.querySelector('.field.keep'), fits = big && field && r.bottom - field.getBoundingClientRect().top <= box.height; if (r.bottom > box.bottom + 1 && !fits) out.push(`bị che ${Math.round(r.bottom - box.bottom)}: ${T(e)}`); }
  for (const e of doc.querySelectorAll('.sheet .body, .scroll, .bs .in')) if (live(e) && e.clientHeight < 90) out.push(`vùng nội dung chỉ còn ${e.clientHeight}`);
  return [...new Set(out)];
}
const jobs = modes.flatMap(([n, w, h, z]) => [0, 1].map((k) => [n, w, h, z, files.filter((_, i) => i % 2 === k)]));
const res = await Promise.all(jobs.map(async ([n, w, h, z, fs], j) => {
  const page = `${tmp}/${j}.html`;
  writeFileSync(page, `<body><pre id="o"></pre>${fs.map((f) => `<iframe data-f="${f}" src="${new URL(f, dir)}" style="border:0;width:${w}px;height:${h}px"></iframe>`).join('')}<script>${audit}
addEventListener('load',async()=>{const o={};for(const f of document.querySelectorAll('iframe')){const d=f.contentDocument;d.documentElement.style.fontSize='${z}%';await d.fonts.ready;const r=audit(d,f.contentWindow,${w},${h},${z > 100});if(r.length)o[f.dataset.f]=r}document.querySelector('#o').textContent='@@'+JSON.stringify(o)+'@@'})</script>`);
  const { stdout } = await run(chrome, ['--headless=new', '--disable-gpu', '--no-first-run', `--user-data-dir=${tmp}/p${j}`, '--allow-file-access-from-files', '--virtual-time-budget=15000', '--dump-dom', `file://${page}`], { timeout: 55000, maxBuffer: 1e8 });
  const m = stdout.match(/@@(.*?)@@<\/pre>/s);
  if (!m) throw new Error(`Không đọc được kết quả ${n}`);
  return [n, JSON.parse(m[1].replaceAll('&amp;', '&').replaceAll('&lt;', '<').replaceAll('&gt;', '>'))];
}));
let bad = 0;
for (const [n] of modes) { const all = Object.assign({}, ...res.filter((r) => r[0] === n).map((r) => r[1])); console.log(`\n${n}: ${files.length} trang, ${Object.keys(all).length} trang có vấn đề`); for (const [f, l] of Object.entries(all)) { bad++; console.log(`  ${f}: ${l.join(' | ')}`); } }
process.exitCode = bad ? 1 : 0;
