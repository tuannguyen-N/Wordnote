/* Mockup bấm được. Tham số: ?theme=dark  ?font=2  ?state=trong|xong  ?timer=1
   Địa chỉ màn hình: #hom-nay #da-on #tu-vung #tu-vung/bo #them/curious #on #on/lat #doc #doc/wandered #pomodoro */
const q = new URLSearchParams(location.search);
const calm = matchMedia('(prefers-reduced-motion:reduce)').matches;
const $ = (s, e = document) => e.querySelector(s), $$ = (s, e = document) => [...e.querySelectorAll(s)];
const esc = (s) => String(s).replace(/[&<>"]/g, (c) => `&#${c.charCodeAt()};`);
// Icon: Lucide (giấy phép ISC), có chỉnh sửa
const I = {
  gear: '<path d="M4 7h9M19 7h1M4 17h1M11 17h9"/><circle cx="16" cy="7" r="2.75"/><circle cx="8" cy="17" r="2.75"/>',
  plus: '<path d="M12 5v14M5 12h14"/>', search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>', x: '<path d="M6 6l12 12M18 6 6 18"/>',
  back: '<path d="M19 12H5M11 6l-6 6 6 6"/>', sound: '<path d="M11 5 6.500 9H3v6h3.500L11 19zM15.500 9a4.200 4.200 0 0 1 0 6M18.300 6.200a8.200 8.200 0 0 1 0 11.600"/>',
  check: '<path d="m5 12.500 4.500 4.500L19 7.500"/>', wave: '<path d="M4 13.500c2.500-4 5.500-4 8-1.500s5.500 2.500 8-1.500"/>',
  play: '<path class="f" d="M8 5.500v13l10.500-6.500z"/>', pause: '<path d="M8.500 6v12M15.500 6v12" style="stroke-width:3.500"/>', right: '<path d="m9 6 6 6-6 6"/>',
  warn: '<path d="M12 4 2.800 19.500h18.400zM12 10v4.200M12 17v.01"/>', link: '<path d="M14 4h6v6M20 4l-9 9M18 14v4a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4"/>',
  size: '<path d="m2.500 18 5-12 5 12M4.200 14h6.600M14.500 18l3.500-8 3.500 8M15.800 15.200h4.400"/>',
  'hom-nay': '<rect x="4" y="5" width="16" height="15.500" rx="3"/><path d="M8 3v4M16 3v4M4 10h16M9 15l2.200 2.200L15 13.500"/>',
  'tu-vung': '<path d="M5 19.500V5.500A2.500 2.500 0 0 1 7.500 3H19v18H6.500A1.500 1.500 0 0 1 5 19.500 2.500 2.500 0 0 1 7.500 17H19"/>',
  cards: '<rect x="8" y="3.500" width="12" height="14" rx="2.500"/><path d="M5 7.500 4 8a2 2 0 0 0-1 2.300l2 8.500A2 2 0 0 0 7.500 20.500l6-.7"/>',
  doc: '<path d="M12 7v13.500M12 7c-1.500-2-4-2.500-9-2.500v13.500c5 0 7.500.5 9 2.500 1.500-2 4-2.500 9-2.500V4.500c-5 0-7.500.5-9 2.500z"/>',
  s0: '<circle cx="12" cy="12" r="8"/>', s1: '<circle cx="12" cy="12" r="8"/><path class="f" d="M12 4a8 8 0 0 1 0 16z"/>', s2: '<circle class="f" cx="12" cy="12" r="8"/>',
};
const ic = (n, c = '') => `<svg class="ic ${c}" viewBox="0 0 24 24" aria-hidden="true">${I[n]}</svg>`;
const ib = (n, label, act) => `<button class="ib" aria-label="${label}" data-act="${act}">${ic(n)}</button>`;
const RATE = [['x', 'Quên'], ['wave', 'Mơ hồ'], ['check', 'Nhớ']], STATE = ['Mới', 'Đang học', 'Đã thuộc'];
const state = (w) => w.isNew ? 0 : w.iv >= 21 ? 2 : 1;
const novi = `<span class="novi">${ic('warn', 's')}Chưa có nghĩa tiếng Việt</span>`;
const say = (w) => `say:${w}`;

let words = q.get('state') === 'trong' ? [] : WORDS;
const RQ = q.get('state') === 'xong';
const isDue = (w) => w.isNew || w.due <= 0;
const due = () => [...words.filter((w) => !w.isNew && w.due <= 0).sort((a, b) => a.due - b.due), ...words.filter((w) => w.isNew).slice(0, 10)];
const seen = () => words.filter((w) => w.last !== null).sort((a, b) => a.last - b.last);
const find = (list, t) => list.find((w) => w.text === t || w.forms?.includes(t));

/* BR-12, chỉ áp dụng khi từ đang đến hạn (BR-10) */
function schedule(w, r) {
  if (isDue(w)) {
    const rd = (n) => Math.min(365, Math.floor(n + 0.5));
    if (r === 0) { w.st = 0; w.iv = 1; w.ease = Math.max(1.3, w.ease - 0.2); }
    else if (r === 1) { w.iv = rd(Math.max(1, w.iv * 1.2)); w.ease = Math.max(1.3, w.ease - 0.15); }
    else { w.st++; w.iv = w.st === 1 ? 1 : w.st === 2 ? 3 : rd(Math.max(w.iv + 1, w.iv * w.ease)); w.ease = Math.min(2.5, w.ease + 0.05); }
    w.due = w.iv; w.isNew = false;
  }
  w.last = r;
}
if (RQ) words.forEach((w, i) => isDue(w) && schedule(w, [2, 2, 1, 2, 0][i % 5]));

/* Pomodoro: tính từ mốc kết thúc (BR-52) */
const FULL = 25 * 60;
const timer = { on: false, end: 0, left: FULL, live: false };
if (q.get('timer')) Object.assign(timer, { live: true, on: q.get('timer') !== 'dung', left: 18 * 60 + 24, end: Date.now() + (18 * 60 + 24) * 1000 + 900 });
const left = () => timer.on ? Math.max(0, Math.floor((timer.end - Date.now()) / 1000)) : timer.left;
const mmss = (s) => `${String(s / 60 | 0).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`;
const toggle = () => { if (timer.on) { timer.left = left(); timer.on = false; } else { timer.end = Date.now() + timer.left * 1000 + 900; timer.on = timer.live = true; } };
const stop = () => Object.assign(timer, { on: false, live: false, left: FULL });

const nav = (cur) => `${timer.live ? `<div class="mini" style="--left:${left() / FULL}"><a href="#pomodoro"><span>${timer.on ? 'Đang tập trung' : 'Đang tạm dừng'}</span><b data-clock>${mmss(left())}</b></a>${ib(timer.on ? 'pause' : 'play', timer.on ? 'Tạm dừng' : 'Tiếp tục', 'toggle')}</div>` : ''}
<nav class="nav" aria-label="Điều hướng chính">${[['hom-nay', 'Hôm nay'], ['tu-vung', 'Từ vựng'], ['cards', 'Luyện tập'], ['doc', 'Đọc']].map(([i, t]) => `<a href="#${i}"${i === cur ? ' aria-current="page"' : ''}><i>${ic(i)}</i>${t}</a>`).join('')}</nav>`;
const wall = (ws, c = '') => `<p class="wall ${c}" lang="en">${ws.slice(0, 10).map((w) => `<span>${esc(w.text)}</span> `).join('')}</p>${ws.length > 10 ? `<p class="lab">và ${ws.length - 10} từ khác</p>` : ''}`;

function today() {
  const d = due(), old = d.filter((w) => !w.isNew), fresh = d.filter((w) => w.isNew), n = seen().length;
  const next = Math.min(...words.map((w) => w.due)), many = words.filter((w) => w.due === next).length;
  const title = !words.length ? 'Hôm nay' : d.length ? `${d.length} từ chờ ôn hôm nay` : 'Đã ôn xong hôm nay';
  const body = !words.length
    ? `<p class="lab one">Lưu từ đầu tiên của bạn</p><form class="first" data-form="first"><input aria-label="Từ tiếng Anh" placeholder="Gõ một từ" lang="en" autocapitalize="off" autocomplete="off" spellcheck="false"></form><button class="btn" data-act="first">Thêm từ</button><button class="btn bare" data-act="soon">Chọn bộ từ mẫu</button>`
    : d.length ? `${old.length ? `<p class="lab">${old.length} từ đến hạn</p>${wall(old)}` : ''}${fresh.length ? `<p class="lab">${fresh.length} từ mới</p>${wall(fresh, 'new')}` : ''}<div class="acts"><button class="btn" data-act="start">Ôn ngay</button><button class="btn bare" data-act="soon">Ôn bằng Gõ chữ</button></div>`
    : `<p class="big">${next === 1 ? 'Ngày mai' : `Sau ${next} ngày`} có ${many} từ cần ôn.</p><div class="acts"><button class="btn" data-act="soon">Luyện thêm</button></div>`;
  $('#s-hom-nay').innerHTML = `<main class="scroll"><div class="slab"><header class="bar"><h1 tabindex="-1">${title}</h1>${ib('plus', 'Thêm từ', 'go:them')}${ib('gear', 'Cài đặt', 'soon')}</header><div class="in">${body}</div></div>
<div class="rows">${n ? `<a class="rowb" href="#da-on"><span><b>${n} từ đã ôn hôm nay</b></span><i class="ib">${ic('right')}</i></a>` : ''}
${timer.live ? '' : `<a class="rowb" href="#pomodoro"><span><b>Pomodoro</b><span class="dim">Tập trung 25 phút</span></span><i class="go">${ic('play')}</i></a>`}</div></main>${nav('hom-nay')}`;
}

/* Từ vựng */
let filter = 0, term = '';
const FILTERS = [['Tất cả', () => 1], ['Mới', (w) => state(w) === 0], ['Đang học', (w) => state(w) === 1], ['Đã thuộc', (w) => state(w) === 2], ['Thiếu nghĩa', (w) => !w.senses[0].vi && !w.senses[0].en], ['Chưa có nghĩa Việt', (w) => !w.senses[0].vi]];
const plain = (s) => s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd');
function wordList() {
  const t = plain(term.trim());
  const r = words.filter((w) => FILTERS[filter][1](w) && (!t || plain(w.text + ' ' + (w.senses[0].vi || '')).includes(t))).sort((a, b) => a.text.localeCompare(b.text));
  $('#list').innerHTML = r.length ? r.map((w) => `<button class="word" data-act="soon"><b lang="en">${esc(w.text)}</b><span class="stt">${ic('s' + state(w), 's')}${STATE[state(w)]}</span><span class="m">${w.senses[0].vi ? esc(w.senses[0].vi) : w.senses[0].en ? novi : `<span class="novi">${ic('warn', 's')}Thiếu nghĩa</span>`}</span></button>`).join('')
    : t ? `<div class="none"><p>Không có từ nào khớp với “${esc(term.trim())}”.</p><button class="btn" data-act="go:them/${encodeURIComponent(term.trim().toLowerCase())}">Thêm “${esc(term.trim())}”</button></div>` : `<div class="none"><p>${words.length ? 'Không có từ nào trong bộ lọc này.' : 'Bạn chưa lưu từ nào.'}</p></div>`;
}
function vocab(sub) {
  const decks = DECKS.map((d) => [d, words.filter((w) => w.decks.includes(d))]);
  $('#s-tu-vung').innerHTML = `<header class="bar"><h1 tabindex="-1">Từ vựng</h1>${ib('plus', 'Thêm từ', 'go:them')}</header>
<div class="tabs"><a href="#tu-vung"${sub ? '' : ' aria-current="true"'}>Từ<span>${words.length}</span></a><a href="#tu-vung/bo"${sub ? ' aria-current="true"' : ''}>Bộ từ<span>${DECKS.length}</span></a></div>
<main class="scroll">${sub ? `<div style="padding:8px 0">${decks.map(([d, l]) => `<button class="deck" data-act="soon"><b>${d}</b><span class="dim" style="margin-left:8px;white-space:nowrap">${l.length} từ</span><br><span class="dim" lang="en">${l.slice(0, 5).map((w) => esc(w.text)).join(', ')}</span></button>`).join('')}</div>`
    : `<label class="search" style="margin-top:16px">${ic('search')}<input type="search" id="find" placeholder="Tìm từ, nghĩa" aria-label="Tìm từ hoặc nghĩa" value="${esc(term)}"></label><div class="chips" role="group" aria-label="Lọc từ">${FILTERS.map(([t], i) => `<button class="chip" aria-pressed="${i === filter}" data-act="filter:${i}">${t}</button>`).join('')}</div><div id="list"></div>`}</main>${nav('tu-vung')}`;
  if (!sub) wordList();
}

/* Chọn nghĩa, dùng chung cho Thêm từ và Bảng tra từ (BR-08) */
const draft = { w: null, pick: 0, vi: '', decks: [], form: null };
const open = (w, form) => { if (draft.w !== w || draft.form !== form) Object.assign(draft, { w, pick: 0, vi: '', decks: form ? ['Từ trong sách'] : [], form, asIs: false }); };
const senses = (w) => `<div role="radiogroup" aria-label="Nghĩa chính">${w.senses.map((s, i) => `<div class="sense ${i === draft.pick ? 'on' : ''}"><label><input type="radio" name="sense" value="${i}"${i === draft.pick ? ' checked' : ''}><span>${s.vi ? `<span class="vi">${s.vi}</span>` : ''}<span lang="en">${s.en}</span>${s.vi ? '' : `<br>${novi}`}</span></label>${!s.vi && i === draft.pick ? `<div class="miss"><label for="vi" class="sm dim">Nhập nghĩa của bạn, có thể bỏ qua</label><input class="txt" id="vi" value="${esc(draft.vi)}" placeholder="Nghĩa tiếng Việt"></div>` : ''}</div>`).join('')}</div>`;
const deckChips = () => `<div class="chips wrap" role="group" aria-label="Bộ từ">${DECKS.map((d) => `<button class="chip" aria-pressed="${draft.decks.includes(d)}" data-act="deck:${d}">${draft.decks.includes(d) ? ic('check', 's') : ''}${d}</button>`).join('')}</div>`;
const ph = (w) => `<div class="ph">${ib('sound', 'Nghe phát âm', say(w.text))}<span class="ipa">${w.ipa}</span><span class="dim">${w.pos}</span></div>`;
function add(raw) {
  const t = decodeURIComponent(raw || '').trim().toLowerCase(), have = t && find(words, t), hit = t && !have && find(DICT, t);
  if (t && !have) open(hit || (draft.w?.text === t ? draft.w : { text: t, senses: [{ vi: null, en: '' }] }), null);
  const mid = !t ? '<p class="dim" style="margin-top:16px">Gõ một từ rồi bấm tra. Nghĩa và phiên âm sẽ được điền sẵn.</p>'
    : have ? `<div class="note"><b>Bạn đã lưu từ này.</b><p>${esc(have.senses[0].vi || have.senses[0].en)}</p></div>`
    : hit ? `${ph(hit)}<h2 class="lab2" style="margin-top:12px">Chọn nghĩa chính</h2>${senses(hit)}`
    : `<div class="note"><b>Từ điển mẫu không có “${esc(t)}”.</b><p>Bạn vẫn có thể nhập nghĩa bằng tay và lưu.</p></div><label class="lab2" for="vi">Nghĩa tiếng Việt</label><input class="txt" id="vi" value="${esc(draft.vi)}">`;
  $('#s-them').innerHTML = `<header class="bar">${ib('x', 'Đóng', 'back:tu-vung')}<h1 tabindex="-1" style="padding-left:4px">Thêm từ</h1></header><main class="scroll pad"><form class="ask" data-form="add"><input id="w" aria-label="Từ tiếng Anh" value="${esc(t)}" placeholder="Từ mới" lang="en" autocapitalize="off" autocomplete="off" spellcheck="false">${ib('search', 'Tra từ', 'look')}</form>${mid}
${t && !have ? `<h2 class="lab2" style="margin-top:24px">Bộ từ</h2>${deckChips()}<label class="lab2" for="note" style="margin-top:12px">Ghi chú</label><input class="txt" id="note" placeholder="Thêm ghi chú" style="margin-bottom:16px">` : ''}</main>
<div class="foot"><button class="btn" data-act="save"${t && !have ? '' : ' disabled'}>Lưu từ</button></div>`;
}
function save() {
  const { w, pick, vi, decks, form, asIs } = draft, s = w.senses.map((o) => ({ ...o }));
  if (vi.trim()) s[pick].vi = vi.trim();
  s.unshift(...s.splice(pick, 1));
  const text = asIs ? form : w.text;
  words.push({ ...w, text, forms: [...(w.forms || []), w.text], ipa: w.ipa || '', pos: w.pos || '', senses: s, ex: '', decks, isNew: true, due: 0, iv: 0, ease: 2.5, st: 0, last: null });
  Object.assign(draft, { w: null });
  toast(`Đã lưu “${text}”`);
  return form;
}

/* Phiên ôn */
let ses = null;
const begin = () => { const l = due().slice(0, 20); ses = l.length ? { queue: l, total: l.length, done: 0, again: new Map() } : null; };
function fit() {
  const t = $('.term'); if (!t || $('#s-on').classList.contains('lat')) return;
  t.style.fontSize = '100px'; t.style.whiteSpace = 'nowrap'; t.style.maxWidth = 'none';
  const room = $('.card').clientWidth - 40, wide = t.getBoundingClientRect().width;
  t.style.cssText = `font-size:${Math.max(36, Math.min(116, 99 * room / wide))}px`;
}
function card(flip) {
  const s = $('#s-on'), w = ses.queue[0];
  s.classList.toggle('lat', flip);
  const m = w.senses[0], ex = esc(w.ex).replace(new RegExp(`\\b(${[w.text, ...(w.forms || [])].sort((a, b) => b.length - a.length).join('|')})\\b`, 'i'), '<mark>$1</mark>');
  s.innerHTML = `<header class="bar">${ib('x', 'Thoát phiên ôn', 'go:hom-nay')}<h1 tabindex="-1" style="padding-left:4px">Ôn hôm nay</h1><span class="count">${ses.done}/${ses.total}<span hidden> từ đã xong</span></span></header>
<div class="prog" role="progressbar" aria-label="Từ đã xong" aria-valuemin="0" aria-valuemax="${ses.total}" aria-valuenow="${ses.done}" style="--p:${ses.done / ses.total}"><i></i></div>
<main class="card"${flip ? '' : ' data-act="flip"'}><h2 class="term" lang="en">${esc(w.text)}</h2>${ph(w)}
${flip ? `<div class="ans">${m.vi ? `<p class="mean">${esc(m.vi)}</p>${m.en ? `<p lang="en">${m.en}</p>` : ''}` : `<p class="mean en" lang="en">${m.en || 'Chưa có nghĩa'}</p>${novi}`}${ex ? `<p class="ex" lang="en">${ex}</p>` : ''}</div>` : ''}</main>
<div class="foot">${flip ? `<div class="rate" role="group" aria-label="Bạn nhớ từ này đến đâu?">${RATE.map(([i, t], r) => `<button data-act="rate:${r}">${ic(i)}${t}</button>`).join('')}</div>` : '<button class="btn" data-act="flip">Lật thẻ</button>'}</div>`;
  fit();
}
const ease = { duration: 300, easing: 'cubic-bezier(.2,.8,.2,1)' };
function flipCard() {
  const a = $('.term').getBoundingClientRect();
  history.replaceState(null, '', '#on/lat'); card(true); $('#s-on h1').focus();
  if (calm) return;
  const t = $('.term'), b = t.getBoundingClientRect();
  t.animate([{ transform: `translate(${a.x - b.x}px,${a.y - b.y}px) scale(${a.width / b.width})` , color: '#fff' }, { transform: 'none' }], ease);
  $('.ans').animate([{ opacity: 0, transform: 'translateY(16px)' }, { opacity: 0, transform: 'translateY(16px)', offset: .3 }, { opacity: 1, transform: 'none' }], { ...ease, duration: 380 });
}
function rate(r) {
  const w = ses.queue.shift(), k = ses.again.get(w) || 0;
  schedule(w, r);
  if (r < 2 && k < 3) { ses.again.set(w, k + 1); ses.queue.splice(Math.min(3, ses.queue.length), 0, w); } else ses.done++;
  if (!ses.queue.length) { ses = null; go('hom-nay'); return; }
  history.replaceState(null, '', '#on'); card(false); $('#s-on h1').focus();
  if (!calm) $('.card').animate([{ opacity: 0, transform: 'translateX(28px)' }, { opacity: 1, transform: 'none' }], { ...ease, duration: 220 });
}

/* Đọc */
let size = 0;
function reader(cur) {
  const s = $('#s-doc');
  if (!s.firstChild) s.innerHTML = `<header class="bar">${ib('back', 'Quay lại', 'go:hom-nay')}<span style="flex:1"></span>${ib('size', 'Đổi cỡ chữ', 'size')}</header><main class="scroll read"><h1 lang="en" tabindex="-1">${STORY.title}</h1><p class="dim" id="kept"></p><div lang="en">${STORY.body.map((p) => `<p class="t">${p.replace(/[A-Za-z]+/g, (t) => find(WORDS, t.toLowerCase()) || find(DICT, t.toLowerCase()) ? `<button data-w="${t.toLowerCase()}">${t}</button>` : `<span data-w="${t.toLowerCase()}">${t}</span>`)}</p>`).join('')}</div><button class="btn" style="margin-top:32px" data-act="soon">Đã đọc xong</button></main>`;
  const got = new Set();
  $$('[data-w]', s).forEach((e) => { const w = find(words, e.dataset.w); if (w) got.add(w); e.classList.toggle('kept', !!w); e.classList.toggle('cur', e.dataset.w === cur); });
  $('#kept').textContent = `Bài thư viện, ${got.size} từ đã lưu`;
  if (cur) { const e = $('.cur', s), sc = $('.scroll', s); if (e) sc.scrollTop += e.getBoundingClientRect().top - sc.getBoundingClientRect().top - sc.clientHeight * .12; }
}
function sheet(t) {
  const have = find(words, t), w = have || find(DICT, t);
  if (!w) return '';
  if (!have) open(w, t);
  const base = w.text !== t && !have;
  return `<button class="scrim" data-act="close" aria-label="Đóng bảng tra từ"></button><section class="panel sheet" role="dialog" aria-modal="true" aria-label="Tra từ ${w.text}"><div class="hd"><div><h2 lang="en" tabindex="-1">${esc(draft.asIs && !have ? t : w.text)}</h2></div>${ib('x', 'Đóng', 'close')}</div><div class="scroll pad">${ph(w)}
${have ? `<p style="font-size:1.75rem;font-weight:600;line-height:1.25;margin:8px 0">${w.senses[0].vi ? esc(w.senses[0].vi) : novi}</p><p lang="en">${w.senses[0].en}</p><p class="stt" style="margin:16px 0">${ic('s' + state(w), 's')}${STATE[state(w)]}, trong bộ ${w.decks.join(', ') || 'nào cũng chưa có'}</p>`
    : `<div style="margin-top:4px">${senses(w)}</div>${base ? `<button class="link" data-act="base">${draft.asIs ? `Lưu dạng gốc “${w.text}”` : `Lưu “${t}” thay cho dạng gốc`}</button>` : ''}${deckChips()}`}
<a class="link" href="https://en.wiktionary.org/wiki/${w.text}" target="_blank" rel="noreferrer">Xem trên Wiktionary${ic('link', 's')}</a></div>
<div class="foot">${have ? '<button class="btn soft" data-act="soon">Mở chi tiết từ</button>' : '<button class="btn" data-act="save">Lưu từ</button>'}</div></section>`;
}
const reviewed = () => `<button class="scrim" data-act="close" aria-label="Đóng"></button><section class="panel dlg" role="dialog" aria-modal="true" aria-label="Từ đã ôn hôm nay"><div class="hd"><div><h2 tabindex="-1">${seen().length} từ đã ôn hôm nay</h2></div>${ib('x', 'Đóng', 'close')}</div><div class="scroll" style="padding:8px 0 16px">${seen().map((w) => `<button class="word" data-act="soon"><b lang="en">${esc(w.text)}</b><span class="stt">${ic(RATE[w.last][0], 's')}${RATE[w.last][1]}</span><span class="m">${w.senses[0].vi ? esc(w.senses[0].vi) : novi}</span></button>`).join('')}</div></section>`;

/* Pomodoro */
function pomo() {
  const st = !timer.live ? ['Sẵn sàng tập trung', 'Bắt đầu'] : timer.on ? ['Đang tập trung', 'Tạm dừng'] : ['Đang tạm dừng', 'Tiếp tục'];
  const lay = (c, hide) => `<div class="lay ${c}"${hide ? ' aria-hidden="true"' : ''}><div><h2>${st[0]}</h2><p class="sm">Chặng 2 trong 4, sau đó nghỉ 5 phút</p></div><p class="time" data-clock>${mmss(left())}</p><p class="sm">Hôm nay đã hoàn thành 1 chặng</p></div>`;
  $('#s-pomodoro').innerHTML = `<header class="bar">${ib('back', 'Quay lại', 'go:hom-nay')}<h1 tabindex="-1" style="padding-left:4px">Pomodoro</h1></header><main class="tank" style="--left:${left() / FULL}">${lay('')}${lay('wet', 1)}</main>
<div class="ctl"><span></span><button class="play" data-act="toggle" aria-label="${st[1]}">${ic(timer.on ? 'pause' : 'play')}</button>${timer.live ? '<button class="btn bare" data-act="stop">Dừng</button>' : ''}</div>`;
}
setInterval(() => {
  if (!timer.on) return;
  const s = left();
  $$('[data-clock]').forEach((e) => e.textContent = mmss(s)); $$('.tank,.mini').forEach((e) => e.style.setProperty('--left', s / FULL));
  if (!s) { stop(); toast('Hết chặng tập trung'); render(); }
}, 250);

/* Điều hướng */
let tt, last = '', from = null;
const toast = (m) => { const t = $('#toast'); t.textContent = m; t.hidden = false; clearTimeout(tt); tt = setTimeout(() => t.hidden = true, 2400); };
const go = (h) => { if (location.hash === '#' + h) render(); else location.hash = h; };
const swap = (h) => { history.replaceState(null, '', '#' + h); render(); };
function render() {
  let [p, a] = (location.hash.slice(1) || 'hom-nay').split('/');
  if (p === 'cards') { toast('Màn hình này chưa có trong mockup'); return history.back(); }
  if (p === 'on' && !ses) { begin(); if (!ses) p = 'hom-nay'; }
  const dlg = p === 'da-on'; if (dlg) p = 'hom-nay';
  if (!$('#s-' + p)) p = 'hom-nay';
  $$('.screen').forEach((s) => { s.hidden = s.id !== 's-' + p; });
  ({ 'hom-nay': today, 'tu-vung': () => vocab(a), them: () => add(a), on: () => card(a === 'lat'), doc: () => reader(a), pomodoro: pomo })[p]();
  const over = dlg ? reviewed() : p === 'doc' && a ? sheet(a) : '';
  $('#over').innerHTML = over; $('#s-' + p).inert = !!over;
  if (last && (last !== p || over)) (over ? $('#over h2') : $('#s-' + p + ' h1'))?.focus({ preventScroll: true });
  if (p === 'them' && !a) $('#w').focus();
  last = p;
}
const close = () => { const d = location.hash.startsWith('#doc'); swap(d ? 'doc' : 'hom-nay'); (d ? from && $(`[data-w="${from}"]`) : $('a[href="#da-on"]'))?.focus({ preventScroll: true }); };
const redraw = () => { const s = $('#over .scroll') || $('#s-them .scroll'), y = s?.scrollTop, act = document.activeElement?.dataset?.act, rad = document.activeElement?.type === 'radio'; const h = location.hash; h.startsWith('#doc/') ? $('#over').innerHTML = sheet(h.slice(5)) : add(h.split('/')[1]); const n = $('#over .scroll') || $('#s-them .scroll'); if (n) n.scrollTop = y; if (rad) $('[name=sense]:checked').focus({ preventScroll: true }); else if (act) $$('[data-act]').find((e) => e.dataset.act === act && e.closest('#over,#s-them'))?.focus({ preventScroll: true }); };
const ACT = {
  soon: () => toast('Màn hình này chưa có trong mockup'), go: (h) => go(h), back: (h) => history.length > 1 ? history.back() : go(h),
  start: () => { begin(); go('on'); }, flip: flipCard, rate: (r) => rate(+r), close,
  filter: (i) => { filter = +i; $$('.chip', $('#s-tu-vung')).forEach((c, k) => c.setAttribute('aria-pressed', k === filter)); wordList(); },
  deck: (d) => { draft.decks = draft.decks.includes(d) ? draft.decks.filter((k) => k !== d) : [...draft.decks, d]; redraw(); },
  base: () => { draft.asIs = !draft.asIs; redraw(); },
  save: () => save() ? close() : go('tu-vung'),
  look: () => { const v = $('#w').value.trim(); if (v) swap('them/' + encodeURIComponent(v.toLowerCase())); else $('#w').focus(); },
  first: () => { const v = $('.first input').value.trim(); go('them' + (v ? '/' + encodeURIComponent(v.toLowerCase()) : '')); },
  toggle: () => { toggle(); render(); $('.screen:not([hidden]) [data-act=toggle]')?.focus(); }, stop: () => { stop(); pomo(); $('.play').focus(); },
  size: () => { size = (size + 1) % 3; $('#s-doc').style.setProperty('--rs', [1, 1.2, 1.4][size]); toast(['Cỡ chữ vừa', 'Cỡ chữ lớn', 'Cỡ chữ rất lớn'][size]); },
  say: (t) => { const v = speechSynthesis.getVoices().find((k) => k.lang.startsWith('en') && k.localService), u = new SpeechSynthesisUtterance(t); if (!v) return toast('Trình duyệt này chưa có giọng tiếng Anh trên máy'); u.voice = v; speechSynthesis.cancel(); speechSynthesis.speak(u); },
};
addEventListener('click', (e) => {
  const word = e.target.closest('[data-w]');
  if (word) { const t = word.dataset.w; from = t; return find(words, t) || find(DICT, t) ? go('doc/' + t) : toast(`Mockup chưa có dữ liệu cho “${t}”`); }
  const el = e.target.closest('[data-act]'); if (!el || el.disabled) return;
  const [a, ...v] = el.dataset.act.split(':'); ACT[a](v.join(':'));
});
addEventListener('submit', (e) => { e.preventDefault(); ACT[e.target.dataset.form === 'add' ? 'look' : 'first'](); });
addEventListener('input', (e) => { if (e.target.id === 'find') { term = e.target.value; wordList(); } if (e.target.id === 'vi') draft.vi = e.target.value; });
addEventListener('change', (e) => { if (e.target.name === 'sense') { draft.pick = +e.target.value; redraw(); } });
addEventListener('keydown', (e) => {
  const o = $('#over .panel'); if (!o) return;
  if (e.key === 'Escape') close();
  if (e.key === 'Tab') { const f = $$('button,a[href],input', o).filter((n) => !n.disabled), i = f.indexOf(document.activeElement); if (e.shiftKey ? i <= 0 : i === f.length - 1) { e.preventDefault(); f.at(e.shiftKey ? -1 : 0).focus(); } }
});
addEventListener('hashchange', render); addEventListener('resize', fit); document.fonts.ready.then(fit);
render();
