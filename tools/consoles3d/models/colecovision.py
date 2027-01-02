"""
ColecoVision (Coleco, 1982) and its hand controller: 381 x 241 x 82 mm (102 over the sticks), controller 71 x 158 mm.
Top straightened from the Computer History Museum's 102626599 (looked at only), front from ColecoVision-Console-FL and -wController-L, back from ColecoVision-Console-BR, controller from ColecoVision-Controller-BR (Evan-Amos, public domain).
The controllers' sockets lie in the well (not seen on a photo: only the leads coming out of it). Approximate: the underside, the thickness of the controller (+-3 mm).
"""
import functools
from kit import *

SETS = {'colecovision': dict(console=('colecovision_console', 25, 65, 14), pad=('colecovision_pad', -215, -95, 24), cam=(-4, 36, 1.0), start=((-142, 190, 40), (-0.35, 0, 0.94)), out=((-31, 92, -14), (0, 1, 0)), r=2.0, mt='cv_wire', via=[('c', -170, 176, 91), ('c', -197, 160, 90), ('c', -216, 138, 44), (-245, 110), (-272, 60)], coil=(30, 5.5, 0.06, 0.82))}
mat('cv_body', '#232322', 0.42, 0.035); mat('cv_grain', '#1f1f1e', 0.6, 0.10); mat('cv_low', '#1b1b1a', 0.5, 0.04); mat('cv_deep', '#070707', 0.85); mat('cv_gloss', '#161616', 0.16, 0.0, 0.6); mat('cv_silver', '#c6c8c7', 0.22, 0.02, 0.0, 0.55); mat('cv_key', '#d6d8dc', 0.3, 0.0, 0.3); mat('cv_dark', '#2a2a2b', 0.3, 0.0, 0.3); mat('cv_grey', '#8a8c8f', 0.4, 0.02); mat('cv_cap', '#d4d6d6', 0.2, 0.01, 0.0, 0.7); mat('cv_wire', '#171717', 0.34, 0.01, 0.2)
Z0, LEAN = 11.0, math.degrees(math.atan2(21.3, 241)); WH = '#e9eaea'
def Z(y): return Z0 + 49.8 + 21.3 * np.clip(y / 241, -0.1, 1.1)
def coleco(c): return art('b_ColecoVision', crop=(0, 0, 1, 0.478), colour=c)
def badge(c, w=6.0, t=0.5):
    """The maker's sign: the name in its rounded line."""
    return canvas(w * 3.45, w, lambda p: (p.box(0, 0, w * 3.43, w * 0.98, None, c, t, w * 0.32), p.sign(coleco(c), 0, 0, w * 2.75)), 24)


