// Chạy: node docs/design/mockups/src/build.mjs
import { readFileSync, writeFileSync } from 'node:fs';
import { art } from './art.mjs';
const here = new URL('.', import.meta.url), css = readFileSync(new URL('style.css', here), 'utf8');

// Icon giao diện: bộ Lucide (giấy phép ISC), nét 1,75
const I = {
  settings: '<path d="M4 7h9M19 7h1M4 17h1M11 17h9"/><circle cx="16" cy="7" r="2.75"/><circle cx="8" cy="17" r="2.75"/>',
  plus: '<path d="M12 5v14M5 12h14"/>', search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>',
  x: '<path d="M6 6l12 12M18 6 6 18"/>', back: '<path d="M19 12H5M11 6l-6 6 6 6"/>',
  sound: '<path d="M11 5 6.5 9H3v6h3.5L11 19zM15.5 9a4.2 4.2 0 0 1 0 6M18.3 6.2a8.2 8.2 0 0 1 0 11.6"/>',
  check: '<path d="m5 12.5 4.5 4.5L19 7.5"/>', wave: '<path d="M4 13.5c2.5-4 5.500-4 8-1.500s5.500 2.500 8-1.500"/>',
  play: '<path class="f" d="M8 5.500v13l10.500-6.500z"/>', pause: '<path d="M8.500 6v12M15.500 6v12" style="stroke-width:3.500"/>',
  right: '<path d="m9 6 6 6-6 6"/>', down: '<path d="m6 9 6 6 6-6"/>',
  warn: '<path d="M12 4 2.800 19.500h18.400zM12 10v4.200M12 17v.01"/>',
  today: '<rect x="4" y="5" width="16" height="15.500" rx="3"/><path d="M8 3v4M16 3v4M4 10h16M9 15l2.200 2.200L15 13.500"/>',
  vocab: '<path d="M5 19.500V5.500A2.500 2.500 0 0 1 7.500 3H19v18H6.500A1.500 1.500 0 0 1 5 19.500 2.500 2.500 0 0 1 7.500 17H19M10 3v7l2.500-2L15 10V3"/>',
  cards: '<rect x="8" y="3.500" width="12" height="14" rx="2.500"/><path d="M5 7.500 4 8a2 2 0 0 0-1 2.300l2 8.500A2 2 0 0 0 7.500 20.500l6-.7"/>',
  read: '<path d="M12 7v13.500M12 7c-1.500-2-4-2.500-9-2.500v13.500c5 0 7.500.5 9 2.500 1.500-2 4-2.500 9-2.500V4.500c-5 0-7.500.5-9 2.500z"/>',
  s0: '<circle cx="12" cy="12" r="8.500"/>', s1: '<circle cx="12" cy="12" r="8.500"/><path class="f" d="M12 3.500a8.500 8.500 0 0 1 0 17z"/>',
  s2: '<circle class="f" cx="12" cy="12" r="8.500"/><path d="m8.200 12.300 2.600 2.600 5-5.300" style="stroke:var(--container-lowest)"/>',
  size: '<path d="m2.500 18 5-12 5 12M4.200 14h6.600M14.500 18l3.500-8 3.500 8M15.800 15.200h4.400"/>',
  link: '<path d="M14 4h6v6M20 4l-9 9M18 14v4a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4"/>',
};
const ic = (n, c = '') => `<svg class="ic ${c}" viewBox="0 0 24 24" aria-hidden="true">${I[n]}</svg>`;
const pic = (n, c = '', alt = '') => `<svg class="${c}" viewBox="${art[n][0]}" ${alt ? `role="img" aria-label="${alt}"` : 'aria-hidden="true"'}>${art[n][1]}</svg>`;
const ib = (n, label, href, c = '') => href ? `<a class="ib ${c}" href="${href}" aria-label="${label}">${ic(n)}</a>` : `<button class="ib ${c}" aria-label="${label}">${ic(n)}</button>`;
const sys = `<div class="sys" aria-hidden="true"><span>9:41</span><i><svg viewBox="0 0 18 14"><path d="M9 13.500 0 3.200a13.500 13.500 0 0 1 18 0z"/></svg><svg viewBox="0 0 10 16"><rect y="2" width="10" height="14" rx="2"/><rect x="3" width="4" height="3" rx="1"/></svg></i></div>`;
const gest = '<div class="gest" aria-hidden="true"></div>';
const F = { today: 's02-hom-nay', vocab: 's03-tu-vung', add: 's06-them-tu', front: 's09-flashcard-truoc', back: 's09-flashcard-sau', read: 's13-trinh-doc', look: 's13-bang-tra-tu', pomo: 's15-pomodoro', seen: 'b03-tu-da-on', seenAll: 'b03-tu-da-on-dai' };
const L = Object.fromEntries(Object.entries(F).map(([k, v]) => [k, v + '.html']));
const dock = (cur, mini = false) => `<div class="dock">
${mini ? `<div class="mini"><a class="grow" href="${L.pomo}"><svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke-width="3.5" aria-hidden="true"><circle cx="12" cy="12" r="9.5" stroke="var(--container-high)"/><circle cx="12" cy="12" r="9.5" stroke="var(--on-surface)" stroke-dasharray="15.8 60" transform="rotate(-90 12 12)"/></svg><span>Đang tập trung <b>18:24</b></span></a>${ib('pause', 'Tạm dừng')}</div>` : ''}
<nav class="nav" aria-label="Điều hướng chính">${[['today', 'Hôm nay', L.today], ['vocab', 'Từ vựng', L.vocab], ['cards', 'Luyện tập', '#'], ['read', 'Đọc', L.read]].map(([i, t, h]) => `<a href="${h}"${cur === i ? ' aria-current="page"' : ''}>${ic(i)}<span>${t}</span></a>`).join('')}</nav>${gest}</div>`;

