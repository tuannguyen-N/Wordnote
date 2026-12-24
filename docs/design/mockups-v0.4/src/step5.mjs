import * as K from './kit.mjs';
const { ic, pic, pic03, sys, gest, subBar, btn, over, bottomSheet } = K;

const ring = (frac, art, big, c = '') => {
  const len = 2 * Math.PI * 148, a = (frac * 360 - 90) * Math.PI / 180;
  return `<div style="position:relative;width:min(100%,312px,36dvh);aspect-ratio:1;flex:none;display:grid;place-items:center;margin:10px auto 0"><svg viewBox="0 0 312 312" aria-hidden="true" style="position:absolute;inset:0;width:100%;height:100%;overflow:visible"><circle cx="156" cy="156" r="148" fill="none" stroke="var(--high)" stroke-width="5"/>${frac ? `<circle cx="156" cy="156" r="148" fill="none" stroke="var(--on)" stroke-width="6" stroke-linecap="round" stroke-dasharray="${frac * len} ${len}" transform="rotate(-90 156 156)"/>` : ''}${frac && frac < 1 ? `<circle cx="${156 + 148 * Math.cos(a)}" cy="${156 + 148 * Math.sin(a)}" r="8" fill="var(--surface)" stroke="var(--on)" stroke-width="4"/>` : ''}</svg>
<div style="width:82%;aspect-ratio:1;border-radius:50%;background:var(--lowest);display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px">${art}<span style="font-weight:700;font-size:${c || 'min(3.25rem,64px,8dvh)'};line-height:1.1;letter-spacing:-.03em;font-variant-numeric:tabular-nums">${big}</span></div></div>`;
};
const dots = (n, cur = 0) => `<div role="img" aria-label="Đã xong ${n} trong 4 chặng" style="display:flex;justify-content:center;gap:10px;margin-top:14px">${[0, 1, 2, 3].map((i) => `<i style="width:28px;height:8px;border-radius:8px;${i < n ? 'background:var(--on)' : 'box-shadow:inset 0 0 0 1.5px var(--outline)'}"></i>`).join('')}</div>`;
const pomo = ({ r, title, sub, n, acts, note = '' }) => `${sys}${subBar('back', 'Quay lại', 'Pomodoro')}<main class="scroll" style="display:flex;flex-direction:column;text-align:center;padding-bottom:12px"><div style="padding-top:clamp(0px,4dvh,38px)">${r}</div><div style="margin-top:32px;min-height:6.5rem"><h2>${title}</h2><p class="sub">${sub}</p>${dots(n)}</div><div style="margin-top:20px" class="acts">${acts}</div><div style="margin-top:auto;padding-top:16px">${note}</div></main>${gest}`;
const round = (i, l) => `<button aria-label="${l}" style="display:grid;place-items:center;width:84px;height:84px;margin:0 auto;border-radius:50%;background:var(--primary);color:var(--on-primary)">${ic(i).replace('class="ic "', 'class="ic" style="width:32px;height:32px"')}</button>`;
const glass = (d) => pic03('glass', d, 'width:44%');
const cap = (t) => `<p class="cap">${t}</p>`;

