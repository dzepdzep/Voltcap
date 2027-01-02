"""
AYN Thor (2025), light grey with coloured keys, open. 150 x 94 x 25.6 mm closed, 177 open (measured drawing in Retro Handhelds' preorder article). Both halves measured on Retro Dodo's straight
picture (8.98 px per mm: the 3.92 inch screen comes out at 75.1 x 65.4, the 6 inch one fits), back, hinge and shoulder keys on its other pictures, front edge on the maker's drawing. Photos looked at only.
Approximate: the depth of the stick wells, how round the back is, the order of the small sockets' sizes in the front edge. The maker's name is redrawn from the photos.
"""
from kit import *
import nds

SETS = {'thor': dict(console=('thor_console', 0, 0, -12), pad=None, cam=(-8, 34, 1.0))}
mat('th_case', '#d3d5d4', 0.42, 0.02); mat('th_glass', '#050608', 0.05, 0, 1.0); mat('th_lcd', '#0b0e14', 0.04, 0, 1.0); mat('th_deep', '#0b0c0d', 0.75); mat('th_pad', '#3b3e42', 0.45, 0.02); mat('th_stick', '#4c525b', 0.5, 0.02); mat('th_grip', '#3a3e45', 0.75, 0.06)
mat('th_glow', '#f6d9c4', 0.35, 0, 0.2, 0, 0.35); mat('th_plate', '#54585c', 0.4, 0.02); mat('th_red', '#b91c36', 0.16, 0, 0.8); mat('th_blue', '#1f4ca6', 0.16, 0, 0.8); mat('th_green', '#0f8759', 0.16, 0, 0.8); mat('th_yellow', '#eab02c', 0.16, 0, 0.8); mat('th_screw', '#2b2d30', 0.4, 0, 0, 1)
LOOKS = {
    'black': dict(th_case='#1d1e20', th_pad='#1a1b1d', th_stick='#26272a', th_grip='#1b1c1e', th_glow='#f3e6cf', th_plate='#2a2b2e', th_red='#1f2022', th_blue='#1f2022', th_green='#1f2022', th_yellow='#1f2022', lines='#131415', maker='#2b2d2f', marks='#55585c', signs='#63666a', letters='#d6d7d8', name='#5d6064', words='#4c4f53', edge='#5d6064'),
    'white': dict(th_case='#eceeee', th_pad='#eef0f0', th_glow='#7ff3ee', th_plate='#a9abad', th_red='#eef0f0', th_blue='#eef0f0', th_green='#eef0f0', th_yellow='#eef0f0', lines='#cfd1d1', maker='#dddfdf', marks='#b9bcbe', signs='#b4b7b9', letters='#a4a7aa', name='#d9dbdc', words='#c9cccd', edge='#b9bcbe'),
    'purple': dict(th_case=('clear', '#8d6fc4', '#3a2d55'), th_pad='#1f1f23', th_stick='#26272a', th_grip='#1b1c1e', th_glow='#dfe6ff', th_plate='#3a3446', th_red='#1f2022', th_blue='#1f2022', th_green='#1f2022', th_yellow='#1f2022', lines='#2a2140', maker='#5b4a80', marks='#55585c', signs='#a79bc4', letters='#d6d7d8', name='#8d84a3', words='#8f7cb8', edge='#a79bc4')}
I = wear(LOOKS)
AX = (41.7, 20.3); TIP = 62.0
STICKS = ((-57.4, 13.4), (55.7, -14.9)); CROSS = (-56.0, -15.2); FACE = (57.0, 13.8); SMALL = ((-46.5, 29.8), (45.9, 30.1), (-46.8, -36.1), (46.4, -36.0))


def ayn(w, colour):
    """The maker's three strokes: an A without its bar, Y, N."""
    def paint(p):
        t = 0.9
        p.line([(-6.4, -2.2), (-4.1, 2.2), (-1.8, -2.2)], colour, t); p.line([(-1.5, 2.2), (0.3, -0.2), (2.1, 2.2)], colour, t); p.line([(0.3, -0.2), (0.3, -2.2)], colour, t); p.line([(2.9, -2.2), (2.9, 2.0), (6.3, -2.0), (6.3, 2.2)], colour, t)
    return canvas(14, 5.6, paint, 30)


