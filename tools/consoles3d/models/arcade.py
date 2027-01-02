"""
Sega New Astro City arcade cabinet (Japan, 1994/95), two players, as a model in 1:5 (the real one: 750 x 905 x 1445 mm, Sega's own sales sheet).
Side outline traced from a straight side view, checked against the 1:100 drawings on the sales sheets; front from four photographs; the control panel after a flat scan of the real one (hard--candy.com and wiki.arcadeotaku.com,
looked at only, nothing of them is used). Lettering "ASTRO CITY" and "NEW" redrawn from the sales sheet. Left plain because no photo shows it: the back's door. The card with a game's moves is left empty.
"""
import functools
from kit import *
import sg

SETS = {'arcade': dict(console=('arcade_console', 0, 0, -18), pad=None, cam=(-22, 16, 1.0))}
mat('ac_white', '#e4e4e2', 0.3, 0.012, 0.35); mat('ac_beige', '#d9d1bd', 0.42, 0.02); mat('ac_black', '#0c0c0e', 0.16, 0.0, 0.8); mat('ac_tube', '#3b3a4c', 0.06, 0.0, 1.0); mat('ac_grille', '#151516', 0.75, 0.05); mat('ac_steel', '#a9abad', 0.32, 0.0, 0.0, 0.8); mat('ac_silver', '#b3b7bb', 0.36, 0.01, 0.1, 0.4)
mat('ac_deep', '#09090a', 0.85); mat('ac_green', '#2fae55', 0.22, 0.0, 0.6); mat('ac_pink', '#e5649b', 0.22, 0.0, 0.6); mat('ac_yellow', '#eab62c', 0.22, 0.0, 0.6); mat('ac_lamp', '#3fae63', 0.3, 0.0, 0.4, 0, 0.25); mat('ac_sign', '#1f6b55', 0.25, 0.0, 0.6, 0, 0.2); mat('ac_shoe', '#1b1b1d', 0.6, 0.02); mat('ac_card', '#9fb3ab', 0.14, 0.0, 0.9)
K = 5.0; MAG = '#d2188f'; YEL = '#f3e23a'

FRONT = [(292, 690), (312, 722), (351, 836), (401, 961), (487, 1110), (546, 1189), (596, 1268)]   # the curved face: (from the front edge, height)
_c = curve(FRONT, 120, closed=False, smooth=0.0); CY, CZ = _c[:, 0], _c[:, 1]
face = lambda Z: np.interp(Z, CZ, CY)
BODY = [(250, 12), (238, 300), (234, 470), (226, 500), (205, 519), (170, 531), (100, 541), (14, 551), (6, 560), (3, 612), (10, 622), (190, 636), (240, 645), (272, 662)] + [tuple(p) for p in _c] + [(600, 1276), (828, 1276), (836, 1225), (870, 1080), (901, 960), (905, 900), (905, 700), (899, 640), (880, 585), (851, 530), (842, 490), (838, 12)]
HEAD = [(590, 1266), (600, 1284), (632, 1296), (651, 1330), (663, 1385), (667, 1437), (676, 1445), (772, 1445), (781, 1438), (832, 1276), (832, 1266)]
body2 = Flat(BODY, 1.5, pad=60, soft=5.0); head2 = Flat(HEAD, 1.5, pad=60, soft=3.0)


def width(Y, Z):
    """Half the width: the front part stands out, a slanting flank leads to the slimmer back."""
    s = Y - 470 - 0.47 * np.maximum(Z - 560, 0); return 375 - 23 * np.clip(s / 52, 0, 1)
def bow(X): return 15 * np.clip((np.abs(X) - 150) / 190, 0, 1.2) ** 1.3
def scr(Z): return np.interp(Z, [850, 1175], [face(850) + 34, face(1175) + 30])


