"""
Sony HB-75P "Hit Bit", an MSX computer (1984). Cameras solved together from the Computer History Museum's top and front-left pictures and a Japanese HB-75's from the front (reference only),
the back from the MSX Wiki's Hb75pb, the right side from jungsi.de's picture of its sockets (reference only); scale from the 405 mm width, which gives 245 mm of depth and 65 of height.
The stick is Sony's own JS-55 (1984), from the MSX Wiki's pictures; scale from its D-plug (17 mm), about 4 %.
Hit Bit's lettering and the plan of sockets are redrawn from a sharp photo; the Sony and MSX marks are the real drawings. Approximate: places on the back +-3 mm, the underside, the stick's grip +-2 mm in height; serial number left out.
"""
from kit import *
import sg

SETS = {'msx': dict(console=('msx_console', -62, 50, 10), pad=('msx_pad', 190, -60, -20), cam=(-4, 35, 1.0), plug='msx_plug', port=(201.5, 137.5, 16.4), face=90, out=((0, 84, 10), (0, 1, 0)), r=2.3, mt='ms_wire', via=[(262, 70), (252, 20)])}
mat('ms_body', '#2b2b2e', 0.42, 0.05); mat('ms_low', '#242427', 0.5, 0.06); mat('ms_strip', '#1f1f22', 0.34, 0.03); mat('ms_front', '#0d0d0f', 0.1, 0, 0.8); mat('ms_deep', '#08080a', 0.9); mat('ms_key', '#232427', 0.42, 0.02); mat('ms_grey', '#93948f', 0.42, 0.02); mat('ms_red', '#e03c2c', 0.35, 0.02)
mat('ms_door', '#222225', 0.38, 0.03); mat('ms_lamp', '#a9abb0', 0.25, 0, 0.4); mat('ms_wire', '#19191b', 0.45, 0.01); mat('ms_stick', '#2a2a2d', 0.42, 0.06); mat('ms_grip', '#202022', 0.2, 0.0, 0.5); mat('ms_btn', '#8b8a80', 0.42, 0.02); mat('ms_chrome', '#c9cbcf', 0.2, 0, 0, 1.0); mat('ms_gold', '#b89a55', 0.3, 0, 0, 1.0)
INK = '#eceff0'; RED = '#e0442e'; BLUE = '#6f86d8'; W2 = 202.5; D = 239.4; SL = 0.12765; PX = 19.05
def bent(points, soft=0.5):
    """A polygon with round corners: (x, y, radius) each."""
    out = []; n = len(points)
    for i in range(n):
        p, a, b = (np.array(points[k][:2], F) for k in (i, (i - 1) % n, (i + 1) % n)); r = points[i][2]; u, v = (a - p) / np.linalg.norm(a - p), (b - p) / np.linalg.norm(b - p)
        h = math.acos(float(np.clip(u @ v, -1, 1))) / 2; q = r / math.tan(h); c = p + (u + v) / np.linalg.norm(u + v) * r / math.sin(h); s, e = p + u * q - c, p + v * q - c; w = math.pi - 2 * h
        for k in np.linspace(0, 1, 2 + int(w * 8)): out.append(tuple(c + (s * math.sin((1 - k) * w) + e * math.sin(k * w)) / math.sin(w)))
    return Flat(out, 0.3, soft=soft)
def deck(y): return 34.66 + SL * y
def ytop(y): return np.where(y < 134.8, deck(y), 65.0)
PROFILE = Flat(curve([(5.0, 15.6), (1.0, 16.0), (-0.9, 18.2), (-1.3, 24.0), (-0.6, 30.0), (2.2, 33.9), (7.0, 35.5)], 50, closed=False).tolist() + [(134.6, 51.84), (134.9, 64.0), (136.0, 65.0), (238.2, 65.2), (239.4, 64.0), (239.4, 7.4), (52, 7.4)], 0.25, soft=0.5)


def dots(p, x, y, s, c=RED):
    """Sony's figure of dots, "It's a Sony": seven rows, the dots growing to the right. [x], [y] = its upper left dot, [s] = their distance."""
    for r, n in enumerate((6, 5, 5, 6, 7, 7, 6)):
        for k in range(n): d = s * (0.3, 0.45, 0.6, 0.78, 0.86, 0.9, 0.9)[k]; p.oval(x + k * s, y - r * s, d, d, c)


def hitbit(p):
    """HiT BiT as printed: in the units of the photo it was drawn from, 862 x 187, to 46.7 mm."""
    k = 46.7 / 862; Q = lambda u, v: ((u - 549) * k, (261.5 - v) * k)
    def R(a, b, c, d, fill=INK, r=0.35): u, v = Q((a + c) / 2, (b + d) / 2); p.box(u, v, (c - a) * k, (d - b) * k, fill, r=r)
    B = '#1f1f22'
    R(126, 168, 288, 355); R(203, 160, 215, 226, B, 0); R(203, 290, 215, 365, B, 0); u, v = Q(214, 228); p.oval(u, v, 1.1, 0.8, B); u, v = Q(198, 288); p.oval(u, v, 1.1, 0.8, B)
    for o in (0, 450):
        R(296 + o, 168, 366 + o, 355); R(305 + o, 177, 357 + o, 233, '#e8542c', 0.1); R(303 + o, 240, 350 + o, 346, '#4cc8bf', 0.1); R(350 + o, 236, 372 + o, 246, B, 0); R(352 + o, 246, 376 + o, 365, B, 0); R(296 + o, 168, 302 + o, 355)
        R(380 + o, 168, 530 + o, 238); R(412 + o, 200, 488 + o, 355)
    R(574, 168, 736, 262, INK, 1.4); R(574, 250, 740, 355, INK, 1.6); R(574, 168, 660, 355); R(560, 233, 636, 243, B, 0); R(560, 286, 636, 296, B, 0); R(560, 243, 592, 286, B, 0); R(576, 246, 640, 283)
    for v in (238, 291): u, w = Q(637, v); p.oval(u, w, 0.9, 1.0, B)


