"""
Sega NAOMI (1998): the cream system box with a game cartridge in it. Size 330 x 270 x 88 mm: a dealer's 340 x 270 x 90 with the brackets, checked against the width of its 15-pin socket (30.8 mm) on a straight photo of the
connector side. Places from photos straight above, of the connector side and two three-quarter views (arcade-game-sales.com, coinopexpress.com, wiki.arcadeotaku.com; looked at only). Not on any picture found, so kept plain:
back, right side and underside. The cartridge's label is set after the one on the photos.
"""
from kit import *
import sg

SETS = {'naomi': dict(console=('naomi_console', 0, 0, 24), pad=None, cam=(-16, 33, 1.0))}
mat('na_body', '#dbd8cc', 0.44, 0.03); mat('na_low', '#d3d0c4', 0.46, 0.03); mat('na_cart', '#dddacf', 0.42, 0.03); mat('na_dark', '#0b0c0b', 0.85); mat('na_board', '#1d5a38', 0.35, 0.02, 0.3); mat('na_blue', '#2f68ac', 0.4, 0.01); mat('na_white', '#dedcd0', 0.45, 0.01); mat('na_plate', '#9a9fa3', 0.35, 0.01, 0, 0.8); mat('na_badge', '#dcd6c0', 0.3, 0.0, 0.5); mat('na_black', '#131315', 0.4)
L, D, T, LOW = 330.0, 270.0, 88.0, 5.5
Y = lambda px: 270 - (px - 33) * 0.1534
Z = lambda v: 4 + (555 - v) * 0.1534
_arc = curve([(290, 300), (290.5, 220), (290, 160), (284, 105), (268, 62), (243, 28), (214, 3), (190, -14)], 200, closed=False)
_in = np.vstack([_arc, [(-200, -14), (-200, 300)]]); inner = Flat(_in, 1.0, 60, 1.0)


def logo():
    a = art('s_naomi').copy(); k = a[..., :3].min(-1) > 0.55; a[k, :3] = 0.07; return a


def skin(x, y):
    """The lid's height: the big arc falls to the ribbed side, fine ribs run out beside the vent, hollows for the fingers before and behind the cartridge."""
    a = inner(x, y); wide = np.interp(y, [0, 60, 130, 270], [34, 20, 15, 14]); s = np.clip(a / wide + 0.15, 0, 1); z = T - LOW * s * s * (3 - 2 * s)
    saw = np.abs(np.mod(y, 5.45) / 5.45 - 0.5) * 2; groove = np.clip((saw - 0.25) / 0.5, 0, 1); z = z - 1.5 * groove * np.clip((a - wide * 0.8) / 2.5, 0, 1)
    left = np.clip((98 - x) / 60, 0, 1) * np.clip((54 - y) / 3, 0, 1); z = z - 1.2 * groove * left
    for c, e in ((129, -1), (260, 1)): u = (x - 148) / 74; q = np.clip(1 - u * u, 0, 1); dy = (y - c) * e; z = z - 4.2 * q * q * np.clip(1 - dy / (13 * q + 0.5), 0, 1) * (dy > -14)
    return z


def bay(x, y): u = np.clip(1 - np.square((x - 148) / 62), 0, 1); return rounded2(x - 144.5, y - 194.5, 262, 131.5, 8) - 3.5 * u * u * (np.abs(y - 194.5) > 40)