def shell():
    def f(x, y, z):
        X, Y, Z = x * K, y * K, z * K; a = np.abs(X); yy = Y - np.where(Y < 230, bow(X) * np.clip((230 - Y) / 60, 0, 1), 0); d = both(body2(yy, Z), (a - width(Y, Z)) * 0.95, 22.0)
        d = np.maximum(d, -(375 + 52 - a - np.maximum(0, 52 - Y)) - 20 if 0 else length(np.maximum(a - 330, 0), np.maximum(55 - Y, 0)) - 55 + 10 * 0)
        # The black face's bed, the two lines where the tray and the front come off, the doors.
        d = cut(d, np.maximum(rounded2(X, Z - 1008, 662, 464, 14), Y - face(Z) - 12), 2.0); d = cut(d, np.maximum(rounded2(X, Z - 1010, 560, 330, 8), Y - face(Z) - 90), 2.0)
        ln = np.maximum(np.abs(Z - 548 - 0.02 * Y) - 1.6, np.maximum(365 - a, Y - 470)) ; ln = np.minimum(ln, np.maximum(np.abs(Y - 186) - 1.6, np.maximum(545 - Z, 0 * Z - 1) - 0)); ln = np.minimum(ln, np.maximum(np.abs(Y - 466) - 1.8, np.maximum(365 - a, Z - 548)))
        skin = np.minimum(np.minimum(width(Y, Z) - a, 99), np.minimum(-body2(yy, Z), 99)); d = cut(d, fine(np.maximum(ln, skin - 4)), 0.8)
        dr = functools.reduce(np.minimum, [np.abs(rounded2(X - cx, Z - cz, w, h, 9)) - 2.2 for cx, cz, w, h in ((-150, 271, 318, 452), (185, 402, 230, 192), (170, 170, 260, 250))]); d = cut(d, fine(np.maximum(dr, Y - 262)), 0.8)
        d = cut(d, np.maximum(rounded2(X - 188, Z - 342, 40, 36, 3), Y - 275), 1.0); d = cut(d, np.maximum(rounded2(X - 104, Z - 438, 30, 16, 2), Y - 246), 0.8); d = cut(d, np.maximum(rounded2(X + 108, Z - 470, 34, 18, 2), Y - 246), 0.8)
        # The instruction strip's bed and the coin plate's.
        d = cut(d, np.maximum(rounded2(X + 38, Y - 219, 456, 50, 2), 636 + (Y - 190) * 0.25 - Z), 0.8)
        # Behind: four rows of slots, the door's line.
        v = np.maximum(np.maximum(np.abs(a - 120) - 95, np.abs(np.mod(Z - 700 + 22.5, 45) - 22.5) - 7), np.maximum(np.abs(Z - 767) - 95, 893 - Y)); d = cut(d, v, 1.5); d = cut(d, fine(np.maximum(np.abs(rounded2(X, Z - 270, 560, 400, 10)) - 2.2, 833 - Y)), 0.8)
        # Three screw pockets along the seam on each side.
        for zz in (535, 285, 40): d = cut(d, length((Y - 486) * 0.55, (Z - zz) * 1.0, (a - width(Y, Z) - 2) * 0.8) - 9.5, 2.0)
        return d / K
    Part('shell', f, (-76, -1, 1), (76, 183, 257), 'ac_white', 0.55, 9000)


