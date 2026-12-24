import * as K from '../../mockups-v0.4/src/kit.mjs';
import step2 from '../../mockups-v0.4/src/step2.mjs';
import { boss } from './boss-art.mjs';
const { ic, ib, sys, gest, btn, keyboard, levels } = K;
const pic = (n, style = 'width:100%', c = '') => `<svg class="art ${c}" viewBox="${boss[n][0]}" aria-hidden="true" style="${style}">${boss[n][1]}</svg>`;
const swap = (html, from, to) => { if (html.split(from).length !== 2) throw new Error(`Cần đúng một chỗ khớp: ${from}`); return html.replace(from, () => to); };

/* S-08 */
const s08 = step2.find(([f]) => f === 's08-luyen-tap')[2];
const card = ({ art, tag = '', text, on = true }) => `<${on ? 'a href="#"' : 'div'} class="card game" style="display:block;margin-top:12px"><span style="display:flex;align-items:center;gap:8px;padding:16px 12px 16px 22px"><div class="grow">${tag ? `<span class="new">${tag}</span>` : ''}<h2 style="font-size:1.375rem;font-weight:700">Đánh trùm</h2><p class="sub" style="font-size:.9375rem;line-height:1.45;margin-top:4px">${text}</p></div>${pic(art, 'width:132px;flex:none')}</span></${on ? 'a' : 'div'}>`;
const practice = (c) => swap(s08, '</div>\n<div class="sec"><h2>Bộ luyện gần đây</h2></div>', `${card(c)}</div>\n<div class="sec"><h2>Bộ luyện gần đây</h2></div>`);

/* S-11 */
const s11 = (d) => {
  const base = step2.find(([f]) => f === 's11-ket-qua')[2];
  const h = swap(swap(base, 'Còn 12 từ chờ ôn', 'Đã ôn xong hôm nay'), `<h3 style="margin:24px 0 4px">Từ đã quên</h3>`, `<section class="group hold" style="margin-top:12px;padding:12px 16px"><div style="flex:1 1 9rem"><h3>Trùm đã nuốt 7 từ</h3><p class="cap">Gõ đúng để lấy lại những từ bạn quên và mơ hồ hôm nay.</p></div>${pic('stand', 'width:104px;flex:none')}</section><h3 style="margin:20px 0 4px">Từ đã quên</h3>`);
  return swap(swap(h, 'Ôn tiếp 12 từ', 'Đánh trùm'), '>Xong<', '>Để sau<');
};

