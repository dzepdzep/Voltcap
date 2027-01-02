"""
Commodore 64 (1982, the "breadbin"). Two cameras solved together from Commodore-64-Computer-FL and -BL (Evan-Amos, public domain); scale from the 19.05 mm key pitch and the 404 mm width.
That gives 200.5 mm of depth and 67 of height, as the Ingenium (405 x 205 x 70) and the Berlin museum (407 x 200 x 68) measured theirs.
Approximate: the underside, what lies behind the openings at the back; the small graphic signs on the keys are simplified.
The stick is the Competition Pro 5000, the C64's classic (Commodore sold none of its own worth the name with it): two cameras solved together from the Centre for Computing History's photo and the C64-Wiki's,
scale from its 35 mm ball: about 3 %. Approximate: its underside, the moulded words in front (too soft to read on both photos, set in a plain bold italic).
"""
from kit import *
import sg

SETS = {'c64': dict(console=('c64_console', -60, 60, 12), pad=('c64_pad', 185, -95, -24), cam=(-4, 34, 1.0), plug='c64_plug', port=(205.0, 127.0, 18.2), face=90, out=((0, 116, 9), (0, 1, 0)), r=2.4, mt='c6_wire', via=[(262, 60), (250, -20)])}
mat('cp_base', '#1b1b1c', 0.5, 0.16); mat('cp_gloss', '#121213', 0.16, 0.0, 0.5); mat('cp_red', '#c81a1c', 0.2, 0.02, 0.5)
mat('c6_body', '#c9c0a8', 0.5, 0.05); mat('c6_low', '#c3baa2', 0.52, 0.05); mat('c6_line', '#8f7b55', 0.7); mat('c6_deep', '#15120d', 0.9); mat('c6_key', '#3a2f22', 0.42, 0.02); mat('c6_fkey', '#857e6c', 0.45, 0.02); mat('c6_plate', '#9d9c93', 0.35, 0.0, 0.0, 0.5); mat('c6_cream', '#ddd6c0', 0.5)
mat('c6_panel', '#22282b', 0.5); mat('c6_led', '#7c0f12', 0.12, 0, 0.9); mat('c6_wire', '#1b1b1c', 0.45, 0.01)
INK, INK2 = '#efeee6', '#e9e3cc'; W2, D = 202.0, 200.5; SL = 0.1435; LEAN = math.degrees(math.atan(SL))
def deck(y): return 46.9 + SL * (y - 15.5)
def ytop(y): return np.where(y < 127, deck(y), 62.9 + 0.045 * (y - 127))
PROFILE = Flat(curve([(17, 0), (6, 1.8), (1.6, 9), (0, 20.8), (-1.6, 28), (0.6, 36), (6.5, 42.6), (15.5, 46.5)], 60, closed=False).tolist() + [(60, 53.3), (127, 62.9), (160, 64.4), (181, 65.3), (187, 64.6), (191, 61.5), (194, 54), (197.5, 40), (200.5, 25), (200.5, 20.8), (200.2, 3), (198, 0)], 0.25, soft=0.6)
PX = 19.05; X0, X1 = -184.4, -189.2; RY = {1: 109.9, 2: 90.9, 3: 71.9, 4: 52.9, 5: 33.9}


def rows():
    """(left, right, row, grey, top legend, front legend or the two signs)."""
    out = []
    def row(r, x, keys):
        for k in keys: w = k[2] if len(k) > 2 else 1; out.append((x, x + w * PX, r, False, k[0], k[1])); x += w * PX
    row(1, X0, [('<-', '')] + list(zip(('!|1', '"|2', '#|3', '$|4', '%|5', '&|6', "'|7", '(|8', ')|9', '0'), ('BLK', 'WHT', 'RED', 'CYN', 'PUR', 'GRN', 'BLU', 'YEL', 'RVS|ON', 'RVS|OFF'))) + [('+', '~c'), ('-', '~v'), ('£', '~n'), ('CLR|HOME', ''), ('INST|DEL', '')])
    row(2, X0, [('CTRL', '', 1.5)] + [(c, '~' + s) for c, s in zip('QWERTYUIOP@*', 'dohvvhquasnh')] + [('^', 'π'), ('RESTORE', '', 1.5)])
    row(3, X1, [('RUN|STOP', ''), ('SHIFT|LOCK', '')] + [(c, '~' + s) for c, s in zip('ASDFGHJKL', 'SHhhvvquL')] + [('[|:', ''), (']|;', ''), ('=', ''), ('RETURN', '', 2)])
    row(4, X1, [('C=', ''), ('SHIFT', '', 1.5)] + [(c, '~' + s) for c, s in zip('ZXCVBNM', 'DChxvnm')] + [('<|,', ''), ('>|.', ''), ('?|/', ''), ('SHIFT', '', 1.5), ('C|u', ''), ('C|l', '')])
    out.append((-136, 35.2, 5, False, '', ''))
    for i in range(4): out.append((141.8, 170.8, 1 + i, True, f'f {2 * i + 1}', f'f {2 * i + 2}'))
    return out


