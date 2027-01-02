"""
Retroid Pocket Nova (2026), 16 Bit: off-white, grey cross and sticks, four coloured keys. 169.9 x 84.1 x 15.6 mm (Retro Handhelds). Front measured on the maker's straight picture (9.6 px per mm; its 4.5 inch 4:3 screen
sits in a pane of 96.6 x 76), thickness, flare and triggers on the maker's side picture, back, top and foot on DROIX' review photos (photos looked at only). See-through colours: what lies inside is drawn freely.
Approximate: the back's places (+-3 mm), how the slots behind are spread. RETROID / pocket redrawn from the back's picture.
"""
from kit import *

SETS = {'nova': dict(console=('nova_hand', 0, 0, 0), hand=(84, 16), stand='nova_stand', pad=None, cam=(-20, 20, 1.0))}
mat('nv_body', '#e9e1dc', 0.45, 0.025); mat('nv_glass', '#8d9298', 0.08, 0, 1.0); mat('nv_screen', '#07080b', 0.04, 0, 1.0); mat('nv_cross', '#5c5f63', 0.45, 0.02); mat('nv_left', '#7e8287', 0.5, 0.02); mat('nv_right', '#7e8287', 0.5, 0.02)
mat('nv_ring', '#f2f1ff', 0.3, 0, 0.5, 0, 0.35); mat('nv_well', '#d9d2ce', 0.4, 0.02); mat('nv_small', '#e2dad6', 0.4, 0.015); mat('nv_top', '#e0d9d4', 0.45, 0.02); mat('nv_shoulder', '#e6deda', 0.45, 0.025); mat('nv_gap', '#101114', 0.7)
mat('nv_X', '#2450d0', 0.2, 0, 0.8); mat('nv_Y', '#22a53a', 0.2, 0, 0.8); mat('nv_A', '#d22730', 0.2, 0, 0.8); mat('nv_B', '#f2b90c', 0.2, 0, 0.8)
K = '#1b1c1e'
def clear(edge, deep, key, ink, well): return dict(nv_body=('clear', edge, deep), nv_glass='#0a0b0e', nv_cross=(key, 0.16, 0, 0.8), nv_left=K, nv_right=K, nv_well=well, nv_small=(key, 0.16, 0, 0.8), nv_top='#191a1c', nv_shoulder='#191a1c', nv_X=(key, 0.14, 0, 0.9), nv_Y=(key, 0.14, 0, 0.9), nv_A=(key, 0.14, 0, 0.9), nv_B=(key, 0.14, 0, 0.9), letters=ink, tri=ink, signs=ink, maker=ink)


LOOKS = {
    'black': dict(nv_body='#232426', nv_glass='#0a0b0d', nv_cross=K, nv_left=K, nv_right=K, nv_well='#17181a', nv_small='#202123', nv_top='#1e1f21', nv_shoulder='#1b1c1e', nv_X=K, nv_Y=K, nv_A=K, nv_B=K, letters='#d8dadc', tri='#0b0c0d', signs='#606368', maker='#0f1011'),
    'gc': dict(nv_body='#453a9e', nv_glass='#0a0b0d', nv_cross='#c9cbd2', nv_left='#dcdde2', nv_right='#f0b60e', nv_well='#372e86', nv_small='#4a3fa6', nv_top='#43389a', nv_shoulder='#43389a', nv_X='#d6d8dd', nv_Y='#d6d8dd', nv_A='#159a72', nv_B='#cf2131', letters='#f4f4f6', LX='#85878f', LY='#85878f', signs='#8d85cc', maker='#332a7e'),
    'crystal': clear('#eceef0', '#77797d', '#c6c8cb', '#3b3d41', '#5b5d61'), 'watermelon': clear('#ff7a76', '#8f4647', '#e88f8d', '#7c2b2d', '#743a3b'),
    'purple': clear('#a78cd8', '#4a3f5c', '#b79be6', '#4f3b78', '#3c3349'), 'ice': clear('#4fc9d6', '#33727c', '#7ed3dc', '#185b66', '#2b5d66')}
