"""
3DO Interactive Multiplayer, Panasonic FZ-1 (1993), and its control pad. 284 x 268 x 83 mm (the maker's technical guide, height by the Computer History Museum); the pad about 150 x 62 mm.
Plan, front and back straightened from 3DO-FZ-1-Console-FL and -BR (Evan-Amos, public domain), the pad from 3DO-FZ1-Console-Set (Evan-Amos, CC BY-SA 3.0; measured only).
Approximate: the pad's size (from the console beside it) and underside, the console's underside.
"""
from kit import *
import sg
from genesis import socket

SETS = {'3do': dict(console=('threedo_console', 42, 60, -13), pad=('threedo_pad', -135, -78, 12), cam=(0, 36, 1.0), plug='threedo_plug', port=(38.5, 9.5, 20.0), out=((-15, 30, -9), (-0.1, 1, 0)), r=2.4, mt='td_wire', via=[(-168, 2), (-120, 20), (-62, -50), (10, -128)])}
mat('td_body', '#2f3032', 0.5, 0.05); mat('td_col', '#222325', 0.3, 0.02, 0.15); mat('td_slab', '#3e3f42', 0.56, 0.09); mat('td_front', '#1c1d1f', 0.34, 0.015, 0.1); mat('td_door', '#17181a', 0.22, 0.008, 0.25); mat('td_deep', '#08080a', 0.85); mat('td_key', '#b3a899', 0.26, 0.01, 0.1, 0.35); mat('td_wire', '#17181b', 0.4, 0.02); mat('td_pad', '#2b2c2f', 0.46, 0.05); mat('td_ring', '#3b3f46', 0.28, 0.01, 0.2); mat('td_btn', '#b2a79b', 0.28, 0.01, 0.25)
CX, Y0, Y1, R, TOP = 109.0, 33.0, 235.0, 33.0, 76.5
W = '#a9abad'
def cols(x, y): return length(np.abs(x) - CX, np.abs(y - 134) - 101)
def real(c, k=1.0):
    """[k] makes the letters smaller than their line, as on the front. R.E.A.L over its double line, drawn after the lid (Michroma's wide letters are close, the open R and the long foot of the L are not in it)."""
    def paint(p):
        def l(*q): p.line([(x * k, y * k - 0.2 * (1 - k)) for x, y in q], c, 1.0 * k ** 0.5)
        l((-31, 1.4), (-31, 9), (-21.6, 9), (-20.4, 8), (-20.4, 5.8), (-21.6, 4.9), (-28.6, 4.9), (-20.4, 1.4)); l((-3.6, 9), (-14.6, 9), (-14.6, 1.4), (-3.6, 1.4)); l((-14.6, 5.2), (-5.4, 5.2)); l((1.4, 1.4), (9.2, 9), (15.6, 1.4)); l((6.0, 4.2), (13.2, 4.2)); l((21.6, 9), (21.6, 1.4), (31.2, 1.4))
        for x in (-17.5, -0.9, 18.4): p.box(x * k, 4.9 * k, 1.9 * k, 1.9 * k, c)
        p.box(0, -0.9, 62.8, 0.7, c); p.sign(words('3DO INTERACTIVE MULTIPLAYER', 'mich', c, 1.0), 0, -3.6, 62.6)
    return canvas(66, 22, paint, 14)
def badge(c):
    """The upright 3DO badge in one colour: frame, diamond, block, ball, shadow, and the name below."""
    def paint(p):
        p.box(0, 2.0, 6.6, 9.6, None, c, 0.55); p.poly([(0, 5.9), (1.25, 4.6), (0, 3.3), (-1.25, 4.6)], c); p.box(0, 2.1, 2.4, 1.7, c, r=0.5); p.oval(0, -0.1, 2.2, 2.2, c); p.oval(0, -1.9, 2.4, 0.5, c); p.box(0, -4.6, 6.6, 3.0, c); p.sign(art('s_3do', crop=(0.31, 0.12, 0.95, 0.82), colour='#1c1d1f', keep='light') if 0 else words('3DO', 'frank', '#1c1d1f', 1.0), 0, -4.6, 5.4)
    return canvas(7.4, 14, paint, 26)


