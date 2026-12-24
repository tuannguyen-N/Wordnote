import * as K from './kit.mjs';
const { ic, ib, pic, sys, gest, dock, tabBar, subBar, chip, btn, st, noVi, word, field, area, over, dialog, cover, empty, sk } = K;

const W = [['reluctant', 'miễn cưỡng', 'h'], ['happy', 'mừng, vui, hạnh phúc', 't'], ['wander', 'lang thang', 'm'], ['curious', null, 'm'], ['narrow', 'hẹp', 'h'], ['gather', 'tập hợp, thu thập', 'h']];
const T = [['luggage', 'hành lý', 'h'], ['boarding pass', 'thẻ lên máy bay', 't'], ['itinerary', 'lịch trình chuyến đi', 'm'], ['delay', 'sự chậm trễ', 'h'], ['aisle', null, 'm']];

/* S-04 */
const share = [['t', 6, 'var(--on)'], ['h', 11, 'var(--track)'], ['m', 7, 'var(--high)']];
const progress = `<div role="img" aria-label="6 từ đã thuộc, 11 từ đang học, 7 từ mới" style="display:flex;gap:4px;height:12px;margin-top:18px">${share.map(([, n, c]) => `<i style="flex:${n};border-radius:4px;background:${c}"></i>`).join('')}</div>
<div style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:4px 12px;margin-top:10px">${share.map(([s, n]) => st(s, ` <b style="color:var(--on)">${n}</b>`)).join('')}</div>`;
export const deckHero = (c, name, sub, rest) => `<section class="card" style="padding:14px 20px 20px 14px"><div class="row">${cover(c, 120)}<div class="grow"><h1 style="font-size:1.5rem">${name}</h1><p class="sub">${sub}</p></div></div><div style="padding-left:6px">${rest}</div></section>`;
const s04bar = subBar('back', 'Quay lại', '', ib('more', 'Tùy chọn khác'));
const s04 = `${sys}${s04bar}<main class="scroll fabbed">${deckHero('kite', 'Du lịch', '24 từ', progress + btn('Luyện bộ này', 'primary wide" style="margin-top:20px'))}
<div class="sec" style="margin-top:14px"><h2>Từ</h2><button>Thêm, bỏ từ</button></div><div class="card words">${T.map((w) => word(w)).join('')}</div></main>${dock('vocab', 'Thêm từ')}`;
const s04empty = `${sys}${s04bar}<main class="scroll">${deckHero('plant', 'Phỏng vấn', 'Chưa có từ nào', `<p class="sub" style="margin-top:16px">Thêm từ mới vào bộ, hoặc chọn từ những từ bạn đã lưu.</p><div style="display:grid;gap:8px;margin-top:20px">${btn('Thêm từ mới')}${btn('Chọn từ đã lưu', 'tonal wide')}</div>`)}</main>${dock('vocab')}`;
const menu = (items) => `<div inert style="display:contents">${s04}</div><div style="position:absolute;inset:0"></div><div class="menu" role="menu">${items.map(([i, t]) => `<button role="menuitem">${ic(i)}${t}</button>`).join('')}</div>`;
const s04menu = menu([['edit', 'Đổi tên bộ'], ['trash', 'Xóa bộ']]);
const pick = ([w, m, s], on) => `<button role="checkbox" aria-checked="${on}" style="display:flex;align-items:center;gap:14px;width:100%;min-height:72px;padding:11px 0;text-align:left"><span class="tick ${on ? 'on' : ''}">${on ? ic('check') : ''}</span><span class="grow"><span class="hd"><h3 lang="en">${w}</h3>${st(s)}</span>${m ? `<span class="cap" style="display:block">${m}</span>` : noVi}</span></button>`;
const s04pick = `${sys}${subBar('x', 'Đóng', 'Chọn từ cho “Du lịch”')}<main class="scroll"><div class="search">${ic('search')}<input type="search" placeholder="Tìm từ hoặc nghĩa" aria-label="Tìm từ hoặc nghĩa"></div>
<div class="chips" style="margin-top:12px">${chip('Tất cả', 'main')}${chip('Trong bộ')}${chip('Chưa trong bộ')}</div>
<div class="card words" style="margin-top:12px">${[[T[0], 1], [W[0], 1], [T[1], 0], [W[2], 1], [T[2], 1], [W[3], 0], [T[3], 1]].map(([w, on]) => pick(w, !!on)).join('')}</div></main>
<div class="foot"><p class="cap" style="text-align:center;margin-bottom:10px" role="status">Thêm 2 từ, bỏ 1 từ</p>${btn('Lưu')}</div>${gest}`;

