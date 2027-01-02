"""
Retroid Pocket Classic (2025), six button version in warm grey. 138 x 90 x 26 mm (maker's figure). Front measured on Time Extension's straight picture (9.67 px per mm; its 3.92 inch screen comes out at 75.5 x 65.5),
side, top, foot and back on the same review's other pictures (photos looked at only). Approximate: back places +-1.5 mm, the curve under the finger keys. RETROID / pocket redrawn from the back's picture.
"""
from kit import *

SETS = {'rpc4': dict(console=('rpc_four', 0, 0, 0), hand=(138, 18), stand='rpc_stand', pad=None, cam=(-20, 20, 1.0)), 'rpc': dict(console=('rpc_hand', 0, 0, 0), hand=(138, 18), stand='rpc_stand', pad=None, cam=(-20, 20, 1.0))}
mat('rc_case', '#bfb4ab', 0.5, 0.035); mat('rc_frame', '#8b929c', 0.1, 0, 0.9); mat('rc_screen', '#07080b', 0.04, 0, 1.0); mat('rc_cross', '#35373a', 0.5, 0.03); mat('rc_grey', '#83878c', 0.45, 0.02); mat('rc_green', '#107a4e', 0.35, 0.01, 0.3); mat('rc_yellow', '#f0b809', 0.35, 0.01, 0.3)
mat('rc_blue', '#2f49b8', 0.35, 0.01, 0.3); mat('rc_red', '#a3143f', 0.35, 0.01, 0.3); mat('rc_light', '#d5cbc2', 0.45, 0.02); mat('rc_pill', '#d5cbc2', 0.45, 0.02); mat('rc_dark', '#121212', 0.7)
KEY = '#26272a'; PAIR = dict(rc_cross=KEY, rc_grey=KEY, rc_green=KEY, rc_yellow=KEY, rc_blue=KEY, rc_red=KEY, rc_pill=KEY, rc_frame='#08090b', arrows='#0e0f10', A='#0e0f10', B='#0e0f10', XY='#0e0f10')
def plain(case, line, **k): return {**PAIR, 'rc_case': case, 'rc_light': case, 'lines': line, 'dots': line, **k}


LOOKS = {
    'sg': dict(rc_case='#2a2b2d', rc_light='#2a2b2d', rc_frame='#101113', rc_cross='#242527', rc_green='#3b3d41', rc_yellow='#3b3d41', rc_blue='#3b3d41', rc_grey='#a9abaf', rc_pill='#232426', rc_red='#2f63d8', lines='#1a1b1c', dots='#333437', arrows='#3f4145', A='#1b1c1e', B='#1b1c1e', C='#1b1c1e', XY='#55585c'),
    'retro': plain('#e0dad6', '#bdb5b0', rc_frame='#8b929c', rc_cross='#45484e', rc_green='#b81c5c', rc_yellow='#b81c5c', rc_blue='#b81c5c', rc_grey='#b81c5c', rc_pill='#45484e', rc_red='#45484e', A='#7d0f3b', B='#7d0f3b', XY='#7d0f3b'),
    'berry': plain('#c4204f', '#97163b'), 'teal': plain('#1fb5ab', '#15867f'), 'kiwi': plain('#9ccb45', '#739a2e'),
    'yellow': plain('#eb9f26', '#b67615') | dict(rc_case=('two', '#eb9f26', '#2b459c', -7.1), rc_cross='#2b459c', rc_green='#e0343f', rc_yellow='#1a9f8b', rc_grey='#eb9f26', lines='#1e3274', dots='#c98618', arrows='#1a2d68', A='#96202a', B='#0f6a5c', XY='#b67615'),
    'purple': plain(('clear', '#b98af0', '#5b3c7c'), '#8c66b8') | dict(dots='#a98ad0', rc_light='#8f6fc0')}
I = wear(LOOKS); FOUR = ((25.0, -23.4, 'X', 'rc_grey'), (16.5, -31.8, 'Y', 'rc_grey'), (33.5, -31.9, 'A', 'rc_green'), (24.9, -40.2, 'B', 'rc_yellow'))
CROSS = (-28.4, -32.1); BIG = ((12.2, -39.1, 'A', 'rc_green'), (23.0, -33.9, 'B', 'rc_yellow'), (34.5, -30.6, 'C', 'rc_blue')); SMALL = ((8.4, -27.7, 'X'), (18.2, -23.3, 'Y'), (28.9, -20.5, 'Z')); PILLS = ((-4.7, -41.6, 'rc_pill'), (-4.7, -48.7, 'rc_red'))


