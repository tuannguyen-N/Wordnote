// Chụp ảnh sáng và tối cạnh nhau. Chạy: node docs/design/mockups-v0.4/src/shoot.mjs [tên...]
import { execFile } from 'node:child_process';
import { mkdirSync, mkdtempSync, readdirSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { fileURLToPath } from 'node:url';
import { promisify } from 'node:util';
const run = promisify(execFile), chrome = process.env.CHROME ?? '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const dir = new URL('../', import.meta.url), out = fileURLToPath(new URL('../../screens-v0.4/', import.meta.url)), tmp = mkdtempSync(`${tmpdir()}/wn-`);
mkdirSync(out, { recursive: true });
const want = process.argv.slice(2);
const names = readdirSync(dir).filter((f) => f.endsWith('.html') && f !== 'index.html' && !f.endsWith('-toi.html')).map((f) => f.slice(0, -5)).filter((f) => !want.length || want.some((w) => f.startsWith(w)));
const shot = async (n) => {
  const page = `${tmp}/${n}.html`;
  writeFileSync(page, `<body style="margin:0;background:#E4E4EA;display:flex;gap:12px">${['', '-toi'].map((t) => `<iframe src="${new URL(`${n}${t}.html`, dir)}" style="border:0;width:412px;height:915px"></iframe>`).join('')}`);
  // Chrome đôi khi treo khi chạy song song, nên chụp lại tối đa ba lần.
  for (let i = 1; ; i++) try {
    return await run(chrome, ['--headless=new', '--disable-gpu', '--no-first-run', `--user-data-dir=${tmp}/p-${n}-${i}`, '--allow-file-access-from-files', '--hide-scrollbars', '--virtual-time-budget=4000', '--window-size=836,915', `--screenshot=${out}${n}.png`, `file://${page}`], { timeout: 12000 });
  } catch (e) { if (i === 3) throw e; }
};
const queue = [...names];
await Promise.all(Array.from({ length: 6 }, async () => { while (queue.length) await shot(queue.shift()); }));
console.log(names.length, 'ảnh');
