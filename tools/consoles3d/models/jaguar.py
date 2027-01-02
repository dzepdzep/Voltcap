"""
Atari Jaguar (1993) and its keypad controller. 241 x 247 x 55 mm; the pad 158 x 119 mm.
Plan read from the museum's straight view from above (Computer History Museum 102674795: looked at only), heights from solving the cameras of Atari-Jaguar-Bare-HL and
Atari-Jaguar-Console-Back; the pad straight from Atari-Jaguar-Controller-Flat (all Evan-Amos, public domain). Approximate: how deep the pad is, its underside.
"""
from kit import *
import sg, atari

SETS = {'jaguar': dict(console=('jaguar_console', 50, 60, -12), pad=('jaguar_pad', -100, -70, 12), cam=(2, 36, 1.0), plug='jaguar_plug', port=(-22, 6.5, 12.5), out=((0, 66, -9), (0, 1, 0)), r=2.5, mt='jg_wire', via=[(-60, 30), (-30, -60), (10, -110)])}
mat('jg_body', '#2b2d30', 0.44, 0.06); mat('jg_low', '#232528', 0.5, 0.06); mat('jg_smooth', '#303236', 0.36, 0.015); mat('jg_deep', '#08080a', 0.85); mat('jg_red', '#d2301c', 0.24, 0.01, 0.35); mat('jg_key', '#4b4e52', 0.36, 0.01); mat('jg_black', '#17181a', 0.32, 0.01, 0.1); mat('jg_wire', '#161617', 0.5); mat('jg_pcb', '#2c5a40', 0.4)
U = lambda v: (236 - v) * 1.05


def poly(x, y, pts, r):
    """A convex plate through [pts] (going round), its corners rounded by [r]."""
    d = None; n = len(pts); s = sum(pts[i][0] * pts[(i + 1) % n][1] - pts[(i + 1) % n][0] * pts[i][1] for i in range(n))
    for i in range(n):
        (a, b), (c, e) = pts[i], pts[(i + 1) % n]; L = math.hypot(c - a, e - b); nx, ny = (e - b) / L, (a - c) / L
        if s < 0: nx, ny = -nx, -ny
        q = (x - a) * nx + (y - b) * ny; d = q if d is None else both(d, q, r)
    return d


def front(x): return 8.4 * (x / 68.0) ** 2
def back(x): return 244.7 - 11.0 * np.clip((np.abs(x) - 58) / 45, 0, 2) ** 1.15
def finback(a): return 237.0 - 28.5 * np.clip((a - 67) / 45, 0, 2) ** 1.3