/* ---------- S-02 ---------- */
const todayBar = `<header class="bar"><div class="grow"><h1>Hôm nay</h1></div>${ib('plus', 'Thêm từ', L.add, 'tone')}${ib('settings', 'Cài đặt', '', 'tone')}</header>`;
const pomoCard = `<a class="card pomo" href="${L.pomo}"><span class="row">${pic('hourglass', 'mini-art')}<div class="grow"><h3>Pomodoro</h3><p class="cap">Tập trung 25 phút</p></div><span class="ib">${ic("play")}</span></span></a>`;
const seenCard = (n, href) => `<a class="card pomo" href="${href}"><span class="row">${pic('notebook', 'mini-art')}<div class="grow"><h3>${n} từ đã ôn hôm nay</h3><p class="cap">Xem lại từ và mức nhớ</p></div><span class="ib">${ic('right')}</span></span></a>`;
const today = (art, body, done) => `${sys}<main class="scroll">${todayBar}<section class="card review">${pic(...art)}${body}</section>${done ? seenCard(...done) : ''}${pomoCard}</main>${dock('today')}`;
const s02 = today(['cat-books', 'pic', 'Mèo ngủ trên chồng sách'], `<p class="num">13 từ chờ ôn</p><p class="sub">8 từ đến hạn, 5 từ mới</p>
<a class="btn primary wide" href="${L.front}">Ôn ngay</a><button class="btn text wide">Ôn bằng Gõ chữ</button>`, [6, L.seen]);
const s02empty = today(['open-book', 'pic', 'Cuốn sổ mở với một mầm cây'], `<h2>Lưu từ đầu tiên của bạn</h2><p class="sub">Từ bạn lưu sẽ xuất hiện ở đây khi đến lúc ôn.</p>
<a class="btn primary wide" href="${L.add}">Thêm từ</a><button class="btn text wide">Chọn bộ từ mẫu</button>`);
const s02done = today(['cat-window', 'pic', 'Mèo ngồi ngắm trăng bên cửa sổ'], `<h2>Đã ôn xong hôm nay</h2><p class="sub">Lần ôn kế tiếp: ngày mai, 7 từ.</p>
<button class="btn tonal wide">Luyện thêm</button>`, [19, L.seenAll]);

