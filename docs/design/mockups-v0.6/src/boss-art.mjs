// Trùm của trò Đánh trùm. Màu thân là màu mức Quên trên nền tối, dùng chung cho cả hai giao diện.
import { ink, blob, poly } from '../../mockups-v0.4/src/art.mjs';
const dot = (x, y, a, b = a, n = 12) => Array.from({ length: n }, (_, i) => [x + a * Math.cos(i / n * 2 * Math.PI), y + b * Math.sin(i / n * 2 * Math.PI)]);
const X = (p, w, o = {}) => ink(p, w, { c: 'x', ...o });
const fur = (cx, cy, rx, ry, n = 26, k = .09) => Array.from({ length: n * 2 }, (_, i) => { const a = i / (n * 2) * 2 * Math.PI, r = i % 2 ? 1 + k * (.7 + .5 * Math.sin(i * 1.7)) : 1 - k * .35; return [cx + rx * r * Math.cos(a), cy + ry * r * Math.sin(a)]; });
const body = (p, w = 2.8) => poly(p, 'm') + X(p, w, { closed: true, sharp: true });
const horn = (x, y, s) => { const p = [[x - 9 * s, y + 8], [x - 5 * s, y - 8], [x + 6 * s, y - 19], [x + 6 * s, y - 6], [x + 9 * s, y + 6]]; return blob(p, 'e') + X(p, 2.6, { closed: true }) + X([[x - 4 * s, y - 3], [x + 4 * s, y - 6]], 1.6); };
const eye = (x, y, r, px, py) => blob(dot(x, y, r, r * 1.08), 'e') + X(dot(x, y, r, r * 1.08), 2.4, { closed: true }) + blob(dot(x + px, y + py, r * .42), 'x');
const L = {
  a: (x, y) => X(dot(x, y, 4.5, 5), 2.4, { closed: true }) + X([[x + 5, y - 5], [x + 5, y + 6]], 2.4),
  w: (x, y) => X([[x - 7, y - 5], [x - 4, y + 5], [x, y - 2], [x + 4, y + 5], [x + 7, y - 5]], 2.4, { sharp: true }),
  t: (x, y) => X([[x, y - 8], [x, y + 6]], 2.4) + X([[x - 5, y - 3], [x + 5, y - 3]], 2.2),
  o: (x, y) => X(dot(x, y, 5, 5.5), 2.4, { closed: true }),
  e: (x, y) => X([[x - 5, y], [x + 5, y - 1], [x + 1, y - 6], [x - 5, y - 1], [x - 2, y + 5], [x + 5, y + 4]], 2.2),
};
// Ô chữ bay ra khi lấy lại được từ
const tile = (x, y, r, l) => { const c = Math.cos(r), s = Math.sin(r), p = [[-10, -10], [10, -10], [10, 10], [-10, 10]].map(([a, b]) => [x + a * c - b * s, y + a * s + b * c]); return poly(p, 'e') + X(p, 2.4, { closed: true, sharp: true }) + L[l](x, y); };
const teeth = (xs, y, h = 7) => xs.map((x) => { const p = [[x - 4, y], [x + 4, y], [x, y + h]]; return poly(p, 'e'); }).join('');

/* Nửa thân nhô lên sau mép tờ giấy, hai tay bám mép. Mép ở y = 100. */
const cut = (p) => p.map(([x, y]) => [x, Math.min(y, 100)]);
const paw = (x) => { const p = [[x - 14, 98], [x - 12, 90], [x, 87], [x + 12, 90], [x + 14, 98], [x + 11, 109], [x + 4, 107], [x, 111], [x - 4, 107], [x - 11, 109]]; return blob(p, 'm') + X(p, 2.6, { closed: true }) + X([[x - 4, 99], [x - 4, 106]], 1.6) + X([[x + 4, 99], [x + 4, 106]], 1.6); };
const half = (face, dx = 0) => horn(52 + dx, 32, -1) + horn(108 + dx, 32, 1) + body(cut(fur(80 + dx, 78, 50, 52))) + face + paw(27) + paw(133);
const idle = half(eye(64, 60, 12, 0, 5) + eye(96, 60, 12, 0, 5) + X([[66, 82], [80, 86], [94, 82]], 3) + teeth([73, 87], 84, 6));
const smug = half(eye(64, 60, 12, 3, 2) + eye(96, 60, 12, 3, 2) + X([[50, 47], [64, 53], [77, 56]], 5) + X([[110, 47], [96, 53], [83, 56]], 5) + blob([[56, 78], [80, 82], [104, 76], [96, 92], [80, 96], [64, 92]], 'x') + teeth([66, 78, 90], 81, 7));
// Khinh bỉ: mắt lim dim liếc xuống, một bên mày nhướn, miệng nhếch một góc
const lid = (x, y, r, t) => { const p = [[x - r - 1.5, y + t], [x - r * .95, y - r * .5], [x - r * .5, y - r * 1.05], [x, y - r * 1.2], [x + r * .5, y - r * 1.05], [x + r * .95, y - r * .5], [x + r + 1.5, y + t]]; return poly(p, 'm') + X(p.slice(1, -1), 2.2) + X([p[0], p.at(-1)], 3.6); };
const scorn = half(eye(64, 61, 12, -5, 6) + lid(64, 61, 12, 1) + eye(96, 61, 12, -5, 6) + lid(96, 61, 12, -1) + X([[52, 46], [64, 46], [75, 49]], 4.5) + X([[84, 42], [96, 34], [109, 39]], 4.5) + X([[64, 88], [78, 88], [92, 84], [101, 76]], 3.4) + X([[98, 72], [104, 76], [104, 82]], 2.2) + teeth([88], 85, 7));
const hit = half(X([[60, 50], [74, 59], [60, 68]], 4, { sharp: true }) + X([[110, 50], [96, 59], [110, 68]], 4, { sharp: true }) + blob(dot(86, 85, 10, 9), 'x') + X([[50, 40], [46, 34]], 2), 5) + tile(18, 34, -.35, 'o') + X([[36, 44], [31, 41]], 2.4) + X([[136, 20], [142, 12]], 3, { c: 'm' }) + X([[146, 34], [155, 30]], 3, { c: 'm' }) + X([[124, 12], [126, 4]], 3, { c: 'm' });

