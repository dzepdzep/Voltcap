"""
Mattel Intellivision (1979, model 2609) and its hand controller: 384 x 222 x 65 mm, controller 64 x 154 x 18 mm.
Both straightened from Intellivision-Console-Set and Intellivision-Controller (Evan-Amos, public domain); the size from the Science Museum's co8094234 (230 x 380 x 65 mm).
Approximate: the back and the underside (no photo of them found), the depth of the wells.
"""
import functools
from kit import *

SETS = {'intellivision': dict(console=('intellivision_console', 30, 65, 12), pad=('intellivision_pad', -205, -95, 20), cam=(-4, 36, 1.0), start=((-122, 96, 41), (-0.94, 0, 0.34)), out=((29, 78, -10), (0.25, 1, 0)), r=2.5, mt='iv_wire', via=[('c', -172, 92, 55), ('c', -206, 84, 42), (-212, 105), (-236, 60), (-222, 20)], coil=(24, 8.5, 0.03, 0.92))}
mat('iv_body', '#413a36', 0.52, 0.05); mat('iv_pad', '#3d3633', 0.44, 0.04); mat('iv_gloss', '#231f1f', 0.16, 0.0, 0.5); mat('iv_deep', '#0c0a0a', 0.85); mat('iv_gold', '#e0c6a3', 0.3, 0.015, 0.0, 0.4); mat('iv_keys', '#d6c09b', 0.32, 0.01, 0.2, 0.15); mat('iv_disc', '#d6bd9a', 0.2, 0.01, 0.0, 0.7); mat('iv_wire', '#15171b', 0.24, 0.0, 0.5); mat('iv_switch', '#262322', 0.4, 0.02)
INK = '#2b211d'; ZS, ZF, ZB, ZV = 18.0, 57.0, 65.0, 53.5
def I(v, a, b): return np.interp(np.asarray(v, F).ravel(), a, b).reshape(np.shape(v)).astype(F)


def spun(lay, r, tint=(0.87, 0.77, 0.63), n=420):
    """Turned metal: the soft fans of light round the middle of a lathe-cut disc."""
    y, x = np.mgrid[0:n, 0:n].astype(F); x = (x + 0.5) / n * 2 - 1; y = 1 - (y + 0.5) / n * 2; t = np.arctan2(y, x); q = length(x, y); k = 0.90 + 0.16 * np.maximum(np.cos(2 * (t - 0.9)), 0) ** 3 + 0.10 * np.maximum(np.cos(2 * (t - 2.3)), 0) ** 8 + 0.012 * np.sin(q * 190)
    a = np.ones((n, n, 4), F); a[..., :3] = np.clip(np.array(tint) * k[..., None], 0, 1); a[..., 3] = np.clip((1 - q) * n / 2, 0, 1); lay(a, 2 * r)