def sign(p, s, x, y, k):
    """One of the graphic signs in its little box."""
    a = 2.0; p.box(x, y, 4.6, 4.6, INK2); p.box(x, y, 3.9, 3.9, '#3a2f22')
    if s in 'dSHDC': p.oval(x, y, 3.0, 3.0, INK2)
    elif s == 'o': p.oval(x, y, 3.0, 3.0, INK2); p.oval(x, y, 1.9, 1.9, '#3a2f22')
    elif s == 'h': p.box(x, y, 4.2, 0.6, INK2)
    elif s in 'vc': p.box(x, y, 0.6, 4.2, INK2); s == 'c' and p.box(x, y, 4.2, 0.6, INK2)
    elif s == 'x': p.line([(x - a, y - a), (x + a, y + a)], INK2, 0.6); p.line([(x - a, y + a), (x + a, y - a)], INK2, 0.6)
    elif s == 'n': p.poly([(x - a, y - a), (x + a, y - a), (x + a, y + a)], INK2)
    elif s == 'm': p.line([(x - a, y + a), (x + a, y - a)], INK2, 0.6)
    elif s == 'L': p.box(x - 1.4, y, 0.7, 4.2, INK2); p.box(x, y - 1.4, 4.2, 0.7, INK2)
    elif s == 'q': p.line([(x - a, y - 0.3), (x, y - 0.3), (x, y - a)], INK2, 0.6)
    elif s == 'u': p.line([(x + a, y - 0.3), (x, y - 0.3), (x, y - a)], INK2, 0.6)
    elif s == 'a': p.box(x, y + 1, 4.2, 2.0, INK2)
    elif s == 's': p.box(x, y - 1, 4.2, 2.0, INK2)


def hole(x, y, g=0.0):
    a = rounded2(x - (X0 + 119.9) / 2, y - 100.3, 119.9 - X0 + 2 * g, 38.8 + 2 * g, 1); b = rounded2(x - (X1 + 115.2) / 2, y - 62.2, 115.2 - X1 + 2 * g, 38.8 + 2 * g, 1); c = rounded2(x + 50.4, y - 36, 172.6 + 2 * g, 24.4 + 2 * g, 1); d = rounded2(x - 156.3, y - 81.2, 30.2 + 2 * g, 76.8 + 2 * g, 1); return np.minimum.reduce([a, b, c, d])


