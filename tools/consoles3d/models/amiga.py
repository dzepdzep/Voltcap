"""
Commodore Amiga 500 (1987, US keys). Three cameras solved together: Bill Bertram's Amiga500_system (CC BY-SA 2.5) and the Milan science museum's 15808 from the front right and from behind
(CC BY-SA 4.0), all points within about a dot or two; scale from the 474 mm width. That gives 324 mm of depth (the Science Museum measured 323).
The mouse: Commodore_Amiga_Mouse (public page on Commons) and Bertram's picture, 64.5 x 94 x 31 mm, about 3 %.
Approximate: inside the disk slot, the underside's small openings; the keys' small second legends are set in Helvetica; serial number and the workshop's stickers left out.
"""
from kit import *
import sg

SETS = {'amiga': dict(console=('amiga_console', -55, 60, 10), pad=('amiga_pad', 245, -60, -14), cam=(-4, 35, 1.0), plug='amiga_plug', port=(139.0, 318.0, 15.6), out=((0, 103, 11), (0, 1, 0)), r=2.5, mt='am_wire', back=True, via=[(215, 330), (290, 230), (262, 90)])}
mat('am_body', '#cdc5b0', 0.5, 0.05); mat('am_low', '#c8c0aa', 0.52, 0.05); mat('am_key', '#dedac9', 0.45, 0.02); mat('am_grey', '#958d7c', 0.47, 0.02); mat('am_deep', '#14120e', 0.9); mat('am_line', '#85795f', 0.7)
mat('am_plate', '#9a9a98', 0.3, 0.0, 0.0, 0.6); mat('am_led', '#f0455a', 0.25, 0, 0.4, 0, 0.9); mat('am_off', '#4a3a30', 0.3); mat('am_mouse', '#c9c6ba', 0.48, 0.05); mat('am_mkey', '#b3aea4', 0.48, 0.03); mat('am_wire', '#a9a498', 0.5, 0.02)
INK = '#1c1a17'; W2 = 237.0; PX = 19.2; X0 = -227.5; XD = 80.6; XN = 147.1; SL = 0.258; RY = [23.6, 42.6, 61.6, 80.6, 99.6, 127.0]
def deck(y): return 14.5 + SL * y
def ytop(y): return np.where(y < 147.0, deck(y), np.where(y < 174, 52.4 + 0.215 * (y - 147), 58.2 - 0.0125 * (y - 174)))
UP = Flat(curve([(7, 2.6), (3.0, 4.5), (1.8, 8.5), (2.0, 12), (4.5, 15.0), (9.0, 16.8)], 40, closed=False).tolist() + [(147, 52.4), (150, 53.1), (174, 58.2), (290.5, 56.7), (324.2, 56.7), (324.2, 2.6)], 0.25, soft=0.8)
HOLES = [(-228.1, 70.7, 42.3, 119.1), (X0 + .75 * PX - .6, X0 + 14.75 * PX + .6, 23.2, 45), (-228.1, X0 + PX + .6, 126.4, 146.6), (X0 + 1.5 * PX - .6, X0 + 7.75 * PX + .6, 126.4, 146.6), (X0 + 8.25 * PX - .6, X0 + 14.5 * PX + .6, 126.4, 146.6),
         (XD - .6, XD + 3 * PX + .6, 99.2, 119.1), (XD - .6, XD + 3 * PX + .6, 42.3, 61.8), (XD + PX - .6, XD + 2 * PX + .6, 44, 81), (XN - .6, XN + 4 * PX + .6, 23.2, 119.1)]