def head():
    def f(x, y, z):
        X, Y, Z = x * K, y * K, z * K; a = np.abs(X); w = 375 - 0.00 * Z - 34 * np.clip((Z - 1276) / 169, 0, 1) - 12 * np.clip((Y - 640) / 190, 0, 1)
        d = both(both(head2(Y, Z), (a - w) * 0.97, 26.0), (a + (Z - 1445) * 0.9 - 300) * 0.74, 60.0); plate = 612 + (Z - 1285) * 0.80; strip = 686 - (Z - 1378) * 0.30
        hole = np.maximum(rounded2(X, Z - 1354, 650 - 0.28 * (Z - 1285), 150, 26), Y - np.where(Z < 1378, plate, strip)); return cut(d, hole, 3.0) / K
    Part('head', f, (-76, 117, 252.6), (76, 168, 290), 'ac_white', 0.5, 3200)
    Part('joint', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 71.5, np.abs(z - 255.0) - 0.5), np.maximum(122.5 - y, y - 162)), (-75, 119, 253), (75, 166, 257), 'ac_deep', 0.5, 60)
    Part('plate', lambda x, y, z: np.maximum(rounded2(x, z - 266.2, 128.5, 18.4, 3.0), np.abs(y - (612 + (z * 5 - 1285) * 0.80) / 5 + 0.2) - 0.35), (-66, 121, 256), (66, 140, 277), 'ac_beige', 0.3, 260)
    Part('visor', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 62.5 + np.maximum(z - 283, 0) * 0.9, np.maximum(276.0 - z, z - 285.6)), np.abs(y - (686 - (z * 5 - 1378) * 0.30) / 5 + 0.15) - 0.35), (-64, 130, 275), (64, 140, 287), 'ac_lamp', 0.35, 160)
    for s in (-1, 1):
        Part('box', lambda x, y, z, s=s: cut(both(rounded2(x - s * 41.5, z - 265.6, 25.0 + (y - 117.6) * 0.1, 18.0, 2.0), np.maximum(117.4 - y, y - 133), 0.8), np.maximum(rounded2(x - s * 41.5, z - 265.6, 21.6, 14.8, 0.6), y - 118.2), 0.15), (s * 41.5 - 15, 116, 255), (s * 41.5 + 15, 134, 276), 'ac_beige', 0.35, 340)
        Part('grille', lambda x, y, z, s=s: cut(np.maximum(rounded2(x - s * 41.5, z - 265.6, 21.5, 14.7, 0.6), np.abs(y - 118.5) - 0.5), fine(np.maximum(length(np.mod(x, 1.3) - 0.65, np.mod(z, 1.3) - 0.65) - 0.4, y - 118.6)), 0.05), (s * 41.5 - 12, 117, 257), (s * 41.5 + 12, 120, 274), 'ac_grille', 0.3, 60)
    ly = lambda z: (612 + (z * 5 - 1285) * 0.80) / 5
    Part('sign', lambda x, y, z: np.maximum(rounded2(x, z - 266.0, 56.5, 17.0, 0.8), np.abs(y - ly(z) + 0.9) - 0.9), (-30, 118, 256), (30, 138, 276), 'ac_sign', 0.3, 120)
    put(canvas(55.6, 21.4, marquee, 34), (0, ly(266.0) - 1.7, 266.0), 55.6, face='front', lean=math.degrees(math.atan(0.80)), gloss=0.7, reach=2.5, name='marquee')
    put(words('FLAT SQUARE 29', 'mich', '#d2459a', 1.25), (0, (686 - (1403 - 1378) * 0.30) / 5 - 0.5, 280.6), 50.0, face='front', lean=-16.7, name='flat', gloss=0.3, reach=3.0)
    for s in (-1, 1): knob('hs', (s * 58.5, ly(262) - 0.4, 262.0), 0.9, 0.5, 'ac_steel', 1, 0.15, light=24)


def marquee(p):
    p.box(0, 0, 56, 21.6, '#0b0f0e', r=0.6); p.box(0, 2.2, 53, 14.6, '#1c8c6a', r=1.6)
    for i in range(6): p.box(0, 3.6 + i * 1.0, 53 - (2.4 if i == 5 else 0), 0.10, '#0d4a3a')
    p.sign(sg.sega('#8fd0e8'), 0, 8.0, 5.4); p.sign(art('w_NewAstro', colour='#0b0f0e'), 0.35, 5.2, 15.0); p.sign(art('w_NewAstro', colour=YEL), 0, 5.5, 15.0)
    p.sign(art('w_AstroCity', colour='#0b0f0e'), 0.4, 0.1, 44.5); p.sign(art('w_AstroCity', colour='#e0359c'), 0, 0.45, 44.5); p.sign(words('HI-QUALITY  GRAPHICS  &  SOUNDS', 'helvb', YEL, 1.1), 0, -5.6, 37.0); p.sign(words('This cabinet allows impressive and exciting games to be reproduced.', 'helv', '#9fd8c4', 1.15), 0, -8.4, 48.0)


