"""
Atari 2600 with four switches and the wood front (1980) and its CX40 joystick. 346 x 232 x 89 mm.
Measured by solving the camera of Atari-2600-Wood-4Sw-Set (Evan-Amos, public domain); the back after Atari-2600-Woody-BR. The stick: Atari-2600-Joystick, 95 x 95 x 114 mm.
"""
from kit import *
import sg
import atari

SETS = {'atari2600': dict(console=('atari2600_console', -45, 75, 18), pad=('atari2600_pad', 95, -110, -18), cam=(-4, 36, 1.0), plug='atari2600_plug', port=(85, 214, 83.5), out=((-20, 50, -24), (0, 0.7, 0.7)), r=2.6, mt='at_wire', back=True, via=[(130, 250), (190, 190), (160, 40)])}
mat('at_body', '#1f1f20', 0.50, 0.13); mat('at_tray', '#242425', 0.50, 0.14); mat('at_plate', '#1a1a1b', 0.44, 0.03); mat('at_deep', '#070708', 0.85); mat('at_steel', '#b9babd', 0.26, 0.01, 0, 0.9); mat('at_wood', '#5b3a22', 0.5, 0.02); mat('at_wire', '#171718', 0.5); mat('at_soft', '#161617', 0.42, 0.02); mat('at_red', '#e8432a', 0.34, 0.02, 0.2); mat('at_stick', '#1a1a1b', 0.36, 0.04)
OR = (236, 138, 66, 255); RD = (196, 62, 72, 255); IV = (238, 236, 228, 255)
KP = (89 - 53.1) / (179.4 - 135.1); CP = math.cos(math.atan(KP)); SP = math.sin(math.atan(KP)); LP = math.degrees(math.atan(KP)); KD = 14.0 / 119.3


def chamfer(y): return 34.0 + (y - 1.5) * 0.36
def deck(y): return 39.1 + (y - 15.8) * KD
def panel(y): return 53.1 + (y - 135.1) * KP
def cheek(y): return 34.8 + y * 0.1297