def rows():
    """(left, right, near row, rows deep, grey, legends on top, legend in front)."""
    out = []; G = True
    def row(r, x, keys, x0=X0):
        x = x0 + x * PX
        for k in keys: w = k[2] if len(k) > 2 else 1; out.append((x, x + w * PX, r, 1, k[1], k[0], k[3] if len(k) > 3 else '')); x += w * PX
    row(5, 0, [('Esc', G)]); row(5, 1.5, [(f'F{i}', G, 1.25) for i in range(1, 6)]); row(5, 8.25, [(f'F{i}', G, 1.25) for i in range(6, 11)])
    row(4, 0, [('~|`', G, 1.5)] + [(a, False) for a in ('!|1', '@|2', '#|3', '$|4', '%|5', '^|6', '&|7', '*|8', '(|9', ')|0', '_|-', '+|=', '||\\')] + [('<-', G)])
    row(3, 0, [('tab', G, 2)] + [(c, False) for c in 'QWERTYUIOP'] + [('{|[', False), ('}|]', False)])
    row(2, 0, [('Ctrl', G, 1.25), ('Caps|Lock', G)] + [(c, False) for c in 'ASDFGHJKL'] + [(':|;', False), ('"|\'', False)])
    row(1, 0, [('shift', G, 2.75)] + [(c, False) for c in 'ZXCVBNM'] + [('<|,', False), ('>|.', False), ('?|/', False), ('shift', G, 2.75)])
    row(0, .75, [('Alt', G, 1.25), ('A', G, 1.25), ('', False, 9), ('A', G, 1.25), ('Alt', G, 1.25)])
    row(4, 0, [('Del', G, 1.5), ('Help', G, 1.5)], XD); row(1, 0, [('<-', False), ('v', False), ('->', False)], XD); row(2, 1, [('^', False)], XD)
    row(4, 0, [('(', G, 1, 'NumL'), (')', G, 1, 'ScrL'), ('/', G), ('*', G, 1, 'PrtSc')], XN); row(3, 0, [('7', False, 1, 'Home'), ('8', False, 1, '^'), ('9', False, 1, 'Pg Up'), ('-', G)], XN); row(2, 0, [('4', False, 1, '<-'), ('5', False), ('6', False, 1, '->'), ('+', G)], XN)
    row(1, 0, [('1', False, 1, 'End'), ('2', False, 1, 'v'), ('3', False, 1, 'Pg Dn')], XN); row(0, 0, [('0', False, 2, 'Ins'), ('.', False, 1, 'Del')], XN)
    out.append((XN + 3 * PX, XN + 4 * PX, 0, 2, True, 'E|n|t|e|r', '')); return out


def arrow(p, t, x, y, s=1.0, c=INK):
    a = {'<-': (-1, 0), '->': (1, 0), '^': (0, 1), 'v': (0, -1)}[t]; n = (-a[1], a[0]); f = lambda u, v: (x + s * (a[0] * u + n[0] * v), y + s * (a[1] * u + n[1] * v)); p.line([f(-2.2, 0), f(0.9, 0)], c, 0.45 * s); p.poly([f(2.3, 0), f(0.6, 0.95), f(0.6, -0.95)], c)