def monitor():
    def frame(x, y, z):
        X, Y, Z = x * K, y * K, z * K; q = Y - face(Z); d = np.maximum(rounded2(X, Z - 1008, 656, 458, 12), np.maximum(5 - q, q - 80)); t = np.clip((q - 5) / 32, 0, 1); d = cut(d, rounded2(X, Z - 1010, 556 - 30 * t, 328 - 22 * t, 10) * 0.9, 1.5)
        return cut(d, np.maximum(rounded2(X, Z - 1010, 580, 352, 12), q - 8.5), 0.8) / K * 0.85
    Part('bezel', frame, (-67, 60, 154), (67, 136, 249), 'ac_black', 0.45, 2600)
    def tube(x, y, z): X, Y, Z = x * K, y * K, z * K; u, v = X / 275, (Z - 1012) / 160; return np.maximum(rounded2(X, Z - 1010, 546, 330, 20), np.abs(Y - scr(Z) - 18 * (u * u * 0.8 + v * v * 0.5) - 6) * 0.85 - 5) / K
    Part('tube', tube, (-56, 66, 168), (56, 128, 237), 'ac_tube', 0.5, 700)


P2MM = lambda u, v: ((u - 942) / 3.07, (222 - v) / 3.07)
STICKS = [P2MM(218, 213), P2MM(1279, 209)]; STARTS = [P2MM(891, 196), P2MM(992, 196)]
KEYS = [[P2MM(*q) for q in ((413, 140), (510, 98), (615, 116), (392, 255), (490, 212), (597, 230))], [P2MM(*q) for q in ((1465, 152), (1555, 93), (1661, 93), (1465, 267), (1555, 209), (1661, 209))]]
PY = 92.0; top = lambda Y: 623 + (Y - 14) * 0.074   # the middle of the metal panel, and the tray's top


def sheet_(p):
    """The metal panel's print: silver, two black fields with their lines, the black trapezium in the middle (positions from the flat scan)."""
    G = '#4f9a25'; PK = '#b96a9e'; W = '#d8dadb'; k = lambda u, v: P2MM(u, v); B = '#0e0e10'
    def quad(pts, c): p.poly([k(*q) for q in pts], c)
    for pts, c in (([(50, 46), (1834, 46), (1834, 322), (1140, 322), (1064, 112), (820, 112), (746, 322), (50, 322)], W), ([(53, 49), (1831, 49), (1831, 319), (1143, 319), (1067, 109), (817, 109), (743, 319), (53, 319)], B)): quad(pts, c)
    for i in range(5):
        v = 267 + i * 11.2; quad([(70, v - 1.3), (746 - (v - 267) * 0.4, v - 1.3), (746 - (v - 267) * 0.4, v + 1.3), (70, v + 1.3)], G); quad([(1140 + (v - 267) * 0.4, v - 1.3), (1814, v - 1.3), (1814, v + 1.3), (1140 + (v - 267) * 0.4, v + 1.3)], G)
    for u in (110, 1141):
        quad([(u, 94), (u + 8, 94), (u + 8, 134), (u, 134)], PK)
        for i, t in enumerate(('High - resolution graphics and', 'stereo - of - the - art sound', 'double your playing enjoyment!')): a = k(u + 126, 99.5 + i * 15); p.sign(words(t, 'helvb', W, 1.15), a[0], a[1], 218 / 3.07)
    quad([(741, 398), (812, 148), (822, 134), (840, 130), (1044, 130), (1062, 134), (1072, 148), (1143, 398)], B)
    a = k(883, 253); p.sign(words('1 PLAY', 'helvb', W), a[0], a[1], 72 / 3.07); a = k(1000, 253); p.sign(words('2 PLAY', 'helvb', W), a[0], a[1], 72 / 3.07); quad([(818, 253), (842, 246), (842, 260)], PK); quad([(1066, 253), (1042, 246), (1042, 260)], PK)
    a = k(943, 292); p.sign(sg.sega('#3c93c4'), a[0], a[1], 68 / 3.07); quad([(781, 311), (904, 311), (901, 319), (778, 319)], G); quad([(982, 311), (1106, 311), (1109, 319), (985, 319)], G)
    a = k(943, 315); p.sign(art('w_AstroCity', crop=(0.634, 0, 1, 1), colour=G), a[0], a[1], 50 / 3.07); a = k(943, 342); p.sign(art('w_AstroCity', crop=(0, 0, 0.567, 1), colour='#d8d98a'), a[0], a[1], 168 / 3.07); a = k(943, 364); p.sign(words('AERO  DYNAMIC  SHAPE', 'helvb', PK, 1.2), a[0], a[1], 175 / 3.07)
    for i in range(6): v = 330 + i * 7.3; quad([(775 - i * 2.3, v - 1), (852, v - 1), (852, v + 1), (774 - i * 2.3, v + 1)], PK); quad([(1036, v - 1), (1112 + i * 2.3, v - 1), (1112 + i * 2.3, v + 1), (1036, v + 1)], PK)
    for u in (558, 1326): a = k(u, 354); p.sign(words('POWER  CONTROL  SYSTEM', 'helvb', '#c4c8cb', 1.4), a[0], a[1], 308 / 3.07)