def console():
    def solid(x, y, z): return both(np.abs(x) - W2, PROFILE(y, z), 3.0)
    def side(x, y, z):                                      # the opening for the sockets in the right side
        f = rounded2(y - 136, z - 19.5, 112 - 2.0 * np.clip(x - 199, -3, 6), 23 - 1.0 * np.clip(x - 199, -3, 6), 3.5); return np.maximum(f, 196 - x)
    BACK = ((121.3, 76.0, 2.6, 21.0), (61.0, 10.6, 12.4, 23.0), (36.0, 12.4, 12.5, 24.6), (0.3, 17.4, 9.0, 26.0), (-30.0, 17.4, 9.0, 26.0), (-75.4, 53.4, 2.6, 20.9), (-149.2, 76.0, 2.6, 20.9))
    def backs(d, x, y, z):
        for i, (cx, w, lo, hi) in enumerate(BACK):
            q = rounded2(x - cx, z - (lo + hi) / 2, w, hi - lo, 0.6) if i not in (3, 4, 2) else np.minimum(length(x - cx, z - lo - w / 2 + 0.2) - w / 2, np.maximum(np.abs(x - cx) - w / 2, np.maximum(z - hi, lo + w / 2 - z)))
            d = cut(d, np.maximum(q, D - (26 if i in (0, 5, 6) else 7) - y), 0.3)
        return d
    def upper(x, y, z):
        d = np.maximum(solid(x, y, z), 21.1 - z); t = ytop(y)
        d = cut(d, np.maximum(hole(x, y), t - 8 - z), 0.5)
        o = rounded2(x, y - 71.2, 392.5, 111.4, 2.0); d = cut(d, fine(np.maximum(np.abs(o) - 0.7, t - 0.95 - z)), 0.1)
        # Five grooves across the back; four of them open as slots over the circuits.
        g = np.abs(np.mod(y - 157.2 + 2.8, 5.6) - 2.8) - 0.95; band = np.abs(y - 168.4) - 13.5; d = cut(d, np.maximum(np.maximum(g, band), t - 1.2 - z), 0.3)
        slot = np.maximum(np.maximum(np.abs(np.mod(y - 157.2 + 2.8, 5.6) - 2.8) - 0.95, np.abs(y - 171.2) - 11.0), np.minimum(np.abs(x - 98.0) - 26.5, np.abs(x - 41.0) - 26.5)); d = cut(d, np.maximum(slot, t - 6 - z), 0.1)
        d = cut(d, np.maximum(rounded2(x + 122.7, y - 172.9, 114.6, 11.6, 5.8), t - 0.6 - z), 0.2); d = cut(d, np.maximum(rounded2(x - 148.5, y - 172.0, 29.5, 9.8, 4.9), t - 0.6 - z), 0.2); d = cut(d, np.maximum(length(x - 157.9, y - 172) - 4.9, t - 5 - z), 0.2)
        return backs(cut(d, side(x, y, z), 0.6), x, y, z)
    Part('upper', upper, (-205, -5, 19), (205, 203, 70), 'c6_body', 1.0, 9000)
    def lower(x, y, z):
        d = np.maximum(solid(x, y, z), z - 20.4); tray = np.minimum(np.abs(x - 121.3) - 39.5, np.abs(x + 112.5) - 78.5); d = union(d, both(tray, np.maximum(np.abs(y - 190) - 12.4, np.abs(z - 1.2) - 2.6), 0.8), 0.4)
        return backs(cut(d, side(x, y, z), 0.6), x, y, z)
    Part('lower', lower, (-205, -5, -3), (205, 205, 23), 'c6_low', 1.1, 3600)
    Part('seam', lambda x, y, z: np.maximum(np.maximum(both(np.abs(x) - W2 + 1.0, PROFILE(y, z) + 1.0, 2.0), np.abs(z - 20.75) - 0.6), -np.maximum(both(np.abs(x) - W2 + 5, PROFILE(y, z) + 5, 2.0), -99)), (-203, -3, 19.5), (203, 202, 22), 'c6_deep', 1.0, 300)
    Part('grooves', lambda x, y, z: np.maximum(np.maximum(np.abs(np.mod(y - 157.2 + 2.8, 5.6) - 2.8) - 0.97, np.abs(y - 168.4) - 13.5), np.maximum(np.abs(z - ytop(y) + 1.25) - 0.3, np.maximum(np.abs(x) - 200.6, -np.minimum(np.abs(x - 98.0) - 26.4, np.abs(x - 41.0) - 26.4)))), (-202, 154, 62), (202, 183, 66), 'c6_line', 0.45, 500)
    Part('frameline', lambda x, y, z: np.maximum(np.abs(rounded2(x, y - 71.2, 392.5, 111.4, 2.0)) - 0.75, np.abs(z - ytop(y) + 0.9) - 0.25), (-199, 12, 44), (199, 130, 65), 'c6_line', 0.5, 300)
    Part('well', lambda x, y, z: np.maximum(hole(x, y, 1.0), np.abs(z - deck(y) + 7.0) - 0.5), (-192, 20, 36), (174, 124, 60), 'c6_deep', 1.0, 60); block('under', (70, 171, 58), (116, 26, 0.8), 'c6_deep', 0.1, light=12)
    # Keys: tall and hollowed from side to side, the legends moulded in.
    for a, b, r, grey, top_, front in rows():
        cx, w = (a + b) / 2, b - a - 1.0; cy = RY[r]; h = 18.1; H = {1: 13.2, 2: 12.0, 3: 11.2, 4: 11.4, 5: 10.5}[r]; base = float(deck(cy)); tilt = {1: 0.24, 2: 0.13, 3: 0.03, 4: -0.05, 5: -0.02}[r] if not grey else {1: 0.20, 2: 0.16, 3: 0.12, 4: 0.08}[r]; bar = r == 5
        def key(x, y, z, cx=cx, cy=cy, w=w, h=h, base=base, H=H, tilt=tilt, bar=bar):
            t = z - base - SL * (y - cy); k = np.clip((t + 4) / (H + 4), 0, 1.1); side_ = rounded2(x - cx, y - cy - 0.9 * k, w - 5.6 * k, h - (5.2 if not bar else 7.5) * k, 1.0 + 1.8 * k)
            roof = t - H - tilt * (y - cy) + (0.95 - 0.95 * np.square(np.clip(np.abs(x - cx) / 6.6, 0, 1)) if not bar and w < 32 else (-0.03 * np.square(y - cy) * -1 if bar else 0.3)); return both(np.maximum(side_, -6 - t), roof, 0.9)
        Part('key', key, (cx - w / 2 - 1, cy - h / 2 - 1, base - 8), (cx + w / 2 + 1, cy + h / 2 + 1, base + 18), 'c6_fkey' if grey else 'c6_key', 0.5, 70 if w < 40 else 110)
        def up(p, top_=top_, w=w):
            def T(t, x, y, hh): k = words(t, 'helvb', INK, 1.22, 0.04); p.sign(k, x, y, hh * k.shape[1] / k.shape[0])
            L = top_.split('|')
            if top_ == '<-': p.line([(-2.6, 0), (2.6, 0)], INK, 0.75); p.poly([(-3.4, 0), (-1.3, 1.2), (-1.3, -1.2)], INK)
            elif top_ == '^': p.line([(0, -2), (0, 2)], INK, 0.75); p.poly([(0, 2.9), (1.2, 0.8), (-1.2, 0.8)], INK)
            elif top_ == 'C=': k = art('s_c64', crop=(0, 0, 0.15, 0.46), colour=INK); p.sign(k, 0, 0, 5.4)
            elif L[0] == 'C' and len(L) == 2:
                k = words('CRSR', 'helvb', INK, 1.2); p.sign(k, 0, 0, 7.6)
                for s in (-1, 1): p.poly([(-0.9, s * 2.0), (0.9, s * 2.0), (0, s * 3.4)] if L[1] == 'u' else [(0.8 * s, s * 2.0), (0.8 * s, s * 3.4), (-1.0 * s, s * 2.7)], INK)
            elif len(L) == 2: n = 1.9 if len(L[1]) > 1 else 2.7; T(L[0], 0, 2.3, n if len(L[0]) > 1 or L[0] not in "'" else 1.2); T(L[1], 0, -1.7, n if L[1] not in ',.' else 1.3)
            elif top_: T(top_, 0, 0.2, 3.3 if len(top_) < 4 else 2.5) if top_ not in '-=*' else T(top_, 0, 0.2, {'-': 0.8, '=': 2.0, '*': 2.6}[top_])
        if top_: put(canvas(w - 5.8, 12.4, up, 22), (cx, cy + 0.9, 100), w - 5.8, gloss=0.5, name='letter')
        def fr(p, front=front):
            if front.startswith('~'): sign(p, {'d': 'c', 'o': 'L', 'S': 'L', 'H': 'n', 'D': 'L', 'C': 'n'}.get(front[1], 'hvan'[ord(front[1]) % 4]), -2.9, 0, 0); sign(p, front[1], 2.9, 0, 0); return
            L = front.split('|')
            for i, t in enumerate(L): k = words(t, 'helvb', INK, 0.95); hh = 3.6 if len(L) == 1 else 2.3; p.sign(k, 0, (len(L) - 1) * 1.5 - i * 3.0, hh * k.shape[1] / k.shape[0])
        if front: put(canvas(11.4, 5.6, fr, 22), (cx, cy - 7.9, base + 1.0 + H * 0.42), 11.4, 'front', lean=12, gloss=0.5, name='front', reach=1.0)
    # The name plate and the lamp.
    for cx, cy, w, h in ((-122.7, 172.9, 113.6, 10.6), (148.5, 172.0, 28.5, 8.8)):
        Part('rimline', lambda x, y, z, cx=cx, cy=cy, w=w, h=h: np.maximum(np.maximum(rounded2(x - cx, y - cy, w + 1.0, h + 1.0, h / 2 + 0.5), -rounded2(x - cx, y - cy, w - 0.8, h - 0.8, h / 2 - 0.4)), np.maximum(z - ytop(y) - 0.1, ytop(y) - 1.2 - z)), (cx - w / 2 - 2, cy - h / 2 - 2, 62), (cx + w / 2 + 2, cy + h / 2 + 2, 67), 'c6_cream', 0.35, 120)
        Part('plate', lambda x, y, z, cx=cx, cy=cy, w=w, h=h: np.maximum(rounded2(x - cx, y - cy, w - 0.6, h - 0.6, h / 2 - 0.3), np.maximum(z - ytop(y) + 0.15, ytop(y) - 1.2 - z)), (cx - w / 2 - 2, cy - h / 2 - 2, 62), (cx + w / 2 + 2, cy + h / 2 + 2, 67), 'c6_plate', 0.45, 60)
    def name(p):
        p.sign(art('s_c64', crop=(0, 0, 0.15, 0.46), colour=INK), -50.4, 0, 7.0); p.sign(art('s_c64', crop=(0.172, 0.04, 1, 0.335), colour=INK), -23.6, 0, 43.5); p.sign(art('s_c64', crop=(0.62, 0.5, 1, 1), colour=INK), 45.5, 0, 12.6)
        for i, c in enumerate(('#c9483a', '#dd8a3c', '#ecd25a', '#6fae72', '#5c9fc4')): y1 = 4.6 - i * 1.84; y0 = y1 - 1.84; s = 0.42; p.poly([(1.2 + y1 * s, y1), (33.5 + y1 * s, y1), (33.5 + y0 * s, y0), (1.2 + y0 * s, y0)], c)
    put(canvas(112, 9.4, name, 24), (-122.7, 172.9, 100), 112, gloss=0.3, name='name'); put(words('POWER', 'helvb', INK, 1.35), (143.0, 172.0, 100), 14.5, gloss=0.3, name='word')
    knob('bezel', (157.9, 172, 64.5), 4.6, 3.4, 'k_black', e=0.8, light=80); knob('led', (157.9, 172, 65.6), 3.1, 3.2, 'c6_led', e=0.4, light=120, dish=-1.3)
    # The right side: two ports, the switch, the power socket.
    block('panel', (195.6, 136, 19.5), (1.2, 112, 23), 'c6_panel', 0.2, light=30)
    for cy in (100.5, 127.0):
        Part('nine', lambda x, y, z, cy=cy: np.maximum(np.maximum(sg.dee(-(y - cy), z - 18.2, 19.6, 11.0, 2.4), np.abs(x - 198) - 2.6), -np.maximum(sg.dee(-(y - cy), z - 18.2, 17.0, 8.4, 1.8), 197.2 - x)), (194, cy - 12, 11), (202, cy + 12, 26), 'k_black', 0.25, 140)
        for i in range(9): r, k = divmod(i, 5); knob('pin', (198.6, cy - 5.5 + k * 2.76 + r * 1.38, 19.6 - r * 2.84), 0.55, 4.5, 'k_steel', 0, 0.15, 0.2, 16)
    block('swbed', (196.6, 149.8, 18.4), (1.0, 13.0, 9.0), 'c6_deep', 0.2, light=12); Part('switch', lambda x, y, z: both(box(x, y, z, (198.4, 149.8, 18.4), (4.4, 11.6, 7.6), 0.5), x - 199.2 - 0.14 * np.abs(y - 149.8), 0.3), (195, 142, 13), (203, 157, 24), 'k_black', 0.3, 80)
    knob('pwr', (197.2, 172.5, 19.0), 8.6, 3.4, 'k_black', 0, 0.5, light=110); knob('pwrin', (198.2, 172.5, 19.0), 6.9, 2.0, 'c6_panel', 0, 0.3, light=80)
    for i in range(7): a = math.radians(-60 + 50 * i); knob('hole', (199.2, 172.5 + math.cos(a) * 4.4, 19.0 - math.sin(a) * 4.4), 0.8, 0.3, 'k_deep', 0, 0.05, 0.2, 12)
    for t, y, w in (('CONTROL PORT 2', 100.5, 17), ('CONTROL PORT 1', 127.0, 17), ('ON   OFF', 149.8, 10), ('POWER', 172.5, 8)): put(words(t, 'helv', '#c9ccca'), (260, y, 28.4), w, 'right', gloss=0.5, name='word')
    # The back: the cartridge slot, channel switch, RF, video and serial, cassette and user port.
    Part('bed', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 15) - 62, np.abs(y - D + 7.4) - 0.6), np.abs(z - 17.5) - 9.5), (-48, 191, 7), (78, 195, 28), 'c6_deep', 0.8, 30)
    for cx, w in ((121.3, 75.6), (-75.4, 53.0), (-149.2, 75.6)): block('dark', (cx, D - 26.4, 12), (w, 1.0, 19), 'c6_deep', 0.2, light=12)
    Part('cart', lambda x, y, z: np.maximum(box(x, y, z, (121.3, D - 15, 12.5), (70, 20, 12), 1.0), -np.maximum(np.maximum(np.abs(x - 121.3) - 30, np.abs(z - 12.5) - 2.2), D - 16 - y)), (84, D - 27, 5), (159, D - 3, 20), 'k_black', 0.5, 160)
    for i in range(22): block('contact', (121.3 - 26.67 + 2.54 * i, D - 7.2, 15.6), (0.9, 3.0, 1.1), 'k_steel', 0.1, 0.25, 12)
    for cx, n in ((-75.4, 6), (-149.2, 12)):
        w = n * 3.96 + 2; block('board', (cx, D - 14, 11.5), (w, 22, 1.6), 'sg_board' if 'sg_board' in MATS else 'c6_line', 0.2, light=40)
        for i in range(n): block('finger', (cx - (n - 1) * 1.98 + 3.96 * i, D - 8, 12.45), (2.6, 9, 0.3), 'c6_plate', 0.1, 0.25, 12)
    block('chan', (61, D - 5, 17.7), (8.6, 4, 8.6), 'k_black', 0.4); block('chan2', (59.6, D - 2.6, 17.7), (2.4, 2.4, 3.4), 'k_steel', 0.3)
    knob('rf', (36, D - 4.4, 18.2), 4.6, 5.6, 'k_steel', 1, 0.4, light=90); knob('rf2', (36, D - 1.8, 18.2), 3.3, 1.0, 'k_white', 1, 0.1, light=60); knob('rf3', (36, D - 1.2, 18.2), 1.5, 0.4, 'k_deep', 1, 0.1, light=30)
    for cx, n in ((0.3, 8), (-30.0, 6)):
        knob('din', (cx, D - 4.4, 17.2), 8.2, 5.0, 'k_black', 1, 0.5, light=120); knob('din1', (cx, D - 2.1, 17.2), 6.9, 1.2, 'c6_panel', 1, 0.2, light=80)
        for i in range(n): a = math.radians(-35 + 250 * i / (n - 1)); knob('hole', (cx + math.cos(a) * 4.5, D - 1.45, 17.2 + math.sin(a) * 4.5), 0.8, 0.3, 'k_deep', 1, 0.05, 0.2, 12)
    for sx in (-1, 1):
        for y in (22, 182): knob('foot', (sx * 176, y, -0.6), 7, 2.4, 'k_rubber', e=0.4, light=60)


