"""
Xbox Series S (2020), standing: 65 x 151 x 275 mm (maker). Grille, key and sockets measured on iFixit's three-quarter photo of guide/device
"Xbox Series S" (looked at only). Controller (model 1914), robot white: 153 x 107 x 61 mm; outline and every control from iFixit 138451's
straight front photo (9.12 px per mm).
"""
import json, os
from dualsense import rounded_poly, pill, sticks
from kit import *

mat('xs_white', '#eceef0', 0.46, 0.03)
mat('xk_body', '#27292c', 0.50, 0.07); mat('xk_top', '#1c1d20', 0.42, 0.02); mat('xo_body', '#1e1f21', 0.40, 0.04); mat('xo_gloss', '#0b0c0e', 0.07, 0, 1.0)
mat('xs_black', '#141517', 0.42, 0.02)
mat('xs_gloss', '#0b0c0e', 0.10, 0.0, 0.9)
mat('xs_dpad', '#101114', 0.27, 0.0, 0.25)
mat('xs_deep', '#060607', 0.75)
mat('xs_steel', '#a4a8ad', 0.35, metal=0.8)
mat('xs_rubber', '#1c1d20', 0.66, 0.05); mat('xs_rubber_knurl', '#212226', 0.6, 0.4)
mat('xs_sign', '#a9adb3', 0.4); mat('xs_lit', '#e8ecf2', 0.35, glow=0.25)
mat('xs_y', '#e6d32a', 0.35, glow=0.15); mat('xs_x', '#3fa4e8', 0.35, glow=0.15); mat('xs_b', '#ec5b42', 0.35, glow=0.15); mat('xs_a', '#7ed436', 0.35, glow=0.15)

OUT = json.load(open(os.path.join(os.path.dirname(__file__), '..', 'outlines.json')))['xboxpad']


def holes(a, b, pitch, r):
    """Round holes in a bee's pattern."""
    row = np.round(b / (pitch * 0.866)); u = a + (row % 2) * pitch / 2; u = u - np.round(u / pitch) * pitch
    return length(u, b - row * pitch * 0.866) - r


def console():
    cy, cz, R = 75.5, 184.0, 68.5

    def shell(x, y, z):
        a = box(x, y, z, (0, 75.5, 138), (65, 151, 274), 1.3)
        a = cut(a, np.maximum(length(y - cy, z - cz) - R - 0.3, x + 27), 0.4)
        edge = np.maximum(np.abs(x) - 27.5, np.abs(y - 75.5) - 70.5); a = cut(a, fine(np.maximum(np.maximum(holes(y, x, 5.3, 1.75), edge), 268 - z)), 0.25)
        a = cut(a, np.maximum(length(x + 14.5, z - 250) - 6.9, y - 2), 0.25); a = cut(a, np.maximum(length(x - 11.5, z - 38) - 3.7, y - 2), 0.25)
        a = cut(a, box(x, y, z, (11.5, 2, 20.5), (6.4, 12, 14.4), 0.5), 0.25)
        # The back: its grille and sockets.
        rear = np.maximum(np.abs(x) - 26, np.maximum(np.abs(z - 190) - 66, 146 - y)); a = cut(a, fine(np.maximum(rear, holes(z, x, 5.3, 1.75))), 0.25)
        for z0, w0, h0 in BACK: a = cut(a, box(x, y, z, (6, 150, z0), (w0, 14, h0), 0.8), 0.3)
        return a
    BACK = [(22, 9, 20), (45, 6, 16), (66, 6, 14), (86, 6, 14), (106, 14, 13)]
    Part('shell', shell, (-34, -1, 0), (34, 152.5, 276), 'xs_white', 0.62, 4200)

    def grille(x, y, z):
        q = length(y - cy, z - cz); a = rim(q - R, np.abs(x + 31.0) - 3.0, 1.2)
        return cut(a, fine(np.maximum(holes(z - cz, y - cy, 4.75, 1.62), q - R + 4.6)), 0.3)
    Part('grille', grille, (-35.5, 5, 114), (-27, 146, 254), 'xs_black', 0.48, 1400)
    Part('dark', lambda x, y, z: rod(x, y, z, (-27.3, cy, cz), R - 2, 1.5, 0, 0.2), (-29, 6, 114), (-25, 145, 254), 'xs_deep', 1.0, 40)
    Part('inside', lambda x, y, z: box(x, y, z, (4, 75.5, 138), (50, 136, 258), 1), (-22, 6, 8), (30, 145, 268.5), 'xs_deep', 3.0, 30)
    Part('key', lambda x, y, z: rod(x, y, z, (-14.5, 1.2, 250), 6.6, 3.0, 1, 0.4), (-22, -1, 242), (-7, 4, 258), 'xs_black', 0.35, 90)
    def powered(x, y, z):
        X = x + 14.5; Z = z - 250; ring_ = np.maximum(np.abs(length(X, Z) - 2.9) - 0.3, 0.9 - np.abs(X) - 9 * (Z < 0)); d = np.minimum(ring_, np.maximum(np.abs(X) - 0.3, np.abs(Z - 2.4) - 1.7))
        return np.maximum(d, np.abs(y + 0.32) - 0.12)
    Part('sync', lambda x, y, z: rod(x, y, z, (11.5, 1.2, 38), 3.4, 3.0, 1, 0.5), (7, -1, 33), (16, 4, 43), 'xs_black', 0.3, 60)
    Part('usb', lambda x, y, z: np.minimum(box(x, y, z, (11.5, 5.0, 20.5), (6.2, 3, 14.2), 0.2), box(x, y, z, (10.6, 3.4, 20.5), (1.6, 5, 10.6), 0.2)), (8, 0, 13), (15, 9, 28), 'xs_deep', 0.35, 30)
    for z0, w0, h0 in BACK: Part('socket', lambda x, y, z, z0=z0, w0=w0, h0=h0: box(x, y, z, (6, 146, z0), (w0 - 0.6, 3, h0 - 0.6), 0.4), (-3, 143, z0 - 12), (15, 149, z0 + 12), 'xs_deep', 0.5, 16)
    Part('foot', lambda x, y, z: rod(x, y, z, (0, 75.5, 0.6), 27, 2.6, 2, 0.4), (-29, 46, -1), (29, 105, 3), 'xs_black', 0.8, 60)
    # The power key is the emblem itself, lit.
    Badge(art('p_XboxSeries', colour='#f4f6f7'), (-14.5, -3, 250), (1, 0, 0), (0, 0, 1), 8.4, 'print', gloss=0.6, glow=0.8, name='emblem')


