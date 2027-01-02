"""
The first Xbox controller (2001), "the Duke". No straight photo with a free licence was found: outline and controls come from Evan-Amos' three-quarter
photo (public domain), straightened with its own left / right symmetry (stick and cross collars, Back / Start, shoulder corners, grip tips) and the
round badge. Result 159 x 138 mm; iFixit measures 6 1/4 x 5 1/2 in (159 x 140). Depth after the same photo and iFixit's 2 3/4 in with sticks: approximate.
"""
from dualsense import rounded_poly, pill
from kit import *

mat('dk_body', '#121315', 0.46, 0.14)
mat('dk_gloss', '#0a0b0c', 0.15, 0.0, 1.0)
mat('dk_rubber', '#17181a', 0.38, 0.02)
mat('dk_lens', '#0a0d0b', 0.04, 0.0, 1.0)
mat('dk_ring', '#5aa52a', 0.35, glow=0.25)
mat('dk_green', '#5fb233', 0.14, 0.0, 1.0); mat('dk_red', '#dd5320', 0.14, 0.0, 1.0); mat('dk_blue', '#5a5fd8', 0.14, 0.0, 1.0); mat('dk_yellow', '#eeb90f', 0.14, 0.0, 1.0)
mat('dk_white', '#d4d6d8', 0.14, 0.0, 1.0)
mat('dk_wire', '#141517', 0.5)

HALF = [(0, 26), (20, 27.3), (36, 30.2), (45.5, 31.8), (53.5, 29.0), (61.5, 20.5), (68.0, 8.5), (73.2, -7), (76.9, -26), (79.0, -50), (79.9, -72), (78.9, -90), (76, -101), (70, -107), (61.5, -105.4),
        (55.5, -98), (46, -86), (38.2, -76.0), (33.8, -70.6), (27, -72.2), (15, -75.6), (0, -76.8)]