/* S-05 */
const s05bar = subBar('back', 'Quay lại', '', ib('edit', 'Sửa') + ib('more', 'Tùy chọn khác'));
const wordHead = (w, ipa, pos) => `<div class="row"><div class="grow"><h1 lang="en" class="big-word">${w}</h1><p style="margin-top:4px"><span class="ipa">${ipa}</span> <span class="tag">${pos}</span></p></div>${ib('sound', 'Nghe phát âm', 'low')}</div>`;
const line = (i, t, sub) => `<div class="row" style="gap:14px;min-height:64px;padding:8px 0">${ic(i)}<div class="grow"><p style="font-weight:600">${t}</p><p class="cap">${sub}</p></div></div>`;
const s05 = `${sys}${s05bar}<main class="scroll">${wordHead('reluctant', '/ɹɪˈlʌktənt/', 'tính từ')}
<section class="card" style="padding:20px;margin-top:16px"><p class="mean">miễn cưỡng</p><p class="sub" lang="en" style="margin-top:4px">Not wanting to take some action; unwilling to do something.</p>
<div class="ex" lang="en" style="margin-top:16px">She was <b>reluctant</b> to lend him the money.</div>
<button aria-expanded="false" style="display:flex;justify-content:space-between;align-items:center;width:100%;min-height:52px;margin:8px 0 -10px;font-weight:500"><span>2 nghĩa khác</span>${ic('down')}</button></section>
<section class="card" style="padding:8px 20px;margin-top:12px">${line('s1', 'Đang học', 'Ôn tiếp vào thứ Bảy, 26/12')}</section>
<div class="sec" style="margin-top:12px"><h2>Câu đã gặp</h2></div><a class="card" href="#" style="display:block;padding:18px 20px"><p lang="en">Mina was <b>reluctant</b> to leave the library.</p><p class="cap" style="margin-top:6px">Trong bài The Last Bus</p></a>
<div class="sec" style="margin-top:12px"><h2>Bộ từ</h2></div><div class="chips">${chip('Từ trong sách')}${chip('Đời sống')}</div>
<div class="sec" style="margin-top:12px"><h2>Ghi chú</h2></div><p class="sub">Hay đi với “to do something”.</p><a class="lnk" href="#" style="margin-top:12px">Xem trên Wiktionary${ic('link', 'sm')}</a></main>${dock('vocab')}`;
const s05vi = `${sys}${s05bar}<main class="scroll">${wordHead('curious', '/ˈkjʊə.ɹi.əs/', 'tính từ')}
<section class="card" style="padding:20px;margin-top:16px"><p lang="en" style="font-weight:600;font-size:1.25rem;line-height:1.4">Tending to ask questions, or to want to explore or investigate.</p>
<div class="ex" lang="en" style="margin-top:16px">Young children are naturally <b>curious</b> about the world.</div>
<div class="warnbox" style="margin-top:12px"><div class="lead">${ic('warn')}<div>Chưa có nghĩa tiếng Việt<p>Bạn vẫn ôn được bằng định nghĩa tiếng Anh.</p></div></div>${btn('Thêm nghĩa Việt', 'sm" style="margin:12px 0 0 34px;background:var(--lowest);color:var(--on)')}</div></section>
<section class="card" style="padding:8px 20px;margin-top:12px">${line('s0', 'Mới', 'Sẽ xuất hiện trong lượt ôn hôm nay')}</section>
<div class="sec" style="margin-top:12px"><h2>Bộ từ</h2></div><div class="chips">${chip('Thêm vào bộ', '', 'plus')}</div></main>${dock('vocab')}`;

/* S-06 nhập tay */
const pos = (on) => `<div class="lab" style="margin-top:18px">Từ loại</div><div class="chips" style="margin:0 -16px;padding:0 16px">${['danh từ', 'động từ', 'tính từ', 'trạng từ', 'khác'].map((t) => chip(t, t === on ? 'sel' : '')).join('')}</div>`;
const s06 = `${sys}${subBar('x', 'Đóng', 'Sửa từ')}<main class="scroll">${field('w', { label: 'Từ tiếng Anh', value: 'serendipity', c: 'big', en: true })}
<div class="sec" style="margin-top:12px"><h2>Nghĩa</h2></div>
<section class="card" style="padding:18px 16px 16px"><div class="row" style="gap:12px;min-height:32px;margin-bottom:12px"><span class="radio on"></span><h3 class="grow">Nghĩa chính</h3></div>
${field('vi', { label: 'Nghĩa tiếng Việt', value: 'sự may mắn tình cờ' })}<div style="height:16px"></div>${area('en', { label: 'Định nghĩa tiếng Anh', value: 'Finding good things by chance.', h: 52, en: true })}
${pos('danh từ')}
<button aria-expanded="false" style="display:flex;justify-content:space-between;align-items:center;width:100%;min-height:52px;margin:10px 0 -8px;font-weight:500"><span>2 câu ví dụ</span>${ic('down')}</button></section>
<section class="card row" style="gap:0;padding:12px 8px 12px 3px;margin-top:12px"><button class="ib" role="radio" aria-checked="false" aria-label="Đặt làm nghĩa chính"><span class="radio"></span></button><div class="grow"><p class="tag">danh từ</p><p style="font-weight:600">khả năng gặp điều hay bất ngờ</p></div>${ib('down', 'Mở nghĩa')}</section>
${btn('Thêm nghĩa', 'tonal wide" style="margin-top:12px', 'plus')}
<div class="lab" style="margin-top:24px">Bộ từ</div><div class="chips">${chip('Đời sống', 'sel')}${chip('Du lịch')}${chip('Từ trong sách')}</div>
<div style="height:24px"></div>${field('ipa', { label: 'Phiên âm', value: '/ˌsɛɹ.ənˈdɪp.ɪ.ti/' }).replace('<input', '<input style="font-family:Noto Sans"')}<div style="height:20px"></div>${field('no', { label: 'Ghi chú', ph: 'Thêm ghi chú' })}</main><div class="foot">${btn('Lưu từ')}</div>${gest}`;