def console():
    def plan(x, y, k=0.0): return rounded2(x, y - 135, 274, 254, 38) + k
    def body(x, y, z):
        a = np.abs(x); low = np.clip((26.0 - z) / 1.2, 0, 1) * 2.2 + np.clip((24 - z) / 12, 0, 1) * 1.6; d = both(plan(x, y) + low, np.maximum(z - TOP, 13.5 - z), 0.7)
        inner = np.maximum(a - 89, np.maximum(61 - y, y - 211)) if 0 else None
        d = cut(d, fine(np.maximum(np.abs(z - 51.0) - 0.45, -(plan(x, y) + 1.2))), 0.1); d = cut(d, fine(np.maximum(np.abs(z - 48.6) - 0.3, np.maximum(-(a - 136.2), 0 * y - 9))), 0.1)
        # The tray's opening, the joypad socket, the cooling slots of both sides.
        d = cut(d, np.maximum(rounded2(x, z - 62.4, 135.4, 23.4, 0.8), y - 12), 0.2); d = cut(d, np.maximum(sg.dee(x - 38.5, z - 20.0, 21.5, 11.5, 2.4), y - 20), 0.3)
        g = np.mod(y - 134 + 78, 39) - 19.5; s = np.maximum(np.abs(np.mod(g + 2.9, 5.8) - 2.9) - 1.15, np.abs(g) - 13.6); d = cut(d, np.maximum(np.maximum(s, np.abs(z - 62.5) - 7.8), np.maximum(133.4 - a, np.abs(y - 134) - 78)), 0.15)
        q = np.maximum(np.abs(np.mod(y - 176 + 1.9, 3.8) - 1.9) - 0.85, np.abs(y - 176) - 18.6); d = cut(d, np.maximum(np.maximum(q, np.minimum(np.abs(z - 38) - 7.5, np.abs(z - 19.2) - 4.2)), 133.0 + x), 0.1)
        d = cut(d, fine(np.maximum(np.abs(rounded2(y - 128, z - 33.5, 118, 13, 0.6)) - 0.35, 136.0 - x)), 0.1); d = cut(d, np.maximum(np.maximum(np.abs(y - 134) - 8, np.abs(z - 31.5) - 3.2), 133.5 - x), 0.2)
        # The back: two sunk text fields, cooling holes, and the row of sockets.
        b = 258.5 - y; d = cut(d, np.maximum(rounded2(x - 26, z - 65.2, 130, 19, 1), 261.2 - y), 0.2); d = cut(d, np.maximum(rounded2(x - 26, z - 48.5, 130, 8.5, 0.8), 261.2 - y), 0.2)
        for c in (-52.5, -75.5): d = cut(d, np.maximum(np.maximum(np.maximum(np.abs(np.mod(x - c + 3.2, 6.4) - 3.2) - 1.5, np.abs(x - c) - 9), np.maximum(np.abs(np.mod(z - 65.0 + 2.3, 4.6) - 2.3) - 1.7, np.abs(z - 65) - 6.8)), b), 0.15)
        d = cut(d, np.maximum(rounded2(x - 74, z - 31.5, 45, 7.5, 0.6), 250 - y), 0.2); d = cut(d, np.maximum(rounded2(x - 41, z - 33.5, 9, 4.6, 0.4), 256 - y), 0.2)
        for c, r in ((22.5, 6.8), (-7, 8.0), (-26.5, 6.6), (-42.5, 6.6), (-58.5, 6.6)): d = cut(d, np.maximum(length(x - c, z - 33) - r, 256.6 - y), 0.4)
        return cut(d, np.maximum(rounded2(x + 76, z - 45.5, 12, 11, 1.5), 255 - y), 0.4)
    Part('body', body, (-139, 6, 12), (139, 264, 78), 'td_body', 0.7, 5600)
    block('sidebed', (132.6, 134, 62.5), (0.8, 156, 17), 'td_deep', 0.2, light=12); block('sidebed', (-132.6, 134, 62.5), (0.8, 156, 17), 'td_deep', 0.2, light=12); block('sidebed', (-132.4, 176, 28), (0.8, 40, 36), 'td_deep', 0.2, light=12); block('avbed', (132.8, 134, 31.5), (0.8, 16, 6.6), 'td_deep', 0.2, light=12)
    for sx in (-1, 1):
        for sy in (0, 1):
            cx, cy = sx * CX, (Y0, Y1)[sy]
            def column(x, y, z, cx=cx, cy=cy):
                t = np.arctan2(y - cy, x - cx); u = np.mod(t * 26 / (2 * math.pi), 1.0) - 0.5; r = length(x - cx, y - cy); scal = 1.35 * (1 - (2 * u) ** 2); d = both(r - R + scal, np.maximum(z - TOP, 9.5 - z), 0.5); return cut(d, fine(np.maximum(np.abs(z - 51.0) - 0.4, R - 2.4 - r)), 0.1)
            Part('column', column, (cx - 34, cy - 34, 9), (cx + 34, cy + 34, 78), 'td_col', 0.5, 1150); knob('foot', (cx, cy, 5.2), R - 2.0, 9.6, 'td_front', e=1.0, light=150); knob('under', (cx, cy, 0.6), R - 6, 1.2, 'td_deep', e=0.3, light=60)
            Part('cap', lambda x, y, z, cx=cx, cy=cy: both(length(x - cx, y - cy) - R - 0.1, np.abs(z - TOP + 0.5) - 0.7, 0.4), (cx - 34, cy - 34, TOP - 2), (cx + 34, cy + 34, TOP + 1), 'td_body', 0.5, 200)
    def slab(x, y, z): o = rounded2(x, y - 135, 250, 234, 24); q = np.maximum(o + 2.2, 0); return np.maximum(np.maximum(o + np.maximum(TOP + 2 - z, 0) * 0.6, z - 83 + 2.2 - np.sqrt(np.maximum(4.84 - np.minimum(q, 2.2) ** 2, 0))), TOP - 1 - z)
    name = art('i_panasonic'); Part('slab', slab, (-127, 16, TOP - 2), (127, 254, 84.5), 'td_slab', 0.6, 900)
    put(art('i_panasonic', colour='#2a2b2d'), (0, 141, 90), 128, how='sunk', deep=1.1, lean=0, name='lidname'); put(real('#b4b5b6'), (1.5, 105, 90), 66, gloss=0.45, name='real')
    # The front: tray door with the gold name, printed signs, push bars round the columns.
    block('door', (0, 9.1, 62.4), (133.8, 2.6, 22), 'td_door', 0.5, light=70); block('doorbed', (0, 11.8, 62.4), (135, 0.5, 23), 'td_deep', 0.1, light=12); put(art('i_panasonic', colour='#d6c37c'), (-2, -6, 61.3), 43, 'front', gloss=0.35, name='gold')
    def front(p):
        p.sign(words('READY', 'helv', W), -70.5, 46.2 - 36, 12.2); p.sign(badge(W), -70.5, 35.6 - 36, 7.8); p.sign(words('ACCESS', 'helv', W), 71, 46.2 - 36, 15.6); p.sign(real(W, 0.5), -1, 38.9 - 36, 66); p.sign(words('FZ-1', 'helv', W), -1, 31.2 - 36, 8.4)
        p.sign(art('w_CompactDisc', colour=W), 73, 34.6 - 36, 13.4); p.sign(words('DIGITAL AUDIO', 'helvb', W), 73, 30.0 - 36, 13.4)
    put(canvas(170, 27, front, 13), (0, -6, 36.0), 170, 'front', gloss=0.5, name='front', reach=18); put(words('CONTROLLER', 'helv', '#1c1d1f', 1.0, 0.1), (68, -6, 19.5), 23, 'front', how='raised', deep=0.35, gloss=0.5, name='word', reach=18)
    Part('shell', lambda x, y, z: np.maximum(np.maximum(sg.dee(x - 38.5, z - 20, 20.9, 10.9, 2.2), np.abs(y - 13) - 3.4), -np.maximum(sg.dee(x - 38.5, z - 20, 18.6, 8.6, 1.8), y - 17.5)), (26, 9, 13), (51, 17, 27), 'td_door', 0.3, 160); block('pinbed', (38.5, 19, 20), (20, 0.8, 10), 'td_deep', 0.2, light=12)
    for i in range(9): knob('pin', (38.5 + ((i - 2) * 3.0 if i < 5 else (i - 6.5) * 3.0), 16, 22.0 if i < 5 else 18.2), 0.62, 5, 'k_steel', 1, 0.25, 0.25, 18)
    for s, t, w0 in ((-1, 'POWER', 13.0), (1, 'OPEN/CLOSE', 21.0)):
        cx = s * CX; a0 = math.radians(-90 + s * (-2)); hw = (0.37, 0.47)[s > 0]
        def bar(x, y, z, cx=cx, hw=hw):
            t_ = np.arctan2(x - cx, -(y - Y0)); r = length(x - cx, y - Y0); return both(np.maximum(np.abs(t_) - hw, 0 * r - 9) * 34, np.maximum(np.maximum(r - R - 2.0, R - 5 - r), np.abs(z - 48.0) - 3.4), 1.0)
        Part('bar', bar, (cx - 18, -4, 43), (cx + 18, 8, 53), 'td_key', 0.3, 420); put(words(t, 'helvb', '#8f8576'), (cx, -9, 47.6), w0, 'front', how='raised', deep=0.25, gloss=0.35, name='barword', reach=14)
        Part('barbed', lambda x, y, z, cx=cx, hw=hw: np.maximum(np.maximum(np.abs(np.arctan2(x - cx, -(y - Y0))) - hw - 0.03, 0 * z - 9) * 34, np.maximum(np.abs(length(x - cx, y - Y0) - R + 0.4) - 0.6, np.abs(z - 48) - 4.2)), (cx - 19, -2, 43), (cx + 19, 8, 53), 'td_deep', 0.4, 60)
    # The back's sockets and its raised print.
    e = 259.0; socket('rca:steel', 22.5, 33, e - 2); socket('din', -7, 33, e - 2)
    for c, k in ((-26.5, 'rca:yellow'), (-42.5, 'rca:red'), (-58.5, 'rca:white')): socket(k, c, 33, e - 2)
    block('expbed', (74, 250.5, 31.5), (44, 1, 7), 'td_deep', 0.2, light=12); block('expedge', (74, 255, 31.0), (40, 9, 1.6), 'k_gold', 0.2, light=12); block('swbed', (41, 256.4, 33.5), (8.6, 0.6, 4.2), 'td_deep', 0.1, light=12); block('sw', (43, 258, 33.5), (3, 3.6, 3.6), 'td_door', 0.3, light=12); block('airbed', (-64, 258.9, 65), (44, 0.5, 15), 'td_deep', 0.1, light=12)
    Part('lead', lambda x, y, z: cut(np.maximum(length(x + 76, z - 45.5) - 4.8 + 0.12 * (y - 262), np.abs(y - 264) - 9), fine(np.maximum(vents(x, y, z, 262, 2.6, 0.9, 1), 3.2 - length(x + 76, z - 45.5))), 0.2), (-82, 254, 39), (-70, 274, 52), 'td_wire', 0.4, 200)
    def back(p):
        I = '#4a4c4f'; p.sign(name * np.array([0, 0, 0, 1], F) + np.array([0.29, 0.30, 0.31, 0], F), -62, 24, 38)
        for i, t in enumerate(('INTERACTIVE MULTIPLAYER', 'MODEL NO. FZ-1', 'POWER SOURCE : AC 120V, 60Hz')): p.sign(words(t, 'helv', I), -72 + len(t) * 0.68, 18.6 - i * 3.0, len(t) * 1.36)
        p.box(41, 16.5, 34, 15.5, None, I, 0.3)
        for i in range(4): p.sign(words('THIS DEVICE COMPLIES WITH THE RULES'[0:34 - i * 3], 'helv', I), 41, 21.6 - i * 3.4, 30)
        for t, x, w in (('EXPANSION', 74, 20), ('CH SELECT', 41, 14), ('RF OUT', 22.5, 11), ('S-VIDEO OUT', -7, 18), ('VIDEO OUT', -26.5, 14), ('AUDIO OUT', -50.5, 15)): p.sign(words(t, 'helv', I), 26 - x if 0 else -x + 26, -24.2, w)
    put(canvas(210, 62, back, 9), (26, 290, 48), 210, 'back', gloss=0.5, name='back', reach=40)


