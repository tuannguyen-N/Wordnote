import * as K from './kit.mjs';
const { ic, ib, pic, pic03, sys, gest, dock, tabBar, chip, btn, top, ticks, keyboard, over, bottomSheet, cover, levels } = K;

/* S-08 */
const game = (art, name, text) => `<a class="card game" href="#" style="display:block;margin-top:12px"><span style="display:flex;align-items:center;gap:8px;padding:20px 12px 20px 22px"><div class="grow"><h2 style="font-size:1.375rem;font-weight:700">${name}</h2><p class="sub" style="font-size:.9375rem;line-height:1.45;margin-top:4px">${text}</p></div>${pic(art, 'width:148px;flex:none')}</span></a>`;
const recent = ([c, n, t]) => `<a class="row" href="#" style="gap:14px;min-height:80px;padding:8px 0">${cover(c, 76)}<div class="grow"><h3>${n}</h3><p class="cap">${t}</p></div>${ic('right')}</a>`;
const s08 = `${sys}<main class="scroll">${tabBar('Luyện tập')}
<div style="margin-top:-4px">${game('cards', 'Flashcard', 'Nhìn từ, nhớ nghĩa, rồi lật thẻ.')}${game('typing', 'Gõ chữ', 'Nhìn nghĩa, gõ lại từ tiếng Anh.')}</div>
<div class="sec"><h2>Bộ luyện gần đây</h2></div>
<div class="card" style="padding:6px 16px 6px 12px">${[['lamp', 'Từ trong sách', '41 từ, luyện hôm nay'], ['kite', 'Du lịch', '24 từ, luyện hôm qua'], ['cup', 'Đời sống', '36 từ, luyện 20/12']].map(recent).join('')}</div></main>${dock('cards')}`;
const s08empty = (d) => `${sys}<main class="scroll">${tabBar('Luyện tập')}${K.empty(pic03('book', d), 'Chưa có từ để luyện', 'Lưu vài từ trước, rồi quay lại đây chơi Flashcard hoặc Gõ chữ.', btn('Thêm từ') + btn('Chọn bộ từ mẫu', 'text wide'))}</main>${dock('cards')}`;

/* B-01 */
const setup = ({ game: g, src, count, size, extra = '', foot }) => bottomSheet(`<h2 style="font-size:1.375rem;font-weight:700">Thiết lập luyện tập</h2>
<div class="lab" style="margin-top:18px">Trò chơi</div><div class="pair">${['Flashcard', 'Gõ chữ'].map((t, i) => chip(t, i === g ? 'sel' : '').replace('class="chip', 'style="flex:1 1 8rem" class="chip')).join('')}</div>
<div class="lab" style="margin-top:22px">Luyện từ đâu</div><div class="chips">${src}</div><p class="cap" style="margin-top:10px">${count}</p>${extra}
${size ? `<div class="lab" style="margin-top:22px">Số từ</div><div class="chips wrap">${size}</div>
<p class="cap" style="display:flex;gap:8px;margin:20px 0 8px">${ic('info', 'sm')}<span>Từ chưa đến hạn vẫn giữ nguyên lịch ôn.</span></p>` : ''}`, foot);
const b01 = over(s08, setup({ game: 1, src: chip('Chờ ôn') + chip('Tất cả') + chip('Du lịch', 'sel') + chip('Từ trong sách'), count: '24 từ trong bộ, 22 từ luyện được', size: chip('5') + chip('10', 'sel') + chip('20') + chip('Tất cả 22'), foot: btn('Bắt đầu') }));
const b01off = over(s08, setup({ game: 0, src: chip('Tất cả') + chip('Du lịch') + chip('Phỏng vấn', 'sel') + chip('Đời sống'), count: '3 từ trong bộ', extra: `<div class="note" style="margin:16px 0 20px"><div class="lead">${ic('info')}<div>3 từ trong bộ này chưa có nghĩa<p>Thêm nghĩa Việt hoặc định nghĩa tiếng Anh để luyện được.</p></div></div>${btn('Thêm nghĩa', 'sm', 'edit').replace('btn sm', 'btn sm" style="background:var(--high);margin:12px 0 0 34px')}</div>`, foot: btn('Bắt đầu', 'off wide') }));

