"""
Atari Lynx, the first model (1989). 273 x 108 x 51 mm. Measured on Atari-Lynx-I-Handheld (Evan-Amos, public domain): camera solved from the two nested plates round the screen, brought to the real width.
The back follows descriptions of the machine: its lines are approximate.
"""
from kit import *
import atari

SETS = {'lynx': dict(console=('lynx_hand', 0, 0, 0), hand=(112, 44), stand='lynx_stand', pad=None, cam=(-20, 18, 1.0))}
mat('ly_case', '#55565a', 0.44, 0.05); mat('ly_low', '#4b4c50', 0.48, 0.07); mat('ly_plate', '#5c5d61', 0.38, 0.03); mat('ly_ring', '#232326', 0.42, 0.03); mat('ly_black', '#0b0b0d', 0.2, 0, 0.6); mat('ly_glass', '#09090b', 0.07, 0, 1.0); mat('ly_lcd', '#3f4243', 0.16, 0, 0.6); mat('ly_key', '#232427', 0.42, 0.02); mat('ly_btn', '#0c0c0f', 0.08, 0, 1.0); mat('ly_deep', '#070708', 0.85); mat('ly_frame', '#3a3c3f', 0.35, 0.01)
K = 0.967          # the straightened picture's millimetres -> the real width of 273 mm
OR = '#f2a21c'
TOP = [(0, 50.6), (34, 50.3), (62, 49.2), (76, 49.8), (92, 51.4), (106, 52.0), (118, 48.5), (127.5, 39), (133.4, 25), (135.6, 8), (135.0, -10), (131.2, -28), (124.5, -43), (114, -52.6), (100, -55.6), (82, -55.2), (70, -54.2)]


def sized(name, f, lo, hi, mt, step, light, at): return Part(name, lambda x, y, z: f(x / K, y / K, z / K) * K, tuple(v * K for v in lo), tuple(v * K for v in hi), mt, step, light, at)
def sign(a, x, y, w, at, turn=0, h=12, **k): put(a, (x * K, y * K, h), w * K, turn=turn, gloss=k.pop('gloss', 0.5), frame=at, **k)


