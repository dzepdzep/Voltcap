"""
KONKR Pocket Advance (AYANEO, 2026), Navy Blue. 151.3 x 82.4 mm, 22 mm thick, about 27 with its finger keys (Notebookcheck, Time Extension). Front measured on the maker's straight picture (6.9 px per mm), edges, back and the keys
on top on Time Extension's review photos (photos looked at only). The other colours after the maker's picture. Approximate: the curve of the back, places on top and behind (+-2 mm); the small print on the back's label
is only hinted at. KONKR / POCKET ADVANCE redrawn from the pictures (Michroma for the wide letters).
"""
from kit import *

SETS = {'kpa': dict(console=('kpa_hand', 0, 0, 0), hand=(82, 22), stand='kpa_stand', pad=None, cam=(-20, 20, 1.0))}
mat('kp_body', '#4359bd', 0.45, 0.025); mat('kp_bezel', '#141416', 0.12, 0, 0.9); mat('kp_screen', '#07080b', 0.04, 0, 1.0); mat('kp_cross', '#d3d3d5', 0.45, 0.02); mat('kp_key', '#d3d3d5', 0.4, 0.015); mat('kp_side', '#d6d6d8', 0.45, 0.02); mat('kp_gap', '#101114', 0.7); mat('kp_top', '#4359bd', 0.45, 0.02)
mat('kp_small', '#d3d3d5', 0.4, 0.015); mat('kp_switch', '#d9d9db', 0.4, 0.015)
LOOKS = {
    'coral': dict(kp_body='#f08a12', kp_top='#f08a12', grooves='#c96f08', print='#3d4a6e', sink='#cf7409'),
    'grey': dict(kp_body='#9b9b9e', kp_top='#97979a', kp_cross='#3a3b3e', kp_key='#3a3b3e', kp_side='#7e7e82', kp_small='#7d7d81', kp_switch='#7e7e82', letters='#2a2b2d', grooves='#85858a', print='#3b3c40', sink='#85858a'),
    'peach': dict(kp_body='#f4b9bd', kp_top='#d96a9a', kp_cross='#dc5c93', kp_key='#dc5c93', kp_side='#d5588e', kp_small='#dc5c93', kp_switch='#d5588e', letters='#b9437a', grooves='#dd9ca2', print='#a04a6a', sink='#dd9ca2'),
    'ice': dict(kp_body=('clear', '#8d9196', '#34373b'), kp_top='#6b6e73', kp_cross='#a5a1a3', kp_key='#a5a1a3', kp_side='#8b8789', kp_small='#a5a1a3', kp_switch='#8b8789', letters='#837f81', grooves='#25272a', print='#a9abb0', sink='#25272a')}
I = wear(LOOKS)
HALF = [(0, 40.9), (26, 40.9), (34.7, 40.5), (40.5, 39.3), (47.7, 36.0), (54.9, 32.4), (63.6, 29.3), (69.4, 26.6), (72.0, 23.6), (73.5, 19.0), (74.9, 5.0), (75.4, -5.2), (75.2, -13.9), (73.5, -20.0), (69.4, -26.0), (62.9, -29.8), (54.9, -32.4), (47.7, -34.8), (37.6, -37.7), (26, -39.6), (11.6, -40.8), (0, -41.1)]
PANE = [(0, 30.4), (15, 30.3), (30, 29.9), (40.0, 29.3), (40.9, 15), (41.8, 0), (42.6, -15), (43.0, -25.2), (30, -27.2), (15, -28.2), (0, -28.4)]                     # (3 mm inside its edge: its corners are that round)
CROSS = (-58.9, 12.1); FACE = (58.1, 12.1); SLITS = ((32.5, 5), (-33.5, 5))


def both_sides(h): return h + [(-x, y) for x, y in h[-2:0:-1]]


