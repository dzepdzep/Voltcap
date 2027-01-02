"""
Sega Master System, first western model (1986, "Power Base") with its Control Pad. 368 x 168 x 73 mm.
Measured by solving the camera of Sega-Master-System-Console-FL and -BL together (Evan-Amos, public domain): every slope, the red panel and the sockets fit both within 1 - 2 mm.
The pad: Sega-Master-System-Controllers, straightened by its own 126 x 53 mm face.
"""
from kit import *
import sg

SETS = {'mastersystem': dict(console=('mastersystem_console', -50, 80, 16), pad=('mastersystem_pad', 60, -110, -14), cam=(-4, 36, 1.0), plug='mastersystem_plug', port=(-16, 3.0, 21.0), out=((66.5, 9, -9), (1, 0.05, 0)), r=2.4, mt='sg_wire', via=[(165, -150), (190, -90), (70, -45), (-60, -70)])}
mat('ms_body', '#1d1d1f', 0.42, 0.07); mat('ms_grey', '#4b4c50', 0.42, 0.05, 0, 0.25); mat('ms_side', '#333437', 0.46, 0.06, 0, 0.1); mat('ms_low', '#242426', 0.5, 0.08); mat('ms_gloss', '#121213', 0.28, 0.02, 0.3); mat('ms_deep', '#070708', 0.85); mat('ms_bar', '#8d8f93', 0.3, 0.02, 0, 0.6); mat('ms_key', '#161617', 0.35, 0.03)
mat('mp_body', '#222224', 0.42, 0.06); mat('mp_face', '#0d0d0e', 0.12, 0, 0.9); mat('mp_key', '#19191b', 0.26, 0.02, 0.3); mat('mp_btn', '#2a2a2c', 0.4, 0.04); mat('mp_steel', '#77787b', 0.35, 0.03, 0, 0.7)
RED = (200, 38, 26, 255); WH = (236, 236, 232, 255); BK = (14, 14, 15, 255); GR = (122, 123, 127, 255)
SERIF = '/usr/share/fonts/truetype/freefont/FreeSerif.ttf'; SERIFB = '/usr/share/fonts/truetype/freefont/FreeSerifBold.ttf'
K1 = 0.354; K2 = (73 - 40.6) / 76.5; C2 = math.cos(math.atan(K2)); S2 = math.sin(math.atan(K2)); L2 = math.degrees(math.atan(K2)); L1 = math.degrees(math.atan(K1))


def strip(y): return 30.7 + K1 * y
def front(y): return 40.6 + K2 * (y - 28)
def rear(y): return 73 - 0.699 * (y - 137.2)
def side(x, y): return 73 - 0.516 * (np.abs(x) - 132) + 0.0822 * (y - 104.5)


