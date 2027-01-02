"""
SNK Neo Geo AES (1990) and its arcade joystick. Console 325 x 237 x 60 mm, stick 280 x 190 x 95 mm.
Both tops straightened from Neo-Geo-AES-FL and Neo-Geo-AES-Controller-FL, the back from Neo-Geo-AES-BR (all Evan-Amos, public domain).
Approximate: heights along the wedge (+-3 mm), the stick's underside, the pattern of the pins.
"""
import functools
from kit import *
import sg

SETS = {'neogeo': dict(console=('neogeo_console', 0, 70, 0), pad=('neogeo_pad', -18, -190, 7), cam=(0, 40, 1.0), plug='neogeo_plug', port=(-59.5, -4.0, 14.5), out=((112, 97, -34), (0.15, 1, 0)), r=2.9, mt='ng_wire', via=[(150, -10), (60, 32), (-45, 20)])}
mat('ng_body', '#232325', 0.4, 0.045); mat('ng_low', '#1f1f21', 0.44, 0.045); mat('ng_deep', '#070708', 0.85); mat('ng_slot', '#141416', 0.5, 0.02); mat('ng_btn', '#3b3a45', 0.2, 0.0, 0.5); mat('ng_reset', '#45444f', 0.26, 0.0, 0.35); mat('ng_ball', '#17171c', 0.05, 0.0, 1.0); mat('ng_key', '#4a4953', 0.22, 0.0, 0.4); mat('ng_wire', '#19191b', 0.44, 0.01)
GOLD = '#b39a55'; WH = '#eceae6'
def lean(a, s=0.21):
    """An upright sign made slanting, as the makers printed it."""
    h, w = a.shape[:2]; n = int(h * s) + 1; o = np.zeros((h, w + n, 4), F); o[..., :3] = a[h // 2, w // 2, :3]
    c = a[a[..., 3] > 0.9]; o[..., :3] = c.mean(0)[:3] if len(c) else 1
    for j in range(h): k = int((h - 1 - j) * s); o[j, k:k + w] = np.where(a[j, :, 3:] > 0, a[j], o[j, k:k + w])
    return o
def snk(c): return art('w_SNK', colour=c)
def title(x, y, z, k=1.0, **q):
    """The gold name and its three lines."""
    t = lambda dy: dict(at=(x, y + dy * k, z + 8)); g = dict(gloss=0.45, **q)
    put(art('b_NeoGeo', colour=GOLD), wide=54 * k, name='name', **t(9.5), **g); put(lean(words('MAX 330 MEGA', 'interb' if 0 else 'helvb', WH, 1.0, -0.02)), wide=24.6 * k, name='line1', **t(-1.6), **g)
    put(words('PRO-GEAR SPEC', 'helv', WH, 1.1), wide=30.5 * k, name='line2', **t(-6.7), **g); put(words('ADVANCED ENTERTAINMENT SYSTEM', 'helv', WH, 1.1), wide=68 * k, name='line3', **t(-11.6), **g)


A0 = math.degrees(math.atan2(29.0, 204))
def Z(y): return np.where(y < 204, 27.0 + 29.0 * np.clip(y / 204, -0.05, 1), 56.0 + 2.0 * (y - 204) / 27)
def stad(x, y, c, w, r): return length(np.maximum(np.abs(x) - w, 0), y - c) - r


def console():
    def plan(x, y): a = np.abs(x); return both(a - 162.5, np.maximum(-y, y - 237), 5)
    def back(x): a = np.abs(x); return np.interp(a.ravel(), [0, 85, 100, 103, 170], [219.5, 219.5, 232, 232.5, 232.5]).reshape(a.shape).astype(F)
    def surf(x, y):
        z = Z(y); d = np.clip(-stad(x, y, 158, 92, 47), 0, 29); z = z - 10.0 * (1 - np.cos(np.pi * np.clip(d / 29, 0, 1))) / 2
        b = back(x); return z - 5.0 * np.clip((y - b) / 3.2, 0, 1)
    def body(x, y, z):
        a = np.abs(x); p = plan(x, y); t = surf(x, y); q = np.maximum(p + 3.0, 0); t = t - (3.0 - np.sqrt(np.maximum(9 - np.minimum(q, 3.0) ** 2, 0))); d = np.maximum(np.maximum(p, (z - t) * 0.96), 9.4 - z)
        # Long slot with its rounded ends, seams of the middle panel, the switch's panel, the cup round the reset key.
        d = cut(d, (length((a - 96) / 19.5, (y - 166) / 17.5, (z - 46) / 15.5) - 1) * 15.5, 1.0)
        d = cut(d, np.maximum(np.maximum(a - 97.5, np.abs(y - 166) - 17.5), 24 - z), 0.3)
        s = np.maximum(np.abs(a - 87.5) - 0.35, np.maximum(y - 209, 0 * x - 9)); s = np.minimum(s, np.maximum(np.abs(y - 208.7) - 0.3, a - 87.5)); s = np.minimum(s, np.maximum(np.abs(x + 106.5) - 0.3, y - 62)); k = (x + 157) * 0.55 + 62; s = np.minimum(s, np.maximum(np.abs(y - k) * 0.88 - 0.3, np.maximum(-157 - x, x + 128))); s = np.minimum(s, np.maximum(np.abs(x + 157) - 0.3, y - 62))
        inner = p + 1.0; d = cut(d, fine(np.maximum(s, np.minimum(t - 0.9 - z, -inner))), 0.05)
        r = length(x + 108, (y - 81) * 0.94); cup = np.maximum(r - 20.5 - 0.55 * (z - Z(y)), 24 - z); d = cut(d, np.maximum(cup, Z(y) - 6.5 - z), 1.6)
        # Cooling slots, the nine notches at each back corner.
        vy = np.minimum(np.minimum(np.abs(y - 234.0), np.abs(y - 229.4)), np.abs(y - 224.8)) - 0.95; out = 71 - (234 - y) * 0.85; vx = np.maximum(np.maximum(a - out, -np.abs(a - 25.3) + 1.9), 0 * x - 99); d = cut(d, fine(np.maximum(np.maximum(vy, vx), 46 - z)), 0.15)
        n = np.maximum(np.maximum(np.abs(np.mod(a - 107.5 + 2.9, 5.8) - 2.9) - 1.5, np.abs(a - 130.7) - 25.5), np.maximum(231.6 - y, np.maximum(y - 236.4, 51.0 - z))); d = cut(d, n, 0.2)
        return holes(x, y, z, d)
    def holes(x, y, z, d):
        a = np.abs(x)
        for cx in PX: d = cut(d, np.maximum(sg.dee(x - cx, z - 14.5, 27.5, 11.0, 2.6), y - 9), 0.4)
        d = cut(d, np.maximum(np.maximum(np.abs(np.maximum(a - 77.5 + 0.12 * (z - 14), np.abs(z - 15) - 10.0)) - 0.3, y - 0.55), z - 24), 0.1); d = cut(d, np.maximum(rounded2(x - 9, z - 11.6, 28, 2.8, 0.5), y - 6), 0.15); d = cut(d, np.maximum(length(x + 25.8, z - 11) - 3.4, y - 5), 0.2)
        d = cut(d, np.maximum(rounded2(x - 117.5, z - 7.6, 56, 5.2, 0.4), y - 20), 0.2); d = cut(d, np.maximum(rounded2(x + 129.5, z - 14.8, 34, 9.0, 0.6), y - 5), 0.2)
        # Behind: the sunk panel with its two sockets.
        d = cut(d, np.maximum(rounded2(x + 123, z - 21.5, 58, 33, 1.5), 236.3 - y), 0.15); d = cut(d, np.maximum(np.abs(x + 94.6) - 1.0, np.maximum(np.abs(z - 23) - 14, 233.5 - y)), 0.2); d = cut(d, np.maximum(length(x + 112.5, z - 21) - 8.6, 229 - y), 0.3); return cut(d, np.maximum(length(x + 141.5, z - 16) - 5.6, 229 - y), 0.3)
    PX = (-59.5, 59.5)
    Part('body', body, (-164, -2, 8), (164, 239, 62), 'ng_body', 0.75, 7600)
    def low(x, y, z): p = plan(x, y) + 1.6; d = both(p + np.maximum(4 - z, 0) * 0.8, np.maximum(1.0 - z, z - 9.1), 1.0); return holes(x, y, z, d)
    Part('low', low, (-164, -2, 0), (164, 239, 10.5), 'ng_low', 0.8, 1400); Part('seam', lambda x, y, z: np.maximum(holes(x, y, z, plan(x, y) + 2.3), np.abs(z - 9.25) - 0.5), (-162, 0, 8), (162, 237, 10.5), 'ng_deep', 0.8, 120)
    for sx in (-1, 1):
        for yy in (18, 218): knob('foot', (sx * 146, yy, 0.7), 6, 1.4, 'ng_low', e=0.2, light=36)
    # Inside the slot: sloping front lip, dark well, two long connectors and the three guides.
    block('well', (0, 166, 25), (196, 36, 2), 'ng_deep', 0.2, light=12)
    Part('lip', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 97.2, np.abs(y - 155.5) - 7.2), np.maximum(z - 41.5 + (y - 149) * 0.55, 26 - z)), (-98, 147, 25), (98, 164, 43), 'ng_slot', 0.5, 60)
    Part('flap', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 97.2, np.abs(y - 178.5) - 5.2), np.maximum(z - 40 - (y - 173) * 0.35, 26 - z)), (-98, 172, 25), (98, 185, 46), 'ng_slot', 0.5, 60)
    for cx in (-68, 0, 68): block('guide', (cx, 166, 33), (1.6, 34, 14), 'ng_slot', 0.3, light=24)
    for cy in (165, 170): block('rail', (0, cy, 28), (150, 2.4, 6), 'k_black', 0.3, light=24)
    # Reset key, switch, sockets, volume.
    M = pose((0, 0, 0), 0, A0); knob('reset', (-107, 80.5, Z(80.5) - 0.8), 10.6, 7.0, 'ng_reset', e=1.1, light=360, dish=0.9)
    block('swbed', (-129.5, 5.2, 14.8), (34, 1, 9), 'ng_deep', 0.1, light=12); Part('switch', lambda x, y, z: cut(box(x, y, z, (-127, 2.2, 14.8), (16, 5.5, 8.4), 0.5), fine(np.maximum(vents(x, y, z, -127, 2.6, 1.1), np.maximum(np.abs(x + 127) - 6.2, y + 0.1))), 0.1), (-136, -2, 9), (-118, 6, 20), 'ng_slot', 0.25, 120)
    for cx in PX:
        Part('shell', lambda x, y, z, cx=cx: np.maximum(np.maximum(sg.dee(x - cx, z - 14.5, 26.8, 10.3, 2.4), np.abs(y - 4) - 4.2), -np.maximum(sg.dee(x - cx, z - 14.5, 24.6, 8.1, 1.8), y - 7.5)), (cx - 15, -2, 8), (cx + 15, 9, 21), 'ng_slot', 0.25, 160)
        Part('tongue', lambda x, y, z, cx=cx: cut(both(sg.dee(x - cx, z - 14.5, 20.5, 5.0, 1.4), np.abs(y - 5) - 2.4, 0.2), fine(np.maximum(np.minimum(length(np.mod(x - cx + 1.3, 2.6) - 1.3, z - 15.9), length(np.mod(x - cx, 2.6) - 1.3, z - 13.1)) - 0.5, y - 4)), 0.05), (cx - 11, 2, 11), (cx + 11, 8, 18), 'k_black', 0.2, 60)
    knob('phones', (-25.8, 0.6, 11), 3.2, 2.2, 'k_steel', 1, 0.4, light=90); knob('phonehole', (-25.8, -0.45, 11), 1.8, 0.3, 'ng_deep', 1, 0.05, light=40); block('volbed', (9, 5, 11.6), (28, 1, 3), 'ng_deep', 0.1, light=12); block('vol', (17, 1.5, 11.6), (5.0, 5.0, 2.3), 'ng_slot', 0.3); block('volmark', (17, -1.0, 11.6), (0.8, 0.3, 2.1), 'k_white', 0.05, light=12); block('cardbed', (117.5, 18, 7.6), (57, 1, 6), 'ng_deep', 0.1, light=12)
    Part('av', lambda x, y, z: cut(both(length(x + 112.5, z - 21) - 7.4, np.abs(y - 232.5) - 2, 0.2), fine(np.maximum(functools.reduce(np.minimum, [length(x + 112.5 - 4.2 * math.cos(t), z - 21 - 4.2 * math.sin(t)) for t in np.radians(np.arange(8) * 45 + 22.5)] + [length(x + 112.5, z - 21)]) - 0.75, 233 - y)), 0.05), (-121, 229, 12), (-104, 236, 30), 'k_grey' if 0 else 'ng_low', 0.25, 140)
    knob('dcbed', (-141.5, 229.5, 16), 5.6, 1, 'ng_deep', 1, 0.1, light=40); knob('dcring', (-141.5, 231.5, 16), 4.4, 3.0, 'k_black', 1, 0.3, light=60); knob('dchole', (-141.5, 233.1, 16), 3.2, 0.3, 'ng_deep', 1, 0.05, light=40); knob('dcpin', (-141.5, 233.4, 16), 1.0, 2.4, 'k_steel', 1, 0.3, light=40)
    # Names and signs.
    title(0, 48.5, Z(48.5), lean=-A0); g = dict(gloss=0.45, lean=-A0)
    put(snk(WH), (-145.5, 223.5, 66), 24.5, gloss=0.45, name='maker', lean=-4)
    for t, x, y, w in (('RESET', -130.5, 53, 10.2), ('POWER', -128, 13.6, 12), ('ON-OFF', -128, 9.4, 13), ('MEMORY CARD IN', 126, 8.2, 31)): put(words(t, 'helv', WH, 1.05), (x, y, Z(y) + 8), w, name='word', **g)
    put(drawn(lambda x, y: np.maximum(np.abs(x) - (y + 1.6) * 0.62, np.abs(y) - 1.6), 4.2, 3.4, WH), (126, 4.0, Z(4) + 8), 4.0, name='arrow', **g)
    D = '#4b4b50'
    for t, x, z, w in (('CONTROLLER', -59.5, 7.3, 17), ('CONTROLLER', 59.5, 7.3, 17), ('1', -42, 14.5, 1.0), ('2', 41.5, 14.5, 1.7), ('PHONES', -25.8, 17.0, 11), ('VOLUME', 1.5, 15.9, 12)): put(words(t, 'helvb', D), (x, -8, z), w, 'front', gloss=0.35, name='word')
    for t, x, z, w in (('A/V OUT', -112.5, 32.4, 14), ('DC IN', -141.5, 25.5, 9)): put(words(t, 'helvb', D), (x, 245, z), w, 'back', gloss=0.35, name='word')


