"""
Nintendo 64 NUS-001 (1996) and its three-pronged controller NUS-005. 260 x 190 x 73 mm; controller 160 x 157 mm.
Measured on Nintendo-64-Console-FL / FR / BL / BR, -wController-L and -Controller-Gray-Flat (Evan-Amos, public domain). The controller's outline is read off the flat photo every 5 mm. Heights are fitted, +-3 mm.
"""
from kit import *
import nin

SETS = {'n64': dict(console=('n64_console', -38, 62, 16), pad=('n64_pad', 78, -108, -16), cam=(-2, 33, 1.0), plug='n64_plug', port=(-65.3, 3.0, 32), out=((-3, 73, -14), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(-112, -85), (-95, -165), (20, -45)])}
mat('n6_body', '#434347', 0.46, 0.06); mat('n6_foot', '#1d1d1f', 0.6, 0.05); mat('n6_key', '#3a3a3e', 0.4, 0.04); mat('n6_flap', '#b9b9ba', 0.48, 0.04); mat('n6_port', '#bcbcbd', 0.42, 0.03); mat('n6_deep', '#0a0a0b', 0.85); mat('n6_plate', '#070708', 0.06, 0, 0.9); mat('n6_led', '#b3231c', 0.25, glow=0.55)
mat('n6_pad', '#a9a9ab', 0.44, 0.05); mat('n6_dark', '#38383b', 0.42, 0.03); mat('n6_stick', '#c6c6c4', 0.42, 0.03); mat('n6_start', '#b93a22', 0.2, 0, 0.5); mat('n6_b', '#2c8a4a', 0.18, 0, 0.5); mat('n6_a', '#3437a6', 0.18, 0, 0.5); mat('n6_c', '#e5bf22', 0.2, 0, 0.5)