/* S-10 */
const quiz = ({ tag = 'tính từ, 9 chữ cái', mean = '<p class="mean">miễn cưỡng</p>', ex = 'She was <span class="blank" role="img" aria-label="chỗ trống"></span> to lend him the money.', val = '', c = 'on', right = '', typed = val.length, n = 9, hint = true, say = '', foot, go = 'check' }) =>
  `${top('Du lịch', '4/10', ticks(10, 3))}<main class="sheet quiz"><div class="body"><p class="tag" style="font-size:.875rem">${tag}</p>${mean}${ex ? `<p class="sub late" lang="en" style="margin-top:6px">${ex}</p>` : ''}
<div class="field big keep ${c}" style="margin-top:16px;min-height:64px"><span lang="en" style="flex:1;font-weight:700;font-size:1.375rem">${val}${c === 'ok' ? '' : '<i class="caret"></i>'}${val ? '' : '<span style="font-weight:400;font-size:1rem;color:var(--on-var);margin-left:3px">Gõ từ tiếng Anh</span>'}</span>${right}</div>
${say}<div class="row tools" style="gap:0 12px;min-height:48px;margin-top:2px"><div class="meter" role="img" aria-label="Đã gõ ${typed} trong ${n} chữ cái">${Array.from({ length: n }, (_, i) => `<i class="${i < typed ? 'on' : ''}"></i>`).join('')}</div>${hint ? `<button style="display:flex;align-items:center;gap:6px;min-height:48px;font-weight:600;font-size:.9375rem">${ic('hint', 'sm')}Gợi ý</button>` : ''}${foot ? '' : '<button class="tight" style="align-items:center;min-height:48px;font-weight:600;font-size:.9375rem">Không nhớ</button>'}</div></div>
<div class="foot" style="padding-bottom:12px"><div class="pair" style="flex-wrap:nowrap">${foot ?? btn('Không nhớ', 'tonal') + btn('Kiểm tra')}</div></div></main>${keyboard(go)}`;
const say = (i, c, t, sub = '') => `<div class="say keep" role="status"><span class="${c}">${ic(i)}</span><div><span class="${c}">${t}</span>${sub ? `<span class="t">${sub}</span>` : ''}</div></div>`;
const s10 = quiz({ val: 'reluc' });
const s10hint = quiz({ tag: 'tính từ, 7 chữ cái', mean: '<p lang="en" style="font-weight:600;font-size:1.25rem;line-height:1.4;margin-top:2px">Tending to ask questions, or to want to explore or investigate.</p>', ex: '', val: '', typed: 0, n: 7, hint: false, say: `<div class="say keep" role="status">${ic('hint')}<div>Bắt đầu bằng chữ <b style="font-weight:700">c</b><span class="t">Đã dùng gợi ý nên mức nhớ cao nhất là Mơ hồ.</span></div></div>` });
const s10bad = quiz({ val: 'reluctent', c: 'bad', right: '', say: say('x', 'c-f', 'Chưa đúng', 'Bạn còn một lần thử.') });
const s10syn = quiz({ val: 'unwilling', c: 'on', say: `<div class="say keep" role="status">${ic('info')}<div>Đúng nghĩa, nhưng đang cần một từ khác<span class="t">Lần này không tính là sai.</span></div></div>` });
const s10ok = quiz({ val: 'reluctant', c: 'ok', right: ib('sound', 'Nghe phát âm'), hint: false, go: 'right', say: say('check', 'c-r', 'Đúng rồi'), foot: btn('Tiếp tục') }).replace(/<div class="row tools" style="gap:0 12px;min-height:48px;margin-top:2px">.*?<\/div><\/div>\n/s, `<p style="margin:2px 0 0 32px"><span class="ipa">/ɹɪˈlʌktənt/</span></p></div>\n`);
const s10show = `${top('Du lịch', '4/10', ticks(10, 3))}<main class="sheet"><div class="body" style="display:flex;flex-direction:column"><p class="tag" style="font-size:.875rem">Đáp án</p>
<div class="row"><p lang="en" class="grow big-word">reluctant</p>${ib('sound', 'Nghe phát âm', 'tone')}</div>
<p><span class="ipa">/ɹɪˈlʌktənt/</span> <span class="tag">tính từ</span></p>
<p class="mean" style="margin-top:20px">miễn cưỡng</p>
<div class="ex" lang="en" style="margin-top:16px">She was <b>reluctant</b> to lend him the money.</div>
<div style="display:grid;grid-template-columns:auto 1fr;gap:6px 20px;align-items:baseline;margin-top:24px"><span class="cap">Bạn đã gõ</span><span lang="en" style="font-size:1.0625rem">reluct<b style="font-weight:700;color:var(--forgot);text-decoration:underline;text-decoration-thickness:2px;text-underline-offset:4px">e</b>nt</span><span class="cap">Viết đúng</span><span lang="en" style="font-size:1.0625rem">reluct<b style="font-weight:700;text-decoration:underline;text-decoration-thickness:2px;text-underline-offset:4px">a</b>nt</span></div><p style="display:flex;align-items:center;justify-content:center;flex-wrap:wrap;gap:2px 8px;margin-top:auto;padding-top:24px"><span class="c-f" style="display:flex;align-items:center;gap:6px;font-weight:600">${ic('x', 'sm')}Quên</span><span class="cap">Từ này sẽ quay lại trong phiên.</span></p></div><div class="foot">${btn('Tiếp tục')}</div><div style="height:8px"></div>${gest}</main>`;

