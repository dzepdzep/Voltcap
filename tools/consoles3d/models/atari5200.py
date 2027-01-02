"""
Atari 5200 with four controller ports (1982) and its keypad stick. 387 x 337 x 108 mm; the stick 173 x 60 mm.
Measured by solving the camera of Atari-5200-4-Port-wController-L and of Atari-5200-Controller (Evan-Amos, public domain) against the museum's straight view from above
(Computer History Museum 102618776: looked at only). The back is not in those photos: its lead and switch are approximate.
"""
from kit import *
import sg, atari

SETS = {'atari5200': dict(console=('atari5200_console', -45, 75, 18), pad=('atari5200_pad', 110, -135, -14), cam=(-4, 36, 1.0), plug='atari5200_plug', port=(-78.7, 3.0, 41), out=((20, 92, -14), (0, 1, 0)), r=2.9, mt='a5_wire', via=[(170, -30), (120, 0), (40, -60), (-40, -150)])}
mat('a5_body', '#1b1b1d', 0.42, 0.09); mat('a5_lid', '#1d1d1f', 0.46, 0.07); mat('a5_metal', '#b9babc', 0.34, 0.03, 0, 0.85); mat('a5_gloss', '#121214', 0.16, 0.01, 0.5); mat('a5_deep', '#060607', 0.85); mat('a5_low', '#161618', 0.5, 0.06); mat('a5_wire', '#151516', 0.5); mat('a5_key', '#1c1c1e', 0.3, 0.02, 0.2)
mat('a5_orange', '#c8331f', 0.36, 0.02); mat('a5_rub', '#141415', 0.38, 0.01); mat('a5_knob', '#1b1b1d', 0.34, 0.10)
KT = (108 - 66.7) / 249; CT = math.cos(math.atan(KT)); ST = math.sin(math.atan(KT)); LT = math.degrees(math.atan(KT)); KF = 0.2257


def top(y): return 66.7 + KT * (y - 76)
def fore(y): return 50 + KF * (y - 2)
def skin(y): return np.minimum(fore(y), top(y))