def console():
    Y = np.array([0, 10, 20, 40, 75, 100, 120, 150, 190, 200], F); top0 = np.array([64, 66, 67.3, 68.2, 69.8, 71, 70.4, 67.6, 63, 62], F)
    def T(x, y):
        y = np.asarray(y, F); ax = np.abs(x); h = np.interp(y.ravel(), Y, top0).reshape(y.shape); side = np.interp(y.ravel(), [0, 60, 190], [54.5, 57, 58]).reshape(y.shape); a = np.interp(y.ravel(), [0, 50, 110, 190], [12, 16, 56, 72]).reshape(y.shape); b = np.interp(y.ravel(), [0, 50, 110, 190], [66, 74, 78, 82]).reshape(y.shape)
        t = np.clip((ax - a) / (b - a), 0, 1); t = t * t * (3 - 2 * t); return (h + (side - h) * t).astype(F)
    def plan(x, y):
        m = rounded2(x, y - 98.5, 228, 183, 23); leg = length(np.abs(x) - 102.5, y - 28) - 27.5; k = 20.0; h = np.clip(0.5 + 0.5 * (leg - m) / k, 0, 1) * (y > 28); return np.where(y > 28, leg * (1 - h) + m * h - k * h * (1 - h), np.minimum(m, leg))
    def arch(x): return 99 + 15 * np.square(x / 62)
    SL = [(-64, 38), (64, 38)]
    def body(x, y, z):
        t = T(x, y); deck = both(rounded2(x, y - 98, 226, 184, 25), np.maximum((z - t) * 0.96, 30 - z), 5.0)
        low = both(plan(x, y), np.abs(z - 25.5) - 20.5, 4.0); leg = both(length(np.abs(x) - 102.5, y - 28) - 27.4, np.abs(z - 26) - 21, 5.5); wing = both(plan(x, y), np.maximum(z - 47 - np.clip((y - 40) * 0.14, 0, 9), 10 - z), 5.0)
        a = union(union(low, wing, 1.0), leg, 1.5); a = union(a, deck, 3.0); a = cut(a, np.maximum(np.maximum(z - 10, np.abs(x) - 74), y - 28), 2.0)
        a = cut(a, np.maximum(np.abs(z - 28) - 0.35, -(plan(x, y) + 0.7)), 0.15)
        d = np.maximum(np.maximum(arch(x) - y, y - 133), np.maximum(t - 2.6 - z, np.abs(x) - 62)); a = cut(a, d, 0.5)
        sl = np.maximum(vents(x + (y - 110) * 0.16, y, z, 0, 5.9, 2.7, 0), np.maximum(np.maximum(arch(x) + 1.6 - y, y - 120.5), np.maximum(t - 9 - z, np.abs(x) - 53))); a = cut(a, sl, 0.25)
        a = cut(a, rounded2(x, y - 142, 127 - 1.1 * (t - z), 23 - 1.1 * (t - z), 2) + np.maximum(t - 8 - z, 0) * 9, 0.7)
        lid = rounded2(x, y - 39, 60, 36 - 0.0 * x, 5); a = cut(a, np.maximum(np.abs(lid) - 0.35, t - 0.9 - z), 0.12); a = cut(a, np.maximum(rounded2(x, y - 53.5, 11, 3.4, 1.4), t - 2.4 - z), 0.3)
        for cx in (-9, -3, 3, 9): a = cut(a, ball(x, y, z, (cx, 47.5, 69.3), (1.0, 1.0, 1.0)), 0.1)
        for cx, cy in SL: e = length(np.maximum(np.abs(x - cx) - 0, 0), np.maximum(np.abs(y - cy - 2) - 9.5, 0)) - 11.4; a = cut(a, np.maximum(e + 1.0 * np.maximum(z - t, 0), t - 2.8 - z), 1.6)
        for cx in (-65.3, -36.2, 36.2, 65.3): a = cut(a, np.maximum(length(x - cx, z - 32) - 11.5, y - 14), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(z - 49.5) - 13.4, np.abs(x - 0.0) - 25.3 + (62 - z) * 0.17), y - 8.0), 0.4)
        a = cut(a, np.maximum(length(x / 1.9, z - 20) - 3.2, y - 9), 0.3)
        v = np.maximum(vents(y, x, z, 137, 5.0, 2.6, 0), np.maximum(np.maximum(np.abs(y - 137) - 39, np.abs(z - 15.5) - 8.0), 109 - np.abs(x))); a = cut(a, v, 0.25)
        a = cut(a, box(x, y, z, (-22, 165, 25), (124, 70, 42), 1.5), 0.5); return cut(a, box(x, y, z, (68.5, 178, 22), (37, 30, 34), 1.5), 0.5)
    Part('body', body, (-131, -1, 4), (131, 191, 73), 'n6_body', 0.68, 5200)
    def foot(x, y, z): d = length(np.abs(x) - 102.5, y - 28) - 26.6; a = rim(d, np.abs(z - 2.8) - 2.8, 0.8); return a
    for s in (-1, 1): Part('foot', foot, (s * 102.5 - 28, 0, -1), (s * 102.5 + 28, 56, 7), 'n6_foot', 0.6, 120)
    for x in (-88, 88): knob('pad', (x, 172, 2.6), 8, 5.4, 'n6_foot', light=60)
    block('inside', (0, 112, 54), (112, 22, 20), 'n6_deep', 0.5, step=0.8, light=12); block('bay', (-22, 132.5, 25), (123, 1.2, 41), 'n6_deep', 0.3, light=12); block('avbay', (68.5, 164.5, 22), (36, 1.2, 33), 'n6_deep', 0.3, light=12); socket('av', 68.5, 24, 165.6, wide=22, tall=7)
    for s, x in ((-1, -22), (-1, 5), (-1, -52)): block('rib', (x, 160, 10), (1.6, 54, 5), 'n6_key', 0.4, light=12)
    def flap(x, y, z): a = np.maximum(rounded2(x, y - 142, 119, 17, 1), np.abs(z - T(x, y) + 5.2 + 0.10 * (y - 142)) - 0.9); return cut(a, np.maximum(np.minimum(np.abs(y - 142) - 0.3, np.abs(np.abs(x) - 42) - 0.3), T(x, y) - 5.0 - 0.1 * (y - 142) - z), 0.1)
    Part('flap', flap, (-61, 132, 60), (61, 152, 68), 'n6_flap', 0.5, 160)
    for i, (cx, cy) in enumerate(SL):
        zc = float(T(np.array([cx], F), np.array([cy], F))[0])
        def key(x, y, z, cx=cx, cy=cy, i=i):
            e = length(x - cx, np.maximum(np.abs(y - cy + 0.5) - 5.0, 0)) - 9.4; t = T(x, y); a = both(e, np.maximum(z - t - 0.3, zc - 7 - z), 1.0)
            if i == 0: h = ball(x, y, z, (cx, cy - 20, zc + 31), (32, 32, 32)); a = cut(a, np.maximum(h, cy + 1.5 - y) * 0 + ball(x, y, z, (cx, cy - 2, zc + 9.0), (8.8, 7.5, 10)), 0.5); a = union(a, np.maximum(e, np.maximum(np.abs(y - cy - 6) - 2.2, np.abs(z - zc - 0.6) - 2.0)), 1.0)
            else: a = cut(a, ball(x, y, z, (cx, cy, zc + 60), (59.6, 59.6, 60.2)), 0.5)
            return a
        Part('key', key, (cx - 11, cy - 16, zc - 8), (cx + 11, cy + 16, zc + 5), 'n6_key', 0.38, 420)
    DOTS = {-65.3: 1, -36.2: 2, 36.2: 3, 65.3: 4}
    for cx, n in DOTS.items():
        def ringp(x, y, z, cx=cx, n=n):
            X = x - cx; Z = z - 32; a = rim(length(X, Z) - 11.2, np.abs(y - 8) - 5.2, 1.0); D = np.maximum(length(X, Z + 0.0) - 7.7, -Z - 4.2); a = cut(a, np.maximum(D, y - 12), 0.4)
            for i in range(n): a = cut(a, np.maximum(length(X - (i - (n - 1) / 2) * 1.9, Z + 7.6) - 0.45, y - 3.5), 0.1)
            return a
        Part('port', ringp, (cx - 12, 2, 20), (cx + 12, 14, 44), 'n6_port', 0.36, 420)
        def core(x, y, z, cx=cx):
            X = x - cx; Z = z - 32; a = np.maximum(np.maximum(length(X, Z) - 6.5, -Z - 3.0), np.maximum(5.2 - y, y - 12.5)); q = None
            for px in (-3.7, 0, 3.7): e = np.maximum(length(X - px, Z + 0.1) - 1.55, y - 10); q = e if q is None else np.minimum(q, e)
            return cut(a, q, 0.1)
        block('portbed', (cx, 12.6, 32), (17, 0.8, 17), 'n6_deep', 0.2); Part('portcore', core, (cx - 8, 4, 27), (cx + 8, 14, 40), 'n6_port', 0.3, 260)
    def plate(x, y, z): w = 24.9 - (62 - z) * 0.17; return both(np.maximum(both(np.abs(x) - w, np.maximum(z - 61.6 + 0.0035 * x * x, 36 - z), 6.0), 0.5 - y * 0 - 99), np.abs(y - 6.2 + 0.0016 * x * x) - 1.6, 0.5)
    Part('plate', plate, (-27, 3, 35), (27, 9, 64), 'n6_plate', 0.38, 260)
    Part('led', lambda x, y, z: both(length(x / 1.9, z - 20) - 3.0, np.abs(y - 8.4) - 1.5, 0.5), (-7, 6, 15), (7, 11, 25), 'n6_led', 0.35, 90)
    w = art('b_N64', (0.255, 0.26, 1.0, 0.76), colour='#c6c7c9').copy(); h, ww = w.shape[:2]; w[int(h * 0.74):, int(ww * 0.84):, 3] = 0
    put(w, (0.5, -20, 55.6), 35, 'front', gloss=0.85, name='name'); put(art('p_N64'), (0, -20, 44.3), 14, 'front', gloss=0.85, name='emblem')
    put(nin.nintendo_oval('#55555a'), (0, 169, 90), 40, gloss=0.5, name='maker'); put(words('MEMORY EXPANSION', 'helvi', '#57575c', 0.8), (0, 27.5, 90), 27, gloss=0.5, name='word')
    put(words('POWER', 'helvi', '#5a5a5f', 0.9), (-64, 31, 90), 12, gloss=0.5, name='word'); put(words('RESET', 'helvi', '#5a5a5f', 0.9), (64, 37.5, 90), 12, gloss=0.5, name='word')
    put(words('ON', 'helvb', '#5d5d62', 1.1), (-82, 46, 90), 4, gloss=0.5, name='word'); put(words('OFF', 'helvb', '#5d5d62', 1.1), (-82, 40, 90), 5, gloss=0.5, name='word'); put(words('MULTI OUT', 'helvb', '#5d5d62', 1.1), (68.5, 205, 47), 16, 'back', gloss=0.5, name='word')