/* ---------- B-03: xếp theo Quên, Mơ hồ, Nhớ (BR-16) ---------- */
const s03b = (bg, back, groups) => {
  const n = groups.flat().length;
  return `<div class="under" inert>${bg}</div><a class="scrim" href="${back}" aria-label="Đóng"></a><section class="dlg" role="dialog" aria-modal="true" aria-labelledby="dt"><h2 id="dt">${n} từ đã ôn hôm nay</h2>
<div class="in" tabindex="0" role="group" aria-label="Danh sách từ">${[['x', 'Quên'], ['wave', 'Mơ hồ'], ['check', 'Nhớ']].map(([i, t], k) => groups[k].length ? `<h3 class="lv">${ic(i, 'sm')}${t}</h3>${groups[k].map(([w, m]) => `<a class="seen" href="#"><b lang="en">${w}</b>${m ? `<span class="cap">${m}</span>` : `<span class="novi" style="margin:0">${ic('warn', 'sm')}Chưa có nghĩa tiếng Việt</span>`}</a>`).join('')}` : '').join('')}</div>
<div class="ft"><a class="btn tonal wide" id="close" href="${back}">Đóng</a></div></section><script>const c=document.getElementById('close');c.focus({focusVisible:false});addEventListener('keydown',e=>{if(e.key==='Escape')c.click()})</script>`;
};
const G6 = [[['bakery', 'tiệm bánh']], [['hungry', 'đói'], ['umbrella', 'cái ô']], [['coat', 'áo khoác'], ['happy', 'mừng, vui, hạnh phúc'], ['loaf', 'ổ bánh mì']]];
const G13 = [[['stubborn', 'bướng bỉnh'], ['linger', 'nán lại']], [['reluctant', 'miễn cưỡng'], ['curious', null], ['harvest', 'mùa gặt']], [['narrow', 'hẹp'], ['gather', 'tập hợp, thu thập'], ['wander', 'lang thang'], ['quiet', 'yên tĩnh'], ['borrow', 'mượn'], ['gentle', 'dịu dàng'], ['hurry', 'vội vàng'], ['shelter', 'nơi trú']]];
const b03 = s03b(s02, L.today, G6), b03all = s03b(s02done, 's02-da-on-xong.html', G6.map((g, i) => [...g, ...G13[i]]));

/* ---------- S-03 ---------- */
const st = { m: ['s0', 'Mới'], h: ['s1', 'Đang học'], t: ['s2', 'Đã thuộc'] };
const W = [['reluctant', '/ɹɪˈlʌktənt/', 'miễn cưỡng', 'h'], ['happy', '/ˈhæpi/', 'mừng, vui, hạnh phúc', 't'], ['wander', '/ˈwɒndə/', 'lang thang', 'm'], ['curious', '/ˈkjʊə.ɹi.əs/', null, 'm'], ['narrow', '/ˈnæɹəʊ/', 'hẹp', 'h'], ['gather', '/ˈɡæðə/', 'tập hợp, thu thập', 'h']];
const decks = [['cover-kite', 'Du lịch', 24], ['cover-lamp', 'Từ trong sách', 41], ['cover-cup', 'Đời sống', 36], ['cover-plant', 'Bộ từ mẫu', 20]];
const s03 = (mini) => `${sys}<main class="scroll"><header class="bar"><h1 class="grow">Từ vựng</h1>${ib('plus', 'Thêm từ', L.add, 'tone')}</header>
<div class="search">${ic('search')}<input type="search" placeholder="Tìm từ hoặc nghĩa" aria-label="Tìm từ hoặc nghĩa"></div>
<div class="sec"><h2>Bộ từ</h2><a href="#">Xem tất cả</a></div>
<div class="decks">${decks.map(([a, n, c]) => `<a class="deck" href="#"><div class="pic">${pic(a)}</div><h3>${n}</h3><p class="cap">${c} từ</p></a>`).join('')}</div>
<div class="sec" style="margin-top:8px"><h2>Từ</h2><span class="cap">104 từ</span></div>
<div class="chips" role="group" aria-label="Lọc từ">${['Tất cả', 'Mới', 'Đang học', 'Đã thuộc', 'Thiếu nghĩa', 'Chưa có nghĩa Việt'].map((t, i) => `<button class="chip" aria-pressed="${!i}">${t}</button>`).join('')}</div>
<div class="card words">${W.map(([w, p, m, s]) => `<a class="word" href="#"><div class="grow"><div class="hd"><h3 lang="en">${w}</h3><span class="st">${ic(st[s][0], 'sm')}${st[s][1]}</span></div>${m ? `<p class="cap">${m}</p>` : `<p class="novi" style="margin:0">${ic('warn', 'sm')}Chưa có nghĩa tiếng Việt</p>`}</div></a>`).join('')}</div>
</main>${dock('vocab', mini)}`;

