"""
IBM Personal Computer 5150 (1981) with its 5151 green screen and the 83 key keyboard. System unit 500 x 410 x 142 mm, screen 378 x 348 x 279 mm with feet, keyboard 459 mm wide (key step 19.05 mm measured on Deskthority's
straight picture). Front from Wikimedia Commons "IBM PC 5150.jpg" (GFDL / CC BY-SA), back, screen's side and plates from vintagecomputer.net (photos looked at only). IBM's striped name: Simple Icons (CC0).
Approximate: the screen's own back (+-8 mm), the back panel's places (+-5 mm), mains leads left out, the barcode's number left out, the card sockets: serial and disk drive card.
"""
from kit import *
import sg

SETS = {'pc': dict(console=('ibmpc_console', 0, 60, 0), pad=('ibmpc_keys', 0, -190, 0), cam=(-20, 24, 1.0), plug='ibmpc_plug', port=(10.0, 404.0, 33.0), face=180, mouth=-46, out=((-145, 99, -18), (0, 1, 0)), r=2.6, mt='ip_wire',
                   via=[(60, 520), (230, 505), (300, 420), (305, 200), (292, 20), (262, -60), (180, -74), (-20, -74), (-120, -76)], coil=(46, 7.0, 0.60, 0.965))}
mat('ip_case', '#cfc8b4', 0.55, 0.05); mat('ip_face', '#cdc5b3', 0.5, 0.035); mat('ip_shell', '#d3ccba', 0.5, 0.045); mat('ip_frame', '#b5ad9b', 0.5, 0.03); mat('ip_black', '#17181a', 0.5, 0.05); mat('ip_drive', '#33363d', 0.5, 0.11); mat('ip_latch', '#26282d', 0.45, 0.06); mat('ip_deep', '#070708', 0.8)
mat('ip_tube', '#20282a', 0.07, 0, 1.0); mat('ip_led', '#6e1014', 0.2, 0, 0.8); mat('ip_knob', '#141517', 0.35, 0.02, 0.3); mat('ip_steel', '#9fa3a6', 0.35, 0, 0, 0.9); mat('ip_bracket', '#202124', 0.35, 0, 0, 0.6); mat('ip_wire', '#101113', 0.5); mat('ip_foot', '#d9d4c6', 0.5)
mat('ip_light', '#a8a392', 0.5, 0.02); mat('ip_dark', '#9b9686', 0.5, 0.02); mat('ip_gold', '#c9a24a', 0.35, 0, 0, 0.9)
INK = '#23262e'


def badge(lines, px=14):
    """IBM's small square plate: the striped name, what it is in a leaning serif below."""
    def paint(p):
        p.box(0, 0, 25, 25, '#c9cbcc', '#8e9193', 0.25, 0.4); a = art('i_ibm', colour='#1b1d22'); p.sign(a, 0.2, 6.4, 21)
        for i, t in enumerate(lines): k = words(t, SERIF, '#1b1d22'); w = 2.1 * k.shape[1] / k.shape[0] * (1.0 if 'p' in t.lower() else 0.85); p.sign(k, -10.5 + w / 2, -6.0 - 3.0 * (i - (len(lines) - 2) / 2), w)
    return canvas(25, 25, paint, px)


SERIF = '/usr/share/fonts/truetype/freefont/FreeSerifItalic.ttf'
DRIVES = (-10.0, 143.5); LEAN = 0.045


def screen_text():
    def paint(p):
        for i, t in enumerate(('Current date is Tue  1-01-1980', 'Enter new date:', 'Current time is  0:00:14.27', 'Enter new time:', '', 'The IBM Personal Computer DOS', 'Version 1.10 (C)Copyright IBM Corp 1981, 1982', '', 'A>_')):
            if t: k = words(t, '/usr/share/fonts/truetype/freefont/FreeMonoBold.ttf', '#4dff7a', 1.0); w = 2.35 * len(t); p.sign(k, -98 + w / 2, 62 - i * 6.6, w)
    return canvas(204, 140, paint, 6)