def console():
    W = lambda y: 193.5 - 0.0165 * y
    def under(y): return 26.5 + 0.145 * y
    def shell(x, y, z):
        s = np.abs(x) - W(y); up = np.maximum(z - under(y) - 12, 0); d = np.maximum(s + 0.055 * up, np.maximum(-y + 0.02 * np.maximum(44 - z, 0), y - 331 + 0.10 * np.maximum(z - 60, 0))); return both(d, np.maximum((z - skin(y)) * 0.98, under(y) - z), 1.1)
    def body(x, y, z):
        a = shell(x, y, z); lv = np.maximum(vents(x, y, z, 2.0, 6.1, 3.1, 0), np.maximum(np.abs(x) - 182, np.abs(y - 68.3) - 6.2)); a = cut(a, np.maximum(lv, skin(y) - 3.2 - 0.25 * (74 - y) - z), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(y - 75.6) - 0.35, np.abs(x) - 189), skin(y) - 1.0 - z), 0.12)
        rb = np.maximum(vents(np.abs(x), y, z, 74.2, 7.5, 3.6, 0), np.maximum(np.maximum(70 - np.abs(x), np.abs(x) - 177.5), np.abs(y - 212) - 23.5)); a = cut(a, np.maximum(rb, top(y) - 2.6 - z), 0.3)
        bev = np.clip((z - top(y) + 7) / 7, 0, 1) * 4.5; a = cut(a, np.maximum(np.maximum(np.abs(x) - 57.5 - bev, np.abs(y - 209) - 12.5 - bev), top(y) - 26 - z), 0.4)
        for yy in (186, 237.5): a = cut(a, np.maximum(np.maximum(np.abs(y - yy) - 0.35, top(y) - 1.0 - z), np.abs(x) - 189), 0.12)
        a = cut(a, np.maximum(np.maximum(np.abs(x - 158.5) - 16.2, np.abs(y - 93.8) - 10.6), top(y) - 1.6 - z), 0.3)
        f = np.maximum(np.maximum(np.abs(x + 1) - 109.5, np.abs(z - 40.4) - 8.2), y - 1.0); a = cut(a, f, 0.2)
        for cx in PX: a = cut(a, np.maximum(rounded2(x - cx, z - 41, 35, 12.6, 1.5), y - 5), 0.3)
        return cut(a, np.maximum(np.maximum(np.abs(x) - 170, np.abs(z - 62) - 14), 326 - y), 0.5)
    PX = (-78.7, -27.0, 24.7, 76.4)
    Part('body', body, (-195, -1, 25), (195, 332, 109), 'a5_body', 0.8, 5600)
    def base(x, y, z):
        a = np.maximum(np.maximum(np.abs(x) - 184 + 0.12 * np.maximum(30 - z, 0), np.maximum(9 + 0.25 * np.maximum(26 - z, 0) - y, y - 318)), np.maximum(z - under(y) - 1, 1.5 - z)); a = both(a, -99 + 0 * x, 0); return cut(a, np.maximum(vents(x, y, z, 1.0, 4.6, 2.3, 0), np.maximum(np.abs(x) - 176, np.maximum(np.abs(z - 15) - 6.5, y - 16))), 0.2)
    Part('base', base, (-186, 7, 1), (186, 320, 76), 'a5_low', 0.9, 1500)
    # The brushed metal band over the whole width, folded down at both ends.
    def band(x, y, z): d = np.maximum(np.maximum(np.abs(x) - W(y) - 0.35 + 0.055 * np.maximum(z - under(y) - 12, 0), np.abs(y - 145.5) - 38.3), np.maximum((z - top(y)) * 0.986 - 0.7, (top(y) - z) * 0.986 - 3.5)); return d
    Part('band', band, (-195, 106, 66), (195, 185, 87), 'a5_metal', 0.55, 420)
    Part('strip', lambda x, y, z: cut(np.maximum(np.maximum(np.abs(x) - W(y) + 1.4 + 0.055 * 30, np.abs(y - 91.5) - 15.2), np.abs((z - top(y)) * 0.986 + 0.1) - 0.35), np.maximum(np.abs(x - 158.5) - 16.0, np.abs(y - 93.8) - 10.4), 0.1), (-194, 75, 65), (194, 108, 74), 'a5_gloss', 0.4, 240)
    def key(x, y, z): v = y - 93.8; t = top(y) + 0.9 - 0.9 * np.clip((v + 2) / 12, 0, 1); return both(np.maximum(np.abs(x - 158.5) - 15.2, np.abs(v) - 9.6), np.maximum(z - t, top(y) - 3 - z), 0.5)
    Part('power', key, (142, 83, 63), (175, 105, 75), 'a5_key', 0.4, 130); block('slotbed', (0, 209, 66), (118, 27, 1.5), 'a5_deep', 0.3); Part('slotlip', lambda x, y, z: np.maximum(rim(np.maximum(np.abs(x) - 55, np.abs(y - 206.5) - 7.5), np.abs(z - 74) - 5, 0.5), -np.maximum(np.abs(x) - 52, np.abs(y - 206.5) - 4.5)), (-57, 197, 68), (57, 216, 80), 'a5_low', 0.5, 160)
    block('ventbed', (0, 69, 56), (372, 16, 1.2), 'a5_deep', 0.2); block('basebed', (0, 17, 15), (354, 1, 14), 'a5_deep', 0.2)
    def onp(x, y, h=6.0): return (x, y - h * ST, top(y) + h * CT)
    for cx in PX:
        Part('port', lambda x, y, z, cx=cx: cut(np.maximum(np.maximum(rounded2(x - cx, z - 41, 34.4, 12.2, 1.3), np.abs(y - 3.0) - 2.8), -99), sg.dee(x - cx, z - 41, 28.5, 8.6, 2), 0.2), (cx - 18, 0, 34), (cx + 18, 7, 48), 'a5_low', 0.35, 220); block('portbed', (cx, 7.5, 41), (34, 1, 12), 'a5_deep', 0.2)
        for row, n, z in ((0, 8, 42.4), (1, 7, 39.6)):
            for i in range(n): knob('pin', (cx + (i - (n - 1) / 2) * 2.77, 4.6, z), 0.5, 5, 'k_steel', 1, 0.2, 0.25, 20)
    for i, cx in enumerate(PX): put(words(str(i + 1), 'helvb', '#3a3a3d'), (cx - 24, -6, 41), 2.4, 'front', how='raised', deep=0.25, gloss=0.5, name='word')
    E_ = '#96979a'
    put(atari.emblem(E_), onp(-164.5, 124), 15.5, how='raised', deep=0.45, lean=-LT, gloss=0.3, name='emblem'); put(atari.name(E_), onp(-138.5, 126.5), 25.5, how='raised', deep=0.45, lean=-LT, gloss=0.3, name='maker'); put(atari.n5200(E_), onp(-111.5, 126.5), 20.5, how='raised', deep=0.45, lean=-LT, gloss=0.3, name='name')
    put(atari.rainbow(49, 1.7), onp(-125.8, 119.0), 49, lean=-LT, gloss=0.3, name='rainbow'); put(words('POWER ON | OFF', 'jostb', '#d2412f', 1.1, 0.06), onp(158.5, 100.6), 25, lean=-LT, gloss=0.5, name='word')
    Part('lead', lambda x, y, z: np.maximum(length(x - 120, z - 60) - 3.2, np.abs(y - 330) - 6), (116, 322, 56), (124, 338, 64), 'a5_wire', 0.5, 60); block('chsw', (70, 327, 60), (12, 3, 6), 'a5_key', 0.6); put(words('CHANNEL 2 3', 'helvb', '#4a4a4d'), (70, 336, 70), 24, 'back', gloss=0.5, name='word')
    for s in (-1, 1):
        for y in (30, 295): knob('foot', (s * 150, y, 1.0), 8, 2.0, 'k_rubber', light=60)