def console():
    def roof(x, y): return np.minimum(np.minimum(np.minimum(strip(y), front(y)), 73.0), np.minimum(rear(y), side(x, y)))
    def planes(x, y, z): return np.maximum(np.maximum((z - strip(y)) * 0.943, (z - front(y)) * 0.921), np.maximum(np.maximum(z - 73.0, (z - rear(y)) * 0.82), (z - side(x, y)) * 0.886))
    def under(x, y): return 13.0 + 0.040 * y
    def walls(x, y, z):
        lo = np.maximum(under(x, y) - z, 0); ins = np.where(z < under(x, y), 1.6 + 0.16 * lo, 0.03 * np.maximum(z - 14, 0)); return np.maximum(np.maximum(np.abs(x) - 184 + ins, -y + np.where(z < under(x, y), 1.2 + 0.10 * lo, 0)), y - 168 + ins)
    def body(x, y, z):
        a = both(walls(x, y, z), np.maximum(planes(x, y, z), 1.2 - z), 0.9)
        a = cut(a, np.maximum(np.maximum(np.maximum(np.abs(x - 83) - 28, y - 17.8), 15.8 - z), -99), 0.4); a = cut(a, np.maximum(np.maximum(np.abs(x - 83) - 26.5, np.abs(z - 21.5) - 2.2), y - 26), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 0.5) - 31.2, np.abs(z - 21.2) - 5.6), y - 2.2), 0.3)
        for cx in (-16, 16): a = cut(a, np.maximum(sg.dee(x - cx, z - 21, 20.5, 10.4, 2.6), y - 9), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(x - 65) - 61.0, np.abs(y - 120) - 17.6), 66.5 - z), 0.4)                                              # cartridge bay
        a = cut(a, np.maximum(np.maximum(np.abs(x - 64) - 60.6, np.abs(y - 65.4) - 37.2), (front(y) - z) * 0.921 - 0.5), 0.1)                            # the red panel's bed
        a = cut(a, np.maximum(np.maximum(np.abs(y - 28.6) - 0.3, roof(x, y) - 0.5 - z), np.abs(x) - 180), 0.15)
        # Slots: the sides' combs, three rows of holes behind.
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(vents(x, y, z, 37, 3.72, 1.9, 1), np.maximum(36 - y, y - 149)), np.maximum(s * -x + 179.6, 15.5 + 0.03 * y - z)), 0.2)
        h = np.maximum(vents(x, y, z, 0, 6.38, 3.5, 0), np.abs(x) - 135.5); rows = np.minimum(np.minimum(np.abs(y - 146.9), np.abs(y - 152.3)), np.abs(y - 157.7)) - 1.45; a = cut(a, np.maximum(np.maximum(h, rows), (rear(y) - z) * 0.82 - 3.0), 0.2)
        b = np.maximum(np.maximum(np.abs(x + 107) - 43.5, np.abs(z - 27.5) - 9.5), 167.0 - y); a = cut(a, b, 0.2)
        for cx, r in ((-78.2, 6.6), (-119.2, 4.3), (-140.1, 3.6)): a = cut(a, np.maximum(length(x - cx, z - 29.5) - r, 158 - y), 0.2)
        a = cut(a, np.maximum(rounded2(x + 101.9, z - 29.5, 8, 6.5, 0.4), 162 - y), 0.2)
        return a
    Part('body', body, (-186, -1, 0), (186, 170, 75), 'ms_body', 0.8, 5200)
    # Two coats lie over it: brushed grey on the ridge and the back slope, dark grey on both flanks.
    def coat(x, y, z): return np.abs(planes(x, y, z) + 0.34) - 0.46
    def ridge(x, y, z):
        a = np.maximum(np.maximum(coat(x, y, z), 104.2 - y), np.maximum(y - 167.0, (z - side(x, y)) * 0.886 + 0.25)); a = cut(a, np.maximum(np.abs(x - 65) - 62.0, np.abs(y - 120) - 18.6), 0.1)
        h = np.maximum(vents(x, y, z, 0, 6.38, 3.5, 0), np.abs(x) - 135.5); rows = np.minimum(np.minimum(np.abs(y - 146.9), np.abs(y - 152.3)), np.abs(y - 157.7)) - 1.45; return cut(a, np.maximum(h, rows), 0.1)
    Part('ridge', ridge, (-186, 103, 50), (186, 169, 74), 'ms_grey', 0.45, 2600)
    for s in (-1, 1):
        def flank(x, y, z, s=s):
            o = np.maximum(np.maximum(strip(y), 0) * 0 + (z - front(y)) * 0.921, np.maximum(z - 73, (z - rear(y)) * 0.82)); a = np.maximum(np.maximum(np.abs((z - side(x, y)) * 0.886 + 0.34) - 0.46, o + 0.25), np.maximum(np.abs(x) - 182.8, (strip(y) * 0 + 29 - y))); return cut(a, np.maximum(np.maximum(vents(x, y, z, 37, 3.72, 1.9, 1), np.maximum(36 - y, y - 149)), 179.6 - s * x), 0.1)
        Part('flank', flank, (min(s * 126, s * 185), 28, 38), (max(s * 126, s * 185), 169, 75), 'ms_side', 0.45, 1300)
    # Cartridge bay: frame, flap bed, the light bar, two lugs.
    Part('bayframe', lambda x, y, z: np.maximum(both(np.maximum(np.abs(x - 65) - 60.8, np.abs(y - 120) - 17.4), np.abs(z - 70) - 3.4, 0.5), -np.maximum(np.abs(x - 65) - 58.4, np.abs(y - 120) - 15.0)), (3, 101, 65), (127, 139, 75), 'ms_gloss', 0.45, 260)
    block('bayfloor', (65, 120, 66.0), (118, 31, 1.6), 'ms_low', 0.3); Part('flap', lambda x, y, z: box(x, y, z, (65, 117.5, 68.0), (106, 15, 3.0), 0.6), (10, 108, 65), (120, 127, 71), 'ms_low', 0.4, 120); Part('bar', lambda x, y, z: both(np.maximum(np.abs(x - 65) - 50, np.abs(y - 129.5) - 3.1), np.maximum(z - 71.4 + 0.25 * np.abs(y - 131), 66 - z), 0.8), (13, 125, 65), (117, 134, 73), 'ms_bar', 0.35, 160)
    for cx in (12.2, 117.8): block('lug', (cx, 126, 69.3), (5.5, 11, 6.5), 'ms_gloss', 0.7)
    # The red panel and its keys, all lying on the slope.
    def flat(x, y, z): return x - 64, (y - 60) * C2 + (z - front(60)) * S2, (z - front(60)) * C2 - (y - 60) * S2
    Part('panel', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 64) - 60.3, np.abs(y - 65.4) - 36.9), np.abs((z - front(y)) * 0.921 + 0.35) - 0.35), (3, 26, 39), (125, 103, 73), 'ms_gloss', 0.4, 160)
    for cx, v in ((-44.4, 27.2), (47.6, 25.9)):
        def key(x, y, z, cx=cx, v=v): X, Y, Z = flat(x, y, z); return both(np.maximum(np.abs(X - cx) - 8.9, np.abs(Y - v) - 3.3), np.abs(Z) - 2.6 + 0.10 * np.maximum(Y - v, 0), 0.6)
        Part('key', key, (64 + cx - 10, 76, 58), (64 + cx + 10, 94, 72), 'ms_key', 0.35, 130)
    def paint(p):
        p.box(0, 0, 120.4, 80.0, RED); V = lambda y: (y - 65.4) / C2; X = lambda x: x - 64
        for a, b, s in ((-57.6, 0.2, 1), (2.2, 59.2, -1)):                                                                                              # the two black keys' beds
            y0, y1 = V(80.9), V(89.3); q = [(a, y1), (b + (2.4 if s > 0 else 0), y1), (b, y0), (a, y0)] if s > 0 else [(a + 2.4, y1), (b, y1), (b, y0), (a, y0)]; m = [(x + (0.9 if i in (0, 3) else -0.9), y + (-0.9 if i < 2 else 0.9)) for i, (x, y) in enumerate(q)]; p.poly([(x + (-0.9 if i in (0, 3) else 0.9), y + (0.9 if i < 2 else -0.9)) for i, (x, y) in enumerate(q)], BK); p.line(q + [q[0], q[1]], WH, 0.28)
        p.sign(words('RESET', 'helvb', '#ecece8', 1.25), X(45.6), V(85.3), 11.5); p.sign(words('PAUSE', 'helvb', '#ecece8', 1.25), X(83), V(85.3), 11.5); p.sign(words('CARTRIDGE INPUT', 'helv', '#1a1214', 1.2), X(60.5), V(96.6), 30)
        p.poly([(X(81) - 2, V(95.2)), (X(81) + 2, V(95.2)), (X(81), V(98.4))], GR); W = WH
        p.line([(X(27), V(69.5)), (X(17), V(69.5)), (X(17), V(57.5)), (X(26), V(57.5))], W); p.line([(X(26), V(53)), (X(20), V(53)), (X(20), V(44.6)), (X(35), V(44.6))], W); p.line([(X(60), V(56.5)), (X(92), V(56.5))], W); p.line([(X(64), V(64)), (X(64), V(56.5))], W); p.line([(X(75), V(50)), (X(75), V(56.5))], W)
        for t, x0, x1, y0, y1 in (('CARTRIDGE', 20.3, 41.8, 67.3, 71.9), ('CARD', 34.5, 56, 42.4, 46.9)): p.box(X((x0 + x1) / 2), V((y0 + y1) / 2), x1 - x0, (y1 - y0) / C2, WH); p.sign(words(t, 'helv', '#1a1214', 1.25), X((x0 + x1) / 2), V((y0 + y1) / 2), 15 if len(t) > 5 else 7.5)
        for t, x0, x1, y0, y1 in (('CONTROL 1', 51.3, 76.4, 64.2, 71.8), ('CONTROL 2', 62.9, 87.1, 42.6, 50)): p.box(X((x0 + x1) / 2), V((y0 + y1) / 2), x1 - x0, (y1 - y0) / C2, RED, WH); p.sign(words(t, 'helv', '#1a1214', 1.25), X((x0 + x1) / 2), V((y0 + y1) / 2), 17.5)
        p.poly([(X(24.3), V(65.4)), (X(24.3), V(47.2)), (X(66.5), V(56.6))], WH); p.poly([(X(25.6), V(63.4)), (X(25.6), V(49.2)), (X(61.5), V(56.5))], BK); p.poly([(X(43.5), V(59.6)), (X(43.5), V(53.1)), (X(59), V(56.5))], (38, 120, 62, 255)); p.sign(words('POWER ON', 'helvb', '#ecece8', 1.1), X(34.4), V(56.5), 15)
        p.box(X(99.8), V(57.5), 23.6, 9.6, WH); p.box(X(99.8), V(57.5), 22.0, 8.0, BK); p.sign(words('TV SYSTEM', 'helvb', '#ecece8', 1.1), X(99.8), V(57.5), 16.5)
        for i in range(140): u = -56.6 + i * 0.815; p.line([(u, V(33.6)), (u + 1.6, V(37.2))], BK, 0.36)
    def on2(x, y, h=6.0): return (x, y - h * S2, front(y) + h * C2)
    def on1(x, y, h=6.0): q = math.radians(L1); return (x, y - h * math.sin(q), strip(y) + h * math.cos(q))
    put(canvas(120.4, 80.0, paint), on2(64, 65.4), 120.4, lean=-L2, gloss=0.75, name='panel')
    put(sg.sega('#b9babd'), on2(-121.5, 89), 20.5, lean=-L2, gloss=0.6, name='maker'); put(words('MASTER SYSTEM/Power Base', SERIF, '#c9cacc', 1.14), on2(-68.5, 87.6), 79, lean=-L2, gloss=0.5, name='name')
    put(canvas(366, 1, lambda p: p.box(0, 0, 364, 0.7, RED), 6), on1(0, 25.2), 366, lean=-L1, gloss=0.5, name='line')
    def sign(t, w, fill=None, tri=True):
        a = words(t, 'helvb', '#ecece8', 1.3)
        def paint(p): p.box(0, 1.1, w, 5.0, fill, WH, 0.35); p.sign(a, 0, 1.1, w * 0.68); tri and p.poly([(-0.9, -2.2), (0.9, -2.2), (0, -3.6)], WH)
        return canvas(w + 1, 8, paint)
    for t, x, w, f, tri in (('POWER', -141, 30.5, RED, True), ('CONTROL 1', -18, 32, None, True), ('CONTROL 2', 14.6, 32, None, True), ('CARD INPUT', 138, 31, None, False)): put(sign(t, w, f, tri), on1(x, 9.6), w + 1, lean=-L1, gloss=0.5, name='sign')
    put(canvas(5, 5, lambda p: p.poly([(2, 2), (2, -2), (-2, 0)], GR)), on1(118.6, 9.8), 5, lean=-L1, gloss=0.5, name='sign')
    Part('power', lambda x, y, z: both(np.maximum(np.abs(x + 139.5) - 14.2, np.abs(z - 19.5) - 9.3), np.maximum(-y - 2.4, y - 4), 0.5), (-155, -3, 9), (-124, 5, 30), 'ms_key', 0.4, 130)
    for cx in (-16, 16): sg.nine(cx, 9.3, 21)
    Part('portrim', lambda x, y, z: np.maximum(np.maximum(np.abs(x + 0.5) - 31.0, np.abs(z - 21.2) - 5.4), np.abs(y - 2.6) - 0.5) if False else cut(np.maximum(np.maximum(np.abs(x + 0.5) - 31.0, np.abs(z - 21.2) - 5.4), np.abs(y - 2.4) - 0.6), np.minimum(sg.dee(x + 16, z - 21, 20, 10, 2.5), sg.dee(x - 16, z - 21, 20, 10, 2.5)), 0.1), (-33, 1, 15), (32, 4, 28), 'ms_low', 0.35, 300)
    block('cardbed', (83, 25.6, 21.5), (54, 1, 5), 'ms_deep', 0.2); block('backbed', (-107, 157, 29), (82, 1, 16), 'ms_deep', 0.2)
    W = '#d8d8d8'; zb = 21.4; ring_ = lambda x, r, m='ms_low': Part('jack', lambda X, Y, Z: np.maximum(np.maximum(length(X - x, Z - 29.5) - r, 0.9 * r - length(X - x, Z - 29.5) if r > 6 else r * 0.45 - length(X - x, Z - 29.5)), np.abs(Y - 163.5) - 3.6), (x - r - 1, 159, 29.5 - r - 1), (x + r + 1, 168, 30.5 + r), m, 0.3, 120)
    ring_(-78.2, 6.4, 'k_steel'); ring_(-119.2, 4.0, 'k_gold'); ring_(-140.1, 3.4)
    block('chsw', (-103.5, 163.5, 29.5), (3.6, 4, 5.4), 'ms_key', 0.4)
    for i in range(5): q = math.radians(180 * i / 4); knob('pin', (-78.2 + 3.6 * math.cos(q), 162, 29.5 + 3.6 * math.sin(q)), 0.6, 5, 'k_steel', 1, 0.2, 0.2, 24)
    for t, x, w in (('A/V OUT', -78.2, 12), ('CH3-CH4', -101.9, 12.5), ('RF OUT', -119.2, 10), ('AC-ADAPTOR', -139, 16.5)): put(words(t, 'helvb', W, 0.9), (x, 174, zb), w, 'back', gloss=0.5, name='word')
    for s in (-1, 1):
        for y in (18, 150): knob('foot', (s * 165, y, 0.9), 7, 1.8, 'k_rubber', light=60)