def console():
    def face(x, y, z):
        Z = z - 74; d = np.where(Z > 0, rounded2(x, Z, 500, 136, 13.0), rounded2(x, Z, 500, 136, 5.0)); a = np.maximum(d, np.maximum(-y, y - 23.0)); q = np.maximum(d + 5, 0); a = np.maximum(a, (5 - np.sqrt(np.maximum(25 - np.minimum(q, 5) ** 2, 0))) - y)
        k = np.clip(y / 10.0, 0, 1); a = cut(a, np.maximum(rounded2(x - 69.0 + 2.2 * k, Z - 4.3 - 1.9 * k, 318.0 - 13.0 * k, 95.4 - 7.4 * k, 4.0), y - 30), 0.6)
        v = np.mod(x + 109 + 3.8, 7.6) - 3.8; a = cut(a, np.maximum(np.maximum(rounded2(v, z - 54, 2.7, 36, 1.3), np.abs(x + 170) - 62.5), y - 12), 0.2); return cut(a, np.maximum(rounded2(x + 209, z - 94.7, 25.8, 25.8, 0.6), y - 0.9), 0.1)
    Part('face', face, (-252, -2, 4), (252, 25, 144), 'ip_face', 0.95, 1500)
    Part('dark', lambda x, y, z: box(x, y, z, (-170, 14.5, 54), (130, 1.5, 44), 1), (-237, 13, 30), (-103, 17, 78), 'ip_deep', 1.0, 12)
    Part('cover', lambda x, y, z: cut(rim(rounded2(x, z - 73.5, 497, 135, 4.0), np.maximum(23.2 - y, y - 406), 0.8), np.maximum(rounded2(x, z - 73.5, 491, 129, 3), 360 - y), 0.3), (-251, 22, 4), (251, 408, 143), 'ip_case', 1.3, 700)
    for sx in (-1, 1):
        for y in (40, 370): knob('foot', (sx * 210, y, 4), 9, 8, 'ip_deep', 2, 1.0, light=60)
    for c in DRIVES:
        def drive(x, y, z, c=c):
            X = x - c; a = rim(rounded2(X, z - 81.4, 149.5, 86.5, 1.6), np.maximum(9.6 - y, y - 40), 0.7); a = cut(a, np.maximum(rounded2(X, z - 85.8, 141, 8.0, 0.6), y - 26), 0.4); a = cut(a, np.maximum(rounded2(X, z - 88.4, 39.6, 59.4, 0.8), y - 17.0 - 0.14 * np.maximum(z - 60, 0)), 0.4); a = cut(a, np.maximum(np.abs(rounded2(X, z - 81.4, 147, 84, 1)) - 0.25, y - 10.3), 0.1); return cut(a, np.maximum(length(X + 40.8, z - 63.5) - 2.1, y - 12), 0.15)
        Part('drive', drive, (c - 77, 8, 36), (c + 77, 42, 127), 'ip_drive', 0.75, 900); Part('latch', lambda x, y, z, c=c: rim(rounded2(x - c, z - 99.0, 38.0, 37.4, 0.9), np.maximum(8.2 - y, y - 17), 1.0), (c - 21, 6, 78), (c + 21, 19, 120), 'ip_drive', 0.6, 160)
        block('slotdeep', (c, 27, 86), (142, 2, 9), 'ip_deep', 0.1, light=12); knob('led', (c - 40.8, 11.6, 63.5), 1.9, 3.0, 'ip_led', 1, 0.8, light=40)
        for s in (-1, 1): block('white', (c + s * 26, 13.4, 86), (4.4, 2.2, 4.4), 'ip_foot', 0.3, light=12)
        put(art('i_ibm', colour='#0e0f12'), (c - 57, -40, 112.5), 17, 'front', how='raised', deep=0.25, gloss=0.5, name='maker', reach=70)
    put(badge(('Personal', 'Computer')), (-209, -20, 94.7), 25, 'front', gloss=0.3, metal=0.5, name='plate', reach=40)
    # The black back: fan, sockets, labels, five card places. Seen from behind the power supply is on the left.
    def back(x, y, z):
        a = np.maximum(rounded2(x, z - 73.5, 490, 128, 2.5), np.abs(y - 401.5) - 2.0); fan = length(x - 105, z - 78) - 37.0; slat = np.abs(np.mod(z - 78 + 3.9, 7.8) - 3.9) - 1.5; a = cut(a, np.maximum(fan, -np.minimum(slat, 99)), 0.3)
        a = cut(a, rounded2(x + 5, z - 33, 62, 25, 8), 0.4); return cut(a, np.maximum(rounded2(x + 118, z - 74, 134, 98, 5), -9 + 0 * y), 0.5)
    Part('back', back, (-248, 398, 7), (248, 405, 140), 'ip_black', 0.9, 900); Part('fandeep', lambda x, y, z: np.maximum(length(x - 105, z - 78) - 38, np.abs(y - 392) - 0.8), (64, 390, 38), (146, 394, 118), 'ip_deep', 0.8, 40); block('dintray', (-5, 399.5, 33), (64, 1.6, 27), 'ip_black', 0.3, light=12); block('carddeep', (-118, 391, 74), (138, 1.5, 102), 'ip_deep', 0.3, light=12)
    for cx in (10, -20): knob('dinring', (cx, 400.8, 33), 8.6, 2.0, 'ip_steel', 1, 0.5, light=90); knob('dinin', (cx, 401.9, 33), 7.2, 0.3, 'ip_deep', 1, 0.05, light=40)
    for i in range(5): a = math.radians(i * 45); knob('pin', (-20 + 4.6 * math.cos(a), 402.3, 33 + 4.6 * math.sin(a)), 0.8, 0.5, 'ip_gold', 1, 0.05, light=10)
    knob('blank', (-20, 404.2, 78), 10.5, 2.0, 'ip_knob', 1, 0.6, light=80)
    for i in range(5):
        cx = -62 - i * 27.6; Part('bracket', lambda x, y, z, cx=cx: rim(rounded2(x - cx, z - 74, 18.6, 99, 0.6), np.abs(y - 398.6) - 0.5, 0.2), (cx - 11, 397, 22), (cx + 11, 400.5, 126), 'ip_bracket', 0.5, 40)
        if i in (0, 1):
            h = 39.0 if i == 0 else 55.0; cz = 76 if i == 0 else 80; Part('dsub', lambda x, y, z, cx=cx, h=h, cz=cz: cut(np.maximum(sg.dee(z - cz, x - cx, h, 11.0, 2.6), np.maximum(398 - y, y - 404.5)), np.maximum(sg.dee(z - cz, x - cx, h - 1.6, 9.4, 2.0), 400 - y), 0.1), (cx - 8, 397, cz - h / 2 - 3), (cx + 8, 406, cz + h / 2 + 3), 'ip_steel', 0.4, 220)
            n = 13 if i == 0 else 19
            put(drawn(lambda X, Y, n=n: np.minimum(length(X - 1.4, Y - np.clip(np.round(Y / 2.76), -(n // 2), n // 2) * 2.76) - 0.62, length(X + 1.4, Y - (np.clip(np.round(Y / 2.76 - 0.5), -(n // 2), n // 2 - 1) + 0.5) * 2.76) - 0.62), 6, n * 2.76 + 2, '#c9a24a' if i == 0 else '#050505'), (cx, 440, cz), 6, 'back', gloss=0.3, name='pins', reach=60)
            for s in (-1, 1): knob('nut', (cx, 401, cz + s * (h / 2 + 5)), 2.6, 4, 'ip_steel', 1, 0.4, light=40)
        else: knob('nut', (cx, 399.8, 120), 2.6, 1.6, 'ip_steel', 1, 0.4, light=30)
    for cx, kind in ((222, 0), (176, 1)):
        Part('mains', lambda x, y, z, cx=cx: cut(rim(rounded2(x - cx, z - 52, 30, 23, 3), np.maximum(402 - y, y - 406.5), 0.5), np.maximum(rounded2(x - cx, z - 52, 24.5, 17, 2.5), 400 - y), 0.2), (cx - 17, 400, 38), (cx + 17, 409, 66), 'ip_knob', 0.5, 160)
        for a, b in ((-7, 51), (7, 51), (0, 55)): block('contact', (cx + a, 404, b), (1.8, 2.5, 5.5), 'ip_steel' if kind else 'ip_deep', 0.2, light=12)
    for cx, cz in ((65, 124), (65, 18), (236, 18), (236, 128), (-200, 128), (-200, 18)): knob('screw', (cx, 404.2, cz), 3.6, 1.8, 'ip_steel', 1, 0.5, light=50)
    def plate(p):
        K = '#1c1d1f'; p.box(0, 0, 47, 56, '#c9c6bb', None, 0, 0.3); p.line([(-23.5, 3.2), (23.5, 3.2)], K, 0.3); p.line([(-23.5, -11.5), (23.5, -11.5)], K, 0.3); p.line([(-2, -11.5), (-2, -28)], K, 0.3); p.box(0, -8.0, 43, 4.2, None, K, 0.3)
        for t, x, y, h in (('Manufactured by', -22, 24.5, 1.7), ('IBM Corporation', -22, 22, 1.7), ('Armonk,', -22, 19.5, 1.7), ('New York', -22, 17, 1.7), ('Made in USA', -22, 9.5, 1.7), ('Model No. 5150', -22, 6.8, 1.7), ('Listed', 2, 24.5, 1.7), ('EDP Equip.', 2, 22, 1.7), ('Certified to comply with class B Part 15', -22, 0.8, 1.6), ('limits of FCC rules. See instructions if', -22, -1.7, 1.6), ('interference to radio operation is suspected.', -22, -4.2, 1.6), ('Auxiliary', -22, -14.5, 1.6), ('power to:', -22, -17, 1.6), ('5151', -22, -22.5, 2.6), ('Hz    60', 11, -15, 1.7), ('V   120', 11, -18, 1.7), ('W   200', 11, -21, 1.7), ('A      2', 11, -24, 1.7)): k = words(t, 'helv', K); w = h * k.shape[1] / k.shape[0]; p.sign(k, x + w / 2, y, w)
    put(canvas(47, 56, plate, 16), (205, 440, 97), 47, 'back', gloss=0.5, name='label', reach=60)
    def bar(p):
        r = np.random.default_rng(5); p.box(0, 0, 13, 50, '#e4e2d8', None, 0, 0.2); p.box(0, 0.5, 13, 37, '#3a332c'); p.box(0, 0.5, 8.5, 32, '#e4e2d8'); y = -14.5
        while y < 15: h = r.choice([0.35, 0.8]); p.box(0, y, 8.5, h, '#17181a'); y += h + r.choice([0.45, 0.9])
        k = words('Keyboard', 'helv', '#17181a'); p.sign(k, 0, -21.5, 10)
    put(canvas(13, 50, bar, 16), (12, 440, 76), 13, 'back', gloss=0.4, name='bar', reach=60)
    # ---- the screen on top, leaning back a little ----
    Z0 = 157.0; H = 262.0
    for sx in (-1, 1):
        for y in (48, 285): Part('stub', lambda x, y_, z, sx=sx, y=y: np.maximum(length(x - sx * 120, y_ - y) - 11 + 0.15 * (158 - z), np.abs(z - 151) - 9), (sx * 120 - 13, y - 13, 141), (sx * 120 + 13, y + 13, 161), 'ip_foot', 0.7, 60)
    def front(x, y, z): return y - 12 - LEAN * (z - Z0)
    def shell(x, y, z):
        Y = front(x, y, z); Zc = z - Z0 - H / 2; d = rounded2(x, Zc, 378, H, 15.0); q = np.maximum(d + 13, 0); a = np.maximum(d, np.maximum((13 - np.sqrt(np.maximum(169 - np.minimum(q, 13) ** 2, 0))) * 0.9 - Y, y - 92)); k = np.clip((y - 92) / 250.0, 0, 1)
        c = np.maximum(rounded2(x, Zc - 2, 374 - 34 * k ** 1.6, H - 6 - 40 * k ** 1.6, 15.0), np.maximum(88 - y, y - 346)); c = np.maximum(c, 0.6 * (y - 346) + 0.5 * (np.maximum(np.abs(x) - 160, 0) + np.maximum(np.abs(Zc) - 98, 0))); a = np.minimum(a, c); a = cut(a, np.maximum(np.abs(y - 90.5) - 0.5, -(d + 1.6)), 0.2)
        # The opening: a rounded step in, then the flat frame with the strip for the knobs.
        m = np.clip(Y / 12.0, 0, 1); a = cut(a, np.maximum(rounded2(x - 1.5, Zc - 3.8, 331 - 9 * m, 205 - 8 * m, 9.0), Y - 13.0), 1.2)
        m = np.clip((Y - 13.0) / 24.0, 0, 1); a = cut(a, np.maximum(rounded2(x + 22.0 - 0.5 * m, Zc - 2.8, 254 - 12 * m, 184 - 20 * m, 9 + 8 * m), Y - 60), 0.8)
        v = np.mod(x + 5, 10) - 5; a = cut(a, np.maximum(np.maximum(np.abs(v) - 2.0, np.abs(x) - 120), np.maximum(np.abs(y - 255) - 48, Z0 + H - 40 - z)), 0.3); return cut(a, np.maximum(np.maximum(np.abs(v) - 2.0, np.abs(x) - 120), np.maximum(330 - y, np.abs(Zc - 30) - 40)), 0.3)
    Part('shell', shell, (-192, 8, 154), (192, 350, 422), 'ip_shell', 1.25, 3600)
    Part('frame', lambda x, y, z: cut(cut(cut(np.maximum(rounded2(x - 1.5, z - Z0 - H / 2 - 3.8, 321.4, 196.4, 8.0), np.abs(front(x, y, z) - 12.4) - 1.6), np.maximum(rounded2(x + 22.0, z - Z0 - H / 2 - 2.8, 253.5, 183.5, 9.0), -99 + 0 * y), 0.8), np.maximum(np.abs(x - 110) - 0.6, 11.6 - front(x, y, z) - 99), 0.3), np.maximum(rounded2(x - 137, z - Z0 - 194, 18.5, 18.5, 0.5), front(x, y, z) - 11.4), 0.1), (-165, 18, 185), (168, 46, 395), 'ip_frame', 0.9, 420)
    Part('hood', lambda x, y, z: np.maximum(np.abs(rounded2(x + 21.8 - 0.5 * np.clip((front(x, y, z) - 13) / 24, 0, 1), z - Z0 - H / 2 - 2.8, 254 - 12 * np.clip((front(x, y, z) - 13) / 24, 0, 1), 184 - 20 * np.clip((front(x, y, z) - 13) / 24, 0, 1), 9 + 8 * np.clip((front(x, y, z) - 13) / 24, 0, 1)) - 0.7) - 0.9, np.abs(front(x, y, z) - 26) - 14), (-152, 18, 190), (110, 64, 390), 'ip_frame', 0.9, 400)
    Part('tube', lambda x, y, z: np.maximum(rounded2(x + 22, z - Z0 - H / 2 - 2.8, 244, 168, 20), np.maximum(length(x + 22, (front(x, y, z) - 35 - 620), z - Z0 - H / 2 - 2.8) - 620, front(x, y, z) - 60)), (-147, 42, 200), (103, 82, 382), 'ip_tube', 1.0, 260)
    put(screen_text(), (-22, -60, Z0 + H / 2 + 2.8), 204, 'front', gloss=0.1, glow=1.3, name='text', reach=130); put(badge(('Personal', 'Computer', 'Display')), (137, -40, Z0 + 194), 18, 'front', gloss=0.3, metal=0.5, name='plate', reach=80)
    for cz, sun in ((107, False), (79, True)):
        Part('dial', lambda x, y, z, cz=cz: cut(rod(x, y, z, (142, 23 + LEAN * cz, Z0 + cz), 8.6, 13, 1, 1.0), fine(np.maximum(np.abs(np.mod(np.arctan2(z - Z0 - cz, x - 142) * 24 / (2 * math.pi), 1) - 0.5) * 2.2 - 0.3, 8.1 - length(x - 142, z - Z0 - cz))), 0.1), (132, 12, Z0 + cz - 10), (152, 36, Z0 + cz + 10), 'ip_knob', 0.4, 160)
        def mark(p, sun=sun):
            K = '#e8e8e4'
            if sun:
                p.oval(0, 0, 4.6, 4.6, None, K, 0.6)
                for i in range(8): a = math.radians(i * 45); p.line([(3.3 * math.cos(a), 3.3 * math.sin(a)), (4.9 * math.cos(a), 4.9 * math.sin(a))], K, 0.6)
            else: t = np.radians(np.arange(-45, 136, 6)); p.oval(0, 0, 8.6, 8.6, None, K, 0.6); p.poly([(4.2 * math.cos(a), 4.2 * math.sin(a)) for a in t], K)
        put(canvas(12, 12, mark, 20), (142, -40, Z0 + cz), 12, 'front', gloss=0.5, name='sign', reach=90)


def X(px): return (px - 1095) / 4.315


def rows():
    """Every key of the 83: left and right edge in the picture's pixels, row (half rows down for the two tall ones), how many rows tall, light or dark, where the raised cap of a wide one sits, legend."""
    U = 82.2; out = []
    def k(a, b, r, dark, legend, cap=None, tall=1): out.append((X(a), X(b), r, tall, dark, None if cap is None else X(cap), legend))
    for i, t in enumerate(('1 !', '2 @', '3 #', '4 $', '5 %', '6 ^', '7 &', '8 *', '9 (', '0 )', '- _', '= +')): k(502 + U * i, 502 + U * (i + 1), 0, 0, t)
    k(420, 502, 0, 1, '~Esc'); k(1490, 1636, 0, 1, '<-', 1563); k(1638, 1801, 0, 1, '~Num|Lock', 1723); k(1803, 1968, 0, 1, '~Scroll|Lock', 1891)
    k(420, 545, 1, 1, '<->', 470)
    for i, t in enumerate('QWERTYUIOP'): k(545 + U * i, 545 + U * (i + 1), 1, 0, t)
    k(1367, 1449, 1, 0, '[ {'); k(1449, 1552, 1, 0, '] }', 1510); k(1555, 1637, 1.5, 1, 'ret', None, 2)
    for i, (t, r) in enumerate((('7_Home', 1), ('8_up', 1), ('9_PgUp', 1))): k(1638 + U * i, 1638 + U * (i + 1), r, 0, t)
    k(1885, 1968, 1, 1, '~-'); k(420, 565, 2, 1, '~Ctrl', 490)
    for i, t in enumerate('ASDFGHJKL'): k(565 + U * i, 565 + U * (i + 1), 2, 0, t)
    for i, t in enumerate(('; :', "' \"", '` ~')): k(1305 + U * i, 1305 + U * (i + 1), 2, 0, t)
    for i, t in enumerate(('4_left', '5', '6_right')): k(1638 + U * i, 1638 + U * (i + 1), 2, 0, t)
    k(1885, 1968, 3, 1, '~+', None, 3); k(420, 524, 3, 1, 'shift', 463); k(524, 606, 3, 0, '\\ |')
    for i, t in enumerate('ZXCVBNM'): k(606 + U * i, 606 + U * (i + 1), 3, 0, t)
    for i, t in enumerate((', <', '. >', '/ ?')): k(1181 + U * i, 1181 + U * (i + 1), 3, 0, t)
    k(1430, 1554, 3, 1, 'shift', 1497); k(1555, 1637, 3, 1, '~PrtSc|*')
    for i, t in enumerate(('1_End', '2_down', '3_PgDn')): k(1638 + U * i, 1638 + U * (i + 1), 3, 0, t)
    k(420, 582, 4, 1, '~Alt', 493); k(584, 1390, 4, 0, ''); k(1392, 1554, 4, 1, '~Caps|Lock', 1473); k(1557, 1720, 4, 0, '0_Ins', 1642); k(1722, 1884, 4, 0, '._Del', 1805)
    for i in range(10): k(215 + 83 * (i % 2), 298 + 83 * (i % 2), i // 2, 1, f'~F{i + 1}')
    return out


def top(y): return 17.0 + (y + 97) * 0.155


def keys():
    """The keyboard, its bottom on z = 0, its back at +y."""
    def body(x, y, z):
        d = rounded2(x, y, 459, 194, 7.0); t = top(y); a = np.maximum(d, np.maximum(z - t, -z)); q = np.maximum(-(y + 97), -99); f = np.maximum(-y - 85, 0); a = np.maximum(a, z - t + 0.06 * f ** 2); b = np.maximum(y - 82, 0); a = np.maximum(a, z - t + 0.055 * b ** 2); s = np.maximum(np.abs(x) - 226, 0); a = np.maximum(a, z - t + 0.16 * s ** 2)
        a = np.maximum(a, 6 - z - 1.2 * (y + 97)); a = union(a, rim(rounded2(x + 0.5, y - 40.3, 423, 4.6, 0.6), np.maximum(z - t - 1.5, 5 - z), 0.4), 0.3)
        a = cut(a, np.maximum(rounded2(x + 0.5, y + 16.5, 420, 108.5, 2), t - 1.3 - 0.012 * np.maximum(y + 70, 0) - z), 0.6)
        w = np.minimum(rounded2(x + 186.4, y + 20.8, 41.2, 102.5, 1.5), rounded2(x - 22.3, y + 20.8, 365.5, 102.5, 1.5)); a = cut(a, np.maximum(w, 5.5 - z), 0.4); return cut(a, np.maximum(rounded2(x + 199, y - 63.5, 25.9, 25.9, 0.5), t - 0.7 - z), 0.1)
    Part('body', body, (-232, -99, -1), (232, 99, 52), 'ip_shell', 0.95, 2200); Part('well', lambda x, y, z: box(x, y, z, (0, -21, 6.2), (412, 106, 1), 0.2), (-208, -76, 4), (208, 34, 8), 'ip_deep', 1.0, 12)
    for s in (-1, 1): Part('turn', lambda x, y, z, s=s: rim(np.maximum(np.abs(y - 78.3) - 8.8, np.abs(z - 24) - 11), np.maximum(228 - s * x, s * x - 243.5), 1.5), (min(s * 226, s * 246), 67, 11), (max(s * 226, s * 246), 90, 37), 'ip_light', 0.6, 60)
    put(badge(('Personal', 'Computer')), (-199, 63.5, 90), 25, gloss=0.3, metal=0.4, name='plate')
    for a, b, r, tall, dark, cap, legend in rows():
        cx, w = (a + b) / 2, b - a; cy = 0.6 + 19.5 * (1 - r) if tall == 1 or r == 1.5 else 0.6 + 19.5 * (1 - r); h = 19.5 * tall - 1.2; w = w - 1.1; base = top(cy); H = {0: 11.0, 1: 9.4, 1.5: 8.8, 2: 8.4, 3: 8.4, 4: 8.8}[r]
        bar = w > 100; step = cap is not None or tall > 1; ux = cx if cap is None else cap; uy = cy if tall == 1 else cy + (4.6 if tall == 2 else -2.2)
        def key(x, y, z, cx=cx, cy=cy, w=w, h=h, base=base, H=H, step=step, ux=ux, uy=uy, bar=bar):
            t = z - base - 0.155 * (y - cy) + 2.0
            def cone(mx, my, W, D, top_): k = np.clip(t / top_, -0.3, 1.1); return np.maximum(rounded2(x - mx, y - my - 1.3 * k, W - 5.4 * k, D - 4.6 * k, 1.6), -6 - t)
            one = cone(ux if step else cx, uy if step else cy, 18.0 if step else w, 18.3 if step else h, H); roof = t - H + (0 if bar else 0.9 - 0.9 * np.clip(np.abs(x - (ux if step else cx)) / 6.3, 0, 1) ** 2); d = both(one, roof, 0.5)
            if step: d = np.minimum(d, both(cone(cx, cy, w, h, H * 0.62), t - H * 0.55, 0.5))
            return d
        Part('key', key, (cx - w / 2 - 1, cy - h / 2 - 1, base - 9), (cx + w / 2 + 1, cy + h / 2 + 1, base + 14), 'ip_dark' if dark else 'ip_light', 0.5, 90 if step else 56)
        W = 11.9 if not bar else w - 6.5; D = 13.2
        def paint(p, legend=legend, dark=dark, W=W, D=D):
            if not dark: p.box(0, 0, W, D, '#dedbd0', None, 0, 1.0)
            def T(t, x, y, hh, mid=False): k = words(t, 'helv', INK); ref = 3.0 if t in ('-', '_', '^', "'", '"', '`', '~', '.', ',', '*', '=', ';', ':') else None; w_ = hh * k.shape[1] / k.shape[0]; w_ = min(w_, {'-': 2.0, '_': 2.2, '^': 1.5, "'": 0.5, '"': 1.1, '`': 0.9, '~': 2.0, '.': 0.6, ',': 0.7, '*': 1.5, '=': 2.0, ';': 0.6, ':': 0.5, '+': 2.0, '|': 0.35}.get(t, 99)); p.sign(k, x if mid else x + w_ / 2, y, w_)
            def arrow(x, y, d): L = 1.6; dx, dy = d; p.line([(x - dx * L, y - dy * L), (x + dx * L, y + dy * L)], INK, 0.35); e = (x + dx * L, y + dy * L); p.poly([e, (e[0] - dx * 1.2 - dy * 0.6, e[1] - dy * 1.2 - dx * 0.6), (e[0] - dx * 1.2 + dy * 0.6, e[1] - dy * 1.2 + dx * 0.6)], INK)
            if legend.startswith('~') and len(legend) > 1:
                L = legend[1:].split('|')
                for i, t in enumerate(L): T(t, -5.0, (len(L) - 1) * 1.9 - i * 3.8, 2.3 if t not in '+-*' else 2.0)
            elif legend == 'shift': p.poly([(0, 2.4), (2.3, 0), (1.1, 0), (1.1, -2.2), (-1.1, -2.2), (-1.1, 0), (-2.3, 0)], INK); p.poly([(0, 1.6), (1.3, 0.35), (0.7, 0.35), (0.7, -1.8), (-0.7, -1.8), (-0.7, 0.35), (-1.3, 0.35)], '#9b9686')
            elif legend == '<-': arrow(0, 0, (-1, 0))
            elif legend == '<->': arrow(0, 2, (-1, 0)); arrow(0, -2, (1, 0)); p.line([(-2.1, 1), (-2.1, 3)], INK, 0.35); p.line([(2.1, -1), (2.1, -3)], INK, 0.35)
            elif legend == 'ret': arrow(0, -0.6, (-1, 0)); p.line([(1.6, -0.6), (1.6, 1.4)], INK, 0.35)
            elif '_' in legend and len(legend) > 3:
                n, s = legend.split('_'); T(n, -4.9, 3.6, 3.2); d = {'up': (0, 1), 'down': (0, -1), 'left': (-1, 0), 'right': (1, 0)}.get(s)
                if d: arrow(-3.2, -2.8, d)
                else: T(s, -4.9, -2.8, 1.9)
            elif ' ' in legend: lo, hi = legend.split(' '); T(hi, -4.6, 3.8, 2.3); T(lo, -4.6, -3.2, 2.6)
            elif legend: T(legend, -4.9, 3.6, 3.2)
        if not dark or legend: put(canvas(W, D, paint, 20 if not bar else 6), (ux if step else cx, (uy if step else cy) + 1.3, 90), W, gloss=0.5, name='letter')


def plug():
    Part('plug', lambda x, y, z: cut(np.maximum(length(x, z) - np.interp(y, [-34, -24, -6, 4], [5.4, 8.8, 9.2, 9.2]).astype(F), np.abs(y + 15) - 19), fine(np.maximum(np.abs(np.mod(y, 2.2) - 1.1) - 0.5, np.maximum(np.abs(y + 14) - 8, 8.3 - length(x, z)))), 0.1), (-11, -36, -11), (11, 6, 11), 'ip_wire', 0.45, 260); Part('boot', lambda x, y, z: np.maximum(length(x, z) - 4.0, np.abs(y + 41) - 9), (-6, -52, -6), (6, -30, 6), 'ip_wire', 0.45, 60)