def console():
    HW = lambda z: 163 + 0.14 * z                                     # the tray's sides lean out
    def tray(x, y, z):
        r = 9.0; a = np.abs(x) - 163 - 0.14 * z; q = length(np.maximum(a + r, 0), np.maximum(3.0 + 0.4 * np.maximum(y - 200, 0) - z + r, 0)) + np.minimum(np.maximum(a + r, 3.0 + 0.4 * np.maximum(y - 200, 0) - z + r), 0) - r; o = np.maximum(np.maximum(q, np.maximum(-y, y - 232)), (z - cheek(y)) * 0.99); i = np.maximum(np.maximum(np.abs(x) - 159.5 - 0.14 * z, y - 229.0), 7.0 - z); return cut(cut(o, i, 0.3), np.maximum(np.abs(x - 78) - 0.3, 231.3 - y), 0.1)
    Part('tray', tray, (-176, -1, 2), (176, 233, 67), 'at_tray', 0.7, 1300)
    def prof(y, z):
        return np.maximum(np.maximum(np.maximum((z - chamfer(y)) * 0.94, np.minimum((z - deck(y)) * 0.99, (z - panel(y)) * CP)), z - 89), np.maximum(1.8 - y, np.maximum(np.maximum((z - 89 + (y - 188) * 0.5) * 0.894, (z - 83 + (y - 200)) * 0.7071), y - 228.4)))
    def side(x, y, z): hi = np.maximum(z - deck(y), 0); return np.abs(x) - 165 + 0.26 * hi * (y > 133)
    def body(x, y, z):
        a = both(side(x, y, z), np.maximum(prof(y, z), 7.5 - z), 0.7)
        g = np.abs(np.mod(y - 21.2, 8.05) - 4.02) - 2.75; g = np.maximum(-g, np.maximum(17.5 - y, y - 130.5)); a = cut(a, np.maximum(g, deck(y) - 2.6 - z), 0.35)                 # fourteen ribs
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 157 + 0.15 * (y - 141), np.abs(y - 157) - 15.4), (panel(y) - z) * CP - 1.3), 0.15)
        v = (y - 153.8) / CP; a = cut(a, np.maximum(rounded2(x, v, 85, 21.5, 2.5), (panel(y) - z) * CP - 12), 0.5)
        for cx in (-98, -66, 67.6, 99.8): a = cut(a, np.maximum(rounded2(x - cx, (y - 153.5) / CP, 7.4, 21.0, 3.7), (panel(y) - z) * CP - 8), 0.4)
        V = (y - 200 - z + 83) * 0.7071; H = (y - 200 + z - 83) * 0.7071                 # down the back slope, and out of it
        for cx in (-71, 85): a = cut(a, np.maximum(rounded2(x - cx, V - 11, 25.5, 16.5, 2.5), -11 - H), 0.3)
        for cx, w in ((-21.5, 17), (36.5, 17), (119, 19)): a = cut(a, np.maximum(rounded2(x - cx, V - 9.5, w, 8.2, 1.0), -7 - H), 0.3)
        a = cut(a, np.maximum(rounded2(x - 8.5, V - 10, 8.0, 10, 1.0), -7 - H), 0.3); return cut(a, np.maximum(np.abs(y - 179.2) - 0.35, 88.2 - z), 0.1)
    Part('body', body, (-168, 0, 7), (168, 232, 90), 'at_body', 0.7, 5200)
    def onp(x, y, h=6.0): return (x, y - h * SP, panel(y) + h * CP)
    def vv(y): return (y - 156.9) / CP
    def paint(p):
        f = lambda s: [(-157.6 + s, vv(140.9) + s), (157.6 - s, vv(140.9) + s), (151.5 - s, vv(173.3) - s), (-151.5 + s, vv(173.3) - s)]
        q = f(0); p.line(q + q[:2], OR, 0.9); J = lambda t, x, y, w, c, font='jost': p.sign(words(t, font, '#%02x%02x%02x' % c[:3]), x, vv(y), w)
        J('POWER', -98.0, 168.1, 15.5, RD); J('ON', -108.9, 160.2, 6.2, RD); J('OFF', -109.9, 147.6, 8.4, RD); J('TV TYPE', -65.0, 168.1, 17, OR); J('COLOR', -80.6, 160.4, 15, OR); J('B•W', -77.9, 147.4, 9.5, OR)
        J('VIDEO COMPUTER SYSTEM', -1.2, 168.0, 85, IV, 'jostb'); J('TM', 43.6, 169.0, 2.6, IV)
        for cx, b in ((66.8, 'SELECT'), (99, 'RESET')): J('GAME', cx, 169.8, 13.0, OR); J(b, cx, 165.9, 15.6 if len(b) > 5 else 13.2, OR)
        for cx in (77.6, 109.8):
            for i in range(5): p.line([(cx - 1.6, vv(160.2 - i * 2.05)), (cx + 1.6, vv(160.2 - i * 2.05))], OR, 0.45)
            p.poly([(cx - 1.7, vv(151.6)), (cx + 1.7, vv(151.6)), (cx, vv(147.0))], OR)
        p.box(0, vv(153.8), 86, 22.4, (0, 0, 0, 0), None, 0, 3)
        for cx in (-98, -66, 67.6, 99.8): p.box(cx, vv(153.5), 8.2, 21.8, (0, 0, 0, 0), None, 0, 4)
    put(canvas(318, 44, paint), onp(0, 156.9), 318, lean=-LP, gloss=0.5, name='panel')
    # Inside: the cartridge slot, its dust doors and two springs; the four toggles of brushed aluminium.
    def flat(x, y, z): return x, (y - 153.8) * CP + (z - panel(153.8)) * SP, (z - panel(153.8)) * CP - (y - 153.8) * SP
    def doors(x, y, z): X, Y, Z = flat(x, y, z); a = both(rounded2(X, Y + 0.6, 75, 14.5, 1.0), np.abs(Z + 7.6) - 1.6, 0.4); a = cut(a, np.maximum(np.abs(Y + 0.6) - 0.5, -7.2 - Z), 0.2); return union(a, np.maximum(np.maximum(np.abs(np.abs(X) - 25) - 6, np.abs(Y + 0.6) - 1.7), np.abs(Z + 5.7) - 0.8), 0.4)
    Part('doors', doors, (-40, 142, 46), (40, 166, 70), 'at_soft', 0.45, 360); Part('slotbed', lambda x, y, z: np.maximum(rounded2(x, flat(x, y, z)[1], 84, 20.5, 2), np.abs(flat(x, y, z)[2] + 10.6) - 0.8), (-44, 140, 40), (44, 172, 66), 'at_deep', 0.7, 60)
    for cx, on_ in ((-98, 1), (-66, 1), (67.6, 1), (99.8, 1)):
        Part('swbed', lambda x, y, z, cx=cx: np.maximum(rounded2(x - cx, flat(x, y, z)[1], 7.2, 20.8, 3.6), np.abs(flat(x, y, z)[2] + 7.0) - 0.6), (cx - 5, 140, 44), (cx + 5, 168, 72), 'at_deep', 0.5, 40)
        def lever(x, y, z, cx=cx):
            X, Y, Z = flat(x, y, z); Y = Y - 1.5 - 0.16 * Z; return both(length(X - cx, Y) - 2.15, np.maximum(Z - 13.5, -8 - Z), 0.5)
        Part('toggle', lever, (cx - 3, 138, 48), (cx + 3, 172, 90), 'at_steel', 0.3, 130)
    # The wood front: one printed strip over the face, one over the sloping edge.
    Part('wood', lambda x, y, z: both(np.maximum(np.abs(x) - 163.5 - 0.05 * (z - 20), np.maximum((z - chamfer(y)) * 0.94 - 0.35, (z - np.maximum(deck(y), 0) * 1.0 - 90))), np.maximum(np.maximum(1.2 - y, y - 15.2), 8.2 - z), 0.5), (-166, 0, 7.5), (166, 16, 41), 'at_wood', 0.5, 420)
    lo = '#3d2616'
    def face(p): p.sign(wood(327, 25.4, lo, '#7a5130', 3), 0, 0, 327); p.sign(atari.emblem('#f2efe6'), 134.7, 4.9, 18.6); p.sign(atari.name('#f2efe6'), 134.4, -7.2, 18.4); p.sign(words('®', 'jost', '#f2efe6'), 145.2, -5.8, 1.7)
    put(canvas(327, 25.4, face), (0, -6, 20.9), 327, 'front', gloss=0.5, name='grain')
    c = math.atan(0.36); put(wood(327.5, 13.6, '#64431f', '#9a6c3a', 8), (0, 8.6 - 6 * math.sin(c), chamfer(8.6) + 6 * math.cos(c)), 327.5, lean=-math.degrees(c), gloss=0.5, name='grain')
    # Ridge: the raised legends, read from the front; under them the slope with its sockets and sliding switches.
    q = math.atan(0.5)
    for w_, x, w in (('RIGHT\nCONTROLLER', -71, 24), ('DIFFICULTY\nB      A', -21.5, 21), ('POWER', 8.5, 12), ('DIFFICULTY\nB      A', 36.5, 21), ('LEFT\nCONTROLLER', 85, 24), ('CHANNEL\n2 - 3', 119, 16)): put(words(w_, 'jost', '#2a2a2b', 1.05), (x, 194 + 8 * math.sin(q), 86 + 8 * math.cos(q)), w, lean=math.degrees(q), how='raised', deep=0.35, gloss=0.5, name='word')
    SL = pose((0, 200, 83), tip=-45)
    for cx in (-71, 85):
        block('sockbed', (cx, 11, -10.6), (25, 16, 0.8), 'at_deep', 0.2, at=SL); Part('sockwall', lambda x, y, z, cx=cx: cut(np.maximum(sg.dee(x - cx, 11 - y, 24, 14, 3), np.abs(z + 5.2) - 5.6), np.maximum(sg.dee(x - cx, 11 - y, 20.5, 10.6, 2.6), -99), 0.2), (cx - 14, 2, -12), (cx + 14, 20, 2), 'at_soft', 0.35, 240, SL)
        for row, n, v in ((0, 5, 9.5), (1, 4, 12.5)):
            for i in range(n): knob('pin', (cx + (i - (n - 1) / 2) * 2.77, v, -7.5), 0.55, 5.0, 'k_steel', 2, 0.2, 0.2, 24, SL)
    for cx, o in ((-21.5, 2.5), (36.5, 2.5), (119, 1)): block('slide', (cx + o, 9.5, -3.2), (6.5, 6.5, 6), 'at_soft', 0.6, at=SL); block('slidebed', (cx, 9.5, -6.7), (18, 8, 0.6), 'at_deep', 0.1, at=SL)
    knob('dc', (8.5, 10.5, -3.5), 3.5, 6, 'k_steel', e=0.3, light=70, at=SL); knob('dchole', (8.5, 10.5, -0.45), 2.3, 0.4, 'at_deep', e=0.1, light=30, at=SL)
    Part('tvlead', lambda x, y, z: np.maximum(length(x - 133, z - 20) - 2.4, np.abs(y - 233) - 5), (130, 227, 17), (136, 239, 23), 'at_wire', 0.4, 60)
    for s in (-1, 1):
        for y in (22, 212): knob('foot', (s * 138, y, 1.6 + (y > 99) * 2.4), 8, 3.2 + (y > 99) * 4.8, 'k_rubber', light=60)


