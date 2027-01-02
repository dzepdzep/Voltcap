"""
NEC PC Engine Duo (Japan, 1991), the PC Engine with its CD drive built in, and its pad PI-PD002-style with the violet marks. Console 295 x 188 x 43 mm (the width scaled from the pad's 130 mm lying in the same photo).
Shape: camera solved from NEC-TurboDuo-Console-wController-L (Evan-Amos, public domain; the American machine in the same case); colours, lettering, back: PC Engine Duo (1)-(8) (Sintegrity, CC BY-SA 4.0).
Not seen on any photo, so kept plain: the middle of the back beside the jack, the underside. Pad: the PC Engine pad's mould with its speed slides.
"""
import functools
from kit import *
import pcengine, tg16

SETS = {'pcenginecd': dict(console=('pceduo_console', 0, 0, -12), pad=('pceduo_pad', -62, -74, 10), cam=(6, 38, 1.0), plug='pceduo_plug', port=(-32.5, -0.6, 10.0), out=((2, 40, -8), (0.05, 1, 0)), r=2.5, mt='pce_wire', via=[(-46, -20), (-20, -66), (-34, -72)])}
mat('du_body', '#3b3a3c', 0.46, 0.045); mat('du_deep', '#0b0b0c', 0.85); mat('du_violet', '#9c84c9', 0.32, 0.012, 0.15); mat('du_lilac', '#b996c6', 0.34, 0.012); mat('du_sea', '#6fa5a6', 0.36, 0.01); mat('du_lamp', '#57565a', 0.28, 0.0, 0.3); mat('du_floor', '#5c4a86', 0.5)
VI = '#746cc0'; W2, D = 147.5, 187.7; deck = lambda y: 25.6 + 5.8 * y / D
LY = [54, 58, 64, 72, 84, 98, 113, 140, 170, 196]; LZ = [28.5, 30.8, 33.0, 34.9, 36.5, 37.6, 38.2, 38.5, 38.7, 39.0]
lidz = lambda y: np.interp(y, LY, LZ)
DL, DR = -105.0, -43.0; BX, BY = 104.6, 31.0


def sides(x, y):
    """The plan with its scalloped left and right edges."""
    w = np.sin((y - 1.6) * 2 * math.pi / 7.8); return both(np.abs(x) - (W2 - 1.15) - 1.15 * np.sign(w) * np.abs(w) ** 0.8 * np.clip(np.minimum(y - 1.0, D - 1 - y), 0, 1), np.maximum(-y, y - D), 1.6)
def line(x, t):
    """The printed-looking step across the front strip, with its three teeth over the card's door; [t]: how deep the teeth go."""
    p = [(-87.5, 0), (-85.6, t), (-80.3, -t), (-75, t), (-69.7, -t), (-64.4, t), (-59.1, -t), (-57.2, 0)]; return np.interp(x, [a for a, _ in p], [b for _, b in p])