DECK = [(0, 75.3), (15, 74.3), (25.5, 72.0), (28.5, 70.0), (31.5, 63.2), (40, 62.0), (52, 60.0), (59.5, 57), (65, 53.2), (69.4, 48.2), (72.6, 43.2), (74.7, 38.2), (75.8, 33.2), (76.0, 27), (75.4, 20), (72.8, 12.5), (67, 6.5), (59, 2.8), (50, 1.0), (42, 0.0), (35, -1.4), (29.5, -4.6), (25.6, -10)]
PRONG = [(0, -81.8), (3.6, -80.4), (6.5, -76.8), (9.6, -71.8), (11.7, -66.8), (13.3, -61.8), (15.9, -51.8), (18.0, -41.8), (19.9, -31.8), (21.6, -21.8), (23.2, -11.8), (24.0, -4)]


def pad(at=None):
    half = [tuple(p) for p in curve(DECK[1:], 150, closed=False)] + [tuple(p) for p in curve(PRONG[::-1][1:-1], 80, closed=False)]; o = Flat([DECK[0]] + half + [PRONG[0]] + [(-x, y) for x, y in half[::-1]], 0.25, soft=0.8)
    gy = np.linspace(-50, 50, 400); gi = lambda Y, V: np.interp(gy, Y, V)
    from numpy import convolve
    sm = lambda v: convolve(np.pad(v, 12, mode='edge'), np.ones(25) / 25, mode='valid')
    GX = sm(gi([-47, -32, -22, -7, 3, 13, 25, 50], [65.6, 65.7, 65.2, 63.9, 63.2, 62.5, 61.5, 60])); GZ = sm(gi([-47, -32, -22, -7, 3, 13, 25, 50], [-33, -28.5, -25.5, -21, -18, -15.5, -13, -11]))
    w0 = lambda Y: gi([-40, -32, -22, -7, 3, 13, 25, 50], [9.0, 11.0, 13.5, 16.1, 16.5, 16.0, 14.6, 10]) ; tip = np.sqrt(np.clip(1 - np.square(np.clip((-34 - gy) / 13.0, 0, 1)), 1e-4, 1)); GW = sm(w0(0)) * tip; GD = sm(gi([-40, -22, -7, 13, 50], [8.6, 11.0, 12.5, 12, 7])) * tip
    def grips(x, y, z):
        q = np.asarray(y, F); s = q.shape; f = lambda V: np.interp(q.ravel(), gy, V).reshape(s).astype(F); X = (np.abs(x) - f(GX)) / f(GW); Z = (z - f(GZ)) / f(GD); return np.maximum((np.sqrt(X * X + Z * Z) - 1) * np.minimum(f(GW), f(GD)) * 0.9, np.maximum(y - 32, -47.1 - y))
    def top(x, y):
        """The face: level across the deck, sloping up to the head and down the middle prong."""
        q = np.asarray(y, F); h = np.interp(q.ravel(), [-82, -60, -35, -15, 5, 30, 50, 78], [-17, -10.5, -4.5, -1.2, 0, 0, 1.5, 3.5]).reshape(q.shape); wide = np.square(np.maximum(np.abs(x) - 24, 0) / 52) * 5.5 * np.clip((y + 6) / 10, 0, 1); dome = np.square(x / np.maximum(np.interp(q.ravel(), [-82, -60, -20, -4, 2], [7, 15, 24, 60, 200]).reshape(q.shape), 1)) * 1.8
        head = np.clip((y - 28) / 20, 0, 1); head = head * head * (3 - 2 * head) * 5.0 * np.clip((30.0 + (75 - y) * -0.05 - np.abs(x) - np.clip((y - 62) * 0.2, 0, 2)) / 4.5, 0, 1); return (h - wide - np.minimum(dome, 9) + head).astype(F)
    def low(y): q = np.asarray(y, F); return np.interp(q.ravel(), [-82, -60, -20, 5, 40, 78], [-34, -36, -33, -24, -21, -20]).reshape(q.shape).astype(F)
    def seat_of(cx, cy): return float(top(np.array([cx], F), np.array([cy], F))[0])
    CROSS = (-49.1, 28.0); STICK = (0.7, -8.2); ROUND = (('S', 0.7, 23.4, 5.75, 'n6_start'), ('B', 31, 24.7, 6.1, 'n6_b'), ('A', 42.3, 13.2, 6.1, 'n6_a'), ('u', 54.2, 42.6, 4.55, 'n6_c'), ('l', 44.7, 33.9, 4.55, 'n6_c'), ('r', 63.8, 33.5, 4.55, 'n6_c'), ('d', 54.3, 25.0, 4.55, 'n6_c'))
    zg = seat_of(*CROSS); zs = seat_of(*STICK)
    def body(x, y, z):
        t = top(x, y); d = o(x, y); b = low(y); mid = (t + b) / 2; k = np.clip(4.2 + np.maximum(-y - 10, 0) * 0.13, 4.2, 8.5); u = np.maximum((z - t) * 0.95, b - z); a = length(np.maximum(d + k, 0), np.maximum(u + k, 0)) + np.minimum(np.maximum(d, u) + k, 0) - k; a = cut(a, np.maximum(np.abs(z + 15.5 + np.maximum(-y - 8, 0) * 0.13) - 0.25, -(np.minimum(d, 99) + 0.5)), 0.1)
        g = grips(x, y, z); q = np.asarray(y, F); zz = np.interp(q.ravel(), gy, GZ).reshape(q.shape); g = cut(g, np.maximum(np.abs(z - zz + 1.0) - 0.22, -(g + 0.5)), 0.1); a = union(a, g, 1.4)
        a = cut(a, np.maximum(ball(x, y, z, (CROSS[0], CROSS[1], zg + 80), (81.4, 81.4, 81.4)), length(x - CROSS[0], y - CROSS[1]) - 17.2), 0.5); cr = np.minimum(np.maximum(np.abs(x - CROSS[0]) - 13.9, np.abs(y - CROSS[1]) - 5.4), np.maximum(np.abs(x - CROSS[0]) - 5.4, np.abs(y - CROSS[1]) - 13.9)); a = cut(a, np.maximum(cr, zg - 6 - z), 0.5)
        a = cut(a, np.maximum(length(x - STICK[0], y - STICK[1]) - 17.0, zs - 9 - z), 0.4)
        for c, cx, cy, r, _ in ROUND: a = cut(a, np.maximum(length(x - cx, y - cy) - r - 0.45, t - 6 - z), 0.35)
        a = cut(a, np.maximum(length(x - 0.7, y - 23.4) - 8.0, t - 0.8 - z), 0.5)
        r = np.maximum(np.abs(length(x - 54.3, y - 33.8) - 10.6) - 0.35, t - 0.55 - z); a = cut(a, r, 0.1); bx = np.maximum(np.maximum(np.abs((x - 36.6) * 0.713 - (y - 19) * 0.701) - 99, np.abs((x - 36.6) * 0.713 + (y - 19) * 0.701) - 0.6), np.maximum(length(x - 36.6, y - 19) - 4, t - 0.6 - z)); a = cut(a, bx, 0.1)
        a = cut(a, np.maximum(np.abs(np.abs(x) - 51) - 18, np.maximum(47 - y, np.abs(z + 11.5) - 5.2)), 0.4)
        return cut(a, box(x, y, z, (0, 52, -24), (46, 34, 18), 2), 0.5)
    Part('body', body, (-81.5, -83, -44), (81.5, 77, 10), 'n6_pad', 0.55, 6800, at)
    for s in (-1, 1):
        def shoulder(x, y, z, s=s): X = np.abs(x); edge = 64.3 - 0.0022 * np.square(np.maximum(X - 33, 0)) - 0.00018 * np.maximum(X - 45, 0) ** 3; return both(both(y - edge, np.abs(z + 11.5) - 4.8, 2.0), np.maximum(np.abs(X - 49) - 15.5, 44 - y), 0.8)
        Part('shoulder', shoulder, (s * 49 - 17, 42, -18), (s * 49 + 17, 66, -5), 'n6_dark', 0.42, 300, at)
    nin.cross(*CROSS, 13.3, 9.6, zg + 2.6, zg - 6, at, 'n6_dark')
    for c, cx, cy, r, m in ROUND: z0 = seat_of(cx, cy); knob('button', (cx, cy, z0 + 0.2), r, 7.0, m, e=1.0, light=240, at=at, dish=-0.9)
    def house(x, y, z):
        X = x - STICK[0]; Y = y - STICK[1]; r = length(X, Y); a = both(r - 16.6, np.maximum(z - zs - 1.9 + 0.012 * r * r, zs - 8 - z), 0.6); oc = np.maximum(np.maximum(np.abs(X), np.abs(Y)), (np.abs(X) + np.abs(Y)) * 0.7071); return cut(a, oc - 9.0 - (z - zs) * 0.25, 0.25)
    Part('stickring', house, (STICK[0] - 18, STICK[1] - 18, zs - 9), (STICK[0] + 18, STICK[1] + 18, zs + 4), 'n6_dark', 0.4, 420, at); Part('bowl', lambda x, y, z: np.maximum(length(x - STICK[0], y - STICK[1]) - 12, np.abs(z - zs + 7) - 0.8), (STICK[0] - 13, STICK[1] - 13, zs - 9), (STICK[0] + 13, STICK[1] + 13, zs - 5), 'n6_deep', 0.5, 60, at)
    def stick(x, y, z):
        X = x - STICK[0]; Y = y - STICK[1]; r = length(X, Y); Z = z - zs; stem = np.maximum(r - 3.2 - 0.25 * np.maximum(3 - Z, 0), np.maximum(-7 - Z, Z - 10)); w = 0 if MODE['plain'] else 0.32 * np.cos(r * 2 * math.pi / 1.75); cap = both(r - 7.5, np.maximum(Z - 13.2 + 0.010 * r * r * 0 - w, 8.6 - Z + 0.02 * r * r), 1.0); return cut(union(stem, cap, 1.0), np.maximum(r - 0.8, 12.4 - Z), 0.1)
    Part('stick', stick, (STICK[0] - 9, STICK[1] - 9, zs - 8), (STICK[0] + 9, STICK[1] + 9, zs + 15), 'n6_stick', 0.28, 520, at)
    Part('zkey', lambda x, y, z: both(np.abs(x) - 9.5, np.maximum(np.maximum(-42 - (z + 0.35 * (y + 8)), z + 28), np.abs(y + 8) - 15), 2.5), (-11, -24, -49), (11, 8, -26), 'n6_dark', 0.5, 240, at)
    put(nin.nintendo_oval('#8d8d90'), (0.7, 57.4, 30), 35, gloss=0.5, name='maker', frame=at)
    tri = drawn(lambda X, Y_: np.maximum(-Y_ - 1.5, np.abs(X) * 0.87 + Y_ * 0.5 - 0.9), 4, 4, '#b08f10')
    for c, cx, cy, r, m in ROUND:
        if c in 'ulrd': put(outlined_tri('#a88810'), (cx, cy, 30), 4.6, turn=dict(u=0, l=90, d=180, r=-90)[c], gloss=0.7, name='mark', frame=at)
    put(words('START', 'helvi', '#7d2110', 0.62), (0.7, 23.4, 30), 9.4, gloss=0.7, name='mark', frame=at); put(nin_letter('A', '#22257a'), (41.0, 13.2, 30), 3.2, gloss=0.7, name='mark', frame=at); put(nin_letter('B', '#1a6232'), (30.0, 24.7, 30), 2.8, gloss=0.7, name='mark', frame=at); put(words('C', 'helvb', '#8a8a8d', 0.75), (54.3, 33.8, 30), 3.0, gloss=0.5, name='mark', frame=at)
    for i, (dx, dy) in enumerate(((0, 8.6), (-8.6, 0), (0, -8.6), (8.6, 0))): put(outlined_tri('#77777b'), (CROSS[0] + dx, CROSS[1] + dy, 30), 4.6, turn=i * 90, gloss=0.6, name='mark', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(x + 3, z + 14) - 3.0, np.abs(y - 75) - 3), (-7, 71, -18), (1, 79, -10), 'nn_wire', 0.4, 80, at)


