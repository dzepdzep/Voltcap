"""
Sega Saturn, second western model (1996, round buttons) with its second pad. 260 x 230 x 83 mm.
Measured on Sega-Saturn-Console-Set-Mk2 and Sega-Saturn-Controller-NA-Mk-II-FL (Evan-Amos, public domain): top and front straightened by the case's corners; the pad by its own
symmetry and round keys (150 mm wide: estimate beside the console). The back follows Sega-Saturn-Mk-II-NA-BR.
"""
from kit import *
import sg

SETS = {'saturn': dict(console=('saturn_console', -40, 70, 20), pad=('saturn_pad', 75, -125, -16), cam=(-4, 33, 1.0), plug='saturn_plug', port=(24, 3.0, 17.5), out=((8, 44, -12), (0.1, 1, 0)), r=2.4, mt='sg_wire', via=[(70, -62), (150, -60), (150, -20)])}
mat('sa_body', '#262628', 0.5, 0.10); mat('sa_lid', '#232325', 0.46, 0.07); mat('sa_key', '#2c2c2e', 0.42, 0.06); mat('sa_win', '#15171a', 0.08, 0, 1.0); mat('sa_glass', '#3b3a33', 0.12, 0, 0.9); mat('sa_deep', '#060607', 0.85); mat('sa_led', '#39b54a', 0.3, glow=0.4); mat('sa_port', '#1a1a1c', 0.4); mat('sa_shine', '#8f9093', 0.3, 0, 0, 0.7)
mat('sp_rough', '#1d1d1f', 0.58, 0.22); mat('sp_gloss', '#0e0e10', 0.09, 0, 1.0); mat('sp_key', '#222224', 0.34, 0.02); mat('sp_lr', '#4a4b4f', 0.2, 0, 0.6)


def grey(r, g, b): return np.ones_like(r)
def planet(c): return art('p_Saturn', crop=(0, 0.2, 0.158, 0.8), colour=c)
def wordmark(c): return art('b_Saturn', crop=(0.215, 0, 1, 1), colour=c)
def half(p): return p + [(-x, y) for x, y in p[::-1] if x]


LID = [(0, 186), (30, 184.5), (52, 181), (63, 177), (70, 170), (74, 155), (75.4, 125), (74, 95), (70, 73), (65, 62.5), (56, 55), (38, 46.5), (18, 41.3), (0, 40)]