/* S-11 */
const res = (title, seq, big, cap, body, foot) => `<div class="scroll" style="padding:0;display:flex;flex-direction:column;background:var(--lowest)"><div class="top">${sys}<header class="bar in">${ib('x', 'Đóng')}<h2 class="grow" style="text-align:center;font-size:1.25rem">${title}</h2><span class="cnt"></span></header>
<div class="row" style="gap:0 16px;flex-wrap:wrap;padding:0 28px"><span class="num">${big}</span><div style="flex:1 1 8rem"><p style="font-weight:600;font-size:1.25rem;line-height:1.35">${cap[0]}</p><p style="font-size:.9375rem;color:var(--on-header-var)">${cap[1]}</p></div></div>
<div class="ticks" role="img" aria-label="Kết quả từng từ theo thứ tự" style="margin-top:14px;align-items:flex-end">${[...seq].map((c) => `<i class="${c}"></i>`).join('')}</div></div>
<main class="sheet" style="flex:1 0 auto"><div class="body" style="padding-top:20px;overflow:visible">${body}</div></main></div><div style="background:var(--lowest)">${foot}</div>`;
const tally = (o) => `<div style="display:flex;flex-wrap:wrap;gap:8px">${Object.entries(o).map(([k, n]) => `<div class="group" style="flex:1 1 6rem;padding:12px 14px"><p style="font-weight:700;font-size:1.75rem;line-height:1.2">${n}</p><p class="${levels[k][2]}" style="display:flex;align-items:center;gap:6px;font-weight:600;font-size:.9375rem">${ic(levels[k][0], 'sm')}${levels[k][1]}</p></div>`).join('')}</div>`;
const s11 = res('Ôn hôm nay', 'rrvrfrrvrrrfvrrrvrrf', 20, ['từ đã ôn', 'Còn 12 từ chờ ôn'], `${tally({ f: 3, v: 4, r: 13 })}
<h3 style="margin:24px 0 4px">Từ đã quên</h3>${[['stubborn', 'bướng bỉnh'], ['linger', 'nán lại'], ['bakery', 'tiệm bánh']].map(([w, m]) => `<a class="pairrow" href="#"><b lang="en">${w}</b><span>${m}</span></a>`).join('')}`,
`<div class="foot">${btn('Ôn tiếp 12 từ')}${btn('Xong', 'text wide')}</div>${gest}`);
const s11done = (d) => res('Ôn hôm nay', 'rrvrrrrrvrrr', 12, ['từ đã ôn', 'Đã ôn xong hôm nay'], `${tally({ f: 0, v: 2, r: 10 })}
${pic03('sleep', d, 'width:min(100%,252px);margin:28px auto 0')}<h2 style="margin-top:16px;text-align:center">Không quên từ nào</h2><p class="sub" style="text-align:center">Lần ôn kế tiếp: ngày mai, 7 từ.</p>`,
`<div class="foot">${btn('Xong')}${btn('Luyện thêm', 'text wide')}</div>${gest}`);