def plan(p):
    """Which socket is for what, in white and blue: units of the photo, 1434 wide for 110 mm."""
    k = 110.0 / 1434; Q = lambda u, v: ((u - 798) * k, (616 - v) * k); t = 0.34
    def R(a, b, c, d, text='', col=INK, s=1.25):
        u, v = Q((a + c) / 2, (b + d) / 2); p.box(u, v, (c - a) * k, (d - b) * k, None, col, t, 0.45)
        if text: w = words(text, 'helv', col, 1.2); p.sign(w, u, v, s * w.shape[1] / w.shape[0])
    def L(pts, col=INK, head=True):
        q = [Q(*i) for i in pts]; p.line(q, col, t)
        if head: (x0, y0), (x1, y1) = q[-2:]; n = math.hypot(x1 - x0, y1 - y0); a, b = (x1 - x0) / n, (y1 - y0) / n; p.poly([(x1 + a * 0.3, y1 + b * 0.3), (x1 - a * 1.3 - b * 0.62, y1 - b * 1.3 + a * 0.62), (x1 - a * 1.3 + b * 0.62, y1 - b * 1.3 - a * 0.62)], col)
    w = words('HOME COMPUTER HB-75P', 'helv', INK, 1.25, 0.03); p.sign(w, *Q(1006, 541), 620 * k); u, v = Q(1426, 530); p.sign(art('s_msx'), u, v, 162 * k)
    R(90, 590, 264, 643, 'PRINTER'); R(303, 594, 478, 644, 'FDD'); R(517, 596, 763, 647, 'DATA-CORDER'); R(84, 682, 756, 732, 'HB-75P', BLUE); R(822, 598, 1070, 650, 'CONTROLLER B', s=1.15); R(822, 684, 1070, 735, 'CONTROLLER A', s=1.15); R(1127, 600, 1258, 650, 'AUDIO'); R(1127, 685, 1258, 735, 'VIDEO'); R(1294, 580, 1512, 738, 'TV')
    L([(172, 682), (172, 650)], BLUE); L([(362, 682), (362, 650)], BLUE); L([(412, 645), (412, 677)]); L([(613, 682), (613, 652)], BLUE); L([(660, 648), (660, 677)]); L([(492, 682), (492, 577), (1086, 577), (1086, 712), (1120, 712)], BLUE); L([(1086, 625), (1120, 625)], BLUE); L([(1086, 668), (1288, 668)], BLUE); L([(822, 624), (804, 624), (804, 697), (764, 697)]); L([(822, 718), (764, 718)])


def rows():
    """(left, right, y, grey, legend)."""
    out = []
    def row(y, x, keys):
        for k in keys: w = k[1] if len(k) > 1 and k[1] else PX; out.append((x, x + w, y, len(k) > 2, k[0])); x += w
    row(102.4, -185.6, [('ESC', 20.45, 1)] + [(k,) for k in ('!|1', '@|2', '#|3', '$|4', '%|5', '^|6', '&|7', '*|8', '(|9', ')|0', '_|-', '+|=', ':|\\')] + [('BS', 27.5, 1)])
    row(83.3, -185.6, [('TAB', 29.6, 1)] + [(k,) for k in 'QWERTYUIOP'] + [('{|[',), ('}|]',)])
    row(64.2, -185.6, [('CTRL', 33.8, 1)] + [(k,) for k in 'ASDFGHJKL'] + [(':|;',), ('"|\'',), ('~|£',)])
    row(45.2, -185.6, [('SHIFT', 43.6, 1)] + [(k,) for k in 'ZXCVBNM'] + [('<|,',), ('>|.',), ('?|/',), ('SHIFT', 38.1, 1), ('´ ¨|` ^', 18.4)])
    row(25.2, -152.9, [('CAP', 20.0, 1), ('CODE', 19.4, 1), ('', 152.3), ('CODE', 19.8, 1), ('GRAPH', 23.4, 1), ('SELECT', 23.0, 1)]); return out


def hole(x, y, g=0.0):
    a = rounded2(x + 40.0, y - 73.0, 291.6 + 2 * g, 78.6 + 2 * g, 0.8); b = rounded2(x + 23.9, y - 30, 259.2 + 2 * g, 29.6 + 2 * g, 0.8); c = rounded2(x - 50, y - 102.0, 121.6 + 2 * g, 20.6 + 2 * g, 0.8); return np.minimum.reduce([a, b, c])
ARROWS = (('up', [(129.5, 94.6), (180.1, 94.6), (164.6, 75.9), (145.0, 75.9)], (154.8, 84.2)), ('down', [(129.5, 35.9), (180.1, 35.9), (164.6, 54.6), (145.0, 54.6)], (154.8, 46.4)),
          ('left', [(125.2, 89.9), (125.2, 40.6), (144.4, 56.6), (144.4, 73.9)], (135.6, 65.3)), ('right', [(184.4, 89.9), (184.4, 40.6), (165.2, 56.6), (165.2, 73.9)], (174.0, 65.3)))
SMALL = [(f'F{i + 1}   F{i + 6}', -184.3 + 28.8 * i, 25.5) for i in range(5)] + [(t, 7.5 + 19 * i, 15.2) for i, t in enumerate(('HOME', 'STOP', 'INS', 'DEL'))]
VENTS = ((47.6, 200.6), (-165.0, -45.2)); LID = (143.0, 17.6, 117.0, 24.0)


