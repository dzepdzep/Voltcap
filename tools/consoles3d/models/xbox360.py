"""
Xbox 360 "Pro" (2005), standing up, with its 20 GB hard disk on top. 83 x 258 x 309 mm.
Measured on Xbox-360-Pro-wController, Xbox-360-Consoles-Infobox, Xbox-360-Wireless-Controller-White (Evan-Amos, public domain) and iFixit 72725 (face, feet, pierced ends, back).
Front at y = 0; the left end of the lying console is on top.
"""
from kit import *
import dualsense

SETS = {'xbox360': dict(console=('xbox360_console', -70, 55, 30), pad=('xbox360_pad', 88, -95, -14), cam=(-4, 27, 1.0))}
mat('x3_white', '#dfe2e1', 0.42, 0.04); mat('x3_face', '#e4e7e6', 0.38, 0.03); mat('x3_line', '#8f9493', 0.6); mat('x3_grey', '#4e5356', 0.5, 0.04); mat('x3_disk', '#868b8d', 0.34, 0.03, 0.2, 0.35); mat('x3_gloss', '#0b0c0e', 0.08, 0, 1.0)
mat('x3_chrome', '#cfd3d6', 0.16, 0, 0, 0.9); mat('x3_deep', '#08090a', 0.8); mat('x3_pad', '#eceeed', 0.34, 0.02); mat('x3_rubber', '#50575b', 0.46, 0.03); mat('x3_rubber_knurl', '#565d61', 0.5, 0.2); mat('x3_key', '#4c5357', 0.24, 0, 0.3)
mat('x3_a', '#5d9a12', 0.1, 0, 1.0); mat('x3_b', '#bf1411', 0.1, 0, 1.0); mat('x3_x', '#1f4cc0', 0.1, 0, 1.0); mat('x3_y', '#e59a05', 0.1, 0, 1.0); mat('x3_green', '#6fa51c', 0.3); mat('x3_lit', '#8fd13f', 0.4, glow=0.5)
H = 309.0


def waist(z): return 1 - np.square((z - H / 2) / (H / 2))