def console():
    def shoulder(x, y):
        c = np.interp(np.asarray(y, F).ravel(), [0, 12, 45, 238], [40.5, 43.0, 47.0, 59.0]).reshape(np.shape(y)).astype(F); e = np.interp(np.asarray(y, F).ravel(), [0, 30, 70], [26.0, 27.5, 30.0]).reshape(np.shape(y)).astype(F)
        return c - (c - e) * (np.maximum(np.abs(x) - 30, 0) / 84.0) ** 2
    def channel(x, y): return np.where(y > 124, np.abs(x) - 63.0, length(x, y - 124) - 63.0)
    def floor(x, y):
        r = length(x, y - 122); return 44.6 - 3.1 * np.clip((y - 200) / 45, 0, 1) ** 2 - np.where(r < 53, 0.45 + 2.6 * (1 - (r / 53) ** 2), 0) - 16.0 * np.clip((np.abs(x) - 52) / 51, 0, 1.3) ** 2 * (y > 150)
    def lip(x, y): return ((np.abs(x) / 71.0) ** 2.8 + (np.abs(y - 4) / 42.0) ** 2.8) ** (1 / 2.8) * 42 - 42
    def slab(x, y): return both(np.abs(x) - 114.5, (front(x) - y) * 0.95, 16)
    def cap(x, y, z):
        a = np.abs(x); o = slab(x, y); s = shoulder(x, y); q = np.maximum(o + 9, 0); rim_ = 9 - np.sqrt(np.maximum(81 - np.minimum(q, 9) ** 2, 0)); d = np.maximum(o, (z - s + rim_ * 0.8) * 0.9); d = np.maximum(d, (y - finback(a)) * 0.9)
        d = cut(d, np.maximum(channel(x, y) + 0.35 * np.maximum(s - z, 0), floor(x, y) - z), 0.8)
        sl = np.maximum(np.abs(np.mod(a - 67 + 2.45, 4.9) - 2.45) - 1.05, np.maximum(np.maximum(65 - a, a - 113), 200.5 - 28.5 * np.clip((a - 67) / 45, 0, 2) ** 1.3 - y)); d = cut(d, np.maximum(sl, np.maximum(floor(x, y), s - 15.5) - z), 0.15)
        d = np.maximum(d, 17.2 - z); d = cut(d, np.maximum(np.maximum(a - 70.5, z - 25.0), y - front(x) - 6.0), 0.4)
        g = lip(x, y); d = cut(d, np.maximum(np.abs(g) - 0.55, np.maximum(s - 1.8 - z, y - 52)), 0.2); d = cut(d, np.maximum(np.maximum(np.abs(a - 70.9) - 0.8, y - 12), 17 - z), 0.2)
        return d
    def block(x, y, z): a = np.abs(x); o = np.maximum(a - 103, np.maximum((y - back(x)) * 0.97, 150 - y)); t = floor(x, y); return np.maximum(both(o, (z - t) * 0.95, 2.2), t - 9.0 - z)
    def body(x, y, z):
        d = union(cap(x, y, z), block(x, y, z), 0.0); ytop = 205.5 - 0.00175 * 0 + (31 - 26) * 1.05 * (1 - (x / 53.5) ** 2); slot = np.maximum(np.abs(x) - 53.5, np.maximum(190.0 - y, y - 210 - (ytop - 205.5))); return cut(d, np.maximum(slot, 10 - z), 0.5)
    Part('body', body, (-117, -1, 16), (117, 246, 62), 'jg_body', 0.7, 7200)
    def base(x, y, z):
        a = np.abs(x); o = np.minimum(np.maximum(slab(x, y) + 1.6, y - 205), np.maximum(a - 101.8, np.maximum((y - back(x) + 1.3) * 0.97, 150 - y))); lo = np.maximum(3.5 - z, 0) * 0.9; d = np.maximum(o + lo, np.maximum(1.4 - z, z - np.where(y > 205, floor(x, y) - 8.5, np.where((a < 70) & (y < 30), 25.5, 16.6)))); d = np.maximum(d, np.where((a < 70) & (y < 40), front(x) + 6.0 - y, -99))
        d = cut(d, np.maximum(np.maximum(np.maximum(a - 53, np.abs(y - 200) - 13), 22 - z), -99), 0.2)
        for cx in PX: d = cut(d, np.maximum(rounded2(x - cx, z - 12.8, 27, 14, 1.5), y - 15), 0.3)
        for i in range(2): d = cut(d, np.maximum(np.maximum(np.abs(np.mod(x + 1.98, 3.96) - 1.98) - 1.0, a - 58.6), np.maximum(np.abs(z - (30.4 - i * 4.2)) - 1.0, 240 - y)), 0.1)
        d = cut(d, np.maximum(np.maximum(a - 35.2, np.abs(z - 10.4) - 6.0), 222 - y), 0.3); d = cut(d, np.maximum(length(x - 83, z - 15.1) - 5.2, 231 - y), 0.3)
        d = cut(d, np.maximum(rounded2(x + 65, z - 15.5, 11.6, 6.0, 0.5), 234 - y), 0.2); return cut(d, np.maximum(rounded2(x + 81.5, z - 15.8, 12.8, 12.2, 0.5), 229 - y), 0.2)
    PX = (-22.0, 22.0)
    Part('base', base, (-115, -1, 1), (115, 245, 37), 'jg_low', 0.7, 2600)
    block_ = globals()['block']
    block_('slotbed', (0, 200, 22.5), (106, 22, 1), 'jg_deep', 0.3); Part('slotrim', lambda x, y, z: np.maximum(rim(rounded2(x, y - 197, 92, 9, 1), np.abs(z - 28) - 6, 0.4), -rounded2(x, y - 197, 88, 5.5, 0.5)), (-48, 190, 21), (48, 204, 36), 'jg_black', 0.5, 200)
    Part('slotwall', lambda x, y, z: np.maximum(rim(np.maximum(np.abs(x) - 54.4, np.abs(y - 200.4) - 15), np.abs(z - 30) - 8.5, 0.1), -np.maximum(np.abs(x) - 53.4, np.abs(y - 200.4) - 11.5)), (-56, 184, 21), (56, 217, 39.5), 'jg_deep', 0.9, 40)
    block_('holebed', (0, 239.2, 28.3), (118, 1, 7.5), 'jg_deep', 0.2)
    # The two plates standing off each side.
    for s in (-1, 1):
        ztop = lambda y: 28.3 + 0.012 * (y - 71)
        Part('plate', lambda x, y, z, s=s: both(np.maximum(np.abs(s * x - 119.1) - 1.35, np.abs(y - 138.6) - 67.2), np.maximum(z - ztop(y), 7.0 - z), 0.4), (min(s * 117, s * 121.5), 70, 6), (max(s * 117, s * 121.5), 207, 32), 'jg_body', 0.5, 90)
        Part('plate2', lambda x, y, z, s=s: both(np.maximum(np.abs(s * x - 115.9) - 0.6, np.abs(y - 140) - 66), np.maximum(z - ztop(y) - 0.3, 9.0 - z), 0.3), (min(s * 114, s * 117.5), 72, 8), (max(s * 114, s * 117.5), 208, 32), 'jg_body', 0.4, 70)
        block_('bridge', (s * 116.2, 138, 18), (5, 120, 12), 'jg_deep', 0.3)
    # The long oval key, the lamp, the names.
    Part('power', lambda x, y, z: both((length(x / 12.0, (y - 45.2) / 6.6) - 1) * 6.6, np.maximum(z - 48.6 + 1.2 * ((x / 12.0) ** 2 + ((y - 45.2) / 6.6) ** 2), 42 - z), 1.0), (-13, 37, 41), (13, 53, 50), 'jg_red', 0.35, 420)
    knob('lampring', (0, 29.4, 44.9), 1.9, 1.0, 'jg_black', e=0.3, light=70, dish=-0.0); knob('lamp', (0, 29.4, 45.35), 1.1, 0.5, 'jg_deep', e=0.1, light=40)
    put(atari.both_('#eef0f0'), (-0.8, 22.9, 70), 18.5, gloss=0.4, name='maker'); put(words('®', 'jost', '#eef0f0'), (9.6, 24.4, 70), 1.6, gloss=0.4, name='maker2')
    def arc(a, sag):
        h, w = a.shape[:2]; n = int(round(sag / 107 * w)); o = np.zeros((h + n, w, 4), F); o[..., :3] = a[h // 2, w // 2, :3] if 0 else 0.93; t = np.linspace(-1, 1, w); k = np.round((1 - t ** 2) * n).astype(int)
        for i in range(w): o[k[i]:k[i] + h, i] = a[:, i]
        return o
    put(arc(words('64-BIT INTERACTIVE MULTIMEDIA SYSTEM', 'jostb', '#eef0f0', 1.0, 0.26), 6.0), (0, 14.6, 70), 107, gloss=0.4, name='line')
    put(art('s_atarijaguar', crop=(0, 0.2, 1, 1), colour='#cf3a24'), (-79, 62.5, 90), 70, turn=25, gloss=0.4, name='name')
    # Under the lip: two metal-rimmed fifteen-pin sockets and their numbers.
    for i, cx in enumerate(PX):
        Part('shell', lambda x, y, z, cx=cx: np.maximum(np.maximum(sg.dee(x - cx, z - 12.8, 24.5, 9.8, 2.6), np.abs(y - 11.3) - 3.3), -np.maximum(sg.dee(x - cx, z - 12.8, 22.9, 8.2, 2.0), y - 14.0)), (cx - 14, 7, 6), (cx + 14, 16, 19), 'k_steel', 0.3, 220)
        Part('tongue', lambda x, y, z, cx=cx: np.maximum(sg.dee(x - cx, z - 12.8, 21.0, 6.6, 1.8), np.abs(y - 12.5) - 2), (cx - 12, 10, 8), (cx + 12, 15, 17), 'jg_black', 0.3, 80); block_('portbed', (cx, 15, 12.8), (26.5, 0.8, 13.5), 'jg_deep', 0.2)
        for row in range(3):
            for k in range(5): knob('pinhole', (cx + (k - 2) * 3.4 + (row - 1) * 0.9, 10.45, 12.8 + (1 - row) * 2.0), 0.6, 0.3, 'jg_deep', 1, 0.05, 0.2, 12)
        put(words(str(i + 1), 'jostb', '#3a3c40'), ((-44, 44)[i], -10, 13.5), 2.6, 'front', how='raised', deep=0.3, gloss=0.5, name='word')
    # The back.
    for x0, x1 in ((28.5, 10.0), (0.5, -32.5)):
        block_('edge', ((x0 + x1) / 2, 233, 11.2), (abs(x0 - x1), 16, 1.5), 'jg_pcb', 0.2)
        for i in range(int(abs(x0 - x1) / 2.1)): block_('tooth', (min(x0, x1) + 1.6 + i * 2.1, 236, 12.05), (1.3, 9, 0.25), 'k_gold', 0.05, light=12)
    block_('openbed', (0, 222.5, 10.4), (71, 1, 12.6), 'jg_deep', 0.2); knob('dcbed', (83, 231.5, 15.1), 5.4, 0.8, 'jg_deep', 1, 0.1, light=40); knob('dcpin', (83, 235.5, 15.1), 1.1, 7, 'k_steel', 1, 0.3, 0.25, 30)
    block_('swframe', (-65, 234.6, 15.5), (11.4, 1, 5.8), 'k_steel', 0.2); block_('swknob', (-67.6, 237, 15.5), (4.2, 5, 3.4), 'jg_black', 0.4); block_('rfbox', (-81.5, 229.8, 15.8), (12.6, 1.2, 12), 'k_steel', 0.2)
    socket('rca:black', -81.5, 15.8, 230.5, 1); knob('rfout', (-81.5, 234.5, 15.8), 4.4, 8, 'k_steel', 1, 0.5, light=90); knob('rfin', (-81.5, 238.6, 15.8), 3.1, 0.5, 'jg_black', 1, 0.1, light=40); knob('rfhole', (-81.5, 238.9, 15.8), 1.3, 0.5, 'jg_deep', 1, 0.05, 0.25, 24)
    G_ = '#36383c'
    for t, x, z, w in (('POWER', 82, 6.4, 11), ('DSP', 30, 19.0, 6), ('AV', -11, 18.8, 4), ('L   H', -65, 20.4, 7.5), ('TV', -80, 6.5, 4)): put(words(t, 'jost', G_), (x, 262, z), w, 'back', how='raised', deep=0.3, gloss=0.5, name='word')
    for s in (-1, 1):
        for y in (34, 215): knob('foot', (s * 84, y, 1.0), 7, 2.0, 'k_rubber', light=50)


def pad(at=None):
    """z 0 = its upper face beside the buttons."""
    def outline(x, y):
        a = np.abs(x); up = (((a / 79.0) ** 2.5 + (np.maximum(y + 5, 0) / 62.0) ** 2.5) ** 0.4 - 1) * 62; w = np.interp(np.asarray(y, F).ravel(), [-60, -50, -40, -30, -20, -5], [68.0, 71.5, 74.9, 77.3, 78.7, 79.0]).reshape(np.shape(y)).astype(F); return np.where(y > -5, up, both((a - w) * 0.98, -58.0 - y, 1.5))
    def face(x, y):
        a = np.abs(x); k = np.clip((40 - y) / 30, 0, 1); return -0.105 * np.maximum(12.3 - y, 0) - (2.5 + 10.5 * k) * (np.maximum(a - 52, 0) / 27) ** 2.4 - 0.9 * (y < 12.3) * np.clip((62 - a) / 4 + 1, 0, 1) * 0
    def plate(x, y): return both(both(12.4 - y, np.abs(x) - 70.5, 15), outline(x, y) + 1.6, 1.0)
    def panel(x, y): w = np.interp(np.asarray(y, F).ravel(), [-60, -54, -45, -30, -12, 5, 12], [44.5, 47.5, 51.8, 56.5, 58.4, 56.8, 55.5]).reshape(np.shape(y)).astype(F); return both(np.abs(x) - w, y - 10.5, 5)
    def seat_(x, y): return rounded2(x, y + 26, 68.4, 57.4, 3)
    BT = {'A': [(37.3, 42.6), (45.2, 49.3), (56.2, 43.2), (49.0, 35.8)], 'B': [(26.6, 31.6), (33.4, 38.8), (44.8, 32.8), (38.3, 25.2)], 'C': [(15.2, 15.3), (24.6, 27.8), (35.6, 21.6), (30.8, 14.7)]}
    KX = (-19.3, 0.2, 19.7); KY = (-6.2, -18.8, -31.3, -43.8)
    def pill(x, y, cx, cy, q, l, w): c, s = math.cos(q), math.sin(q); u = (x - cx) * c + (y - cy) * s; v = (y - cy) * c - (x - cx) * s; return length(np.maximum(np.abs(u) - (l - w) / 2, 0), v) - w / 2
    PQ = math.radians(54); PP = ((-9.0, 23.2), (2.6, 23.2))
    def steps(x, y): return np.maximum(length(x, y - 70.3) - 36.8, y - 51.5)
    def body(x, y, z):
        o = outline(x, y); t = np.maximum(face(x, y), np.where(plate(x, y) < 0, 0.45, -99)); a = np.abs(x)
        bot = -25.0 - 7.0 * np.clip((a - 30) / 25, 0, 1) ** 1.5 * np.clip((20 - y) / 40, 0, 1); q = np.maximum(o + 7, 0); under = bot + 7 - np.sqrt(np.maximum(49 - np.minimum(q, 7) ** 2, 0)); rr = np.maximum(o + 3.5, 0); top_ = t - (3.5 - np.sqrt(np.maximum(12.25 - np.minimum(rr, 3.5) ** 2, 0))) * 0.9
        d = np.maximum(o, np.maximum((z - top_) * 0.93, (under - z) * 0.93)); d = cut(d, np.maximum(np.abs(z + 15 - 0.02 * y) - 0.4, -(o + 1.1)), 0.15)
        d = cut(d, np.maximum(np.abs(panel(x, y)) - 0.28, np.maximum(t - 0.9 - z, -57 - y)), 0.1); d = cut(d, np.maximum(rounded2(x, y - 6.5, 105, 3.0, 1.5), t - 1.7 - z), 0.35)
        d = cut(d, np.maximum(np.minimum(seat_(x, y), np.maximum(a - 33, y + 50)), t - 0.95 - z), 0.25); d = cut(d, np.maximum(np.maximum(a - 46 + 0.8 * (y + 58), y + 53.5), t - 2.6 - 0.9 * (-53.5 - y) - z), 0.3)
        for cx in KX:
            for cy in KY: d = cut(d, np.maximum(rounded2(x - cx, y - cy, 13.8, 6.0, 3), t - 4 - z), 0.25)
        r = length(x + 39.5, y - 33.1); d = cut(d, np.maximum(np.abs(r - 18.5) - 0.3, 0.1 - z), 0.1); d = cut(d, np.maximum(r - 13.1, -4 - z), 0.3)
        for i in range(8): w = i * math.pi / 4; R = 15.3; d = cut(d, np.maximum(length(x + 39.5 - R * math.cos(w), y - 33.1 - R * math.sin(w)) - (0.5 if i % 2 else 1.1), -0.3 - z), 0.05)
        for p in BT.values(): d = cut(d, np.maximum(poly(x, y, p, 3.0) - 0.45, -3 - z), 0.2)
        for cx, cy in PP: d = cut(d, np.maximum(pill(x, y, cx, cy, PQ, 11.6, 4.9), -3 - z), 0.25)
        return d
    Part('body', body, (-80, -59.5, -33), (80, 58.5, 2), 'jg_body', 0.6, 5200, at)
    # The head over the lead, and its steps down towards the player.
    def head(x, y, z):
        h = both(rounded2(x, y - 55.0, 67.4, 10.2, 4.0) + 0.02 * np.abs(x) * 0, np.maximum(z - 4.6 + 0.35 * np.maximum(y - 54, 0) + 0.0016 * x ** 2, -13 - z), 0.9); s = steps(x, y); d = h
        for y0, zt in ((45.3, 3.5), (39.8, 2.5), (33.0, 1.5)): d = union(d, both(np.maximum(s, y0 - y), np.maximum(z - zt + 0.0012 * x ** 2, -3 - z), 0.45), 0.0)
        return d
    Part('head', head, (-35, 32, -14), (35, 61.5, 6), 'jg_smooth', 0.4, 900, at)
    put(atari.both_('#35373b'), (0, 54.7, 20), 20.5, how='raised', deep=0.35, gloss=0.4, name='maker', frame=at)
    def cross(x, y, z):
        u, v = x + 39.5, y - 33.1; r = length(u, v); disc = both(r - 12.6, np.maximum(z - 1.5 + 0.10 * np.maximum(r - 6, 0), -3.5 - z), 0.6); arm = np.minimum(np.maximum(np.abs(u) - 4.6, np.abs(v) - 11.6), np.maximum(np.abs(v) - 4.6, np.abs(u) - 11.6)); return union(disc, both(np.maximum(arm, r - 12.4), np.maximum(z - 3.3 - 0.008 * (r ** 2) + 0.02 * r * 0, -1 - z), 0.7), 0.3)
    Part('cross', cross, (-53, 19, -4), (-26, 47, 6), 'jg_black', 0.34, 900, at); knob('crossbed', (-39.5, 33.1, -3.9), 13.5, 0.6, 'jg_deep', light=40, at=at)
    for n, p in BT.items():
        cx, cy = sum(q[0] for q in p) / 4, sum(q[1] for q in p) / 4; xs = [q[0] for q in p]; ys = [q[1] for q in p]
        def key(x, y, z, p=p, cx=cx, cy=cy): o = poly(x, y, p, 3.0); r = length(x - cx, y - cy); return both(o + 0.25, np.maximum((z - 4.2 - np.minimum(0.42 * (o + 4.2), 0) * 0 + 0.55 * np.maximum(o + 3.6, 0)) * 0.9, -3 - z), 0.9)
        Part('button', lambda *q, k=key, cx=cx, cy=cy: cut(k(*q), length(q[0] - cx, q[1] - cy, q[2] - 16.2) - 12.5, 0.5), (min(xs) - 1, min(ys) - 1, -3.5), (max(xs) + 1, max(ys) + 1, 5), 'jg_red', 0.36, 380, at)
        put(words(n, 'helvb', '#eceeee'), {'A': (38.6, 49.4, 20), 'B': (27.9, 39.4, 20), 'C': (18.7, 28.0, 20)}[n], 2.5, turn=48, gloss=0.5, name='word', frame=at)
    for (cx, cy), t, w in zip(PP, ('PAUSE', 'OPTION'), (8.4, 9.8)):
        Part('pill', lambda x, y, z, cx=cx, cy=cy: both(pill(x, y, cx, cy, PQ, 10.6, 3.9), np.maximum(z - 2.3, -3 - z), 0.9), (cx - 6, cy - 6, -3.5), (cx + 6, cy + 6, 3), 'jg_key', 0.34, 170, at); put(words(t, 'helvb', '#eceeee'), (cx - 4.3, cy + 1.9, 20), w, turn=math.degrees(PQ), gloss=0.5, name='word', frame=at)
    L = math.degrees(math.atan(0.105))
    for i, cy in enumerate(KY):
        for j, cx in enumerate(KX):
            zt = -0.105 * (12.3 - cy); Part('numkey', lambda x, y, z, cx=cx, cy=cy, zt=zt: both(rounded2(x - cx, y - cy, 11.8, 4.1, 2.05), np.maximum(z - zt - 1.1, zt - 4 - z), 0.8), (cx - 7, cy - 3, zt - 5), (cx + 7, cy + 3, zt + 2), 'jg_key', 0.34, 120, at)
            put(words('123456789*0#'[i * 3 + j], 'helv', '#3b3d41'), (cx, cy + 5.2, 20), 2.1, how='raised', deep=0.3, lean=-L * 0, gloss=0.5, name='digit', frame=at)
    block('keybed', (0, -26, -9.6), (62, 52, 0.6), 'jg_deep', 0.2, at=at)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x, z + 8) - 4.3 + 0.07 * (y - 60), np.abs(y - 66) - 7), np.maximum(vents(x, y, z, 66.5, 2.9, 1.1, 1), np.maximum(3.0 - length(x, z + 8), 63 - y)), 0.25), (-6, 58, -14), (6, 74, -2), 'jg_wire', 0.36, 260, at)


