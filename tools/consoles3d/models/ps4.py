"""
PlayStation 4 (CUH-1000, 2013) with the DualShock 4. Console 275 x 305 x 53 mm: two leaning slabs over a dark gap, the left two fifths of the upper one polished. Measured on iFixit 19493 (front,
back, sockets) and PS4-Console-wDS4 (Evan-Amos, public domain). Pad 162 x 52 x 98 mm, measured on DualShock_4 and Sony-PlayStation-4-PS4-wDualShock-4 (Evan-Amos, public domain).
"""
from dualsense import rounded_poly, pill
from kit import *

SETS = {'ps4': dict(console=('ps4_console', -25, 75, 20), pad=('ps4_pad', 80, -160, -16), cam=(-6, 30, 1.0))}
mat('p4_matt', '#222326', 0.50, 0.07); mat('p4_gloss', '#08090b', 0.06, 0, 1.0); mat('p4_core', '#060607', 0.6); mat('p4_light', '#2f63ff', 0.3, glow=2.6)
LEAN = 0.32; CUT = -28.4


def console():
    def run(y, z): return (np.abs(y - LEAN * (z - 26.5)) - 144.0) * 0.952
    def slab(x, y, z, x0, x1, z0, z1, r=0.5): return rim(np.maximum(np.maximum(x0 - x, x - x1), run(y, z)), np.abs(z - (z0 + z1) / 2) - (z1 - z0) / 2, r)
    def holes(x, y, z, cols, w, zs, h):
        d = np.full_like(x, 99)
        for c in cols: d = np.minimum(d, np.abs(x - c) - w / 2)
        return np.maximum(np.maximum(d, np.abs(z - zs) - h / 2), 139.0 - (y - LEAN * (z - 26.5)))
    upcols = [-131, -117.5, -104, -90.5, -77, -63.5, -50, -36.5]; lowcols = upcols + [-19, -7, 5, 17, 29, 41, 53, 65]
    def upper(x, y, z): a = slab(x, y, z, CUT + 0.5, 137.5, 30.5, 53); a = cut(a, fine(holes(x, y, z, [108, 128], 11, 41.5, 13)), 0.3); return cut(a, np.maximum(np.maximum(np.abs(x - 33) - 51, np.abs(z - 41) - 8.5), 141.0 - (y - LEAN * (z - 26.5))), 0.3)
    Part('upper', upper, (-31, -153, 29), (139, 155, 55), 'p4_matt', 0.62, 700)
    Part('glossy', lambda x, y, z: cut(slab(x, y, z, -137.5, CUT - 0.5, 30.5, 53), fine(holes(x, y, z, upcols, 11.4, 41.5, 13)), 0.3), (-139, -153, 29), (-27, 155, 55), 'p4_gloss', 0.62, 500)
    def lower(x, y, z):
        a = slab(x, y, z, -137.5, 137.5, 1.2, 22.5); a = cut(a, np.maximum(np.abs(x - CUT) - 0.5, -(np.maximum(run(y, z), -99) + 2.0)), 0.1)
        return cut(cut(a, fine(holes(x, y, z, lowcols, 10.4, 11.5, 12)), 0.3), holes(x, y, z, [88], 21, 11.5, 13), 0.3)
    Part('lower', lower, (-139, -157, 0), (139, 149, 24), 'p4_matt', 0.62, 1200)
    Part('gap', lambda x, y, z: rim(np.maximum(np.abs(x) - 131.5, run(y, z) + 6.0), np.abs(z - 26.5) - 6, 0.3), (-134, -148, 19), (134, 148, 34), 'p4_core', 0.7, 60)
    Part('inner', lambda x, y, z: rim(np.maximum(np.abs(x) - 134, run(y, z) + 9.0), np.abs(z - 26.5) - 23, 0.3), (-136, -148, 2), (136, 148, 51), 'k_deep', 0.8, 40)
    # A comb of fine ribs all round inside the gap.
    Part('comb', lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(np.abs(x) - 131.5) - 1.0, -vents(x, y, z, 0, 5.0, 1.6, 1) * 0.9), np.abs(z - 26.5) - 3.6), run(y, z) + 12), (-134, -140, 21), (134, 140, 32), 'p4_matt', 0.6, 30) if not MODE['plain'] else None
    Part('light', lambda x, y, z: np.maximum(np.maximum(np.abs(x - CUT) - 0.46, np.abs(y + 84) - 50), np.abs(z - 51.5) - 1.0), (CUT - 1, -136, 50), (CUT + 1, -32, 53), 'p4_light', 0.22, 40)
    f = lambda z: LEAN * (z - 26.5) - 144.0 / 0.952 * 0.952
    block('slotlip', (-77, f(26.5) + 5.4, 26.7), (92, 3.0, 5.6), 'p4_gloss', 0.5); block('slot', (-77, f(26.5) + 3.9, 26.7), (88, 0.6, 1.9), 'k_deep', 0.1)
    for x in (26, 49): socket('usb:black', x, 26.4, f(26.5) + 5.8, -1)
    b = 144.0 + LEAN * 15 - 3.0
    block('plate', (33, b + 0.4, 41), (100, 3, 16), 'p4_core', 0.4)
    block('optical', (68, b + 2.0, 41), (9, 2, 9), 'k_black', 0.5); socket('hdmi:black', 48, 41, b + 2.0); socket('lan', 24, 41, b + 2.0); socket('slot', 2, 41, b + 2.0, wide=13, tall=6)
    block('mains0', (88, 139.5 + LEAN * -15, 11.5), (20, 4, 12.4), 'p4_core', 0.3); socket('mains', 88, 11.5, 141.6 - LEAN * 15)
    for x in (-112, 112):
        for y in (-110, 100): knob('foot', (x, y - 8, 0.9), 7, 1.8, 'k_rubber', e=0.3, light=50)
    I = '#8d9196'; lean = math.degrees(math.atan(LEAN)); fy = lambda z: LEAN * (z - 26.5) - 158
    put(art('i_sony', colour=I), (-116, fy(42) + 6, 42), 24, 'front', lean=lean, gloss=0.8, name='maker'); put(art('i_ps4', colour='#0a0a0b'), (112, fy(41.5) + 6, 41.5), 29, 'front', how='sunk', deep=0.5, lean=lean, gloss=0.7, name='mark')
    put(art('i_ps', colour='#a9adb2'), (-43, 131, 58), 13.5, gloss=0.7, name='emblem')
    put(eject_sign('#55585c'), (-34, fy(40) + 6, 37), 2.4, 'front', lean=lean, gloss=0.5); put(power_sign('#55585c'), (-34, fy(46) + 6, 47), 2.6, 'front', lean=lean, gloss=0.5)
    for x, t, w in ((68, 'DIGITAL OUT (OPTICAL)', 15), (48, 'HDMI OUT', 9), (24, 'LAN', 5), (2, 'AUX', 5)): put(words(t, 'helv', '#9a9da1'), (x, 160, 50.6), w, 'back', lean=-lean, gloss=0.5)