def stick(c, at=None):
    def f(x, y, z):
        q = length(x - c[0], y - c[1]); a = union(rim(q - 6.9, np.abs(z - 18.0) - 1.5, 1.0), np.maximum(q - 4.3, np.abs(z - 14.5) - 4), 1.2); return cut(a, length(q, z - 34.0) - 15.4, 0.4)
    def ring(x, y, z):
        q = length(x - c[0], y - c[1]); a = np.arctan2(y - c[1], x - c[0]) * 46 / (2 * math.pi); k = np.abs(np.mod(a + z * 1.6, 1) - 0.5) + np.abs(np.mod(a - z * 1.6, 1) - 0.5); return np.maximum(np.maximum(np.abs(q - 6.6) - 0.5 + (0.18 * k if not MODE['plain'] else 0.08), np.abs(z - 18.0) - 1.15), 0 * q - 1)
    Part('stick', f, (c[0] - 8, c[1] - 8, 10), (c[0] + 8, c[1] + 8, 20), 'th_stick', 0.3, 420); Part('grip', ring, (c[0] - 8, c[1] - 8, 16), (c[0] + 8, c[1] + 8, 20), 'th_grip', 0.14, 260)
    Part('glow', lambda x, y, z: np.maximum(np.abs(length(x - c[0], y - c[1]) - 8.9 - 0.45 * (z - 12.4)) - 0.55, np.abs(z - 12.9) - 1.1), (c[0] - 12, c[1] - 12, 11), (c[0] + 12, c[1] + 12, 15), 'th_glow', 0.25, 160)


