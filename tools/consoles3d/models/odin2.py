"""
AYN Odin 2 (2023), cold grey, standing for Android: a real Android gaming handheld. 225 x 98 x 17 mm (maker, quoted by several reviews).
Front measured on iFixit's straight picture (XLxNTvUDXoyMFJjL, 4.9 px per mm); back straightened from Time Extension's review photo, top and grips judged from Retro Handhelds' review photos (looked at only).
Approximate: how far the grips swell, the sockets in the lower edge; the maker's name on the back is redrawn from the box's photo.
"""
from kit import *

SETS = {'android': dict(console=('odin2_hand', 0, 0, 0), hand=(97, 17), stand='odin2_stand', pad=None, cam=(-20, 20, 1.0))}
mat('od_body', '#c3c1cf', 0.4, 0.03); mat('od_glass', '#07080a', 0.06, 0, 1.0); mat('od_screen', '#0d1118', 0.04, 0, 1.0); mat('od_key', '#55595a', 0.42, 0.02); mat('od_gap', '#121314', 0.7); mat('od_rubber', '#3c3e42', 0.55, 0.03)
mat('od_lilac', '#cbc6f6', 0.16, 0, 0.8); mat('od_violet', '#7a5fdc', 0.16, 0, 0.8); mat('od_light', '#79e9f2', 0.3, 0, 0.3, 0, 0.55); mat('od_black', '#2b2c30', 0.4, 0.02)
DARK = dict(od_key='#1f2022', od_lilac='#232427', od_violet='#232427', od_rubber='#222326', xy='#e9eaeb', ab='#e9eaeb', tri='#3f4145', signs='#55585c')
LOOKS = {
    'black': dict(DARK, od_body='#33363a', od_black='#1f2022', grille='#101113', maker='#4d5156'),
    'white': dict(od_body='#eceaee', od_key='#eceaee', od_lilac='#efedf1', od_violet='#efedf1', od_rubber='#dcdbe0', od_black='#33353a', xy='#8b8c93', ab='#8b8c93', tri='#c9c8cd', signs='#a3a3a9', maker='#cfcdd3'),
    'blue': dict(DARK, od_body=('clear', '#7cb4f2', '#27486f'), od_black='#1f2022', maker='#78a6da'),
    'purple': dict(DARK, od_body=('clear', '#b585ec', '#46295f'), od_black='#1f2022', maker='#a07cc8')}
I = wear(LOOKS)
HALF = [(0, 47.6), (-40, 47.5), (-74, 47.2), (-88, 46.2), (-97.5, 43.2), (-105, 37.2), (-109.3, 28), (-111.6, 14), (-112.5, 0), (-111.8, -14), (-109.6, -28), (-105.5, -39), (-98, -46), (-88, -49), (-74, -49.9), (-40, -50), (0, -50)]


def parallel(x, y, w, h, s): return rounded2(x - s * y * 0.55, y, w, h, 0.9)