const idle = (d) => pomo({ r: ring(0, glass(d), '25:00'), title: 'Sẵn sàng tập trung', sub: 'Chặng 1 trong 4, sau đó nghỉ 5 phút', n: 0, acts: round('play', 'Bắt đầu'), note: cap('Hôm nay chưa hoàn thành chặng nào') });
const ask = (d) => over(idle(d), bottomSheet(`<div style="text-align:center">${pic('bell', 'width:120px;margin:8px auto 0')}<h2 style="margin-top:18px;font-size:1.375rem;font-weight:700">Báo cho bạn khi hết giờ?</h2><p class="sub" style="margin:8px 0 16px">Wordnote chỉ gửi thông báo khi một chặng tập trung hoặc nghỉ kết thúc, kể cả lúc tắt màn hình.</p></div>`, btn('Cho phép thông báo') + btn('Để sau', 'text wide')));
const denied = (d) => pomo({ r: ring(.12, glass(d), '22:00'), title: 'Đang tập trung', sub: 'Chặng 1 trong 4, sau đó nghỉ 5 phút', n: 0, acts: round('pause', 'Tạm dừng') + btn('Dừng', 'text" style="margin-top:8px'), note: `<div class="note" style="display:flex;align-items:center;gap:10px;padding:8px 8px 8px 16px;text-align:left">${ic('belloff')}<p class="grow" style="font-size:.9375rem;line-height:1.4">Chưa bật thông báo nên hết giờ app không báo được.</p><button style="min-height:48px;padding:0 12px;font-weight:600">Bật</button></div>` });
const focusDone = (d) => pomo({ r: ring(1, glass(d), 'Hết giờ', '2rem'), title: 'Xong chặng 2', sub: 'Bạn vừa tập trung 25 phút', n: 2, acts: `${btn('Nghỉ 5 phút')}<div class="pair" style="margin-top:4px">${btn('Tập trung tiếp', 'text')}${btn('Kết thúc', 'text')}</div>`, note: cap('Hôm nay đã hoàn thành 2 chặng') });
const short = pomo({ r: ring(.36, pic('cup', 'width:52%'), '3:12'), title: 'Nghỉ ngắn', sub: 'Sau đó tới chặng 3 trong 4', n: 2, acts: `${btn('Bỏ qua, tập trung tiếp', 'tonal wide')}${btn('Dừng', 'text wide" style="margin-top:4px')}`, note: cap('Hôm nay đã hoàn thành 2 chặng') });
const longB = (d) => pomo({ r: ring(.2, pic03('sleep', d, 'width:78%'), '12:00'), title: 'Nghỉ dài', sub: 'Bạn đã xong đủ 4 chặng', n: 4, acts: `${btn('Bỏ qua, tập trung tiếp', 'tonal wide')}${btn('Dừng', 'text wide" style="margin-top:4px')}`, note: cap('Hôm nay đã hoàn thành 4 chặng') });
const breakDone = pomo({ r: ring(1, pic('cup', 'width:52%'), 'Hết giờ nghỉ', '1.625rem'), title: 'Sẵn sàng cho chặng 3?', sub: 'Tập trung 25 phút', n: 2, acts: `${btn('Bắt đầu chặng 3')}${btn('Kết thúc', 'text wide" style="margin-top:4px')}`, note: cap('Hôm nay đã hoàn thành 2 chặng') });

export default [
  ['s15-chua-chay', 'S-15 Chưa chạy', idle, 'Trạng thái đầu tiên, mockup 0.3 chưa có.'],
  ['s15-xin-quyen', 'S-15 Xin quyền thông báo', ask, 'Giải thích trước, bấm "Cho phép thông báo" thì hộp thoại của Android mới hiện. Chọn "Để sau" thì đồng hồ vẫn chạy.'],
  ['s15-bi-tu-choi', 'S-15 Chưa có quyền thông báo', denied, 'Một dòng nhắc ở cuối, không chặn việc tập trung. "Bật" mở cài đặt thông báo của Android.'],
  ['s15-het-chang', 'S-15 Hết chặng tập trung', focusDone, 'Vòng tròn và nút chính đứng yên một chỗ ở mọi trạng thái. App chờ bạn bấm, không tự sang chặng nghỉ (BR-51). Đủ 4 chặng thì nút chính là "Nghỉ dài 15 phút".'],
  ['s15-nghi-ngan', 'S-15 Nghỉ ngắn', short, 'Đồng hồ cát đổi thành tách trà để nhìn là biết đang nghỉ.'],
  ['s15-nghi-dai', 'S-15 Nghỉ dài', longB, 'Mèo ngủ dành riêng cho nghỉ dài.'],
  ['s15-het-nghi', 'S-15 Hết giờ nghỉ', breakDone, 'Nút chính bắt đầu chặng kế tiếp.'],
];