def pad(at=None, cable=True):
    pts = HALF + [(-x, y) for x, y in HALF[-2:0:-1]]
    o = Flat(curve(pts, 420, smooth=0.4), 0.25, soft=0.5)

    def twin(p): return p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(twin([(0, 27, -6), (0, 0, 0), (0, -40, 0), (0, -60, -3), (0, -77, -12), (30, 0, 0), (45, 31, -8), (48, 5, -1), (66, 2, -9), (38, -31, 0), (74, -26, -14), (58, -45, -5), (79, -62, -24),
                       (60, -72, -9), (70, -103, -28), (52, -84, -18), (38, -68, -12)]), 0.02)
    back = sheet(twin([(0, 27, -24), (0, 0, -36), (0, -45, -36), (0, -77, -25), (45, 30, -28), (48, 0, -40), (70, -7, -33), (58, -45, -48), (78, -50, -40), (70, -103, -50), (52, -84, -44), (36, -69, -34)]))
    # Inner side of each grip: the top runs flat to a hard edge there; outside it rolls over softly.
    inner = Flat([(33.8, -60), (33.8, -70.6), (46, -86), (55.5, -98), (61.5, -105.4), (63, -104.4), (57.5, -97), (48, -85), (37, -70), (37, -60)], 0.5, 40, 0.3)

    def reach(x, y):
        near = np.exp(-np.square(np.maximum(inner(np.abs(x), y), 0) / 6.0)); return np.clip(9 + np.abs(x) * 0.12, 9, 18) * (1 - 0.66 * near)
    body = Blown(o, face, back, reach, 2.35)
    LS = (-48.8, 2.7); CROSS = (-38, -31.2); RS = (37.6, -31.8); BACK = (-10.6, -47.6); START = (10.6, -47.6)
    KEYS = (('Y', 38.4, 9.7, 'dk_yellow'), ('X', 37.4, -5.4, 'dk_blue'), ('B', 52.2, 1.4, 'dk_red'), ('A', 51.0, -13.2, 'dk_green'), (None, 44.4, 20.0, 'dk_white'), (None, 56.2, 11.4, 'dk_gloss'))

    def f0(cx, cy): return float(face(np.array([cx], F), np.array([cy], F))[0])

    def oval(x, y, cx, cy, c):
        X, Y = turned(x, y, -14, (cx, cy)); k = (4.9, 5.8) if c else (3.6, 4.2); return (length(X / k[0], Y / k[1]) - 1) * k[0]
    # The wing panels: a step that runs from the shoulder past the badge and down the inner side of each grip.
    wing = {s: Flat([(s * x, y) for x, y in [(21.5, 40), (22.5, 27), (27.5, 15), (29.6, 0), (26.5, -12), (21.5, -23), (20.0, -33), (24.5, -46), (33, -54), (37, -69), (52, -88), (62, -115), (95, -115), (95, 40)]][::s], 0.3, 8, 0.6) for s in (-1, 1)}

    def wings(x, y): return np.minimum(wing[1](x, y), wing[-1](x, y))

    def bodyw(x, y, z):
        m = np.clip((z - body.middle(x, y)) / 8, 0, 1); t = np.clip(0.5 - wings(x, y) / 2.4, 0, 1); step = 2.3 * t * t * (3 - 2 * t)
        return body(x, y, z - (step - 1.2) * m)

    SEAT = {(cx, cy): seat(bodyw, cx, cy) for _, cx, cy, _ in KEYS}

    def shell(x, y, z):
        a = bodyw(x, y, z); f = face(x, y)
        a = union(a, cone(x, y, z, (*CROSS, f0(*CROSS) + 1.2), 20.2, 18.0, 7.0, 2, 1.6), 1.6)
        a = union(a, cone(x, y, z, (*RS, f0(*RS) + 1.6), 18.6, 16.2, 8.0, 2, 1.6), 1.6)
        a = union(a, rod(x, y, z, (0, 0, -1.9), 27.4, 5.0, 2, 0.9), 0.7)                               # the round frame of the badge
        a = cut(a, np.maximum(length(x, y) - 24.4, -2.8 - z), 0.6)
        a = cut(a, np.maximum(length(x - LS[0], y - LS[1]) - 15.2 + (z - f) * 0.5 * (z < f), f - 2.0 - z), 1.0)
        a = cut(a, np.maximum(length(x - LS[0], y - LS[1]) - 12.6, f - 16 - z), 1.0)
        a = cut(a, np.maximum(length(x - RS[0], y - RS[1]) - 13.4, f0(*RS) - 14 - z), 1.0)
        a = cut(a, np.maximum(length(x - CROSS[0], y - CROSS[1]) - 15.6, f0(*CROSS) - 2.0 - z), 0.8)
        for c, cx, cy, _ in KEYS: u, v, w = SEAT[cx, cy](x, y, z); a = cut(a, np.maximum(oval(u, v, 0, 0, c) - 0.7, np.abs(w) - 6), 0.5)
        for cx, cy in (BACK, START): a = cut(a, np.maximum((length((x - cx) / 6.2, (y - cy) / 5.1) - 1) * 5.1 - 0.5, f - 4 - z), 0.5)
        a = a + (0 if MODE['plain'] else 0.5) * np.exp(-np.square((z - body.middle(x, y) + 2.5) / 0.62))
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 44, 32, -31), (24, 32, 26), 5.0), 1.0)
        return a
    Part('shell', shell, (-83, -111, -54), (83, 36, 10), 'dk_body', 0.55, 8200, at)

    R = 46.0
    Part('lens', lambda x, y, z: np.maximum(both(length(x, y, z - (4.6 - R)) - R, length(x, y) - 23.9, 0.5), -2.5 - z), (-25, -25, -4), (25, 25, 6), 'dk_lens', 0.45, 620, at)

    # The badge under the lens: the emblem over the wordmark; Back, Start and the maker's name raised on the shell.
    Badge(art('p_Xbox', (0, 0, 0.335, 1)), (0, 6.5, 4), (1, 0, 0), (0, 1, 0), 24, 'print', gloss=0.96, name='emblem')
    Badge(art('p_Xbox', (0.36, 0, 1, 1)), (0, -9.2, 4), (1, 0, 0), (0, 1, 0), 33, 'print', gloss=0.96, name='wordmark')
    Badge(words('BACK', 'helvb', '#17181a', 1.25, 0.12), (BACK[0], BACK[1] + 7.6, 0), (1, 0, 0), (0, 1, 0), 9.5, 'raised', 0.3, body='same', name='backword')
    Badge(words('START', 'helvb', '#17181a', 1.25, 0.12), (START[0], START[1] + 7.6, 0), (1, 0, 0), (0, 1, 0), 11.5, 'raised', 0.3, body='same', name='startword')
    Badge(words('Microsoft', 'helvi', '#55585b', 0.96, -0.02), (0, -63, -3), (1, 0, 0), (0, 1, 0), 23, 'raised', 0.5, gloss=0.55, name='maker')

    for c, cx, cy, m in KEYS:
        st = SEAT[cx, cy]; f = st.z; k = 5.4 if c else 3.9

        def key(x, y, z, c=c, st=st, k=k):
            u, v, w = st(x, y, z); return both(np.maximum(oval(u, v, 0, 0, c), -6 - w), w - 2.9 + 2.0 * (u * u + v * v) / (k * k), 1.2)
        Part('key', key, (cx - 8, cy - 8, f - 8), (cx + 8, cy + 8, f + 5), m, 0.3, 320, at)
        if c:
            def letter(x, y, z, c=c, st=st):
                u, v, w = st(x, y, z); X, Y = turned(u, v, -14); return np.maximum(glyph(c, 4.6, 'DejaVuSans')(X, Y) - 0.05, np.abs(w - 2.9 + 2.0 * (u * u + v * v) / 29.2) - 0.14)
            Part('letter', letter, (cx - 5, cy - 5, f - 1), (cx + 5, cy + 5, f + 5), m + '_ink', 0.14, 110, at)
    for cx, cy in (BACK, START):
        f = f0(cx, cy) - 0.6
        Part('small', lambda x, y, z, cx=cx, cy=cy, f=f: both(np.maximum((length((x - cx) / 6.0, (y - cy) / 4.9) - 1) * 4.9, f - 4 - z), z - f - 2.6 + 1.6 * np.square(length(x - cx, y - cy) / 5.6), 0.8), (cx - 7, cy - 6, f - 5), (cx + 7, cy + 6, f + 4), 'dk_gloss', 0.3, 190, at)

    def cross(x, y, z):
        X = x - CROSS[0]; Y = y - CROSS[1]; q = length(X, Y); ang = np.arctan2(Y, X); f = f0(*CROSS) + 3.2
        up = f + 0.9 + 0.5 * np.cos(ang * 4) * np.clip(q / 9, 0, 1) ** 1.5 * np.clip((15.2 - q) / 4, 0, 1) + 1.0 * np.square(np.clip(q / 15, 0, 1)) - 0.9 * np.exp(-np.square(q / 4.5))
        return both(np.maximum(q - 14.9, f - 7 - z), z - up, 1.6)
    Part('cross', cross, (CROSS[0] - 17, CROSS[1] - 17, -6), (CROSS[0] + 17, CROSS[1] + 17, 9), 'dk_gloss', 0.35, 760, at)

    for cx, cy in (LS, RS):
        f = f0(cx, cy) + 0.8
        Part('ball', lambda x, y, z, cx=cx, cy=cy, f=f: np.maximum(length(x - cx, y - cy, z - f + 9) - 12.6, f - 15 - z), (cx - 14, cy - 14, f - 16), (cx + 14, cy + 14, f + 5), 'dk_gloss', 0.55, 260, at)

        def cap(x, y, z, cx=cx, cy=cy, f=f):
            X = x - cx; Y = y - cy; q = length(X, Y); ang = np.arctan2(Y, X)
            a = both(rod(x, y, z, (cx, cy, f + 9.0), 10.3, 7.4, 2, 2.6), length(X, Y, z - f + 7.2) - 19.6, 1.2); a = cut(a, length(X, Y, z - f - 24.2) - 13.0, 1.2); a = a + 0.16 * np.clip(np.cos(ang * 5), 0.94, 1) * 0
            return union(a, cone(x, y, z, (cx, cy, f + 2.6), 7.6, 6.6, 8, 2, 0.5), 1.4)
        Part('cap', cap, (cx - 12, cy - 12, f - 2), (cx + 12, cy + 12, f + 17), 'dk_rubber', 0.38, 560, at)
    for s in (-1, 1):
        def trigger(x, y, z, s=s):
            t = np.clip((-18 - z) / 25, 0, 1); X = (x - s * 44) / 11.5
            reach = 32.0 + 4.2 * np.sin(t * 2.5) - 5 * t * t - 3.4 * X * X * X * X - 2.0 * X * X
            return both(both(np.maximum(y - reach, 12 - y), np.abs(z + 30.5) - 12.4, 4.0), np.abs(x - s * 44) - 11.2 + 4.2 * t * t, 4.5)
        Part('trigger', trigger, (s * 44 - 12, 9, -45), (s * 44 + 12, 42, -16), 'dk_rubber', 0.45, 420, at)
    def relief(x, y, z):
        a = np.maximum(length(x, z + 15) - 4.3 + 0.07 * np.maximum(y - 26, 0), np.abs(y - 33) - 10); return cut(a, np.maximum(np.abs(((y + 1) % 4.0) - 2.0) - 0.7, np.maximum(2.9 - length(x, z + 15), 30 - y)), 0.3)
    Part('relief', relief, (-6, 22, -21), (6, 45, -9), 'dk_wire', 0.32, 300, at)
    if cable:
        path = [(0, 40, -15), (1, 52, -18), (10, 76, -36), (36, 96, -46), (78, 92, -46), (104, 62, -46), (110, 20, -46)]
        tube('wire', path, 2.4, 'dk_wire', 120, 14, None, at)
        # The break-away plug half way along.
        p = np.array([57.0, 97.3, -46]); Part('plug', lambda x, y, z: union(rod(x, y, z, p, 5.6, 26, 0, 2.0), np.minimum(rod(x, y, z, p + [18, -1.2, 0], 4.0, 14, 0, 1.2), rod(x, y, z, p - [18, 0.6, 0], 4.0, 14, 0, 1.2)), 2.0), (28, 88, -53), (86, 106, -39), 'dk_wire', 0.5, 260, at)


