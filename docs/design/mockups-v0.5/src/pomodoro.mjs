import { readFileSync } from 'node:fs';
import { ic, sys, gest } from '../../mockups-v0.4/src/kit.mjs';
import step2 from '../../mockups-v0.4/src/step2.mjs';
import step4 from '../../mockups-v0.4/src/step4.mjs';

const cup = '<svg class="ic" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 9.500h11.500V15a4.500 4.500 0 0 1-4.500 4.500H9.500A4.500 4.500 0 0 1 5 15zM16.500 11H18a2.250 2.250 0 0 1 0 4.500h-1.600M9 3.500v2.500M12.500 3.500v2.500"/></svg>';
export const states = {
  focus: { frac: .264, icon: ic('timer'), title: 'Đang tập trung', left: 'Còn 18:24', say: 'Đang tập trung, còn 18 phút 24 giây' },
  pause: { frac: .264, icon: ic('pause'), arc: 'var(--outline)', title: 'Đã tạm dừng', left: 'Còn 18:24', say: 'Pomodoro đã tạm dừng, còn 18 phút 24 giây' },
  rest: { frac: .36, icon: cup, title: 'Đang nghỉ', left: 'Còn 3:12', say: 'Đang nghỉ, còn 3 phút 12 giây' },
  done: { frac: 1, icon: ic('check'), fill: true, title: 'Xong chặng 2', left: 'Nghỉ 5 phút trước khi tiếp tục', say: 'Xong chặng 2, mở Pomodoro để nghỉ' },
};
const face = ({ frac, icon, arc = 'var(--on)', fill }) => {
  const len = 2 * Math.PI * 22;
  return `<svg viewBox="0 0 48 48" aria-hidden="true" style="position:absolute;inset:0;width:100%;height:100%;fill:none;stroke-width:3;stroke-linecap:round"><circle cx="24" cy="24" r="22" stroke="var(--high)"/><circle cx="24" cy="24" r="22" stroke="${arc}" stroke-dasharray="${frac * len} ${len}" transform="rotate(-90 24 24)"/></svg><span style="position:relative;display:grid;place-items:center;${fill ? 'width:75%;aspect-ratio:1;border-radius:50%;background:var(--primary);color:var(--on-primary)' : ''}">${icon}</span>`;
};
export const mini = (s) => `<a href="#" class="ib low" aria-label="${states[s].say}" style="position:relative">${face(states[s])}</a>`;
export const todayCard = (s) => `<a href="#" class="card" style="display:flex;align-items:center;gap:16px;margin-top:16px;padding:14px 14px 14px 20px">${states[s].icon.replace(/class="ic ?"/, 'class="ic lg"')}<div class="grow"><h3>${states[s].title}</h3><p class="cap" style="font-variant-numeric:tabular-nums">${states[s].left}</p></div><span class="ib" aria-hidden="true" style="position:relative">${face({ ...states[s], icon: ic('right') })}</span></a>`;

const swap = (html, from, to) => {
  if (html.split(from).length !== 2) throw new Error(`Cần đúng một chỗ khớp: ${from}`);
  return html.replace(from, () => to);
};
const old = (name, dark, from, to) => {
  const html = readFileSync(new URL(`../../mockups/${name}${dark ? '-toi' : ''}.html`, import.meta.url), 'utf8');
  const body = html.match(/<body>([\s\S]*)<\/body>/)[1];
  const hit = body.match(from);
  if (!hit) throw new Error(`Không thấy phần cần thay trong ${name}`);
  return swap(swap(body, hit[0], to), 'width: 412px; height: 915px;', 'width: 100%; height: 100%;');
};
const from04 = (set, name, title, s) => swap(set.find(([f]) => f === name)[2], `<h1 class="grow">${title}</h1>`, `<h1 class="grow">${title}</h1>${mini(s)}`);

const sheet = `${sys}<main class="scroll"><header class="bar"><h1>Nút Pomodoro</h1></header>${[
  ['focus', 'Vòng đầy dần theo thời gian đã qua'], ['pause', 'Vòng đứng yên và nhạt đi'], ['rest', 'Tách trà, giống màn hình nghỉ ngắn'], ['done', 'Còn hiện đến khi bạn chọn bước tiếp'],
].map(([s, t]) => `<section style="margin-top:12px"><div class="row" style="min-height:56px">${mini(s)}<div class="grow"><h3>${states[s].title}</h3><p class="cap">${t}</p></div></div>${todayCard(s).replace('margin-top:16px', 'margin-top:4px')}</section>`).join('')}</main>${gest}`;

export default [
  ['nut-pomodoro', 'Các trạng thái của nút tròn', sheet, 'Mỗi cặp gồm nút tròn trên ba tab và thẻ Pomodoro trên Hôm nay. Hết chặng thì nút vẫn hiện, đổi thành dấu tích.'],
  ['s08-dang-tap-trung', 'S-08 Đang tập trung', from04(step2, 's08-luyen-tap', 'Luyện tập', 'focus'), 'Nút nằm cùng vị trí với mockup 0.3. Chạm vào mở màn hình Pomodoro.'],
  ['s03-tam-dung', 'S-03 Đã tạm dừng', (d) => old('s03-dang-tap-trung', d, /<a href="s15-pomodoro[^>]*>[\s\S]*?<\/a>/, mini('pause')), 'Icon đổi thành dấu tạm dừng, vòng nhạt đi.'],
  ['s12-dang-nghi', 'S-12 Đang nghỉ', from04(step4, 's12-doc', 'Đọc', 'rest'), 'Đồng hồ đổi thành tách trà khi nghỉ ngắn hoặc nghỉ dài.'],
  ['s02-dang-tap-trung', 'S-02 Đang tập trung', (d) => old('s02-hom-nay', d, /<a href="s15-pomodoro[^>]*>[\s\S]*?<\/a>/, todayCard('focus')), 'Hôm nay không có nút tròn. Thẻ Pomodoro hiện trạng thái và số phút còn lại. Góc trên vẫn là nút Cài đặt.'],
];