def controls():
    lean = math.degrees(math.atan(0.074))
    def panel(x, y, z): X, Y, Z = x * K, y * K, z * K; u, v = X, Y - PY; low = -58 + 14 * np.clip((np.abs(u) - 165) / 135, 0, 1); return np.maximum(both(both(np.abs(u) - 303, v - 60, 8), low - v, 22), np.abs(Z - top(Y) - 1.2) - 1.6) / K
    Part('panel', panel, (-62, 5, 123), (62, 32, 128), 'ac_silver', 0.3, 260); put(canvas(607, 122, sheet_, 4.0), (0, PY / K, (top(PY) + 2.8) / K), 607 / K, lean=-lean, gloss=0.5, reach=0.5, name='panel')
    for (cx, cy) in [(-298, 55), (298, 55), (-298, -27), (298, -25), (0, 56.5), (0, -56)]: knob('ps', (cx / K, (PY + cy) / K, (top(PY + cy) + 4.5) / K), 0.95, 0.5, 'ac_steel', 2, 0.25, light=30)
    for (cx, cy), ks, m in zip(STICKS, KEYS, ('ac_green', 'ac_pink')):
        X0, Y0 = cx / K, (PY + cy) / K; h = (top(PY + cy) + 2.8) / K; knob('dust', (X0, Y0, h + 0.5), 4.0, 0.5, 'ac_shoe', 2, 0.25, light=60); knob('shaft', (X0, Y0, h + 10), 0.95, 10, 'ac_steel', 2, 0.1, light=40); knob('sleeve', (X0, Y0, h + 2.6), 1.5, 2.6, 'ac_shoe', 2, 0.3, light=40)
        Part('ball', lambda x, y, z, X0=X0, Y0=Y0, h=h: length(x - X0, y - Y0, z - h - 12.2) - 3.5, (X0 - 4, Y0 - 4, h + 8), (X0 + 4, Y0 + 4, h + 16.5), m, 0.25, 260)
        for bx, by in ks: button(bx, by, m, 3.3)
    for bx, by in STARTS: button(bx, by, 'ac_yellow', 2.7)


def button(bx, by, m, r):
    X0, Y0 = bx / K, (PY + by) / K; h = (top(PY + by) + 2.8) / K
    Part('rim', lambda x, y, z: np.maximum(both(length(x - X0, y - Y0) - r, z - h - 0.75, 0.45), np.maximum(r * 0.74 - length(x - X0, y - Y0), h - 0.3 - z)), (X0 - 4, Y0 - 4, h - 1), (X0 + 4, Y0 + 4, h + 2), m, 0.2, 130); knob('cap', (X0, Y0, h + 1.35), r * 0.71, 1.6, m, 2, 0.35, light=90, dish=-0.15)