/* S-17 */
const hp = (left, all, lost) => `<div class="hp" role="img" aria-label="Trùm còn ${left} trong ${all} máu">${Array.from({ length: all }, (_, i) => `<i class="${i < left ? 'on' : lost && i === left ? 'lost' : ''}"></i>`).join('')}</div>`;
const head = (pose, left, { all = 7, lost = false } = {}) => `<div class="top fight">${sys}<header class="bar in">${ib('x', 'Rời trận')}<span class="mini">${pic(pose)}</span>${hp(left, all, lost)}<h2 class="grow" style="text-align:center;font-size:1.25rem">Đánh trùm</h2><span class="cnt" style="white-space:nowrap">Còn ${left}</span></header>${hp(left, all, lost)}<div class="arena">${pic(pose)}</div></div>`;
const say = (i, c, t, sub = '') => `<div class="say keep" role="status"><span class="${c}">${ic(i)}</span><div><span class="${c}">${t}</span>${sub ? `<span class="t">${sub}</span>` : ''}</div></div>`;
const fight = ({ pose = 'idle', left = 5, lost, tag = 'tính từ, 8 chữ cái', mean = '<p class="mean">bướng bỉnh</p>', ex = 'He is too <span class="blank" role="img" aria-label="chỗ trống"></span> to ask for help.', val = '', c = 'on', right = '', n = 8, hint = true, ipa = '', msg = '', foot, go = 'check' }) =>
  `${head(pose, left, { lost })}<main class="sheet quiz"><div class="body"><p class="tag" style="font-size:.875rem">${tag}</p>${mean}${ex ? `<p class="sub late" lang="en" style="margin-top:6px">${ex}</p>` : ''}
<div class="field big keep ${c}" style="margin-top:16px;min-height:64px"><span lang="en" style="flex:1;font-weight:700;font-size:1.375rem">${val}${c === 'ok' ? '' : '<i class="caret"></i>'}${val ? '' : '<span style="font-weight:400;font-size:1rem;color:var(--on-var);margin-left:3px">Gõ từ tiếng Anh</span>'}</span>${right}</div>
${msg}${ipa ? `<p style="margin:2px 0 0 32px"><span class="ipa">${ipa}</span></p>` : `<div class="row tools" style="gap:0 12px;min-height:48px;margin-top:2px"><div class="meter" role="img" aria-label="Đã gõ ${val.length} trong ${n} chữ cái">${Array.from({ length: n }, (_, i) => `<i class="${i < val.length ? 'on' : ''}"></i>`).join('')}</div>${hint ? `<button style="display:flex;align-items:center;gap:6px;min-height:48px;font-weight:600;font-size:.9375rem">${ic('hint', 'sm')}Gợi ý</button>` : ''}<button class="tight" style="align-items:center;min-height:48px;font-weight:600;font-size:.9375rem">Không nhớ</button></div>`}</div>
<div class="foot" style="padding-bottom:12px"><div class="pair" style="flex-wrap:nowrap">${foot ?? btn('Không nhớ', 'tonal') + btn('Đánh')}</div></div></main>${keyboard(go)}`;
const sound = ib('sound', 'Nghe phát âm'), ipa = '/ˈstʌbən/';
const play = fight({ val: 'stubb' });
const ok = fight({ pose: 'hit', left: 4, lost: true, val: 'stubborn', c: 'ok', right: sound, ipa, go: 'right', msg: say('check', 'c-r', 'Đúng rồi, trùm mất 1 máu'), foot: btn('Tiếp tục') });
const second = fight({ pose: 'idle', val: 'stubborn', c: 'ok', right: sound, ipa, go: 'right', msg: say('wave', 'c-v', 'Đúng ở lần thứ hai', 'Trùm chưa mất máu. Từ này sẽ quay lại.'), foot: btn('Tiếp tục') });
const bad = fight({ pose: 'smug', val: 'stuborn', c: 'bad', msg: say('x', 'c-f', 'Chưa đúng', 'Bạn còn một lần thử.') });
const hinted = fight({ pose: 'scorn', tag: 'động từ, 6 chữ cái', n: 6, ex: '', hint: false, mean: '<p lang="en" style="font-weight:600;font-size:1.25rem;line-height:1.4;margin-top:2px">To stay in a place longer than necessary, especially because one does not want to leave.</p>', msg: say('hint', '', 'Bắt đầu bằng chữ <b style="font-weight:700">l</b>', 'Đã dùng gợi ý nên trùm không mất máu.') });
const mark = (t, col = '') => `<b style="font-weight:700;${col}text-decoration:underline;text-decoration-thickness:2px;text-underline-offset:4px">${t}</b>`;
const answer = `${head('smug', 5)}<main class="sheet"><div class="body" style="display:flex;flex-direction:column"><p class="tag" style="font-size:.875rem">Đáp án</p>
<div class="row"><p lang="en" class="grow big-word">stubborn</p>${ib('sound', 'Nghe phát âm', 'tone')}</div><p><span class="ipa">${ipa}</span> <span class="tag">tính từ</span></p>
<p class="mean" style="margin-top:18px">bướng bỉnh</p><div class="ex" lang="en" style="margin-top:14px">He is too <b>stubborn</b> to ask for help.</div>
<div style="display:grid;grid-template-columns:auto 1fr;gap:6px 20px;align-items:baseline;margin-top:20px"><span class="cap">Bạn đã gõ</span><span lang="en" style="font-size:1.0625rem">stubb${mark('e', 'color:var(--forgot);')}rn</span><span class="cap">Viết đúng</span><span lang="en" style="font-size:1.0625rem">stubb${mark('o')}rn</span></div>
<p style="display:flex;align-items:center;justify-content:center;flex-wrap:wrap;gap:2px 8px;margin-top:auto;padding-top:20px"><span class="c-f" style="display:flex;align-items:center;gap:6px;font-weight:600">${ic('x', 'sm')}Quên</span><span class="cap">Từ này sẽ quay lại trong trận.</span></p></div><div class="foot">${btn('Tiếp tục')}</div><div style="height:8px"></div>${gest}</main>`;