def lid():
    def f(x, y, z):
        edge = rounded2(x - L / 2, y - D / 2, L, D, 9); rib = np.clip((x - L + 6) / 4, 0, 1) * np.clip((y - 4) / 3, 0, 1) * 1.2 * np.clip((np.abs(np.mod(y, 5.45) / 5.45 - 0.5) * 2 - 0.25) / 0.5, 0, 1) * np.clip((z - 60) / 10, 0, 1)
        d = both(edge + rib, (z - skin(x, y)) * 0.9, 5.5); belly = rounded2(x - 177 + 0 * y, z - 2, 214 + np.maximum(4 - z, 0) * 0 - np.clip(z - 4, 0, 16) * 0.9, 32, 5); d = np.maximum(d, 4.0 - z); d = cut(d, belly, 1.5)
        d = cut(d, np.maximum(bay(x, y), T - 9 - z), 0.8); d = cut(d, fine(np.maximum(np.abs(z - 48) - 0.5, -0.9 - edge)), 0.3)
        d = cut(d, np.maximum(np.maximum(np.maximum(Y(1735) - y, y - Y(190)), np.maximum(8 - z, z - 77)), x - 30), 0.6)
        v = np.maximum(np.maximum(np.abs(np.mod(x - 43, 5.9) - 2.95) - 1.75, np.abs(np.mod(y - 3.4, 5.45) - 2.72) - 1.55), np.maximum(np.abs(x - 72.5) - 29.5, np.abs(y - 30.65) - 27.25)); return cut(d, np.maximum(v, T - 7 - z), 0.15)
    Part('lid', f, (-1, -1, 3), (L + 1, D + 1, T + 1.5), 'na_body', 0.6, 9500); block('under', (72.5, 30.6, T - 6.9), (64, 58, 0.8), 'na_dark', 0.1, light=12)
    for cy in (25, 222): Part('bracket', lambda x, y, z, cy=cy: cut(np.minimum(rim(rounded2(x - L / 2, y - cy, 354, 19, 5), np.abs(z - 1.0) - 0.9, 0.25), box(x, y, z, (L / 2, cy, 3.4), (L - 12, 14, 5), 0.3)), length(np.abs(x - L / 2) - 169.5, y - cy) - 2.4, 0.1), (-13, cy - 11, -0.5), (L + 13, cy + 11, 7), 'na_plate', 0.5, 200)
    Part('badge', lambda x, y, z: rim(rounded2(x - 53, y - 68.5, 75.5, 17, 1.4), np.abs(z - T) - 0.9, 0.3), (14, 58, T - 2), (92, 79, T + 2), 'na_badge', 0.35, 60); put(logo(), (52.0, 68.3, T + 8), 64, gloss=0.5, name='naomi'); put(words('TM', 'helvb', '#1a1a1a'), (87.3, 74.0, T + 8), 3.0, name='tm')
    put(canvas(53, 12, bars, 16), (41.5, 89.5, T + 8), 53, gloss=0.3, name='bars'); put(canvas(40, 6.6, lambda p: (p.box(0, 0, 40, 6.6, '#efeee6', r=0.6), p.sign(words('840-0016D-01', 'helv', '#26262a', 1.2), 0, 0, 29)), 16), (125, 63.5, T + 8), 40, gloss=0.3, name='number')


def bars(p):
    p.box(0, 0, 53, 12, '#efeee6', r=0.6); x = -24.5; r = np.random.default_rng(5)
    while x < 24: w = float(r.choice([0.35, 0.7, 1.0])); p.box(x + w / 2, 1.7, w, 6.6, '#1d1d20'); x += w + float(r.choice([0.45, 0.8]))
    p.sign(words('©SEGA  SER. No.', 'helv', '#26262a', 1.1), -11.5, -3.9, 24)