def console():
    def holes(x, y, g=0.0): return np.minimum.reduce([np.maximum(np.abs(x - (a + b) / 2) - (b - a) / 2 - g, np.abs(y - (c + d) / 2) - (d - c) / 2 - g) for a, b, c, d in HOLES])
    def solid(x, y, z):
        base = both(np.abs(x) - W2 + 1.2 * np.clip((z - ytop(y) + 9) / 9, 0, 1) ** 2, UP(y, z), 4.5)
        # Behind the crease only the block goes on up; round it runs a ledge, and behind it the comb.
        over = np.maximum(y - 168.0, z - 34.6); ledge = np.maximum(base, np.where(y > 171, z - 34.6 + 0.0 * y, -99) + 0 * x); ledge = np.maximum(base, np.minimum(174.5 - y, 99) * -1) if False else ledge
        block = both(both(np.abs(x) - 230.6, np.maximum(UP(y, z), y - 291.0), 1.5), 150 - y, 0.5)
        comb = both(np.abs(x) - 227.6, np.maximum(np.maximum(y - 319.8, z - (55.6 - 0.088 * (y - 290))), 280 - y), 1.0)
        front = both(base, y - 173.0, 0.6); low = both(base, z - 34.6, 1.6); return np.minimum(np.minimum(front, low), np.minimum(block, comb))
    def seam(y): return np.where(y < 145, 8.0 + 0.235 * y, np.where(y < 151, 42.1 - 2.45 * (y - 145), 27.4 - 0.022 * (y - 151)))
    def upper(x, y, z):
        d = solid(x, y, z); t = ytop(y); d = np.maximum(d, np.where(np.abs(x) < 222.5, np.maximum(seam(y), np.where(y > 300, 30.6, 0)), np.where(y > 316, np.maximum(23.0, 0), seam(y))) + 0.35 - z)
        d = cut(d, np.maximum(holes(x, y), t - 8 - z), 0.6)
        d = cut(d, fine(np.maximum(np.maximum(np.abs(y - 147.4) - 0.55, t - 0.6 - z), np.where(x < 51.5, 120 - y, -99) * 0)), 0.1)
        g = np.maximum(np.maximum(np.abs(np.mod(y - 225.0 + 3.1, 6.25) - 3.1) - 0.95, np.abs(y - 250) - 26.6), np.maximum(x - 217.2, t - 1.5 - z)); d = cut(d, g, 0.25)
        c = np.maximum(np.maximum(np.abs(np.mod(x + 3.0, 6.0) - 3.0) - 1.6, np.abs(x) - 223.5), np.maximum(np.maximum(290.9 - y, 35.2 - z), np.minimum(y - 330, -(np.minimum(55.6 - 0.088 * (y - 290) - z, 319.8 - y) - 4.2)) * 1.0)); d = cut(d, np.maximum(c, 0 * z - 99), 0.3)
        # The disk drive in the right side: its slot, the hollow for the fingers, the button.
        d = cut(d, np.maximum(np.maximum(np.abs(y - 234) - 16, 39 - z), 227.0 - x), 1.2); d = cut(d, np.maximum(np.maximum(np.abs(y - 234) - 17, np.abs(z - 31.5) - 4.0), 230.8 - x), 0.8)
        s = np.minimum(np.maximum(np.abs(y - 236) - 47, np.abs(z - 36.2) - 3.1), np.maximum(np.abs(y - 234) - 15.5, np.abs(z - 38.6) - 5.2)); d = cut(d, np.maximum(s, 206 - x), 0.4)
        r = length(y - 168, (z - 41) * 0.92); d = cut(d, np.maximum(r - 11, W2 - 1.5 + 0.9 * np.square(np.clip(r / 11, 0, 1)) - x), 0.25)
        d = cut(d, np.maximum(rounded2(y - 270, z - 24.6, 15.4, 8.0, 0.6), 233 - x), 0.2)
        for cy in (141.3, 133.4): d = cut(d, np.maximum(rounded2(x - 208.4, y - cy, 16.8, 2.8, 0.5), deck(y) - 1.4 - z), 0.15)
        return cut(d, np.maximum(rounded2(x - 209.5, y - 164.1, 15.8, 16.0, 0.8), t - 0.6 - z), 0.15)
    Part('upper', upper, (-240, -2, 5), (240, 327, 62), 'am_body', 1.0, 11000)
    PORTS = [(139, 34), (100, 36.5), (26.3, 49), (-30.5, 55), (-89, 58), (-131, 21), (-168.6, 51)]; RC = (76.7, 60.0, -203.5)
    def lower(x, y, z):
        k = np.clip((seam(y) - z) / 26, 0, 1); d = both(np.abs(x) - W2 + 0.9 + 3.5 * k * k, np.maximum(UP(y, z), y - 319.5), 2.0); d = np.maximum(d, z - np.where((y > 300) & (np.abs(x) < 222), 30.0, seam(y) - 0.35)); d = np.maximum(d, (np.abs(x) - 224 - (319.5 - y) * 0.75) * 0.8)
        for cx, w in PORTS: d = cut(d, np.maximum(rounded2(x - cx, z - 15.0, w, 17.2, 0.4), 306 - y), 0.3)
        for cx in RC: d = cut(d, np.maximum(length(x - cx, z - 16.6) - 7.6, 309 - y), 0.3)
        return cut(d, np.maximum(holes(x, y, 2), deck(y) - 14 - z), 0.3)
    Part('lower', lower, (-240, -2, 0), (240, 322, 46), 'am_low', 1.1, 5000)
    Part('seam', lambda x, y, z: np.maximum(np.maximum(both(np.abs(x) - W2 + 2.0, np.maximum(UP(y, z) + 1.0, y - 318), 2.0), np.abs(z - np.where((y > 300) & (np.abs(x) < 222), 30.3, seam(y))) - 0.7), -np.maximum(np.maximum(np.abs(x) - W2 + 7, UP(y, z) + 6), y - 312)), (-238, 0, 5), (238, 320, 46), 'am_deep', 1.1, 700)
    Part('well', lambda x, y, z: np.maximum(holes(x, y, 1.0), np.abs(z - deck(y) + 7.6) - 0.5), (-232, 20, 8), (228, 149, 52), 'am_deep', 1.1, 120)
    Part('bands', lambda x, y, z: np.maximum(np.maximum(np.abs(np.mod(y - 225.0 + 3.1, 6.25) - 3.1) - 0.96, np.abs(y - 250) - 26.4), np.maximum(np.abs(z - ytop(y) + 1.6) - 0.3, np.maximum(x - 217.0, -229.6 - x))), (-231, 222, 53), (219, 278, 60), 'am_line', 0.5, 500)
    block('drive', (212, 236, 36.4), (10, 96, 10), 'am_deep', 0.3, light=30); Part('button', lambda x, y, z: both(rounded2(y - 270, z - 24.6, 14.2, 6.9, 0.6), np.abs(x - 235.0) - 2.8, 0.5), (231, 261, 19), (239, 279, 30), 'am_body', 0.35, 70)
    # Keys.
    for a, b, r, n, grey, top_, front in rows():
        if grey and r == 3 and top_ == '' : continue
        cx, w = (a + b) / 2, b - a - 1.0; y0 = RY[r]; h = 18.2 + 19.0 * (n - 1); cy = y0 + 9.4 + 9.5 * (n - 1); base = float(deck(cy)); H = [8.4, 8.3, 8.2, 8.4, 8.7, 8.7][r]; tilt = [-0.15, -0.07, 0.0, 0.03, 0.05, -0.02][r]
        if n == 2: H, tilt = 8.3, -0.08
        def key(x, y, z, cx=cx, cy=cy, w=w, h=h, base=base, H=H, tilt=tilt):
            t = z - base - SL * (y - cy); k = np.clip((t + 5) / (H + 5), 0, 1.1); sd = rounded2(x - cx, y - cy - 1.7 * k, w - 5.0 * k, h - 6.0 * k, 0.8 + 1.6 * k); wd = (w - 5) / 2
            dip = 0.8 * (1 - np.square(np.clip(np.abs(x - cx) / 7.0, 0, 1))) if w < 24 else 0.45 * (1 - np.square(np.clip(np.abs(x - cx) / wd, 0, 1))) if w < 60 else 0.0; return both(np.maximum(sd, -7 - t), t - H - tilt * (y - cy) + dip, 0.8)
        m_ = 'am_grey' if grey else 'am_key'; Part('key', key, (cx - w / 2 - 1, cy - h / 2 - 1, base - 11), (cx + w / 2 + 1, cy + h / 2 + 1, base + 16), m_, 0.5, 70 if w < 40 else 110)
        def up(p, L=top_, w=w, h=h):
            l, t = -(w - 6) / 2 + 1.6, (h - 7) / 2 - 1.9
            def T(s, x, y, hh): k = words(s, 'helv', INK, 1.25); ww = hh * k.shape[1] / k.shape[0]; p.sign(k, x + ww / 2, y, ww)
            if L in ('<-', '->', '^', 'v'): arrow(p, L, l + 2.0, t - 0.4, 0.95)
            elif L == 'shift': p.line([(l + 0.2, t - 0.2), (l + 2.2, t + 1.5), (l + 4.2, t - 0.2), (l + 3.1, t - 0.2), (l + 3.1, t - 1.5), (l + 1.3, t - 1.5), (l + 1.3, t - 0.2), (l + 0.2, t - 0.2)], INK, 0.4)
            elif L == 'tab':
                for s, y in ((-1, t), (1, t - 5)): p.line([(l, y), (l + 5, y)], INK, 0.45); e = l if s < 0 else l + 5; p.poly([(e, y), (e - s * 1.7, y + 0.95), (e - s * 1.7, y - 0.95)], INK); p.line([(e, y - 1.2), (e, y + 1.2)], INK, 0.5)
            elif L == 'A': T('A', l + 1.5, t - 0.4, 3.0)
            elif len(L) == 1: T(L, l, t - 0.3, 3.1 if L.isalnum() else 2.3)
            elif '|' in L and L[0] != '|':
                q = L.split('|')
                if len(q) > 2:
                    for i, s in enumerate(q): T(s, l + i * 0.8, t - i * 2.4, 2.0)
                elif len(q[0]) > 1: T(q[0], l, t - 1.2, 2.2); T(q[1], l, t - 4.1, 2.2)
                else: T(q[0], l, t, 2.3 if q[0] not in '~_' else 0.8); T(q[1], l, t - 5.2, 2.3 if q[1].isdigit() else 1.6 if q[1] not in '-`' else 0.6)
            elif L: (T('|', l, t, 2.4), T('\\', l, t - 5.2, 2.4)) if L[0] == '|' else T(L, l, t - 0.2, 2.2)
        if top_ and top_ != 'ret': put(canvas(w - 5.6, h - 6.6, up, 22), (cx, cy + 1.7, 100), w - 5.6, gloss=0.5, name='letter')
        if front:
            def fr(p, L=front):
                if L in ('<-', '->', '^', 'v'): arrow(p, L, 0, 0, 1.0)
                else: k = words(L, 'helvb', INK, 1.15); p.sign(k, 0, 0, 2.5 * k.shape[1] / k.shape[0])
            put(canvas(11.6, 5.0, fr, 22), (cx, y0 - 7.0, base + 1.2), 11.6, 'front', lean=16, gloss=0.5, name='front', reach=10.0)
    # Return: an L over two rows.
    ra, rb = X0 + 13.25 * PX + 0.5, X0 + 15.5 * PX - 0.5; rc = X0 + 14 * PX + 0.5
    def ret(x, y, z):
        t = z - deck(y); k = np.clip((t + 5) / 13.2, 0, 1.1); lo = rounded2(x - (ra + rb) / 2, y - 71.0 - 1.7 * k, rb - ra - 5 * k, 18.2 - 6 * k, 0.8 + 1.6 * k); hi = rounded2(x - (rc + rb) / 2, y - 80.5 - 1.7 * k, rb - rc - 5 * k, 37.2 - 6 * k, 0.8 + 1.6 * k); return both(np.maximum(np.minimum(lo, hi), -7 - t), t - 8.3 - 0.02 * (y - 80) + 0.35 * (1 - np.square(np.clip((x - (rc + rb) / 2) / 12, -1, 1))), 0.8)
    Part('key', ret, (ra - 1, 60, 20), (rb + 1, 101, 52), 'am_grey', 0.5, 170)
    def rt(p): p.line([(8, 7), (8, -7), (-5, -7)], INK, 0.6); p.poly([(-8, -7), (-4.4, -5.6), (-4.4, -8.4)], INK)
    put(canvas(20, 20, rt, 22), (52, 81, 100), 20, gloss=0.5, name='letter')
    # The marks: the Commodore plate, the raised AMIGA, the two lamps.
    block('plate', (209.5, 164.1, 0), (0.1, 0.1, 0.1), 'am_plate', 0.0, light=12) if False else None
    Part('plate', lambda x, y, z: np.maximum(rounded2(x - 209.5, y - 164.1, 15.0, 15.2, 0.6), np.abs(z - ytop(y) + 0.5) - 0.35), (201, 155, 52), (218, 173, 60), 'am_plate', 0.3, 40)
    put(art('s_c64', crop=(0, 0, 0.15, 0.46), colour='#f2f2ee'), (209.3, 164.1, 100), 11.6, gloss=0.4, name='cbm')
    k = art('s_amiga'); k = k[int(k.shape[0] * 0.44):, int(k.shape[1] * 0.215):].copy(); m_ = np.clip((k[..., :3].min(-1) - 0.8) / 0.15, 0, 1) * k[..., 3]; yy, xx = np.nonzero(m_ > 0.5); k = k[yy.min():yy.max() + 1, xx.min():xx.max() + 1]; m_ = m_[yy.min():yy.max() + 1, xx.min():xx.max() + 1]
    import cv2; m_ = cv2.resize(m_.astype(np.float32), (1040, 216), interpolation=cv2.INTER_AREA); col = np.array([0xcd, 0xc5, 0xb0]) / 255.0; put(np.dstack([np.full(m_.shape, c, np.float32) for c in col] + [m_]), (165.4, 198.4, 100), 104.3, how='raised', deep=0.7, name='amiga', gloss=0.5)
    for t, cy, m_, wd in (('POWER', 141.3, 'am_led', 14.2), ('DRIVE', 133.4, 'am_off', 11.0)):
        Part('lamp', lambda x, y, z, cy=cy: np.maximum(rounded2(x - 208.4, y - cy, 16.4, 2.4, 0.4), np.abs(z - deck(y) + 0.9) - 0.5), (199, cy - 2, 44), (218, cy + 2, 54), m_, 0.3, 30); put(words(t, 'helvb', '#8d8672', 1.5), (198.2 - wd / 2, cy + 0.3, 100), wd, gloss=0.5, name='word')
    # The back: two joystick ports, two sound sockets, disk, serial, printer, power, video, mono picture.
    for (cx, w), (sh, n1, n2, pins) in zip(PORTS, [(16.9, 5, 4, 1), (16.9, 5, 4, 1), (36.0, 12, 11, 0), (38.4, 13, 12, 1), (38.4, 13, 12, 0), (0, 0, 0, 0), (36.0, 12, 11, 1)]):
        block('bed', (cx, 306.5, 15), (w, 0.8, 17), 'am_deep', 0.1, light=12)
        if not sh: block('pwr', (cx, 311, 15), (15.5, 9, 14.0), 'k_black', 0.5, light=40); [knob('hole', (cx + 4 * math.cos(a), 315.6, 15 + 4 * math.sin(a)), 1.2, 0.4, 'k_deep', 1, 0.05, 0.2, 12) for a in (0.3, 1.6, 2.9, 4.1, 5.4)]; continue
        block('flange', (cx, 309.0, 15), (sh + 14, 1.0, 12.4), 'k_steel', 0.3, light=30)
        Part('dsub', lambda x, y, z, cx=cx, sh=sh: np.maximum(np.maximum(sg.dee(-(x - cx), z - 15, sh, 8.6, 2.0), np.abs(y - 312.0) - 3.4), -np.maximum(sg.dee(-(x - cx), z - 15, sh - 1.2, 7.4, 1.6), 314.2 - y)), (cx - sh / 2 - 1, 308, 9), (cx + sh / 2 + 1, 316, 21), 'k_steel', 0.3, 150)
        Part('dsubin', lambda x, y, z, cx=cx, sh=sh: np.maximum(sg.dee(-(x - cx), z - 15, sh - 1.3, 7.3, 1.6), np.abs(y - (313.0 if pins else 314.6)) - 0.8), (cx - sh / 2, 311, 10), (cx + sh / 2, 316.5, 20), 'k_black', 0.35, 60)
        for j, n in enumerate((n1, n2)):
            for i in range(n): knob('pin' if pins else 'hole', (cx + (i - (n - 1) / 2) * 2.76, 314.6 if pins else 315.45, 16.4 - j * 2.84), 0.5 if pins else 0.6, 2.4 if pins else 0.3, 'k_gold' if pins else 'k_deep', 1, 0.1, 0.2, 12)
        for s in (-1, 1): knob('nut', (cx + s * (sh / 2 + 4.1), 311.5, 15), 2.5, 5.0, 'k_steel', 1, 0.3, light=40); knob('nutin', (cx + s * (sh / 2 + 4.1), 314.1, 15), 1.4, 0.4, 'k_deep', 1, 0.1, light=16)
    for cx in RC: knob('bed', (cx, 309.2, 16.6), 7.5, 0.6, 'am_deep', 1, 0.1, light=40); knob('rca', (cx, 312.6, 16.6), 4.2, 7.2, 'k_steel', 1, 0.4, light=70); knob('rcain', (cx, 316.3, 16.6), 3.3, 0.6, 'k_red', 1, 0.1, light=40); knob('rcahole', (cx, 316.7, 16.6), 1.3, 0.3, 'k_deep', 1, 0.05, light=20)
    for t, x, w in (('1  JOYSTICK', 139, 22), ('2  JOYSTICK', 100, 22), ('L  AUDIO  R', 68.4, 22), ('DISK DRIVE', 26, 22), ('SERIAL PORT', -30, 24), ('PARALLEL PORT', -89, 28), ('POWER', -131, 12), ('VIDEO', -168, 11), ('MONO', -203.5, 9)): put(words(t, 'helvb', '#8a816c', 1.3), (x, 400, 4.4), w, 'back', gloss=0.5, name='word', deep=0.3)
    def warn(p):
        p.box(0, 0, 50, 21, '#d9d9d2', r=0.8); p.sign(words('WARNING', 'helvb', '#222220', 1.35), 0, 7.6, 20)
        for i, t in enumerate(('TO PREVENT DAMAGE TURN', 'POWER OFF BEFORE CON-', 'NECTING  OR  REMOVING')): p.sign(words(t, 'helv', '#222220', 1.2), 0, 3.8 - 3.7 * i, 45)
        p.sign(words('CABLES.', 'helv', '#222220', 1.2), -15.2, -7.4, 14.5)
    put(canvas(50, 21, warn, 22), (189, 400, 14.6), 50, 'back', gloss=0.4, name='warning')
    for sx in (-1, 1):
        for y in (20, 290): knob('foot', (sx * 205, y, 1.6), 7, 3.2, 'k_rubber', e=0.4, light=60)