def console():
    def R_(z): return 41.5 - 4.3 * waist(z)
    def L_(z): return 41.5 - 6.4 * waist(z)
    def front(z): return 3.4 * waist(z)
    def side(x, y, z, r=7.0):                                                              # the waisted upright section
        m = (R_(z) - L_(z)) / 2; w = R_(z) + L_(z); return rounded2(x - m, y - 129, w, 258, r)
    def grid(u, v, p, r):
        k = np.round(v / (p * 0.866)); a = u + (k % 2) * p / 2; return length(a - np.round(a / p) * p, v - k * p * 0.866) - r
    def dots(x, y, z):
        a = None
        for zc in (37, H - 37): d = np.maximum(grid(y - 130, z - zc, 5.6, 1.45), np.maximum(np.abs(y - 138) - 100, np.abs(z - zc) - 11.5)); a = d if a is None else np.minimum(a, d)
        return a
    def shell(x, y, z):
        a = np.maximum(side(x, y, z), np.abs(z - H / 2) - H / 2); a = np.maximum(a, front(z) - y)
        a = np.maximum(a, 15 - y); a = cut(a, np.maximum(side(x, y, z) + 3.2, (H / 2 - 4.5) - np.abs(z - H / 2)), 0.5)
        a = cut(a, fine(np.maximum(dots(x, y, z), 36 - np.abs(x))), 0.25)
        return cut(a, np.maximum(rounded2(x + 1, z - H / 2, 62, 284, 5), 251.5 - y), 0.5)
    Part('shell', shell, (-43, 14, -1), (43, 260, H + 1), 'x3_white', 0.75, 3600)
    def face(x, y, z):
        d = side(x, y, z, 7.5); a = both(np.maximum(d, np.abs(z - H / 2) - H / 2), front(z) - y, 3.0); a = np.maximum(a, y - 14.6)
        a = cut(a, np.maximum(side(x, y, z) + 3.2, (H / 2 - 4.5) - np.abs(z - H / 2)), 0.5)
        f = y - front(z)
        a = cut(a, np.maximum(rounded2(x - 11.3, z - 219.5, 12.0, 161.5, 5.9), f - 7), 0.4)
        a = cut(a, np.maximum(rounded2(x + 20, z - 271, 9.4, 22.0, 4.6), f - 3), 0.3)
        for zc, h in ((231, 43.5), (180.5, 43)): a = cut(a, fine(np.maximum(np.abs(rounded2(x + 19.2, z - zc, 10.4, h, 5.1)) - 0.25, f - 0.6)), 0.1)
        a = cut(a, fine(np.maximum(np.abs(length(x + 18.9, z - 147.5) - 4.9) - 0.25, f - 0.6)), 0.1)
        a = cut(a, fine(np.maximum(np.abs(rounded2(x + 3.5, z - 24.8, 59, 15.5, 7.6)) - 0.3, f - 0.9)), 0.1)
        q = length(x + 1.9, z - 84); dish = ball(x, y, z, (-1.9, -60, 84), (64.5, 64.5, 64.5)); return cut(a, np.maximum(dish, q - 23.5), 0.6)
    Part('face', face, (-43, -1, -1), (43, 16, H + 1), 'x3_face', 0.45, 2600)
    # The tray with its black front, the eject key at its top.
    def tray(x, y, z): f = front(z); return np.maximum(rim(rounded2(x - 11.3, z - 211.5, 11.2, 144.5, 5.5), np.abs(y - f - 2) - 2.6, 0.5), z - 283.4)
    Part('tray', tray, (4, -2, 137), (19, 9, 286), 'x3_gloss', 0.35, 260)
    Part('eject', lambda x, y, z: np.maximum(rim(rounded2(x - 11.3, z - 290.0, 11.2, 20, 5.5), np.abs(y - front(z) - 2) - 3.0, 0.7), 284 - z), (4, -2.5, 282), (19, 9, 302), 'x3_gloss', 0.35, 120)
    Part('slotin', lambda x, y, z: np.maximum(rounded2(x - 11.3, z - 219.5, 12.6, 162, 6), np.abs(y - front(z) - 7.3) - 0.6), (3, 5, 136), (20, 13, 303), 'x3_deep', 0.6, 30)
    Part('ir', lambda x, y, z: rim(rounded2(x + 20, z - 271, 9.0, 21.6, 4.4), np.abs(y - front(z) - 1.6) - 1.2, 0.4), (-26, -1, 258), (-14, 5, 284), 'x3_gloss', 0.3, 70)
    Part('sync', lambda x, y, z: rim(length(x + 18.9, z - 147.5) - 4.4, np.abs(y - front(z) - 1) - 1.4, 0.5), (-25, 1, 142), (-13, 7, 153), 'x3_face', 0.3, 60)
    y0 = float(3.4 * (1 - ((84 - H / 2) / (H / 2)) ** 2))
    Part('ring', lambda x, y, z: ring(x, y, z, (-1.9, 3.1, 84), 14.6, 1.0, 1), (-20, y0 - 1, 66), (16, y0 + 6, 102), 'x3_grey', 0.3, 160)
    Part('power', lambda x, y, z: both(rod(x, y, z, (-1.9, 4.6, 84), 13.5, 5.0, 1, 0.8), ball(x, y, z, (-1.9, 43.2, 84), (41, 41, 41)), 0.5), (-17, y0 - 1, 69), (13, y0 + 6, 99), 'x3_face', 0.35, 130)
    put(power_sign('#6f7674'), (-1.9, -8, 84), 5.4, 'front', gloss=0.6, name='power')
    put(eject_sign('#c9ced1'), (11.3, -8, 291), 5.0, 'front', gloss=0.7, name='eject')
    wm = art('b_Xbox360', (0.24, 0, 1, 1), '#70777b')
    Badge(wm, (11.3, -8, 166), (0, 0, -1), (1, 0, 0), 42, 'print', gloss=0.85, name='wordmark')
    for zc, t in ((231, 'Memory Unit A'), (180.5, 'Memory Unit B')): Badge(words(t, 'helv', '#a7adac'), (-19.2, -8, zc), (0, 0, -1), (1, 0, 0), 20, 'print', gloss=0.5, name='print')
    Badge(art('b_Xbox360', (0.24, 0, 1, 1), '#b9bebd'), (60, 135, H / 2), (0, 1, 0), (0, 0, 1), 72, 'print', gloss=0.55, name='side')
    # The pierced grey ends.
    for s, z0 in ((1, H - 3.4), (-1, 3.4)):
        def end(x, y, z, z0=z0, s=s): a = np.maximum(side(x, y, z) + 3.5, np.abs(z - z0) - 2.0); return cut(a, fine(np.maximum(grid(x, y - 129, 4.6, 1.5), side(x, y, z) + 7)), 0.3)
        Part('end', end, (-42, -1, z0 - 3), (42, 259, z0 + 3), 'x3_grey', 0.6, 420)
    Part('dark', lambda x, y, z: np.maximum(side(x, y, z) + 3.0 + 3 * (np.abs(z - H / 2) < 140), np.abs(z - H / 2) - H / 2 + 6.0), (-42, 12, 5), (42, 255, H - 5), 'x3_deep', 2.5, 50)
    for x in (-20, 20):
        for y in (30, 228): block('foot', (x, y, 0.9), (16, 7, 2.2), 'k_rubber', 1.0)
    # The hard disk: a metal-grey hood with a sloping nose, a gloss black belt, a chrome latch.
    def hood(x, y, z):
        top = H + 27; d = rounded2(x, y - 160, 76, 196, 9); n = -(y - 62) * 0.80 + (z - H) * 0.60; a = both(rim(d, np.abs(z - H - 13) - 14, 2.0), n, 7.0)
        return cut(a, np.maximum(rounded2(x, y - 175, 20, 96, 9.8), top - 2.2 - z), 1.0)
    Part('hood', hood, (-40, 55, H - 2), (40, 260, H + 29), 'x3_disk', 0.6, 900)
    Part('apron', lambda x, y, z: both(rim(rounded2(x, y - 90, 74, 70, 8), np.abs(z - H - 2.4) - 2.6, 1.0), 56 + (z - H) * 0.6 - y, 1.5), (-39, 52, H - 2), (39, 128, H + 7), 'x3_disk', 0.5, 200)
    for s in (-1, 1):
        Part('belt', lambda x, y, z, s=s: np.maximum(box(x, y, z, (s * 38.1, 178, H + 11.5), (1.2, 146, 17), 0.3), -(y - 92) * 0.8 + (z - H - 4) * 0.6), (s * 38.1 - 2, 90, H + 1), (s * 38.1 + 2, 252, H + 22), 'x3_gloss', 0.5, 50)
        block('beltend', (s * 38.3, 247, H + 11.5), (1.6, 3.5, 17.4), 'x3_chrome', 0.3)
    Part('latch', lambda x, y, z: both(rim(rounded2(x, y - 175, 17.5, 92, 8.6), np.abs(z - H - 25.6) - 1.6, 0.6), ball(x, y, z, (0, 175, H - 120), (200, 400, 148.0)), 0.5), (-10, 127, H + 23), (10, 223, H + 29), 'x3_chrome', 0.4, 120)
    Part('button', lambda x, y, z: both(rod(x, y, z, (0, 64, H + 6), 7.5, 8, 2, 0.8), length(x, (y - 64) , z - H + 30) - 37, 0.5), (-9, 55, H), (9, 73, H + 10), 'x3_disk', 0.35, 90)
    # Behind.
    block('backdark', (-1, 252.0, H / 2), (61, 0.8, 283), 'x3_deep', 0.2, step=1.2, light=12)
    def back(x, y, z): a = box(x, y, z, (-1, 254.2, H / 2), (61.5, 1.6, 283.5), 4); return cut(a, fine(np.maximum(grid(x, z - H / 2, 4.6, 1.5), np.maximum(np.abs(x + 1) - 27, np.minimum(np.abs(z - 245) - 52, np.abs(z - 45) - 30)))), 0.3)
    Part('back', back, (-34, 252, 10), (33, 257, H - 10), 'x3_grey', 0.6, 300)
    socket('slot', 4, 172, 255.4, wide=16, tall=30, mat='k_black'); socket('usb', -16, 128, 255.4); socket('lan', 8, 128, 255.4); socket('av', -14, 172, 255.4); block('fan', (-1, 255.6, 98), (52, 1.0, 1.4), 'x3_deep', 0.3)
    block('label', (-1, 255.5, 151), (56, 0.5, 9), 'x3_line', 0.3)
    for z, t, w in ((151, 'XBOX 360   MODEL 100   MICROSOFT CORP.', 48),): put(words(t, 'helv', '#e6e8e8'), (-1, 262, z), w, 'back', gloss=0.5)