/* Hai kết cục */
const list = (kind, l) => `<section class="group recall" style="padding:12px 16px 8px;margin-bottom:12px"><div style="display:flex;align-items:center;gap:10px;min-height:32px">${kind === 'held' ? pic('idle', 'width:36px;flex:none') : `<span class="c-r">${ic('check')}</span>`}<h3 class="grow ${kind === 'held' ? 'c-f' : 'c-r'}">${kind === 'held' ? 'Trùm còn giữ' : 'Đã lấy lại'}</h3><span class="cap">${l.length} từ</span></div>${l.map(([w, m]) => `<a class="pairrow" href="#"><b lang="en">${w}</b><span>${m}</span></a>`).join('')}</section>`;
const words = [['stubborn', 'bướng bỉnh'], ['linger', 'nán lại'], ['bakery', 'tiệm bánh'], ['reluctant', 'miễn cưỡng'], ['umbrella', 'cái ô'], ['curious', 'tò mò'], ['hungry', 'đói']];
const end = ({ pose, w, title, sub, body, foot }) => `<div class="scroll" style="padding:0;display:flex;flex-direction:column;background:var(--lowest)"><div class="top" style="padding-bottom:32px">${sys}<header class="bar in">${ib('x', 'Đóng')}<span class="grow"></span></header><div class="stage">${pic(pose, `width:${w}px`)}<h1 style="margin-top:16px">${title}</h1><p style="color:var(--on-header-var)">${sub}</p></div></div>
<main class="sheet" style="flex:1 0 auto"><div class="body" style="overflow:visible;padding:20px 16px 0">${body}</div></main></div><div style="background:var(--lowest)"><div class="foot">${foot}</div>${gest}</div>`;
const win = end({ pose: 'down', w: 216, title: 'Đã hạ trùm', sub: 'Bạn lấy lại đủ 7 từ', body: list('back', words), foot: btn('Xong') + btn('Luyện thêm', 'text wide') });
const next = end({ pose: 'down', w: 216, title: 'Đã hạ trùm', sub: 'Bạn lấy lại đủ 10 từ, còn một trùm nữa', body: list('back', [...words, ['loaf', 'ổ bánh mì'], ['coat', 'áo khoác'], ['wander', 'lang thang']]), foot: btn('Đánh trùm kế tiếp, 4 từ') + btn('Xong', 'text wide') });
const fled = end({ pose: 'flee', w: 184, title: 'Trùm chạy mất rồi', sub: 'Bạn lấy lại 5 từ, trùm còn giữ 2 từ', body: list('held', words.slice(0, 2)) + list('back', words.slice(2)), foot: btn('Xong') + btn('Luyện thêm', 'text wide') });

export default [
  ['s08-co-trum', 'S-08 Có trùm', practice({ art: 'stand', tag: '7 từ bị nuốt', text: 'Gõ đúng để lấy lại từ đã quên hôm nay.' }), 'Thẻ thứ ba trong Luyện tập. Chạm là vào trận ngay, không qua bảng thiết lập, vì từ và số từ đã có sẵn.'],
  ['s08-it-tu', 'S-08 Chưa đủ từ', practice({ art: 'asleep', text: 'Trùm mới nuốt 2 từ, đủ 3 từ sẽ tỉnh dậy.', on: false }), 'Dưới 3 từ thì trùm còn ngủ và thẻ không bấm được. Thẻ nói rõ lý do.'],
  ['s08-khong-co-trum', 'S-08 Không quên từ nào', practice({ art: 'asleep', text: 'Trùm đang ngủ vì hôm nay bạn chưa quên từ nào.', on: false }), 'Không có từ quên là chuyện vui, nên không hiện như một lỗi.'],
  ['s11-gap-trum', 'S-11 Ôn xong, gặp trùm', s11, 'Chỉ hiện khi đã ôn hết từ hôm nay và có từ 3 từ trở lên. Còn từ chờ ôn thì "Ôn tiếp" vẫn là nút chính như cũ.'],
  ['s17-dang-danh', 'S-17 Đang đánh', play, 'Trùm nhô lên sau tờ giấy và nhìn bạn gõ. Mỗi vạch là một máu, bằng một từ chưa lấy lại được. Bố cục phần gõ giống hệt Gõ chữ.', 'has-kb'],
  ['s17-go-dung', 'S-17 Gõ đúng ngay', ok, 'Trùm trúng đòn, nhả ra một chữ và mất một vạch máu.', 'has-kb'],
  ['s17-sai-lan-dau', 'S-17 Sai lần đầu', bad, 'Trùm cười đắc ý, bạn còn một lần thử. Người chơi không bao giờ mất máu.', 'has-kb'],
  ['s17-dung-lan-hai', 'S-17 Đúng ở lần thứ hai', second, 'Tính là Mơ hồ, nên trùm chưa mất máu và từ quay lại sau.', 'has-kb'],
  ['s17-goi-y', 'S-17 Đã dùng gợi ý, chỉ có nghĩa tiếng Anh', hinted, 'Trùm liếc xuống khinh bỉ vì bạn phải nhờ gợi ý. Nói trước là đòn này không làm trùm mất máu.', 'has-kb'],
  ['s17-dap-an', 'S-17 Sai hai lần hoặc "Không nhớ"', answer, 'Luôn hiện đáp án và chỗ viết sai. Từ quay lại sau ít nhất 3 từ khác.'],
  ['s17-thang', 'S-17 Hạ được trùm', win, 'Trùm giương cờ trắng và nhả hết chữ ra.'],
  ['s17-con-trum', 'S-17 Hạ được trùm, còn trùm nữa', next, 'Mỗi trận tối đa 10 từ. Còn từ 3 từ trở lên thì mời đánh tiếp.'],
  ['s17-trum-chay', 'S-17 Trùm chạy mất', fled, 'Hai khối tách riêng: từ trùm còn giữ có mặt trùm và đứng trước, từ đã lấy lại có dấu tích. Lịch ôn không đổi.'],
];
