"""
Atari 7800 ProSystem (1986) and its Pro-Line stick (CX24). 279 x 211 x 76 mm.
Camera solved from Atari-7800-Console-Set (Evan-Amos, public domain) together with a museum photo; the plan read from the museum's straight view from above and its back view
(Computer History Museum 102716413: looked at only). Approximate: how deep the rear legs are, the stick's size (+-4 mm).
"""
from kit import *
import sg, atari

SETS = {'atari7800': dict(console=('atari7800_console', 22, 60, -14), pad=('atari7800_pad', -120, -95, -28), cam=(2, 34, 1.0), plug='atari2600_plug', port=(-41, 14.0, 7.6), out=((-11, 76, -12), (0, 1, 0)), r=2.3, mt='a7_wire', via=[(-150, 30), (-205, 5), (-190, -120), (-60, -130)])}
mat('a7_body', '#202022', 0.5, 0.10); mat('a7_metal', '#c6c7c9', 0.32, 0.03, 0, 0.85); mat('a7_gloss', '#151517', 0.18, 0.01, 0.5); mat('a7_deep', '#070708', 0.85); mat('a7_low', '#1a1a1c', 0.52, 0.07); mat('a7_wire', '#151516', 0.5); mat('a7_orange', '#ee4a20', 0.3, 0.02, 0.2); mat('a7_pin', '#6c6e70', 0.45); mat('a7_green', '#2d6e5a', 0.5); mat('a7_cop', '#b48a72', 0.35, 0.02, 0, 0.8)
mat('a7_knob', '#1b1b1d', 0.36, 0.03)
T = (76 - 37.0) / 206; C = math.cos(math.atan(T)); N = math.sin(math.atan(T)); LA = math.degrees(math.atan(T)); DEEP = 28.0


def slab(x, y, z):
    """Along the slab, and up out of it: v 0 front .. 207.7 back, h 0 its upper face."""
    a = y; b = z - 37.0; return a * C + b * N, b * C - a * N


def at(x, v, h=0): return (x, v * C - h * N, 37.0 + v * N + h * C)