/* S-03 trạng thái */
const searchBox = (v = '') => `<div class="search">${ic('search')}<input type="search" value="${v}" placeholder="Tìm từ hoặc nghĩa" aria-label="Tìm từ hoặc nghĩa">${v ? ib('x', 'Xóa nội dung tìm kiếm') : ''}</div>`;
const s03empty = `${sys}<main class="scroll">${tabBar('Từ vựng')}${empty(pic('notebook', 'width:176px;margin:4px auto 0'), 'Chưa có từ nào', 'Gặp từ mới ở đâu thì lưu lại ở đây.', btn('Thêm từ') + btn('Chọn bộ từ mẫu', 'text wide'))}</main>${dock('vocab')}`;
const s03none = `${sys}<main class="scroll">${tabBar('Từ vựng')}${searchBox('serendip')}<div style="text-align:center;padding:36px 12px 0">${pic('search', 'width:148px;margin:0 auto')}<h2 style="margin-top:20px">Không tìm thấy “serendip”</h2><p class="sub">Từ này chưa có trong từ vựng của bạn.</p>${btn('Thêm “serendip”', 'primary" style="margin-top:20px', 'plus')}</div></main>${dock('vocab')}`;
const s03err = `${sys}<main class="scroll">${tabBar('Từ vựng')}<div style="text-align:center;padding:96px 12px 0"><div style="display:grid;place-items:center;width:72px;height:72px;margin:0 auto;border-radius:50%;background:var(--container)">${ic('warn', 'lg')}</div><h2 style="margin-top:20px">Không đọc được danh sách từ</h2><p class="sub">Hãy thử lại. Nếu vẫn lỗi, đóng ứng dụng rồi mở lại.</p>${btn('Thử lại', 'primary" style="margin-top:20px')}</div></main>${dock('vocab')}`;
const s03load = `${sys}<main class="scroll" aria-busy="true">${tabBar('Từ vựng')}${searchBox()}<div class="sec"><h2>Bộ từ</h2></div><div style="display:flex;gap:12px;margin:0 -20px;padding:4px 20px 8px;overflow:hidden">${[1, 2, 3].map(() => `<div style="flex:0 0 132px;padding:8px 8px 14px;border-radius:24px;background:var(--lowest)">${`<span class="sk" style="height:98px;border-radius:18px;background:var(--surface)"></span>`}${sk('70%', 14, 14)}${sk('40%', 12, 8)}</div>`).join('')}</div>
<div class="sec" style="margin-top:8px"><h2>Từ</h2></div><div class="card" style="padding:12px 20px">${[46, 34, 40, 52].map((w) => `<div style="min-height:72px;padding:14px 0">${sk(w + '%', 16)}${sk(w - 12 + '%', 12, 10)}</div>`).join('')}</div></main>${dock('vocab', 'Thêm từ')}`;