def pad(at=None):
    """Its face lies flat at z 0; the stick stands 76 mm over it."""
    def base(x, y, z): return rounded2(x, y, 95, 95, 9.5) + np.where(z < -24.5, 1.1 + 0.03 * (-24.5 - z), np.where(z < -7.6, 0.4, 0.0))
    C = -2.0
    def box_(x, y, z):
        a = both(base(x, y, z), np.maximum(z, -36.5 - z), 3.2); a = cut(a, np.maximum(np.abs(z + 7.4) - 0.45, -(rounded2(x, y, 95, 95, 9.5) + 1.3)), 0.15)
        r = length(x, y - C); tear = np.minimum(r - 36.0, np.maximum(length(x + 31.5, y - 31.5) - 11.0, -99)); u = (x + y - C) * 0.7071; v = (-x + y - C) * 0.7071; neck = np.maximum(np.abs(u) - 11.0, np.maximum(-v, v - 42)); a = cut(a, np.maximum(np.minimum(tear, neck), -0.9 - z), 0.25)
        a = cut(a, np.maximum(r - 26.5, -3.2 - z), 0.4); return cut(a, np.maximum(length(x + 31.5, y - 31.5) - 9.0, -4 - z), 0.3)
    Part('base', box_, (-49, -49, -37), (49, 49, 1), 'at_body', 0.55, 1300, at)
    def boot(x, y, z): r = length(x, y - C); t = 9.6 - 0.50 * np.maximum(r - 9, 0) + 1.5 * np.cos((r - 13.2) * 2 * math.pi / 5.6) * (r > 9); return both(r - 26.2, np.maximum(z - t, -3.6 - z), 0.5)
    Part('boot', boot, (-28, -30, -4), (28, 26, 13), 'at_soft', 0.4, 1100, at)
    def octa(x, y, r): a = np.abs(x); b = np.abs(y); return np.maximum(np.maximum(a, b), (a + b) * 0.7071) - r
    def stick(x, y, z): h = np.clip((z - 4) / 72, 0, 1); d = octa(x, y - C, 9.3 - 1.0 * h) ; a = both(d, np.maximum(z - 76, 1 - z), 1.0); return union(a, both(length(x, y - C) - 11.5, np.abs(z - 7.6) - 4.0, 1.0), 1.0)
    Part('stick', stick, (-13, -15, 0), (13, 11, 77), 'at_stick', 0.45, 620, at)
    knob('fire', (-31.5, 31.5, 0.3), 8.3, 7.0, 'at_red', e=1.4, light=280, at=at, dish=0.5)
    def paint(p):
        for i in range(44):
            a = math.pi * 2 * i / 44; r = 31.3
            if abs(math.atan2(math.sin(a - math.pi / 2), math.cos(a - math.pi / 2))) < 0.22 or min(abs(math.atan2(math.sin(a - q), math.cos(a - q))) for q in (0, math.pi, -math.pi / 2)) < 0.10: continue
            d = 0.052; p.line([(r * math.cos(a - d), r * math.sin(a - d)), (r * math.cos(a + d), r * math.sin(a + d))], OR, 0.95)
        for q in (0, math.pi, -math.pi / 2): c, s = math.cos(q), math.sin(q); p.poly([((33.2) * c, 33.2 * s), (29.2 * c - 3.4 * s, 29.2 * s + 3.4 * c), (30.6 * c, 30.6 * s), (29.2 * c + 3.4 * s, 29.2 * s - 3.4 * c)], OR)
        p.sign(words('TOP', 'jost', '#ec8a42'), 0, 31.3, 9.6)
    put(canvas(70, 70, paint), (0, C, 20), 70, gloss=0.5, name='ring', frame=at)
    Part('relief', lambda x, y, z: np.maximum(length(x + 20, z + 24) - 4.6, np.abs(y - 49) - 2.2), (-26, 46, -30), (-14, 52, -18), 'at_wire', 0.4, 60, at)


def plug():
    """The joystick's plain nine-pin plug: a flat block with a waist, its lead straight out behind."""
    def grip(x, y, z): w = np.interp(np.asarray(y, F).ravel(), [-36, -30, -24, -12, 2], [6.5, 9.0, 13.2, 15.6, 15.6]).reshape(np.shape(y)).astype(F); a = both(both(np.abs(x) - w, np.abs(z) - 7.2, 1.2), np.abs(y + 16.5) - 17.5, 0.8); return cut(a, np.maximum(rounded2(x, y + 13, 20, 12, 1.5), 6.5 - z), 0.3)
    Part('grip', grip, (-17, -36, -8), (17, 2, 8), 'at_soft', 0.42, 320); Part('boot', lambda x, y, z: np.maximum(length(x, z) - 3.6, np.abs(y + 38) - 5), (-5, -44, -5), (5, -32, 5), 'at_wire', 0.38, 80)