def pad(at=None):
    """The two-button mouse, its lead leaving in front."""
    W, L = 64.5, 94.2; off = lambda y: 13.8 - 0.05 * y
    def shell(x, y, z):
        s = z - off(y); roof = np.maximum(s - 6.5 - 10.4 * np.clip((L - y) / 70.9, 0, 2), s - 6.5 - 10.4 * y / 23.3 + 0.0); side_ = s - 6.5 - (W / 2 - np.abs(x)) * (10.4 / 7.8) * np.clip((L - y) / 70.9, 0.0, 1.35)
        return both(rounded2(x, y - L / 2, W, L, 7.5), np.maximum(roof * 0.95, side_ * 0.72), 1.1)
    def keys(x, y, g): return np.minimum(rounded2(x - 12.4, y - 73.8, 15 + g, 24.6 + g, 0.8), rounded2(x + 12.4, y - 73.8, 15 + g, 24.6 + g, 0.8))
    def up(x, y, z): d = np.maximum(shell(x, y, z), off(y) + 0.2 - z); return cut(d, np.maximum(keys(x, y, 0.8), off(y) + 3 - z), 0.3)
    Part('shell', up, (-34, -2, 6), (34, 97, 34), 'am_mouse', 0.5, 1500, at)
    def low(x, y, z):
        k = np.clip((off(y) - z) / 6, 0, 1); a = both(rounded2(x, y - L / 2, W - 0.4 - 3 * k * k, L - 0.4 - 3 * k * k, 7.5), np.maximum(z - off(y) + 0.2, off(y) - 5.6 - z), 0.6); b = both(rounded2(x, y - 41, W - 7, 78, 6), np.maximum(z - off(y) + 1, 0.6 - z), 1.2); return np.minimum(a, b)
    Part('under', low, (-34, -2, 0), (34, 97, 16), 'am_mouse', 0.6, 700, at)
    Part('split', lambda x, y, z: np.maximum(rounded2(x, y - L / 2, W - 1.2, L - 1.2, 7), np.maximum(np.abs(z - off(y)) - 0.35, -(rounded2(x, y - L / 2, W - 6, L - 6, 5)))), (-33, -1, 7), (33, 96, 16), 'am_line', 0.5, 120, at)
    for s in (-1, 1):
        def key(x, y, z, s=s):
            t = z - off(y) - 6.5 - 10.4 * (L - y) / 70.9; k = np.clip(t / 4, 0, 1); f = np.maximum(t - 1.2 - 0.17 * (y - 64), t - 1.6 - 0.9 * (y - 61.8)); return both(rounded2(x - s * 12.4, y - 73.8 - 0.4 * k, 15 - 0.8 * k, 24.6 - 0.8 * k, 1.2), np.maximum(f * 0.9, off(y) + 4 - z), 0.8)
        Part('button', key, (s * 12.4 - 9, 60, 12), (s * 12.4 + 9, 88, 30), 'am_mkey', 0.35, 260, at)
    Part('boot', lambda x, y, z: cut(both(both(np.abs(x) - 5.5 + 0.18 * (y - L), np.abs(z - 11.0) - 4.2 + 0.1 * (y - L), 0.8), np.abs(y - L - 5) - 6.5, 0.4), fine(np.maximum(vents(x, y, z, L + 3, 3.4, 1.3, 1), np.maximum(3.0 - length(x, z - 11.0), L + 0.5 - y))), 0.15), (-7, L - 3, 5), (7, L + 13, 17), 'am_wire', 0.4, 320, at)