I = wear(LOOKS)
HALF = [(0, 41.6), (30, 41.6), (50, 41.6), (61, 41.5), (69, 40.9), (76, 38.0), (79.5, 35.0), (81.8, 32.0), (83.2, 29.0), (84.0, 26.0), (84.4, 22.0), (84.6, 12), (84.8, 0)]
STICKS = ((-62.1, -11.0), (61.8, -11.0)); CROSS = (-65.4, 16.8); FACE = (65.0, 16.7); SMALL = ((-53.5, 30.5), (53.3, 30.5), (-53.5, -30.2), (53.3, -30.2)); KEYS = ((-41.4, 6.8), (13.1, 20.4), (31.4, 9.7), (41.3, 6.6))


def hand(at=None):
    half = HALF + [(x, -y) for x, y in HALF[-2::-1]]; o = Flat(curve(half + [(-x, y) for x, y in half[-2:0:-1]], 460, smooth=0.2), 0.2, soft=0.3)
    def flare(x, y):
        # Behind, the two upper corners swell for the fingers; above them sit the triggers.
        q = np.clip(1.28 - length(np.abs(x) - 72, np.minimum(y - 31, 0) * 1.02) / 27.0, 0, 1); return 9.2 * q * q * (3 - 2 * q)
    def body(x, y, z):
        d = o(x, y); a = np.maximum(d + 2.6, 0); f = -(2.6 - np.sqrt(np.maximum(6.76 - np.minimum(a, 2.6) ** 2, 0))) * 0.85; b = -15.6 - flare(x, y); q = np.maximum(d + 7.0, 0); b = b + (7 - np.sqrt(np.maximum(49 - np.minimum(q, 7) ** 2, 0))) * 0.85
        s = np.maximum(np.maximum(d, (z - f) * 0.95), (b - z) * 0.9)
        s = cut(s, np.maximum(rounded2(x, y + 0.4, 97.1, 76.5, 2.0), -1.2 - z), 0.12)
        for cx, cy in STICKS: r = length(x - cx, y - cy); s = cut(s, np.maximum(r - 8.6 - 1.5 * np.clip(z + 3.2, 0, 3.2) / 3.2, -4.6 - z), 0.35)
        s = cut(s, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 20.3, 8.2, 1.8), rounded2(x - CROSS[0], y - CROSS[1], 8.2, 20.3, 1.8)), -3 - z), 0.25)
        s = cut(s, np.maximum(np.abs(length(x - CROSS[0], y - CROSS[1]) - 11.9) - 0.2, -0.35 - z), 0.06)
        for dx, dy in ((0, 8.2), (8.1, 0), (0, -8.6), (-8.3, 0)): s = cut(s, np.maximum(length(x - FACE[0] - dx, y - FACE[1] - dy) - 4.15, -3 - z), 0.25)
        for cx, cy in SMALL: s = cut(s, np.maximum(length(x - cx, y - cy) - 2.15, -2.4 - z), 0.12)
        for sd in (-1, 1):
            for i in range(4): X = x - sd * 63.9 - (i - 1.5) * 3.2; Y = y + 30.1; a = 0.62 * sd; u = X * math.cos(a) - Y * math.sin(a); v = X * math.sin(a) + Y * math.cos(a); s = cut(s, np.maximum(rounded2(u, v, 1.3, 4.4, 0.62), -5 - z), 0.1)
        # The hairline round its side; over the middle of the top and the foot it steps back behind the keys and sockets.
        k = np.clip((np.where(y > 0, 52.5, 66) - np.abs(x)) / 2.5, 0, 1); s = cut(s, fine(np.maximum(np.abs(z + 9.5 + 4.0 * k) - 0.17 - 0.16 * ((k > 0) & (k < 1)), -(d + 0.6))), 0.06)
        # Room for the finger keys.
        s = cut(s, np.maximum(np.maximum(53.3 - np.abs(x), 29.6 - y), np.maximum(z + 4.0, -(d + 3.0) - 0 * z)), 0.25); s = cut(s, np.maximum(np.maximum(53.3 - np.abs(x), 27.6 - y + 0.06 * np.maximum(np.abs(x) - 60, 0)), z + 9.0), 0.35)
        for cx, w in KEYS: s = cut(s, np.maximum(rounded2(x - cx, z + 6.8, w + 0.5, 4.7, 1.3), 39.5 - y), 0.12)
        s = cut(s, np.maximum(np.maximum(rounded2(np.mod(x + 18.5 + 2.1, 4.2) - 2.1, z + 6.8, 2.1, 5.0, 1.0), np.abs(x + 18.5) - 18.2), 37.0 - y), 0.15)
        s = cut(s, np.maximum(rounded2(x + 4.0, z + 6.8, 9.6, 3.5, 1.7), y + 36), 0.15); s = cut(s, np.maximum(length(x + 14.5, z + 6.8) - 2.1, y + 36), 0.15); s = cut(s, np.maximum(rounded2(x + 31.5, z + 6.6, 18.0, 5.2, 1.5), y + 40.4), 0.1)
        for sd in (-1, 1):
            for cx, cy in ((48.3, 31), (55, -33)): s = cut(s, np.maximum(length(x - sd * cx, y - cy) - 1.5, z + 12.6), 0.2)
        return s
    Part('body', body, (-87, -43, -26), (87, 43, 1), 'nv_body', 0.5, 5200, at)
    Part('glass', lambda x, y, z: rim(rounded2(x, y + 0.4, 96.6, 76.0, 1.8), np.maximum(z - 0.1, -1.4 - z), 0.25), (-50, -40, -3), (50, 39, 1), 'nv_glass', 0.4, 60, at); Part('screen', lambda x, y, z: np.maximum(rounded2(x, y + 0.4, 91.4, 68.6, 0.6), np.abs(z + 0.2) - 0.36), (-47, -36, -2), (47, 36, 1), 'nv_screen', 0.3, 30, at)
    for c, m in zip(STICKS, ('nv_left', 'nv_right')):
        knob('floor', (*c, -5.0), 8.9, 1.4, 'nv_gap', light=30, at=at); Part('ring', lambda x, y, z, c=c: rim(np.abs(length(x - c[0], y - c[1]) - 7.55) - 0.62, np.abs(z + 2.4) - 1.9, 0.3), (c[0] - 9, c[1] - 9, -5), (c[0] + 9, c[1] + 9, 0.5), 'nv_ring', 0.25, 160, at)
        Part('well', lambda x, y, z, c=c: rim(np.abs(length(x - c[0], y - c[1]) - 8.9) - 0.55, np.abs(z + 2.3) - 1.9, 0.3), (c[0] - 10, c[1] - 10, -5), (c[0] + 10, c[1] + 10, 0.5), 'nv_well', 0.25, 160, at)
        def stick(x, y, z, c=c):
            q = length(x - c[0], y - c[1]); w = np.arctan2(y - c[1], x - c[0]); g = 0.16 * np.abs(np.sin(w * 26 + z * 2.4)) * np.abs(np.sin(w * 26 - z * 2.4)) if not MODE['plain'] else 0.0
            a = union(rim(q - 6.55 - g, np.abs(z - 4.6) - 1.5, 1.0), np.maximum(q - 3.6, np.abs(z - 0.2) - 4.6), 1.0); return cut(a, np.maximum(q - 5.2, 5.5 - z + 0.02 * (q * q - 27)), 0.3)
        Part('stick', stick, (c[0] - 8, c[1] - 8, -5), (c[0] + 8, c[1] + 8, 7.5), m, 0.22, 420, at)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; d = np.minimum(rounded2(X, Y, 19.4, 7.2, 1.4), rounded2(X, Y, 7.2, 19.4, 1.4)); q = np.maximum(np.abs(X), np.abs(Y)); a = rim(d, np.maximum(z - 1.5 - 0.07 * np.maximum(q - 3, 0), -3 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707
        return cut(a, np.maximum(np.minimum(np.abs(g - 0.55) - 0.22, 9), np.maximum(q - 4.0, 1.25 - z)), 0.1)
    Part('cross', cross, (CROSS[0] - 11, CROSS[1] - 11, -4), (CROSS[0] + 11, CROSS[1] + 11, 3), 'nv_cross', 0.22, 480, at)
    tri = drawn(lambda X, Y: np.maximum(-Y - 0.62, np.abs(X) * 0.87 + Y * 0.5 - 0.62), 3, 3, I('tri', '#2f3134'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(tri, (CROSS[0] + dx * 6.8, CROSS[1] + dy * 6.8, 8), 2.9, turn=i * 90, gloss=0.5, name='mark', frame=at)
    for (dx, dy), t in (((0, 8.2), 'X'), ((8.1, 0), 'A'), ((0, -8.6), 'B'), ((-8.3, 0), 'Y')):
        cx, cy = FACE[0] + dx, FACE[1] + dy; Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 0.0), 3.75, 5.2, 2, 0.5), length(length(x - cx, y - cy), z + 26.0) - 28.4, 0.3), (cx - 4.5, cy - 4.5, -4), (cx + 4.5, cy + 4.5, 4), 'nv_' + t, 0.22, 200, at); w = words(t, 'helvb', I('L' + t, I('letters', '#f3f3f3'))); put(w, (cx, cy, 8), 3.1 * w.shape[1] / w.shape[0], gloss=0.6, name='letter', frame=at)
    def sign(i):
        C = I('signs', '#8f8a87')
        def paint(p):
            if i == 0: p.box(0, 0, 1.5, 1.5, None, C, 0.22, 0.2)
            elif i == 1: p.line([(-0.55, 0.9), (0.95, 0), (-0.55, -0.9), (-0.55, 0.9)], C, 0.2)
            elif i == 2: p.line([(0, 1.05), (1.05, 0.1), (0.7, 0.1), (0.7, -0.85), (-0.7, -0.85), (-0.7, 0.1), (-1.05, 0.1), (0, 1.05)], C, 0.2)
            else: t = np.radians(np.arange(-100, 91, 15)); p.line([(0.2 + 0.62 * math.cos(a), -0.05 + 0.62 * math.sin(a)) for a in t[::-1]][::-1] + [(-0.9, 0.57)], C, 0.2); p.line([(-0.45, 1.0), (-0.95, 0.57), (-0.45, 0.14)], C, 0.2)
        return canvas(3.0, 3.0, paint, 30)
    for i, (cx, cy) in enumerate(SMALL): knob('small', (cx, cy, -0.9), 1.85, 3.0, 'nv_small', e=0.3, light=80, at=at); put(sign(i), (cx, cy, 8), 3.0, gloss=0.5, name='sign', frame=at)
    for s in (-1, 1):
        def bumper(x, y, z, s=s): d = o(x, y); k = np.clip((s * x - 53.6) / 8, 0.25, 1); return both(np.maximum(d - 1.25 * k, -(d + 2.7)), np.maximum(np.maximum(53.7 - s * x, 22.6 - y), np.maximum(z + 4.3, -8.7 - z)), 0.7)
        Part('bumper', bumper, (min(s * 52, s * 88), 21, -10), (max(s * 52, s * 88), 45, -3), 'nv_shoulder', 0.35, 420, at)
        def trigger(x, y, z, s=s):
            # Seen from the side a hollow curve runs from the bumper's edge back to a lip.
            d = o(x, y); u = np.clip((-9.2 - z) / 15.0, 0, 1.05); top = -1.2 + 5.6 * np.sin(np.minimum(u, 1) * math.pi * 0.62) ** 1.4 - 1.4 * u ** 6; low = np.maximum(-z - 24.2 + 0.016 * np.maximum(70 - s * x, 0) ** 2 + 0.03 * np.maximum(s * x - 74, 0) ** 2, z + 9.3); return both(np.maximum(d + top, -(d + 13)), np.maximum(np.maximum(54.0 - s * x, 28.2 - y), low), 0.9)
        Part('trigger', trigger, (min(s * 52, s * 88), 26, -26), (max(s * 52, s * 88), 45, -8), 'nv_shoulder', 0.42, 560, at)
        for t, z, w in (('1', -6.5, 3.4), ('2', -14.5, 3.8)): g = words(('R' if s > 0 else 'L') + t, 'inter', I('signs', '#8f8a87')); put(g, (s * 64.5, 90, z), w, 'back', gloss=0.5, name='word', frame=at)
        for cx, cy in ((48.3, 31), (55, -33)): knob('screw', (s * cx, cy, -12.6), 1.2, 1.4, 'nv_gap', e=0.3, light=30, at=at)
    for cx, w in KEYS: Part('edgekey', lambda x, y, z, cx=cx, w=w: rim(rounded2(x - cx, z + 6.8, w, 4.2, 1.1), np.abs(y - 40.2) - 1.75, 0.4), (cx - w / 2 - 1, 37.5, -10), (cx + w / 2 + 1, 43, -3.5), 'nv_top', 0.28, 80, at)
    Part('air', lambda x, y, z: box(x, y, z, (-18.5, 37.2, -6.8), (37, 1, 5.6), 0.2), (-38, 36, -10.5), (1, 38.5, -3.5), 'nv_gap', 0.4, 12, at)
    Part('cover', lambda x, y, z: rim(rounded2(x + 31.5, z + 6.6, 17.5, 4.7, 1.3), np.abs(y + 40.7) - 0.72, 0.15), (-42, -42, -10), (-21, -39, -3), 'nv_body', 0.3, 60, at); k = words('TF CARD', 'inter', I('signs', '#8f8a87')); put(k, (-31.5, -90, -6.6), 11.5, 'front', gloss=0.5, name='word', frame=at)
    Part('portbed', lambda x, y, z: box(x, y, z, (-9, -35.6, -6.8), (22, 1.2, 5), 0.2), (-22, -37, -10), (4, -34, -3), 'nv_gap', 0.4, 12, at); Part('usb', lambda x, y, z: box(x, y, z, (-4, -38.6, -6.8), (6.6, 4, 0.9), 0.2), (-8.5, -41.5, -8), (0.5, -36, -5.5), 'nv_gap', 0.25, 12, at)
    # The back: seven columns of four pairs of leaning slots, and the name.
    def grille(X, Y):
        # (Seen from behind: X runs to the right there.)
        d = np.full_like(X, 9.0)
        for cx, cy, w in ((-0.9, -0.85, 7.8), (0.9, 0.85, 6.5)):
            i = np.clip(np.round((X - cx) / 7.25), -3, 3); j = np.clip(np.round((Y - cy) / 6.6 - 0.5) + 0.5, -1.5, 1.5); p = X - cx - i * 7.25; q = Y - cy - j * 6.6; d = np.minimum(d, rounded2((p - q) * 0.7071, (p + q) * 0.7071, w, 0.95, 0.45))
        return d
    put(drawn(grille, 54, 32, I('grille', '#0b0c0e')), (-20, 2.0, -40), 54, 'down', how='sunk', deep=0.6, gloss=0.25, name='grille', frame=at)
    def retroid(p):
        C = I('maker', '#cfc7c2'); w = 1.05; sl = 0.14; L = lambda pts, t=w: p.line([(x + y * sl, y) for x, y in pts], C, t)
        def R(x): L([(x, -2.4), (x, 2.4)]); t = np.radians(np.arange(-90, 91, 15)); L([(x, 2.3)] + [(x + 1.0 + 1.25 * math.cos(a), 1.05 + 1.25 * math.sin(a)) for a in t[::-1]] + [(x, -0.2)]); L([(x + 1.0, -0.2), (x + 2.3, -2.4)])
        R(-11.6); L([(-8.0, -2.4), (-8.0, 1.0)])
        for y in (1.0, -0.7, -2.4): L([(-8.0, y), (-6.4, y)], 0.8)
        L([(-8.3, 2.35), (-3.6, 2.35)]); L([(-4.9, 2.3), (-4.9, -2.4)]); R(-2.6); t = np.radians(np.arange(0, 361, 12)); L([(2.9 + 1.95 * math.cos(a), 1.95 * math.sin(a)) for a in t], 1.15); L([(6.0, -2.4), (6.0, 2.4)]); t = np.radians(np.arange(-90, 91, 12)); L([(7.9, 2.0)] + [(8.3 + 1.9 * math.cos(a), 2.0 * math.sin(a)) for a in t[::-1]] + [(7.9, -2.0), (7.9, 2.0)], 1.1)
        p.box(15.9, 1.4, 8.8, 2.7, None, C, 0.35, 0.3); p.sign(words('pocket', 'jost', C), 15.9, 1.35, 7.8)
    put(canvas(42, 7, retroid, 26), (30.5, 2.5, -40), 42, 'down', how='sunk', deep=0.2, gloss=0.6, name='maker', frame=at)


def stand(): cradle(170, 84, 16)