/* Hộp thoại */
const s06new = `${sys}${subBar('x', 'Đóng', 'Thêm từ')}<main class="scroll">${field('w', { label: 'Từ tiếng Anh', value: 'happy', c: 'big', en: true, right: ib('search', 'Tra') })}<div style="height:20px"></div>${field('v', { label: 'Nghĩa tiếng Việt', value: 'vui' })}</main><div class="foot">${btn('Lưu từ')}</div>${gest}`;
const dName = `<div inert style="display:contents">${s04}</div><div class="scrim"></div><section class="dlg" role="dialog" aria-modal="true" style="top:33%"><h2>Đổi tên bộ</h2><div style="height:16px"></div>${field('n', { label: 'Tên bộ từ', value: 'Du lịch hè', c: 'on' })}<div class="pair" style="margin-top:20px">${btn('Hủy', 'tonal')}${btn('Lưu', 'primary')}</div></section><div style="position:absolute;left:0;right:0;bottom:0">${K.keyboard()}</div>`;
const dDel = over(s04, dialog('Xóa bộ “Du lịch”?', '<p>24 từ trong bộ vẫn được giữ lại trong từ vựng.</p>', btn('Xóa bộ') + btn('Hủy', 'tonal wide')));
const dDup = over(s06new, dialog('Bạn đã lưu từ này', `<div class="group" style="padding:14px 16px;margin-top:16px"><div class="hd"><h3 lang="en">happy</h3>${st('t')}</div><p class="cap" style="margin-top:0">mừng, vui, hạnh phúc</p></div><p>Mở từ đã lưu để thêm nghĩa hoặc bộ. Phần bạn vừa nhập sẽ không được giữ.</p>`, btn('Mở từ đã lưu') + btn('Quay lại sửa', 'tonal wide')));
const dDrop = over(s06new, dialog('Bỏ thay đổi?', '<p>Những gì bạn vừa nhập sẽ không được lưu.</p>', btn('Sửa tiếp') + btn('Bỏ thay đổi', 'tonal wide')));

export default [
  ['s04-chi-tiet-bo', 'S-04 Chi tiết bộ', s04, '"Luyện bộ này" thành nút chính. Thanh ba màu xám cho thấy ngay đã thuộc bao nhiêu. Bỏ dấu ✕ ở từng dòng, việc này chuyển vào "Thêm, bỏ từ".'],
  ['s04-chon-tu', 'S-04 Chọn từ cho bộ', s04pick, 'Một màn hình cho cả thêm và bỏ: đánh dấu là có trong bộ. Trước khi lưu luôn thấy số từ thêm và bỏ, nên không cần hộp thoại hỏi lại.'],
  ['s04-bo-trong', 'S-04 Bộ chưa có từ', s04empty, 'Hai cách thêm từ nằm ngay trong thẻ. Ẩn nút nổi vì trùng việc với "Thêm từ mới".'],
  ['s04-menu', 'S-04 Menu của bộ', s04menu, 'Hai việc ít dùng: đổi tên và xóa.'],
  ['s05-chi-tiet-tu', 'S-05 Chi tiết từ', s05, 'Bố cục giống mặt sau Flashcard để nhận ra ngay. Thứ tự: nghĩa, lịch ôn, câu đã gặp, bộ, ghi chú. Các nghĩa phụ gom vào một dòng thay cho nhiều thẻ. Nút nghe có từ bước 3, "Câu đã gặp" có từ bước 4.'],
  ['s05-thieu-nghia-viet', 'S-05 Chưa có nghĩa tiếng Việt', s05vi, 'Định nghĩa tiếng Anh lên vị trí nghĩa chính. Cảnh báo có nút dẫn thẳng tới chỗ nhập.'],
  ['s06-sua-tu', 'S-06 Sửa từ, nhiều nghĩa', s06, 'Nghĩa nào đang sửa thì mở, còn lại thu gọn. Từ loại chọn bằng chip thay vì gõ tay. Câu ví dụ thu gọn. Phiên âm và ghi chú xuống cuối vì ít khi nhập tay.'],
  ['s03-chua-co-tu', 'S-03 Chưa có từ', s03empty, 'Ẩn ô tìm kiếm và bộ lọc vì chưa có gì để tìm.'],
  ['s03-khong-tim-thay', 'S-03 Không tìm thấy', s03none, 'Nút chính thêm luôn từ vừa gõ.'],
  ['s03-loi-doc', 'S-03 Lỗi đọc dữ liệu', s03err, 'Dùng chung cho mọi màn hình không đọc được dữ liệu.'],
  ['s03-dang-tai', 'S-03 Đang tải', s03load, 'Chỉ hiện khi tải lâu hơn 300 ms, để không nhấp nháy.'],
  ['h01-ten-bo', 'Hộp thoại đặt tên bộ', dName, 'Dùng cho tạo bộ và đổi tên. Hộp nằm phía trên bàn phím.', 'has-kb'],
  ['h02-xoa-bo', 'Hộp thoại xóa bộ', dDel, 'Nói trước là từ vẫn còn (FL-07).'],
  ['h03-tu-trung', 'Hộp thoại từ trùng', dDup, 'Hiện từ đã lưu để so sánh trước khi quyết định (BR-01).'],
  ['h04-bo-thay-doi', 'Hộp thoại bỏ thay đổi', dDrop, 'Nút đậm là "Sửa tiếp", lựa chọn không làm mất dữ liệu.'],
];