def console():
    def solid(x, y, z): w = W2 - np.where((y > 134.6) & (y < 171.5) & (z > 46), 0.0, 0.8) - 1.2 * np.square(np.clip((z - ytop(y) + 3) / 3, 0, 1)); return both(np.abs(x) - w, PROFILE(y, z), 0.8)
    def cuts(d, x, y, z):
        t = ytop(y); d = cut(d, np.maximum(hole(x, y), t - 8 - z), 0.5)
        for _, a, w in SMALL: d = cut(d, np.maximum(rounded2(x - a - w / 2, y - 118.9, w + 1.2, 8.1, 0.6), t - 3 - z), 0.2)
        d = cut(d, np.maximum(rounded2(x - 99.8, y - 119.2, 18.6, 8.2, 0.7), t - 4 - z), 0.3)
        d = cut(d, np.maximum(np.maximum(rounded2(x - 146, y - 65.3, 80.6, 63.2, 1.0), 104.5 - x), t - 0.9 - z), 0.25)                   # the field round the arrows
        for _, q, _c in ARROWS: d = cut(d, np.maximum(Flat(q, 0.4)(x, y) - 1.0, t - 5 - z), 0.3)
        d = cut(d, np.maximum(rounded2(x - 154.8, y - 65.3, 13.8, 14.6, 0.6), t - 1.8 - z), 0.3)
        # The strip across the top: the line behind it, the power key, the door for cartridges, the lamp.
        d = cut(d, fine(np.maximum(np.abs(y - 171.3) - 0.45, 50 - z + 0 * x)), 0.1); d = cut(d, np.maximum(rounded2(x + 184, y - 146.5, 23.6, 11.2, 0.8), 60 - z), 0.3); d = cut(d, np.maximum(rounded2(x - 97.8, y - 156.6, 111.4, 28.2, 0.6), 60.5 - z), 0.3); d = cut(d, np.maximum(rounded2(x - 171.7, y - 142.6, 15.4, 2.8, 0.3), 64 - z), 0.1)
        d = cut(d, fine(np.maximum(np.maximum(np.minimum(np.maximum(np.abs(y - 135.8) - 0.4, np.abs(z - 34) - 12), np.maximum(np.abs(z - 46.0 - 0.11 * (y - 136)) - 0.4, np.abs(y - 153.5) - 18)), 201.0 - np.abs(x)), -99)), 0.1)
        # The right side's two openings and the line of the shells; the left side's openings along the foot.
        for a in (137.5, 197.0): d = cut(d, np.maximum(np.maximum(np.abs(y - a) - 10.6, np.abs(z - 16.4) - 5.4), 190 - x), 0.4)
        d = cut(d, fine(np.maximum(np.maximum(np.minimum(np.abs(z - 17.0 - 0.03 * y) + np.where(y < 127, 0, 9), np.abs(z - 11.2) + np.where(y > 207, 0, 9)) - 0.35, 201.0 - x), 4 - y)), 0.1)
        d = cut(d, np.maximum(np.maximum(np.abs(np.mod(y - 120 + 2.5, 5.0) - 2.5) - 1.25, np.abs(y - 120) - 70), np.maximum(z - 12.0, x + 199.0)), 0.2)
        # The back.
        for a, b in VENTS: n = round((b - a) / 5.67); s = (b - a) / n; d = cut(d, np.maximum(np.maximum(np.abs(np.mod(x - a, s) - s / 2) - 1.45, np.abs(x - (a + b) / 2) - (b - a) / 2), np.maximum(np.abs(z - 50.6) - 7.2, D - 7 - y)), 0.3)
        d = cut(d, np.maximum(rounded2(x - LID[0], z - LID[1], LID[2], LID[3], 1.0), D - 2.4 - y), 0.3); d = cut(d, np.maximum(rounded2(x - 39.7, z - 19.4, 27.0, 15.6, 1.0), D - 8 - y), 0.3); d = cut(d, np.maximum(rounded2(x + 77.2, z - 21.7, 52.8, 16.4, 1.5), D - 1.6 - y), 0.3); d = cut(d, np.maximum(rounded2(x + 146.0, z - 21.6, 40.6, 20.0, 0.6), D - 1.4 - y), 0.2)
        for a, b, r in ((34.6, 49.2, 5.2), (-29.2, 48.2, 8.9), (-29.2, 23.4, 8.9), (-172.4, 27.2, 2.2)): d = cut(d, np.maximum(length(x - a, z - b) - r, D - 2 - y), 0.3)
        return d
    Part('body', lambda x, y, z: cuts(solid(x, y, z), x, y, z), (-204, -3, 5), (204, 241, 67), 'ms_body', 0.9, 11000)
    Part('face', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 201.2, np.abs(y - 134.6) - 0.5), np.maximum(z - 63.6, 52.1 - z)), (-202, 133.5, 51), (202, 136, 65), 'ms_front', 0.5, 60)
    Part('foot', lambda x, y, z: both(rounded2(x, y - 120.5, 394, 230, 3), np.abs(z - 8.4) - 8.4, 1.2), (-199, 4, -1), (199, 237, 18), 'ms_low', 1.2, 400)
    for a in (-184, -4, 184): block('rib', (a, 5.2, 7.4), (4.4, 1.6, 12), 'ms_low', 0.3, light=20)
    Part('well', lambda x, y, z: np.maximum(hole(x, y, 1.0), np.abs(z - deck(y) + 7.0) - 0.5), (-188, 13, 26), (113, 114, 46), 'ms_deep', 1.0, 60)
    # Keys: tall, hollowed from side to side.
    for a, b, cy, grey, t in rows():
        cx, w = (a + b) / 2, b - a - 1.0; h = 18.1; base = float(deck(cy)); H = {102.4: 10.6, 83.3: 9.2, 64.2: 8.6, 45.2: 9.0, 25.2: 8.4}[cy]; tilt = {102.4: 0.16, 83.3: 0.08, 64.2: 0.0, 45.2: -0.07, 25.2: -0.03}[cy]; bar = t == ''
        def key(x, y, z, cx=cx, cy=cy, w=w, h=h, base=base, H=H, tilt=tilt, bar=bar):
            t = z - base - SL * (y - cy); k = np.clip((t + 4) / (H + 4), 0, 1.1); s = rounded2(x - cx, y - cy - 1.0 * k, w - 5.0 * k, h - (4.8 if not bar else 5.4) * k, 1.0 + 1.6 * k)
            return both(np.maximum(s, -6 - t), t - H - tilt * (y - cy) + (0.8 - 0.8 * np.square(np.clip(np.abs(x - cx) / 6.8, 0, 1)) if not bar and w < 30 else 0.3 - 0.5 * np.square((y - cy) / 7) * (1 if not bar else -1)), 0.8)
        Part('key', key, (cx - w / 2 - 1, cy - h / 2 - 1, base - 8), (cx + w / 2 + 1, cy + h / 2 + 1, base + 15), 'ms_grey' if grey else 'ms_key', 0.5, 70 if w < 40 else 110)
        def top(p, t=t, grey=grey):
            def T(s, x, y, hh): k = words(s, 'helv' if grey else 'helvb', INK, 1.1, 0.03); p.sign(k, x, y, hh * k.shape[1] / k.shape[0])
            L = t.split('|')
            if len(L) == 2 and ' ' in t: T('´  ¨', 0, 2.4, 1.3); T('`  ^', 0, -2.0, 1.3)
            elif len(L) == 2: T(L[0], 0, 2.5, {'_': 0.5, '"': 1.2, ':': 2.0, '~': 0.9}.get(L[0], 2.7)); T(L[1], 0, -2.1, {'-': 0.5, '=': 1.5, '.': 0.7, ',': 1.2, "'": 1.2, ';': 2.4}.get(L[1], 2.8))
            elif t == 'CAP': T(t, 0, -1.4, 2.2)
            else: T(t, 0, 0.2, 3.9 if len(t) == 1 else 2.2)
        if t: put(canvas(w - 5.0, 12.6, top, 22), (cx, cy + 1.0, 100), w - 5.0, gloss=0.5, name='letter')
        if t == 'CAP': block('lamp', (cx, cy + 5.0, base + H + 0.7), (5.4, 1.8, 0.8), 'ms_deep', 0.2, 0.3, 12)
    # The return key covers two rows, its narrow part only the upper one.
    R1 = (73.7, 104.6, 74.4, 92.3); R2 = (77.8, 104.6, 55.3, 92.3)
    def ret(x, y, z):
        t = z - float(deck(73.8)) - SL * (y - 73.8); k = np.clip((t + 4) / 12.6, 0, 1.1); q = [rounded2(x - (a + b) / 2, y - (c + d) / 2 - 1.0 * k, b - a - 5.0 * k, d - c - 4.8 * k, 1.0 + 1.6 * k) for a, b, c, d in (R1, R2)]
        low = np.maximum(q[0], t - 7.6); return both(np.maximum(np.minimum(low, q[1]), -6 - t), t - 8.6 - 0.04 * (y - 73.8), 0.8)
    Part('key', ret, (72, 54, 34), (106, 94, 60), 'ms_grey', 0.5, 160); k_ = words('RETURN', 'helv', INK, 1.1, 0.03); put(k_, (92.0, 73.6, 100), 2.2 * k_.shape[1] / k_.shape[0], gloss=0.5, name='letter')
    for t, a, w in SMALL:
        cx = a + w / 2; b = float(deck(118.9)); Part('small', lambda x, y, z, cx=cx, w=w, b=b: both(rounded2(x - cx, y - 118.9, w, 6.9, 0.5), np.abs(z - b - SL * (y - 118.9) + 0.6) - 3.4, 0.6), (cx - w / 2 - 1, 114, b - 6), (cx + w / 2 + 1, 124, b + 5), 'ms_grey', 0.4, 50)
        k = words(t, 'helv', INK, 1.1, 0.03); put(k, (cx, 118.9, 100), (2.4 if w > 20 else 1.9) * k.shape[1] / k.shape[0], gloss=0.5, name='letter')
    b = float(deck(119.2)); Part('small', lambda x, y, z, b=b: both(rounded2(x - 99.8, y - 119.2, 17.2, 6.8, 0.5), np.abs(z - b - SL * (y - 119.2) - 0.2) - 3.4, 0.6), (90, 114, b - 6), (110, 124, b + 5), 'ms_red', 0.4, 50); k = words('RESET', 'helv', INK, 1.1, 0.03); put(k, (99.8, 119.2, 100), 2.0 * k.shape[1] / k.shape[0], gloss=0.5, name='letter')
    # The four big arrows round their square.
    for n, q, (cx, cy) in ARROWS:
        g = Flat(q, 0.3, soft=1.2); Part('arrow', lambda x, y, z, g=g: both(g(x, y) - 0.1, np.abs(z - deck(y) - 0.2) - 2.7, 0.7), (min(i[0] for i in q) - 1, min(i[1] for i in q) - 1, 34), (max(i[0] for i in q) + 1, max(i[1] for i in q) + 1, 52), 'ms_grey', 0.45, 110)
        s = {'up': (0, 1), 'down': (0, -1), 'left': (-1, 0), 'right': (1, 0)}[n]; o = (-s[1], s[0]); f = lambda u, v: (s[0] * u + o[0] * v, s[1] * u + o[1] * v); put(canvas(16, 16, lambda p: p.line([f(4, 0), f(-3, 5.9), f(-3, -5.9), f(4, 0), f(-3, 5.9)], INK, 0.75), 20), (cx, cy, 100), 16, gloss=0.5, name='letter')
    block('mid', (154.8, 65.3, float(deck(65.3)) - 1.2), (12.8, 13.6, 2.4), 'ms_body', 0.4, light=20)
    put(canvas(20, 22, lambda p: (dots(p, -6.3, 8.2, 2.05), p.sign(words("It's a Sony", 'jostl', RED, 1.0), 0.4, -7.6, 13.4)), 24), (185.2, 20.4, 100), 20, gloss=0.5, name='mascot')
    # The strip: power key, names, plan of the sockets, door, warning, lamp.
    Part('power', lambda x, y, z: both(rounded2(x + 184, y - 146.5, 22.0, 9.6, 0.5), np.maximum(z - 66.0 - 0.02 * (y - 146), 60 - z), 0.7), (-197, 140, 59), (-171, 153, 69), 'ms_strip', 0.4, 60); k = words('POWER', 'helv', '#3f8f6c', 1.15, 0.05); put(k, (-184, 146.5, 100), 13.5, gloss=0.5, name='letter')
    
    def onoff(p):                                            # the pushed-in and the sprung-out key, as printed
        p.line([(-8.4, -.75), (-7.9, -.75), (-7.9, -.15), (-6.9, -.15), (-6.9, -.75), (-6.4, -.75)], INK, .24); p.sign(words('ON', 'helv', INK, 1.1), -4.3, 0, 3.1)
        p.line([(0.2, -.75), (0.7, -.75), (0.7, .75), (1.7, .75), (1.7, -.75), (2.2, -.75)], INK, .24); p.sign(words('OFF', 'helv', INK, 1.1), 5.4, 0, 4.6)
    put(canvas(18, 2.6, onoff, 26), (-180.9, 156.4, 100), 18, gloss=0.5, name='letter')
    put(canvas(48, 12, hitbit, 26), (-132.6, 146.8, 100), 48, gloss=0.5, name='name'); put(canvas(114, 24, plan, 24), (-20.4, 150.9, 100), 114, gloss=0.5, name='name')
    def door(x, y, z):
        d = both(rounded2(x - 97.8, y - 150.9, 109.6, 15.2, 0.5), np.maximum(z - 63.9 - 0.02 * (y - 151), 58 - z), 0.5)
        for a in (54.0, 142.0): d = cut(d, fine(np.maximum(np.abs(x - a) - 0.3, 63.2 - z)), 0.05)
        f = rounded2(x - 97.6, y - 151.0, 78.0, 9.6, 0.3); return cut(d, fine(np.maximum(np.abs(f) - 0.25, 63.5 - z)), 0.05)
    Part('door', door, (42, 142, 57), (154, 160, 66), 'ms_door', 0.45, 260); Part('roll', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 97.8) - 55.0, np.abs(y - 164.8) - 5.4), np.maximum(z - 64.1 + 0.25 * np.abs(np.mod(y, 1.3) - 0.65), 58 - z)), (42, 158, 57), (154, 172, 66), 'ms_door', 0.35, 120)
    put(words('CARTRIDGE', 'helv', '#2b2b2f', 1.15, 0.05), (93, 151, 100), 19, how='raised', deep=0.2, name='word', gloss=0.5); block('led', (171.7, 142.6, 64.4), (14.6, 2.2, 1.0), 'ms_lamp', 0.3, 0.3, 24)
    def warn(p):
        p.box(0, 0, 37.0, 14.0, '#161618', r=0.6); k = words('CAUTION', 'helv', RED, 1.1, 0.04); p.sign(k, 0, 4.6, 11.0)
        for s in (-1, 1): p.line([(s * 6.6, 4.6), (s * 17.2, 4.6)], RED, 0.35)
        for i, (t, w) in enumerate((('CHANGE CARTRIDGES ONLY', 31.4), ('WHEN POWER SWITCH AND', 31.4), ('LAMP ARE TURNED OFF.', 27.6))): p.sign(words(t, 'helv', RED, 1.15, 0.05), -15.9 + w / 2, 1.2 - 2.5 * i, w)
    put(canvas(37.4, 14.4, warn, 26), (175.4, 159.2, 100), 37.4, gloss=0.35, name='label'); put(art('i_sony', crop=(0, 659 / 1600, 1, 941 / 1600), colour='#d4d6da'), (-170.4, 228.4, 100), 41, how='raised', deep=0.7, name='brand', gloss=0.25)
    # The right side: two sockets for sticks, deep in their openings, and the strip that names them.
    for cy in (137.5, 197.0):
        block('dark', (190.6, cy, 16.4), (1.0, 21, 10.6), 'ms_deep', 0.2, light=12); Part('nine', lambda x, y, z, cy=cy: np.maximum(np.maximum(sg.dee(-(y - cy), z - 16.4, 18.6, 9.6, 2.4), np.abs(x - 194) - 3.0), -np.maximum(sg.dee(-(y - cy), z - 16.4, 16.8, 8.0, 1.8), 192.6 - x)), (190, cy - 12, 9), (198, cy + 12, 24), 'ms_wire', 0.25, 140)
        for i in range(9): r, k = divmod(i, 5); knob('pin', (194.6, cy - 5.5 + k * 2.76 + r * 1.38, 17.8 - r * 2.84), 0.55, 4.5, 'ms_gold', 0, 0.15, 0.2, 16)
    def who(p): p.box(0, 0, 35.0, 6.0, '#c9c9bd', r=0.3); p.sign(words('A - CONTROLLER - B', 'helv', '#1b1b1c', 1.15, 0.05), 0, 0, 30)
    put(canvas(35.4, 6.4, who, 24), (260, 167.3, 16.4), 35.4, 'right', gloss=0.4, name='label')
    # The back: the second cartridge slot behind its lid, printer, two round sockets, RGB, aerial, earth and mains lead.
    for a, b in VENTS: block('dark', ((a + b) / 2, D - 7.4, 50.6), (b - a + 2, 1.0, 16), 'ms_deep', 0.2, light=12)
    Part('lid', lambda x, y, z: both(rounded2(x - LID[0], z - LID[1], LID[2] - 1.0, LID[3] - 1.0, 0.8), np.abs(y - D + 1.9) - 1.6, 0.5), (83, D - 5, 4), (203, D + 2, 31), 'ms_door', 0.5, 80)
    for a, b in ((88.6, 25.6), (197.4, 25.6)): knob('screw', (a, D - 0.1, b), 2.1, 1.0, 'ms_chrome', 1, 0.4, 0.3, 40); block('cross', (a, D + 0.5, b), (2.4, 0.2, 0.5), 'ms_deep', 0.05, 0.2, 12)
    block('dark', (39.7, D - 8, 19.4), (27, 1, 15.6), 'ms_deep', 0.2, light=12); Part('print', lambda x, y, z: np.maximum(np.maximum(sg.dee(x - 39.7, z - 19.4, 24.0, 12.0, 2.5), np.abs(y - D + 3) - 3.4), -np.maximum(np.maximum(np.abs(x - 39.7) - 9.2, np.abs(z - 19.4) - 2.6), D - 4 - y)), (26, D - 8, 11), (54, D + 2, 28), 'ms_chrome', 0.3, 160)
    for i in range(7):
        for s in (-1, 1): block('pin', (39.7 + (i - 3) * 2.16, D - 1.6, 19.4 + s * 2.0), (0.9, 3.0, 0.5), 'ms_gold', 0.1, 0.2, 12)
    for s in (-1, 1):
        e = 39.7 + s * 15.0; block('ear', (e, D + 1.6, 19.4), (3.0, 4.6, 9.0), 'ms_chrome', 0.4, 0.35, 30); tube('clip', np.array([(e, D + 3.4, 23.0), (e + s * 4, D + 4.6, 24.4), (e + s * 10, D + 5.4, 20.4), (e + s * 10, D + 5.4, 17.6), (e + s * 4, D + 4.6, 14.6), (e, D + 3.4, 16.0)], F), 0.55, 'ms_chrome', 24, 6, 120)
    knob('ring', (34.6, D - 0.4, 49.2), 4.3, 3.4, 'ms_chrome', 1, 0.5, light=90); knob('white', (34.6, D + 1.35, 49.2), 2.9, 0.5, 'k_white', 1, 0.1, light=50); knob('pin', (34.6, D + 1.65, 49.2), 1.3, 0.3, 'ms_deep', 1, 0.05, light=30)
    for b in (48.2, 23.4):
        knob('din', (-29.2, D - 1.2, b), 8.3, 2.2, 'ms_wire', 1, 0.4, light=110); knob('din1', (-29.2, D - 0.2, b), 6.8, 0.6, 'ms_deep', 1, 0.1, light=70)
        for i in range(8 if b < 40 else 5): a = math.radians(-20 + 220 * i / (7 if b < 40 else 4)); knob('hole', (-29.2 + math.cos(a) * 4.5, D + 0.15, b + math.sin(a) * 4.5), 0.75, 0.3, 'ms_gold', 1, 0.05, 0.2, 12)
    Part('rgb', lambda x, y, z: cut(both(rounded2(x + 77.2, z - 21.7, 48.0, 12.6, 3.0), np.abs(y - D + 0.6) - 1.8, 0.4), np.maximum(rounded2(x + 77.2, z - 21.7, 43.0, 8.4, 1.0), D - 1.2 - y), 0.2), (-103, D - 3, 13), (-51, D + 2, 30), 'ms_wire', 0.4, 160); block('in', (-77.2, D - 0.6, 21.7), (40.6, 2.0, 6.0), 'ms_door', 0.3, light=24)
    for i in range(20): block('slot', (-77.2 + (i % 10 - 4.5) * 3.9, D + 0.45, 21.7 + (1.5 if i < 10 else -1.5)), (0.8, 0.2, 1.9), 'ms_deep', 0.05, 0.2, 12)
    block('steel', (-146.0, D - 1.2, 21.6), (39.6, 0.8, 19.0), 'ms_chrome', 0.1, light=12); knob('earth', (-131.7, D + 1.6, 19.9), 3.4, 5.4, 'ms_gold', 1, 0.5, light=90); block('cross', (-131.7, D + 4.35, 19.9), (3.2, 0.2, 0.7), 'ms_deep', 0.05, 0.2, 12); block('cross', (-131.7, D + 4.35, 19.9), (0.7, 0.2, 3.2), 'ms_deep', 0.05, 0.2, 12)
    Part('lead', lambda x, y, z: both(rounded2(x + 151.4, z - 21.6, 17.0 - 0.8 * np.maximum(y - D - 3, 0), 15.0 - 0.9 * np.maximum(y - D - 3, 0), 3.0), np.abs(y - D - 3.4) - 5, 0.8), (-162, D - 3, 12), (-141, D + 10, 31), 'ms_wire', 0.45, 140); knob('wire', (-151.4, D + 12, 21.6), 3.1, 12, 'ms_wire', 1, 0.6, light=70); block('sq', (-172.4, D - 0.8, 27.2), (3.0, 1.2, 3.0), 'ms_wire', 0.2, light=12)
    for t, a, b, w in (('PRINTER', 39.7, 30.0, 12), ('RGB', -77.2, 32.4, 7)): put(words(t, 'helvi', '#2b2b2e', 1.15, 0.05), (a, D + 6, b), w, 'back', how='raised', deep=0.35, gloss=0.5, name='word')
    for s in (-1, 1):
        for y in (26, 212): knob('rubber', (s * 172, y, -0.6), 7.5, 2.4, 'k_rubber', e=0.5, light=60)