def console():
    def shell(x, y, z):
        d = both(sides(x, y), np.maximum(z - deck(y), 0.4 - z), 0.9)
        # The step across the strip: sharp above, running out below; it turns the corner at the left and goes down the front to the power slide.
        s = np.minimum(33.0 + line(x, 2.7) - y, x + 122.6); q = np.where((x > -88) & (x < -57), 0.72, 1.0); drop = np.clip(1.05 * np.clip(1 - s / 4.2, 0, 1), 0, 1.05); drop = np.where((x > 89) | (y > 40), 0, drop) * np.clip((s * q + 0.35) / 0.7, 0, 1); d = np.maximum(d, np.where((y < 41) & (x < 90), z - deck(y) + drop, -9))
        d = cut(d, fine(np.maximum(np.maximum(-(x + 122.6), x + 118.6), np.maximum(np.maximum(y - 0.75 * (1 - (x + 122.6) / 4), 15.2 - z), y - 3))), 0.06)
        # The card's door: its two seams, its lower edge on the front with the tab that hangs down in the middle.
        seam = np.minimum(np.abs(x - DL), np.abs(x - DR)) - 0.42; d = cut(d, fine(np.maximum(seam, np.maximum(np.maximum(y - 55, 15.8 - z), np.minimum(deck(y) - 1.1 - z, y - 1.1) * 1.0))), 0.08)
        a = np.abs(x + 74) - 31.4; tab = np.abs(x + 74) - 16.4 - (z - 7) * 0.06; low = np.minimum(np.maximum(np.abs(z - 15.9) - 0.42, np.maximum(a, -tab)), np.maximum(np.maximum(np.abs(tab) - 0.42, 6.6 - z), z - 16.2)); low = np.minimum(low, np.maximum(np.abs(z - 6.9) - 0.42, tab)); d = cut(d, fine(np.maximum(low, y - 1.1)), 0.08)
        # Three troughs along the left, the long grip's line before the lid.
        for cx in (-142.7, -139.0, -135.3): d = cut(d, np.maximum(np.abs(x - cx) - 1.0, np.maximum(57.5 - y, deck(y) - 2.2 - z)), 0.3)
        # The power slide's window in its frame, the pad's socket, the small sign's pill.
        d = cut(d, fine(np.maximum(np.maximum(rounded2(x + 119, z - 9.6, 23.4, 13.2, 0.7), y - 0.45), -9 - y)), 0.15); d = cut(d, np.maximum(rounded2(x + 119, z - 9.6, 20.0, 9.8, 0.5), y - 6), 0.2); d = cut(d, np.maximum(length(x + 32.5, z - 10.0) - 6.1, y - 9), 0.25)
        d = cut(d, fine(np.maximum(rounded2(x + 18.2, z - 10.0, 11.0, 4.4, 2.2), y - 0.45)), 0.12); d = cut(d, fine(np.maximum(np.maximum(np.abs(x - 141.0) - 0.25, y - 0.4), z - 24)), 0.06)
        # The open button's ring and hole, the lock's slot, the lamp's.
        r = length(x - BX, y - BY); d = cut(d, np.maximum(r - 11.5, deck(y) - 0.7 - z), 0.3); d = cut(d, np.maximum(r - 10.1, 15 - z), 0.2); d = cut(d, np.maximum(rounded2(x - 65.3, y - 31, 20.6, 3.4, 1.0), deck(y) - 2.6 - z), 0.15); d = cut(d, np.maximum(rounded2(x - 2.5, y - 30.9, 9.4, 2.4, 1.2), deck(y) - 1.4 - z), 0.1)
        return cut(d, np.maximum(np.maximum(np.maximum(-131.9 + 2.0 * np.clip((y - 55) / 130, 0, 1) - x, x - 131.9), np.maximum(53.9 - y, y - 189)), deck(y) - 1.6 - z), 0.1)   # the bed the lid block sits in
    Part('shell', shell, (-149, -2, -1), (149, 190, 34), 'du_body', 0.62, 11000)
    def block_(x, y, z):
        # The lid block: stands a little behind the sides and its back goes straight down to the table.
        k = np.clip((y - 55) / 130, 0, 1); q = both(both(-131.0 + 2.0 * k - x, x - 131.0, 1.4), both(54.6 - y, y - 195.0, 1.2), 2.2); d = both(q, np.maximum(z - lidz(y), np.where(y > 186.5, 0.6, 24.0) - z), 1.3)
        gap = -15.2 + 1.0 * k; d = cut(d, np.maximum(np.abs(x - gap) - 0.75, lidz(y) - 6.0 - z), 0.4)
        u = np.clip((79.6 - y) / 5.4, -1, 2); g = np.maximum(rounded2(x - 56.4, y - 77.2, 95, 5.2, 2.5), lidz(y) - 1.6 * np.clip(1.15 - u, 0, 1) - z); d = cut(d, g, 0.25)
        # Behind: the seam above the foot strip, the gap under the lid with its hinge, the jack's well and its sign's bed, a tall hole at each end, two slots in the foot.
        f = 195.0 - y; d = cut(d, fine(np.maximum(np.abs(z - 5.0) - 0.4, f - 1.0)), 0.08); d = cut(d, np.maximum(np.maximum(np.abs(z - 36.4) - 0.45, np.maximum(gap - x, 5.5 - np.abs(x - 113.5))), f - 3), 0.1)
        d = cut(d, np.maximum(rounded2(x + 78.5, z - 13.4, 11.2, 16.4, 0.3), f - 7), 0.15); d = cut(d, fine(np.maximum(rounded2(x + 78.5, z - 28.6, 28, 13.0, 0.6), f - 0.6)), 0.1)
        for cx in (-111.0, 119.0): d = cut(d, np.maximum(rounded2(x - cx, z - 19.5, 8.6, 16.0, 0.3), f - 9), 0.15)
        for cx in (-61.0, 113.5): d = cut(d, np.maximum(rounded2(x - cx, z - 2.9, 9.0, 2.0, 0.2), f - 2.5), 0.1)
        return d
    Part('lid', block_, (-133, 53, -1), (133, 197, 41), 'du_body', 0.55, 7600)
    block('lidbed', (-1, 120, 24.2), (258, 128, 0.8), 'du_deep', 0.1, light=12)
    for sx in (-1, 1):
        for yy in (16, 172): knob('foot', (sx * 122, yy, 0.8), 6, 1.4, 'du_deep', e=0.3, light=40)
    # The slide, the socket, the lamp, the lock, the round button.
    block('well', (-119, 6.3, 9.6), (21, 1, 10.6), 'du_deep', 0.1, light=12); block('holeL', (-111, 185.8, 19.5), (9, 1, 17), 'du_deep', 0.1, light=12); block('holeR', (119, 185.8, 19.5), (9, 1, 17), 'du_deep', 0.1, light=12)
    Part('power', lambda x, y, z: cut(both(both(np.abs(x + 124.0) - 4.9, length(y - 5.4, (z - 9.6) * 0.98) - 5.3, 0.5), y - 6, 0.2), np.maximum(length((x + 124.6) * 1.9, z - 9.6) - 3.0, y - 1.2), 0.15), (-130, -1, 4), (-118, 7, 16), 'du_sea', 0.28, 260)
    knob('port', (-32.5, 8.6, 10), 6.0, 1, 'du_deep', 1, 0.1, light=60); Part('port2', lambda x, y, z: np.maximum(np.maximum(length(x + 32.5, z - 10) - 4.7, 4.1 - length(x + 32.5, z - 10)), np.abs(y - 5) - 3), (-38, 1, 4), (-27, 9, 16), 'k_steel', 0.25, 90)
    Part('port3', lambda x, y, z: cut(both(length(x + 32.5, z - 10) - 4.0, np.abs(y - 5.4) - 1.6, 0.2), fine(np.maximum(functools.reduce(np.minimum, [length(x + 32.5 - a, z - 10 - b) - 0.55 for a, b in ((-2.3, 0), (0, 0.2), (2.3, 0), (-1.5, 2.1), (1.5, 2.1), (-1.5, -1.9), (1.5, -1.9), (0, -2.7))]), y - 5.6)), 0.05), (-37, 3, 5), (-28, 8, 15), 'pce_black', 0.2, 90)
    block('lamp', (2.5, 30.9, 25.9), (9.0, 2.0, 1.4), 'du_lamp', 0.6, light=60); block('slot', (65.3, 31, 24.2), (20.6, 3.4, 0.8), 'du_floor', 0.1, light=12); Part('lock', lambda x, y, z: both(both(np.abs(x - 69.3) - 5.9, np.abs(y - 31) - 1.55, 0.5), np.maximum(z - 27.9 + 0.35 * np.abs(y - 31), 23 - z), 0.5), (62, 28, 23), (77, 34, 29), 'du_lilac', 0.28, 160)
    Part('open', lambda x, y, z: both(length(x - BX, y - BY) - 9.6, np.maximum(z - deck(y) + 0.1 + 0.9 * (1 - (length(x - BX, y - BY) / 9.6) ** 2), 15 - z), 0.7), (BX - 11, BY - 11, 14), (BX + 11, BY + 11, 28), 'du_violet', 0.4, 420); knob('pit', (BX, BY, 15.6), 10.3, 1, 'du_deep', light=40)
    block('jackbed', (-78.5, 189, 12.6), (11, 4, 14.8), 'pce_black', 0.3); Part('jack', lambda x, y, z: np.maximum(np.maximum(length(x + 78.5, z - 13.4) - 4.6, 3.0 - length(x + 78.5, z - 13.4)), np.abs(y - 191.4) - 1.4), (-84, 189, 8), (-73, 194, 19), 'pce_black', 0.3, 120); knob('jackin', (-78.5, 191.0, 13.4), 3.1, 0.3, 'du_deep', 1, 0.05, light=40); knob('jackpin', (-78.5, 192.2, 13.4), 1.0, 2.2, 'k_steel', 1, 0.2, light=40)
    # Signs: the violet name on the left panel, everything else raised in the case's own colour.
    slope = math.degrees(math.atan(0.6 / 17)); put(canvas(88, 8.4, name, 30), (-77.0, 188.4, 60), 86.0, lean=0, gloss=0.35, name='name')
    B = '#3b3a3c'; r = lambda t, font='helv', wide=1.05: words(t, font, B, wide, 0.06)
    for a, at, w, t in ((art('w_NEC1963', colour=B), (117.2, 188.4, 60), 14.0, 0), (art('w_CompactDisc', colour=B), (97.4, 84.6, 60), 12.0, 0), (r('PUSH CLOSE'), (114.5, 59.5, 60), 17.4, 0), (r('BUSY'), (-7.0, 30.9, 50), 7.4, 0), (r('LOCK'), (47.0, 31.0, 50), 8.2, 0), (drawn(lambda x, y: np.maximum(-1 - x, np.maximum(x * 0.5 + np.abs(y) - 0.9, -(x * 0.5 + np.abs(y) - 0.62))) if 0 else np.abs(np.maximum(-1.1 - x, x * 0.55 + np.abs(y) - 0.75)) - 0.14, 3.2, 3.2, B, 90), (53.2, 31.0, 50), 3.0, 0), (r('OPEN'), (88.0, 30.6, 50), 8.0, 0), (r('POWER'), (-112.6, 30.6, 50), 11.8, 0), (r('OFF'), (-126.4, 4.4, 50), 5.4, 0), (r('ON'), (-114.0, 4.4, 50), 4.2, 0)):
        put(a, at, w, turn=t, how='raised', deep=0.42, name='word')
    put(r('PAD'), (-18.2, -9, 10.0), 7.0, face='front', how='raised', deep=0.25, name='word'); put(canvas(13.0, 7.0, he, 40), (132.0, -9, 6.6), 13.0, face='front', how='raised', deep=0.3, name='he')
    put(r('DC IN 10V'), (-78.5, 205, 25.8), 15.0, face='back', how='raised', deep=0.35, name='word'); put(drawn(lambda x, y: np.minimum(np.minimum(np.abs(length(x, y) - 1.1), np.abs(length(np.abs(x) - 4.2, y) - 1.1)) - 0.16, np.maximum(np.minimum(np.abs(y) - 0.14, 9), np.abs(np.abs(x) - 2.1) - 1.0)), 11.4, 3, B, 400), (-78.5, 205, 31.4), 11.0, face='back', how='raised', deep=0.35, name='word')