KK = (25.7 - 9.4) / 79.7; CK = math.cos(math.atan(KK)); SK = math.sin(math.atan(KK)); LK = math.degrees(math.atan(KK))


def pad(at=None):
    """y 0 .. 173 of the real thing lies round the middle here; z 0 = its upper plate."""
    Y0 = 86.0; Z0 = 26.0
    def w(y): return np.interp(np.asarray(y, F).ravel(), [0, 80, 90, 173], [27.4, 29.2, 29.8, 30.4]).reshape(np.shape(y)).astype(F)
    def face(y): return np.minimum(9.4 + KK * y, 26.0 - 0.018 * np.maximum(y - 89, 0))
    def body(x, y, z):
        Y = y + Y0; Z = z + Z0; d = np.maximum(np.abs(x) - w(Y) + 0.03 * np.abs(Z - 9), np.maximum(-Y, Y - 173)); d = np.maximum(d, (np.abs(x) + Y - 196.5) * 0.7071); f = face(Y); a = both(d, np.maximum((Z - f) * 0.98, 0.5 - Z), 0.9)
        cham = np.maximum((Z - f + 0.55 * np.maximum(np.abs(x) - w(Y) + 4.6, 0) * (Y < 81)) * 0.9, d); a = both(a, cham, 0.3); a = np.maximum(a, (Z - f + 0.45 * np.maximum(6.2 - Y, 0)) * 0.9)
        v = (Y - 41.5); rec = np.maximum(np.maximum(np.abs(x) - 22.4, np.abs(v) - 32.5), f - 0.9 - Z); a = cut(a, rec, 0.25)
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 8.6, np.abs(Y - 3.5) - 5.5), f - 2.6 - Z), 0.4)
        sy = 7.0 + 0.0 * Y; a = cut(a, np.maximum(np.abs(Z - sy) - 0.35, -(d + 1.0)), 0.15)
        r = length(x, Y - 121); a = cut(a, np.maximum(r - 16.4, 8 - Z), 0.3)
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(np.abs(Y - 158) - 11.2, np.abs(Z - 11.8) - 9.2), 27.2 - s * x), 0.3)
        for cx in (-15.6, 0, 15.6): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - 6.8, np.abs(Y - 162) - 6.6), 22 - Z), 0.3)
        return a
    Part('body', body, (-32, -87, -26.5), (32, 88, 2), 'a5_body', 0.5, 2600, at)
    Part('pod', lambda x, y, z: cut(both(np.maximum(np.abs(x) - 24.6, np.abs(y + Y0 - 161.8) - 9.6) + 0.5 * np.maximum(z - 0.5, 0), np.abs(z - 0.6) - 1.6, 0.4), np.minimum(np.minimum(rounded2(x + 15.6, y + Y0 - 162, 13.4, 13.0, 0.5), rounded2(x, y + Y0 - 162, 13.4, 13.0, 0.5)), rounded2(x - 15.6, y + Y0 - 162, 13.4, 13.0, 0.5)), 0.3), (-26, 65, -2), (26, 87, 3), 'a5_body', 0.4, 380, at)
    for cx in (-15.6, 0, 15.6): block('fkey', (cx, 162 - Y0, -1.0), (12.0, 11.4, 2.4), 'a5_key', 0.6, light=50, at=at)
    def ring(x, y, z): r = length(x, y + Y0 - 121); t = 1.4 - 0.55 * np.maximum(r - 17.0, 0); return np.maximum(both(r - 21.0, np.maximum(z - t, -2.5 - z), 0.5), 15.8 - r)
    Part('ring', ring, (-22, 12, -3), (22, 58, 2.5), 'a5_gloss', 0.4, 420, at)
    def boot(x, y, z): r = length(x, y + Y0 - 121); t = 5.8 - 0.62 * np.maximum(r - 8, 0) + 1.2 * np.cos((r - 14.2) * 2 * math.pi / 3.9) * (r > 8.4); return both(r - 15.7, np.maximum(z - t, -5 - z), 0.4)
    Part('boot', boot, (-17, 18, -6), (17, 52, 9), 'a5_rub', 0.33, 700, at)
    def stick(x, y, z):
        Y = y + Y0 - 121; r = length(x, Y); h = np.clip((z - 8) / 36, 0, 1); R = 10.9 - 1.7 * h; a = both(r - R, np.maximum(z - 45.0, 7.5 - z), 0.8); a = np.maximum(a, (r + z - 45.0 - 7.2) * 0.7071)
        q = np.arctan2(Y, x); g = np.abs(np.mod(q * 15 / (2 * math.pi), 1) - 0.5) * 2 * math.pi * R / 15; a = cut(a, np.maximum(np.maximum(g - 0.45, R - 1.0 - r), z - 39.5), 0.25); return cut(a, np.maximum(r - 6.3 + 0.5 * (45 - z), 44.2 - 0.25 * np.cos(r * 2 * math.pi / 1.15) - z), 0.15)
    Part('stick', stick, (-12, 23, 7), (12, 47, 46), 'a5_knob', 0.33, 1200, at)
    # The aluminium band, bent over the edge between both planes.
    def metal(x, y, z): Y = y + Y0; Z = z + Z0; f = face(Y); return np.maximum(np.maximum(np.abs(x) - w(Y) - 0.2, np.maximum(79.8 - Y, Y - 89.4)), np.maximum((Z - f) * 0.98 - 0.55, f - 5.5 - Z))
    Part('band', metal, (-31, -8, -7), (31, 5, 1.5), 'a5_metal', 0.4, 160, at)
    def onk(x, Y, h=5.0): return (x, Y - Y0 - h * SK, 9.4 + KK * Y - Z0 + h * CK)
    def flat(x, y, z): Y = y + Y0; Z = z + Z0; return (Y - 42) * CK + (Z - 9.4 - KK * 42) * SK, (Z - 9.4 - KK * 42) * CK - (Y - 42) * SK
    KX = (-14.5, 0, 14.5); KY = [21.4 + 14.2 * i - 42 for i in range(4)]
    def plate(x, y, z):
        V, H = flat(x, y, z); a = np.maximum(np.maximum(np.abs(x) - 22.1, np.abs(V) - 33.2), np.abs(H + 1.7) - 0.9)
        for cx in KX:
            for v in KY: q = np.clip((H + 1.6) / 0.9, 0, 1); a = cut(a, np.maximum(np.abs(x - cx - 0.2) - 5.9 - 0.7 * q, np.abs(V - v / CK * 1.0) - 4.9 - 0.7 * q), 0.1)
        return a
    Part('plate', plate, (-24, -80, -24), (24, -9, 0), 'a5_gloss', 0.34, 520, at); Part('platebed', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 22, np.abs(flat(x, y, z)[0]) - 33), np.abs(flat(x, y, z)[1] + 3.2) - 0.5), (-24, -80, -24), (24, -9, 0), 'a5_deep', 0.6, 20, at)
    for cx in KX:
        for v in KY: Part('numkey', lambda x, y, z, cx=cx, v=v: both(np.maximum(np.abs(x - cx) - 5.2, np.abs(flat(x, y, z)[0] - v / CK) - 4.1), np.abs(flat(x, y, z)[1] + 1.6) - 2.3, 0.6), (cx - 6, v + 42 - Y0 - 6, -24), (cx + 6, v + 42 - Y0 + 6, 2), 'a5_key', 0.34, 70, at)
    def digits(p):
        for i, t in enumerate('*0#789456123'): a = words(t, 'helvb', '#f2d21f'); tall = 4.3 if t not in '*' else 3.2; p.sign(a, KX[i % 3], KY[i // 3] / CK, tall * a.shape[1] / a.shape[0])
    put(canvas(44, 62, digits), onk(0, 42), 44, lean=-LK, gloss=0.5, name='digits', frame=at)
    def sign(p):
        for cx, t, c in ((-15.6, 'START', '#2f9a52'), (0, 'PAUSE', '#f2d21f'), (15.6, 'RESET', '#d23a2c')): p.sign(words(t, 'jostb', c, 1.05), cx, 0, 9.0)
    put(canvas(44, 6, sign), (0, 163.2 - Y0, 20), 44, gloss=0.5, name='keys', frame=at)
    for s in (-1, 1):
        for z, h in ((16.6, 6.4), (7.2, 6.4)): Part('trigger', lambda x, y, z, s=s, z0=z, h=h: both(np.maximum(np.abs(y + Y0 - 158) - 10.3, np.abs(z + Z0 - z0) - h / 2), np.abs(s * x - 29.6) - 3.0, 0.7), (min(s * 26, s * 33), 60, z - h / 2 - 1 - Z0), (max(s * 26, s * 33), 84, z + h / 2 + 1 - Z0), 'a5_orange', 0.35, 90, at)
    E_ = '#8d8e91'; q = 84.6 - Y0
    put(atari.emblem(E_), (-19.4, q, 20), 7.2, how='raised', deep=0.3, gloss=0.3, name='emblem', frame=at); put(atari.name(E_), (-7.2, q + 1.2, 20), 12.0, how='raised', deep=0.3, gloss=0.3, name='maker', frame=at); put(atari.n5200(E_), (8.8, q + 1.2, 20), 14.0, how='raised', deep=0.3, gloss=0.3, name='name', frame=at); put(atari.rainbow(27.5, 0.9), (1.2, q - 2.6, 20), 27.5, gloss=0.3, name='rainbow', frame=at)
    Part('boot2', lambda x, y, z: cut(np.maximum(length(x - 20, z + 14) - 4.6, np.abs(y + Y0 - 179) - 8), np.maximum(vents(x, y, z, 92, 4.5, 1.5, 1), 3.4 - length(x - 20, z + 14)), 0.3), (14, 84, -20), (26, 103, -8), 'a5_wire', 0.4, 200, at)


def plug():
    """The big wedge-shaped fifteen-pin plug with its grip lines."""
    def grip(x, y, z): w = np.interp(np.asarray(y, F).ravel(), [-62, -52, -44, -12, 2], [4.5, 6.0, 7.5, 19.5, 19.5]).reshape(np.shape(y)).astype(F); a = both(both(np.abs(x) - w, np.abs(z) - 7.8, 1.2), np.abs(y + 28.5) - 29.5, 0.8); return cut(a, np.maximum(np.maximum(vents(x, y, z, -14, 4.2, 1.1, 1), np.abs(y + 24) - 14), np.maximum(w - 6 - np.abs(x), 7.0 - np.abs(z))), 0.2)
    Part('grip', grip, (-21, -60, -9), (21, 2, 9), 'a5_rub', 0.45, 520); Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.6, np.abs(y + 62) - 7), np.maximum(vents(x, y, z, -62, 4, 1.3, 1), 3.5 - length(x, z)), 0.3), (-6, -70, -6), (6, -54, 6), 'a5_wire', 0.4, 180)
