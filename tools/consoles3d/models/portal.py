"""
AYN Odin 2 Portal (2025), blue with pale grey keys. 257 x 98.6 x 17.2 mm (Retrocatalog; 16 mm elsewhere). Front measured on Retro Handhelds' straight picture on its 7 inch screen (155 x 87.2 mm, 7.2 px per mm),
keys on the close-up, back (diamond grille, finger keys, name) on the picture beside the Odin 2 (photos looked at only).
Approximate: how far the grips swell, the back's places (+-3 mm), sockets in the lower edge.
"""
from kit import *

SETS = {'portal': dict(console=('portal_hand', 0, 0, 0), hand=(97, 17), stand='portal_stand', pad=None, cam=(-20, 20, 1.0))}
mat('op_body', '#2c4198', 0.34, 0.02, 0.15); mat('op_face', '#2b3f95', 0.3, 0.01, 0.25); mat('op_glass', '#06070b', 0.05, 0, 1.0); mat('op_screen', '#0b0e15', 0.04, 0, 1.0); mat('op_key', '#c9ccd6', 0.4, 0.015); mat('op_stick', '#c9ccd6', 0.4, 0.015); mat('op_collar', '#c9ccd6', 0.4, 0.015); mat('op_cross', '#c9ccd6', 0.4, 0.015); mat('op_Y', '#c9ccd6', 0.4, 0.015); mat('op_B', '#c9ccd6', 0.4, 0.015); mat('op_A', '#c9ccd6', 0.4, 0.015); mat('op_X', '#c9ccd6', 0.4, 0.015); mat('op_small', '#c9ccd6', 0.4, 0.015); mat('op_back', '#c9ccd6', 0.4, 0.015); mat('op_gap', '#0d1020', 0.7)
KEY = '#1c1d1f'
LOOKS = {
    'black': dict(op_body='#212224', op_face='#17181a', op_key=KEY, op_stick=KEY, op_collar=('#3fe4f0', 0.35, 0, 0.3, 0, 0.5), op_cross=KEY, op_Y=KEY, op_B=KEY, op_A=KEY, op_X=KEY, op_small=KEY, op_back='#252628', letters='#dfe1e3', tri='#4c4f54', signs='#6a6d72', grille='#08080a', maker='#121314'),
    'white': dict(op_body='#c6c8ca', op_face='#bfc1c4', op_key='#d2d4d6', op_stick='#414347', op_collar=('#ee6bf0', 0.35, 0, 0.3, 0, 0.5), op_cross='#414347', op_Y=('#2436d8', 0.16, 0, 0.8), op_B=('#d3202c', 0.16, 0, 0.8), op_A=('#f0c512', 0.16, 0, 0.8), op_X=('#1c9d3a', 0.16, 0, 0.8), op_small='#c6c8ca', op_back='#d2d4d6', letters='#f6f6f6', tri='#6a6c71', signs='#8b8e92', grille='#2a2b2d', maker='#a9abad')}
I = wear(LOOKS)
HALF = [(0, 49.2), (-45, 49.2), (-76, 49.0), (-96, 47.4), (-108, 44.2), (-117, 38.6), (-123.4, 29.5), (-127, 16), (-128.4, -2), (-127.6, -17), (-124.6, -28), (-118, -37.2), (-108, -44), (-95, -47.8), (-74, -49.3), (-45, -49.4), (0, -49.4)]
STICKS = ((-105.8, 24.4), (96.7, -4.3)); CROSS = (-97.2, -3.6); FACE = (106.8, 23.2); SMALL = ((-89.4, 37.6), (89.4, 37.0), (-90.6, -25.9), (90.3, -26.3))


def pill(x, y, w, h): return rounded2(x, y, w, h, h / 2 - 0.05)