def console():
    lid = Flat(curve(half(LID), 400, smooth=0.5), 0.3, 10, 0.4)
    moon = Flat(curve([(-66, 121), (-50, 127), (-25, 133.2), (0, 135), (25, 133.2), (50, 127), (66, 121)], 120, closed=False).tolist() + [(66, 120.8), (-66, 120.8)], 0.2, 8, 0.2)
    def top(x, y): return 81.6 + 0.010 * (y - 10) - 0.00016 * np.square(x)
    lines = []
    for s in (-1, 1):
        lines += [[(s * 128, 183), (s * 98.5, 183)], curve([(s * 98.5, 183), (s * 98, 150), (s * 96, 120), (s * 91.5, 90), (s * 85, 62), (s * 76, 46.3)], 60, closed=False).tolist(), curve([(s * 76, 46.3), (s * 70, 47.6), (s * 62, 46), (s * 56, 40), (s * 52, 32), (s * 50, 29)], 40, closed=False).tolist(),
                  curve([(s * 50, 29), (s * 40, 25.5), (s * 28, 21), (s * 18, 19)], 30, closed=False).tolist(), [(s * 128, 57), (s * 97, 57)], curve([(s * 97, 57), (s * 92, 47), (s * 86, 39), (s * 77, 32)], 30, closed=False).tolist()]
    from PIL import Image, ImageDraw
    k = 5; im = Image.new('L', (270 * k, 240 * k), 255); dr = ImageDraw.Draw(im)
    for l in lines: dr.line([((x + 135) * k, (y + 5) * k) for x, y in l], fill=0, width=2)
    seam = (ndimage.distance_transform_edt(np.asarray(im) > 127) / k).astype(F)
    def seams(x, y): return ndimage.map_coordinates(seam, [np.clip((y + 5) * k, 0, 240 * k - 1), np.clip((x + 135) * k, 0, 270 * k - 1)], order=1, mode='nearest').astype(F)
    def split(x):
        """The height of the line between upper and lower shell along the front."""
        a = np.abs(x); return np.interp(a.ravel(), [0, 54, 55, 70, 85, 100, 115, 130], [25, 25, 22, 29, 37, 43.5, 48, 50]).reshape(a.shape).astype(F)
    def outer(x, y, z):
        d = rounded2(x, y - 115, 260, 230, 9); up = np.maximum(z - 50, 0); dn = np.maximum(50 - z, 0); return d + 0.10 * up + 0.05 * dn
    def body(x, y, z):
        d = outer(x, y, z); a = both(d, np.maximum(z - top(x, y), 1.5 - z), 5.0)
        mid = np.maximum(np.maximum(np.abs(y - 120) - 60, 48 - z), 125.5 - np.abs(x)); a = cut(a, np.maximum(mid, -99), 0.6)          # the lower side walls stand back between the corners
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 54, z - 25.5), y - 3.0), 0.4); a = cut(a, np.maximum(np.maximum(np.abs(x) - 54, z - 6), y - 12), 0.4)
        sp = np.where(y < 4, split(x), 50.0); g = np.maximum(np.abs(z - sp) - 0.55, -(d + 1.5)); g = np.maximum(g, np.where(y < 4, 55 - np.abs(x), -99)); a = cut(a, g, 0.25)
        a = cut(a, np.maximum(seams(x, y) - 0.35, top(x, y) - 0.9 - z), 0.12)
        for yy in (57, 183): a = cut(a, np.maximum(np.maximum(np.abs(y - yy) - 0.35, -(d + 1.0)), 50 - z), 0.12)
        t = top(x, y); a = cut(a, np.maximum(lid(x, y) - 1.5, t - 2.2 - z), 0.4)
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 66 + 0.10 * (228 - y), 187 + 6 * np.cos(x / 66 * 1.57) - y), t - 0.9 - z), 0.6)
        a = cut(a, np.maximum(rounded2(x, y - 208.5, 116, 20.5, 2), t - 6 - z), 0.3)
        for s in (-1, 1): a = cut(a, np.maximum(length(x - s * 71.5, y - 26) - 10.0, t - 5 - z), 0.3)
        a = cut(a, np.maximum(rounded2(x, y - 24, 35, 16.5, 2.5), t - 5 - z), 0.35); a = cut(a, np.maximum(length(x + 44, y - 19.5) - 1.7, t - 3 - z), 0.2)
        for z0, w, x0 in ((24, 96, 0),): a = cut(a, np.maximum(rounded2(x - x0, z - z0, 210, 36, 2), 228.3 - y), 0.3)
        return a
    Part('body', body, (-132, -2, 0), (132, 232, 84), 'sa_body', 0.72, 4200)
    def cover(x, y, z):
        t = top(x, y); q = np.clip(-lid(x, y) / 20, 0, 1); dome = t + 0.3 + 2.4 * (1 - (1 - q) ** 2); a = both(lid(x, y), np.maximum(z - dome, t - 3 - z), 0.9)
        m = moon(x, y); a = cut(a, np.maximum(m, dome - 0.3 - 1.5 * np.clip((y - 120.5) / 14, 0, 1) - z), 0.2)
        for i in (-8, 0, 8): u = x - i - (y - 54) * 0.45; a = cut(a, np.maximum(np.maximum(np.abs(u) - 0.6, np.abs(y - 54) - 4.4), dome - 0.9 - z), 0.3)
        return a
    Part('lid', cover, (-77, 38, 76), (77, 188, 87), 'sa_lid', 0.5, 1700)
    def glass(x, y, z):
        t = top(x, y); q = np.clip(-lid(x, y) / 20, 0, 1); dome = t + 0.3 + 2.4 * (1 - (1 - q) ** 2); k2 = np.maximum(moon(x, y) + 0.5, -(x + 10 - np.maximum(y - 121, 0) * 0.0 - 1.1 * np.minimum(y - 121, 12))); return np.maximum(k2, np.abs(z - dome + 0.6) - 0.5)
    Part('window', glass, (-14, 120, 78), (67, 136, 87), 'sa_glass', 0.35, 160); Part('halfmoon', lambda x, y, z: np.maximum(moon(x, y) + 0.3, np.abs(z - top(x, y) - 0.5) - 0.4), (-67, 120, 78), (67, 136, 85), 'sa_win', 0.4, 120)
    for s in (-1, 1): knob('key', (s * 71.5, 26, 79.9), 9.3, 5.6, 'sa_key', e=0.7, light=240, dish=-0.5)
    Part('open', lambda x, y, z: both(rim(rounded2(x, y - 24, 33.4, 14.8, 2.2), np.abs(z - 80) - 3.2, 0.8), z - 83.2 + 0.05 * np.maximum(y - 24, 0), 0.5), (-18, 15, 75), (18, 33, 84), 'sa_key', 0.4, 200)
    knob('led', (-44, 19.5, 80.3), 1.4, 1.6, 'sa_led', light=50)
    def flap(x, y, z):
        t = top(x, y) - 0.5; a = both(np.maximum(np.abs(x) - 46.5, np.abs(y - 208.8) - 9.6), np.maximum(z - t, t - 4 - z), 0.5); return cut(a, np.maximum(rounded2(x, y - 207.5, 70, 6.6, 3.2), t - 1.0 - z), 0.6)
    Part('door', flap, (-48, 198, 77), (48, 220, 85), 'sa_lid', 0.4, 320)
    for s in (-1, 1): Part('doortab', lambda x, y, z, s=s: both(np.maximum(np.abs(x - s * 52) - 4.9, np.abs(y - 206) - 7.5), np.maximum(z - top(x, y) + 1.2, top(x, y) - 5 - z), 0.4), (s * 52 - 6, 197, 75), (s * 52 + 6, 215, 84), 'sa_key', 0.4, 90)
    block('doorbed', (0, 208.5, 76.4), (115, 20, 1), 'sa_deep', 0.2, step=0.6)
    # The ports.
    Part('portplate', lambda x, y, z: cut(both(np.maximum(np.abs(x) - 53.2, np.abs(z - 15.5) - 9.4), np.maximum(2.4 - y, y - 6), 0.4), np.minimum(portd(x - 24, z - 17.5) - 0.0, portd(x + 24, z - 17.5)), 0.3), (-55, 1, 5), (55, 7, 26), 'sa_body', 0.4, 420)
    for s in (-1, 1):
        cx = s * 24; Part('portrim', lambda x, y, z, cx=cx: np.maximum(np.maximum(portd(x - cx, z - 17.5) + 0.05, -(portd(x - cx, z - 17.5) + 1.1)), np.abs(y - 5) - 2.9), (cx - 15, 1.5, 11), (cx + 15, 8.5, 24), 'sa_shine', 0.3, 160); block('portbed', (cx, 9.5, 17.5), (27, 0.8, 12), 'sa_deep', 0.1); block('porttongue', (cx, 6.5, 16.8), (20, 5.5, 2.2), 'sa_port', 0.3)
        for i in range(9): block('pin', (cx - 8.8 + i * 2.2, 6.0, 18.2), (1.0, 5.5, 0.5), 'k_gold', 0.1)
        put(words('CONTROL\n%d' % (1 if s < 0 else 2), 'helvb', '#3b3b3e', 1.2), (s * 45, -6, 15), 9, 'front', how='raised', deep=0.25, gloss=0.5, name='word')
    W = '#c4c4c6'; z = 100
    put(planet(W), (0, 156, z), 19.5, gloss=0.55, name='emblem'); put(wordmark(W), (0, 99, z), 53, gloss=0.55, name='name'); put(sg.sega('#a9a9ab'), (0, -8, 48), 24, 'front', gloss=0.55, name='maker')
    for t, x, y, w in (('POWER', -71.5, 26, 9.5), ('RESET', 71.5, 26, 9), ('OPEN', 0, 24, 9)): put(words(t, 'helvb', '#45454a', 1.3), (x, y, z), w, how='raised', deep=0.25, gloss=0.5, name='word')
    put(words('CARTRIDGE INPUT', 'helvb', '#121214', 1.3), (0, 207.5, z), 40, how='raised', deep=0.25, gloss=0.5, name='word')
    b = 228.0; block('backbed', (0, b + 0.3, 24), (208, 0.8, 34), 'sa_port', 0.2)
    put(words('AC IN', 'helvb', '#8c8c8f', 1.2), (-84, b + 8, 33), 9, 'back', gloss=0.5, name='word'); socket('mains', -84, 20, b + 1.2); socket('din', -46, 20, b + 1.0); put(words('AV OUT', 'helvb', '#8c8c8f', 1.2), (-46, b + 8, 33), 11, 'back', gloss=0.5, name='word')
    block('commbed', (6, b + 1.2, 20), (26, 1.2, 9), 'sa_deep', 0.3); put(words('COMMUNICATION', 'helvb', '#8c8c8f', 1.2), (6, b + 8, 33), 25, 'back', gloss=0.5, name='word')
    Part('batt', lambda x, y, z: cut(box(x, y, z, (68, b + 0.8, 21), (54, 1.6, 26), 0.6), np.maximum(vents(x, y, z, 21, 3, 1.3, 2), np.maximum(np.abs(x - 68) - 8, np.abs(z - 21) - 5)), 0.2), (39, b - 1, 6), (97, b + 3, 36), 'sa_body', 0.5, 200)
    for s in (-1, 1):
        for y in (22, 208): knob('foot', (s * 112, y, 0.8), 7, 1.6, 'k_rubber', light=60)