def hand(at=None):
    o = Flat(curve(HALF + [(-x, y) for x, y in HALF[-2:0:-1]], 420, smooth=0.3), 0.2, soft=0.3); ST = [(-90.5, 20.3), (90.5, -10.8)]; DP = (-90.5, -10.8); FA = (90.5, 20.3); KEYS = [(-81.6, 37.4, 1), (81.5, 37.4, -1), (-81.6, -29.9, -1), (81.5, -29.9, 1)]
    swell = sheet([(x * s, y, v) for s in (-1, 1) for x, y, v in ((20, 0, 0), (55, 40, 0), (55, -45, 0), (66, 0, 0.6), (88, 5, 4.6), (88, 42, 5.0), (88, -30, 3.0), (100, 0, 4.0), (108, 0, 2.0), (88, -48, 1.5))], 0.02)
    def body(x, y, z):
        d = o(x, y); a = np.maximum(d + 6.0, 0); f = -(6 - np.sqrt(np.maximum(36 - np.minimum(a, 6) ** 2, 0))) * 0.62; b = -16.6 - np.clip(swell(x, y), 0, 6); q = np.maximum(d + 9.0, 0); b = b + (9 - np.sqrt(np.maximum(81 - np.minimum(q, 9) ** 2, 0))) * 0.85
        s = np.maximum(np.maximum(d, (z - f) * 0.95), (b - z) * 0.95)
        s = cut(s, np.maximum(rounded2(x, y + 0.8, 145.2, 81.8, 1.1), -1.4 - z), 0.15)
        for cx, cy in ST: r = length(x - cx, y - cy); s = cut(s, np.maximum(r - 11.6 - 1.2 * np.clip(z + 2.5, 0, 3), -4.0 - z + 0.0 * r), 1.0)
        s = cut(s, np.maximum(np.minimum(rounded2(x - DP[0], y - DP[1], 22.0, 8.6, 1.4), rounded2(x - DP[0], y - DP[1], 8.6, 22.0, 1.4)), -3 - z), 0.3)
        for dx, dy in ((0, 9), (9, 0), (0, -9), (-9, 0)): s = cut(s, np.maximum(length(x - FA[0] - dx, y - FA[1] - dy) - 4.45, -3 - z), 0.3)
        for cx, cy, k in KEYS: s = cut(s, np.maximum(parallel(x - cx, y - cy, 10.6, 4.1, k), -3 - z), 0.15)
        for sd in (-1, 1): s = cut(s, np.maximum(np.maximum(np.abs(np.mod(sd * x - 88.7 - (y + 39) * 0.45 + 1.4, 2.8) - 1.4) - 0.62, np.abs(sd * x - 88.7 - (y + 39) * 0.45) - 6.8), np.maximum(np.abs(y + 39) - 2.3, -6 - z)), 0.15)
        # The light strips down both sides, the seam, the finger buttons' wells, the air grille's field, the lower edge's sockets.
        s = cut(s, np.maximum(np.maximum(np.abs(z + 5.2) - 1.15, np.abs(y) - 36), -(d + 1.3)), 0.15); s = cut(s, fine(np.maximum(np.maximum(np.abs(z + 7.4) - 0.2, 0 * y - 9), -(d + 0.8))), 0.08)
        for sd in (-1, 1): s = cut(s, np.maximum(drop(sd * x, y) - 0.5, z + 15.5), 0.3)
        s = cut(s, np.maximum(rounded2(x - 7, z + 9.0, 9.6, 3.6, 1.7), y + 44), 0.2); s = cut(s, np.maximum(length(x + 19, z + 9) - 2.0, y + 44), 0.15)
        # The step down in the top edge under the shoulder keys.
        for sd in (-1, 1): s = cut(s, np.maximum(np.maximum(72.4 - sd * x, -(d + 3.4)), np.maximum(30 - y, np.abs(z + 7.0) - 6.2)), 0.5)
        return cut(s, np.maximum(np.maximum(np.abs(np.mod(x + 12 + 1.9, 3.8) - 1.9) - 0.7, np.abs(x + 12) - 14), np.maximum(44 - y, np.abs(z + 9) - 2.6)), 0.15)
    def drop(x, y): return union(length((x - 79.5) / 5.6, (y + 2.5) / 9.8) * 5.6 - 5.6, length(x - 75.5, y + 1.5) - 4.2, 5.0)
    Part('body', body, (-114, -52, -23), (114, 49, 1), 'od_body', 0.5, 4800, at)
    Part('glass', lambda x, y, z: rim(rounded2(x, y + 0.8, 144.8, 81.4, 1.0), np.maximum(z - 0.12, -1.6 - z), 0.3), (-74, -43, -3), (74, 41, 1.5), 'od_glass', 0.4, 40, at); Part('screen', lambda x, y, z: np.maximum(rounded2(x, y + 0.8, 132.8, 74.7, 0.3), np.abs(z + 0.45) - 0.66), (-68, -40, -2), (68, 38, 1.5), 'od_screen', 0.35, 12, at)
    knob('mic', (-74.9, 35.4, -0.2), 0.65, 0.5, 'od_gap', e=0.1, light=20, at=at)
    for c in ST:
        knob('well', (*c, -4.2), 11.4, 0.6, 'od_body', e=0.1, light=60, at=at); Part('glow', lambda x, y, z, c=c: rim(np.abs(length(x - c[0], y - c[1]) - 7.4) - 0.75, np.abs(z + 2.3) - 1.6, 0.4), (c[0] - 10, c[1] - 10, -5), (c[0] + 10, c[1] + 10, 1), 'od_light', 0.22, 200, at)
        def stick(x, y, z, c=c):
            q = length(x - c[0], y - c[1]); k = np.mod(np.arctan2(y - c[1], x - c[0]) * 4 / (2 * math.pi) + 0.5, 1) - 0.5; a = union(rim(q - 6.7, np.abs(z - 3.6) - 1.4, 1.1), np.maximum(q - 4.0, np.abs(z - 0) - 4), 1.0); a = cut(a, length(q, z - 15.0) - 11.2, 0.5); return cut(a, np.maximum(np.abs(k) * q * 1.5 - 0.3, np.maximum(5.6 - q, 3.9 - z)), 0.1)
        Part('stick', stick, (c[0] - 8, c[1] - 8, -5), (c[0] + 8, c[1] + 8, 6), 'od_rubber', 0.25, 340, at)
    def cross(x, y, z):
        X, Y = x - DP[0], y - DP[1]; d = np.minimum(rounded2(X, Y, 21.0, 7.6, 1.2), rounded2(X, Y, 7.6, 21.0, 1.2)); q = np.maximum(np.abs(X), np.abs(Y)); a = rim(d, np.maximum(z - 0.9 - 0.11 * np.maximum(q - 3, 0), -3 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707; return cut(a, np.maximum(g - 0.25, np.maximum(q - 4.0, 0.3 - z)), 0.15)
    Part('cross', cross, (DP[0] - 12, DP[1] - 12, -4), (DP[0] + 12, DP[1] + 12, 3), 'od_key', 0.25, 480, at)
    tri = drawn(lambda X, Y: np.maximum(-Y - 0.8, np.abs(X) * 0.87 + Y * 0.5 - 0.7), 3, 3, I('tri', '#24272a'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(tri, (DP[0] + dx * 7.0, DP[1] + dy * 7.0, 8), 2.9, turn=i * 90, gloss=0.5, name='mark', frame=at)
    for (dx, dy), t, m, c in (((0, 9), 'X', 'od_lilac', I('xy', '#3d3a55')), ((9, 0), 'A', 'od_violet', I('ab', '#2a2058')), ((0, -9), 'B', 'od_violet', I('ab', '#2a2058')), ((-9, 0), 'Y', 'od_lilac', I('xy', '#3d3a55'))):
        cx, cy = FA[0] + dx, FA[1] + dy; Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, -0.5), 3.95, 4.6, 2, 0.6), length(length(x - cx, y - cy), z + 12.0) - 14.0, 0.3), (cx - 5, cy - 5, -4), (cx + 5, cy + 5, 3), m, 0.25, 200, at); s = words(t, 'jostb', c); put(s, (cx, cy, 6), 3.9 * s.shape[1] / s.shape[0], gloss=0.8, name='letter', frame=at)
    def sign(i):
        K = I('signs', '#23272a')
        def paint(p):
            if i == 0: p.box(0, 0, 1.7, 1.7, K)
            elif i == 1: p.poly([(0.9, 0), (-0.8, 1.0), (-0.8, -1.0)], K)
            elif i == 2: p.poly([(0, 1.1), (1.25, 0), (0.85, 0), (0.85, -1.0), (0.25, -1.0), (0.25, -0.3), (-0.25, -0.3), (-0.25, -1.0), (-0.85, -1.0), (-0.85, 0), (-1.25, 0)], K)
            else: p.line([(-0.9, 0.55), (0.3, 0.55), (0.85, 0.2), (0.85, -0.4), (0.3, -0.75), (-0.7, -0.75)], K, 0.34); p.poly([(-1.3, 0.55), (-0.5, 1.15), (-0.5, -0.05)], K)
        return canvas(3.2, 3.2, paint, 24)
    for i, (cx, cy, k) in enumerate(KEYS): Part('small', lambda x, y, z, cx=cx, cy=cy, k=k: rim(parallel(x - cx, y - cy, 9.7, 3.3, k), np.maximum(z - 0.45, -3 - z), 0.35), (cx - 7, cy - 3, -4), (cx + 7, cy + 3, 1.5), 'od_key', 0.25, 120, at); put(sign(i), (cx, cy, 6), 3.2, gloss=0.5, name='sign', frame=at)
    for s in (-1, 1):
        Part('strip', lambda x, y, z, s=s: np.maximum(np.maximum(np.abs(o(x, y) + 1.2) - 0.75, 90 - s * x), np.maximum(np.abs(z + 5.2) - 1.0, np.abs(y) - 35.8)), (min(s * 100, s * 114), -37, -7), (max(s * 100, s * 114), 37, -4), 'od_light', 0.4, 160, at)
        def bumper(x, y, z, s=s): d = o(x, y); k = np.clip((s * x - 74) / 16, 0, 1); return both(np.maximum(d - 2.8 * k ** 0.5 - 0.2, -(d + 3.0)), np.maximum(np.maximum(73.6 - s * x, 38.4 - y), np.maximum(z + 1.4, -8.6 - z)), 0.9)
        Part('bumper', bumper, (min(s * 72, s * 114), 36, -10), (max(s * 72, s * 114), 52, 0), 'od_body', 0.35, 420, at)
        def trigger(x, y, z, s=s): d = o(x, y); return both(np.maximum(d - 2.6 - 0.25 * np.maximum(-9.2 - z, 0), -(d + 3.0)), np.maximum(np.maximum(75.0 - s * x, 39.5 - y), np.maximum(z + 9.3, -20.0 - z + 0.55 * np.maximum(s * x - 92, 0))), 1.6)
        Part('trigger', trigger, (min(s * 73, s * 117), 37, -22), (max(s * 73, s * 117), 55, -8), 'od_black', 0.4, 480, at)
        Part('paddle', lambda x, y, z, s=s: both(drop(s * x, y), np.maximum(-21.6 + 0.02 * ((y + 2.5) ** 2) * 0.3 - z, z + 13), 1.4), (min(s * 66, s * 87), -15, -23), (max(s * 66, s * 87), 10, -12), 'od_black', 0.4, 260, at)
        for q in ((s * 64.5, 43.0), (s * 77.5, -45.0)): knob('screw', (*q, -15.8), 1.5, 1.9, 'od_gap', e=0.3, light=30, at=at)
    knob('camera', (0, 0, -10), 0.5, 0.5, 'od_gap', light=6, at=at); Part('usb', lambda x, y, z: box(x, y, z, (7, -47.5, -9.0), (6.4, 4, 0.8), 0.2), (2, -50, -10), (12, -45, -8), 'od_gap', 0.25, 12, at); Part('portbed', lambda x, y, z: box(x, y, z, (-4, -43.6, -9), (36, 0.8, 5), 0.2), (-23, -45, -12), (15, -43, -6), 'od_gap', 0.4, 12, at)
    Part('power', lambda x, y, z: box(x, y, z, (-57, 47.6, -9), (9, 1.6, 3.2), 0.7), (-63, 46, -11.5), (-51, 49, -6.5), 'od_body', 0.3, 60, at); Part('volume', lambda x, y, z: box(x, y, z, (55, 47.6, -9), (16, 1.6, 3.2), 0.7), (46, 46, -11.5), (64, 49, -6.5), 'od_body', 0.3, 60, at)
    # The back: the long grille of little triangles, the raised name.
    def grille(X, Y):
        row = np.floor(Y / 2.95); v = Y / 2.95 - row; k = np.mod(X / 2.5 + np.mod(row, 2), 2.0); up = np.minimum(k, 2 - k); t = np.maximum(up - (1 - v), 0) ; a = np.maximum(up * 2.5 * 0.87 - (1 - v) * 2.5 * 0.87 + 0.45, -(v - 0.17) * 2.95); k2 = np.mod(k + 1, 2.0); dn = np.minimum(k2, 2 - k2); b = np.maximum(dn * 2.5 * 0.87 - v * 2.5 * 0.87 + 0.45, -((1 - v) - 0.17) * 2.95)
        return np.maximum(np.minimum(a, b), np.maximum(np.abs(Y) - 14.7, np.abs(X) + np.abs(Y) * 0.6 - 56.0))
    put(drawn(grille, 114, 31, I('grille', '#101113')), (0, 15.8, -30), 114, 'down', how='sunk', deep=0.5, gloss=0.3, name='grille', frame=at)
    def ayn(p):
        K = I('maker', '#a7a5b3'); p.oval(-5.9, 0, 6.6, 6.4, None, K, 1.0); p.box(-3.0, 0, 1.0, 6.4, K); p.line([(-2.1, 3.2), (0.9, -1.4)], K, 1.05); p.line([(3.3, 3.2), (-0.2, -5.0)], K, 1.05); t = np.radians(np.arange(0, 181, 6)); p.line([(4.7, -3.2), (4.7, 0.4)] + [(7.2 - 2.5 * math.cos(a), 0.4 + 2.4 * math.sin(a)) for a in t] + [(9.7, -3.2)], K, 1.0)
    put(canvas(22, 12, ayn, 26), (-3, -21, -30), 22, 'down', how='raised', deep=0.25, gloss=0.5, name='maker', frame=at)
    put(art('s_android'), (0, -0.8, 6), 62, gloss=0.9, name='droid', frame=at)


def stand(): cradle(225, 97, 20)