def console():
    def plan(x, y, g=0.0): a = np.abs(x); return both(a - 190.5 + 1.6 * np.clip((y - 8.5) / 1.0, 0, 1) + 1.0 * np.clip(y / 241, 0, 1), np.maximum(-y, y - 241), 5.0) + g
    REC = ((0, 32.8, 352, 48.0, 3), (-90, 148.5, 169, 159, 5), (90, 148.0, 169, 160, 3))
    def body(x, y, z):
        p = plan(x, y); t = Z(y); q = np.maximum(p + 3.5, 0); u = t - (3.5 - np.sqrt(np.maximum(12.25 - np.minimum(q, 3.5) ** 2, 0))); side = p + np.maximum(Z0 + 14 - z, 0) * 0.10; d = np.maximum(np.maximum(side, (z - u) * 0.99), Z0 - z)
        # The lid's seam round the sides, the recessed front with its frame, the two sunk fields and the controllers' well.
        d = cut(d, fine(np.maximum(np.maximum(np.abs(z - Z0 - 25) - 0.35, -p - 1.0), 6 - y)), 0.05)
        d = cut(d, np.maximum(rounded2(x, z - Z0 - 25.5, 369, 42.5, 3), y - 3.6), 0.6)
        for i, (cx, cy, w, h, r) in enumerate(REC): f = rounded2(x - cx, y - cy, w, h, r); d = cut(d, np.maximum(f - 0.25 * np.maximum(z - t + 3, 0), t - (2.6, 34.0, 2.6)[i] - z), 0.5)
        # Cartridge slot, switch, controller sockets at the left, mains and aerial sockets behind.
        d = cut(d, np.maximum(rounded2(x - 91, y - 69, 92, 27, 1.5), t - 30 - z), 0.4); d = cut(d, np.maximum(rounded2(x - 6, y - 34, 17, 29, 0.6), t - 9 - z), 0.3)
        d = cut(d, np.maximum(rounded2(x - 52, z - Z0 - 15, 17, 15, 0.8), 232 - y), 0.3); d = cut(d, np.maximum(length(x - 24, z - Z0 - 14) - 6.5, 232 - y), 0.4); d = cut(d, np.maximum(rounded2(x + 122, z - Z0 - 13, 25, 17, 1.0), 231 - y), 0.4)
        return d
    Part('body', body, (-193, -2, Z0 - 1), (193, 243, Z0 + 74), 'cv_body', 0.8, 5600)
    Part('well', lambda x, y, z: np.maximum(rounded2(x + 90, y - 148.5, 168, 158, 5), np.abs(z - Z(y) + 34.5) - 0.8), (-176, 67, Z(70) - 38), (-4, 230, Z(228) - 31), 'cv_deep', 0.8, 20)
    for sx in (-1, 1):
        for yy in (26, 215): knob('foot', (sx * 140, yy, 1.5), 9, 3, 'cv_low', e=0.6, light=40)
    def base(x, y, z): d = both(both(np.abs(x) - 166 - (z - 2) * 0.5, np.maximum(16 - y, y - 228) - (z - 2) * 0.5, 4), np.abs(z - 6.6) - 4.9, 0.6); v = np.maximum(np.maximum(vents(x, y, z, 0, 5.0, 2.2), np.minimum(np.abs(np.abs(x) - 120) - 32, np.abs(x) - 40)), np.maximum(np.abs(z - 6.5) - 2.8, 20 - y)); return cut(d, fine(v), 0.2)
    Part('base', base, (-173, 10, 1), (173, 234, 12), 'cv_low', 0.8, 260)
    # Ribs, the textured panel with its step round the slot, and the narrow panel in front.
    def ribs(x0, x1, y0, y1, step):
        c, w, m = (x0 + x1) / 2, x1 - x0, (y0 + y1) / 2
        return lambda x, y, z: np.maximum(np.maximum(np.abs(np.mod(x - x0, step) - step / 2) - step * 0.29, np.maximum(np.abs(x - c) - w / 2, np.abs(y - m) - (y1 - y0) / 2)), np.maximum(z - Z(y) + 0.4, Z(y) - 3.4 - z)), (x0 - 1, y0 - 1, Z(y0) - 4), (x1 + 1, y1 + 1, Z(y1) + 1)
    f, lo, hi = ribs(-174, -47, 11.5, 54, 6.05); Part('ribs', f, lo, hi, 'cv_body', 0.35, 820); f, lo, hi = ribs(7.5, 172.5, 200.5, 226, 6.6); Part('ribs', f, lo, hi, 'cv_body', 0.35, 820)
    def panel(x, y, z): s = np.minimum(both(np.abs(x - 90) - 82, np.abs(y - 145.5) - 52.5, 0.6), 99); s = np.maximum(s, -np.maximum(np.abs(x - 90) - 56.5, y - 92.5)); s = np.maximum(s, 72.5 - y if 0 else 0 * x - 9); return np.maximum(s + 0.5 * np.maximum(z - Z(y) + 0.9, 0), np.maximum(z - Z(y) + 0.3, Z(y) - 3.4 - z))
    Part('panel', panel, (6, 90, Z(90) - 4), (174, 200, Z(200) + 1), 'cv_grain', 0.6, 200)
    def ears(x, y, z): s = np.maximum(np.maximum(np.abs(np.abs(x - 90) - 69.25) - 12.75, np.abs(y - 82.8) - 11.2), 0 * x - 9); return np.maximum(s + 0.5 * np.maximum(z - Z(y) + 0.9, 0), np.maximum(z - Z(y) + 0.3, Z(y) - 3.4 - z))
    Part('ears', ears, (6, 70, Z(70) - 4), (174, 95, Z(95) + 1), 'cv_grain', 0.5, 60)
    Part('collar', lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(x - 91) - 53.5, np.abs(y - 73) - 17.5), -rounded2(x - 91, y - 69, 92, 27, 1.5)), np.maximum(z - Z(y) + 0.1, Z(y) - 3.4 - z)), (36, 54, Z(56) - 4), (146, 92, Z(92) + 1), 'cv_body', 0.4, 160)
    Part('strip', lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(x - 64) - 109, np.abs(y - 32.8) - 21.6), -rounded2(x - 6, y - 34, 17, 29, 0.6)), np.maximum(z - Z(y) + 0.6, Z(y) - 3.4 - z)), (-46, 10, Z(11) - 4), (174, 56, Z(56) + 1), 'cv_body', 0.5, 160)
    Part('dust', lambda x, y, z: box(x, y, z, (89.5, 65, Z(65) - 1.2 + 0), (84, 15.5, 1.5), 1.2), (46, 56, Z(56) - 4), (133, 74, Z(74) + 1), 'cv_silver', 0.3, 120); block('slotbed', (91, 69, Z(69) - 29), (90, 26, 1.5), 'cv_deep', 0.2, light=12)
    block('swbed', (6, 34, Z(34) - 8.6), (16.6, 28.6, 1), 'cv_deep', 0.1, light=12); Part('switch', lambda x, y, z: box(x, y, z, (6, 27.5, Z(27) - 3.2), (15, 6.5, 6.0), 0.8), (-3, 23, Z(27) - 7), (15, 33, Z(27) + 1), 'cv_gloss', 0.3, 80)
    Part('reset', lambda x, y, z: cut(both(rounded2(x - 158, y - 34, 17.5, 28, 0.8), np.maximum(z - Z(y) - 0.3, Z(y) - 2 - z), 0.5), length(x - 158.5, y - 35.5, z - Z(y) - 3.6) - 6.4, 0.3), (148, 18, Z(20) - 3), (168, 50, Z(50) + 2), 'cv_body', 0.3, 300)
    # Front: the printed plate lying in its frame, and the door of the expansion port.
    block('plate', (0, 2.6, Z0 + 25.6), (366, 2.4, 38.6), 'cv_gloss', 0.4, light=12)
    def door(x, y, z): d = box(x, y, z, (97.5, -2.0, Z0 + 6.4), (107, 11, 32), 1.6); i = rounded2(x - 97.5, z - Z0 - 5.8, 91, 20.6, 0.6); d = cut(d, np.maximum(i, y + 4.6), 0.3); d = np.minimum(d, box(x, y, z, (97.5, -5.6, Z0 - 1.6), (24, 2.6, 3.4), 0.8)); return d
    Part('door', door, (42, -9, Z0 - 11), (153, 5, Z0 + 24), 'cv_low', 0.45, 260)
    def rainbow(a):
        c = np.array([[0.72, 0.30, 0.50], [0.86, 0.36, 0.22], [0.82, 0.52, 0.20], [0.76, 0.70, 0.22], [0.34, 0.66, 0.30], [0.22, 0.62, 0.66], [0.26, 0.48, 0.72], [0.30, 0.52, 0.70], [0.30, 0.64, 0.40], [0.72, 0.70, 0.22], [0.84, 0.54, 0.20], [0.84, 0.32, 0.18]]); w = a.shape[1]; q = np.linspace(0, len(c) - 1, w); col = np.stack([np.interp(q, np.arange(len(c)), c[:, i]) for i in range(3)], 1); m = a[..., 3] > 0.5; r = 0.075 * a.shape[0]; d = ndimage.distance_transform_edt(~m); o = np.zeros_like(a); k = np.clip(r + 0.5 - d, 0, 1) * np.clip(d + 0.5 - 0.2 * r, 0, 1); inn = ndimage.distance_transform_edt(m); core = np.clip(inn - 0.9 * r, 0, 1) * 0
        o[..., :3] = col[None]; o[..., 3] = np.maximum(k, core); return o
    def name():
        from PIL import Image
        A = art('b_ColecoVision', crop=(0, 0, 1, 0.478), colour='#ffffff'); B = art('b_ColecoVision', crop=(0, 0.52, 1, 1), colour='#ffffff'); a = A.shape[0]; cut_ = lambda M, l, r, h: np.asarray(Image.fromarray((M[:, int(l * M.shape[1]):int(r * M.shape[1])] * 255).astype(np.uint8)).resize((max(1, int((r - l) * M.shape[1] * h)), int(a * h)), Image.LANCZOS)).astype(F) / 255
        one, two, three, four = cut_(A, 0, 0.158, 1.3), cut_(A, 0.158, 1, 1.0), cut_(B, 0, 0.215 * 1.05, 1.3), cut_(B, 0.245, 1, 1.0); g = int(0.07 * a); H = one.shape[0]; W = sum(i.shape[1] for i in (one, two, three, four)) + 2 * g + int(0.12 * a); P = int(0.14 * a); o = np.zeros((H + 2 * P, W + 2 * P, 4), F); o[..., :3] = 1; x = P
        for im, gap in ((one, g), (two, int(0.12 * a)), (three, g), (four, 0)): o[P + H - im.shape[0]:P + H, x:x + im.shape[1]] = im; x += im.shape[1] + gap
        return rainbow(o)
    def front(p):
        p.box(0, 0, 360, 33.4, (0, 0, 0, 0), WH, 1.0, 1.8); p.box(0, 6.6, 356, 16.4, '#c9cbca', r=0.6); p.sign(name(), -127, -7.6, 89); p.sign(words('VIDEO GAME SYSTEM', 'marc', '#dcdcda', 1.05), -49.5, -11.2, 52)
        p.sign(words('EXPANSION MODULE INTERFACE', 'marc', '#2a2a2a', 1.05), 99, 1.4, 62); p.box(97.5, -11.5, 107, 15, (0, 0, 0, 0)); p.sign(badge(WH, 5.6, 0.45), 166, -9.0, 20)
    a = canvas(362, 35.4, front, 11); put(a, (0, -6, Z0 + 26.2), 362, 'front', gloss=0.5, reach=9, name='front')
    def label(p): p.box(0, 0, 119, 39.5, '#111111', WH, 1.1, 1.0); p.box(0, 7.0, 115, 22.6, '#cfd1d0'); p.sign(words('ON', 'marc', '#4a4a4a', 1.0), -51, 7, 5.6); p.sign(words('OFF', 'marc', '#c0492c', 1.0), -50.5, -11, 7.4); p.sign(words('RESET', 'marc', '#c0492c', 1.0), 48.5, -11.2, 11); p.sign(words('INSERT CARTRIDGE HERE', 'marc', '#222222', 1.05), 12, 14.6, 45)
    put(canvas(119.4, 39.9, label, 11), (81.5, 33.5, Z(33) + 6), 119.4, lean=-LEAN, gloss=0.5, name='label')
    # Sockets.
    block('back', (52, 232.6, Z0 + 15), (15, 2, 13), 'cv_deep', 0.3, light=12); block('swch', (54, 237, Z0 + 15), (5, 6, 9), 'cv_low', 0.5); knob('rca', (24, 236, Z0 + 14), 5.0, 8, 'k_steel', 1, 0.4, light=90); knob('rcahole', (24, 240.1, Z0 + 14), 3.6, 0.3, 'cv_deep', 1, 0.05, light=40)
    block('back', (-122, 231.8, Z0 + 13), (23, 2, 15), 'cv_deep', 0.3, light=12); Part('pins', lambda x, y, z: functools.reduce(np.minimum, [np.maximum(length(x + 122 - i * 5.5, z - Z0 - 13 - j * 2.8) - 0.9, np.abs(y - 236) - 4) for i, j in ((-1, -1), (0, -1), (1, -1), (0, 1))]), (-131, 231, Z0 + 7), (-113, 241, Z0 + 18), 'k_steel', 0.25, 90)
    pad((-90, 110.5, Z(110) - 3.0, LEAN))