def pad(at=None):
    def outline(x, y): return rounded2(x, y, 126, 53, 2.2)
    def pit(x, y): return np.minimum(rounded2(x + 30.6, y, 47, 60, 0.3), rounded2(x - 24, y + 5.4, 75.5, 29.6, 0.3))
    def body(x, y, z):
        a = both(outline(x, y) + np.where(z < -12, 0.05 * (-12 - z), 0), np.maximum(z, -23.5 - z), 1.0); w = pit(x, y); a = cut(a, np.maximum(w - 1.4 * np.clip((z + 2.4) / 2.4, 0, 1), -2.4 - z), 0.15)
        a = cut(a, np.maximum(np.abs(z + 12.2) - 0.4, -(outline(x, y) + 1.0)), 0.15); a = cut(a, np.maximum(rounded2(x + 31.5, y, 35.2, 35.6, 12.6), -5.5 - z), 0.3)
        for cx in (25, 46): a = cut(a, np.maximum(length(x - cx, y + 7.6) - 7.9, -6 - z), 0.3)
        return cut(a, np.maximum(length(y - 9, z + 9) - 3.6, 61.5 - x), 0.3)
    Part('body', body, (-64, -28, -24), (65, 28, 1), 'mp_body', 0.45, 1500, at)
    def face(x, y, z): a = np.maximum(np.maximum(pit(x, y) + 0.15, np.abs(y) - 26.0), np.abs(z + 2.35) - 0.3); a = cut(a, rounded2(x + 31.5, y, 35.2, 35.6, 12.6), 0.1); return cut(a, np.minimum(length(x - 25, y + 7.6), length(x - 46, y + 7.6)) - 7.9, 0.1)
    Part('face', face, (-55, -27, -3), (63, 27, -1.5), 'mp_face', 0.35, 420, at)
    block('bed', (8, 0, -6.2), (100, 40, 0.8), 'ms_deep', 0.2, light=12, at=at)
    Part('steel', lambda x, y, z: np.maximum(np.maximum(np.abs(x + 55.4) - 1.25, np.abs(y) - 26.0), np.abs(z + 1.1 + 0.9 * (x + 55.4)) - 0.35), (-58, -27, -4), (-53, 27, 2), 'mp_steel', 0.3, 60, at)
    def dpad(x, y, z):
        X = x + 31.5; Y = y; w = rounded2(X, Y, 31.8, 32.2, 11); r = length(X, Y); m = 0.9 - 0.004 * r * r; a = both(w, np.maximum(z - m, -6 - z), 1.1); a = cut(a, ball(x, y, z, (-31.5, 0, 3.4), (6.0, 6.0, 4.2)), 0.5)
        bars = np.minimum(rounded2(np.abs(X) - 10, Y, 5.2, 1.5, 0.7), rounded2(X, np.abs(Y) - 10, 1.5, 5.2, 0.7)); a = union(a, np.maximum(bars, np.abs(z - m) - 0.55), 0.25)
        U = np.abs(X) - 7.6; V = np.abs(Y) - 7.6; return union(a, np.maximum(np.maximum(-np.minimum(U, V) - 0.9, np.maximum(-U * 0 + U + V - 1.0, -99)), np.maximum(np.abs(z - m) - 0.5, -np.minimum(U, V) - 1.0)), 0.25)
    Part('dpad', dpad, (-49, -18, -7), (-14, 18, 3), 'mp_key', 0.3, 620, at)
    Part('stick', lambda x, y, z: union(union(both(length(x + 31.5, y) - 1.9, np.abs(z - 5) - 6, 0.3), rod(x, y, z, (-31.5, 0, 0.2), 4.8, 2.4, 2, 0.8), 1.6), ball(x, y, z, (-31.5, 0, 12.2), (3.9, 3.9, 3.8)), 0.8), (-38, -7, -2), (-25, 7, 19), 'mp_key', 0.3, 420, at)
    for cx in (25, 46): knob('button', (cx, -7.6, -1.2), 6.6, 7.0, 'mp_btn', e=0.8, light=240, at=at, dish=0.3)
    def paint(p):
        p.box(-6.4, 2, 41.6, 43, None, RED, 0.5, 2.2); p.box(-6.4, 23.4, 29.5, 4.2, BK); g = (-6.4, 0.2); p.box(*g, 38.6, 40.8, GR)
        for a in (-1, 1):
            for b in (-1, 1): p.line([(g[0] + a * 19.3, g[1] + b * 20.4), (g[0] + a * 12, g[1] + b * 12.8)], BK, 1.0)
        for a, b in ((0, 17.9), (0, -18.0)): s = 1 if b > 0 else -1; p.poly([(g[0] - 0.9, b), (g[0] + 0.9, b), (g[0], b + s * 1.5)], WH)
        for a in (-1, 1): p.poly([(g[0] + a * 17.0, 0.9), (g[0] + a * 17.0, -0.9), (g[0] + a * 18.5, 0)], WH)
        p.sign(words('CONTROL PAD', SERIFB, '#ecece8', 1.12), -6.4, 23.6, 27.5); p.box(-6.5, 0, 35.4, 35.8, (0, 0, 0, 0), None, 0, 12.7)
    put(canvas(58, 54, paint), (-25.0, 0, 20), 58, gloss=0.85, name='panel', frame=at)
    def paint2(p):
        for i in range(16): p.line([(-20.3 + i * 1.42, 7.6), (-20.3 + i * 1.42, -12.4)], (150, 150, 152, 255), 0.22)
        p.sign(sg.sega('#f0f0ee'), -9.8, -2.7, 17.2)
        for cx, t in ((12.6, '1  START'), (33.7, '2')): p.box(cx, -3, 18.8, 20.2, GR); p.box(cx, 10.1, 18.8, 3.4, RED); p.sign(words(t, 'helvb', '#ecece8', 1.35), cx + (0.6 if len(t) > 2 else -4.2), 10.1, 13 if len(t) > 2 else 1.5); p.oval(cx, -2.6, 16, 16, (0, 0, 0, 0))
    put(canvas(87, 30, paint2), (12.4, -5.0, 20), 87, gloss=0.85, name='panel2', frame=at)
    Part('grommet', lambda x, y, z: np.maximum(length(y - 9, z + 9) - 3.2, np.abs(x - 64) - 3.2), (60, 4, -14), (68, 14, -4), 'sg_wire', 0.35, 80, at)


def plug(): sg.plug9()