def hand(at=None):
    o = Flat(curve(both_sides(HALF), 460, smooth=0.3), 0.2, soft=0.3); inner = Flat(both_sides(PANE), 0.15, soft=0.2); pane = lambda x, y: inner(x, y) - 3.0
    def deep(x, y):
        # Behind: a rim of 13.5 mm, and from it the back swells to a broad flat; along the foot and behind the keys on top its middle stands up steeply like a box.
        a = np.clip(-(o(x, y) + 1.5) / 17.0, 0, 1); a = a * a * (3 - 2 * a); b = np.clip(np.minimum(-(o(x, y) + np.where(y < 0, 2.0, 0.6)) / np.where(y < 0, 5.0, 2.6), np.where(y < 0, (55 - np.abs(x)) / 13.0, (47 - np.abs(x)) / 9.0)), 0, 1); b = b * b * (3 - 2 * b); return 13.0 + 9.0 * np.maximum(a, b * 0.93)
    def body(x, y, z):
        d = o(x, y); a = np.maximum(d + 3.4, 0); f = -(3.4 - np.sqrt(np.maximum(11.56 - np.minimum(a, 3.4) ** 2, 0))) * 0.9; b = -deep(x, y); q = np.maximum(d + 3.5, 0); b = b + (3.5 - np.sqrt(np.maximum(12.25 - np.minimum(q, 3.5) ** 2, 0))) * 0.9
        s = np.maximum(np.maximum(d, (z - f) * 0.92), (b - z) * 0.72)
        s = cut(s, np.maximum(pane(x, y) - 0.15, -1.2 - z), 0.3)
        s = cut(s, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 22.8, 8.4, 1.6), rounded2(x - CROSS[0], y - CROSS[1], 8.4, 22.8, 1.6)), -3 - z), 0.3)
        for cx, cy in (CROSS, FACE): s = cut(s, np.maximum(np.abs(length(x - cx, y - cy) - 12.9) - 0.2, -0.35 - z), 0.06)
        for dx, dy in ((0, 7.6), (7.7, 0), (0, -7.7), (-7.7, 0)): s = cut(s, np.maximum(length(x - FACE[0] - dx, y - FACE[1] - dy) - 4.2, -3 - z), 0.25)
        for sd in (-1, 1):
            for i, cy in enumerate((-13.5, -22.9)):
                # Small keys lying at the end of a shallow bed that carries their sign.
                X, Y = x - sd * (55.3 if sd < 0 else 55.8), y - cy - (0.9 if sd < 0 else 0); t = 0.2 if sd < 0 else 0.0; u = X * math.cos(t) + Y * math.sin(t); v = -X * math.sin(t) + Y * math.cos(t)
                s = cut(s, np.maximum(rounded2(u, v, 14.6, 5.4, 2.6), -0.7 - z), 0.4); s = cut(s, np.maximum(rounded2(u - (3.9 if sd < 0 else -3.9), v, 6.3, 4.6, 2.2), -3 - z), 0.2)
        s = cut(s, np.maximum(rounded2(x, y + 35.6, 16.8, 4.7, 0.9), -0.6 - z), 0.2)
        for i, cx in enumerate((25.3, 28.2, 31.2)): s = cut(s, np.maximum(rounded2(x - cx, y - 35.9, 1.4, 2.9, 0.68), (-2.2 if i == 2 else -0.5) - z), 0.1)
        # The hairline round its side; in the middle of the foot it steps back behind the sockets.
        k = np.clip((45 - np.abs(x)) / 1.2, 0, 1) * (y < 0); s = cut(s, fine(np.maximum(np.abs(z + 8.2 + 3.6 * k) - 0.18 - 0.35 * ((k > 0) & (k < 1)), -(d + 0.7))), 0.07)
        for sd in (-1, 1):
            # Room for the finger keys and for the ribbed strips down the sides.
            s = cut(s, np.maximum(np.maximum(40.6 - sd * x, 22.8 - y), np.maximum(-(d + 1.6), np.maximum(z + 2.9, -18.6 + 5.6 * np.clip((sd * x - 52) / 9, 0, 1) - z))), 0.25)
            s = cut(s, np.maximum(np.maximum(np.abs(y + 2.0) - 24.4, 50 - sd * x), np.maximum(-(d + 1.1), np.abs(z + 7.6) - 4.6)), 0.25)
            for cx, cy in ((46, 27), (66, -20.3)): s = cut(s, np.maximum(length(x - sd * cx, y - cy) - 1.6, z + 10.0), 0.25)
        # On top: fourteen air slots and the sunk REMAKE plate.
        s = cut(s, np.maximum(np.maximum(rounded2(np.mod(x + 10.5 + 1.05, 2.1) - 1.05, z + 13.6, 1.15, 5.4, 0.5), np.abs(x + 10.5) - 14.6), 36 - y), 0.12); s = cut(s, np.maximum(rounded2(x - 14.0, z + 13.6, 17.0, 5.0, 0.9), 39.7 - y), 0.15)
        # At the foot: speaker slots, USB-C, a pinhole, the wheel, the headphones and the card's lid.
        for cx, n in SLITS: s = cut(s, np.maximum(np.maximum(rounded2(np.mod(x - cx + 1.75, 3.5) - 1.75, z + 6.2, 1.6, 5.6, 0.75), np.abs(x - cx) - 8.6), y + 34.5), 0.12)
        s = cut(s, np.maximum(rounded2(x + 1.5, z + 6.0, 9.6, 3.5, 1.7), y + 37), 0.15); s = cut(s, fine(np.maximum(length(x + 17.5, z + 6.0) - 0.5, y + 37)), 0.05)
        s = cut(s, np.maximum(rounded2(x - 61.0, z + 5.6, 10.6, 2.6, 0.5), y + 25.0), 0.15); s = cut(s, np.maximum(length(x - 50.5, z + 6.0) - 2.1, y + 29), 0.15); s = cut(s, fine(np.maximum(np.abs(rounded2(x + 55.5, z + 6.4, 13.0, 6.6, 1.0)) - 0.2, np.maximum(y + 20, -(d + 0.8)))), 0.07)
        # The back's panel of slots: two rows are open, two only pressed in (see 'slots').
        s = cut(s, np.maximum(rounded2(x + 0.5, y - 16.5, 67.5, 22.0, 2.6), np.maximum(z + 21.7, -99 - z)), 0.3)
        for cx in (-24.0, -8.0): s = cut(s, np.maximum(rounded2(x - cx, np.mod(y - 16.5 + 1.45, 2.9) - 1.45, 14.2, 1.25, 0.5), np.maximum(np.abs(y - 16.5) - 10.1, z + 19.4)), 0.12)
        for cx in (23.0, 7.0): s = union(s, np.maximum(rounded2(x - cx, np.mod(y - 16.5 + 1.45, 2.9) - 1.45, 14.2, 1.1, 0.5), np.maximum(np.abs(y - 16.5) - 10.1, np.abs(z + 21.6) - 0.45)), 0.3)
        for sd in (-1, 1):
            X = sd * x - 57.5 + 0.17 * (4.0 - y); Y = y - 3.5; c, n_ = math.cos(0.44), math.sin(0.44); u = X * c - Y * n_; v = X * n_ + Y * c; k = np.clip(np.round(v / 4.15), -3, 3); s = np.where(s < 3, union(s, length(np.maximum(np.abs(u) - 9.0, 0), v - k * 4.15, z + deep(x, y) * 1.0 - 0.1) - 0.8, 0.5), s)
        return s
    Part('body', body, (-77, -43, -24), (77, 43, 1), 'kp_body', 0.48, 5600, at)
    Part('bezel', lambda x, y, z: rim(pane(x, y) + 0.1, np.maximum(z + 0.15, -1.5 - z), 0.25), (-48, -33, -3), (48, 35, 1), 'kp_bezel', 0.4, 120, at); Part('screen', lambda x, y, z: np.maximum(rounded2(x + 0.3, y - 2.9, 74.0, 49.3, 0.3), np.abs(z + 0.4) - 0.31), (-39, -24, -2), (39, 29, 1), 'kp_screen', 0.3, 30, at)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; d = np.minimum(rounded2(X, Y, 21.6, 7.3, 1.2), rounded2(X, Y, 7.3, 21.6, 1.2)); q = np.maximum(np.abs(X), np.abs(Y)); a = rim(d, np.maximum(z - 1.9 - 0.06 * np.maximum(q - 3, 0), -3 - z), 0.8); return cut(a, length(X, Y, z - 8.6) - 6.9, 0.3)
    Part('cross', cross, (CROSS[0] - 12, CROSS[1] - 12, -4), (CROSS[0] + 12, CROSS[1] + 12, 4), 'kp_cross', 0.25, 460, at)
    arrow = drawn(lambda X, Y: np.minimum(np.abs(np.maximum(-Y - 0.1, np.abs(X) * 0.8 + Y * 0.6 - 0.8)) - 0.11, np.maximum(np.abs(Y + 0.75) - 0.12, np.abs(X) - 0.85)), 3.4, 3.4, I('letters', '#a9a9ad'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(arrow, (CROSS[0] + dx * 7.6, CROSS[1] + dy * 7.6, 8), 3.2, turn=i * 90, how='sunk', deep=0.15, gloss=0.5, name='mark', frame=at)
    for (dx, dy), t in (((0, 7.6), 'X'), ((7.7, 0), 'A'), ((0, -7.7), 'B'), ((-7.7, 0), 'Y')):
        cx, cy = FACE[0] + dx, FACE[1] + dy; Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 0.2), 3.8, 5.0, 2, 0.5), length(length(x - cx, y - cy), z + 26.0) - 28.5, 0.3), (cx - 4.5, cy - 4.5, -4), (cx + 4.5, cy + 4.5, 4), 'kp_key', 0.24, 200, at); w = words(t, 'jostl', I('letters', '#a9a9ad')); put(w, (cx, cy, 8), 3.5 * w.shape[1] / w.shape[0], how='sunk', deep=0.14, gloss=0.5, name='letter', frame=at)
    for sd in (-1, 1):
        for i, cy in enumerate((-13.5, -22.9)):
            t = 0.2 if sd < 0 else 0.0; X0 = sd * (55.3 if sd < 0 else 55.8); Y0 = cy + (0.9 if sd < 0 else 0); kx, ky = X0 - sd * 3.9 * math.cos(t), Y0 - sd * 3.9 * math.sin(t); wx, wy = X0 + sd * 2.9 * math.cos(t), Y0 + sd * 2.9 * math.sin(t)
            Part('pill', lambda x, y, z, kx=kx, ky=ky, t=t: rim(rounded2((x - kx) * math.cos(t) + (y - ky) * math.sin(t), -(x - kx) * math.sin(t) + (y - ky) * math.cos(t), 5.9, 4.2, 2.0), np.maximum(z - 1.1, -3 - z), 0.6), (kx - 4, ky - 3.5, -4), (kx + 4, ky + 3.5, 2), 'kp_small', 0.24, 150, at)
            if sd < 0 or i == 0: w = words(('ST', 'SE')[i] if sd < 0 else 'K', 'mich', I('grooves', '#3a4ea8')); put(w, (wx, wy, 8), 2.3 * w.shape[1] / w.shape[0], turn=math.degrees(t), how='sunk', deep=0.15, gloss=0.5, name='letter', frame=at)
            else: put(drawn(lambda X, Y: np.maximum(np.abs(np.abs(Y) - 0.75) - 0.24, np.abs(X) - 1.5), 4, 3, I('grooves', '#3a4ea8')), (wx, wy, 8), 4, how='sunk', deep=0.15, gloss=0.5, name='letter', frame=at)
    def konkr(C, t):
        # Square, heavy letters: the K's with their leg cut free.
        def paint(p):
            L = lambda x, y, w, h: p.box(x, y, w, h, C)
            def K(x): L(x - 1.05, 0, 0.9, 3.0); p.line([(x - 0.35, -0.1), (x + 1.0, 1.35)], C, 0.62); p.line([(x - 0.1, 0.15), (x + 1.05, -1.35)], C, 0.62)
            K(-6.0); L(-3.9, 0, 0.8, 3.0); L(-2.1, 0, 0.8, 3.0); L(-3.0, 1.15, 2.6, 0.7); L(-3.0, -1.15, 2.6, 0.7); L(-0.95, 0, 0.8, 3.0); L(0.95, 0, 0.8, 3.0); p.line([(-0.9, 1.2), (0.9, -1.2)], C, 0.75); K(3.2); L(5.4, 0, 0.8, 3.0); L(6.2, 1.15, 2.2, 0.7); L(7.0, 0.6, 0.75, 1.6); L(6.2, -0.1, 2.0, 0.65); p.line([(6.1, -0.2), (7.1, -1.4)], C, 0.7)
        return canvas(16.4, 4.2, paint, 40)
    put(konkr(I('sink', '#3d52b2'), 0), (-0.2, -35.6, 8), 15.0, how='raised', deep=0.3, gloss=0.5, name='badge', frame=at)
    # Printed under the screen: the name and three lines running out to the left.
    w = words('POCKET  \u039bDV\u039bNCE' if False else 'POCKET ADVANCE', 'mich', '#9fa0a4'); put(w, (19.0, -26.2, 8), 34.0, gloss=0.5, name='printed', frame=at); put(drawn(lambda X, Y: np.minimum(np.minimum(np.maximum(np.abs(Y - 0.75) - 0.15, np.abs(X) - 18.3), np.maximum(np.abs(Y) - 0.15, np.abs(X - 3.0) - 15.3)), np.maximum(np.abs(Y + 0.75) - 0.15, np.abs(X - 6.6) - 11.7)), 37, 2, '#9fa0a4'), (-19.0, -26.2, 8), 37, gloss=0.5, name='printed', frame=at)
    for sd in (-1, 1):
        def shoulder(x, y, z, sd=sd):
            # Tall at its inner end, its lower edge swinging up to a slim tail round the corner.
            d = o(x, y); k = np.clip((sd * x - 52) / 9, 0, 1); k = k * k * (3 - 2 * k); u = np.clip((sd * x - 41) / 6, 0, 1); return both(np.maximum(d - 1.2 - 1.9 * np.sqrt(u) * np.clip((74 - sd * x) / 14, 0.15, 1), -(d + 1.5)), np.maximum(np.maximum(41.0 - sd * x, 23.2 - y), np.maximum(z + 3.3, -18.2 + 5.6 * k - z)), 1.0)
        Part('shoulder', shoulder, (min(sd * 39, sd * 79), 21, -20), (max(sd * 39, sd * 79), 44, -2), 'kp_side', 0.34, 560, at); w = words(('R' if sd > 0 else 'L') + '1', 'jostl', I('letters', '#a9a9ad')); put(w, (sd * 46.5, 90, -5.6), 3.2, 'back', how='sunk', deep=0.14, gloss=0.5, name='letter', frame=at)
        def strip(x, y, z, sd=sd): d = o(x, y); g = np.abs(np.mod(z + 7.6 + 1.1, 2.2) - 1.1); return both(np.maximum(d - 0.9 + 0.35 * np.clip(1 - g / 0.35, 0, 1) * (np.abs(z + 7.6) < 2.6) * (np.abs(y + 2) < 21.6), -(d + 1.0)), np.maximum(np.maximum(np.abs(y + 2.0) - 24.0, 50 - sd * x), np.abs(z + 7.6) - 4.2), 0.8)
        Part('strip', strip, (min(sd * 50, sd * 78), -28, -13), (max(sd * 50, sd * 78), 24, -2), 'kp_side', 0.3, 520, at)
        for cx, cy in ((46, 27), (66, -20.3)): knob('screw', (sd * cx, cy, -9.6), 1.35, 1.6, 'kp_gap', e=0.3, light=30, at=at)
        # Keys on top: R2 towards the front, RC towards the back.
        for cx, z, w, h, t in ((32.0, -5.6, 11.4, 6.6, '2'), (32.5, -13.8, 11.0, 4.6, 'C')):
            Part('topkey', lambda x, y, z_, cx=cx, z=z, w=w, h=h, sd=sd: both(rounded2(x - sd * cx, z_ - z, w, h, 1.6), np.abs(o(x, y)) - 1.35, 0.9), (sd * cx - w / 2 - 1, 36, z - h / 2 - 1), (sd * cx + w / 2 + 1, 44, z + h / 2 + 1), 'kp_top', 0.3, 150, at); g = words(('R' if sd > 0 else 'L') + t, 'jostl', I('grooves', '#3a4ea8')); put(g, (sd * cx - 2.6, 90, z), 3.2, 'back', how='sunk', deep=0.12, gloss=0.5, name='letter', frame=at)
    knob('topbutton', (-18.8, 41.2, -5.8), 2.9, 2.6, 'kp_top', 1, 1.0, light=120, at=at); Part('switch', lambda x, y, z: both(rounded2(x - 17.8, z + 5.6, 11.2, 5.0, 2.4), np.abs(y - 41.3) - 1.3, 0.7), (11, 39, -9), (25, 44, -2), 'kp_switch', 0.27, 140, at)
    put(drawn(lambda X, Y: np.minimum(np.maximum(np.abs(np.mod(X - 1.9 + 0.65, 1.3) - 0.65) - 0.2, np.maximum(np.abs(X - 1.9) - 1.7, np.abs(Y) - 1.2)), np.abs(length(X + 2.9, Y) - 1.0) - 0.14), 11, 4.4, I('letters', '#a9a9ad')), (17.8, 90, -5.6), 11, 'back', how='sunk', deep=0.2, gloss=0.5, name='mark', frame=at)
    w = words('REMAKE', 'mich', I('sink', '#3d52b2')); put(w, (14.0, 90, -13.6), 14.0, 'back', how='raised', deep=0.3, gloss=0.5, name='badge', frame=at); Part('air', lambda x, y, z: box(x, y, z, (-10.5, 36.4, -13.6), (31, 1, 5.2), 0.2), (-27, 35, -18), (6, 38, -9), 'kp_gap', 0.4, 12, at)
    def wheel(x, y, z): q = length(x - 61.0, y + 25.6); return np.maximum(q - 5.3 - (0.18 * np.sin(np.arctan2(y + 25.6, x - 61.0) * 46) if not MODE['plain'] else 0), np.abs(z + 5.6) - 0.95)
    Part('wheel', wheel, (54, -33, -8), (68, -18, -3), 'kp_gap', 0.25, 120, at); Part('portbed', lambda x, y, z: box(x, y, z, (-1.5, -36.6, -6.0), (13, 1.2, 5), 0.2), (-9, -38, -9.5), (6, -35, -2.5), 'kp_gap', 0.4, 12, at); Part('usb', lambda x, y, z: box(x, y, z, (-1.5, -39, -6.0), (6.6, 4, 0.9), 0.2), (-6, -42, -7.5), (3, -36, -4.5), 'kp_gap', 0.25, 12, at)
    for cx, n in SLITS: Part('speaker', lambda x, y, z, cx=cx: box(x, y, z, (cx, -34.2, -6.2), (19, 1, 7), 0.2), (cx - 11, -36, -11), (cx + 11, -33, -2), 'kp_gap', 0.4, 12, at)
    Part('inside', lambda x, y, z: box(x, y, z, (-16.0, 16.5, -19.1), (32, 21, 0.9), 0.1), (-34, 4, -20.5), (2, 29, -18), 'kp_gap', 0.4, 12, at)
    put(konkr(I('sink', '#3d52b2'), 0), (0.0, -3.0, -40), 18.0, 'down', how='raised', deep=0.35, gloss=0.5, name='badge', frame=at)
    def label(p):
        C = I('print', '#aab4dc'); L = lambda x, y, w, h=0.32: p.box(x, y, w, h, C)
        for y, a, b in ((4.6, -12, 6), (3.1, -12, 2), (1.6, -12, 4), (4.6, 16, 32), (3.1, 16, 30), (1.6, 16, 26)):
            x = a
            for n, w in enumerate((2.4, 1.6, 3.1, 1.9, 2.6, 2.2, 3.0)):
                if x + w > b + 4: break
                L(x + w / 2, y, w); x += w + 0.7
        for x, w in ((-9, 7.0), (4.4, 6.4), (18.5, 5.0), (26.5, 8.0)): p.box(x, -2.4, w, 2.4, C, r=0.5)
        for x, y, n in ((-31.5, -3.0, 5), (-18, -4.4, 4), (-2, -5.4, 4), (9, -5.6, 6), (13.6, 2.0, 3), (31, 5.0, 3), (22, -5.8, 3)):
            for i in range(n): p.box(x, y - i * 0.45 + 0.9, (n - abs(i - n * 0.6)) * 0.62, 0.46, C)
        p.box(0, 0, 69.4, 15.4, None, I('sink', '#3d52b2'), 0.22, 1.2)
    put(canvas(70, 16, label, 24), (0.3, -19.6, -40), 70, 'down', gloss=0.55, name='print', frame=at); w = words('POCKET\nADVANCE', 'mich', I('print', '#aab4dc')); put(w, (25.2, -16.4, -40), 15.0, 'down', gloss=0.55, name='print', frame=at); put(konkr(I('print', '#aab4dc'), 0), (29.0, -13.4, -40), 6.5, 'down', gloss=0.55, name='print', frame=at)


def stand(): cradle(151, 82, 22)