def he(p, c='#3b3a3c'):
    """NEC's HE System mark: an H and an E that share one upright, the word below (drawn after the raised mark on the console's front)."""
    w, h = 11.6, 4.3; X = lambda u: -w / 2 + u * w; Y = lambda v: 2.9 - v * h; b = lambda u0, v0, u1, v1: p.poly([(X(u0), Y(v0)), (X(u1), Y(v0)), (X(u1), Y(v1)), (X(u0), Y(v1))], c)
    b(0, 0, .17, .36); b(0, .64, .17, 1); b(.0, .42, .5, .58); b(.5, 0, 1, .17); b(.5, .0, .66, .94); b(.66, .40, 1, .57); b(.66, .78, 1, .94); p.sign(words('system', 'mich', c, 1.35), 0, -2.5, w)


def name(p):
    """PC Engine DUO PC Engine with SUPER CD-ROM2, letters after the photo: the wide thin-and-thick DUO is drawn, the rest is a heavy grotesque."""
    K = 88 / 1900; X = lambda u: -44 + u * K; Y = lambda v: (117 - v) * K
    def ring(cx, cy, a, b, ta, tb):
        o = [(X(cx + a * math.cos(t)), Y(cy - b * math.sin(t))) for t in np.linspace(0, 2 * math.pi, 73)]; i = [(X(cx + (a - ta) * math.cos(t)), Y(cy - (b - tb) * math.sin(t))) for t in np.linspace(2 * math.pi, 0, 73)]; p.poly(o + i, VI)
    ring(845, 117, 96, 53, 24, 8)
    h = np.linspace(math.pi / 2, -math.pi / 2, 37); o = [(X(462 + 102 * max(0, math.cos(t)) ** 0.9), Y(117 - 52 * math.sin(t))) for t in h]; i = [(X(455 + 84 * max(0, math.cos(t)) ** 0.9), Y(117 - 44 * math.sin(t))) for t in h[::-1]]
    p.poly([(X(391), Y(65))] + o + [(X(405), Y(169)), (X(405), Y(161))] + i + [(X(391), Y(73))], VI); p.poly([(X(391), Y(65)), (X(412), Y(65)), (X(425), Y(169)), (X(404), Y(169))], VI)
    c = np.linspace(0, math.pi / 2, 25); o = [(X(590 + 66 * (1 - math.cos(t)) if 0 else 666 - 78 * math.cos(t) ** 1.0), Y(112 + 57 * math.sin(t))) for t in c]; i = [(X(674 - 66 * math.cos(t)), Y(108 + 50 * math.sin(t))) for t in c[::-1]]
    p.poly([(X(574), Y(68)), (X(588), Y(112))] + o + [(X(724), Y(167)), (X(722), Y(157))] + i + [(X(606), Y(104)), (X(594), Y(68))], VI); p.poly([(X(711), Y(68)), (X(733), Y(68)), (X(740), Y(167)), (X(718), Y(167))], VI)
    s = lambda t, u0, u1, base, hgt: word(p, t, X(u0), X(u1), Y(base), hgt * K)
    s('PC Engine', 37, 377, 133, 44); s('PC Engine with SUPER CD·ROM', 972, 1828, 138, 32); s('2', 1833, 1857, 121, 24)


