"""
Sega Genesis, first model (1989; sold as Mega Drive elsewhere) with its three-button pad. 280 x 212 mm, 57 to the top of the ring.
Measured on Sega-Genesis-Mod1-Bare, Sega-Genesis-3But-Cont and Sega-Genesis-Mod1-Set (Evan-Amos, public domain), straightened by the plateau and the round ring.
The pad's plan: its left / right symmetry, equal buttons and the round cross field undo the slant of the photo; 165 x 98 mm. The back's sockets follow descriptions: order approximate.
"""
from kit import *
import sg

SETS = {'genesis': dict(console=('genesis_console', -40, 70, 20), pad=('genesis_pad', 80, -115, -16), cam=(-4, 34, 1.0), plug='genesis_plug', port=(47, 2.0, 14.2), out=((16, 44, -11), (0.1, 1, 0)), r=2.5, mt='sg_wire', via=[(60, -70), (150, -60), (150, 10)])}
mat('ge_body', '#29292b', 0.50, 0.10); mat('ge_low', '#1e1e20', 0.52, 0.08); mat('ge_disc', '#2c2c2e', 0.42, 0.06); mat('ge_ring', '#1b1b1d', 0.2, 0.0, 0.5); mat('ge_gloss', '#0b0b0d', 0.1, 0, 0.9); mat('ge_red', '#9c1d17', 0.22, 0, 0.5); mat('ge_led', '#e0301e', 0.3, glow=0.6); mat('ge_deep', '#060607', 0.85)
mat('ge_reset', '#dcdad6', 0.42); mat('ge_slide', '#161617', 0.36, 0.02); mat('ge_vent', '#101011', 0.6)
mat('gp_body', '#2d2d2f', 0.48, 0.12); mat('gp_gloss', '#101012', 0.14, 0, 0.8); mat('gp_key', '#18181a', 0.3, 0, 0.3); mat('gp_start', '#c6c6c1', 0.38)
RX, RY = 21.5, 134.0


def deck(y): return 31.0 + 0.055 * y
def high(y): return 48.6 - 0.032 * (212 - y)
def lid(y): return 55.2 - 0.022 * (212 - y)                                  # the ring's own flat top, leaning a little forwards


