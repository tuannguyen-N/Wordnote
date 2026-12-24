// Thành phần dùng chung của mockup 0.4. Kích thước lấy từ mockup 0.3.
import { readFileSync } from 'node:fs';
import { art } from './art.mjs';

const I = {
  settings: '<path d="M4 7h9M19 7h1M4 17h1M11 17h9"/><circle cx="16" cy="7" r="2.75"/><circle cx="8" cy="17" r="2.75"/>',
  plus: '<path d="M12 5v14M5 12h14"/>', minus: '<path d="M5 12h14"/>', search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>',
  x: '<path d="M6 6l12 12M18 6 6 18"/>', back: '<path d="M19 12H5M11 6l-6 6 6 6"/>',
  sound: '<path d="M11 5 6.5 9H3v6h3.5L11 19zM15.5 9a4.2 4.2 0 0 1 0 6M18.3 6.2a8.2 8.2 0 0 1 0 11.6"/>',
  check: '<path d="m5 12.5 4.5 4.5L19 7.5"/>', wave: '<path d="M4 13.5c2.5-4 5.5-4 8-1.5s5.5 2.5 8-1.5"/>',
  play: '<path class="f" d="M8 5.5v13l10.5-6.5z"/>', pause: '<path d="M8.5 6v12M15.5 6v12" style="stroke-width:3.5"/>',
  right: '<path d="m9 6 6 6-6 6"/>', down: '<path d="m6 9 6 6 6-6"/>', up: '<path d="m6 15 6-6 6 6"/>',
  warn: '<path d="M12 4 2.8 19.5h18.4zM12 10v4.2M12 17v.01"/>', info: '<circle cx="12" cy="12" r="8.5"/><path d="M12 11v5M12 8v.01"/>',
  today: '<rect x="4" y="5" width="16" height="15.5" rx="3"/><path d="M8 3v4M16 3v4M4 10h16M9 15l2.2 2.2L15 13.5"/>',
  vocab: '<path d="M5 19.5V5.5A2.5 2.5 0 0 1 7.5 3H19v18H6.5A1.5 1.5 0 0 1 5 19.5 2.5 2.5 0 0 1 7.5 17H19M10 3v7l2.5-2L15 10V3"/>',
  cards: '<rect x="8" y="3.5" width="12" height="14" rx="2.5"/><path d="M5 7.5 4 8a2 2 0 0 0-1 2.3l2 8.5A2 2 0 0 0 7.5 20.5l6-.7"/>',
  read: '<path d="M12 7v13.5M12 7c-1.5-2-4-2.5-9-2.5v13.5c5 0 7.5.5 9 2.5 1.5-2 4-2.5 9-2.5V4.5c-5 0-7.5.5-9 2.5z"/>',
  s0: '<circle cx="12" cy="12" r="8.5"/>', s1: '<circle cx="12" cy="12" r="8.5"/><path class="f" d="M12 3.5a8.5 8.5 0 0 1 0 17z"/>',
  s2: '<circle class="f" cx="12" cy="12" r="8.5"/><path d="m8.2 12.3 2.6 2.6 5-5.3" style="stroke:var(--lowest)"/>',
  size: '<path d="m2.5 18 5-12 5 12M4.2 14h6.6M14.5 18l3.5-8 3.5 8M15.8 15.2h4.4"/>',
  link: '<path d="M14 4h6v6M20 4l-9 9M18 14v4a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4"/>',
  more: '<path d="M12 5.5v.01M12 12v.01M12 18.5v.01" style="stroke-width:3"/>', edit: '<path d="M4 20l1-4.5L16 4.5a2.1 2.1 0 0 1 3 3L8 18.500zM14 6.500l3.500 3.500"/>',
  trash: '<path d="M4 7h16M9 7V4h6v3M6.5 7l1 13h9l1-13M10 11v5M14 11v5"/>', hint: '<path d="M9 17.5h6M10 20.500h4M8.500 14.500a6 6 0 1 1 7 0c-.6.5-.9 1-.9 1.800V17H9.400v-.7c0-.8-.3-1.300-.9-1.800z"/>',
  offline: '<path d="M12 20h.01M8.5 16.4a5 5 0 0 1 7 0M5 12.9a10 10 0 0 1 5.2-2.7M19 12.9a10 10 0 0 0-2-1.500M2 8.800a15 15 0 0 1 4.200-2.600M22 8.800a15 15 0 0 0-11.300-3.700M3 3l18 18"/>',
  bell: '<path d="M6 16.500V11a6 6 0 0 1 12 0v5.500l1.500 1.500h-15zM10 20.500h4"/>', belloff: '<path d="M4 4l16 16M7 8a6 6 0 0 0-1 3v5.500L4.500 18H18M9.500 5.500A6 6 0 0 1 18 11v3M10 20.500h4"/>',
  paste: '<rect x="5" y="5" width="14" height="16" rx="2.500"/><path d="M9 5V3.500h6V5M9 11h6M9 15h4"/>', list: '<path d="M4 7l1.500 1.500L8 6M4 16l1.500 1.500L8 15M12 7.500h8M12 16.500h8"/>',
  timer: '<circle cx="12" cy="13.500" r="7.500"/><path d="M12 13.500l3-3M10 3h4"/>', moon: '<path d="M19.500 14.500A8 8 0 0 1 9.500 4.500a8 8 0 1 0 10 10z"/>', sun: '<circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.600 5.600 7 7M17 17l1.400 1.400M18.400 5.600 17 7M7 17l-1.400 1.400"/>',
  phone: '<rect x="6.500" y="3" width="11" height="18" rx="2.500"/><path d="M11 18h2"/>', cal: '<rect x="4" y="5" width="16" height="15.500" rx="3"/><path d="M8 3v4M16 3v4M4 10h16"/>', eye: '<path d="M2.500 12S6 5.500 12 5.500 21.500 12 21.500 12 18 18.500 12 18.500 2.500 12 2.500 12z"/><circle cx="12" cy="12" r="2.750"/>',
};
export const ic = (n, c = '') => `<svg class="ic ${c}" viewBox="0 0 24 24" aria-hidden="true">${I[n]}</svg>`;