def console():
    def base(x, y, z):
        d = rounded2(x, y, 150, 94, 7.0); q = np.maximum(d + 11.0, 0); low = (11 - np.sqrt(np.maximum(121 - np.minimum(q, 11) ** 2, 0))) * np.where(y > 30, 0.55, 0.8); a = np.maximum(np.maximum(d, z - 15.6), low - z)
        t = np.maximum(d + 1.0, 0); a = np.maximum(a, z - 15.6 + 0.45 * t ** 2 * (t > 0))
        # Its two high corners behind, where the hinge turns, and the trough between them.
        e = np.maximum(rounded2(x, y - 41.7, 150, 10.6, 4.6), np.abs(z - 15.0) - 10.6); e = np.maximum(e, length(np.maximum(y - 41.7, 0), np.maximum(z - 20.3, 0)) - 5.3); e = np.maximum(e, length(np.maximum(41.7 - y, 0), np.maximum(z - 20.3, 0)) - 5.3); a = union(a, np.maximum(e, 54.1 - np.abs(x)), 0.5)
        a = cut(a, np.maximum(length(y - AX[0], z - AX[1]) - 5.75, np.abs(x) - 54.1), 0.15); a = cut(a, np.maximum(np.maximum(np.abs(x) - 54.1, 36.2 - y), 15.6 - z), 0.15)
        # The smooth front plate inside its rim, the tray with the three keys in front.
        a = cut(a, np.maximum(np.abs(rounded2(x, y + 5.2, 145.6, 81.0, 4.6)) - 0.18, 15.25 - z), 0.08)
        tray = np.maximum(np.maximum(np.abs(x + 0.3) - 23.8 - 0.9 * np.clip(z - 12.9, 0, 3), y + 38.6 - 0.35 * np.clip(z - 12.9, 0, 3)), 12.9 - z); a = cut(a, tray, 0.3)
        a = cut(a, np.maximum(rounded2(x, y + 0.85, 75.5, 65.8, 0.8), 14.6 - z), 0.1)
        for cx, cy in STICKS: r = length(x - cx, y - cy); a = cut(a, np.maximum(r - 8.2 - 1.15 * np.clip(z - 11.8, 0, 3.8), 11.8 - z), 0.5)
        a = cut(a, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 21.8, 8.6, 1.3), rounded2(x - CROSS[0], y - CROSS[1], 8.6, 21.8, 1.3)), 12.6 - z), 0.2)
        for (cx, cy), r in ((CROSS, 11.3), (FACE, 13.5)): a = cut(a, np.maximum(np.abs(length(x - cx, y - cy) - r) - 0.16, 15.3 - z), 0.06)
        for dx, dy in ((0, 8.3), (8.5, 0), (0, -8.3), (-8.6, 0)): a = cut(a, np.maximum(length(x - FACE[0] - dx, y - FACE[1] - dy) - 4.4, 12.6 - z), 0.2)
        for cx, cy in SMALL: a = cut(a, np.maximum(length(x - cx, y - cy) - 3.0, 13.5 - z), 0.15)
        for cx in (-60.0, 59.8): a = cut(a, np.maximum(rounded2(x - cx, y + 36.1, 11.6, 1.8, 0.88), 11 - z), 0.15)
        a = cut(a, fine(np.maximum(length(x + 47.2, y - 0.1) - 0.55, 13 - z)), 0.08)
        # The front edge: volume, power, usb, earphones, the card's lid; the strap holes at the corners.
        for cx, w, h in ((-39, 22.4, 4.4), (-18.5, 12.6, 4.4), (39.6, 20.8, 4.6)): a = cut(a, np.maximum(rounded2(x - cx, z - 8.6, w, h, h / 2 - 0.05), y + 45.6), 0.15)
        a = cut(a, np.maximum(rounded2(x - 7.6, z - 8.6, 9.2, 3.4, 1.65), y + 42), 0.15); a = cut(a, np.maximum(length(x - 23, z - 8.6) - 2.3, y + 42), 0.15)
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(np.abs(z - 9) - 1.1, np.abs(s * x - 68.6) - 1.5), y + 43.6), 0.15)
        a = cut(a, fine(np.maximum(np.abs(z - 9.3) - 0.16, -(d + 0.5))), 0.06)
        # Shoulder keys' beds; the back: three air slots, the fan's grille.
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(50.0 - s * x, 36.5 - y), z - 12.9), 0.25)
        for cx in (-27.5, 0, 27.5): a = cut(a, np.maximum(rounded2(x - cx, y - 38.2, 25.6, 4.4, 2.15), z - 2.5), 0.25)
        for s in (-1, 1):
            for cy in (43.3, -40.5): a = cut(a, np.maximum(length(x - s * (38 if cy > 0 else 68), y - cy) - 2.0, z - (2.2 if cy > 0 else 4.4)), 0.2)
        return a
    Part('base', base, (-78, -49, -1), (78, 49, 27), 'th_case', 0.5, 5200)
    def fan(X, Y):
        row = np.floor(Y / 2.5); v = np.abs(Y / 2.5 - row - 0.5) * 2.5; k = np.mod(X + np.mod(row, 2) * 3.9, 7.8) - 3.9; return np.maximum(rounded2(k, v, 6.2, 1.25, 0.6), np.maximum(length(X, Y) - 14.3, 0.7 - np.abs(X)))
    put(drawn(fan, 29.5, 29.5, '#0c0d0e'), (21, 13, -30), 29.5, 'down', how='sunk', deep=0.6, gloss=0.2, name='fan')
    lines = drawn(lambda X, Y: np.maximum(np.maximum(np.abs(np.mod(Y + 1.25, 2.5) - 1.25) - 0.16, np.abs(X) - 46.5), np.maximum(15.2 - length(X + 21, Y), -np.maximum(np.abs(X - 29.0) - 10.4, np.abs(Y) - 5.0))), 94, 30, I('lines', '#b7b9b8'))
    put(lines, (0, 13, -30), 94, 'down', how='sunk', deep=0.25, gloss=0.45, name='lines'); put(ayn(0, I('maker', '#c4c6c5')), (-29, 13, -30), 18, 'down', how='raised', deep=0.25, gloss=0.5, name='maker')
    for cx in (-27.5, 0, 27.5):
        mesh = drawn(lambda X, Y: np.maximum(length(np.mod(X + np.mod(np.floor(Y / 0.85), 2) * 0.5, 1.0) - 0.5, np.mod(Y, 0.85) - 0.42) - 0.3, np.abs(Y) - 2), 25, 4.2, '#050505'); block('mesh', (cx, 38.2, 2.6), (25.2, 4.2, 0.5), 'th_plate', 0.05, light=12); put(mesh, (cx, 38.2, -30), 25, 'down', gloss=0.3, name='holes', lift=0.02)
    for s in (-1, 1):
        for cy in (43.3, -40.5): x_ = s * (38 if cy > 0 else 68); knob('screw', (x_, cy, 2.2 if cy > 0 else 4.4), 1.7, 0.9, 'th_screw', e=0.3, light=30)
    block('lower', (0, -0.85, 15.0), (75.1, 65.4, 1.0), 'th_lcd', 0.05, light=12)
    for c in STICKS: stick(c); knob('floor', (*c, 11.0), 8.6, 1.4, 'th_case', light=30)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; d = np.minimum(rounded2(X, Y, 21.0, 7.9, 1.1), rounded2(X, Y, 7.9, 21.0, 1.1)); q = np.maximum(np.abs(X), np.abs(Y)); a = rim(d, np.maximum(z - 16.9 - 0.06 * np.maximum(q - 3, 0), 12 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707; return cut(a, np.maximum(g - 0.22, np.maximum(q - 4.4, 16.4 - z)), 0.15)
    Part('cross', cross, (CROSS[0] - 12, CROSS[1] - 12, 11), (CROSS[0] + 12, CROSS[1] + 12, 19), 'th_pad', 0.28, 480)
    mark = drawn(lambda X, Y: np.minimum(np.maximum(np.abs(X) - 0.14, np.abs(Y + 0.0) - 1.0), np.abs(np.maximum(-X + 0.55, np.abs(Y) * 0.87 + X * 0.5 - 1.15)) - 0.13), 4, 4, I('marks', '#74787d'))
    for i, (dx, dy) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))): put(mark, (CROSS[0] + dx * 7.0, CROSS[1] + dy * 7.0, 60), 4, turn=i * 90, gloss=0.5, name='mark')
    for (dx, dy), t, m in (((0, 8.3), 'X', 'th_blue'), ((8.5, 0), 'A', 'th_red'), ((0, -8.3), 'B', 'th_yellow'), ((-8.6, 0), 'Y', 'th_green')):
        cx, cy = FACE[0] + dx, FACE[1] + dy; Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 14.8), 4.1, 5.6, 2, 0.7), length(length(x - cx, y - cy), z + 7.4) - 25.0, 0.3), (cx - 5, cy - 5, 11), (cx + 5, cy + 5, 19), m, 0.25, 220); s = words(t, 'inter', I('letters', '#f4f4f2')); put(s, (cx, cy, 60), 3.3 * s.shape[1] / s.shape[0], gloss=0.8, name='letter')
    def sign(i):
        K = I('signs', '#aeb1b0')
        def paint(p):
            if i == 0: p.box(0, 0, 1.5, 1.9, None, K, 0.28, 0.3)
            elif i == 1: p.line([(-0.8, 1.05), (1.0, 0), (-0.8, -1.05), (-0.8, 1.05)], K, 0.28)
            elif i == 2: p.line([(0, 1.15), (1.2, 0), (0.65, 0), (0.65, -1.0), (-0.65, -1.0), (-0.65, 0), (-1.2, 0), (0, 1.15)], K, 0.26)
            else: t = np.radians(np.arange(-50, 231, 10)); p.line([(math.cos(a), math.sin(a) * 1.0) for a in t], K, 0.28); p.line([(0, 0.2), (0, 1.25)], K, 0.28)
        return canvas(3.4, 3.4, paint, 28)
    for i, (cx, cy) in enumerate(SMALL): knob('small', (cx, cy, 14.9), 2.65, 3.0, 'th_case', e=0.4, light=100); put(sign(i), (cx, cy, 60), 3.4, gloss=0.5, name='sign')
    for cx in (-60.0, 59.8): block('speaker', (cx, -36.1, 12.2), (12, 2.2, 1.6), 'th_deep', 0.1, light=12)
    for cx in (-20.4, 19.4): knob('traykey', (cx, -43.3, 13.0), 2.35, 1.5, 'th_case', e=0.35, light=70)
    block('plate', (-0.3, -42.6, 13.0), (11.2, 4.5, 1.4), 'th_plate', 0.9, light=60); put(ayn(0, I('name', '#8f9499')), (-0.3, -42.6, 60), 8.2, gloss=0.5, name='name')
    for cx, w in ((-39, 21.2), (-18.5, 11.4)): block('edgekey', (cx, -46.4, 8.6), (w, 2.0, 3.3), 'th_case', 1.0, light=70)
    block('cover', (39.6, -45.9, 8.6), (20.2, 2.0, 4.0), 'th_case', 0.9, light=40); block('usbdeep', (7.6, -42.3, 8.6), (10, 0.9, 4.2), 'th_deep', 0.2, light=12); block('tongue', (7.6, -44, 8.6), (6.6, 3.4, 0.8), 'th_plate', 0.2, light=12); knob('jack', (23, -42.3, 8.6), 2.5, 1, 'th_deep', 1, light=30)
    for cx, h in ((-46.5, True), (-31.5, False)): put(drawn(lambda X, Y, h=h: np.maximum(np.abs(Y) - 0.16, np.abs(X) - 0.9) if h else np.minimum(np.maximum(np.abs(Y) - 0.16, np.abs(X) - 0.9), np.maximum(np.abs(X) - 0.16, np.abs(Y) - 0.9)), 2.4, 2.4, I('edge', '#a9acab')), (cx, -60, 8.6), 2.4, 'front', gloss=0.5, name='mark')
    for s, one, two in ((-1, 'L1', 'L2'), (1, 'R1', 'R2')):
        Part('bumper', lambda x, y, z, s=s: both(rounded2(s * x - 50.6 - 13.1, y - 42.3, 26.2, 12.2, 5.0), np.abs(z - 9.6) - 2.95, 0.8), (min(s * 49, s * 79), 34, 5), (max(s * 49, s * 79), 50, 14), 'th_case', 0.3, 320)
        def trigger(x, y, z, s=s):
            X = s * x - 63.3; d = np.maximum(length(X / 12.0, np.minimum(z - 5.6, 0) / 11.6) * 11.8 - 11.8, z - 6.0); o = y - 47.6 + 0.02 * (z - 3) ** 2 * (z < 3); return both(np.maximum(d, 37.5 - y), o, 1.0)
        Part('trigger', trigger, (min(s * 50, s * 77), 36, -8), (max(s * 50, s * 77), 50, 7), 'th_case', 0.35, 420)
        for t, z in ((one, 9.6), (two, 1.2)): k = words(t, 'jost', I('words', '#bcbfbe')); put(k, (s * 63.5, 90, z), 5.4, 'back', how='raised', deep=0.25, gloss=0.5, name='word')
    L = nds.lid(TIP, AX, 45.9)
    nds.rolled(AX, (('roll', -53.7, 53.2, 5.3),), 'th_case')
    def top(x, y, z):
        d = rounded2(x, y, 149.6, 81.2, 6.0); q = np.maximum(d + 4.5, 0); a = np.maximum(np.maximum(d, z - 3.9), -5.3 + (4.5 - np.sqrt(np.maximum(20.25 - np.minimum(q, 4.5) ** 2, 0))) * 0.9 - z); a = np.maximum(a, z - 3.9 + 0.4 * np.maximum(d + 0.9, 0) ** 2)
        return cut(a, np.maximum(rounded2(x, y, 146.9, 78.7, 4.9), 2.9 - z), 0.1)
    Part('lid', top, (-77, -42, -7), (77, 42, 5), 'th_case', 0.5, 1600, L); Part('neck', lambda x, y, z: both(np.maximum(np.abs(x + 0.25) - 53.4, np.abs(y + 41.5) - 4.5), np.abs(z + 1.2) - 3.6, 0.6), (-56, -48, -6), (56, -35, 4), 'th_case', 0.5, 120, L)
    Part('glass', lambda x, y, z: rim(rounded2(x, y, 146.6, 78.4, 4.8), np.maximum(z - 3.75, 2.2 - z), 0.25), (-75, -41, 1), (75, 41, 5), 'th_glass', 0.45, 120, L); Part('upper', lambda x, y, z: np.maximum(rounded2(x, y, 132.8, 74.7, 2.2), np.abs(z - 3.3) - 0.47), (-68, -39, 2), (68, 39, 5), 'th_lcd', 0.3, 40, L)