/* ---------- S-06 ---------- */
const s06 = `${sys}<header class="bar in">${ib('x', 'Đóng', L.vocab)}<h2 class="grow">Thêm từ</h2></header>
<main class="scroll"><label for="w">Từ tiếng Anh</label><div class="field big"><input id="w" value="curious" lang="en" autocapitalize="off">${ib('search', 'Tra lại')}</div>
<div class="found">${ib('sound', 'Nghe phát âm')}<span class="ipa">/ˈkjʊə.ɹi.əs/</span><span class="tag">tính từ</span></div>
<section class="warn"><div class="row">${ic('warn')}<div>Chưa có nghĩa tiếng Việt<p>Từ điển chỉ có định nghĩa tiếng Anh cho nghĩa chính. Bạn vẫn lưu và ôn được.</p></div></div>
<label for="vi">Nghĩa tiếng Việt (không bắt buộc)</label><div class="field"><input id="vi" placeholder="Ví dụ: tò mò"></div></section>
<h3 style="margin:24px 0 10px">Chọn nghĩa chính</h3>
<div class="card senses" role="radiogroup" aria-label="Nghĩa chính">${[['Tending to ask questions, or to want to explore or investigate.', 1], ['Caused by curiosity.', 0], ['Leading one to ask questions about; somewhat odd or unusual.', 0]].map(([d, on]) => `<button class="sense ${on ? 'on' : ''}" role="radio" aria-checked="${!!on}"><span class="radio"></span><span><span lang="en">${d}</span>${on ? '' : '<br><span class="novi">Chưa có nghĩa tiếng Việt</span>'}</span></button>`).join('')}</div>
<h3 style="margin:24px 0 10px">Bộ từ</h3><div class="chips"><button class="chip" aria-pressed="false">Du lịch</button><button class="chip" aria-pressed="false">Từ trong sách</button><button class="chip" aria-pressed="false">${ic('plus', 'sm')}Bộ mới</button></div>
<label for="note" style="margin-top:24px">Ghi chú</label><div class="field"><input id="note" placeholder="Thêm ghi chú"></div></main>
<div class="foot"><a class="btn primary wide" href="${L.vocab}">Lưu từ</a></div>${gest}`;

/* ---------- S-09 ---------- */
const top = `<div class="top">${sys}<header class="bar">${ib('x', 'Thoát phiên học', L.today)}<div class="grow" style="text-align:center"><h2>Ôn hôm nay</h2></div><span style="min-width:48px;text-align:center;font-weight:600">4/13</span></header>
<div class="ticks" role="progressbar" aria-label="Tiến trình phiên" aria-valuemin="0" aria-valuemax="13" aria-valuenow="3">${Array.from({ length: 13 }, (_, i) => `<i class="${i < 3 ? 'ok' : i === 3 ? 'now' : ''}"></i>`).join('')}</div></div>`;
const s09a = `${top}<main class="sheet"><div class="front"><div class="disc"><span class="term" lang="en">reluctant</span><span class="ipa">/ɹɪˈlʌktənt/</span>${ib('sound', 'Nghe phát âm', '', 'tone')}</div><p class="cap">Nhớ nghĩa của từ, rồi lật thẻ.</p></div>
<div class="pad"><a class="btn tonal wide" href="${L.back}">Lật thẻ</a></div><div style="height:8px"></div>${gest}</main>`;
const s09b = `${top}<main class="sheet"><div class="back"><div class="row"><div style="flex:1;min-width:0"><h2 lang="en" style="font-size:1.375rem">reluctant</h2><span class="ipa">/ɹɪˈlʌktənt/</span> <span class="tag">tính từ</span></div>${ib('sound', 'Nghe phát âm')}</div>
<p class="mean">miễn cưỡng</p><p class="sub" lang="en">Not wanting to take some action; unwilling to do something.</p>
<div class="ex" lang="en">She was <b>reluctant</b> to lend him the money.</div>
<button class="more" aria-expanded="false"><span>2 nghĩa khác</span>${ic('down')}</button></div>
<div class="rate" role="group" aria-label="Bạn nhớ từ này đến đâu?">${[['x', 'Quên'], ['wave', 'Mơ hồ'], ['check', 'Nhớ']].map(([i, t]) => `<button>${ic(i)}${t}</button>`).join('')}</div><div style="height:8px"></div>${gest}</main>`;