// Tranh đã tô màu của 0.3, lấy nguyên từ tệp mockup để hai bản không lệch nhau.
const from03 = { sleep: ['s02-da-on-xong', '0 30 264 152'], moon: ['s02-hom-nay', null], book: ['s02-chua-co-tu', '0 4 260 154'], glass: ['s15-pomodoro', '0 4 140 130'] };
const cache = {};
export const pic03 = (name, dark, style = 'width:100%') => {
  const k = name + dark;
  if (!cache[k]) {
    const html = readFileSync(new URL(`../../mockups/${from03[name][0]}${dark ? '-toi' : ''}.html`, import.meta.url), 'utf8');
    const all = [...html.matchAll(/<svg viewBox="([^"]+)"[^>]*>(.*?)<\/svg>/gs)].filter((m) => m[2].length > 4000);
    const hit = all.find((m) => m[1] === from03[name][1]) ?? all[0];
    cache[k] = [hit[1], hit[2]];
  }
  return `<svg class="art" viewBox="${cache[k][0]}" aria-hidden="true" style="${style}">${cache[k][1]}</svg>`;
};
export const pic = (n, style = 'width:100%') => `<svg class="art" viewBox="${art[n][0]}" aria-hidden="true" style="${style}">${art[n][1]}</svg>`;