def cartridge():
    top = T + 0.4
    def f(x, y, z):
        d = rim(bay(x, y) + 1.5, np.abs(z - top + 7) - 7, 1.4); u = np.abs(x - 144.5); v = np.abs(y - 194.5)
        d = cut(d, np.maximum(length(u - 120, v - 55) - 4.2, top - 2.2 - z), 0.3)
        pads = np.minimum.reduce([rounded2(x - 144.5 - i * 29, v - 43, 8.5, 8.5, 1.2) for i in (-2, -1, 0, 1, 2)]); d = np.minimum(d, rim(pads, np.abs(z - top) - 0.6, 0.35))
        g = np.maximum(np.maximum(np.abs(np.mod(u - 92.5, 5.6) - 2.8) - 1.5, np.abs(np.mod(y - 194.5, 5.0) - 2.5) - 1.5), np.maximum(np.abs(u - 98.1) - 5.6, np.abs(y - 194.5) - 22.5)); d = cut(d, np.maximum(g, top - 5 - z), 0.15)
        return cut(d, np.maximum(rounded2(x - 144.5, y - 194.5, 172.5, 35.5, 1), top - 0.35 - z), 0.1)
    Part('cart', f, (12, 124, T - 15), (278, 266, T + 2), 'na_cart', 0.5, 1700); block('cartdeep', (144.5, 194.5, T - 4.4), (214, 50, 0.7), 'na_dark', 0.1, light=12)
    for a in (-1, 1):
        for b in (-1, 1): knob('screw', (144.5 + a * 120, 194.5 + b * 55, top - 2.0), 3.2, 0.8, 'k_steel', 2, 0.3, light=36); block('slit', (144.5 + a * 120, 194.5 + b * 55, top - 1.57), (3.4, 0.7, 0.1), 'k_deep', 0.02, light=12); block('slit', (144.5 + a * 120, 194.5 + b * 55, top - 1.57), (0.7, 3.4, 0.1), 'k_deep', 0.02, light=12)
    def lab(p): p.box(0, 0, 172, 35, '#f1f1ee', r=0.8); p.sign(logo(), 0, 9.3, 44); p.sign(sg.sega('#1f8fc4'), -70, 8.4, 20); p.line([(-82, 2.2), (82, 2.2)], '#c8322b', 0.7); p.sign(words('VIRTUA TENNIS (POWER SMASH)', 'helvb', '#1a1a1c', 1.05), 0, -7.5, 132)
    put(canvas(172, 35, lab, 8), (144.5, 194.5, T + 8), 172, gloss=0.35, name='label')


def jst(u1, u2, v, n, h=5.4, col='na_white'):
    y0, y1 = Y(u2), Y(u1); c = (y0 + y1) / 2; w = y1 - y0; z = Z(v); Part('jst', lambda a, b, d: cut(box(a, b, d, (1.5, c, z), (9, w, h), 0.25), box(a, b, d, (-2.5, c, z), (6, w - 1.4, h - 1.6), 0.1), 0.05), (-4, y0 - 1, z - h), (7, y1 + 1, z + h), col, 0.3, 50)
    Part('jpins', lambda a, b, d: np.maximum(np.maximum(np.abs(np.mod(b - c, (w - 2) / n) - (w - 2) / n / 2) - 0.32, np.abs(b - c) - w / 2 + 1.2), np.maximum(np.abs(d - z) - 0.32, np.abs(a - 0.2) - 2.4)), (-3, y0, z - 1), (3, y1, z + 1), 'k_steel', 0.15, 24 * n)


def blue(u1, u2, v1=292, v2=346):
    y0, y1 = Y(u2), Y(u1); n = max(1, round((y1 - y0) / 2.95)); p = (y1 - y0) / n; Part('blue', lambda a, b, d: np.maximum(rim(np.abs(np.mod(b - y0, p) - p / 2) - 1.1, np.abs(d - (Z(v1) + Z(v2)) / 2) - (Z(v1) - Z(v2)) / 2, 0.4), np.maximum(np.maximum(y0 - b, b - y1), np.abs(a - 0.5) - 5)), (-5, y0 - 0.5, Z(v2) - 0.5), (6, y1 + 0.5, Z(v1) + 0.5), 'na_blue', 0.28, 40 * n)


def power(u1, u2, n):
    y0, y1 = Y(u2), Y(u1); c = (y0 + y1) / 2; w = y1 - y0; z = (Z(382) + Z(496)) / 2; h = Z(382) - Z(496); p = w / n
    def f(a, b, d): q = np.maximum(np.maximum(np.abs(np.mod(b - y0, p) - p / 2) - p / 2 + 0.55, np.abs(np.abs(d - z) - h / 4) - h / 4 + 0.55), a + 1.5); return cut(rim(rounded2(b - c, d - z, w, h, 0.8), np.abs(a + 1.5) - 8, 0.4), q, 0.15)
    Part('power', f, (-11, y0 - 1, z - h / 2 - 1), (8, y1 + 1, z + h / 2 + 1), 'na_white', 0.32, 400); block('clip', (-5, c, z + h / 2 + 1.2), (7, 12, 2.2), 'na_white', 0.5, light=30)
    for i in range(n):
        for s in (-1, 1): block('pole', (-4.0, y0 + p * (i + 0.5), z + s * h / 4), (6, 1.5, 1.5), 'k_gold', 0.15, light=12)