def plug():
    """The mouse's flat plug: a ribbed back, the Commodore sign, the metal mouth."""
    def grip(x, y, z): d = both(rounded2(x, y + 20, 31, 36, 3.2), np.abs(z) - 7.6, 1.4); d = cut(d, fine(np.maximum(np.maximum(vents(x, y, z, -28, 1.9, 0.7, 1), np.abs(y + 26) - 8.4), np.maximum(np.abs(x) - 11.5, 7.2 - np.abs(z)))), 0.1); return cut(d, np.maximum(rounded2(x, y + 7.5, 3.2, 2.4, 0.2), 6.6 - z), 0.1)
    Part('grip', grip, (-17, -40, -9), (17, 0, 9), 'am_mouse', 0.42, 420); Part('mouth', lambda x, y, z: np.maximum(sg.dee(x, z, 19.0, 10.6, 2.6), np.abs(y - 1.0) - 3.6), (-11, -3, -7), (11, 5, 7), 'k_steel', 0.3, 90)
    put(art('s_c64', crop=(0, 0, 0.15, 0.46), colour='#a9a498'), (0, -13.4, 30), 8.0, gloss=0.5, name='cbm')
    Part('boot', lambda x, y, z: union(np.maximum(length(x, z) - 4.4 - 0.06 * (y + 38), np.abs(y + 46) - 9), rim(length(x, z) - 4.6, np.abs(y + 54) - 1.1, 0.5), 0.3), (-7, -57, -7), (7, -36, 7), 'am_wire', 0.4, 220)