export const ib = (n, label, c = '') => `<button class="ib ${c}" aria-label="${label}">${ic(n)}</button>`;
export const sys = '<div class="sys" aria-hidden="true"><span>9:41</span><i><svg viewBox="0 0 18 14"><path d="M9 13.5 0 3.2a13.5 13.5 0 0 1 18 0z"/></svg><svg viewBox="0 0 10 16"><rect y="2" width="10" height="14" rx="2"/><rect x="3" width="4" height="3" rx="1"/></svg></i></div>';
export const gest = '<div class="gest" aria-hidden="true"></div>';
export const dock = (cur, fab = '') => `<div class="dock">${fab ? `<button class="fab" aria-label="${fab}">${ic('plus')}</button>` : ''}<nav class="nav" aria-label="Điều hướng chính">${[['today', 'Hôm nay'], ['vocab', 'Từ vựng'], ['cards', 'Luyện tập'], ['read', 'Đọc']].map(([i, t]) => `<a href="#"${cur === i ? ' aria-current="page"' : ''}>${ic(i)}<span>${t}</span></a>`).join('')}</nav>${gest}</div>`;
export const tabBar = (t, right = '') => `<header class="bar"><h1 class="grow">${t}</h1>${right}</header>`;
export const subBar = (icon, label, title = '', right = '') => `<header class="bar in">${ib(icon, label)}<h2 class="grow">${title}</h2>${right}</header>`;
export const chip = (t, c = '', i = '') => `<button class="chip ${c}" aria-pressed="${/sel|main/.test(c)}">${c.includes('sel') ? ic('check', 'sm') : i ? ic(i, 'sm') : ''}${t}</button>`;
const ST = { m: ['s0', 'Mới'], h: ['s1', 'Đang học'], t: ['s2', 'Đã thuộc'] };
export const st = (s, extra = '') => `<span class="st">${ic(ST[s][0], 'sm')}${ST[s][1]}${extra}</span>`;
export const noVi = `<span class="novi">${ic('warn', 'sm')}Chưa có nghĩa tiếng Việt</span>`;
export const word = ([w, m, s], lead = '') => `<a class="word" href="#">${lead}<div class="grow"><div class="hd"><h3 lang="en">${w}</h3>${st(s)}</div>${m ? `<p class="cap">${m}</p>` : noVi}</div></a>`;
export const field = (id, { label, value = '', ph = '', c = '', right = '', en = false, style = '' } = {}) => `${label ? `<label for="${id}" style="${style}">${label}</label>` : ''}<div class="field ${c}"><input id="${id}" value="${value}" placeholder="${ph}"${en ? ' lang="en"' : ''}>${right}</div>`;
export const area = (id, { label, value = '', ph = '', h = 96, en = false, c = '' } = {}) => `${label ? `<label for="${id}">${label}</label>` : ''}<div class="field area ${c}"><textarea id="${id}" placeholder="${ph}" style="height:${h}px"${en ? ' lang="en"' : ''}>${value}</textarea></div>`;
export const btn = (t, c = 'primary wide', i = '') => `<button class="btn ${c}"${c.includes('off') ? ' aria-disabled="true"' : ''}>${i ? ic(i) : ''}${t}</button>`;
export const spin = '<svg class="spin" viewBox="0 0 24 24" fill="none" stroke-width="2.5" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9" stroke="var(--high)"/><path d="M12 3a9 9 0 0 1 9 9" stroke="var(--on)"/></svg>';
export const sk = (w, h = 14, mt = 0) => `<span class="sk" style="width:${w};height:${h}px;margin-top:${mt}px"></span>`;

export const top = (title, right, ticks) => `<div class="top">${sys}<header class="bar in">${ib('x', 'Thoát phiên học')}<h2 class="grow" style="text-align:center;font-size:1.25rem">${title}</h2><span class="cnt">${right}</span></header>${ticks}</div>`;
export const ticks = (n, done) => `<div class="ticks" role="progressbar" aria-label="Tiến trình phiên" aria-valuemin="0" aria-valuemax="${n}" aria-valuenow="${done}">${Array.from({ length: n }, (_, i) => `<i class="${i < done ? 'done' : i === done ? 'now' : ''}"></i>`).join('')}</div>`;

export const keyboard = (go = 'check') => `<div class="kb" aria-hidden="true">${['qwertyuiop', 'asdfghjkl'].map((r) => `<div>${[...r].map((k) => `<i>${k}</i>`).join('')}</div>`).join('')}<div><i class="w"><svg viewBox="0 0 24 24" class="ic"><path d="M12 5l7 8h-4v5H9v-5H5z"/></svg></i>${[...'zxcvbnm'].map((k) => `<i>${k}</i>`).join('')}<i class="w"><svg viewBox="0 0 24 24" class="ic"><path d="M9 6h11v12H9l-6-6zM12.5 9.500l5 5M17.500 9.500l-5 5"/></svg></i></div><div><i class="w" style="font-size:15px">?123</i><i>,</i><i class="sp"></i><i>.</i><i class="go">${ic(go)}</i></div>${gest}</div>`;
export const over = (bg, layer) => `<div inert style="display:contents">${bg}</div><div class="scrim"></div>${layer}`;
export const dialog = (title, body, acts) => `<section class="dlg" role="dialog" aria-modal="true"><h2>${title}</h2>${body}<div class="acts">${acts}</div></section>`;
export const bottomSheet = (body, foot) => `<section class="bs" role="dialog" aria-modal="true"><div class="in">${body}</div><div class="foot">${foot}</div>${gest}</section>`;
export const cover = (n, w = 112) => `<div style="flex:none;width:${w}px;border-radius:18px;background:var(--surface);padding:10px 12px;--paper:var(--lowest)">${pic(n)}</div>`;
export const empty = (art, title, msg, acts) => `<section class="card" style="padding:20px;margin-top:8px">${art}<h2 style="margin-top:16px">${title}</h2><p class="sub">${msg}</p><div style="display:grid;gap:4px;margin-top:20px">${acts}</div></section>`;
export const levels = { f: ['x', 'Quên', 'c-f'], v: ['wave', 'Mơ hồ', 'c-v'], r: ['check', 'Nhớ', 'c-r'] };