def plug():
    """The wide ribbed fifteen-pin plug."""
    Part('metal', lambda x, y, z: np.maximum(sg.dee(x, z, 22.4, 7.8, 2.0), np.abs(y + 1) - 4), (-12, -6, -5), (12, 4, 5), 'k_steel', 0.4, 70)
    def grip(x, y, z):
        a = both(both(np.abs(x) - 15.5, np.abs(z) - 7.2 - 0.3 * np.cos(y * 0.2), 1.6), np.abs(y + 17) - 12.5, 1.0); return cut(a, np.maximum(vents(x, y, z, -12, 4.2, 1.5, 1), np.maximum(np.abs(y + 16.5) - 9.5, np.maximum(6.2 - np.abs(z), np.abs(x) - 10))), 0.4)
    Part('grip', grip, (-17, -31, -9), (17, -3, 9), 'jg_wire', 0.5, 420)
    def relief(x, y, z): k = (-29 - y); w = 12.5 - 0.42 * k; h = 6.0 - 0.17 * k; g = 1.5 * (np.abs(np.mod(y, 3.6) - 1.8) < 0.95); return both(both(np.abs(x) - w + g, np.abs(z) - h + g * 0.7, 1.2), np.abs(y + 38) - 10, 0.3)
    Part('relief', relief, (-14, -49, -8), (14, -27, 8), 'jg_wire', 0.42, 460)