for n, c in (('green', '#b9e89a'), ('red', '#ffc2a2'), ('blue', '#c3c6ff'), ('yellow', '#fff0a8')): mat(f'dk_{n}_ink', c, 0.2, 0.0, 0.8)


def plug():
    """Its plug: a broad grip with a waist, the strain relief behind. Frame: goes into the port towards +y; origin at the port's mouth."""
    def grip(x, y, z):
        w = 10.5 - 1.6 * np.exp(-np.square((y + 12) / 5.0)) - 0.10 * np.maximum(-y - 16, 0); a = both(both(np.abs(x) - w, np.abs(z) - 6.4 + 0.05 * np.maximum(-y - 10, 0), 4.5), np.abs(y + 13.5) - 13.5, 2.0)
        for k in range(3): a = cut(a, np.maximum(np.abs(y + 8 + 3.4 * k) - 0.55, 5.6 - np.abs(z)), 0.3)
        return a
    Part('grip', grip, (-13, -29, -8), (13, 2, 8), 'dk_wire', 0.45, 420)
    Part('nose', lambda x, y, z: np.maximum(length(np.maximum(np.abs(x) - 4.4, 0), np.maximum(np.abs(z) - 1.0, 0)) - 4.1, np.abs(y - 3) - 4), (-10, -2, -6), (10, 8, 6), 'dk_wire', 0.5, 60)
    Part('neck', lambda x, y, z: np.maximum(length(x, z) - 3.6 + 0.09 * np.maximum(-y - 27, 0), np.abs(y + 33) - 7), (-5, -41, -5), (5, -25, 5), 'dk_wire', 0.4, 120)