/* ---------- S-13, B-02 (bài tự viết) ---------- */
const m = (t) => `<mark>${t}</mark>`;
const s13 = (look) => `${sys}<header class="bar in">${ib('back', 'Quay lại', L.today)}<div class="grow"></div>${ib('size', 'Cỡ chữ')}</header>
<main class="scroll read"><h1 lang="en">The Last Bus</h1><p class="cap">Bài thư viện, 6 từ đã lưu</p><div lang="en">
<p class="t">Mina was ${m('reluctant')} to leave the library. Rain was ${m('running')} down the tall windows, and the reading room was ${m('quiet')}. She ${m('gathered')} her books, put on her coat and stepped outside. The last bus had already gone.</p>
<p class="t">So she <a href="${L.look}">${look ? '<mark class="sel">wandered</mark>' : 'wandered'}</a> through the ${m('narrow')} streets of the old town. A baker was closing his shop. He looked at her wet shoes and gave her a small loaf of bread, still warm.</p>
<p class="t">“Take it,” he said. “Nobody should walk home hungry.”</p>
<p class="t">Mina laughed. She had missed her bus, but she was ${m('happy')}.</p></div>
<button class="btn primary wide" style="margin-top:28px">Đã đọc xong</button></main>${gest}
${look ? `<a class="scrim" href="${L.read}" aria-label="Đóng bảng tra từ"></a><section class="bs" role="dialog" aria-label="Tra từ wander"><div class="grab"></div><div class="in">
<div class="row"><div style="flex:1;min-width:0"><h1 lang="en">wander</h1><span class="ipa">/ˈwɒndə/</span> <span class="tag">động từ</span></div>${ib('sound', 'Nghe phát âm')}</div>
<p class="vi">lang thang</p><p class="sub" lang="en">To move without purpose or specified destination.</p>
<button class="more" aria-expanded="false" style="margin-top:0"><span>Chọn nghĩa khác</span>${ic('down')}</button>
<div class="chips" role="group" aria-label="Bộ từ"><button class="chip on" aria-pressed="true" style="background:var(--container-high);color:inherit">${ic('check', 'sm')}Từ trong sách</button><button class="chip" aria-pressed="false">Du lịch</button><button class="chip" aria-pressed="false">Đời sống</button></div>
<div class="base cap"><span>Lưu dạng gốc của <b lang="en">wandered</b></span><button class="src">Đổi dạng</button></div>
<a class="src" href="https://en.wiktionary.org/wiki/wander">Xem trên Wiktionary${ic('link', 'sm')}</a></div>
<div class="foot" style="padding-top:4px"><a class="btn primary wide" href="${L.read}">Lưu từ</a></div>${gest}</section>` : ''}`;