def side():
    block('board', (7.0, (Y(1735) + Y(190)) / 2, 42.5), (1.6, Y(190) - Y(1735) + 2, 71), 'na_board', 0.1, light=12); k = lambda u, v: ((Y(1735) + Y(190)) / 2 - Y(u), Z(v) - 42.5); W = '#dfe6dc'
    def silk(p):
        def t(s, u, v, wide, f='helvb'): a = k(u, v); p.sign(words(s, f, W), a[0], a[1], wide)
        def fr(u1, v1, u2, v2): a, b = k(u1, v1), k(u2, v2); p.box((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, abs(a[0] - b[0]), abs(a[1] - b[1]), None, W, 0.35)
        a = k(1272, 103); p.sign(sg.sega(W), a[0], a[1], 10.5); t('839-1069', 1380, 149, 20); t('MADE IN JAPAN', 1382, 124, 20); t('GDC-3', 1386, 106, 7); t('5V OUTPUT', 1508, 166, 11); t('+12V OUTPUT', 1612, 153, 13); t('JAMMA', 1323, 307, 10.5); t('JVI-15K/31K', 1323, 328, 11); t('PSW2', 274, 122, 6); t('PSW1', 342, 122, 6); t('DIPSW', 445, 117, 7)
        fr(1275, 285, 1375, 340); fr(278, 217, 797, 277); fr(950, 217, 1592, 268); fr(1568, 95, 1655, 145)
        for s, u, v in (('CN1', 1676, 364), ('CN2', 1492, 366), ('CN3', 1303, 377), ('CN4', 996, 291), ('CN5', 300, 356), ('CN6', 640, 432), ('CN7', 430, 432), ('CN8', 440, 356), ('CN9', 482, 205), ('CN10', 636, 97), ('CN11', 1160, 80), ('CN12', 1508, 102)): t(s, u, v, 5.2); a = k(u, v); p.box(a[0], a[1], 7.4, 3.0, None, W, 0.25)
        for s, u, v in (('B25', 256, 240), ('A25', 256, 257), ('B1', 811, 238), ('A1', 811, 255), ('B32', 930, 237), ('A32', 930, 254), ('B1', 1606, 231), ('A1', 1606, 248)): t(s, u, v, 3.6 if len(s) > 2 else 2.4)
        for s, u, v in (('MIDI', 340, 356), ('RS232C', 486, 356), ('MAPLE 2-3', 498, 432), ('MAPLE 0-1', 714, 432)): t(s, u, v, 1.6 * len(s))
    put(canvas(Y(190) - Y(1735), 69, silk, 8), (5.7, (Y(1735) + Y(190)) / 2, 42.5), Y(190) - Y(1735), face='left', gloss=0.45, reach=0.6, name='silk')
    for u1, u2, v, n in ((330, 750, 246, 25), (1000, 1540, 241, 32)): y0, y1 = Y(u2), Y(u1); p = (y1 - y0) / n; Part('pins', lambda a, b, d, y0=y0, y1=y1, p=p, v=v: np.maximum(np.maximum(length(np.mod(b - y0, p) - p / 2, np.abs(d - Z(v)) - 1.27) - 0.62, np.maximum(y0 - b, b - y1)), np.abs(a - 5.6) - 0.9), (4, y0 - 0.5, Z(v) - 3), (7, y1 + 0.5, Z(v) + 3), 'k_steel', 0.2, 900)
    for u in (274, 342): block('psw', (4.6, Y(u), Z(158)), (3.6, 6.2, 6.2), 'k_steel', 0.4, light=40); knob('pswk', (2.4, Y(u), Z(158)), 1.75, 1.6, 'k_red', 0, 0.2, light=40)
    block('dip', (4.6, Y(446), Z(150)), (3.6, 12, 8.2), 'na_black', 0.3, light=30)
    for i in range(4): block('dips', (2.7, Y(419 + i * 18), Z(139)), (0.5, 1.5, 1.7), 'k_white', 0.1, light=12)
    block('usb', (0.5, Y(558), (Z(95) + Z(208)) / 2), (13, 14.8, Z(95) - Z(208)), 'k_steel', 0.4, light=40); block('hook', (-2.0, Y(560), Z(62)), (12, 16.5, 9.0), 'na_cart', 0.8, light=50)
    for s in (-1, 1): block('usbin', (-6.05, Y(558) + s * 3.2, Z(150)), (0.2, 4.2, 12.6), 'k_deep', 0.05, light=12); block('usbt', (-6.2, Y(558) + s * 3.2, Z(150)), (0.2, 1.6, 11.4), 'k_white', 0.05, light=12)
    for a, b in ((1110, 1232),): jst(a, b, 112, 5, 6.0, 'na_black')
    jst(1470, 1545, 135, 4, 5.4); jst(242, 390, 392, 7); jst(404, 533, 392, 5); jst(356, 571, 466, 10); jst(584, 782, 466, 10); blue(630, 738, 120, 178); blue(1130, 1215, 138, 190)
    for a, b in ((258, 452), (480, 755), (1022, 1078), (1145, 1262), (1390, 1680)): blue(a, b)
    for a, t in ((825, 'TOTX195'), (925, 'TORX194')): block('toslink', (0.5, Y(a), (Z(283) + Z(395)) / 2), (12, 13.2, Z(283) - Z(395)), 'na_black', 0.5, light=40); block('tosdoor', (-5.7, Y(a), Z(372)), (0.5, 8.6, 6.4), 'na_black', 0.4, light=24); put(words(t, 'helvb', '#b9bcc0'), (-9, Y(a), Z(330)), 10, face='left', name='tos')
    block('rcab', (2, Y(985), (Z(420) + Z(496)) / 2), (8, Y(900) - Y(1070), Z(420) - Z(496)), 'na_white', 0.4, light=30)
    for u, m in ((934, 'k_white'), (1034, 'k_red')): knob('rca', (-3.0, Y(u), Z(466)), 4.6, 2.6, m, 0, 0.4, light=60); knob('rcap', (-6.0, Y(u), Z(466)), 3.1, 9, 'k_steel', 0, 0.3, light=60); knob('rcah', (-10.55, Y(u), Z(466)), 1.4, 0.3, 'k_deep', 0, 0.05, light=24)
    knob('cap', (-1, Y(841), Z(462)), 2.9, 11, 'na_blue', 0, 0.5, light=50); power(1370, 1516, 3); power(1532, 1718, 4)
    cy, cz = Y(1222), Z(441); block('vga', (1, cy, cz), (9, 31, 12.5), 'k_steel', 0.5, light=40)
    q = lambda b, d: sg.dee(b - cy, d - cz, 17.0, 8.6, 2.0); Part('vgas', lambda a, b, d: rim(q(b, d), np.abs(a + 5) - 3.0, 0.2), (-9, cy - 11, cz - 6), (0, cy + 11, cz + 6), 'k_steel', 0.25, 90); Part('vgac', lambda a, b, d: np.maximum(q(b, d) + 0.7, np.abs(a + 7.9) - 0.25), (-9, cy - 11, cz - 6), (-7, cy + 11, cz + 6), 'na_black', 0.25, 30)
    for i in range(15): knob('vgah', (-8.2, cy + (i % 5) * 2.3 - 4.6 + (i // 5 - 1) * 0.5, cz + 2.0 - (i // 5) * 2.0), 0.55, 0.12, 'k_deep', 0, 0.02, 0.15, 12)
    for s in (-1, 1): knob('nut', (-5, cy + s * 12.5, cz), 2.2, 4, 'k_steel', 0, 0.4, light=36); knob('nuth', (-7.05, cy + s * 12.5, cz), 1.1, 0.14, 'k_deep', 0, 0.02, light=12)


def console(): lid(); cartridge(); side()