def console():
    def side(x, z): a = np.abs(x); return np.where(z > ZS, a - 192 + (z - ZS) * 0.26, a - 191 + (ZS - z) * 0.55)
    def ends(y, z): f = np.where(z > ZS, (z - ZS) * 0.14, 2.0 + (ZS - z) * 0.42); b = np.where(z > ZS, 222 - (z - ZS) * 0.24, 221 - (ZS - z) * 0.55); return np.maximum(f - y, y - b)
    def body(x, y, z):
        s = both(side(x, z), ends(y, z), 9.0) * 0.96; top = np.where(y < 141, ZF + 0 * x, ZF + np.clip((y - 141) * 0.8, 0, ZB - ZF)); d = both(s, z - top, 4.0); d = np.maximum(d, 1.5 - z)
        a = np.abs(x)
        # The middle with the cooling slots, and the two open wells beside it.
        d = cut(d, np.maximum(np.maximum(both(80.5 - y, y - 142 - 0.5 * np.maximum(z - ZV, 0), 0.5), ZV - z), a - 200), 1.2)
        floor = I(y, [80, 103, 103.5, 112.5, 113, 125, 135], [37, 37, 29, 29, 41, 41, 52]); floor = np.maximum(floor, np.clip((a - 172) * 3, 0, 41)); d = cut(d, np.maximum(np.maximum(36.5 - a + 0.05 * (ZV - z), np.maximum(80.5 - y, y - 142 - 0.5 * np.maximum(z - ZV, 0))), (floor - z) * 0.8), 0.8)
        for cy, n in ((137.0 - 8.8, 24.0), (94.5, 24.0)): v = both(np.abs(np.mod(x + 2.8, 5.6) - 2.8) - 1.65, np.maximum(a - 30.9, np.abs(y - cy) - n / 2 + 0), 1.2); d = cut(d, np.maximum(v, ZV - 2.6 - z), 0.3)
        # Fields of the two gold plates, the wood's field, the parting line, the cartridge door in the right side.
        d = cut(d, np.maximum(rounded2(x, y - 42.5, 350, 46.5, 1.2), ZF - 1.3 - z), 0.5); d = cut(d, np.maximum(rounded2(x, y - 171, 338, 41.5, 1.2), ZB - 1.3 - z), 0.5)
        w = np.maximum(rounded2(x, z - 34.3, 372 - 0.5 * (z - 34), 31.6, 3.0), y - (z - ZS) * 0.14 - 1.2); d = cut(d, w, 0.4); d = cut(d, fine(np.maximum(np.abs(z - ZS) - 0.4, -np.maximum(side(x, z), ends(y, z)) - 1.1)), 0.1)
        c = np.maximum(np.maximum(np.abs(y - 103) - 33 + 0.9 * np.maximum(z - 24, 0) * (y < 103), np.abs(z - 21) - 11), 150 - x); d = cut(d, c, 0.5)
        return cut(d, np.maximum(rounded2(x - 125, y - 36.5, 91, 18.5, 4.5), ZF - 9 - z), 0.3)
    Part('body', body, (-194, -2, 0), (194, 224, 67), 'iv_body', 0.8, 9000)
    for sx in (-1, 1):
        for yy in (30, 196): knob('foot', (sx * 160, yy, 1.0), 7, 2, 'iv_deep', e=0.4, light=36)
    Part('plate', lambda x, y, z: np.maximum(box(x, y, z, (0, 42.5, ZF - 1.0), (348.6, 45.1, 0.9), 0.2), -rounded2(x - 125, y - 36.5, 91, 18.5, 4.5)), (-175, 19, ZF - 2), (175, 66, ZF), 'iv_gold', 0.3, 90); block('plate', (0, 171, ZB - 1.0), (336.6, 40.1, 0.9), 'iv_gold', 0.3, light=12)
    Part('hollow', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 158) - 1, np.abs(y - 103) - 32), np.abs(z - 21) - 10.6), (156, 70, 9), (160, 136, 33), 'iv_deep', 0.8, 12); Part('contacts', lambda x, y, z: box(x, y, z, (166, 103, 20), (16, 46, 2.2), 0.4), (156, 78, 17), (176, 128, 23), 'iv_switch', 0.4, 20)
    # Reset and power sliders in their long slot.
    block('slot', (125, 36.5, ZF - 8.2), (90, 18, 1), 'iv_deep', 0.2, light=12); block('rail', (125, 36.5, ZF - 6.2), (88, 5, 3.6), 'iv_gloss', 0.4, light=12)
    block('reset', (94, 37.5, ZF - 1.0), (25, 16, 12), 'iv_switch', 2.2, light=160); Part('power', lambda x, y, z: both(box(x, y, z, (152, 36.5, ZF - 3.2), (26, 15.5, 10), 2.0), box(x, y, z, (152, 36.5, ZF), (60, 40, 30), 1), 0.1) if 0 else np.minimum(box(x, y, z, (152, 36.5, ZF - 3.2), (26, 15.5, 10), 2.0), box(x, y, z, (152, 36.5, ZF - 1.0), (7, 15.5, 12), 1.6)), (138, 27, ZF - 9), (166, 46, ZF + 6), 'iv_switch', 0.35, 220)
    # Printed: the fine line round both plates, the names, the signs; and the wood foil.
    def line(w, h): return lambda p: p.box(0, 0, w, h, None, '#3a2c25', 0.45, 0.8)
    def front(p):
        line(343.5, 40.5)(p); p.box(125, -6, 92, 19.6, (0, 0, 0, 0)); y = -12.6
        p.sign(art('p_Intellivision', crop=(0.62, 0, 1, 0.185), colour=INK), -147.6, y - 0.2, 41); p.sign(art('b_Intellivision', colour=INK), -97.0, y + 1.0, 51); p.sign(words('Intelligent Television', 'jostl', '#8d7a66'), -51, y - 0.6, 36)
        p.sign(words('RESET', 'mich', INK), 94, 10.6, 13); p.sign(words('OFF-ON', 'mich', INK), 152, 10.6, 16)
    put(canvas(345, 42, front, 11), (0, 42.5, ZF + 6), 345, gloss=0.6, metal=0.3, reach=12, name='front'); put(canvas(333, 37, line(331.5, 35.5), 9), (0, 171, ZB + 6), 333, gloss=0.6, metal=0.3, reach=12, name='back')
    a = wood(371, 31.0, '#27110d', '#6e3224', seed=5, px=8); h, w = a.shape[:2]; X, Y = np.meshgrid((np.arange(w) + 0.5) / 8 - 185.5, 15.5 - (np.arange(h) + 0.5) / 8); a[..., 3] = np.clip(0.5 - rounded2(X, Y, 370.6, 30.8, 2.4) * 8, 0, 1); put(a, (0, -6, 34.3), 371, 'front', lean=math.degrees(math.atan(0.14)), gloss=0.5, reach=16, name='wood')
    M = np.eye(4); M[:3, :3] = np.array([[0, -1, 0], [1, 0, 0], [0, 0, 1.0]]); M[:3, 3] = (117.5, 111.5, 59.5); pad(M, True)