def pad(lay=None):
    """The hand controller: the stick's end wider and shiny, a grained keypad below; fire keys on both sides. [lay]: lying in the console's well."""
    at = None
    if lay: x, y, z, l = lay; at = pose((x, y, z), 90, 0) if 0 else pose((0, 0, 0), 0) ; M = np.eye(4); c, s = math.cos(math.radians(l)), math.sin(math.radians(l)); M[:3, :3] = np.array([[1, 0, 0], [0, c, -s], [0, s, c]]) @ np.array([[0, -1, 0], [1, 0, 0], [0, 0, 1.0]]); M[:3, 3] = (x, y, z); at = M
    K = 1.035; Y = -6.0; H = -23.0
    def part(n, f, lo, hi, mt, st, li): return Part(n, lambda x, y, z: f(x / K, y / K + Y * 0 + 5.5, z / K) * K, (lo[0] * K, (lo[1] - 5.5) * K, lo[2] * K), (hi[0] * K, (hi[1] - 5.5) * K, hi[2] * K), mt, st, li, at)
    def sign(a, x, y, w, **k): put(a, (x * K, (y - 5.5) * K, 9), w * K, frame=at, **{'gloss': 0.4, **k})
    def outline(x, y):
        a = np.abs(x); up = both(a - 34.0, np.maximum(26 - y, y - 82.5), 2.5); lo = both(a - 32.6, np.maximum(-71.5 - y, y - 44), 2.5); d = np.minimum(up, lo); w = np.maximum(np.maximum(26.8 - a, np.abs(y - 37.0) - 9.6), 0 * x - 9); return cut(d, w, 0.6)
    def body(x, y, z):
        p = outline(x, y); q = np.maximum(p + 2.0, 0); r = np.maximum(y - 78, 0) * 0.35; t = -(2.0 - np.sqrt(np.maximum(4 - np.minimum(q, 2) ** 2, 0))) - r; d = np.maximum(np.maximum(p + np.maximum(H + 5 - z, 0) * 0.35, (z - t) * 0.97), H - z); d = cut(d, fine(np.maximum(np.abs(z + 11.5) - 0.3, -p - 0.8)), 0.05)
        d = cut(d, np.maximum(both(np.abs(x) - 30.6, np.maximum(-69.4 - y, y - 41.3), 0.8), -0.75 - z), 0.25); d = cut(d, np.maximum(length(x, y - 61) - 18.4, -4.2 - z), 0.4)
        for i in range(3):
            for j in range(4): d = cut(d, np.maximum(rounded2(x - (i - 1) * 20, y + 2.0 + 19 * j, 17.6, 16.6, 2.2), -5 - z), 0.4)
        return d
    part('body', body, (-36, -73, H - 1), (36, 84, 1.5), 'cv_body', 0.5, 2600)
    def grain(x, y, z):
        d = np.maximum(both(np.abs(x) - 30.2, np.maximum(-69 - y, y - 40.9), 0.8), np.abs(z + 1.0) - 0.75); d = np.maximum(d, -np.maximum(np.maximum(26.6 - np.abs(x), np.abs(y - 37) - 10.0), 0 * x - 9))
        for i in range(3):
            for j in range(4): d = cut(d, rounded2(x - (i - 1) * 20, y + 2.0 + 19 * j, 17.8, 16.8, 2.2), 0.2)
        return d
    part('grain', grain, (-31.5, -70.5, -2.2), (31.5, 42, 0.4), 'cv_grain', 0.3, 420)
    for s in (-1, 1): part('fire', lambda x, y, z, s=s: cut(both(np.abs(x - s * 31.2) - 3.9, both(np.abs(y - 37) - 8.0, np.abs(z + 7.2) - 7.0, 1.6), 1.2), fine(np.maximum(vents(x, y, z, -7, 1.5, 0.6, 2), 34.6 - np.abs(x))), 0.15), (s * 31.2 - 5, 28, -15), (s * 31.2 + 5, 46, 0.8), 'cv_grey', 0.25, 160)
    # Collar with its eight ribs, neck and the big capped knob.
    part('collar', lambda x, y, z: functools.reduce(np.minimum, [np.maximum(length(x, y - 61) - 18.0, np.abs(z + 3.6) - 0.6), np.maximum(np.abs(length(x, y - 61) - 17.2) - 0.9, np.maximum(z - 0.8, -4 - z))] + [np.maximum(np.abs((y - 61) * math.cos(t) - x * math.sin(t)) - 0.5, np.maximum(np.abs(length(x, y - 61) - 14.6) - 2.9, np.maximum(z + 0.4, -4 - z))) for t in np.radians((0, 45, 90, 135))]), (-20, 41, -5), (20, 81, 2), 'cv_gloss', 0.3, 420)
    part('neck', lambda x, y, z: length(x, y - 61) - np.interp(np.asarray(z, F).ravel(), [-5, 0, 4, 9, 13], [12.5, 11.0, 6.0, 5.4, 9]).reshape(np.shape(z)).astype(F) if 0 else np.maximum((length(x, y - 61) - np.interp(np.asarray(z, F).ravel(), [-5, 0, 4, 9, 13], [12.5, 11.0, 6.0, 5.4, 9]).reshape(np.shape(z)).astype(F)) * 0.8, np.abs(z - 4) - 8.5), (-14, 47, -5), (14, 75, 13), 'cv_gloss', 0.35, 260)
    part('knob', lambda x, y, z: cut(both(length(x, y - 61) - 17.6, np.abs(z - 16) - 5.2, 2.6), np.maximum(length(x, y - 61) - 15.2, 20.6 - z), 0.2), (-19, 42, 10), (19, 80, 22), 'cv_gloss', 0.35, 520); part('cap', lambda x, y, z: both(length(x, y - 61) - 14.9, np.abs(z - 20.4) - 0.9, 0.5), (-16, 45, 19), (16, 77, 22), 'cv_cap', 0.3, 110)
    for j in range(4):
        for i in range(3):
            cx, cy = (i - 1) * 20, -2.0 - 19 * j; dk = j == 3 and i != 1
            part('key', lambda x, y, z, cx=cx, cy=cy, dk=dk: both(rounded2(x - cx, y - cy, 16.0, 15.0, 1.8), np.maximum(z - (-2.2 if dk else 0.2), -5 - z), 0.6), (cx - 9, cy - 9, -5.5), (cx + 9, cy + 9, 1), 'cv_dark' if dk else 'cv_key', 0.3, 100)
            s = words('123456789*0#'[j * 3 + i], 'helvb' if dk else 'marc', '#e8e8e8' if dk else '#26262a', 0.62 if (i, j) == (1, 3) else 1.0); sign(s, cx, cy, 7.0 * s.shape[1] / s.shape[0], name='key')
    sign(badge('#191919', 5.0, 0.5), 0, 34.4, 31, how='raised', deep=0.35, name='maker', lift=0.06)
    part('boot', lambda x, y, z: both(length(x + 30, z + 13.5) - 3.6, np.abs(y - 85) - 4.5, 0.6), (-35, 79, -18), (-25, 91, -9), 'cv_wire', 0.3, 80)