mat('d4_body', '#1b1c1e', 0.42, 0.045); mat('d4_cap', '#202124', 0.55, 0.05); mat('d4_disc', '#1f2023', 0.22, 0, 0.35); mat('d4_key', '#141517', 0.28, 0.0, 0.3); mat('d4_touch', '#18191b', 0.40, 0.03); mat('d4_rubber', '#1d1e20', 0.75, 0.06)
mat('d4_rubber_knurl', '#1a1b1d', 0.8, 0.25); mat('d4_home', '#0c0d0f', 0.08, 0, 0.9); mat('d4_trim', '#b9bdc2', 0.25, 0, 0, 0.7); mat('d4_light', '#3c6bff', 0.3, glow=1.8)
POD = (50.0, 17.0); ST = 25.7
HALF = [(0, 34.5), (22, 34.8), (29, 36.6), (42, 37.6), (56, 36.0), (66, 31.0), (71.5, 22), (76.5, 8), (79.5, -10), (81, -28), (79.5, -45), (73.5, -57.0), (64.5, -61.5), (55.0, -58.0), (49.5, -47), (47.5, -33), (45, -21), (39, -14.5), (28, -13.5), (0, -13.5)]


def pad(at=None):
    c = [tuple(p) for p in curve(HALF[1:-1], 160, closed=False)]; o = Flat([HALF[0]] + c + [HALF[-1]] + [(-x, y) for x, y in c[::-1]], 0.25, soft=0.6)
    mir = lambda P: P + [(-x, y, z) for x, y, z in P if x]
    face = sheet(mir([(0, 34, -1.5), (0, 20, 0), (0, -2, -1.5), (0, -13, -5), (25, 34, -1.5), (26, 0, -1.0), (28, -13, -5), (50, 17, 0), (50, 36, -1.0), (60, 2, -1.0), (68, 20, -1.0), (76, 5, -5), (63, -22, -4.5), (65, -42, -10), (64, -60, -18), (80, -28, -10), (48, -35, -10)]))
    back = sheet(mir([(0, 34, -21), (0, 0, -25), (0, -13, -23), (26, 34, -24), (26, 0, -27), (50, 30, -29), (55, 5, -36), (63, -25, -41), (65, -45, -41), (64, -60, -38), (78, 5, -32)]))
    reach = sheet(mir([(0, 34, 7), (0, -13, 7), (25, 34, 8), (50, 36, 9), (70, 20, 14), (78, -20, 17), (65, -58, 17), (48, -35, 14), (28, -13, 8)]))
    b = Blown(o, face, back, lambda x, y: np.clip(reach(x, y), 5, 18), 2.2)
    touch = Flat([tuple(p) for p in rounded_poly([(26.2, 34.0), (24.8, 11.0), (-24.8, 11.0), (-26.2, 34.0)], 2.6)], 0.15, 6, 0.2)
    def body(x, y, z):
        X = np.abs(x); a = b(x, y, z)
        bowl = both(ball(X, y, z, (ST, 0, -10.5), (16.2, 16.2, 15.0)), z - 1.8, 1.4); a = union(a, bowl, 1.6)
        a = cut(a, np.maximum(length(X - ST, y) - 11.4, -15 - z), 1.2)
        a = cut(a, np.maximum(length(X - POD[0], y - POD[1]) - 19.8, -0.9 - z + face(x, y)), 0.25)
        a = cut(a, np.maximum(touch(x, y) - 0.45, -4 - z), 0.3); a = cut(a, np.maximum(pill(X, y, 29.8, 28.3, 4.6, 8.6, -4), -5 - z), 0.3); a = cut(a, np.maximum(length(x, y + 5.5) - 5.7, -5 - z), 0.35)
        for j, n in ((9.6, 3), (7.6, 4), (5.6, 3)):                                     # the speaker's three rows
            for i in range(n): a = cut(a, fine(np.maximum(length(x - (i - (n - 1) / 2) * 2.7, y - j) - 0.72, -3.5 - z)), 0.12)
        s = y + 40.5 + 0.10 * (X - 64); a = cut(a, np.maximum(np.abs(s) - 0.28, -(b(x, y, z) + 0.7)), 0.25)   # the line above the grips' caps
        m = b.middle(x, y) - 2.0; a = cut(a, np.maximum(np.maximum(np.abs(z - m) - 0.25, -(b(x, y, z) + 0.6)), -40 - y), 0.2)
        a = cut(a, box(X, y, z, (52, 42, -17.6), (25, 16, 29.6), 4), 0.8); a = cut(a, box(x, y, z, (-3.5, -13, -12), (10.5, 8, 4.2), 1.8), 0.3); return cut(a, np.maximum(length(x - 6.2, z + 12) - 2.1, np.abs(y + 13) - 4), 0.3)
    Part('body', body, (-84, -65, -45), (84, 41, 5), 'd4_body', 0.5, 7600, at)
    for s in (-1, 1):
        cx = s * POD[0]; cy = POD[1]
        Part('disc', lambda x, y, z, cx=cx: np.maximum(length(x - cx, y - cy) - 19.5, np.abs(z - face(x, y) + 1.2) - 1.0), (cx - 21, cy - 21, -6), (cx + 21, cy + 21, 3), 'd4_disc', 0.4, 220, at)
        Part('small', lambda x, y, z, s=s: rim(pill(x, y, s * 29.8, 28.3, 4.0, 8.0, -4 * s), np.abs(z - face(x, y) + 0.6) - 1.5, 0.5), (s * 29.8 - 5, 22, -6), (s * 29.8 + 5, 34, 2), 'd4_key', 0.3, 120, at)
        Part('one', lambda x, y, z, s=s: both(rim(np.maximum(np.abs(x - s * 52) - 11.6 + 0.0, y - 38.2 + 0.016 * np.square(x - s * 50)), np.abs(z + 8.0) - 4.9, 1.6), 24 - y, 0.5), (s * 52 - 14, 23, -14), (s * 52 + 14, 41, 1), 'd4_home', 0.42, 300, at)
        def two(x, y, z, s=s):
            t = np.clip((-13 - z) / 16, 0, 1); r = 35.5 + 9.0 * t ** 1.6 - 0.016 * np.square(x - s * 50)
            return both(both(rim(np.maximum(y - r, 20 - y), np.abs(z + 22) - 8.6, 2.0), np.abs(x - s * 52) - 11.0, 2.4), -(length(y - 52, z + 14) - 13.5), 1.5)
        Part('two', two, (s * 52 - 14, 18, -33), (s * 52 + 14, 48, -11), 'd4_cap', 0.45, 380, at)
    Part('touch', lambda x, y, z: rim(np.maximum(touch(x, y), 0 * x - 99), np.abs(z - face(x, y) + 0.9) - 1.5, 0.35) if MODE['plain'] else cut(rim(touch(x, y), np.abs(z - face(x, y) + 0.9) - 1.5, 0.35), np.maximum(length((x + 0.6) % 1.2 - 0.6, (y + 0.6) % 1.2 - 0.6) - 0.22, face(x, y) + 0.5 - z), 0.06), (-28, 9, -6), (28, 36, 3), 'd4_touch', 0.3, 200, at)
    Part('trim', lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(touch(x, y) + 0.1) - 0.5, y - 12.0), np.abs(x) - 23.5), np.abs(z - face(x, y) - 0.25) - 0.5), (-28, 8, -6), (28, 14, 3), 'd4_trim', 0.2, 40, at)
    Part('home', lambda x, y, z: both(rod(x, y, z, (0, -5.5, -2.6), 5.3, 4.4, 2, 0.4), length(x, y + 5.5, z + 20) - 20.2, 0.3), (-7, -12, -6), (7, 1, 2), 'd4_home', 0.35, 160, at)
    Part('glow', lambda x, y, z: box(x, y, z, (0, 33.9, -9), (36, 2.0, 7.0), 0.9), (-20, 32, -14), (20, 36, -4), 'd4_light', 0.4, 60, at)
    Part('port', lambda x, y, z: cut(box(x, y, z, (0, 34.0, -17.4), (9, 2, 3.4), 0.6), box(x, y, z, (0, 35.0, -17.4), (7.4, 2, 2.0), 0.3), 0.1), (-6, 32, -20), (6, 36, -15), 'k_steel', 0.25, 60, at)
    arm = Flat([tuple(p) for p in rounded_poly([(4.5, 5.0), (4.5, -1.0), (0, -5.2), (-4.5, -1.0), (-4.5, 5.0)], 1.3)], 0.1, 5, 0.1)
    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        cx = -POD[0] + dx * 8.2; cy = POD[1] + dy * 8.2
        def key(x, y, z, dx=dx, dy=dy, cx=cx, cy=cy):
            q = arm(x - cx, (y - cy) * dy) if dy else arm(y - cy, (x - cx) * dx); up = (x - cx) * dx + (y - cy) * dy; return rim(q, np.maximum(z - 2.0 - up * 0.12 + 0.006 * np.square(up), -5 - z), 1.1)
        Part('arm', key, (cx - 7, cy - 7, -5), (cx + 7, cy + 7, 5), 'd4_key', 0.33, 190, at)
        Badge(drawn(lambda X, Y: np.maximum(-Y - 0.8, np.abs(X) * 0.8 + Y * 0.6 - 0.72), 2.4, 2.2, '#4b4d51'), (-POD[0] + dx * 17.2, POD[1] + dy * 17.2, 5), (dy, -dx, 0), (dx, dy, 0), 3.0, 'print', gloss=0.6, name='pointer', frame=at)
    for n, dx, dy, col in ((0, 0, 1, '#3fc4b4'), (1, 0, -1, '#8fa9f2'), (3, -1, 0, '#dd8fd6'), (2, 1, 0, '#ef6a62')):
        cx = POD[0] + dx * 11.6; cy = POD[1] + dy * 11.6
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, -0.6), 5.5, 6.2, 2, 0.8), length(x - cx, y - cy, z + 27.6) - 30, 0.4), (cx - 7, cy - 7, -4), (cx + 7, cy + 7, 4), 'd4_key', 0.33, 220, at)
        put(ps_sign(n, col, 0.17), (cx, cy, 6), 7.4, gloss=0.8, name='sign', frame=at)
    from dualsense import sticks
    sticks(at, (-ST, ST), 0.0, 'd4_rubber', 'd4_key', r=9.9, z0=1.6)
    put(art('i_ps', colour='#e2e5e8'), (0, -5.5, 4), 7.6, gloss=0.9, name='emblem', frame=at)
    for s, t in ((-1, 'SHARE'), (1, 'OPTIONS')): put(words(t, 'helv', '#a9adb1', 1.1), (s * 29.5, 34.9, 5), 7.6 if s > 0 else 6.0, gloss=0.5, name='word', frame=at)
    for s, t in ((1, 'R'), (-1, 'L')):
        for z0, k in ((-8.0, '1'), (-21, '2')): put(words(t + k, 'helvb', '#3a3c40'), (s * 52, 52, z0), 4.2, 'back', gloss=0.5, name='shoulder', frame=at)
    put(words('SONY', 'helvb', '#4a4c50'), (0, -2, -32), 12, 'down', gloss=0.5, frame=at) if False else put(art('i_sony', colour='#4a4c50'), (0, 10, -34), 14, 'down', gloss=0.5, name='maker', frame=at)