def console():
    def side(x, z): return np.abs(x) - 140 + np.maximum(z - 22.5, 0) * 0.82
    def shape(x, y, z):
        front = -y + 0.10 * np.maximum(21 - z, 0) + 0.16 * np.maximum(z - 21, 0); wall = np.maximum(front, y - 212); d = both(side(x, z), wall, 2.2)
        nose = (np.abs(x) - 133 - y * 0.75) * 0.8; d = both(d, nose, 1.2)                                     # the cut front corners
        a = both(d, np.maximum(z - deck(y), 1.5 - z), 3.2)
        plateau = both(d, np.maximum(z - high(y), (80 - y + (z - 36) * 0.72) * 0.8), 1.0); a = union(a, plateau, 0.8)
        r = length(x - RX, y - RY); sk = np.maximum(55 - z, 0); skirt = both(r - 78.0 - 0.10 * sk - 0.012 * sk * sk, np.maximum(z - lid(y) + 1.2, y - 212), 1.0); a = union(a, skirt, 2.5)
        pan = both(both(np.maximum(-123.5 - x, x + 56 - 0.05 * (99 - y)), np.maximum(y - 99.5, 5.5 - y), 0.8), z - np.minimum(33.6 + 0.118 * (y - 5), 44.6), 0.9); pan = both(pan, side(x, z), 1.0); gap = np.maximum(np.maximum(np.maximum(x + 56, -140 - x), np.abs(y - 102) - 2.2 - (z - 42) * 0.25), 42.5 - z); a = cut(a, gap, 0.8); return union(a, pan, 0.6)
    def body(x, y, z):
        a = shape(x, y, z); r = length(x - RX, y - RY)
        a = cut(a, np.maximum(r - 76.6, lid(y) - 3.2 - z), 0.3)
        a = cut(a, np.maximum(np.abs(z - 20.6) - 0.35, -(both(side(x, z), np.maximum(-y, y - 212), 2) + 0.9)), 0.15)
        v = np.maximum(vents(x, y, z, 118, 5.35, 2.9, 1), np.maximum(np.maximum(x + 92, 111.5 - y), np.maximum(y - 205, 31 - z))); v = np.maximum(v, -(shape(x, y, z) + 3.4)); a = cut(a, v, 0.35)
        a = cut(a, np.maximum(rounded2(x + 103, y - 56, 13.4, 58, 1.0), 20 - z), 0.35); a = cut(a, np.maximum(rounded2(x + 74.5, y - 73.5, 26, 14, 1.0), 20 - z), 0.35); a = cut(a, np.maximum(rounded2(x + 68, y - 27.5, 21, 12.6, 1.0), 26 - z), 0.35)
        f = np.maximum(rounded2(x - 64, z - 13.6, 66, 15.5, 2.0), y - 2.0); a = cut(a, f, 0.4)
        for cx in (47, 81): a = cut(a, np.maximum(sg.dee(x - cx, z - 14.2, 21.5, 11.6, 2.6), y - 10), 0.35)
        a = cut(a, np.maximum(length(x + 92, z - 20.6) - 4.1, y - 5), 0.3)
        a = cut(a, np.maximum(np.abs(rounded2(y - 142, z - 9.5, 116, 20, 1.5)) - 0.35, 138.6 - x), 0.15)        # the cover of the side connector
        return cut(a, np.maximum(rounded2(x + 30, z - 14, 190, 19, 2), 209.5 - y), 0.4)
    Part('body', body, (-142, -2, 0), (142, 214, 57), 'ge_body', 0.75, 5200)
    def ringtop(x, y, z):
        r = length(x - RX, y - RY); a = both(np.maximum(r - 76.1, 66.3 - r), np.maximum(z - lid(y) + 0.045 * np.maximum(r - 68, 0) ** 1.6, lid(y) - 6 - z), 0.7); return cut(a, np.maximum(np.maximum(np.abs(x - RX) - 29.4 - 0.02 * (134 - y), y - RY + 30), lid(y) - 1.0 - z), 0.15)
    Part('ring', ringtop, (RX - 78, RY - 78, 46), (RX + 78, RY + 78, 58), 'ge_ring', 0.6, 1500)
    SY = RY + 30
    def door(x, y): Y = y - SY + 0.0028 * np.square(x - RX) - 3.0; return length(np.maximum(np.abs(x - RX) - 48, 0), Y) - 10.5
    def disc(x, y, z):
        r = length(x - RX, y - RY); t = lid(y) - 0.9; a = both(r - 65.9, np.maximum(z - t, t - 6 - z), 0.45)
        Y = y - SY; a = cut(a, np.maximum(rounded2(x - RX, Y, 121, 20, 9.9), t - 4.0 - z), 0.9)
        return cut(a, np.maximum(np.maximum(np.abs(x - RX) - 27.4 - 0.045 * (RY - 7 - y), np.maximum(y - RY + 7, 0)), t - 1.1 - z), 0.25)
    Part('disc', disc, (RX - 67, RY - 67, 44), (RX + 67, RY + 67, 57), 'ge_disc', 0.6, 1300)
    Part('slotbed', lambda x, y, z: np.maximum(rounded2(x - RX, y - SY, 119, 18, 9), np.abs(z - lid(y) + 6.2) - 1.0), (RX - 61, SY - 10, 44), (RX + 61, SY + 10, 52), 'ge_deep', 0.6, 60)
    def flap(x, y, z):
        t = lid(y) - 3.1; X = np.abs(x - RX); a = np.maximum(rounded2(x - RX, y - SY, 118, 17.6, 8.8), np.abs(z - t + 0.8) - 0.8); notch = np.maximum(np.maximum(X - 47, np.abs(y - SY) - 7.6), -(t + 2 - z)); edge = np.minimum(np.abs(rounded2(x - RX, y - SY, 96, 15.6, 0.8)) - 0.35, np.maximum(np.maximum(np.abs(X - 51) - 4, np.abs(y - SY + 3.5) - 0.35), 0)); return cut(a, np.maximum(edge, t - 0.9 - z), 0.12)
    Part('flap', flap, (RX - 61, SY - 11, 44), (RX + 61, SY + 11, 56), 'ge_body', 0.4, 260); Part('lip', lambda x, y, z: both(rounded2(x - RX, y - SY, 95, 14.8, 0.8), np.maximum(z - lid(y) + 2.6 - 0.05 * (y - SY), lid(y) - 4 - z), 0.4), (RX - 49, SY - 9, 46), (RX + 49, SY + 9, 56), 'ge_slide', 0.45, 120)
    def window(x, y, z): t = lid(y) - 0.72; return both(np.maximum(np.abs(x - RX) - 27.0 - 0.045 * (RY - 7 - y), np.maximum(y - RY + 7.4, 65.0 - 200 * 0 - 130 - (y - RY) + 0)), np.maximum(z - t, t - 2 - z), 0.3) if False else both(np.maximum(np.maximum(np.abs(x - RX) - 27.0 - 0.045 * (RY - 7 - y), y - RY + 7.4), length(x - RX, y - RY) - 65.9), np.maximum(z - t, t - 2 - z), 0.3)
    Part('window', window, (RX - 32, RY - 68, 46), (RX + 32, RY - 5, 57), 'ge_gloss', 0.4, 260)
    def strip(x, y, z): r = length(x - RX, y - RY); return both(np.maximum(np.maximum(66.3 - r, r - 75.6), np.maximum(np.abs(x - RX) - 29.0 - 0.02 * (134 - y), y - RY)), np.maximum(z - lid(y) + 0.3 + 0.045 * np.maximum(r - 68, 0) ** 1.6, lid(y) - 2.4 - z), 0.25)
    Part('strip', strip, (RX - 32, RY - 78, 46), (RX + 32, RY - 55, 57), 'ge_red', 0.4, 240)
    knob('led', (RX - 1, RY - 70.6, float(lid(63)) - 0.35), 1.9, 1.0, 'ge_led', e=0.3, light=60)
    Part('ventbed', lambda x, y, z: np.maximum(np.maximum(shape(x, y, z) + 3.0, -(shape(x, y, z) + 4.6)), np.maximum(np.maximum(x + 91, 110 - y), np.maximum(y - 206, 30 - z))), (-142, 108, 29), (-90, 208, 50), 'ge_vent', 0.7, 160)
    # The controls.
    block('wellbed', (-103, 56, 26), (14, 59, 1), 'ge_deep', 0.2); block('wellbed', (-74.5, 73.5, 31), (27, 15, 1), 'ge_deep', 0.2); block('wellbed', (-68, 27.5, 28.5), (22, 13.5, 1), 'ge_deep', 0.2)
    def pan(y): return min(33.6 + 0.118 * (y - 5), 44.6)
    h = pan(40); Part('volume', lambda x, y, z: both(both(np.abs(x + 103) - 6.2, np.maximum(28 - z, 26.8 - y), 0.5), np.maximum(z - h - 6.0 + 0.10 * np.square(np.maximum(y - 50, 0)) + 0.006 * np.square(np.maximum(50 - y, 0)), y - 57.5), 1.0), (-111, 26, 27), (-95, 59, h + 8), 'ge_slide', 0.4, 240)
    h2 = pan(73.5); Part('power', lambda x, y, z: cut(both(both(np.abs(y - 73.5) - 6.6, np.maximum(30 - z, np.abs(x + 72.5) - 10.5), 0.5), union(z - h2 + 1.6, np.maximum(np.abs(x + 77) - 2.4, z - h2 - 5.0) , 4.0), 0.8), np.maximum(np.maximum(np.abs(x + 77) - 0.6, np.abs(y - 73.5) - 5.2), h2 + 4.3 - z), 0.15), (-84, 66, 30), (-61, 81, h2 + 7), 'ge_slide', 0.4, 260); block('mark', (-77, 73.5, h2 + 4.35), (0.9, 10, 0.5), 'k_red', 0.1)
    h3 = pan(27.5); bump = lambda x, y: np.minimum(0, 0)
    Part('reset', lambda x, y, z: both(rounded2(x + 68, y - 27.5, 20, 11.6, 0.6), np.maximum(z - h3 - 2.2 - 0.118 * (y - 27.5) - (0 if MODE['plain'] else 0.35 * (np.cos((x + 68) * 2 * math.pi / 2.5) > 0.35) * (np.abs(np.abs(y - 27.5) - 1.6) < 0.6) * (np.abs(x + 68) < 7.6)), 29 - z), 0.5), (-79, 20, 28), (-57, 35, h3 + 5), 'ge_reset', 0.35, 120)
    Part('portbed', lambda x, y, z: box(x, y, z, (64, 10.4, 13.6), (66, 1, 15), 0.2), (30, 9, 5), (98, 12, 22), 'ge_deep', 0.5, 12)
    for cx in (47, 81): sg.nine(cx, 9.8, 14.2)
    knob('jack', (-92, 0.9, 20.6), 3.7, 1.6, 'k_gold', 1, 0.35, light=90); knob('jackhole', (-92, 0.0, 20.6), 2.0, 0.4, 'ge_deep', 1, 0.1, light=40)
    W = '#dedede'; z = 75; L = 6.7
    put(sg.genesis('#c9c9c8'), (RX, RY + 8.3, z), 94, gloss=0.55, name='name')
    put(words('16-BIT', 'helvb', '#d4d4d2', 1.12), (RX, RY - 37, z), 37, how='raised', deep=0.7, gloss=0.55, name='bits')
    put(words('POWER', 'helvb', '#3a0806', 1.25), (RX - 11, RY - 69.3, z), 10.5, gloss=0.7, name='word', turn=-7); put(words('ON', 'helvb', '#3a0806', 1.25), (RX + 14, RY - 69.3, z), 5, gloss=0.7, name='word', turn=10); put(drawn(lambda x, y: np.abs(y) - 0.2, 6, 1, '#3a0806'), (RX + 6.5, RY - 70.5, z), 5.5, gloss=0.7, name='word', turn=5)
    for t, x, y, w in (('ON', -82.5, 62.5, 4.6), ('OFF', -64, 62.5, 6.2), ('RESET', -68, 17.3, 9.0), ('VOLUME', -103, 11.5, 11.5)): put(words(t, 'helv', W, 1.05), (x, y, z), w, gloss=0.5, name='word', lean=L)
    put(sg.phones(W), (-103, 18.5, z), 6.4, gloss=0.5, name='phones', lean=L)
    put(drawn(lambda x, y: np.minimum(np.maximum(np.abs(np.mod(y + 1.35, 2.7) - 1.35) - 0.22, np.maximum(np.abs(x) - 0.9, np.abs(y) - 13.9)), np.maximum(np.minimum(np.minimum(np.abs(y - 13.5), np.abs(y)), np.abs(y + 13.5)) - 0.22, np.abs(x) - 1.6)), 3.4, 29, W), (-112.5, 65.5, z), 3.4, gloss=0.5, name='scale', lean=L)
    for t, y, w in (('10', 79, 3.4), ('5', 65.5, 1.7), ('0', 52, 1.7)): put(words(t, 'helv', W), (-117, y, z), w, gloss=0.5, name='word', lean=L)
    for t, x, w in (('PHONES', -107.5, 12), ('CONTROL 1', 20, 15.5), ('CONTROL 2', 107.5, 15.5)): put(words(t, 'helvb', '#3a3a3d', 1.25), (x, -6, 14.5), w, 'front', how='raised', deep=0.35, gloss=0.5, name='word')
    b = 209.2; socket('din', 46, 14, b); socket('rca:steel', 14, 14, b); knob('dc', (74, b + 0.6, 14), 4.2, 1.2, 'ge_deep', 1, 0.1); knob('dcpin', (74, b + 1.2, 14), 1.1, 1.8, 'k_steel', 1, 0.3, 0.25, 30); block('chan', (-10, b + 0.5, 14), (9, 0.8, 4), 'ge_deep', 0.2); block('chankey', (-12, b + 1.2, 14), (3, 1.4, 3), 'ge_slide', 0.3)
    for x, t, w in ((74, 'DC IN 9V', 11), (46, 'AV OUT', 10), (14, 'RF OUT', 9), (-10, 'CH3-CH4', 10)): put(words(t, 'helvb', '#77777a', 1.2), (x, b + 8, 21.4), w, 'back', gloss=0.5, name='word')
    for s in (-1, 1):
        for y in (22, 190): knob('foot', (s * 112, y, 0.9), 7, 1.8, 'k_rubber', light=60)