def word(p, t, x0, x1, base, cap):
    """Words in the heavy grotesque from x0 to x1, standing on [base] with capitals [cap] high."""
    a = words(t, 'helvb', VI, 1.0, 0.03); H = words('H', 'helvb', VI); h, w = a.shape[:2]; below = 0.21 if 'g' in t else 0.0; tall = cap * (1 + below); k = (x1 - x0) / (w / h * tall); a = words(t, 'helvb', VI, max(0.5, k), 0.03); p.sign(a, (x0 + x1) / 2, base + tall / 2 - below * cap, x1 - x0)


def pad(at=None):
    G = '#a9a9ab'; DX, DY = pcengine.DX, pcengine.DY
    def print_(s):
        s(art('w_NEC1963', colour=G), -45.6, 15.2, 11.6); s(words('SELECT', 'helvi', G, 1.1), pcengine.KX[0], -17.9, 12.4); s(words('RUN', 'helvi', G, 1.1), pcengine.KX[1], -17.9, 7.0)
        # The violet arc round the cross: one long bar, then five slices that grow as they come down.
        out = lambda x, y: np.maximum(length((x - 0.9) * 0.985, y) - 21.0, 16.1 - length(x, y))
        bar = drawn(lambda x, y: np.minimum(functools.reduce(np.minimum, [np.maximum(out(x, y), np.maximum(np.maximum(a - y, y - b), -x)) for a, b in ((-11.0, -3.1), (-1.9, 3.1), (4.3, 7.7), (8.8, 11.6), (12.6, 14.4))]), np.maximum(np.maximum(15.5 - y, y - 18.7), np.maximum(both(-7.6 - x, np.abs(y - 17.1) - 1.6, 1.5), length((x - 0.9) * 0.985, y) - 20.4))), 46, 46, VI, 900); s(bar, DX, DY, 46)
        for c, t in ((pcengine.B2, 'II'), (pcengine.B1, 'I')): s(drawn(lambda x, y: rounded2(x, y, 11.9, 6.3, 3.1), 12.4, 7, VI, 260), c[0], c[1] + 10.9, 12.4); s(drawn(lambda x, y, n=len(t): np.minimum(np.minimum(np.abs(np.abs(x) - 0.95 * (n - 1)) - 0.5, 9 + 0 * y) if 0 else np.maximum(np.abs(np.abs(x) - 0.95 * (n - 1)) - 0.5, np.abs(y) - 2.1), np.maximum(np.abs(np.abs(y) - 1.8) - 0.32, np.abs(x) - 1.15 - 0.95 * (n - 1))), 5, 5, '#1c1c20', 300), c[0], c[1] + 10.9, 5)
        dot = lambda f, w, h, col, x, y: s(drawn(f, w, h, col, 200), x, y, w)
        for cx, e in ((30.6, -1), (45.2, 1)):
            for j in (-1, 0, 1): dot(lambda x, y: rounded2(x, y, 3.6, 1.2, 0.5), 4, 1.6, G, cx + e * (4.4 + (0.2 if j == 0 else 0)), 10.6 + j * 3.3)
        for x, y in ((-3.3, 1), (0, 1), (3.3, 1), (-1.65, 0), (1.65, 0), (0, -1)): dot(lambda u, v: length(u, v) - 0.82, 2, 2, VI, 37.9 + x, 10.6 + y * 3.3)
    pcengine.pad(at, turbo=print_)
    for cx, v in ((30.6, -2.0), (45.2, 0.0)): knob('speed', (cx, 10.6 + v, -2.0), 1.9, 3.0, 'tg_key', e=0.6, light=90, at=at)
    put(canvas(13.0, 7.0, lambda p: he(p, '#2a2a2d'), 40), (1.6, 3.4, 12), 11.0, how='raised', deep=0.3, name='hump', frame=at)