DP, BT = (-43.5, 0.5), [(34, -8.5), (45, 0.4), (57, 7.4)]; LC = (47.0, -3.0)
OUT = [(0, 28.6), (14, 27.9), (34, 25.0), (52, 20.8), (64, 14.0), (72.5, 4.5), (75.5, -6), (73, -17), (66, -26.4), (55, -31.6), (44, -31.4), (33, -28.2), (20, -25.2), (8, -23.6), (0, -23.3)]


def pad(at=None):
    o = Flat(curve(OUT + [(-x, y) for x, y in OUT[-2:0:-1]], 420, smooth=0.5), 0.25, soft=0.5); tw = lambda p: p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(tw([(0, 28, -4.0), (0, 10, -0.8), (0, -10, -0.4), (0, -23, -2.0), (25, 24, -4), (25, 0, -0.8), (47, 20, -3.0), (47, -3, -0.2), (74, -5, -2.0), (50, -31, -2.0)]), 0.02); back = sheet(tw([(0, 28, -19), (0, 0, -21), (0, -23, -18), (47, 20, -19), (47, -3, -24), (74, -5, -19), (50, -31, -19)]))
    body = Blown(o, face, back, 11, 3.0)
    def f0(x, y): return float(face(np.array([x], F), np.array([y], F))[0])
    zl = f0(47, -3) + 1.9
    def lobe(x, y): return length(np.abs(x) - LC[0], y - LC[1])
    def shell(x, y, z):
        d = body(x, y, z); r = lobe(x, y); up = both(r - 26.0 + 0.5 * np.maximum(z - zl + 2.2, 0), np.maximum(z - zl - 0.0006 * (26 - r), -8 - z), 1.6); d = union(d, np.maximum(up, o(x, y) + 1.2), 1.6)
        d = cut(d, np.maximum(length(x - DP[0], y - DP[1]) - 13.0, zl - 5 - z), 0.3)
        for cx, cy in BT: d = cut(d, np.maximum(length(x - cx, y - cy) - 6.2, zl - 4 - z), 0.3)
        for cx in (-11, 11.2): d = cut(d, np.maximum(rounded2(x - cx, y - 0.8, 9.2, 3.9, 1.9), -4.5 - z), 0.3)
        d = cut(d, fine(np.maximum(np.abs(z + 11.5) - 0.35, -(o(x, y) + 0.9))), 0.1); d = cut(d, np.maximum(length(x - 3, z + 9.5) - 2.6, y + 18), 0.3); return cut(d, np.maximum(rounded2(x - 16, z + 9.5, 11, 3, 1), y + 20), 0.3)
    Part('body', shell, (-78, -34, -26), (78, 31, 4), 'td_pad', 0.5, 3000, at)
    Part('wheel', lambda x, y, z: np.maximum(length(x - 16, y + 17.0) - 7.0 + 0.3 * (np.mod(np.arctan2(y + 17, x - 16) * 20, 1) > 0.5), np.abs(z + 9.5) - 1.2), (8, -25, -12), (24, -9, -7), 'td_ring', 0.35, 120, at)
    def ring(x, y, z): r = length(x - DP[0], y - DP[1]); return both(np.abs(r - 14.6) - 2.0, np.maximum(z - zl - 0.45, zl - 2 - z), 0.35)
    Part('ring', ring, (-61, -18, zl - 2.5), (-26, 19, zl + 1), 'td_ring', 0.3, 260, at)
    def disc(x, y, z):
        X, Y = x - DP[0], y - DP[1]; r = length(X, Y); dome = zl + 2.0 - 0.006 * r * r; arm = np.minimum(np.maximum(np.abs(X) - 4.1, np.abs(Y) - 20), np.maximum(np.abs(Y) - 4.1, np.abs(X) - 20)); t = dome - 1.0 * np.clip(arm / 1.0 + 0.5, 0, 1); d = both(r - 12.2, np.maximum(z - t, zl - 4 - z), 0.6); return cut(d, ball(x, y, z, (DP[0], DP[1], zl + 5.4), (4.2, 4.2, 4.2)) if 0 else length(length(X, Y), z - zl - 5.3) - 4.1, 0.3)
    Part('disc', disc, (-57, -13, zl - 5), (-30, 14, zl + 4), 'td_btn', 0.3, 620, at); knob('well', (*DP, zl - 4.6), 12.8, 0.5, 'td_deep', e=0.1, light=60, at=at)
    for i, (cx, cy) in enumerate(BT):
        knob('button', (cx, cy, zl + 0.2), 5.6, 4.6, 'td_btn', e=0.8, light=240, at=at, dish=0.6); knob('well', (cx, cy, zl - 3.6), 6.1, 0.5, 'td_deep', e=0.1, light=40, at=at); put(words('ABC'[i], 'helvb', W), (cx - 5.9, cy + 6.3, 20), 2.7, turn=42, gloss=0.6, name='letter', frame=at)
    knob('pip', (*BT[1], zl + 2.1), 0.9, 1.0, 'td_btn', e=0.3, light=40, at=at)
    for cx in (-11, 11.2): Part('small', lambda x, y, z, cx=cx: both(rounded2(x - cx, y - 0.8, 8.2, 2.9, 1.4), np.maximum(z - 0.7, -4 - z), 0.5), (cx - 5, -1.5, -4), (cx + 5, 3.5, 1.5), 'td_btn', 0.3, 120, at)
    def marks(p):
        p.sign(art('i_panasonic', colour=W), 0, 17.0, 31); p.box(-12, 5.0, 2.3, 2.3, W); p.poly([(4.6, 3.9), (4.6, 6.1), (7.4, 5.0)], W); p.line([(8.2, 3.8), (9.4, 6.2)], W, 0.4); p.box(10.7, 5.0, 0.8, 2.3, W); p.box(12.2, 5.0, 0.8, 2.3, W); p.sign(badge(W), 1.0, -9.4, 6.4)
        p.sign(words('X', 'helvb', '#55585c'), -11, -3.6, 1.8); p.sign(words('P', 'helvb', '#55585c'), 11.2, -3.6, 1.6); p.sign(words('PHONES', 'helv', '#606367'), 1.5, -18.0, 9.6); p.sign(words('VOL.', 'helv', '#606367'), 14, -18.0, 5.4); p.poly([(17.4, -18.9), (22.6, -18.9), (22.6, -17.2)], '#606367')
    put(canvas(48, 46, marks, 18), (0, 0, 20), 48, gloss=0.6, name='print', frame=at)
    K = '#15171a'; tri = [(0.9, 0), (-0.7, 0.85), (-0.7, -0.85)]
    def round_(p):
        for i, (dx, dy) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
            for s in (-0.8, 0.8):
                f = (1, 1, -1, -1)[i]; p.poly([(dx * 14.6 + f * u * 0.9 + s, dy * 14.6 + v * 0.9) for u, v in tri], K)
    put(canvas(33, 33, round_, 16), (*DP, 20), 33, gloss=0.5, name='marks', frame=at)
    for s in (-1, 1): Part('trigger', lambda x, y, z, s=s: both(both(o(x, y) - 1.3, -(o(x, y) + 4), 0.3), np.maximum(np.abs(s * x - 45) - 14, np.maximum(np.abs(z + 8.5) - 3.2, 10 - y)), 0.9), (min(s * 30, s * 60), 8, -13), (max(s * 30, s * 60), 30, -4), 'td_front', 0.4, 260, at)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x + 15, z + 11) - 4.2 + 0.05 * np.maximum(y - 28, 0), np.abs(y - 33) - 9), fine(np.maximum(vents(x, y, z, 31, 2.7, 1.0, 1), 2.9 - length(x + 15, z + 11))), 0.2), (-21, 23, -17), (-9, 43, -5), 'td_wire', 0.38, 200, at)
    for s in (-1, 1):
        for q in ((s * 47, -18), (s * 47, 12)): knob('screw', (*q, -21.5), 2.6, 3.5, 'td_deep', light=40, at=at)


def plug(): sg.plug9()