def portd(x, z):
    """The flat ten-pin port, its upper corners cut off."""
    a = np.abs(x); return np.maximum(np.maximum(a - 12.6, np.abs(z) - 5.3), (a + z - 14.6) * 0.7071)


OUT = [(0, 40.5), (12, 41.3), (27, 43.6), (42, 41.4), (56, 32.5), (67, 17.5), (73.5, 0), (75, -17), (72.4, -33), (66.5, -43), (57.5, -47.5), (48, -44.5), (38.5, -34.5), (28, -24.2), (15, -17), (0, -14.8)]
GLO = [(0, 36.3), (15, 35.4), (30, 32.4), (46, 25.8), (57, 14), (62, 0), (61.4, -12), (56.5, -22), (48, -30), (37.5, -35.5), (30, -42), (0, -30)]


def pad(at=None):
    o = Flat(curve(half(OUT), 420, smooth=0.4), 0.25, soft=0.5); gl = Flat(curve(half(GLO), 420, smooth=0.3), 0.25, soft=0.3); tw = lambda p: p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(tw([(0, 40, -5.5), (0, 18, 0.2), (0, -14, -3), (30, 40, -7), (38, 6, 0.2), (60, 20, -4.5), (74, -5, -8), (40, -20, -0.5), (60, -25, -4), (58, -46, -8), (38, -33, -4)]), 0.02); back = sheet(tw([(0, 40, -19), (0, 10, -21), (0, -14, -18), (38, 6, -24), (74, -5, -20), (58, -25, -28), (58, -46, -23)]))
    body = Blown(o, face, back, 13, 2.5)
    K = (('A', 23.4, -8, 6.9), ('B', 38.4, 0.4, 6.9), ('C', 55.0, 6.2, 6.9), ('X', 18.6, 9.8, 5.3), ('Y', 31.6, 17.6, 5.3), ('Z', 45.6, 21.8, 5.3)); D = (-38.2, 6)
    def f0(x, y): return float(face(np.array([x], F), np.array([y], F))[0])
    zd = f0(*D)
    def holes(a, x, y, z):
        f = face(x, y)
        for _, cx, cy, r in K: a = cut(a, np.maximum(length(x - cx, y - cy) - r - 0.9, f - 3.5 - z), 0.5)
        a = cut(a, np.maximum(length(x - D[0], y - D[1]) - 15.8 - 0.9 * np.maximum(z - zd + 3, 0), zd - 4.5 - z), 0.8)
        return cut(a, np.maximum((length(x / 8.6, (y + 6) / 4.4) - 1) * 4.6, f - 3 - z), 0.6)
    def rough(x, y, z):
        a = body(x, y, z); a = cut(a, np.maximum(np.abs(z + 16.5) - 0.35, -(o(x, y) + 0.9)), 0.15); a = cut(a, np.maximum(gl(x, y) - 0.15, -14.5 - z), 0.1); return cut(a, np.maximum(rounded2(np.abs(x) - 57, y - 34, 27, 24, 3), np.abs(z + 13) - 4.6), 0.5)
    Part('rough', rough, (-77, -50, -30), (77, 46, 2), 'sp_rough', 0.5, 2400, at)
    def gloss(x, y, z):
        a = np.maximum(np.maximum(body(x, y, z), gl(x, y) + 0.12), -14.2 - z); a = holes(a, x, y, z); w = np.maximum(np.abs(x) - 17.5 + 0.20 * (y - 15), np.maximum(15.5 - y, y - 32.5)); return cut(a, np.maximum(np.abs(w) - 0.25, np.maximum(face(x, y) - 0.7 - z, 16.5 - y)), 0.12)
    Part('gloss', gloss, (-64, -48, -16), (64, 38, 2), 'sp_gloss', 0.42, 2400, at)
    Part('floor', lambda x, y, z: np.maximum(gl(x, y) + 3, np.maximum(o(x, y) + 5, np.abs(z - face(x, y) + 5.0) - 0.8)), (-62, -40, -18), (62, 36, -2), 'sa_deep', 0.8, 120, at)
    def dpad(x, y, z):
        X = x - D[0]; Y = y - D[1]; r = length(X, Y); m = zd + 1.2 - 0.008 * r * r; dish = both(r - 14.6, np.maximum(z - m, zd - 4.2 - z), 0.7); w = 4.0 + 0.10 * np.maximum(np.maximum(np.abs(X), np.abs(Y)) - 5, 0); arm = np.minimum(np.maximum(np.abs(X) - w, np.abs(Y) - 14), np.maximum(np.abs(Y) - w, np.abs(X) - 14)); q = length(np.maximum(6.6 - np.abs(X), 0), np.maximum(6.6 - np.abs(Y), 0)) * 0 + arm
        a = union(dish, both(np.maximum(q, r - 14.2), np.maximum(z - m - 2.0 - 0.004 * r * r, zd - 4 - z), 0.8), 1.2); return cut(a, ball(x, y, z, (D[0], D[1], zd + 5.2), (3.6, 3.6, 3.0)), 0.4)
    Part('dpad', dpad, (D[0] - 16, D[1] - 16, zd - 5), (D[0] + 16, D[1] + 16, zd + 6), 'sp_key', 0.3, 620, at)
    for t, cx, cy, r in K: knob('button', (cx, cy, f0(cx, cy) - 0.8), r, 7.4, 'sp_key', e=1.1, light=230, at=at, dish=0.5 if t in 'ABC' else -0.5)
    Part('start', lambda x, y, z: both((length(x / 6.4, (y + 6) / 3.1) - 1) * 3.4, np.maximum(z - 0.9 + 0.012 * x * x, -5 - z), 0.6), (-8, -11, -6), (8, -1, 2), 'sp_key', 0.28, 160, at)
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(np.maximum(o(x, y) - 1.2, rounded2(s * x - 57, y - 34, 26, 23, 3)), np.abs(z + 13) - 4.2, 1.2), (min(s * 42, s * 73), 20, -19), (max(s * 42, s * 73), 47, -7), 'sp_lr', 0.4, 220, at)
    serif = '/usr/share/fonts/truetype/freefont/FreeSerifBold.ttf'
    for t, cx, cy, r in K: put(words(t, serif, '#303034', 1.35), (cx, cy, 20), r * 0.95, how='raised', deep=0.3, gloss=0.7, name='letter', frame=at, turn=14)
    W = '#e4e4e4'; put(art('b_Saturn', crop=(0.215, 0, 1, 1), colour=W), (0, 20.4, 20), 26.5, gloss=0.85, name='name', frame=at); put(planet(W), (0, 27.4, 20), 10.4, gloss=0.85, name='emblem', frame=at)
    put(words('START', 'helvb', '#2f2f33', 1.5), (0, 1.3, 20), 11.5, how='raised', deep=0.3, gloss=0.85, name='word', frame=at)
    tri = drawn(lambda X, Y: np.maximum(-Y - 1.0, np.abs(X) * 0.87 + Y * 0.5 - 0.8), 3, 3, '#38383c')
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): a = math.radians(45 + 90 * i); put(tri, (D[0] + math.cos(a) * 10.3, D[1] + math.sin(a) * 10.3, 20), 1.9, turn=i * 90 + 45, how='raised', deep=0.25, gloss=0.6, name='mark', frame=at)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x - 8 - 0.10 * (y - 38), z + 12) - 4.4 + 0.05 * np.maximum(y - 38, 0), np.abs(y - 45) - 8), fine(np.maximum(vents(x, y, z, 43, 2.9, 1.1, 1), 3.2 - length(x - 8 - 0.10 * (y - 38), z + 12))), 0.2), (1, 36, -18), (16, 54, -6), 'sg_wire', 0.38, 220, at)


def plug():
    def grip(x, y, z):
        w = np.interp(np.asarray(y, F).ravel(), [-46, -38, -34, -24, -20, 2], [5.0, 9.0, 12.5, 12.8, 15.6, 15.6]).reshape(np.shape(y)).astype(F); a = both(both(np.abs(x) - w, np.abs(z) - 7.4, 1.6), np.abs(y + 22) - 23, 1.0)
        a = cut(a, np.maximum(length(x, y + 29) - 6.2, 6.0 - z), 0.6); return cut(a, np.maximum(np.abs(np.maximum(np.abs(x) - 12.5, np.abs(y + 9.5) - 7.5)) - 0.3, 6.9 - z), 0.12)
    Part('grip', grip, (-17, -46, -9), (17, 2, 9), 'sg_plug', 0.42, 460); Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.4 + 0.08 * np.maximum(-y - 46, 0), np.abs(y + 52) - 8), fine(np.maximum(vents(x, y, z, -49, 3, 1.1, 1), 3.2 - length(x, z))), 0.2), (-7, -62, -7), (7, -42, 7), 'sg_wire', 0.38, 200)