def fittings():
    # Instruction strip under glass in its steel frame, the coin slot, the price plate (left without a game's card).
    zz = lambda Y: 636 + (Y - 190) * 0.25 + 1.5; lean = math.degrees(math.atan(0.25))
    Part('strip', lambda x, y, z: np.maximum(rounded2(x * K + 38, y * K - 219, 452, 47, 2), np.abs(z * K - zz(y * K)) - 2.5) / K, (-55, 38, 126), (40, 50, 131), 'ac_card', 0.35, 90)
    Part('steel', lambda x, y, z: np.maximum(np.maximum(rounded2(x * K + 38, y * K - 219, 454, 49, 2), -rounded2(x * K + 38, y * K - 219, 414, 36, 2)), np.abs(z * K - zz(y * K) - 1.5) - 3) / K, (-55, 38, 126), (40, 50, 132), 'ac_steel', 0.3, 200)
    block('coin', (219 / K, 219 / K, 129.4), (5.4, 8.8, 2.0), 'ac_beige', 0.5, step=0.3, light=90); block('coinin', (219 / K, 219 / K, 130.45), (1.0, 5.2, 0.3), 'ac_deep', 0.1, light=12)
    put(canvas(66, 30, lambda p: (p.box(0, 0, 66, 30, '#1b1b1d', r=2), p.box(-18, 0, 20, 20, '#e6e6e2', r=1), p.box(-18, 2, 9, 2.4, '#1b1b1d'), p.sign(words('¥100', 'helvb', '#d8433b'), 14, 4, 28), p.sign(words('1 PLAY', 'helvb', '#e6e6e2'), 14, -8, 22)), 6), (288 / K, 219 / K, 129.6), 66 / K, lean=-lean, gloss=0.4, reach=3.0, name='price')
    # Locks with their steel rings, the coin door's hinge, the coin return, the plinth.
    for cx, cz in ((-146, 462), (100, 405), (76, 165)):
        knob('lock', (cx / K, 47.3, cz / K), 2.0, 1.4, 'ac_steel', 1, 0.3, light=70); knob('lockin', (cx / K, 46.5, cz / K), 1.1, 0.4, 'ac_silver', 1, 0.1, light=40); block('key', (cx / K, 46.25, cz / K), (0.3, 0.2, 1.2), 'ac_deep', 0.05, light=12)
    for cz in (350, 455): knob('hinge', (61.5, 47.2, cz / K + 3), 0.8, 6, 'ac_steel', 2, 0.1, light=40)
    block('return', (188 / K, 54.2, 342 / K), (7.6, 0.6, 6.8), 'ac_silver', 0.1, light=12); block('meter', (104 / K, 49.0, 438 / K), (5.8, 0.4, 3.0), 'ac_black', 0.1, light=12); block('meter2', (-108 / K, 48.6, 470 / K), (6.6, 0.4, 3.4), 'ac_black', 0.1, light=12)
    block('plinth', (0, 109, 2.2), (138, 114, 4.4), 'ac_shoe', 0.5, light=60)
    for s in (-1, 1):
        for cz in (535, 285, 40): knob('ss', (s * 74.0, 97.4, cz / K), 0.7, 0.5, 'ac_steel', 0, 0.1, light=24)


def flank(p):
    """The green band with its name, drawn along the slope: x runs downhill, y to the front."""
    G = '#8ccf2c'; D = '#23352a'; L = 354
    p.poly([(-L + 26, 23), (L - 42, 23), (L - 42, 3), (-180, 3), (-206, -16), (-L + 26, -16)], G); p.line([(-L + 26, -17), (-206, -17), (-180, 2), (L - 42, 2)], D, 2.0); p.line([(L - 41, 2), (L - 41, 23)], D, 1.4)
    for i in range(4): u = -L + 3 + i * 6.5; p.line([(u, 23), (u, -24)], G if i % 2 == 0 else '#6f9d2a', 3.2)
    for i in range(4): u = L - 30 + i * 8; p.line([(u, 24), (u, -24)], G if i % 2 == 0 else '#6f9d2a', 3.2)
    for i in range(5): p.line([(-172, -9 - i * 4.4), (-18, -9 - i * 4.4)], '#c9d6b4', 1.0)
    p.sign(art('w_AstroCity', colour='#16211b'), 161 + 2.2, -15.5 - 2.2, 300); p.sign(art('w_AstroCity', colour=G), 161, -15.5, 300)


def console():
    shell(); head(); monitor(); controls(); fittings(); a = 65.06
    for f, x in (('left', -90), ('right', 90)): put(canvas(708, 60, flank if f == 'left' else flank_up, 4.0), (x, 548.5 / K, 918.5 / K), 708 / K, face=f, turn=-a if f == 'left' else a, gloss=0.3, name='flank')


def flank_up(p):
    """The other side: the same band, its name reads uphill (so the plain shapes are mirrored, the letters are not)."""
    class M:
        poly = staticmethod(lambda pts, c: p.poly([(-x, y) for x, y in pts], c)); line = staticmethod(lambda pts, c, w: p.line([(-x, y) for x, y in pts], c, w)); sign = staticmethod(lambda a, x, y, w: p.sign(a, -x + (4.4 if abs(x - 163.2) < 0.01 else 0), y, w))
    flank(M)