def hand(at=None):
    half = TOP + [(69.0, -50.5)]
    pts = half + [(-x, y) for x, y in half[::-1] if x]; grip = Flat(np.array(half[:1] + curve([(x, y) for x, y in half[1:-1]], 260, closed=False).tolist() + half[-1:] + [(-69.0, -50.5)] + [(-x, y) for x, y in curve([(x, y) for x, y in half[1:-1]], 260, closed=False).tolist()[::-1]]), 0.25, soft=0.3)
    def mid(y, z): return np.maximum(-50.4 - y - np.minimum(np.maximum(-z - 1.0, 0) * 0.9, 9.0), y - 50.4)            # the middle's lower edge slopes out towards the back
    def out(x, y, z): d = np.minimum(grip(x, y), np.maximum(np.abs(x) - 70, mid(y, z))); return d
    def swell(z): return 4.4 * np.clip(1 - ((z + 17) / 17) ** 2, 0, 1)                                            # both halves grow towards the seam
    BT = ((97, 32.5), (116.7, 35.5), (96, -36.5), (115.5, -39)); PL = ((-55.4, 8.5), (-55.2, -7.0), (71.8, 14.5), (71.8, -0.5), (71.5, -15.5))
    def plate(x, y): return 0.45 + 0.9 * np.clip((41 - y) / 80, 0, 1)                                              # the screen's plate stands out most at its lower edge
    def front(x, y, z):
        d = out(x, y, z) - swell(z) * np.clip((np.abs(x) - 60) / 30, 0, 1); q = np.maximum(d + swell(z) * 0 + 4.5, 0); t = -(4.5 - np.sqrt(np.maximum(20.25 - np.minimum(q, 4.5) ** 2, 0))) * np.clip((np.abs(x) - 66) / 8, 0.25, 1)
        a = np.maximum(np.maximum(d, (z - t) * 0.93), -17.0 - z)
        a = cut(a, np.maximum(np.abs(np.maximum(np.abs(x) - 80.6, np.abs(y + 0.3) - 50.0)) - 0.28, np.maximum(-0.9 - z, -50 - y)), 0.1)
        a = union(a, np.maximum(np.maximum(np.abs(x) - 61.7, np.abs(y - 1) - 40), np.abs(z + 2) - 2 - plate(x, y)), 0.0); a = cut(a, np.maximum(rounded2(x + 55.2, y - 1.3, 14.4, 23.4, 3.2), -0.9 - z), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 44.6, np.abs(y - 1.7) - 35.9), -2.6 - z), 0.1)
        for cx, cy in PL: a = cut(a, np.maximum(rounded2(x - cx, y - cy, 12.6, 5.9, 2.9), -4 - z), 0.3)
        for cx, cy in BT: a = cut(a, np.maximum(length(x - cx, y - cy) - 8.3, -6 - z), 0.3)
        a = cut(a, np.maximum(length(x + 100.2, y + 1.8) - 25.2, -4 - z), 0.3)
        for cx, cy in ((-54.2, 43.6), (54.6, 43.4), (-54.2, -43.8), (54.2, -43.6)): a = cut(a, np.maximum(length(x - cx, y - cy) - 1.15, -6 - z), 0.1)
        gx = np.round((x - 90) / 3.03); gy = np.round((19.5 - y) / 2.94); n = np.where((gy < 0.5) | (gy > 14.5), 10, np.where((gy < 2.5) | (gy > 12.5), 11, 12)); ok = (gx > -0.5) & (gx < n + 0.5) & (gy > -0.5) & (gy < 15.5)
        h = np.where(ok, length(x - 90 - gx * 3.03, y - 19.5 + gy * 2.94) - 0.72, 2.0); return cut(a, np.maximum(h, -3 - z), 0.05)
    sized('front', front, (-142, -62, -18), (142, 58, 2.5), 'ly_case', 0.5, 5200, at)
    sized('spkbed', lambda x, y, z: np.maximum(rounded2(x - 108, y + 2.5, 40, 47, 3), np.abs(z + 2.9) - 0.5), (86, -28, -4), (130, 23, -2), 'ly_deep', 0.8, 12, at)
    def rear(x, y, z):
        a = np.abs(x); u = np.clip((a - 62) / 12, 0, 1); u = u * u * (3 - 2 * u); dp = 31.0 + 11.0 * u; d = out(x, y, z * 0 - 17) - 4.4 * np.clip((a - 60) / 30, 0, 1); q = np.maximum(d + 10, 0); t = -dp + 10 - np.sqrt(np.maximum(100 - np.minimum(q, 10) ** 2, 0))
        b = np.maximum(np.maximum(d, (t - z) * 0.9), z + 17.5); b = cut(b, np.maximum(np.abs(rounded2(x, y - 2, 88, 54, 3)) - 0.3, z + 30.2), 0.1); b = cut(b, np.maximum(np.maximum(np.abs(y + 21) - 2.6, np.maximum(a - 9, vents(x, y, z, 0, 2.4, 1.1, 0))), z + 30.2), 0.15)
        for s in (-1, 1):
            for yy in (-38, 40): b = cut(b, np.maximum(length(a - 100, y - yy) - 2.8, z + 32), 0.3)
        return b
    sized('rear', rear, (-142, -62, -43), (142, 58, -17), 'ly_low', 0.6, 3000, at)
    sized('seam', lambda x, y, z: np.maximum(out(x, y, z * 0 - 17) - 4.4 * np.clip((np.abs(x) - 60) / 30, 0, 1) + 0.8, np.abs(z + 17.25) - 0.4), (-142, -62, -18), (142, 58, -16.5), 'ly_deep', 0.6, 160, at)
    # Glass, the sunk picture and its stepped frame.
    sized('glass', lambda x, y, z: cut(np.maximum(np.maximum(np.abs(x) - 44.4, np.abs(y - 1.7) - 35.7), np.abs(z + 0.9) - 1.3), np.maximum(np.maximum(np.abs(x) - 39.6, np.abs(y - 0.4) - 23.7), -9), 0.1), (-46, -36, -3), (46, 39, 1), 'ly_glass', 0.45, 160, at)
    sized('frame', lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(x) - 40.5, np.abs(y - 0.4) - 24.6), np.abs(z + 2.6) - 1.5), -(np.maximum(np.abs(x - 0.4) - 37.2, np.abs(y + 0.6) - 22.0) - 0.9 * np.round(np.clip((z + 4.1) / 3, 0, 1) * 2))), (-42, -26, -5), (42, 27, 0), 'ly_frame', 0.35, 220, at); block('lcd', (0.4 * K, -0.6 * K, -3.9 * K), (76.5 * K, 46 * K, 0.5), 'ly_lcd', 0.05, light=12, at=at)
    # The black steering disc in its ring; keys and buttons.
    sized('ring', lambda x, y, z: cut(rim(length(x + 100.2, y + 1.8) - 24.9, np.abs(z + 1.4) - 2.2 + 0.02 * np.maximum(length(x + 100.2, y + 1.8) - 18, 0), 0.5), np.maximum(length(x + 100.2, y + 1.8) - 17.3, -2.6 - z), 0.3), (-126, -28, -5), (-74, 24, 2), 'ly_ring', 0.4, 420, at)
    def cross(x, y, z):
        u, v = x + 100.2, y + 1.8; r = length(u, v); disc = both(r - 16.7, np.maximum(z - 0.5 - 0.004 * r ** 2, -3 - z), 0.4); arm = np.minimum(np.maximum(np.abs(u) - 4.6, np.abs(v) - 13.9), np.maximum(np.abs(v) - 4.6, np.abs(u) - 13.9)); b = union(disc, both(arm, np.maximum(z - 2.9 - 0.006 * r ** 2, -1 - z), 0.7), 0.4)
        p, q = (np.abs(u) + np.abs(v)) * 0.7071 - 13.2, (np.abs(u) - np.abs(v)) * 0.7071; return union(b, np.maximum(np.maximum(np.abs(q) - 1.5 - p * 0.8, np.abs(p) - 1.2), np.abs(z - 1.2) - 0.6), 0.1)
    sized('cross', cross, (-118, -20, -4), (-83, 16, 5), 'ly_black', 0.36, 1000, at)
    for cx, cy in PL:
        zt = plate(cx, cy) * (cx < 0) * 0 + (0.9 if cx < 0 else 1.6); sized('key', lambda x, y, z, cx=cx, cy=cy, zt=zt: both(rounded2(x - cx, y - cy, 11.4, 4.8, 2.4), np.maximum(z - zt, -4 - z), 1.0), (cx - 7, cy - 4, -5), (cx + 7, cy + 4, 3), 'ly_key', 0.36, 150, at)
    for cx, cy in BT: knob('button', (cx * K, cy * K, -0.6), 7.85 * K, 5.0, 'ly_btn', e=1.3, light=300, at=at, dish=0.9)
    # Prints.
    sign(art('s_atarilynx', crop=(0.158, 0, 1, 1), colour=OR), 0.2, 31.0, 49, at); sign(atari.both_('#b9bbbe'), -0.2, -29.0, 13.6, at, gloss=0.3)
    T = lambda s: words(s, 'helv', OR, 1.02, 0.06)
    for t, x, y, w in (('ON', -70.0, 7.0, 3.4), ('OFF', -69.4, -8.2, 4.6), ('OPTION 1', 72.2, 18.6, 10.8), ('RESTART', 72.2, 6.0, 10.6), ('FLIP', 69.3, -8.7, 5.0), ('OPTION 2', 72.0, -20.9, 10.8), ('B', 91, 41, 1.5), ('A', 110, 43.7, 1.6)): sign(T(t), x, y, w, at, name='word')
    for t, x, y, w in (('B', 89.8, -44.6, 1.5), ('A', 109, -47.6, 1.6)): sign(T(t), x, y, w, at, turn=180, name='word')
    def lines(p):
        W = (232, 233, 235); q = lambda *a: p.line([(x - 72, y) for x, y in a], W, 0.5)
        q((67.0, 14.4), (65.0, 14.4), (65.0, 7.2), (66.6, 7.2)); q((66.6, 6.0), (65.0, 6.0), (65.0, -7.4), (66.6, -7.4)); q((66.6, -8.8), (65.0, -8.8), (65.0, -15.6), (65.6, -15.6)); q((78.4, 18.2), (79.4, 18.2), (79.4, 13.8), (78.6, 13.8)); q((78.2, -15.9), (79.2, -15.9), (79.2, -20.7), (78.2, -20.7)); q((78.6, -2.3), (78.6, -0.9)); q((79.6, -2.3), (79.6, -0.9))
    sign(canvas(18, 44, lines), 72, 0, 18, at, name='lines'); sign(canvas(4, 18, lambda p: [p.line([(-1.2, y), (1.2, y)], (232, 233, 235), 0.45) for y in (7.4, -8.0)]), -64.6, 0, 4, at, name='dash')
    # Below: the brightness wheel with its mark; right: the two jacks; top: the card door.
    knob('wheel', (-56.5 * K, -56.4 * K, -12.5), 5.6, 2.6, 'ly_black', e=0.4, light=90, at=at)
    put(canvas(18, 5, lambda p: (p.box(1, 1.7, 15, 0.7, (226, 138, 34)), p.sign(words('BRIGHTNESS', 'helv', '#e28a22'), 0, -0.9, 15.5))), (-78 * K, -75, -7.5), 15.5, 'front', gloss=0.5, name='word', frame=at)


def stand(): cradle(262, 112, 44)