/* Cả người */
const legs = (y = 122) => [62, 98].map((x) => { const p = [[x - 9, y - 16], [x + 9, y - 16], [x + 11, y - 2], [x + 4, y + 3], [x - 8, y + 3], [x - 12, y - 2]]; return blob(p, 'm') + X(p, 2.6, { closed: true }); }).join('');
const arm = (p) => { const [hx, hy] = p.at(-1), h = dot(hx, hy, 8, 8); return X(p, 15, { taper: .8 }) + X(h, 2.6, { closed: true }) + ink(p, 10, { c: 'm', taper: .85 }) + blob(h, 'm'); };
const ground = (a, b, y) => ink([[a, y], [(a + b) / 2, y + 1], [b, y - 1]], 2.6);
const stand = ground(18, 142, 126) + legs() + arm([[34, 72], [18, 82], [16, 98]]) + arm([[126, 72], [142, 62], [146, 46]]) + horn(54, 28, -1) + horn(106, 28, 1) + body(fur(80, 68, 47, 47)) +
  eye(65, 48, 11, 2, 3) + eye(95, 48, 11, 2, 3) + X([[62, 67], [80, 72], [98, 67]], 3) + teeth([72, 88], 70, 6) +
  blob(dot(80, 94, 24, 14), 'e') + X(dot(80, 94, 24, 14), 2.2, { closed: true }) + L.e(67, 95) + L.a(81, 95) + L.t(95, 95);
const asleep = ground(8, 152, 104) + horn(44, 48, -1) + horn(88, 40, 1) + body(fur(80, 76, 58, 28, 28, .1)) + X([[44, 74], [52, 78], [60, 74]], 3) + X([[74, 74], [82, 78], [90, 74]], 3) + X([[60, 88], [68, 90], [75, 87]], 2.6) +
  [[112, 38, 8], [130, 20, 11]].map(([x, y, s]) => ink([[x - s / 2, y - s / 2], [x + s / 2, y - s / 2], [x - s / 2, y + s / 2], [x + s / 2, y + s / 2]], 2.6, { sharp: true })).join('');
const flag = X([[143, 84], [146, 30]], 3.4, { c: 'e' }) + blob([[146, 30], [160, 35], [176, 29], [174, 50], [160, 55], [145, 51]], 'e');
const down = flag + horn(62, 66, -1) + horn(112, 62, 1) + body(fur(90, 96, 66, 24, 30, .1)) +
  [70, 100].map((x) => X([[x - 6, 84], [x + 6, 96]], 3.6) + X([[x + 6, 84], [x - 6, 96]], 3.6)).join('') + X([[76, 107], [82, 103], [88, 107], [94, 103]], 3) + blob([[88, 105], [95, 104], [96, 113], [90, 114]], 'e') +
  tile(28, 58, -.3, 'w') + tile(52, 28, .2, 'o') + tile(92, 22, -.12, 'a') + tile(124, 44, .3, 't') + tile(12, 98, .15, 'e');
const sack = (() => { const p = [[24, 46], [38, 38], [54, 48], [62, 72], [50, 92], [24, 94], [8, 78], [12, 58]]; return blob(p, 'e') + X(p, 2.8, { closed: true }) + X([[30, 40], [28, 30], [42, 30], [40, 40]], 3) + L.a(26, 68) + L.t(44, 72); })();
const flee = [[2, 112, 20], [10, 122, 26]].map(([x, y, l]) => X([[x, y], [x + l, y]], 2.6, { c: 'e' })).join('') +
  arm([[92, 74], [70, 58], [42, 38]]) + sack + (() => { const a = [[92, 100], [76, 112], [66, 108]], b = [[122, 100], [136, 112], [146, 122]]; return arm(a) + arm(b); })() +
  horn(92, 28, -1) + horn(138, 30, 1) + body(fur(112, 68, 42, 42)) + eye(104, 52, 10, -5, 1) + eye(130, 52, 10, -5, 1) + X([[106, 76], [118, 70], [130, 75]], 3.2) + blob([[154, 34], [158, 44], [150, 44]], 'e') + X([[96, 70], [88, 80], [78, 74]], 3);

export const boss = { idle: ['0 0 160 113', idle], smug: ['0 0 160 113', smug], scorn: ['0 0 160 113', scorn], hit: ['0 0 160 113', hit], stand: ['8 2 146 130', stand], asleep: ['4 6 152 102', asleep], down: ['0 6 180 118', down], flee: ['0 6 164 122', flee] };