/* ---------- S-15: 18:24 còn lại trên 25:00 ---------- */
const frac = 1 - (18 * 60 + 24) / 1500, R = 148, C = 2 * Math.PI * R, ang = frac * 2 * Math.PI;
const s15 = `${sys}<header class="bar in">${ib('back', 'Quay lại', L.today)}<h2 class="grow">Pomodoro</h2></header><main class="focus">
<div class="ring" role="timer" aria-label="Còn 18 phút 24 giây"><svg viewBox="0 0 312 312" aria-hidden="true"><circle cx="156" cy="156" r="${R}" fill="none" stroke="var(--container-high)" stroke-width="5"/><circle cx="156" cy="156" r="${R}" fill="none" stroke="var(--on-surface)" stroke-width="6" stroke-linecap="round" stroke-dasharray="${(C * frac).toFixed(1)} ${C.toFixed(1)}" transform="rotate(-90 156 156)"/><circle cx="${(156 + R * Math.sin(ang)).toFixed(1)}" cy="${(156 - R * Math.cos(ang)).toFixed(1)}" r="8" fill="var(--surface)" stroke="var(--on-surface)" stroke-width="4"/></svg>
<div class="face">${pic('hourglass')}<span class="time">18:24</span></div></div>
<div><h2>Đang tập trung</h2><p class="sub">Chặng 2 trong 4, sau đó nghỉ 5 phút</p><div class="legs" aria-hidden="true"><i class="f"></i><i class="h"></i><i></i><i></i></div></div>
<div><div class="ctl"><button class="play" aria-label="Tạm dừng">${ic('pause')}</button></div><button class="btn text" style="margin-top:8px">Dừng</button></div>
<p class="cap">Hôm nay đã hoàn thành 1 chặng</p></main>${gest}`;

const pages = [
  [F.today, 'S-02 Hôm nay', s02], ['s02-chua-co-tu', 'S-02 Chưa có từ', s02empty], ['s02-da-on-xong', 'S-02 Đã ôn xong', s02done],
  [F.seen, 'B-03 Từ đã ôn hôm nay', b03], [F.seenAll, 'B-03 Khi có nhiều từ', b03all],
  [F.vocab, 'S-03 Từ vựng', s03(false)], ['s03-dang-tap-trung', 'S-03 Khi Pomodoro chạy', s03(true)], [F.add, 'S-06 Thêm từ', s06],
  [F.front, 'S-09 Flashcard, mặt trước', s09a], [F.back, 'S-09 Flashcard, mặt sau', s09b],
  [F.read, 'S-13 Trình đọc', s13(false)], [F.look, 'S-13 và B-02 Bảng tra từ', s13(true)], [F.pomo, 'S-15 Pomodoro', s15]];
const fonts = '<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin><link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Noto+Sans:wght@400&display=swap">';
// ?theme=dark đổi giao diện, ?font=2 phóng chữ 200%. Tham số được giữ khi bấm sang màn khác.
const js = `<script>const q=new URLSearchParams(location.search);document.documentElement.dataset.theme=q.get('theme')||'light';if(q.get('font'))document.documentElement.style.fontSize=16*q.get('font')+'px';addEventListener('click',e=>{const a=e.target.closest('a');if(!a)return;const h=a.getAttribute('href');if(h==='#')e.preventDefault();else if(!h.startsWith('http')&&location.search){e.preventDefault();location.href=h+location.search}})</script>`;
const doc = (t, body, extra = '') => `<!doctype html><html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover"><title>${t} | Wordnote</title>${fonts}<style>${css}${extra}</style>${js}</head><body>${body}</body></html>`;
for (const [n, t, b] of pages) writeFileSync(new URL(`../${n}.html`, here), doc(t, `<div class="screen">${b}</div>`));
writeFileSync(new URL('../index.html', here), doc('Mockup', `<header><h1>Wordnote, mockup giai đoạn 1</h1><button class="btn primary" id="th">Đổi sáng/tối</button></header><main>${pages.map(([n, t]) => `<figure><iframe src="${n}.html" title="${t}" loading="lazy"></iframe><figcaption><a href="${n}.html">${t}</a></figcaption></figure>`).join('')}</main>
<script>th.onclick=()=>{const r=document.documentElement,t=r.dataset.theme==='dark'?'light':'dark';r.dataset.theme=t;document.querySelectorAll('iframe').forEach(f=>f.src=f.src.split('?')[0]+'?theme='+t)}</script>`,
  'body{padding:32px}body>header{display:flex;flex-wrap:wrap;gap:16px;align-items:center;justify-content:space-between;margin-bottom:32px}body>main{display:grid;grid-template-columns:repeat(auto-fill,412px);gap:40px 32px;justify-content:center}iframe{width:412px;height:915px;border:0;border-radius:40px;box-shadow:0 0 0 1px var(--container-high)}figcaption{padding:12px 16px;font-weight:600}'));
writeFileSync('/tmp/wn-pages.json', JSON.stringify(pages.map((p) => p[0])));
console.log(pages.length + ' màn hình');
