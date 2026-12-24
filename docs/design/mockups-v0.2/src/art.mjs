// Minh họa nét mực của Wordnote. Mỗi hình chỉ gồm các <path> tô đặc,
// nên có thể nhập thẳng vào Android dưới dạng VectorDrawable.
// k = mực, p = giấy, g = bóng xám.
let seed = 7;
const rnd = () => ((seed = (seed * 16807) % 2147483647) / 2147483647);
const f = (n) => +n.toFixed(1);

function curve(pts, closed = false, step = 5) {
  const n = pts.length, out = [];
  const at = (i) => closed ? pts[(i + n) % n] : pts[Math.max(0, Math.min(n - 1, i))];
  for (let i = 0; i < (closed ? n : n - 1); i++) {
    const [a, b, c, d] = [at(i - 1), at(i), at(i + 1), at(i + 2)];
    const m = Math.max(2, Math.round(Math.hypot(c[0] - b[0], c[1] - b[1]) / step));
    for (let j = 0; j < m; j++) {
      const t = j / m, q = (k) => 0.5 * (2 * b[k] + (c[k] - a[k]) * t +
        (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t ** 3);
      out.push([q(0), q(1)]);
    }
  }
  if (!closed) out.push(pts[n - 1]);
  return out;
}
const d = (pts) => 'M' + pts.map(([x, y]) => `${f(x)} ${f(y)}`).join('L') + 'Z';
const el = (c, path) => `<path class="${c}" d="${path}"/>`;

/** Nét bút: dày mỏng không đều, thon ở hai đầu. */
export function ink(raw, w = 3, { c = 'k', closed = false, taper = 0.35, sharp = false } = {}) {
  let p = sharp ? raw.flatMap((a, i) => {
    const b = raw[i + 1] ?? (closed ? raw[0] : null);
    if (!b) return [a];
    const m = Math.max(2, Math.round(Math.hypot(b[0] - a[0], b[1] - a[1]) / 7));
    return Array.from({ length: m }, (_, j) => [a[0] + (b[0] - a[0]) * j / m, a[1] + (b[1] - a[1]) * j / m]);
  }) : curve(raw, closed);
  if (closed) p = [...p, p[0], p[1]];
  const L = [], R = [], ph = rnd() * 6, n = p.length;
  p.forEach(([x, y], i) => {
    const a = p[Math.max(0, i - 1)], b = p[Math.min(n - 1, i + 1)];
    const dx = b[0] - a[0], dy = b[1] - a[1], l = Math.hypot(dx, dy) || 1;
    const u = i / (n - 1), end = closed ? 1 : Math.min(1, taper + Math.min(u, 1 - u) * 5);
    const h = (w / 2) * end * (1 + 0.22 * Math.sin(i * 0.7 + ph) + (rnd() - 0.5) * 0.22);
    L.push([x - dy / l * h, y + dx / l * h]);
    R.push([x + dy / l * h, y - dx / l * h]);
  });
  return el(c, d([...L, ...R.reverse()]));
}
export const blob = (pts, c = 'k') => el(c, d(curve(pts, true)));
export const poly = (pts, c = 'k') => el(c, d(pts));
const shape = (pts, w = 3, c = 'p') => blob(pts, c) + ink(pts, w, { closed: true });
const box = (pts, w = 3, c = 'p') => poly(pts, c) + ink(pts, w, { closed: true, sharp: true });
const ell = (x, y, a, b, n = 10) => Array.from({ length: n }, (_, i) =>
  [x + a * Math.cos(i / n * 2 * Math.PI), y + b * Math.sin(i / n * 2 * Math.PI)]);

/** Lá có gân, mọc từ (x,y) theo góc a (độ), dài l, rộng w. */
function leaf(x, y, a, l, w, c = 'p') {
  const r = a * Math.PI / 180, T = (u, v) => [x + u * Math.cos(r) - v * Math.sin(r), y + u * Math.sin(r) + v * Math.cos(r)];
  const o = [T(0, 0), T(l * .22, -w * .42), T(l * .55, -w * .5), T(l * .85, -w * .22), T(l, 0), T(l * .82, w * .25), T(l * .5, w * .5), T(l * .2, w * .38)];
  const v = c === 'k' ? 'p' : 'k';
  return blob(o, c) + ink(o, 2.8, { closed: true }) + ink([T(3, 0), T(l * .5, w * .04), T(l * .9, 0)], 1.9, { c: v }) +
    [.3, .5, .68].map((u) => ink([T(l * u, 0), T(l * (u + .13), -w * .27)], 1.4, { c: v }) + ink([T(l * u, 0), T(l * (u + .13), w * .27)], 1.4, { c: v })).join('');
}
const scratches = (x, y, n, gap, h) => Array.from({ length: n }, (_, i) => {
  const X = x + i * gap + rnd() * 3, H = h * (.35 + rnd() * .65);
  return ink([[X, y - H], [X + rnd() * 2 - 1, y - H / 2], [X, y]], 1.4 + rnd() * 1.4, { taper: .1 });
}).join('');
const ground = (a, b, y) => ink([[a, y], [(a + b) / 2, y + 1], [b, y - 1]], 2.6);
const pot = (x, y, s = 1) => {
  const P = (a, b) => [x + a * s, y + b * s];
  return box([P(-19, -36), P(19, -36), P(14, 0), P(-14, 0)], 3) + poly([P(4, -35), P(18, -35), P(13, -1), P(5, -1)], 'g') +
    box([P(-23, -45), P(23, -45), P(22, -34), P(-22, -34)], 3) +
    ink([P(-9, -25), P(-7, -10)], 1.7) + ink([P(-2, -27), P(-1, -14)], 1.7);
};
const steam = (x, y, h = 26) => [0, 11, 22].map((o, i) => {
  const k = h * (i === 1 ? 1 : .75);
  return ink([[x + o, y], [x + o - 4, y - k * .35], [x + o + 4, y - k * .7], [x + o, y - k]], 2.2, { taper: .1 });
}).join('');
const cup = (x, y) => ink([[x + 45, y - 32], [x + 62, y - 34], [x + 62, y - 14], [x + 42, y - 12]], 4.4) +
  shape([[x, y - 40], [x + 24, y - 42], [x + 48, y - 40], [x + 46, y - 20], [x + 38, y - 3], [x + 24, y], [x + 10, y - 3], [x + 2, y - 20]]) +
  blob([[x + 34, y - 37], [x + 46, y - 38], [x + 44, y - 20], [x + 36, y - 5], [x + 28, y - 3]], 'g') +
  shape(ell(x + 24, y - 40, 24, 5.5), 2.6) + blob(ell(x + 24, y - 39, 18, 3));

function catOnBooks() {
  const book = (x, y, w, h, spine) => box([[x, y], [x + w, y - 1], [x + w + 1, y + h], [x, y + h]], 3, spine) +
    (spine === 'k' ? poly([[x + 12, y + 3], [x + 16, y + 3], [x + 16, y + h - 3], [x + 12, y + h - 3]], 'p') + poly([[x + w - 22, y + 3], [x + w - 18, y + 3], [x + w - 18, y + h - 3], [x + w - 22, y + h - 3]], 'p')
      : ink([[x + 14, y + 2], [x + 14, y + h - 2]], 2) + ink([[x + 26, y + h / 2], [x + w * .6, y + h / 2]], 2));
  return scratches(4, 176, 6, 7, 78) + scratches(236, 176, 3, 7, 50) + ground(0, 262, 177) +
    // chậu cây
    ink([[213, 130], [211, 95], [204, 70]], 3) + ink([[213, 130], [217, 92], [232, 66]], 3) +
    leaf(212, 112, -152, 40, 21, 'k') + leaf(206, 82, -118, 56, 27) + leaf(216, 100, -22, 42, 22) + leaf(219, 88, -62, 58, 28, 'k') + pot(213, 176, 1) +
    book(40, 156, 134, 20, 'p') + book(52, 137, 112, 19, 'k') + book(44, 120, 122, 17, 'p') +
    // mèo
    blob([[62, 119], [66, 96], [84, 78], [112, 68], [140, 72], [156, 88], [161, 106], [156, 120], [110, 121]]) +
    ink([[150, 114], [170, 112], [181, 126], [176, 146], [185, 155]], 9, { taper: .55 }) +
    ink([[118, 118], [126, 104], [142, 100], [152, 108]], 2, { c: 'p' }) +
    blob([[47, 104], [49, 86], [50, 71], [60, 79], [74, 78], [85, 69], [88, 85], [90, 103], [82, 115], [68, 119], [54, 115]]) +
    ink([[84, 72], [89, 86], [90, 103], [82, 115], [70, 119]], 2, { c: 'p' }) +
    ink([[54, 97], [58, 101], [63, 98]], 2.1, { c: 'p' }) + ink([[73, 98], [78, 101], [82, 97]], 2.1, { c: 'p' }) +
    blob([[65, 104], [71, 104], [68, 107]], 'p') +
    ink([[56, 107], [44, 106], [34, 109]], 1.3) + ink([[56, 110], [45, 112], [37, 117]], 1.3) +
    ink([[96, 120], [99, 114], [106, 113], [110, 119]], 1.8, { c: 'p' }) +
    ink([[108, 80], [112, 88]], 1.8, { c: 'p' }) + ink([[118, 77], [122, 86]], 1.8, { c: 'p' }) + ink([[128, 78], [131, 87]], 1.8, { c: 'p' });
}
function openBook() {
  return scratches(20, 150, 4, 8, 60) + scratches(214, 150, 4, 8, 46) + ground(6, 252, 151) +
    ink([[130, 104], [127, 76], [131, 50]], 3.2) + leaf(129, 82, -158, 44, 23, 'k') + leaf(129, 72, -30, 46, 24) + leaf(131, 54, -98, 44, 23) +
    shape([[128, 112], [108, 98], [76, 94], [44, 100], [36, 122], [32, 143], [70, 137], [104, 139], [128, 150]], 3) +
    shape([[128, 112], [150, 98], [182, 94], [212, 100], [221, 122], [225, 143], [186, 137], [152, 139], [128, 150]], 3) +
    blob([[130, 114], [140, 105], [152, 101], [148, 120], [146, 138], [130, 148]], 'g') +
    ink([[128, 111], [127, 130], [128, 150]], 3) +
    ink([[54, 110], [78, 105], [104, 110]], 1.9) + ink([[51, 121], [74, 116], [94, 119]], 1.9) +
    ink([[160, 108], [184, 105], [204, 109]], 1.9, { c: 'g' }) + ink([[160, 119], [184, 116], [208, 120]], 1.9, { c: 'g' }) +
    // bút chì
    box([[176, 126], [226, 84], [232, 91], [182, 133]], 2.6) + poly([[176, 126], [182, 133], [168, 138]], 'k') + poly([[220, 89], [226, 84], [232, 91], [226, 96]], 'k');
}
function catWindow() {
  return box([[58, 8], [202, 8], [202, 138], [58, 138]], 3.6, 'g') +
    blob(ell(166, 44, 19, 19, 12), 'p') + ink(ell(166, 44, 19, 19, 12), 2.4, { closed: true }) + ink([[158, 38], [162, 41]], 1.6) + ink([[170, 52], [175, 50]], 1.6) +
    [[84, 34], [104, 62], [80, 84], [178, 92], [144, 26]].map(([x, y]) => ink([[x - 4, y], [x + 4, y]], 1.9) + ink([[x, y - 4], [x, y + 4]], 1.9)).join('') +
    ink([[130, 9], [130, 138]], 4) + ink([[59, 74], [202, 74]], 4) +
    box([[44, 137], [216, 137], [216, 149], [44, 149]], 3.2) + scratches(20, 176, 3, 8, 90) + scratches(226, 176, 3, 8, 70) +
    ink([[118, 128], [94, 134], [84, 152], [92, 168], [82, 176]], 9, { taper: .55 }) +
    blob([[98, 139], [98, 116], [106, 92], [118, 80], [134, 80], [146, 94], [154, 116], [155, 139], [126, 141]]) +
    blob([[104, 74], [104, 58], [105, 43], [116, 51], [136, 51], [147, 43], [148, 58], [148, 74], [138, 86], [114, 86]]) +
    ink([[108, 89], [126, 94], [143, 89]], 1.9, { c: 'p' }) + ink([[126, 104], [127, 118]], 1.8, { c: 'p' }) +
    ink([[118, 108], [118, 118]], 1.6, { c: 'p' }) + ink([[135, 108], [135, 118]], 1.6, { c: 'p' });
}
function hourglass() {
  return scratches(4, 128, 3, 8, 52) + scratches(112, 128, 3, 8, 40) + ground(0, 136, 129) +
    shape([[42, 20], [44, 40], [60, 62], [63, 68], [60, 75], [44, 96], [42, 118], [68, 120], [94, 118], [92, 96], [76, 75], [73, 68], [76, 62], [92, 40], [94, 20], [68, 18]], 3) +
    blob([[50, 41], [68, 44], [87, 40], [78, 54], [69, 65], [67, 65], [58, 54]]) + ink([[68, 64], [68, 104]], 2.4) +
    blob([[47, 116], [54, 106], [68, 97], [82, 106], [89, 116], [68, 118]]) + ink([[51, 27], [52, 35]], 2) + ink([[52, 92], [49, 101]], 2) +
    box([[34, 9], [102, 9], [102, 20], [34, 20]], 3, 'k') + box([[34, 117], [102, 117], [102, 128], [34, 128]], 3, 'k');
}
// Sổ tay có dấu tích, cho thẻ từ đã ôn hôm nay
function notebook() {
  return scratches(4, 128, 3, 8, 46) + scratches(114, 128, 3, 8, 58) + ground(0, 138, 129) +
    box([[36, 16], [104, 14], [106, 126], [38, 128]], 3.4, 'k') + box([[46, 12], [110, 10], [111, 118], [47, 120]], 3.2) +
    poly([[98, 14], [108, 13], [109, 116], [99, 117]], 'g') +
    [28, 50, 72, 94].map((y) => ink([[38, y], [45, y - 4], [54, y]], 3.4)).join('') +
    ink([[60, 62], [73, 78], [97, 42]], 8, { taper: .5 }) + ink([[62, 97], [90, 96]], 2.6);
}
const cups = () => ground(4, 96, 76) + cup(22, 75) + steam(35, 28, 22);
const plant = () => ground(8, 92, 78) + ink([[50, 42], [49, 26]], 2.8) + leaf(49, 40, -160, 32, 17, 'k') + leaf(50, 38, -22, 34, 18) + leaf(49, 30, -108, 28, 16) + pot(50, 78, .82);
const lamp = () => ground(6, 94, 77) + shape([[30, 76], [34, 69], [50, 67], [66, 69], [70, 76], [50, 77]], 2.8) + ink([[50, 68], [66, 46], [48, 26]], 4, { sharp: true }) +
  blob([[52, 14], [58, 25], [54, 33], [32, 45], [20, 34], [34, 18]]) + blob(ell(27, 41, 6, 6), 'p') + ink(ell(27, 41, 6, 6), 2, { closed: true }) + ink([[14, 52], [8, 60]], 2) + ink([[25, 54], [23, 63]], 2) + ink([[36, 52], [39, 60]], 2) + blob(ell(66, 46, 4, 4));
const kite = () => poly([[12, 40], [90, 10], [62, 70], [44, 50]], 'p') + poly([[90, 10], [44, 50], [47, 72], [56, 60]], 'k') + ink([[12, 40], [90, 10], [62, 70], [44, 50]], 3, { closed: true, sharp: true }) + ink([[90, 10], [44, 50]], 2.4) +
  ink([[6, 62], [14, 68], [22, 62], [30, 69]], 2) + ink([[10, 22], [22, 18]], 2) + ink([[4, 30], [12, 28]], 2);

export const art = {
  'cat-books': ['0 30 264 152', catOnBooks()],
  'open-book': ['0 4 260 154', openBook()],
  'cat-window': ['12 2 236 180', catWindow()],
  hourglass: ['0 4 140 130', hourglass()],
  notebook: ['0 4 140 130', notebook()],
  'cover-cup': ['0 0 100 84', cups()],
  'cover-plant': ['0 0 100 84', plant()],
  'cover-lamp': ['0 0 100 84', lamp()],
  'cover-kite': ['0 0 100 84', kite()],
};