# ------------------------------------------------------------------------------------------------ the joystick
TB = math.degrees(math.atan2(33.0, 186.0))
BT = ((11.5, 99.0), (26.5, 125.0), (47.0, 145.0), (72.5, 158.5)); SX, SY = -64.0, 124.0


def pad():
    """The joystick lies in its own frame: x right, y up its face from the front edge, z out of the face; its foot is a wedge below."""
    c = math.cos(math.radians(TB)); s = math.sin(math.radians(TB)); ground = lambda y, z: z * c + y * s + 16.0        # height over the table
    def plan(x, y): return both(np.abs(x) - 140, np.maximum(-y, y - 189 - 7.0 * (1 - (x / 140) ** 2)), 5)
    path = np.array(curve([BT[0], BT[1], BT[2], BT[3]], 60, closed=False))
    def trough(x, y): return functools.reduce(np.minimum, [length(x - a + 0.6, y - b - 1.2) for a, b in path[::3]])
    def lid(x, y, z):
        p = plan(x, y); q = np.maximum(p + 3.5, 0); t = -(3.5 - np.sqrt(np.maximum(12.25 - np.minimum(q, 3.5) ** 2, 0))); r = length((x - SX) / 35.5, (y - SY - 4) / 38.0); t = t - 6.5 * (1 - np.clip(r, 0, 1) ** 2.2); d = np.maximum(np.maximum(p, (z - t) * 0.96), -10.5 - z)
        tr = trough(x, y) - 18.3; d = cut(d, np.maximum(tr - 0.35 * np.minimum(z, 0) * 0, -5.5 - z + np.maximum(tr + 5, 0) * 0.55), 1.4)
        for bx, by in BT: d = cut(d, np.maximum(length(x - bx, y - by) - 12.4, -9.6 - z), 0.3)
        for kx in (-28.5, 7.0): d = cut(d, np.maximum(rounded2(x - kx, y - 181.5, 17.5, 10.0, 5), -6 - z), 0.6)
        return cut(d, np.maximum(length(x - SX, y - SY) - 6.2, -9.8 - z), 0.5)
    Part('lid', lid, (-142, -2, -11.5), (142, 198, 1.5), 'ng_body', 0.75, 6800)
    def foot(x, y, z): p = plan(x, y) + 2.8 + np.maximum(-z - 11, 0) * 0.07; return both(p, np.maximum(1.0 - ground(y, z), z + 10.4), 1.6)
    Part('foot', foot, (-140, 0, -49), (140, 196, -9.5), 'ng_low', 1.0, 900)
    for sx in (-1, 1):
        for yy in (14, 176): y0 = yy; Part('pads', lambda x, y, z, sx=sx, y0=y0: np.maximum(length(x - sx * 122, y - y0) - 7, np.abs(ground(y, z) - 0.7) - 0.7), (sx * 122 - 8, y0 - 8, -16 / c - y0 * s / c - 6), (sx * 122 + 8, y0 + 8, -16 / c - y0 * s / c + 6), 'ng_deep', 0.5, 40)
    # Ball top, shaft, four wide keys, two small ones.
    knob('shaft', (SX, SY, 7), 4.6, 32, 'ng_ball', e=0.3, light=160); Part('ball', lambda x, y, z: np.minimum(length(x - SX, y - SY, z - 31.5) - 14.8, both(length(x - SX, y - SY) - 6.3, np.abs(z - 16.9) - 1.8, 0.8)), (SX - 16, SY - 16, 14), (SX + 16, SY + 16, 47), 'ng_ball', 0.5, 1400)
    for bx, by in BT: knob('button', (bx, by, -2.2), 11.6, 11.0, 'ng_btn', e=1.3, light=420, dish=-0.7)
    for kx in (-28.5, 7.0): Part('key', lambda x, y, z, kx=kx: both(rounded2(x - kx, y - 181.5, 15.6, 8.2, 4.1), np.maximum(z - 1.8 + 0.035 * (y - 181.5) ** 2, -7 - z), 0.9), (kx - 9, 176, -7.5), (kx + 9, 187, 3), 'ng_key', 0.35, 220)
    title(-1.5, 28.2, 0, 0.765); g = dict(gloss=0.45); put(snk(WH), (-124.5, 181.5, 8), 22.5, name='maker', **g)
    for t, x, y, w in (('SELECT', -30, 173.2, 9.6), ('START', 7, 173.2, 9.4), ('PAD A', -16, 107.5, 8.6), ('PAD B', -4.5, 136, 8.8), ('PAD C', 14.8, 160, 9), ('PAD D', 42.5, 177, 9.2)): put(words(t, 'helv', WH, 1.05), (x, y, 8), w, name='word', **g)
    Part('boot', lambda x, y, z: cut(both(length(x - 112, z + 34) - 4.4 + 0.10 * np.maximum(y - 190, 0), np.abs(y - 196) - 9, 0.5), fine(np.maximum(vents(x, y, z, 194, 3, 1.1, 1), 3.2 - length(x - 112, z + 34))), 0.15), (106, 186, -40), (118, 206, -28), 'ng_wire', 0.35, 200)