def console():
    def shell(x, y, z):
        v, h = slab(x, y, z); d = rounded2(x, v - 103.85, 279, 207.7, 5.5); a = np.maximum(d, np.abs(h + DEEP / 2) - DEEP / 2)
        f = length(np.minimum(v - 13.5, 0), np.maximum(np.abs(h + 14.4) - 0.9, 0)) - 13.5; a = np.maximum(a, np.where(v < 13.5, f, -99)); bk = length(np.maximum(v - 199.7, 0), np.maximum(h + 8, 0)) - 8; a = np.maximum(a, np.where((v > 199.7) & (h > -8), bk, -99))
        return np.maximum(a, (np.abs(x) - 139.5 + np.maximum(-h - 24, 0) * 0.6))
    def body(x, y, z):
        v, h = slab(x, y, z); a = shell(x, y, z); a = cut(a, np.maximum(np.maximum(vents(x, v, h, 3.0, 6.05, 2.9, 0), np.abs(x) - 106.5), np.maximum(np.maximum(192.9 - v, -13.6 - h), np.minimum(-3.6 - h, 203.6 - v))), 0.2)
        a = cut(a, np.maximum(np.abs(v - 21.9) - 0.4, -1.1 - h), 0.12); a = cut(a, np.maximum(np.maximum(np.abs(v - 25.4) - 3.4, -0.75 - h), np.abs(x) - 139), 0.1)
        bev = np.clip((h + 3) / 3, 0, 1) * 1.2; a = cut(a, np.maximum(rounded2(x + 1, v - 154, 85.0, 29.0, 4) - bev, -21 - h), 0.5)
        return cut(a, np.maximum(np.abs(h + 14.4) - 0.35, -(shell(x, y, z) + 0.9)), 0.12)
    Part('body', body, (-141, -3, 6), (141, 212, 78), 'a7_body', 0.7, 5200)
    def band(x, y, z):
        v, h = slab(x, y, z); a = np.maximum(np.maximum(np.abs(x) - 139.95, np.abs(v - 107.3) - 24.7), np.maximum(h - 0.5, -11.5 - h)); return np.maximum(a, -np.maximum(np.abs(x) - 138.9, np.maximum(h + 1.6, -20 - h)))
    Part('band', band, (-141, 78, 40), (141, 134, 64), 'a7_metal', 0.5, 480)
    KX = ((-96.6, 'POWER'), (-64.2, 'PAUSE'), (62.3, 'SELECT'), (94.7, 'RESET'))
    def strip(x, y, z):
        v, h = slab(x, y, z); a = np.maximum(np.maximum(np.abs(x) - 138.3, np.abs(v - 25.4) - 3.1), np.abs(h + 0.45) - 0.6)
        for cx, _ in KX: a = cut(a, np.maximum(np.abs(x - cx) - 10.3, -9), 0.05)
        return cut(a, length(x + 80.6, v - 25.4) - 1.7, 0.1)
    Part('strip', strip, (-140, 18, 38), (140, 33, 46), 'a7_gloss', 0.34, 420)
    for cx, t in KX: Part('key', lambda x, y, z, cx=cx: both(np.maximum(np.abs(x - cx) - 9.8, np.abs(slab(x, y, z)[0] - 25.4) - 3.1), np.abs(slab(x, y, z)[1] + 1.0) - 1.6, 0.4), (cx - 11, 18, 36), (cx + 11, 33, 46), 'a7_gloss', 0.34, 90); put(words(t, 'jostb', '#dfe0e0', 1.0), at(cx, 25.4, 6), {'POWER': 11.5, 'PAUSE': 10.6, 'SELECT': 11.8, 'RESET': 9.6}[t], lean=-LA, gloss=0.5, name='word')
    Part('lamp', lambda x, y, z: length(x + 80.6, slab(x, y, z)[0] - 25.4, slab(x, y, z)[1] + 1.0) - 1.3, (-83, 20, 38), (-79, 30, 46), 'a7_green', 0.3, 40)
    Part('bed', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 42, np.abs(slab(x, y, z)[0] - 154) - 14.3), np.abs(slab(x, y, z)[1] + 20.4) - 0.8), (-44, 138, 34), (44, 176, 52), 'a7_deep', 0.8, 16)
    Part('slot', lambda x, y, z: cut(np.maximum(np.maximum(np.abs(x + 1) - 34.5, np.abs(slab(x, y, z)[0] - 153) - 6.0), np.abs(slab(x, y, z)[1] + 15) - 5), np.maximum(np.maximum(np.abs(x + 1) - 30, np.abs(slab(x, y, z)[0] - 153) - 2.6), -17 - slab(x, y, z)[1]), 0.3), (-38, 142, 36), (36, 168, 62), 'a7_low', 0.5, 260)
    for s in (-1, 1): Part('guide', lambda x, y, z, s=s: np.maximum(np.maximum(np.abs(x + 1 - s * 37.8) - 1.6, np.abs(slab(x, y, z)[0] - 152) - 7), np.abs(slab(x, y, z)[1] + 15) - 4), (s * 37.8 - 4, 138, 36), (s * 37.8 + 2, 170, 62), 'a7_green', 0.5, 60)
    Part('ventbed', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 105.8, np.maximum(slab(x, y, z)[0] - 203.2, 193.1 - slab(x, y, z)[0])), np.abs(slab(x, y, z)[1] + 3.6) - 0.5), (-107, 186, 66), (107, 206, 76), 'a7_deep', 0.6, 20)
    # Name and line on the band.
    W_ = '#f1f2f3'
    put(atari.emblem(W_), at(-107.3, 101.6, 6), 8.0, how='raised', deep=0.25, lean=-LA, gloss=0.25, name='emblem'); put(atari.name(W_), at(-92.2, 102.0, 6), 20.0, how='raised', deep=0.25, lean=-LA, gloss=0.25, name='maker')
    put(atari.rainbow(277, 1.25, ((0, (235, 170, 50)), (0.2, (222, 110, 40)), (0.34, (205, 48, 34)), (0.5, (150, 40, 60)), (0.66, (70, 50, 130)), (0.82, (60, 110, 170)), (1, (70, 150, 90)))), at(0, 97.6, 6), 277, lean=-LA, gloss=0.3, name='rainbow')
    put(atari.thin7800(W_), at(-100.9, 92.4, 6), 17.6, how='raised', deep=0.25, lean=-LA, gloss=0.25, name='name')
    def pro(p):
        u = -18.4
        for t, hh in (('P', 4.6), ('RO', 3.7), ('S', 4.6), ('YSTEM', 3.7)):
            a = words(t, 'jostl', W_, 1.12, 0.05); w = hh * a.shape[1] / a.shape[0]; p.sign(a, u + w / 2, -2.3 + hh / 2, w); u += w + 0.75
    put(canvas(40, 5.4, pro, 20), at(-69.5, 92.4, 6), 40, how='raised', deep=0.25, lean=-LA, gloss=0.25, name='prosystem')
    # The narrow wedge under the slab, and the open frame it stands on at the back.
    def under(y): return 37.0 - DEEP / C + T * y + 1.5
    PX = (-41.0, 42.0)
    def base(x, y, z):
        a = both(np.maximum(np.abs(x) - 108 + 0.16 * np.maximum(12 - z, 0), np.maximum(14 + 0.12 * np.maximum(12 - z, 0) - y, y - 128)), np.maximum(z - under(y), 2.0 - z), 0.6)
        for cx in PX: a = cut(a, np.maximum(rounded2(x - cx, z - 7.6, 18.6, 9.4, 1.2), y - 20), 0.2)
        for cx, w in ((-16, 9), (17, 8)): a = cut(a, np.maximum(rounded2(x - cx, z - 8.6, w, 3.0, 0.4), y - 18), 0.1)
        return a
    Part('base', base, (-109, 13, 1), (109, 130, 40), 'a7_low', 0.7, 700)
    for cx in PX:
        Part('port', lambda x, y, z, cx=cx: cut(np.maximum(rounded2(x - cx, z - 7.6, 18.2, 9.0, 1.1), np.abs(y - 17.5) - 2.6), np.maximum(sg.dee(x - cx, z - 7.6, 15.2, 6.6, 2), y - 19.6), 0.2), (cx - 10, 14, 2), (cx + 10, 21, 13), 'a7_low', 0.33, 200)
        for row, n, z in ((0, 5, 8.9), (1, 4, 6.3)):
            for i in range(n): knob('pin', (cx + (i - (n - 1) / 2) * 2.5, 17.5, z), 0.5, 4, 'k_steel', 1, 0.2, 0.25, 20)
    for cx, off in ((-16, -2), (17, 1.5)): block('chsw', (cx + off, 16, 8.6), (3.0, 3, 2.4), 'a7_gloss', 0.3)
    def legs(x, y, z):
        u = under(y); w = 113 - (52 - z) * 0.17; a = np.maximum(np.maximum(np.abs(x) - w, np.maximum(158 + 0.1 * (50 - z) - y, y - 196 + 0.14 * np.maximum(50 - z, 0))), np.maximum(z - u, 2.0 - z))
        a = cut(a, np.maximum(np.abs(x) - 90 + 0.04 * (46 - z), np.maximum(27.5 - z, 170 - y)), 0.6); return cut(a, np.maximum(np.abs(x) - 87, z - 19.6), 0.6)
    Part('legs', legs, (-116, 156, 1), (116, 199, 52), 'a7_low', 0.8, 900)
    def panel(x, y, z): a = np.maximum(np.maximum(np.abs(x) - 91, np.abs(y - 169) - 2), np.maximum(z - under(y), 27 - z)); return cut(a, np.maximum(np.maximum(vents(x, y, z, 1.5, 4.55, 2.2, 0), np.abs(x) - 38), np.maximum(np.abs(z - 39) - 5.2, 169.6 - y)), 0.2)
    Part('panel', panel, (-92, 166, 26), (92, 172, 46), 'a7_low', 0.6, 420)
    block('dc', (74, 171.5, 39), (8.6, 3, 11), 'a7_gloss', 0.6); block('chan', (-50, 171.5, 39.5), (10, 4, 9), 'a7_gloss', 0.5)
    Part('rf', lambda x, y, z: cut(both(np.maximum(np.abs(x + 74) - 4.6, np.maximum(np.abs(z - 38.8) - 5.2, (np.abs(x + 74) + (34.5 - z)) * 0.7)), np.abs(y - 173) - 2, 0.3), length(x + 74, z - 38) - 2.9, 0.3), (-80, 170, 32), (-68, 176, 45), 'a7_cop', 0.4, 110); knob('rfpin', (-74, 173.5, 38), 1.3, 3, 'k_steel', 1, 0.2, 0.3, 20)
    for s in (-1, 1): knob('foot', (s * 92, 28, 1.2), 6, 2.2, 'k_rubber', light=50); knob('foot', (s * 98, 180, 1.2), 6, 2.2, 'k_rubber', light=50)