def outline(x, y): return np.where(y > 0, rounded2(x, y, 90, 138, 1.8), rounded2(x, y, 90, 138, 6.5))


def deep(y):
    """How far the back stands from the front: thin under the screen, a hollow for the fingers, the full hand below."""
    k = np.clip((4.5 - y) / 16.0, 0, 1); return 14.0 + 8.9 * (k * k * (3 - 2 * k)) ** 0.85


def four(at=None): hand(at, True)


def hand(at=None, four=False):
    def body(x, y, z):
        d = outline(x, y); b = -deep(y); low = np.clip(-y / 20, 0, 1); q = np.maximum(d + 9, 0); b = b + (9 - np.sqrt(np.maximum(81 - np.minimum(q, 9) ** 2, 0))) * (0.1 + 0.55 * low) + 0.035 * np.maximum(-52 - y, 0) ** 2 * 0.6
        s = both(np.maximum(d, z), (b - z) * 0.8, 0.8); s = np.maximum(s, z + 0.4 * np.maximum(d + 0.9, 0) ** 2)
        s = cut(s, np.maximum(rounded2(x + 0.2, y - 29.3, 88.0, 77.4, 1.1), -0.9 - z), 0.12)
        seam = np.minimum(np.abs(y + 11.4), np.abs(y + 52.8)); seam = np.minimum(seam, np.maximum(np.abs(x + 11.5), y + 11.4)); s = cut(s, np.maximum(seam - 0.17, -0.45 - z), 0.06)
        s = cut(s, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 21.4, 9.0, 1.4), rounded2(x - CROSS[0], y - CROSS[1], 9.0, 21.4, 1.4)), -3.5 - z), 0.35)
        for cx, cy, r in ([(a[0], a[1], 4.5) for a in FOUR] if four else [(a[0], a[1], 4.85) for a in BIG] + [(a[0], a[1], 3.8) for a in SMALL]) + [(-6.6, -16.0, 2.75)]: s = cut(s, np.maximum(length(x - cx, y - cy) - r, -3 - z), 0.2)
        for cx, cy, _ in PILLS: s = cut(s, np.maximum(rounded2(x - cx, y - cy, 8.2, 3.1, 1.5), -3 - z), 0.2)
        i = np.clip(np.round((x + 8.8) / 2.06), 5, 21); j = np.clip(np.round((-55.4 - y) / 2.27), 0, 3); s = cut(s, fine(np.maximum(length(x + 8.8 - i * 2.06, y + 55.4 + j * 2.27) - 0.42, -2 - z)), 0.06)
        # The line round its edge steps down for the keys on the left and for the sockets on top.
        e = -(d + 0.45); left = np.maximum(np.where(x < 0, 0, 1) * 9.0, np.abs(y - 42.3) - 15.6); drop = np.clip((15.6 - np.abs(y - 42.3)) / 1.6, 0, 1) * (x < -40) + np.clip((30.0 - np.abs(x)) / 1.6, 0, 1) * (y > 66)
        s = cut(s, fine(np.maximum(np.abs(z + 6.9 + 4.3 * drop) - 0.17 - 0.9 * ((drop > 0) & (drop < 1)), e)), 0.06)
        s = cut(s, np.maximum(rounded2(y - 45.8, z + 6.9, 17.9, 4.2, 2.05), x + 44.2), 0.12); s = cut(s, np.maximum(length(y - 31.5, z + 6.9) - 2.3, x + 44.2), 0.12)
        for m in (np.maximum(rounded2(x - 17, z + 8.2, 22, 4.6, 2.2), 68.5 - y), np.maximum(length(x - 0.3, z + 7.6) - 2.0, 60 - y), np.maximum(rounded2(x + 15.0, z + 7.6, 8.8, 3.1, 1.5), 62 - y), np.maximum(rounded2(x - 16, z + 4.6, 9.6, 0.9, 0.4), 62 - y)): s = cut(s, m, 0.12)
        # Behind: the row of air slots, the louder grille between the finger keys, their bed, six screws, the lined panel.
        k = np.mod(x + 3.95 / 2, 3.95) - 3.95 / 2; s = cut(s, np.maximum(rounded2(x, y - 59.8, 46.6, 8.2, 1.2), z + 13.4), 0.2); s = cut(s, np.maximum(np.maximum(np.abs(np.mod(x, 3.95) - 1.975) - 1.3, np.abs(x) - 23.0), np.maximum(np.abs(y - 59.8) - 3.6, z + 9.5)), 0.2)
        for cx, cy in ((40.6, 64.4), (41, -4.6), (39.6, -63.5)): s = cut(s, np.maximum(length(np.abs(x) - cx, y - cy) - 1.75, z + 12.0), 0.15)
        s = cut(s, np.maximum(np.maximum(12.8 - np.abs(x), np.abs(y - 9.4) - 8.3), z + 12.6), 0.25); s = cut(s, np.maximum(np.maximum(np.abs(x) - 46, np.abs(y - 1.7) - 0.9), z + deep(y) - 1.6), 0.5)
        return s
    Part('body', body, (-47, -71, -26), (47, 71, 2), 'rc_case', 0.48, 5200, at)
    back = lambda f, w, h, c: drawn(f, w, h, c); B0 = I('lines', '#9c9188')
    put(back(lambda X, Y: np.minimum(np.abs(rounded2(X, Y, 68, 54.6, 3.0)) - 0.2, np.maximum(rounded2(X, np.mod(Y + 1.45, 2.9) - 1.45, 61, 0.75, 0.36), np.maximum(Y - 7.5, -25.5 - Y))), 69, 56, B0), (0, -34.7, -60), 69, 'down', how='sunk', deep=0.4, gloss=0.5, name='lines', frame=at)
    put(back(lambda X, Y: np.maximum(rounded2(np.mod(X + np.mod(np.round(Y / 2.15), 2) * 4.3 + 4.3, 8.6) - 4.3, np.mod(Y + 1.075, 2.15) - 1.075, 7.2, 0.95, 0.45), np.maximum(np.abs(Y) - 6, np.abs(X) - 11.6)), 24, 13, '#151312'), (0, 9.6, -60), 24, 'down', how='sunk', deep=0.7, gloss=0.3, name='grille', frame=at)
    def retroid():
        # Bold, leaning, the small E and the T sharing one bar; "pocket" in a raised frame beside it.
        def paint(p):
            K = B0; w = 1.05; sl = 0.14; L = lambda pts, t=w: p.line([(x + y * sl, y) for x, y in pts], K, t)
            def R(x): L([(x, -2.4), (x, 2.4)]); t = np.radians(np.arange(-90, 91, 15)); L([(x, 2.3)] + [(x + 1.0 + 1.25 * math.cos(a), 1.05 + 1.25 * math.sin(a)) for a in t[::-1]] + [(x, -0.2)]); L([(x + 1.0, -0.2), (x + 2.3, -2.4)])
            R(-11.6); L([(-8.0, -2.4), (-8.0, 1.0)]); 
            for y in (1.0, -0.7, -2.4): L([(-8.0, y), (-6.4, y)], 0.8)
            L([(-8.3, 2.35), (-3.6, 2.35)]); L([(-4.9, 2.3), (-4.9, -2.4)]); R(-2.6); t = np.radians(np.arange(0, 361, 12)); L([(2.9 + 1.95 * math.cos(a), 1.95 * math.sin(a)) for a in t], 1.15); L([(6.0, -2.4), (6.0, 2.4)]); t = np.radians(np.arange(-90, 91, 12)); L([(7.9, 2.0)] + [(8.3 + 1.9 * math.cos(a), 2.0 * math.sin(a)) for a in t[::-1]] + [(7.9, -2.0), (7.9, 2.0)], 1.1)
            p.box(15.9, 1.4, 8.8, 2.7, None, K, 0.35, 0.3); s = words('pocket', 'jost', K); p.sign(s, 15.9, 1.35, 7.8)
        return canvas(42, 7, paint, 26)
    put(retroid(), (12.6, -15.6, -60), 42, 'down', how='sunk', deep=0.3, gloss=0.5, name='maker', frame=at)
    Part('frame', lambda x, y, z: rim(rounded2(x + 0.2, y - 29.3, 87.5, 76.9, 0.9), np.maximum(z + 0.25, -1.3 - z), 0.25), (-46, -11, -2), (46, 70, 1), 'rc_frame', 0.4, 60, at); Part('screen', lambda x, y, z: np.maximum(rounded2(x + 0.4, y - 29.2, 75.5, 65.5, 1.0), np.abs(z + 0.7) - 0.47), (-40, -6, -2), (40, 64, 1), 'rc_screen', 0.3, 40, at)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; q = np.maximum(np.abs(X), np.abs(Y)); a = np.maximum(np.minimum(rounded2(X, Y, 21.6, 8.2, 1.2), rounded2(X, Y, 8.2, 21.6, 1.2)), length(X, Y) - 10.45); a = rim(a, np.maximum(z - 1.3 - 0.10 * np.maximum(q - 3, 0), -3.5 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707; return cut(a, np.maximum(g - 0.3, np.maximum(q - 4.9, 0.9 - z)), 0.2)
    Part('cross', cross, (CROSS[0] - 12, CROSS[1] - 12, -4), (CROSS[0] + 12, CROSS[1] + 12, 3), 'rc_cross', 0.25, 520, at)
    arrow = drawn(lambda X, Y: np.minimum(np.abs(np.maximum(-Y - 0.1, np.abs(X) * 0.8 + Y * 0.6 - 0.85)) - 0.12, np.maximum(np.abs(Y + 0.75) - 0.13, np.abs(X) - 0.9)), 3.4, 3.4, I('arrows', '#1e1f21'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(arrow, (CROSS[0] + dx * 7.0, CROSS[1] + dy * 7.0, 8), 3.4, turn=i * 90, how='sunk', deep=0.15, gloss=0.5, name='mark', frame=at)
    def key(cx, cy, r, tall, m, dish, t, w, ink):
        Part('button', lambda x, y, z: both(rod(x, y, z, (cx, cy, tall - 2.5), r, 5.0, 2, 0.6), dish - length(length(x - cx, y - cy), z - tall - dish + 0.35), 0.4), (cx - r - 1, cy - r - 1, -4), (cx + r + 1, cy + r + 1, tall + 1), m, 0.25, 240, at)
        if t: s = words(t, 'jost', ink); put(s, (cx, cy, 9), w * s.shape[1] / s.shape[0], how='sunk', deep=0.14, gloss=0.5, name='letter', frame=at)
    for cx, cy, t, m in FOUR if four else (): key(cx, cy, 4.2, 2.9, m, 24.0, t, 3.3, I(t if t in 'AB' else 'XY', '#222222'))
    for cx, cy, t, m in () if four else BIG: key(cx, cy, 4.6, 2.9, m, 18.0, t, 3.6, I(t, {'A': '#0a5535', 'B': '#b98904', 'C': '#1e3284'}[t]))
    for cx, cy, t in () if four else SMALL: key(cx, cy, 3.55, 2.1, 'rc_grey', 200.0, t, 2.9, I('XY', '#53565a'))
    key(-6.6, -16.0, 2.5, 1.5, 'rc_light', 200.0, None, 0, None)
    for cx, cy, m in PILLS: Part('pill', lambda x, y, z, cx=cx, cy=cy: rim(rounded2(x - cx, y - cy, 7.8, 2.7, 1.32), np.maximum(z - 1.5, -3.4 - z), 0.5), (cx - 5, cy - 2.5, -4.5), (cx + 5, cy + 2.5, 2.5), m, 0.22, 140, at)
    # The dots round the speaker's holes stand up instead.
    def dots(X, Y): i = np.clip(np.round((X + 25.75) / 2.06), 0, 25); j = np.clip(np.round((5.675 - Y) / 2.27), 0, 5); d = length(X + 25.75 - i * 2.06, Y - 5.675 + j * 2.27) - 0.42; return np.where(((i >= 5) & (i <= 21) & (j <= 3)) | ((i > 24) & (j > 3)), 9.0, d)
    put(drawn(dots, 53, 13, I('dots', '#c3b7ad')), (16.95, -61.075, 9), 53, how='raised', deep=0.35, gloss=0.5, name='dots', frame=at)
    for cy, w in ((50.2, 8.4), (41.4, 8.4)): Part('volume', lambda x, y, z, cy=cy, w=w: np.maximum(np.maximum(rounded2(y - 45.8, z + 6.9, 17.3, 3.7, 1.8), np.abs(y - cy) - 4.3), np.maximum(-45.45 - x, x + 43.6)), (-46.5, cy - 5.5, -9.5), (-43, cy + 5.5, -4.5), 'rc_case', 0.25, 110, at)
    knob('power', (-44.4, 31.5, -6.9), 2.0, 2.0, 'rc_case', 0, 0.3, light=90, at=at)
    for cy, f in ((52, lambda X, Y: np.minimum(np.maximum(np.abs(X) - 0.15, np.abs(Y) - 0.9), np.maximum(np.abs(Y) - 0.15, np.abs(X) - 0.9))), (39.6, lambda X, Y: np.maximum(np.abs(X) - 0.15, np.abs(Y) - 0.9)), (31.5, lambda X, Y: np.minimum(np.maximum(np.abs(length(X, Y) - 0.95) - 0.13, np.abs(Y) * 0.6 - X), np.maximum(np.abs(Y) - 0.13, np.abs(X - 0.75) - 0.5)))): put(drawn(f, 2.6, 2.6, B0), (-60, cy, -6.9), 2.6, 'left', gloss=0.5, name='mark', frame=at)
    Part('cover', lambda x, y, z: rim(rounded2(x - 17, z + 8.2, 21.4, 4.0, 1.9), np.abs(y - 67.9) - 0.9, 0.2), (4, 66, -12), (30, 70, -5), 'rc_case', 0.3, 80, at); k = words('TF CARD', 'jost', B0); put(k, (17, 90, -8.2), 11.5, 'back', how='sunk', deep=0.15, gloss=0.5, name='word', frame=at)
    knob('jack', (0.3, 60.6, -7.6), 2.2, 1.0, 'rc_dark', 1, light=30, at=at); Part('usbdeep', lambda x, y, z: box(x, y, z, (-15, 62.2, -7.6), (9.6, 1, 4), 0.2), (-21, 61, -10.5), (-9, 63.4, -4.5), 'rc_dark', 0.3, 12, at); Part('tongue', lambda x, y, z: box(x, y, z, (-15, 65, -7.6), (6.6, 4, 0.9), 0.2), (-19, 62, -9), (-11, 68, -6), 'rc_dark', 0.25, 12, at)
    Part('air', lambda x, y, z: box(x, y, z, (0, 59.8, -9.3), (46, 7.4, 0.8), 0.1), (-24, 55, -10.5), (24, 65, -8), 'rc_dark', 0.4, 12, at)
    for s in (-1, 1):
        for a, b, tip, t in ((29.6, 44.7, 21.0, '1'), (13.4, 28.6, 25.2, '2')):
            # A finger key: flat where it leaves the back, curling out to a lip over the groove.
            def key2(x, y, z, s=s, a=a, b=b, tip=tip): u = np.clip((17.3 - y) / 14.6, 0, 1.1); o = -14.0 - (tip - 14.0) * u ** 2.4; e = np.maximum(np.abs(s * x - (a + b) / 2) - (b - a) / 2, np.maximum(y - 17.2, 2.9 - y)); return both(e, np.maximum(o - z, z - np.minimum(o + 2.6, -11.5 - 0 * y) - 0.0), 0.6)
            Part('trigger', key2, (min(s * (a - 1), s * (b + 1)), 1.5, -27), (max(s * (a - 1), s * (b + 1)), 18.5, -10), 'rc_case', 0.35, 420, at); k = words(('R' if s > 0 else 'L') + t, 'jost', B0); put(k, (s * (a + b) / 2, 13.6, -60), 4.4, 'down', how='raised', deep=0.2, gloss=0.5, name='word', frame=at)
        for cx, cy in ((40.6, 64.4), (41, -4.6), (39.6, -63.5)): knob('screw', (s * cx, cy, -11.8), 1.5, 1.0, 'rc_dark', e=0.3, light=30, at=at)


def stand(): cradle(90, 138, 18)