def plug():
    """The broad flat fifteen-pin plug."""
    Part('metal', lambda x, y, z: np.maximum(sg.dee(x, z, 24.2, 7.9, 2.0), np.abs(y - 2) - 5), (-13, -4, -5), (13, 8, 5), 'k_steel', 0.4, 70)
    def grip(x, y, z): w = np.interp(np.asarray(y, F).ravel(), [-44, -36, -28, -10, 0], [7.0, 9.0, 17.0, 19.0, 19.0]).reshape(np.shape(y)).astype(F); a = both(both(np.abs(x) - w, np.abs(z) - np.minimum(w * 0.8, 7.0), 1.8), np.abs(y + 22) - 21, 1.0); return cut(a, np.maximum(vents(x, y, z, -18, 3.2, 1.3, 1), np.maximum(np.abs(y + 17) - 9, w - 0.9 - np.abs(x))), 0.2)
    Part('grip', grip, (-20, -44, -8), (20, 0, 8), 'ng_wire', 0.5, 420)
    Part('boot', lambda x, y, z: cut(both(length(x, z) - 5.0 + 0.10 * np.maximum(-y - 42, 0), np.abs(y + 50) - 9, 0.4), fine(np.maximum(vents(x, y, z, -45, 3, 1.1, 1), 3.4 - length(x, z))), 0.15), (-6, -60, -6), (6, -40, 6), 'ng_wire', 0.35, 240)