export default [
  ['s08-luyen-tap', 'S-08 Luyện tập', s08, 'Hai trò chơi là hai thẻ rộng, bấm vào mở bảng thiết lập. "Bộ luyện gần đây" mở thẳng bảng thiết lập với bộ đó đã chọn. Chưa luyện bộ nào thì ẩn phần này.'],
  ['s08-chua-co-tu', 'S-08 Chưa có từ', s08empty, 'Không có từ thì không hiện trò chơi bị khóa, chỉ mời thêm từ.'],
  ['b01-thiet-lap', 'B-01 Thiết lập luyện tập', b01, 'Nút "Bắt đầu" là khối đậm duy nhất, nên các lựa chọn dùng nền xám và dấu tích. Nguồn "Chờ ôn" là đề xuất, xem DD-04.', 'has-kb'],
  ['b01-khong-du-tu', 'B-01 Không có từ luyện được', b01off, 'Nút khóa luôn kèm lý do và cách sửa (FL-04). Phần "Số từ" ẩn đi.'],
  ['s10-go-chu', 'S-10 Gõ chữ', s10, 'Hàng vạch dưới ô nhập cho biết từ có mấy chữ cái và đã gõ được mấy. Bàn phím luôn mở, phím Enter làm việc của nút đậm.', 'has-kb'],
  ['s10-goi-y', 'S-10 Chỉ có nghĩa tiếng Anh, đã dùng gợi ý', s10hint, 'Không có nghĩa Việt thì hiện định nghĩa tiếng Anh. Gợi ý cho chữ cái đầu và nói trước mức nhớ sẽ bị giới hạn.', 'has-kb'],
  ['s10-sai-lan-dau', 'S-10 Sai lần đầu', s10bad, 'Giữ nguyên chữ đã gõ để sửa. Báo bằng icon, chữ và viền, không chỉ bằng màu.', 'has-kb'],
  ['s10-dung-nghia', 'S-10 Đúng nghĩa nhưng cần từ khác', s10syn, 'Dùng màu trung tính vì không tính là sai (BR-32).', 'has-kb'],
  ['s10-dung', 'S-10 Trả lời đúng', s10ok, 'Hiện phiên âm và nút nghe ngay tại chỗ, bàn phím giữ nguyên nên màn hình không giật.', 'has-kb'],
  ['s10-dap-an', 'S-10 Sai hai lần hoặc "Không nhớ"', s10show, 'Bàn phím đóng lại để có chỗ học. So sánh chữ sai với đáp án. Bấm "Không nhớ" thì ẩn phần so sánh.'],
  ['s11-ket-qua', 'S-11 Kết quả, còn từ', s11, 'Thanh vạch của phiên học đổi thành biểu đồ: mỗi vạch là một từ, cao là Nhớ, vừa là Mơ hồ, thấp là Quên.'],
  ['s11-het-tu', 'S-11 Kết quả, đã hết từ', s11done, 'Không còn từ thì "Xong" là nút chính. Không quên từ nào thì nói rõ thay cho danh sách trống.'],
];