def pad(at=None):
    """Competition Pro 5000: a moulded box, the square plate with its drum, the ball, two arcade buttons behind."""
    W, DD, Y = 94.0, 114.2, 44.5
    def base(x, y, z):
        k = np.clip(z / 26.0, 0, 1); e = 3.4 * np.power(k, 1.5); d = both(rounded2(x, y - DD / 2, W - 2 * e, DD - 2 * e, 11 - 3 * k), z - 27.0, 5.0); d = np.maximum(d, -z)
        d = union(d, both(rounded2(x, y - Y, 74, 74, 5), np.maximum(z - 29.8, 10 - z), 0.8), 0.5)
        for s in (-1, 1): d = union(d, both(length(x - s * 30.6, y - 100.8) - 17.2, np.maximum(z - 27.6, 10 - z), 0.6), 2.0)
        return cut(d, np.maximum(np.abs(z - 4.2) - 0.4, -(rounded2(x, y - DD / 2, W, DD, 11) + 1.1)), 0.15)
    Part('base', base, (-50, -3, -1), (50, 121, 32), 'cp_base', 0.55, 1500, at)
    Part('plate', lambda x, y, z: both(rounded2(x, y - Y, 69.0, 69.0, 3.5), np.maximum(z - 32.6, 28.8 - z), 1.3), (-37, 7, 27), (37, 82, 35), 'cp_gloss', 0.5, 260, at)
    def drum(x, y, z): r = length(x, y - Y); d = both(r - 24.2 + 0.05 * (z - 32), np.maximum(z - 57.8, 31 - z), 3.0); d = union(d, np.maximum(r - 26.4, np.abs(z - 33) - 1.0), 2.6); d = np.minimum(d, both(r - 13.4, np.maximum(z - 61.8, 50 - z), 1.2)); return np.minimum(d, both(r - 10.2, np.maximum(z - 65.0, 50 - z), 1.4))
    Part('drum', drum, (-29, Y - 29, 29), (29, Y + 29, 68), 'cp_gloss', 0.5, 900, at)
    def stick(x, y, z):
        r = length(x, y - Y); stem = np.maximum(r - 6.7 - 0.9 * np.clip((z - 64) / 38, 0, 1) - 1.4 * np.square(np.clip((z - 96) / 9, 0, 1)), np.maximum(z - 112, 60 - z)); return union(stem, length(x, y - Y, z - 121.0) - 17.5, 1.5)
    Part('stick', stick, (-20, Y - 20, 58), (20, Y + 20, 141), 'cp_red', 0.5, 1100, at)
    for s in (-1, 1):
        cx = s * 30.6; Part('ring', lambda x, y, z, cx=cx: cut(both(length(x - cx, y - 100.8) - 16.0, np.maximum(z - 30.2, 26 - z), 1.5), np.maximum(length(x - cx, y - 100.8) - 12.1, 28 - z), 0.5), (cx - 18, 83, 25), (cx + 18, 119, 32), 'cp_red', 0.4, 280, at)
        knob('button', (cx, 100.8, 30.2), 11.6, 8.0, 'cp_red', e=1.0, light=300, at=at, dish=0.9)
    put(words('COMPETITION PRO', 'helvi', '#1b1b1c', 1.15), (0, -6, 17.0), 62, 'front', how='raised', deep=0.5, lean=12, name='name', frame=at, gloss=0.6); put(words('JOYSTICK', 'helvi', '#1b1b1c', 1.15), (0, -6, 9.4), 36, 'front', how='raised', deep=0.5, lean=6, name='name', frame=at, gloss=0.6)
    Part('boot', lambda x, y, z: cut(both(length(x, z - 9) - 3.8 + 0.05 * np.maximum(y - 114, 0), np.abs(y - 118) - 8, 0.5), fine(np.maximum(vents(x, y, z, 118, 2.7, 1.0, 1), 2.9 - length(x, z - 9))), 0.15), (-5, 108, 4), (5, 127, 14), 'c6_wire', 0.35, 240, at)


def plug():
    def grip(x, y, z): w = np.interp(np.asarray(y, F).ravel(), [-34, -26, -18, 2], [5.5, 10.0, 15.4, 15.4]).reshape(np.shape(y)).astype(F); d = both(both(np.abs(x) - w, np.abs(z) - 7.0, 2.2), np.abs(y + 16) - 17, 1.0); return cut(d, fine(np.maximum(np.maximum(vents(x, y, z, 0, 3.2, 1.3), np.abs(x) - 11.5), np.maximum(np.abs(y + 8) - 6.5, 6.4 - np.abs(z)))), 0.1)
    Part('grip', grip, (-17, -35, -9), (17, 3, 9), 'c6_wire', 0.45, 420); Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.0 + 0.06 * np.maximum(-y - 34, 0), np.abs(y + 39) - 8), fine(np.maximum(vents(x, y, z, -39, 2.7, 1.0, 1), 2.9 - length(x, z))), 0.15), (-6, -48, -6), (6, -30, 6), 'c6_wire', 0.35, 220)