ONE = [(0, 47.5), (14, 47.8), (24.5, 50.0), (34, 51.0), (44, 48.0), (53, 42.0), (60.5, 32.5), (66, 19.5), (70.5, 4), (74.5, -14), (76.5, -31), (75.2, -44), (70, -52.5), (63.0, -53.0), (56.5, -47), (49.5, -36), (42.5, -26), (34, -20.5), (20, -19.2), (0, -19)]


def pad(at=None, kind='s'):
    """[kind]: s the white pad of the Series S, x the black one of the Series X, one the Xbox One's (2013): no share key, a plain glossy cross in a round bed, a polished bridge with a chrome emblem."""
    BODY, TOPS, CAP = {'s': ('xs_white', 'xs_black', 'xs_rubber'), 'x': ('xk_body', 'xk_top', 'xs_rubber'), 'one': ('xo_body', 'xo_gloss', 'xs_rubber')}[kind]; one = kind == 'one'
    if one: c_ = [tuple(p) for p in curve(ONE[1:-1], 160, closed=False)]; global_out = [ONE[0]] + c_ + [ONE[-1]] + [(-x, y) for x, y in c_[::-1]]
    else: global_out = OUT
    o = Flat(global_out, 0.25, soft=0.5)

    def twin(p): return p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(twin([(0, 52, -10.5), (0, 42, -4.5), (0, 26, -0.3), (0, 0, 0), (0, -23, -4.5), (26, 50, -10), (42, 46, -10), (42, 25, 0), (21, 0, 0.6), (21, -22, -3.5), (56, 34, -8), (55, 5, -2.5),
                       (70, 8, -11), (62, -24, -8.5), (76, -25, -19), (64, -46, -17), (45, -30, -7.5)]), 0.02)
    back = sheet(twin([(0, 52, -22), (0, 20, -33), (0, -22, -27), (30, 50, -25), (30, 20, -35), (30, -22, -29), (56, 34, -33), (62, -10, -42), (76, -22, -33), (66, -46, -42), (45, -30, -35)]))
    body = Blown(o, face, back, lambda x, y: np.clip(8.0 + np.abs(x) * 0.13, 8, 17), 2.15)
    top = {s: Flat([(s * x, y) for x, y in [(25.6, 64), (25.6, 50.4), (33, 49.0), (41, 46.3), (49, 42.0), (55.5, 36.4), (60, 31.5), (80, 40), (64, 64)]][::s], 0.2, 8, 0.25) for s in (-1, 1)}

    def tops(x, y): return np.minimum(top[1](x, y), top[-1](x, y))
    LS = (-42, 24.5); RS = (20.9, 1.3); CROSS = (-21.4, -1.3)
    KEYS = (('Y', 40.4, 34.9, 'xs_y'), ('X', 29.8, 24.7, 'xs_x'), ('B', 50.9, 24.3, 'xs_b'), ('A', 40.5, 14.0, 'xs_a'))

    def f0(cx, cy): return float(face(np.array([cx], F), np.array([cy], F))[0])

    def hump(x, y):
        h = 0
        for cx, cy in (LS, RS): h = h + 2.2 * np.exp(-np.square(np.maximum(length(x - cx, y - cy) - 11.5, 0) / 3.6))
        return h + 1.1 * np.exp(-np.square(np.maximum(length(x - CROSS[0], y - CROSS[1]) - 13.2, 0) / 2.0))

    def whole(x, y, z): return body(x, y, z - hump(x, y) * np.clip((z - body.middle(x, y)) / 8, 0, 1))

    SEAT = {c: seat(whole, cx, cy, lean=0.5) for c, cx, cy, _ in KEYS}; GUIDE = seat(whole, 0, 40.6)

    def shell(x, y, z):
        a = whole(x, y, z); f = face(x, y)
        a = cut(a, np.maximum(tops(x, y) - 0.2, -20.5 - z), 0.4)
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 45, 52, -32), (26, 34, 26), 5.0), 1.0)
        for cx, cy in (LS, RS): a = cut(a, np.maximum(length(x - cx, y - cy) - 10.9, f - 15 - z), 1.4)
        a = cut(a, np.maximum(length(x - CROSS[0], y - CROSS[1]) - 12.5, f - 4 - z), 0.4)
        for st in SEAT.values(): u, v, w = st(x, y, z); a = cut(a, np.maximum(length(u, v) - 5.75, np.abs(w) - 4.5), 0.3)
        u, v, w = GUIDE(x, y, z); a = cut(a, np.maximum(length(u, v) - 6.5, np.abs(w) - 3.5), 0.3)
        for cx, cy, w0, h0 in SMALL: a = cut(a, np.maximum(pill(x, y, cx, cy, w0 + 0.7, h0 + 0.7), f - 2.5 - z), 0.25)
        if one: a = cut(a, np.maximum(bridge(x, y) - 0.15, body.middle(x, y) + 1 - z), 0.25)
        # The line between front shell and the back.
        m = body.middle(x, y) - 1.5; a = a + (0 if MODE['plain'] else 0.4) * np.exp(-np.square((z - m) / 0.5))
        return cut(a, box(x, y, z, (0, 51, -15), (9.0, 12, 3.2), 1.4), 0.3)
    SMALL = [(-10.5, 25.5, 6.2, 6.2), (10.5, 25.5, 6.2, 6.2)] if one else [(-11.9, 25, 6.5, 6.5), (11.5, 25, 6.5, 6.5), (0, 16.5, 8.2, 5.0)]
    bridge = Flat([tuple(p) for p in rounded_poly([(25.4, 60), (25.4, 44.5), (16.5, 33.6), (-16.5, 33.6), (-25.4, 44.5), (-25.4, 60)], 1.5)], 0.2, 8, 0.25)
    Part('shell', shell, (-79, -56, -48), (79, 57, 5), BODY, 0.50, 7200, at)
    for s in (-1, 1):
        Part('bumper', lambda x, y, z, s=s: np.maximum(both(whole(x, y, z) + 0.15, top[s](x, y) + 0.25, 1.0), -18.5 - z), (min(s * 24, s * 66), 29, -20), (max(s * 24, s * 66), 57, -4), TOPS, 0.42, 620, at)

        def trigger(x, y, z, s=s):
            t = np.clip((-20 - z) / 21, 0, 1); X = (x - s * 43.0) / 11.0
            reach = 50.4 + 3.8 * np.sin(t * 2.6) - 6 * t * t - 2.0 * X * X - 3.0 * X ** 4 - 0.12 * s * (x - s * 43)
            return both(both(np.maximum(y - reach, 30 - y), np.abs(z + 30.5) - 10.6, 3.5), np.abs(x - s * 43.0) - 10.6 + 3.6 * t * t, 4.0)
        Part('trigger', trigger, (s * 44.5 - 13, 27, -43), (s * 44.5 + 13, 58, -18), TOPS, 0.45, 420, at)
    Part('port', lambda x, y, z: box(x, y, z, (0, 46.5, -15), (7.6, 3, 2.2), 1.0), (-6, 43, -18), (6, 50, -12), 'xs_deep', 0.35, 20, at)

    def cross(x, y, z):
        f = f0(*CROSS) + 0.6; X = np.abs(x - CROSS[0]); Y = np.abs(y - CROSS[1]); q = length(x - CROSS[0], y - CROSS[1])
        plate = both(rod(x, y, z, (*CROSS, f - 1.2), 12.0, 5.2, 2, 0.5), 30.6 - length(x - CROSS[0], y - CROSS[1], z - f - 30), 0.5)
        if one:
            bed = rod(x, y, z, (*CROSS, f - 2.6), 12.0, 3.0, 2, 0.4); arms = np.minimum(np.maximum(X - 4.0, Y - 11.0), np.maximum(X - 11.0, Y - 4.0)); return np.minimum(bed, rim(arms, np.maximum(z - f - 1.9 - 0.012 * q * q, f - 4 - z), 0.8))
        up = f + 2.5 + 0.006 * q * q - 0.0; arms = np.minimum(X - 4.3, Y - 4.3); arms = np.maximum(arms, q - 11.7)
        return union(plate, rim(arms, np.maximum(z - up, f - 4 - z), 0.6), 0.3)
    Part('cross', cross, (CROSS[0] - 13, CROSS[1] - 13, -6), (CROSS[0] + 13, CROSS[1] + 13, 6), 'xs_dpad', 0.32, 760, at)
    for c, cx, cy, m in KEYS:
        st = SEAT[c]; f = st.z

        def key(x, y, z, st=st):
            u, v, w = st(x, y, z); return both(rod(u, v, w, (0, 0, -0.9), 5.35, 7.0, 2, 0.8), length(u, v, w - (2.9 - 14)) - 14, 0.6)
        Part('button', key, (cx - 7, cy - 7, f - 6), (cx + 7, cy + 7, f + 5), 'xs_gloss', 0.3, 260, at)

        def letter(x, y, z, c=c, st=st):
            u, v, w = st(x, y, z); return np.maximum(glyph(c, 5.6, 'DejaVuSans-Bold')(u, v) + 0.1, np.abs(w - (2.9 - 14) - np.sqrt(np.maximum(196 - u * u - v * v, 1))) - 0.08)
        Part('letter', letter, (cx - 5, cy - 5, f - 1), (cx + 5, cy + 5, f + 5), m, 0.13, 140, at)
    if one: Part('bridge', lambda x, y, z: both(np.maximum(whole(x, y, z) - 0.05, body.middle(x, y) + 1 - z), bridge(x, y) + 0.15, 0.5) if True else 0, (-27, 32, -25), (27, 56, 3), 'xo_gloss', 0.4, 420, at)
    g = GUIDE.z

    def guide(x, y, z): u, v, w = GUIDE(x, y, z); return both(rod(u, v, w, (0, 0, -1.2), 6.2, 4.6, 2, 0.5), length(u, v, w - (1.1 - 30)) - 30, 0.4)
    Part('guide', guide, (-7.5, 33, g - 5), (7.5, 48, g + 4), 'xs_gloss', 0.3, 260, at)

    def ring_(x, y, z): u, v, w = GUIDE(x, y, z); return np.maximum(np.abs(length(u, v) - 4.6) - 0.35, np.abs(w - (1.1 - 30) - np.sqrt(np.maximum(900 - u * u - v * v, 1))) - 0.09)
    for n, (cx, cy, w0, h0) in enumerate(SMALL):
        Part('small', lambda x, y, z, cx=cx, cy=cy, w0=w0, h0=h0: rim(pill(x, y, cx, cy, w0, h0), np.abs(z - face(x, y) + 0.4) - 1.4, 0.5), (cx - 6, cy - 5, -6), (cx + 6, cy + 5, 3), 'xs_black', 0.25, 110, at)

        def mark(x, y, z, n=n, cx=cx, cy=cy):
            X = x - cx; Y = y - cy
            if n == 0: d = np.minimum(np.abs(np.maximum(np.abs(X - 0.45), np.abs(Y + 0.45)) - 0.95), np.maximum(np.abs(np.maximum(np.abs(X + 0.45), np.abs(Y - 0.45)) - 0.95), 0.6 - Y + X * 0 - np.where(X < -0.9, 9, 0)))
            elif n == 1: d = np.maximum(np.minimum(np.minimum(np.abs(Y - 1.1), np.abs(Y)), np.abs(Y + 1.1)), np.abs(X) - 1.5)
            else: d = np.minimum(np.maximum(np.abs(np.maximum(np.abs(X) - 1.6, np.abs(Y + 0.2) - 0.9)), Y - 0.3), np.maximum(np.abs(X), np.abs(Y - 0.4) - 1.1))
            return np.maximum(d - 0.16, np.abs(z - face(x, y) - 1.02) - 0.08)
        Part('mark', mark, (cx - 3, cy - 3, -5), (cx + 3, cy + 3, 3), 'xs_sign', 0.1, 70, at)
    for p in (LS, RS): sticks(at, (p[0],), p[1], CAP, 'xs_gloss', 9.0, f0(*p) + 0.6)
    Badge(art('p_XboxSeries', colour='#c9cdd2' if one else '#f4f6f7'), (0, 40.6, 8), (1, 0, 0), (0, 1, 0), 11.2 if one else 9.6, 'print', gloss=0.9 if one else 0.7, metal=0.6 if one else 0, glow=0.15 if one else 0.8, name='emblem', frame=at)