def hand(at=None):
    o = Flat(curve(HALF + [(-x, y) for x, y in HALF[-2:0:-1]], 460, smooth=0.3), 0.2, soft=0.3)
    swell = sheet([(x * s, y, v) for s in (-1, 1) for x, y, v in ((20, 0, 0), (64, 40, 0), (64, -45, 0), (74, 0, 0.5), (98, 6, 4.8), (98, 42, 5.6), (98, -30, 3.0), (114, 0, 4.0), (124, 0, 1.6), (98, -47, 1.2))], 0.02)
    def body(x, y, z):
        d = o(x, y); a = np.maximum(d + 4.0, 0); f = -(4 - np.sqrt(np.maximum(16 - np.minimum(a, 4) ** 2, 0))) * 0.8; b = -15.9 - np.clip(swell(x, y), 0, 6.5); q = np.maximum(d + 10.0, 0); b = b + (10 - np.sqrt(np.maximum(100 - np.minimum(q, 10) ** 2, 0))) * 0.85
        s = np.maximum(np.maximum(d, (z - f) * 0.95), (b - z) * 0.95)
        # The face is one plate inside a rim: a hairline runs round it.
        s = cut(s, np.maximum(np.abs(d + 3.4) - 0.2, -1.2 - z), 0.08)
        s = cut(s, np.maximum(rounded2(x, y - 1.0, 155.6, 87.8, 0.9), -1.2 - z), 0.12)
        for cx, cy in STICKS: r = length(x - cx, y - cy); s = cut(s, np.maximum(r - 8.4 - 1.0 * np.clip(z + 3.4, 0, 3.4), -4.2 - z), 0.6)
        s = cut(s, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 22.6, 8.0, 1.4), rounded2(x - CROSS[0], y - CROSS[1], 8.0, 22.6, 1.4)), -3 - z), 0.25)
        for (cx, cy), r in ((CROSS, 11.9), (FACE, 14.6)): s = cut(s, np.maximum(np.abs(length(x - cx, y - cy) - r) - 0.17, -0.35 - z), 0.06)
        for dx, dy in ((0, 9), (9.1, 0), (0, -9), (-8.9, 0)): s = cut(s, np.maximum(length(x - FACE[0] - dx, y - FACE[1] - dy) - 4.75, -3 - z), 0.25)
        for cx, cy in SMALL: s = cut(s, np.maximum(length(x - cx, y - cy) - 3.45, -2.4 - z), 0.15)
        for cx, cy in ((-98.0, -25.9), (97.9, -26.3)): s = cut(s, np.maximum(np.abs(pill(x - cx, y - cy, 22.8, 8.5)) - 0.17, -0.35 - z), 0.06)
        for cx, cy in ((-103.8, -25.7), (102.3, -26.3)):
            for i in range(4): X = x - cx - (i - 1.5) * 2.6 - (0.18 if cx > 0 else -0.14) * (y - cy); s = cut(s, np.maximum(rounded2(X, y - cy, 1.35, 5.2, 0.6), -5 - z), 0.12)
        s = cut(s, fine(np.maximum(length(x - 87.4, y - 26.7) - 0.55, -2 - z)), 0.08)
        s = cut(s, fine(np.maximum(np.abs(z + 8.6) - 0.18, -(d + 0.7))), 0.07)
        for sd in (-1, 1):
            s = cut(s, np.maximum(drop(sd * x, y) - 0.45, z + 15.0), 0.3); s = cut(s, np.maximum(np.maximum(71.5 - sd * x, -(d + 3.6)), np.maximum(28 - y, np.abs(z + 7.2) - 6.3)), 0.5)
            for cx, cy in ((57, 45.2), (70, -44.5)): s = cut(s, np.maximum(length(x - sd * cx, y - cy) - 1.5, z + 13.0), 0.2)
        s = cut(s, np.maximum(rounded2(x + 2, z + 8.6, 9.6, 3.6, 1.7), y + 44), 0.2); s = cut(s, np.maximum(length(x + 24, z + 8.6) - 2.1, y + 44), 0.15)
        s = cut(s, fine(np.maximum(np.abs(rounded2(x + 62, z + 11.0, 17, 8, 1.2)) - 0.16, y + 46.5)), 0.08)
        return cut(s, np.maximum(np.maximum(np.abs(np.mod(x + 1.9, 3.8) - 1.9) - 0.75, np.abs(x) - 22), np.maximum(45 - y, np.abs(z + 9) - 2.6)), 0.15)
    def drop(x, y): return union(length((x - 89.5) / 7.0, (y + 3.5) / 9.0) * 7.0 - 7.0, length(x - 86.5, y + 7.0) - 5.0, 4.0)
    Part('body', body, (-130, -51, -23), (130, 51, 1), 'op_body', 0.55, 5200, at)
    Part('glass', lambda x, y, z: rim(rounded2(x, y - 1.0, 155.2, 87.4, 0.8), np.maximum(z + 0.02, -1.5 - z), 0.25), (-79, -45, -3), (79, 46, 1), 'op_screen', 0.45, 40, at)
    for c in STICKS:
        knob('floor', (*c, -4.6), 8.8, 1.4, 'op_face', light=30, at=at)
        def stick(x, y, z, c=c):
            q = length(x - c[0], y - c[1]); k = np.mod(np.arctan2(y - c[1], x - c[0]) * 4 / (2 * math.pi) + 0.5, 1) - 0.5; a = union(rim(q - 7.9, np.abs(z - 4.0) - 1.5, 1.2), np.maximum(q - 4.2, np.abs(z - 0) - 4.4), 1.0); a = cut(a, np.maximum(q - 6.3, 5.0 - z), 0.35); return cut(a, np.maximum(np.abs(k) * q * 1.5 - 0.25, np.maximum(6.5 - q, 4.6 - z)), 0.1)
        Part('stick', stick, (c[0] - 9, c[1] - 9, -5), (c[0] + 9, c[1] + 9, 7), 'op_stick', 0.27, 380, at)
        Part('collar', lambda x, y, z, c=c: rim(np.abs(length(x - c[0], y - c[1]) - 7.1) - 1.0, np.abs(z + 2.9) - 1.0, 0.5), (c[0] - 9, c[1] - 9, -5), (c[0] + 9, c[1] + 9, -1), 'op_collar', 0.27, 140, at)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; d = np.minimum(rounded2(X, Y, 21.8, 7.2, 1.2), rounded2(X, Y, 7.2, 21.8, 1.2)); q = np.maximum(np.abs(X), np.abs(Y)); a = rim(d, np.maximum(z - 1.1 - 0.08 * np.maximum(q - 3, 0), -3 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707; return cut(a, np.maximum(g - 0.25, np.maximum(q - 4.4, 0.6 - z)), 0.15)
    Part('cross', cross, (CROSS[0] - 12, CROSS[1] - 12, -4), (CROSS[0] + 12, CROSS[1] + 12, 3), 'op_cross', 0.25, 480, at)
    tri = drawn(lambda X, Y: np.abs(np.maximum(-Y - 0.55, np.abs(X) * 0.87 + Y * 0.5 - 0.62)) - 0.11, 3, 3, I('tri', '#9a9da8'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(tri, (CROSS[0] + dx * 7.6, CROSS[1] + dy * 7.6, 8), 3, turn=i * 90, gloss=0.5, name='mark', frame=at)
    def letter(t):
        # Cut like a stencil, as on the real keys.
        K = I('letters', '#3a3f4e')
        def paint(p):
            w = 0.62
            if t == 'Y': p.line([(-1.45, 1.75), (-0.25, 0.1)], K, w); p.line([(1.45, 1.75), (0.0, -0.35), (0.0, -1.75)], K, w)
            elif t == 'X': p.line([(-1.4, 1.75), (1.4, -1.75)], K, w); p.line([(1.4, 1.75), (0.42, 0.52)], K, w); p.line([(-0.42, -0.52), (-1.4, -1.75)], K, w)
            elif t == 'A': p.line([(-1.5, -1.75), (0.0, 1.7), (1.5, -1.75)], K, w); p.line([(-0.2, -0.55), (0.75, -0.55)], K, w)
            else: p.line([(-1.2, 1.75), (-1.2, -1.75)], K, w); p.line([(-0.35, 1.5), (0.7, 1.5), (1.15, 1.1), (1.15, 0.6), (0.7, 0.15), (-0.35, 0.15)], K, w); p.line([(0.75, 0.1), (1.25, -0.35), (1.25, -1.05), (0.8, -1.5), (-0.35, -1.5)], K, w)
        return canvas(4.6, 4.6, paint, 30)
    for (dx, dy), t in (((0, 9), 'Y'), ((9.1, 0), 'B'), ((0, -9), 'A'), ((-8.9, 0), 'X')):
        cx, cy = FACE[0] + dx, FACE[1] + dy; Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 0.2), 4.4, 5.0, 2, 0.5), length(length(x - cx, y - cy), z + 42.0) - 44.5, 0.3), (cx - 5, cy - 5, -4), (cx + 5, cy + 5, 4), 'op_' + t, 0.25, 200, at); put(letter(t), (cx, cy, 8), 4.4, gloss=0.6, name='letter', frame=at)
    def sign(i):
        K = I('signs', '#9a9da8')
        def paint(p):
            if i == 0: p.box(0, 0, 2.6, 2.6, None, K, 0.26, 0.3)
            elif i == 1: p.line([(-0.9, 1.35), (1.4, 0), (-0.9, -1.35), (-0.9, 1.35)], K, 0.26)
            elif i == 2: p.line([(0, 1.6), (1.6, 0.1), (1.05, 0.1), (1.05, -1.3), (0.35, -1.3), (0.35, -0.4), (-0.35, -0.4), (-0.35, -1.3), (-1.05, -1.3), (-1.05, 0.1), (-1.6, 0.1), (0, 1.6)], K, 0.24)
            else: p.line([(-1.2, 0.3), (-1.2, -1.2), (1.3, -1.2), (1.3, 1.2), (-0.2, 1.2)], K, 0.26); p.line([(-1.5, 0.9), (-0.2, 0.9), (-0.2, 1.7)], K, 0.26)
        return canvas(4.4, 4.4, paint, 26)
    for i, (cx, cy) in enumerate(SMALL): knob('small', (cx, cy, -0.9), 3.05, 3.2, 'op_small', e=0.35, light=90, at=at); put(sign(i), (cx, cy, 8), 4.4, gloss=0.5, name='sign', frame=at)
    for s in (-1, 1):
        def bumper(x, y, z, s=s): d = o(x, y); k = np.clip((s * x - 73) / 20, 0, 1); return both(np.maximum(d - 2.9 * k ** 0.5 * np.clip((129 - s * x) / 9, 0.15, 1) - 0.25, -(d + 2.3)), np.maximum(np.maximum(72.6 - s * x, 29.5 - y), np.maximum(z + 1.6, -8.8 - z)), 0.9)
        Part('bumper', bumper, (min(s * 71, s * 131), 27, -10), (max(s * 71, s * 131), 54, 0), 'op_key', 0.38, 460, at)
        def trigger(x, y, z, s=s): d = o(x, y); return both(np.maximum(d - 2.7 - 0.25 * np.maximum(-9.4 - z, 0), -(d + 3.2)), np.maximum(np.maximum(77.0 - s * x, 37.0 - y), np.maximum(z + 9.5, -21.0 - z + 0.5 * np.maximum(s * x - 104, 0))), 1.6)
        Part('trigger', trigger, (min(s * 75, s * 131), 34, -23), (max(s * 75, s * 131), 57, -8), 'op_key', 0.42, 520, at)
        Part('paddle', lambda x, y, z, s=s: both(drop(s * x, y), np.maximum(-21.0 + 0.006 * ((y + 3.5) ** 2) - z, z + 12), 1.4), (min(s * 76, s * 99), -16, -23), (max(s * 76, s * 99), 8, -11), 'op_back', 0.4, 260, at)
        for cx, cy in ((57, 45.2), (70, -44.5)): knob('screw', (s * cx, cy, -12.8), 1.2, 1.4, 'op_gap', e=0.3, light=30, at=at)
    for cx, w in ((36.5, 18), (60, 8)): Part('edgekey', lambda x, y, z, cx=cx, w=w: box(x, y, z, (cx, 49.2, -8.6), (w, 1.6, 3.2), 0.7), (cx - w / 2 - 2, 47, -11.5), (cx + w / 2 + 2, 51, -6), 'op_key', 0.3, 60, at)
    Part('usb', lambda x, y, z: box(x, y, z, (-2, -47.0, -8.6), (6.6, 4, 0.9), 0.2), (-7, -50, -10), (3, -44, -7), 'op_gap', 0.25, 12, at); Part('portbed', lambda x, y, z: box(x, y, z, (-12, -43.4, -8.6), (34, 1.2, 5), 0.2), (-31, -45, -12), (7, -42, -5), 'op_gap', 0.4, 12, at); Part('air', lambda x, y, z: box(x, y, z, (0, 44.4, -9), (46, 1.4, 6), 0.2), (-25, 43, -13), (25, 46, -5), 'op_gap', 0.4, 12, at)
    # The back: a lattice of short slots standing on their corners, the name pressed in small and slanted.
    def grille(X, Y):
        k = 6.2; a = (X + Y) * 0.7071; b = (X - Y) * 0.7071; A = np.abs(np.mod(a + k / 2, k) - k / 2); Bm = np.mod(b, k) - k / 2; B = np.abs(np.mod(b + k / 2, k) - k / 2); Am = np.mod(a, k) - k / 2
        d = np.minimum(rounded2(A, Bm, 1.15, 4.7, 0.55), rounded2(B, Am, 1.15, 4.7, 0.55)); return np.maximum(d, np.maximum(np.abs(Y) - 13.6, np.abs(X) + np.maximum(np.abs(Y) - 4, 0) - 62))
    put(drawn(grille, 128, 29, I('grille', '#0a0d1c')), (0, 15, -40), 128, 'down', how='sunk', deep=0.6, gloss=0.25, name='grille', frame=at)
    def ayn(p):
        K = I('maker', '#25377f'); p.line([(-8.2, -3.2), (-4.9, 3.2)], K, 0.7); p.line([(-4.2, 3.0), (-3.4, -1.0)], K, 0.7); p.line([(-1.6, 2.2), (-0.6, -0.6), (1.6, -0.6)], K, 0.7); p.line([(2.4, 2.4), (0.8, -3.4)], K, 0.7); p.line([(4.2, -1.8), (4.9, 2.2), (7.4, 2.2), (7.0, -1.8)], K, 0.7)
    put(canvas(20, 9, ayn, 26), (-6, -33, -40), 20, 'down', how='sunk', deep=0.2, gloss=0.6, name='maker', frame=at)


def stand(): cradle(257, 97, 19)