def nin_letter(t, c): return words(t, 'helvi', c, 0.68)
def outlined_tri(c): return drawn(lambda X, Y: np.abs(np.maximum(-Y - 1.5, np.abs(X) * 0.87 + Y * 0.5 - 0.9)) - 0.16, 5, 5, c)


def plug():
    """The grey plug: wide head with its D shape, two finger hollows, then the boot."""
    def grip(x, y, z):
        q = np.asarray(y, F); w = np.interp(q.ravel(), [-46, -38, -30, -14, -8, 2], [6.5, 9.5, 10.0, 9.5, 9.8, 9.8]).reshape(q.shape); a = both(both(np.abs(x) - w, np.abs(z) - w * 0.72, 4.0), np.abs(y + 21.5) - 22, 1.6); a = cut(a, np.maximum(np.abs(y + 9) - 0.4, -(both(np.abs(x) - w, np.abs(z) - w * 0.72, 4.0) + 0.6)), 0.2)
        return cut(a, np.maximum(rounded2(x, y + 27, 9, 14, 4), 6.6 - z), 0.4)
    Part('grip', grip, (-12, -45, -9), (12, 2, 9), 'n6_port', 0.42, 520); Part('boot', lambda x, y, z: np.maximum(length(x, z) - 3.6 + 0.06 * np.maximum(-y - 44, 0), np.abs(y + 48) - 7), (-5, -56, -5), (5, -40, 5), 'n6_port', 0.38, 120)