OUT = [(0, 39), (20, 38.2), (40, 35.0), (58, 27.5), (73, 15.5), (81, 2), (82.4, -9), (78.5, -24), (70, -40), (60, -52.5), (52, -58.5), (44.5, -58.8), (38, -53), (33, -42.5), (26.5, -33), (14, -28.2), (0, -27)]


def pad(at=None):
    o = Flat(curve(OUT + [(-x, y) for x, y in OUT[-2:0:-1]], 420, smooth=0.6), 0.25, soft=0.5); tw = lambda p: p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(tw([(0, 39, -5), (0, 10, 0.3), (0, -27, -3), (30, 34, -4), (46, 10, 0.3), (70, 15, -3), (82, -8, -7), (46, -25, 0.5), (68, -35, -5), (50, -58, -6), (30, -38, -4)]), 0.02); back = sheet(tw([(0, 39, -20), (0, 0, -23), (0, -27, -20), (46, 10, -25), (82, -8, -21), (50, -40, -27), (50, -58, -23)]))
    body = Blown(o, face, back, 15, 2.5); OV = [(26.6, -9.5), (44.5, 0.4), (64, 4.6)]
    gloss = Flat(curve([(17, -18), (14.2, -8), (18, 1), (27, 6.6), (40, 13.0), (54, 17.5), (67, 17.6), (76, 12), (78.2, 3), (73.5, -5.2), (62, -8.6), (50, -12.6), (40, -18.5), (30, -24), (22, -23.6)], 240, smooth=0.5), 0.2, 8, 0.3)
    def f0(x, y): return float(face(np.array([x], F), np.array([y], F))[0])
    zc = f0(-46.6, 0); zo = f0(46, 0)
    def shell(x, y, z):
        a = body(x, y, z); a = cut(a, np.maximum(np.abs(z + 15.2) - 0.35, -(o(x, y) + 0.9)), 0.15); a = cut(a, np.maximum(length(x + 46.6, y) - 26.2, zc - 2.2 - z), 0.25); a = cut(a, np.maximum(gloss(x, y) - 0.25, face(x, y) - 1.8 - z), 0.25)
        q = math.radians(-6); u = math.cos(q) * (x - 40) + math.sin(q) * (y - 23); v = -math.sin(q) * (x - 40) + math.cos(q) * (y - 23); return cut(a, np.maximum(rounded2(u, v, 20.5, 8.4, 4.2), -8 - z), 0.7)
    Part('body', shell, (-85, -62, -29), (85, 42, 4), 'gp_body', 0.5, 3200, at)
    def field(x, y, z):
        r = length(x + 46.6, y); a = both(r - 25.8, np.maximum(z - zc + 0.3 + 0.10 * np.maximum(r - 21, 0), zc - 3.4 - z), 0.5); return cut(a, np.maximum(r - 18.4 - 0.5 * np.maximum(z - zc + 1.5, 0), zc - 2.9 - z), 0.6)
    Part('field', field, (-74, -28, zc - 5), (-19, 28, zc + 1), 'gp_gloss', 0.34, 360, at)
    def cross(x, y, z):
        X = x + 46.6; r = length(X, y); dome = zc + 3.2 - 0.0070 * r * r; dish = both(r - 16.6, np.maximum(z - dome + 1.7, zc - 3 - z), 0.5); arm = np.minimum(both(np.abs(X) - 4.6, np.abs(y) - 15.4, 0.6), both(np.abs(y) - 4.6, np.abs(X) - 15.4, 0.6)); arm = both(arm, np.maximum(z - dome - 1.1 - 0.0125 * r * r, zc - 3 - z), 0.5); a = union(dish, arm, 0.4); return cut(a, ball(x, y, z, (-46.6, 0, zc + 6.6), (4.2, 4.2, 3.4)), 0.3)
    Part('cross', cross, (-65, -18, zc - 4), (-28, 18, zc + 7), 'gp_key', 0.3, 700, at)
    def oval(x, y, z):
        f = face(x, y); a = both(gloss(x, y), np.maximum(z - f - 0.5, f - 3 - z), 0.6)
        for cx, cy in OV: a = cut(a, length(x - cx, y - cy) - 7.9 - 0.4 * np.maximum(z - f + 0.3, 0), 0.4)
        return a
    Part('oval', oval, (12, -27, -7), (81, 20, 3), 'gp_gloss', 0.38, 700, at); Part('ovalbed', lambda x, y, z: np.maximum(gloss(x, y) + 1.5, np.abs(z - face(x, y) + 2.8) - 0.6), (14, -24, -8), (78, 18, 0), 'ge_deep', 0.6, 80, at)
    for (cx, cy), t in zip(OV, 'ABC'):
        h = f0(cx, cy); knob('button', (cx, cy, h + 0.4), 7.1, 7.2, 'gp_key', e=0.8, light=260, at=at, dish=0.5); put(words(t, 'inter', '#2b2b2e', 1.5), (cx, cy, 20), 4.6, how='raised', deep=0.25, gloss=0.7, name='letter', frame=at)
    M = pose((40, 23, f0(40, 23) - 0.2), 6, 0); Part('start', lambda x, y, z: both(rim(rounded2(x, y, 18.6, 6.6, 3.2), np.abs(z) - 2.6, 1.6), 0.012 * x * x + z - 2.6, 0.5), (-11, -5, -4), (11, 5, 4), 'gp_start', 0.3, 200, M if at is None else at @ M)
    W = '#dcdcdc'
    for t, x, y in (('A', 18.4, -0.4), ('B', 41.4, 11.2), ('C', 62.2, 15.3)): put(words(t, 'inter', W, 1.45), (x, y, 20), 4.4, gloss=0.8, name='letter', frame=at, turn=10)
    put(words('TRIGGER', 'helv', W, 1.05), (50.5, -17.6, 20), 15.5, gloss=0.5, name='word', frame=at, turn=14); put(words('START', 'helv', W, 1.3), (37.5, 30, 20), 11.5, gloss=0.5, name='word', frame=at, turn=-4)
    put(sg.genesis('#a3a3a3'), (1.5, 17.5, 20), 45, gloss=0.55, name='name', frame=at)
    tri = drawn(lambda X, Y: np.maximum(-Y - 1.2, np.abs(X) * 0.87 + Y * 0.5 - 0.95), 3.6, 3.6, '#e6e6e6')
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(tri, (-46.6 + dx * 22.2, dy * 22.2, 20), 2.6, turn=i * 90, gloss=0.8, name='mark', frame=at); a = math.radians(45 + 90 * i); put(drawn(lambda X, Y: length(X, Y) - 0.9, 2, 2, '#e6e6e6'), (-46.6 + math.cos(a) * 22.2, math.sin(a) * 22.2, 20), 1.3, gloss=0.8, name='mark', frame=at)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x - 16 - 0.10 * (y - 38), z + 11) - 4.7 + 0.06 * np.maximum(y - 38, 0), np.abs(y - 44) - 9), fine(np.maximum(vents(x, y, z, 42, 2.9, 1.1, 1), 3.3 - length(x - 16 - 0.10 * (y - 38), z + 11))), 0.2), (9, 34, -18), (25, 54, -4), 'sg_wire', 0.38, 220, at)
    for s in (-1, 1): 
        for p in ((s * 48, -44), (s * 60, 10)): knob('screw', (*p, -25.2), 3.2, 3.5, 'ge_deep', light=40, at=at)


def plug(): sg.plug9()