HALF = [(0, 45.0), (15, 46.6), (23, 50.2), (30, 53.0), (38, 54.0), (48, 51.6), (56.5, 45.5), (62.5, 34), (67.5, 19), (71.5, 4), (75.0, -12), (77.0, -30), (75.8, -45), (71.5, -54), (65, -57), (58.5, -52.5), (51, -43), (42, -32), (33, -24), (22, -19.5), (0, -18)]


def pad(at=None):
    c = [tuple(p) for p in curve(HALF[1:-1], 160, closed=False)]; o = Flat([HALF[0]] + c + [HALF[-1]] + [(-x, y) for x, y in c[::-1]], 0.25, soft=0.6)
    mir = lambda P: P + [(-x, y, z) for x, y, z in P if x]
    face = sheet(mir([(0, 45, -7), (0, 30, -1.0), (0, 8, 0), (0, -18, -6), (30, 50, -8), (30, 22, 0), (24, -16, -5), (48, 48, -9), (52, 24, -1.5), (62, 10, -6), (70, -12, -13), (62, -34, -13), (66, -54, -22), (76, -35, -22), (48, -34, -9)]), 0.02)
    back = sheet(mir([(0, 45, -23), (0, 20, -34), (0, -18, -28), (30, 50, -25), (30, 20, -35), (24, -18, -30), (54, 40, -28), (62, 0, -41), (76, -25, -36), (66, -52, -44), (48, -34, -37)]))
    body = Blown(o, face, back, lambda x, y: np.clip(9 + np.abs(x) * 0.14, 9, 19), 2.1)
    LS = (-42.5, 31.0); RS = (20.5, 6.5); CROSS = (-22.5, 7.0); GUIDE = (0, 30.5)
    KEYS = (('Y', 44.5, 41.0, 'x3_y'), ('X', 32.5, 30.0, 'x3_x'), ('B', 56.2, 30.0, 'x3_b'), ('A', 44.2, 18.8, 'x3_a'))
    top = {s: Flat([(s * x, y) for x, y in [(24.5, 64), (25.5, 51.0), (33, 50.0), (42, 49.0), (50, 45.8), (57.5, 40.5), (61, 38), (80, 46), (64, 64)]][::s], 0.2, 8, 0.25) for s in (-1, 1)}

    def hump(x, y):
        h = 0
        for (cx, cy), r in ((LS, 13.0), (RS, 13.4), (CROSS, 15.0)): h = h + 4.2 * np.exp(-np.square(np.maximum(length(x - cx, y - cy) - r, 0) / 4.4)) * (0.72 if (cx, cy) == CROSS else 1)
        return h
    def whole(x, y, z): return body(x, y, z - hump(x, y) * np.clip((z - body.middle(x, y)) / 8, 0, 1))
    def f0(cx, cy): return float((face(np.array([cx], F), np.array([cy], F)) + hump(np.array([cx], F), np.array([cy], F)))[0])
    def tops(x, y): return np.minimum(top[1](x, y), top[-1](x, y))
    SEAT = {c: seat(whole, cx, cy, lean=0.6) for c, cx, cy, _ in KEYS}; G = seat(whole, *GUIDE)
    TINY = [(-16.5, 29.5), (16.5, 29.5)]; zc, zr, zg = f0(*LS), f0(*RS), f0(*CROSS)
    def shell(x, y, z):
        a = whole(x, y, z); a = cut(a, np.maximum(tops(x, y) - 0.2, -21 - z), 0.4)
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 43, 54, -33), (27, 34, 26), 5.0), 1.0)
        a = cut(a, np.maximum(length(x - LS[0], y - LS[1]) - 11.2, zc - 17 - z), 1.4); a = cut(a, np.maximum(length(x - RS[0], y - RS[1]) - 11.2, zr - 17 - z), 1.4); a = cut(a, np.maximum(length(x - CROSS[0], y - CROSS[1]) - 13.4, zg - 5 - z), 0.7)
        for st in SEAT.values(): u, v, w = st(x, y, z); a = cut(a, np.maximum(length(u, v) - 5.9, np.abs(w) - 4.5), 0.35)
        u, v, w = G(x, y, z); a = cut(a, np.maximum(length(u, v) - 8.8, np.abs(w) - 3.5), 0.3)
        for cx, cy in TINY: a = cut(a, np.maximum(length((x - cx), (y - cy) * 1.1) - 4.0, face(x, y) - 2.5 - z), 0.3)
        m = body.middle(x, y) - 1.5; a = a + (0 if MODE['plain'] else 0.4) * np.exp(-np.square((z - m) / 0.45))
        return a
    Part('shell', shell, (-79, -59, -47), (79, 57, 8), 'x3_pad', 0.50, 7400, at)
    # The grey strip between the grips, under the seam.
    strip = Flat([tuple(p) for p in curve([(-70, -70), (-68.5, -54.5), (-62, -52.5), (-53, -41.5), (-43, -30), (-33, -21.5), (-22, -17.2), (0, -15.6), (22, -17.2), (33, -21.5), (43, -30), (53, -41.5), (62, -52.5), (68.5, -54.5), (70, -70)], 200, closed=False)], 0.25, 8, 0.3)
    Part('strip', lambda x, y, z: both(np.maximum(whole(x, y, z) - 0.8, strip(x, y) - 2.6), z - body.middle(x, y) + 2.2, 0.4), (-71, -59, -46), (71, -14, -10), 'x3_rubber', 0.5, 700, at)
    for s in (-1, 1):
        Part('bumper', lambda x, y, z, s=s: np.maximum(both(whole(x, y, z) + 0.05, top[s](x, y) + 0.25, 1.0), -19 - z), (min(s * 24, s * 64), 36, -20), (max(s * 24, s * 64), 57, 0), 'x3_pad', 0.42, 560, at)
        def trigger(x, y, z, s=s):
            t = np.clip((-20 - z) / 21, 0, 1); X = (x - s * 41.5) / 11.0; reach = 52.0 + 4.4 * np.sin(t * 2.7) - 6.5 * t * t - 2.4 * X * X - 3.0 * X ** 4
            return both(both(np.maximum(y - reach, 31 - y), np.abs(z + 30.5) - 10.2, 3.5), np.abs(x - s * 41.5) - 10.8 + 3.2 * t * t, 4.0)
        Part('trigger', trigger, (s * 42 - 14, 28, -43), (s * 42 + 14, 60, -18), 'x3_rubber', 0.45, 420, at)
    def cross(x, y, z):
        X = x - CROSS[0]; Y = y - CROSS[1]; q = length(X, Y); u = np.maximum(np.abs(X), np.abs(Y)); v = np.minimum(np.abs(X), np.abs(Y))
        arm = np.clip((v - 3.9 - 0.16 * np.maximum(u - 5, 0)) / 1.3, 0, 1); up = zg + 0.4 + 0.0105 * q * q - arm * (0.9 + 0.15 * q) * np.clip((u - 4.2) / 2, 0, 1)
        return both(np.maximum(z - up, zg - 5 - z), q - 12.5, 0.9)
    Part('cross', cross, (CROSS[0] - 14, CROSS[1] - 14, zg - 6), (CROSS[0] + 14, CROSS[1] + 14, zg + 4), 'x3_key', 0.32, 700, at)
    for c, cx, cy, m in KEYS:
        st = SEAT[c]; f = st.z
        Part('button', lambda x, y, z, st=st: (lambda u, v, w: both(rod(u, v, w, (0, 0, -0.6), 5.45, 7.2, 2, 0.8), length(u, v, w - (3.1 - 11)) - 11, 0.6))(*st(x, y, z)), (cx - 7.5, cy - 7.5, f - 6.5), (cx + 7.5, cy + 7.5, f + 6), m, 0.3, 260, at)
        Badge(words(c, 'helvb', {'A': '#b4dc62', 'B': '#f08a78', 'X': '#93b4f2', 'Y': '#fbe08a'}[c]), (cx, cy, 14), (1, 0, 0), (0, 1, 0), 5.0 if c != 'B' else 4.4, 'print', gloss=0.95, name='letter', frame=at)
    gz = G.z
    Part('well', lambda x, y, z: (lambda u, v, w: np.maximum(length(u, v) - 8.6, np.abs(w + 2.4) - 1.0))(*G(x, y, z)), (-10, 20, gz - 6), (10, 41, gz + 3), 'x3_gloss', 0.4, 50, at)
    Part('rings', lambda x, y, z: (lambda u, v, w: rim(np.abs(length(u, v) - 7.95) - 0.65, np.abs(w + 0.6) - 1.4, 0.3))(*G(x, y, z)), (-10, 20, gz - 4), (10, 41, gz + 3), 'x3_gloss', 0.25, 160, at)
    Part('guide', lambda x, y, z: (lambda u, v, w: both(rod(u, v, w, (0, 0, -0.5), 7.1, 5, 2, 0.4), length(u, v, w - (2.9 - 12.5)) - 12.5, 0.4))(*G(x, y, z)), (-9, 21, gz - 5), (9, 40, gz + 5), 'x3_green', 0.3, 300, at)
    Badge(art('p_XboxSeries', colour='#d9dcde'), (0, GUIDE[1], 14), (1, 0, 0), (0, 1, 0), 14.0, 'print', gloss=0.9, metal=0.75, name='emblem', frame=at)
    for s, (cx, cy) in zip((-1, 1), TINY):
        Part('small', lambda x, y, z, cx=cx, cy=cy: rim(length(x - cx, (y - cy) * 1.1) - 3.7, np.abs(z - face(x, y) + 0.5) - 1.5, 0.5), (cx - 5, cy - 5, -7), (cx + 5, cy + 5, 3), 'x3_pad', 0.27, 120, at)
        tri = lambda X, Y, s=s: np.abs(np.maximum(-s * X - 1.0, np.abs(Y) * 0.84 + s * X * 0.5 - 0.85)) - 0.14
        put(drawn(tri, 3.4, 3.4, '#8d9493'), (cx, cy, 8), 3.4, gloss=0.5, name='sign', frame=at)
        put(words('BACK' if s < 0 else 'START', 'helv', '#a3aaa9'), (cx + s * 2, cy + 6.3, 8), 6.5 if s < 0 else 7.5, turn=-s * 22, gloss=0.4, name='word', frame=at)
    for p, zz in ((LS, zc), (RS, zr)): dualsense.sticks(at, (p[0],), p[1], 'x3_rubber', 'x3_key', 9.2, zz - 2.2)
    block('plug', (0, -17.6, -23), (13, 3, 2.6), 'x3_deep', 1.2, at=at)
    Part('battery', lambda x, y, z: box(x, y, z, (0, 14, -35), (42, 52, 9), 6), (-23, -14, -41), (23, 42, -28), 'x3_pad', 0.7, 160, at)