def plug():
    """The Duo's square-shouldered plug: arrow in its frame, six ribs, a dot, then the tapered boot."""
    r = lambda x, z: length(x, z); Part('collar', lambda x, y, z: np.maximum(np.maximum(r(x, z) - 4.4, 3.9 - r(x, z)), np.abs(y - 3) - 5), (-5, -3, -5), (5, 9, 5), 'k_steel', 0.3, 80)
    def grip(x, y, z):
        d = both(rounded2(x, z, 14.6, 12.4, 1.8), np.abs(y + 18) - 18, 1.0); e = np.minimum(np.abs(rounded2(x, y + 9, 7.4, 7.4, 0.2)) - 0.22, np.minimum(np.maximum(np.abs(x) - 0.7, np.abs(y + 10) - 1.8), np.maximum(np.abs(x) + (y + 6.0) * 1.1 - 0.0, -8.9 - y)))
        for k in range(6): e = np.minimum(e, np.maximum(np.abs(x) - 3.6, np.abs(y + 16.5 + k * 2.3) - 0.45))
        return cut(cut(d, fine(np.maximum(e, 5.75 - z)), 0.08), np.maximum(length(x + 1.5, y + 32.0) - 0.7, 5.2 - z), 0.05)
    Part('grip', grip, (-9, -38, -8), (9, 2, 8), 'pce_wire', 0.3, 700)
    Part('boot', lambda x, y, z: cut(both(r(x, z) - 5.2 + 0.13 * np.maximum(-y - 36, 0), np.abs(y + 45) - 10, 0.5), fine(np.maximum(np.maximum(vents(x, y, z, -38.6, 3.1, 1.3, 1), 3.1 - r(x, z)), np.minimum(0.9 - np.abs(x), 0.9 - np.abs(z)))), 0.15), (-6, -56, -6), (6, -34, 6), 'pce_wire', 0.3, 380)