def pad(at=None):
    Y0 = 78.0; Z0 = 24.0; L = 156.0
    def deck(y): return np.minimum(13.0 + y * 0.110, 25.0 - 0.055 * np.maximum(y - 112, 0))
    S_ = 0.110; CS = math.cos(math.atan(S_)); SS = math.sin(math.atan(S_)); LS = math.degrees(math.atan(S_))
    def outline(x, Y): return np.maximum(rounded2(x, Y - L / 2, 45.0, L, 3.0), (np.abs(x) + Y - L - 9.5) * 0.7071)
    def body(x, y, z):
        Y = y + Y0; Z = z + Z0; f = deck(Y); d = outline(x, Y); ax = np.abs(x); d = np.maximum(d, (ax - 22.5 + 0.30 * np.maximum(Z - 8.5, 0)) * 0.95); a = both(d, np.maximum((Z - f) * 0.99, 0.5 - Z + 0.35 * np.maximum(ax - 18, 0)), 0.8)
        a = np.maximum(a, (Z - f + 0.9 * (ax - 17.0)) * 0.74); a = np.maximum(a, (Z - f + 0.8 * (4.0 - Y)) * 0.78)
        a = cut(a, np.maximum(np.abs(Z - 7.6) - 0.35, -(d + 1.0)), 0.15)
        rb = np.maximum(vents(x, Y, Z, 113.6, 2.75, 1.35, 1), np.maximum(np.abs(Y - 133.2) - 20.6, np.maximum(ax - 20, f - 0.95 - Z))); a = cut(a, rb, 0.15)
        pit = 9.0; h = np.clip((f - Z) / pit, 0, 1); a = cut(a, np.maximum(np.maximum(ax - 15.2 + 6.5 * h, np.abs(Y - 99) - 11.5 + 5.5 * h), f - pit - Z), 0.4)
        a = cut(a, np.maximum(np.maximum(np.maximum(ax - 17.2, np.abs(Y - 44.2) - 40.2), f - 0.55 - Z), -99), 0.1)
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(np.abs(Y - 134) - 16.6, np.abs(Z - 12.5) - 10.8), 19.6 - s * x), 0.3)
        nt = np.maximum(vents(x, Y, Z, 1.0, 1.7, 0.8, 0), np.maximum(np.abs(x - 7.5) - 6.5, np.maximum(np.abs(Y - 86.6) - 2.0, f - 1.2 - Z))); return cut(a, nt, 0.12)
    Part('body', body, (-24, -79, -24.5), (24, 79, 3), 'a7_body', 0.45, 2600, at)
    def plate(x, y, z): Y = y + Y0; Z = z + Z0; f = deck(Y) - 0.55 - 0.55 * np.maximum(8 - Y, 0); return np.maximum(np.maximum(np.abs(x) - 16.9, np.maximum(3.0 - Y, Y - 84.1)), np.abs(Z - f - 0.1) - 0.75)
    Part('plate', plate, (-18, -76, -18), (18, 7, 0), 'a7_metal', 0.34, 200, at)
    def foil(p):
        p.sign(atari.rainbow(60, 1.9), 2, -4.8, 60); p.sign(atari.emblem('#f6f7f7'), -25.5, 4.2, 13); p.sign(atari.name('#f6f7f7'), 5.6, 4.2, 36)
    Y = 45.0; put(np.rot90(canvas(74, 20, foil)).copy(), (0, Y - Y0 - 6 * SS, 13 + S_ * Y - Z0 + 6 * CS), 20, lean=-LS, gloss=0.3, name='foil', frame=at)
    # The orange key on each side.
    for s in (-1, 1):
        def key(x, y, z, s=s): v = y + Y0 - 134; Z = z + Z0 - 12.5; X = s * x; q = np.maximum(np.maximum(np.abs(v) - 15.8, np.abs(Z) - 10.0), (v - Z * 0.55 - 16.0) * 0.876); q = np.maximum(q, (v + Z * 0.8 - 17.5) * 0.78); return both(q + 0.55 * np.maximum(X - 23.0, 0), np.abs(X - 22.4) - 3.2, 0.7)
        Part('fire', key, (min(s * 18, s * 27), 39, -23), (max(s * 18, s * 27), 74, 0), 'a7_orange', 0.4, 260, at)
    knob('pitbed', (0, 99 - Y0, -9.6), 9, 0.8, 'a7_deep', light=30, at=at)
    Part('shaft', lambda x, y, z: np.maximum(length(x, y + Y0 - 99) - 3.5, np.abs(z + 1.0) - 9), (-4, 16, -11), (4, 26, 9), 'a7_pin', 0.4, 70, at)
    def neck(x, y, z): r = length(x, y + Y0 - 99); q = np.arctan2(y + Y0 - 99, x); R = 4.6 + (z - 7) * 0.066; return both(cut(r - R, np.maximum(np.abs(np.mod(q * 10 / (2 * math.pi), 1) - 0.5) * 2 * math.pi * R / 10 - 0.35, R - 0.7 - r), 0.15), np.abs(z - 23) - 16.5, 0.5)
    Part('neck', neck, (-8, 12, 6), (8, 30, 41), 'a7_knob', 0.36, 420, at)
    def top(x, y, z):
        v = y + Y0 - 99; r = length(x, v); q = np.arctan2(v, x); R = 17.2 - (z - 41) * 0.115; a = both(r - R + 0.9, np.maximum(37.5 - z + 0.35 * np.maximum(r - 12, 0), z - 64.0), 4.0)
        g = np.abs(np.mod(q * 18 / (2 * math.pi), 1) - 0.5) * 2 * math.pi * R / 18; fl = np.maximum(np.maximum(0.85 - g + 0.0 * r, r - R - 0.1), np.maximum(z - 56, 41.0 - z)); fl = np.maximum(np.maximum(r - R - 0.15, 0.55 - g), np.maximum(z - 56.0, 40.6 - z)); a = union(a, np.maximum(fl, R - 3 - r), 0.25)
        return cut(a, np.maximum(np.abs(r - 10.3) - 0.4, 63.2 - z), 0.15)
    Part('knob', top, (-19, 2, 36), (19, 40, 65), 'a7_knob', 0.36, 1500, at)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x + 11, z + 12) - 3.9 + 0.06 * (y - 72), np.abs(y - 82) - 8), np.maximum(vents(x, y, z, 78, 3.6, 1.2, 1), 2.9 - length(x + 11, z + 12)), 0.25), (-16, 73, -17), (-6, 91, -7), 'a7_wire', 0.36, 200, at)