def pad(at=None, stored=False):
    """Keys above, the big metal disc below; the face's middle line is x = 0, y = 0 half-way down."""
    Y = 48.0
    def part(n, f, lo, hi, mt, st, li): return Part(n, lambda x, y, z: f(x, y - Y, z), (lo[0], lo[1] + Y, lo[2]), (hi[0], hi[1] + Y, hi[2]), mt, st, li, at)
    def sign(a, x, y, w, **k): put(a, (x, y + Y, 9), w, frame=at, **{'gloss': 0.5, **k})
    DC = (0.0, -85.5); KY = (0.0, -14.5, -29.1, -43.7); H = -18.0
    def top(x, y): return -0.30 * np.maximum(-113.5 - y, 0) ** 1.0 - 0.0 * x
    def body(x, y, z):
        p = both(np.abs(x) - 32, np.maximum(-125 - y, y - 29.5), 1.6); q = np.maximum(p + 1.6, 0); t = top(x, y) - (1.6 - np.sqrt(np.maximum(2.56 - np.minimum(q, 1.6) ** 2, 0))); r = length(x - DC[0], y - DC[1]); t = t - 1.6 * np.clip(1 - np.abs(r - 23.0) / 4.5, 0, 1) ** 0.5 * (r > 22.5) * 0 - 1.5 * np.clip((27.5 - r) / 4.5, 0, 1) * (r < 27.5)
        d = np.maximum(np.maximum(p, (z - t) * 0.93), np.maximum(H - z, 0 * x - 9)); d = both(d, np.maximum(np.abs(x) - 32 + np.maximum(H + 3 - z, 0), 0 * x - 9), 0.3)
        bez = both(rounded2(x, y + 22.4, 60, 73.5, 9), np.maximum(z - 1.5, -8 - z), 1.2); d = union(d, bez, 0.4); d = cut(d, np.maximum(rounded2(x, y + 21.0, 47.0, 61, 4.0) - 0.9 * np.clip(z + 3.2, 0, 6), -3.3 - z), 0.5)
        ring = both(np.abs(r - 20.9) - 1.5, np.abs(z + 1.5) - 2.2, 0.8); d = union(d, ring, 0.3); d = cut(d, np.maximum(r - 19.4, -7.5 - z), 0.4)
        d = cut(d, fine(np.maximum(np.abs(z + 9.0) - 0.35, np.maximum(-(np.abs(x) - 31.0), 0 * y - 9))), 0.1); return d
    part('body', body, (-34, -127, H - 1), (34, 31, 2.5), 'iv_pad', 0.5, 3800); part('lip', lambda x, y, z: box(x, y, z, (-1, 29.5, -5.6), (54, 4.5, 8.5), 0.6), (-29, 26, -11), (27, 33, 0), 'iv_pad', 0.5, 24)
    def keys(x, y, z):
        t = -2.7 + 0 * x
        for ky in KY: r = length(np.mod(x + 7.5, 15) - 7.5, y - ky); t = t + 0.55 * np.clip((5.5 - r) / 0.9, 0, 1) - 0.35 * np.clip((4.9 - r) / 3.0, 0, 1)
        return np.maximum(np.maximum(np.abs(x) - 23.4, np.abs(y + 21) - 30.4), np.maximum((z - t) * 0.8, -3.6 - z))
    part('keys', keys, (-24, -52, -4), (24, 10, -1.5), 'iv_keys', 0.3, 700)
    def face(p):
        for j in range(4):
            for i in range(3):
                x, y = (i - 1) * 15, KY[j] + 21; p.box(x, y, 12.7, 12.0, '#211c1b', r=1.6); q = [(x + 5.55 * math.copysign(abs(math.cos(t)) ** 0.55, math.cos(t)), y + 5.2 * math.copysign(abs(math.sin(t)) ** 0.55, math.sin(t))) for t in np.radians(np.arange(0, 360, 6))]; p.poly(q, '#d6c09b')
                t = ('123', '456', '789', ('clear', '0', 'enter'))[j][i]; w_ = len(t) > 1; s = words(t, 'helv' if w_ else 'mich', INK); s = s if w_ else outlined(s, 0.03, INK); p.sign(s, x, y + 0.2, {'clear': 8.0, 'enter': 8.6}.get(t, 3.3 * s.shape[1] / s.shape[0]))
    sign(canvas(46, 60, face, 16), 0, -21, 46, name='keys', gloss=0.45)
    part('disc', lambda x, y, z: both(length(x - DC[0], y - DC[1]) - 17.8, np.maximum(z - 0.1 + 0.0035 * ((x - DC[0]) ** 2 + (y - DC[1]) ** 2) * 0, -3 - z), 0.5), (-19, -105, -3.5), (19, -66, 1), 'iv_disc', 0.35, 160); spun(lambda a, w: sign(a, *DC, w, name='spun', gloss=0.75, metal=0.5), 17.3); part('bed', lambda x, y, z: np.maximum(length(x - DC[0], y - DC[1]) - 19.3, np.abs(z + 5.5) - 1.5), (-20, -106, -8), (20, -65, -3), 'iv_deep', 0.5, 40)
    for s in (-1, 1):
        for cy in (-18.0, -34.5): part('fire', lambda x, y, z, s=s, cy=cy: both(np.abs(x - s * 32.0) - 1.7, np.maximum(np.abs(y - cy) - 6.2, np.abs(z + 8.5) - 3.4), 0.7), (s * 32 - 3, cy - 7, -13), (s * 32 + 3, cy + 7, -4), 'iv_gloss', 0.3, 60)