def pad(at=None):
    """Sony JS-55: a flat long box, a key across it and a big textured grip on a bellows, a button at each end of the grip."""
    W, L, H = 64.0, 138.2, 19.6; SY = -22.4
    plan_ = bent([(-32.0, 69.1, 1.2), (32.0, 69.1, 1.2), (32.0, -69.1, 14.5), (-32.0, -69.1, 14.5)])
    def base(x, y, z):
        e = 1.6 * np.square(np.clip((5 - z) / 5, 0, 1)) * (0.3 + 0.7 * np.clip((60 - y) / 30, 0, 1)); d = both(plan_(x, y) + e, np.abs(z - H / 2) - H / 2, 1.6)
        d = cut(d, np.maximum(-(plan_(x, y) + 0.8), np.abs(z - 10.5) - 0.35), 0.1)
        d = cut(d, fine(np.maximum(np.maximum(np.abs(np.mod(y, 2.5) - 1.25) - 0.7, np.abs(y + 4) - 42), np.maximum(np.abs(z - 6.0) - 4.0, 31.2 - np.abs(x)))), 0.25)
        d = cut(d, np.maximum(rounded2(x, y - 34.2, 41.0, 19.6, 1.5), 13 - z), 0.5); d = cut(d, np.maximum(rounded2(x + 12.2, y - 12.0, 15.0, 16.6, 0.3), H - 0.25 - z), 0.05)
        for s in (-1, 1): d = cut(d, np.maximum(rounded2(x - s * 11.2, y + 57.6, 6.0, 3.0, 1.4), H - 5 - z), 0.2)
        d = cut(d, np.maximum(rounded2(x - 8.0, z - 9.0, 6.4, 7.6, 2.0), y + 62.0), 0.3); return cut(d, np.maximum(rounded2(x + 2.6, z - 8.4, 2.2, 7.2, 0.3), y + 64.0), 0.2)
    Part('base', base, (-34, -71, -1), (34, 71, 22), 'ms_stick', 0.5, 2200, at)
    def keyf(x, y, z): h = H + np.interp(np.asarray(y, F).ravel(), [25.6, 28.4, 42.8], [3.4, 4.6, 0.9]).reshape(np.shape(y)).astype(F); return both(rounded2(x, y - 34.2, 38.4, 15.8, 1.2), np.maximum(z - h, 13.5 - z), 0.6)
    def key(x, y, z):
        d = keyf(x, y, z); b = np.minimum(length(np.mod(x + 1.0, 2.0) - 1.0, y - 29.0), length(np.mod(x + 1.0, 2.0) - 1.0, y - 31.2)) - 0.62; return np.minimum(d, np.maximum(np.maximum(b, np.abs(x) - 16.8), d - 0.4))
    Part('fire', key, (-21, 24, 13), (21, 44, 26), 'ms_btn', 0.3, 420, at)
    # Eight small raised marks round the stick.
    for i in range(8):
        a = math.radians(45 * i); u, v = math.cos(a) * 26.5, SY + math.sin(a) * 26.5
        if i % 2: block('mark', (u * 0.86, SY + math.sin(a) * 23.0, H + 0.1), (1.6, 1.6, 0.9), 'ms_stick', 0.2, 0.25, 16, at)
        else: g = Flat([(u + math.cos(a + k) * r, v + math.sin(a + k) * r) for k, r in ((0, 1.8), (2.1, 2.4), (-2.1, 2.4))], 0.2); Part('mark', lambda x, y, z, g=g: np.maximum(g(x, y), np.abs(z - H - 0.1) - 0.5), (u - 4, v - 4, H - 1), (u + 4, v + 4, H + 1.5), 'ms_stick', 0.25, 24, at)
    def neck(x, y, z):
        r = length(x, y - SY); cone = np.maximum(r - np.interp(np.asarray(z, F).ravel(), [H - 1, H + 1.2, H + 7.5], [20.6, 20.2, 14.2]).reshape(np.shape(z)).astype(F), np.abs(z - 23) - 4.5); bell = np.maximum(r - 12.2 - 1.5 * np.sqrt(np.clip(1 - np.square((np.mod(z, 2.3) - 1.15) / 1.15), 0, 1)), np.abs(z - 41) - 15); return np.minimum(cone, bell)
    Part('neck', neck, (-22, SY - 22, H - 2), (22, SY + 22, 57), 'ms_wire', 0.4, 2400, at)
    top = bent([(-34.0, 7.0, 4.0), (34.0, 7.0, 4.0), (34.0, -27.0, 14.0), (23.5, -49.8, 10.0), (-23.5, -49.8, 10.0), (-34.0, -27.0, 14.0)], 1.0); PAD_ = bent([(-28, 9, 1), (28, 9, 1), (28, -36.4, 9.5), (-28, -36.4, 9.5)], 0.4)
    def roof(y): return 84.0 - 0.0042 * np.square(y + 14) - 0.0035 * np.square(np.minimum(y + 20, 0))
    def grip(x, y, z):
        d = both(top(x, y) + 2.4 * np.square(np.clip((58 - z) / 5, 0, 1)), np.maximum(z - roof(y), 53.2 - z), 6.0)
        d = cut(d, np.maximum(-(top(x, y) + 0.7), np.abs(z - 64.0 + 0.04 * (y + 20)) - 0.3), 0.1)
        for s in (-1, 1): u, v = y + 7.2, z - 65.0; a = math.radians(-33); p, q = u * math.cos(a) + v * math.sin(a), -u * math.sin(a) + v * math.cos(a); d = cut(d, np.maximum(rounded2(p, q, 18.6, 11.6, 5.8), 31.5 - s * x), 0.4)
        up = np.maximum(PAD_(x, y), np.maximum(y - 2.6, 76 - z)); back = np.maximum(rounded2(x, z - 69.0, 56, 20.0, 3.5), 2.0 - y); return cut(d, np.maximum(np.minimum(up, back), d * -1 - 0.45), 0.1)
    Part('grip', grip, (-36, -52, 52), (36, 9, 86), 'ms_grip', 0.45, 1900, at)
    def skin(x, y, z):
        d = both(top(x, y) + 2.4 * np.square(np.clip((58 - z) / 5, 0, 1)), np.maximum(z - roof(y), 53.2 - z), 6.0); up = np.maximum(PAD_(x, y) + 0.25, np.maximum(y - 2.3, 76 - z)); back = np.maximum(rounded2(x, z - 69.0, 55.4, 19.4, 3.3), 2.3 - y)
        q = np.where(y > 2.45, z, y); t = 0.85 * np.maximum(np.abs(np.mod(x, 1.68) - 0.84), np.abs(np.mod(q, 1.68) - 0.84)); return np.maximum(np.maximum(d - 0.35 + t, -d - 1.2), np.minimum(up, back))
    Part('skin', skin, (-30, -38, 57), (30, 9, 86), 'ms_stick', 0.3, 900, at)
    for s in (-1, 1):
        def side(x, y, z, s=s): u, v = y + 7.2, z - 65.0; a = math.radians(-33); p, q = u * math.cos(a) + v * math.sin(a), -u * math.sin(a) + v * math.cos(a); return both(rounded2(p, q, 17.2, 10.2, 5.1), np.maximum(s * x - 35.6, 30 - s * x), 1.0)
        Part('side', side, (30 if s > 0 else -37, -18, 56), (37 if s > 0 else -30, 4, 74), 'ms_btn', 0.35, 140, at)
    put(art('i_sony', crop=(0, 659 / 1600, 1, 941 / 1600), colour='#8d8f92'), (0, 58.7, 100), 30.8, how='raised', deep=0.5, name='brand', gloss=0.35, frame=at)
    def made(p): p.box(0, 0, 29.8, 5.0, '#121213', r=0.5); p.sign(words('MADE IN JAPAN', 'helvb', INK, 1.05, 0.03), 0, 0, 25.4)
    put(canvas(30.2, 5.4, made, 26), (0, 50.4, 100), 30.2, gloss=0.3, name='label', frame=at)
    def its(p): p.box(0, 0, 14.6, 16.2, '#0d0d0e', r=0.2); dots(p, -6.2, 6.6, 1.88); p.sign(words("It's a Sony", 'jostl', RED, 1.0), -0.6, -6.6, 11.0)
    put(canvas(14.8, 16.4, its, 28), (-12.2, 12.0, H + 1.5), 14.8, gloss=0.2, name='label', frame=at, reach=1.5)
    for s, t in ((-1, 'L'), (1, 'R')): put(words(t, 'helv', '#3a3a3d', 1.0), (s * 11.2, -52.6, H + 1.5), 1.8, how='raised', deep=0.3, name='word', gloss=0.5, frame=at, reach=1.5)
    Part('boot', lambda x, y, z: cut(both(length(x, z - 10) - 4.5 + 0.06 * np.maximum(y - 70, 0), np.abs(y - 76.5) - 8.5, 0.5), fine(np.maximum(vents(x, y, z, 76.5, 3.0, 1.1, 1), 3.4 - length(x, z - 10))), 0.15), (-6, 66, 4), (6, 86, 16), 'ms_wire', 0.35, 260, at)


def plug():
    def hood(x, y, z): d = both(rounded2(x, y + 14.5, 24.4 + 0.5 * np.clip(y + 8, -8, 6), 25, 1.5), np.abs(z) - 5.6, 1.0); return cut(d, fine(np.maximum(np.abs(rounded2(x, y + 20, 19, 7, 0.4)) - 0.2, 5.3 - z)), 0.05)
    Part('hood', hood, (-15, -28, -7), (15, -1, 7), 'ms_wire', 0.45, 300); Part('nose', lambda x, y, z: both(sg.dee(x, z, 17.6, 8.6, 2.2), np.abs(y - 3.0) - 6.0, 0.3), (-10, -4, -6), (10, 10, 6), 'ms_wire', 0.35, 100)
    put(art('i_sony', crop=(0, 659 / 1600, 1, 941 / 1600), colour='#2c2c2f'), (0, -20, 40), 11, how='raised', deep=0.3, name='brand', gloss=0.4)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.2 + 0.06 * np.maximum(-y - 28, 0), np.abs(y + 34) - 8), fine(np.maximum(vents(x, y, z, -34, 3.0, 1.1, 1), 3.1 - length(x, z))), 0.15), (-6, -44, -6), (6, -24, 6), 'ms_wire', 0.35, 220)
