"""
GCE Vectrex (1982, model 3000) and its control panel. Two cameras were solved together from GCE-Vectrex-Bare-FL and -BR, the panel's from GCE-Vectrex-Controller-FL and -FR, the bay under the screen from Vectrex-Console-Set
(all Evan-Amos, public domain / CC BY-SA). Scale: depth 292 mm as measured by the Computer History Museum (241 x 381 x 292); the photos then give 232-248 x 366, so every other length is good to about 3 %.
Approximate: the underside, the cartridge slot's inside, how deep the hollow on the left of the bay is, the small print's size. The name is the real lettering of 1982, traced from the straightened photos of the panel.
"""
from kit import *

SETS = {'vectrex': dict(console=('vectrex_console', 45, 20, 16), pad=('vectrex_pad', -95, -215, 12), cam=(-2, 24, 1.0), plug='vectrex_plug', port=(81.0, 52.0, 61.0), mouth=(-25, -13, 0), way=(-1, 0, 0), out=((9.4, 73, 14), (0, 1, 0)), r=2.1, mt='vx_wire', via=[('c', 30, 18, 20), ('c', -45, 10, 6), (-120, -95)], coil=(22, 7.0, 0.16, 0.86))}
mat('vx_body', '#3a3a3d', 0.52, 0.05); mat('vx_cap', '#414144', 0.5, 0.05); mat('vx_hood', '#353538', 0.55, 0.05); mat('vx_bay', '#2b2b2e', 0.34, 0.03, 0.2); mat('vx_deep', '#070708', 0.85); mat('vx_gloss', '#151516', 0.16, 0.0, 0.6); mat('vx_tube', '#a6a89e', 0.10, 0.0, 0.9)
mat('vx_knob', '#2c2c2e', 0.3, 0.01, 0.2); mat('vx_wire', '#1a1a1c', 0.4, 0.01); mat('vx_panel', '#29292b', 0.5, 0.025); mat('vx_pad', '#353538', 0.42, 0.04); mat('vx_btn', '#232326', 0.14, 0.0, 0.7); mat('vx_metal', '#c3beb2', 0.3, 0.02, 0.0, 0.85); mat('vx_foot', '#39393b', 0.8)
SILVER, PALE, WHITE = '#b6c3c4', '#dfe5e5', '#eef1f0'


def _seg(x, y, a, b): dx, dy = b[0] - a[0], b[1] - a[1]; k = np.clip(((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy), 0, 1); return length(x - a[0] - k * dx, y - a[1] - k * dy)
def _poly(x, y, p):
    d = np.full_like(x, 1e9); s = np.ones_like(x)
    for i in range(len(p)):
        a, b = p[i], p[i - 1]; d = np.minimum(d, _seg(x, y, a, b)); c = (y >= a[1], y < b[1], (b[0] - a[0]) * (y - a[1]) > (b[1] - a[1]) * (x - a[0])); s = np.where((c[0] & c[1] & c[2]) | (~c[0] & ~c[1] & ~c[2]), -s, s)
    return s * d
def _name(part):
    """The lettering of 1982 in the traced picture's own dots (40 to a millimetre on the panel): part 0 the big V, 1 the rest."""
    def f(x, y):
        x = (x + 0.5) * 1660 + 97; y = 272 - y * 1660
        if part == 0: return np.maximum(_poly(x, y, [(103, 169), (630, 169), (372, 474)]), 10.5 - _seg(x, y, (497, 153), (343, 327)))
        def e(cx):
            n = (-.755, -.656); line = (x - cx - 7) * n[0] + (y - 392) * n[1]; eye = np.maximum(length(x - cx + 2, y - 363) - 27, 25 - line)
            return np.maximum(np.maximum(length(x - cx, y - 365) - 115, 9.5 - _seg(x, y, (cx + 7, 392), (cx + 110, 273))), -eye)
        c = np.maximum(np.maximum(length(x - 885, y - 365) - 115, 26 - length(x - 888, y - 364)), 11 - _seg(x, y, (890, 362), (995, 248)))
        t = np.maximum(_poly(x, y, [(1077, 66), (1088, 178), (1195, 181), (1133, 259), (1090, 259), (1090, 474), (1012, 474), (1012, 259), (918, 259)]), 7.5 - _seg(x, y, (1040, 214), (980, 284)))
        r = np.maximum(_poly(x, y, [(1130, 262), (1322, 262), (1256, 338), (1210, 338), (1210, 474), (1130, 474)]), 8 - _seg(x, y, (1167, 325), (1235, 246)))
        k = _poly(x, y, [(1472, 262), (1742, 262), (1660, 370), (1753, 477), (1470, 477), (1558, 370)]); k = np.maximum(np.maximum(k, 8 - _seg(x, y, (1590, 327), (1660, 246))), 8 - _seg(x, y, (1628, 410), (1560, 490))); k = np.maximum(k, 125 - length(x - 1390, y - 365))
        return np.minimum.reduce([e(645), c, t, r, e(1390), k])
    return f
def name(v=PALE, rest=SILVER):
    """[1] wide, 0.253 high; the two colours of the panel, or one."""
    a = drawn(_name(0), 1, 0.253, v, 1400); b = drawn(_name(1), 1, 0.253, rest, 1400); o = b.copy(); k = a[..., 3:4]; o[..., :3] = np.where(k > 0.01, a[..., :3], b[..., :3]); o[..., 3] = np.maximum(a[..., 3], b[..., 3]); return o
def gce(c): return words('GCE', 'helvb', c, 1.75, 0.02)


def L(z): return 20.7 * (z - 96.7) / 240.0                  # the front leans back
def half(y): return 116.2 + 0.058 * np.clip(y, 0, 133)
LEG = Flat([(8, 112), (8, 38), (12, 26), (22, 18.5), (40, 16.5), (133, 9), (133, 112)]); PITCH = 6.15
LEAN = math.degrees(math.atan2(20.7, 240))


def console():
    def hood(x, y, z):
        a = np.abs(x); prof = both(both((L(z) - y) * 0.996, 96.7 - 0.0757 * y - z, 3.0), z - 336.4 - 0.049 * (y - 20.7), 2.0); d = np.maximum(both(a - half(y), prof, 5.0), y - 132.0)
        leg = np.maximum(both(both(a - half(y) + 1.0, 100.5 - a, 3.5), LEG(y, z), 2.5), y - 132.0); d = union(d, leg, 0.5)
        tongue = np.maximum(both(rounded2(y - 149, z - 215.5, 46, 249, 9), a - 124.0, 1.2), 116 - a); d = np.minimum(d, np.maximum(tongue, 131.8 - y))
        # Deep inside the hood: walls that run together towards the tube's frame.
        q = y - L(z); k = np.clip(q / 44.0, -0.1, 1.0); o = both(a - 105.0 + 20.6 * k, np.maximum(z - 324.5 + 9.0 * k, 107.0 + 1.5 * k - z), 11.0); d = cut(d, np.maximum(o, q - 44.0), 1.6)
        g = tubeshape(x, z, 0); j = np.clip((q - 44) / 7.0, 0, 1); rect = both(a - 79.3, np.maximum(z - 313.0, 110.5 - z), 7.0); d = cut(d, np.maximum(rect * (1 - j) + (g - 0.6) * j, q - 75), 0.5)
        d = cut(d, fine(np.maximum(np.abs(rounded2(x, z - 211.7, 161.0, 203.5, 9)) - 0.5, q - 46.0)), 0.05)
        for cx in (-50.5, 54.0): d = cut(d, fine(np.maximum(np.maximum(np.abs(length(x - cx, z - 98.5) - 17.5) - 0.6, 109.6 - z), np.abs(q - 46) - 6)), 0.05)
        # The bay below it, the cartridge's mouth in the right side.
        d = cut(d, np.maximum(np.maximum(a - 100.0, np.abs(y - 60) - 74), np.maximum(z - 91.0, 2 - z)), 0.5)
        return slot(x, y, z, d)
    def slot(x, y, z, d):
        tilt = 0.05 * (y - 125.8); f = rounded2(y - 125.8, z - 56.0 + tilt, 93.5, 41.5, 5.0); i = rounded2(y - 125.8, z - 56.0 + tilt, 85.0, 33.0, 3.0)
        d = union(d, np.maximum(f, np.abs(x - 117.5) - 7.6), 0.8); return cut(d, np.maximum(i, 70 - x), 1.2)
    Part('hood', hood, (-130, -3, 5), (130, 176, 346), 'vx_body', 1.0, 8200)
    def shell(x, y, z):
        a = np.abs(x); top = 360.6 + 0.034 * (np.minimum(y, 132) - 32) - 0.07 * np.maximum(y - 132, 0); cap = both(both(31.0 - y, z - top, 17.0), 338.0 + 0.049 * (y - 20.7) - z, 0.8); cap = both(cap, a - 114.4 - 0.038 * y, 7.0); cap = np.maximum(cap, y - 131.9)
        rear = both(both(both(y - 193.0, z - top, 14.0), 10.0 - z, 6.0), a - 120.6, 8.0); rear = np.maximum(rear, 133.2 - y); d = np.minimum(cap, rear)
        # The strip with the name, the carrying hollow behind, holes beside the hump.
        d = cut(d, np.maximum(rounded2(x + 3.0, z - 341.6, 214.5, 9.4, 0.8), y - 31.9), 0.25)
        d = cut(d, np.maximum(rounded2(x, z - 328.5, 209, 33, 16.4), 146 - y), 2.2)
        for cx in (-104.2, -109.8):
            for z0, z1 in ((139, 155), (116, 130), (73, 85.5), (55, 67.5), (37, 49.5)): d = cut(d, fine(np.maximum(rounded2(x - cx, z - (z0 + z1) / 2, 2.3, z1 - z0, 1.1), 186 - y)), 0.1)
        d = cut(d, np.maximum(length(x + 102.8, z - 25.5) - 4.6, 180 - y), 0.3); return slot(x, y, z, d)
    Part('shell', shell, (-126, 28, 8), (130, 196, 366), 'vx_cap', 1.0, 6400); Part('joint', lambda x, y, z: np.maximum(np.maximum(both(np.abs(x) - 118.4, z - 361.5, 7), 12 - z), np.abs(y - 132.6) - 1.0), (-122, 130, 10), (122, 135, 364), 'vx_deep', 1.0, 260)
    block('gap', (0, 80, 338.0), (225, 104, 5), 'vx_deep', 1.0, light=60)
    def hump(x, y, z):
        a = np.abs(x); d = both(both(a - 103.8 + 0.283 * (y - 200), z - 316.8 + 0.333 * (y - 200), 3.0), y - 292.4, 7.0); d = np.maximum(both(d, 15.8 - z + 0.06 * np.maximum(y - 240, 0), 5.0), 190 - y)
        s = np.maximum(np.abs(np.mod(x + 1.4 + PITCH / 2, PITCH) - PITCH / 2) - 1.45, np.abs(x + 1.4) - 11.55 * PITCH); hole = length(x + 24.4, z - 48.7)
        up = np.maximum(s, np.maximum(263 - z, 281.5 - y + 0.2 * np.abs(z - 285)))
        low = np.maximum(np.maximum(s, 282 - y), np.maximum(z - 87, np.where(np.abs(x + 24.4) < 13.0, 59.0, 38.0) - z)); d = cut(d, np.minimum(up, low), 0.35)
        for x0 in (50.4, -65.0):
            m = np.maximum(np.abs(np.mod(x - x0 + PITCH / 2, PITCH) - PITCH / 2) - 1.45, np.abs(x - x0 - 1.5 * PITCH) - 2 * PITCH); d = cut(d, np.maximum(np.maximum(m, 283 - y), np.abs(z - 180.5) - 24.5), 0.3)
            d = np.minimum(d, np.maximum(np.maximum(np.minimum(np.abs(z - 190.5), np.abs(z - 171)) - 1.0, np.abs(x - x0 - 1.5 * PITCH) - 2 * PITCH + 1), np.abs(y - 286) - 4.5))
        q = length(x - 51, z - 236); d = cut(d, np.maximum(q - 18.5 + 0.12 * (292 - y), 274 - y), 1.0); d = cut(d, fine(np.maximum(np.abs(hole - 10.5) - 0.4, 291.7 - y)), 0.05); d = cut(d, np.maximum(hole - 2.6, 284 - y), 0.5)
        return cut(d, np.maximum(np.abs(rounded2(x + 0.5, z - 147, 91, 110, 1)) - 0.25, 292.0 - y), 0.05)
    Part('hump', hump, (-107, 189, 12), (107, 295, 320), 'vx_body', 1.0, 6200)
    block('dark', (0, 240, 149), (150, 84, 268), 'vx_deep', 2.0, light=40); knob('bright', (51, 279, 236), 4.6, 12, 'vx_knob', 1, 0.5, light=110); block('cleft', (51, 285.2, 236), (6.5, 0.4, 1.0), 'vx_deep', 0.1, light=12)
    # The tube: bent in both directions, in its rounded frame.
    R = 560.0
    def tube(x, y, z): q = y - L(z); return np.maximum(np.maximum(tubeshape(x, z, 1.5), q - 66), (46.5 + R - np.sqrt(np.maximum(R * R - x * x - (z - 211.5) ** 2, 1))) - q)
    Part('tube', tube, (-80, 44, 104), (80, 88, 318), 'vx_tube', 1.0, 1100)
    Part('rubber', lambda x, y, z: np.maximum(np.maximum(tubeshape(x, z, 3.0), -tubeshape(x, z, -0.7)), np.abs(y - L(z) - 56.5) - 3.0), (-80, 48, 104), (80, 84, 318), 'vx_deep', 0.7, 420)
    # The bay: the wall with its holes, two ports, two knobs; a smooth shelf; the dark hollow at the left where the panel's lead is kept.
    Y = 72.0; P1, P2 = 23.0, 81.0
    def port(x, z, cx, g=0.0): u = np.abs(x - cx); v = z - 61.0; return np.maximum(np.maximum(u - 12.6 - g, np.abs(v) - 7.6 - g), (u - (12.6 + g) + (-v - 7.6 - g) + 4.6) * 0.707)
    def wall(x, y, z):
        d = np.maximum(np.maximum(-79.5 - x, x - 101), np.maximum(Y - y, np.maximum(y - Y - 5, np.maximum(12 - z, z - 94)))); s = np.maximum(np.abs(np.mod(x + 77 + 3.0, 6.0) - 3.0) - 1.25, np.maximum(-78.6 - x, x + 9.5)); lo = np.where(x < -74, 34.5, 26.0)
        d = cut(d, np.maximum(s, np.minimum(np.maximum(z - 57.5, lo - z), np.maximum(z - 76, 62.5 - z))), 0.25)
        for c in (P1, P2): d = np.minimum(d, np.maximum(port(x, z, c, 1.4), np.abs(y - Y + 0.5) - 1.0)); d = cut(d, np.maximum(port(x, z, c), y - Y - 9), 0.3)
        for cx, cz, r in ((26, 36.0, 9.0), (52, 37.0, 10.0)): d = union(d, np.maximum(length(x - cx, z - cz) - r, np.abs(y - Y) - 1.4), 0.4)
        return d
    Part('wall', wall, (-82, 68, 10), (103, 79, 96), 'vx_bay', 0.8, 1500); block('behind', (10, 84, 53), (184, 1, 84), 'vx_deep', 0.2, light=12)
    for c in (P1, P2):
        Part('dsub', lambda x, y, z, c=c: np.maximum(np.maximum(port(x, z + 0.6, c, -3.0), -port(x, z + 0.6, c, -4.0)), np.abs(y - 73) - 3), (c - 14, 68, 50), (c + 14, 78, 72), 'k_steel', 0.35, 90); block('dsubin', (c, 78, 60.6), (26, 0.6, 15), 'vx_deep', 0.1, light=12)
        for i in range(9): r, k = divmod(i, 5); knob('pin', (c - 5.5 + k * 2.76 + r * 1.38, 74.5, 62.0 - r * 2.84), 0.55, 6, 'k_gold', 1, 0.15, 0.2, 12)
    knob('reset', (26, 62.0, 36.0), 6.6, 19, 'vx_knob', 1, 0.8, light=150); knob('reset2', (26, 52.4, 36.0), 5.9, 0.6, 'vx_gloss', 1, 0.2, light=60)
    knob('vol', (52, 63.5, 37.0), 8.4, 16, 'vx_knob', 1, 0.9, light=150); knob('vol2', (52, 51.0, 37.0), 4.0, 14, 'vx_knob', 1, 0.4, light=90); knob('vol3', (52, 43.0, 37.0), 6.6, 4.5, 'vx_knob', 1, 0.7, light=150); knob('vol4', (52, 40.6, 37.0), 5.6, 0.4, 'vx_gloss', 1, 0.15, light=60)
    def shelf(x, y, z):
        d = np.maximum(both(np.abs(x) - 101, np.maximum(56.5 - y, y - 133), 1.0), both(z - 14.0, 8.5 - z, 0.8)); d = np.minimum(d, np.maximum(np.abs(x) - 101, np.maximum(np.abs(z - 15.0) - 1.0, np.abs(y - 57.4) - 0.9)))
        side = np.maximum(np.maximum(np.abs(x + 80.5) - 1.3, np.abs(y - 101) - 29), np.abs(z - 53) - 41); back = np.maximum(np.abs(x + 90) - 12, np.maximum(np.abs(y - 128) - 2, np.abs(z - 53) - 41)); rib = np.maximum(np.abs(x + 91 + 0.10 * (z - 55)) - 0.9, np.maximum(np.abs(y - 124) - 3, np.abs(z - 62) - 30)); return np.minimum.reduce([d, side, back, rib])
    Part('shelf', shelf, (-104, 54, 6), (104, 136, 96), 'vx_bay', 0.9, 700)
    Part('floor', lambda x, y, z: np.maximum(both(np.abs(x) - 96, np.maximum(58 - y, y - 236), 2), np.abs(z - 9.5) - 1.5), (-99, 55, 6), (99, 239, 13), 'vx_body', 1.0, 120)
    for sx in (-1, 1): knob('foot', (sx * 85, 66, 4.5), 9.6, 9, 'vx_foot', e=2.2, light=150); knob('foot', (sx * 62, 250, 8.0), 9.6, 16, 'vx_foot', e=2.2, light=150)
    # The cartridge's slot, seen through its mouth.
    block('mouth', (98, 125.8, 56), (54, 84.5, 33), 'vx_deep', 1.0, light=40); Part('ledge', lambda x, y, z: np.maximum(np.maximum(np.abs(y - 125.8) - 42.0, np.abs(z - 46.5 + 0.05 * (y - 125.8)) - 1.2), np.abs(x - 106) - 14), (90, 82, 40), (122, 170, 54), 'vx_bay', 0.6, 60)
    words_(); labels()


def tubeshape(x, z, g):
    """The picture tube's outline: a bulging oblong, 147 x 200."""
    u = np.abs(x); v = np.abs(z - 211.5); q = (np.power(np.maximum(u, 0) / 73.4, 5.2) + np.power(np.maximum(v, 0) / 99.5, 5.2)) ** (1 / 5.2); return (q - 1) * np.where(u / 73.4 > v / 99.5, 73.4, 99.5) * 0.93 - g


def words_():
    lw = lambda t, w=1.0: words(t, 'helvb', '#3a3a3d', w, 0.05); F_ = dict(how='raised', deep=0.35, name='word')
    for t, x, z, w in (('RESET', 26, 47.6, 13), ('OFF/ON', 50, 49.0, 14), ('VOLUME', 76.0, 30.5, 17)): put(lw(t), (x, 64, z), w, 'front', **F_)
    def strip(p):
        p.box(0, 0, 213.5, 8.6, '#1a1a1b', None); p.sign(name(SILVER, SILVER), -92.6, 0.45, 26.5); p.box(15.2, -0.9, 181.0, 1.9, SILVER); p.box(15.2, -3.0, 181.0, 1.5, SILVER); p.sign(words('ARCADE SYSTEM', 'jost', '#eef1f0', 1.0, 0.02), -64.0, -3.0, 18.0); p.sign(gce('#eef1f0'), 99.5, -2.95, 7.6)
    put(canvas(213.5, 8.6, strip, 22), (-3.0, 25, 341.6), 213.5, 'front', gloss=0.25, name='strip')


def labels():
    def caution(p):
        W = '#dcdcd8'; p.poly([(-52, 24), (-47, 30), (45, 30), (52, 21), (52, -24), (48, -30), (-52, -30)], '#161617')
        rows = [('CAUTION:-', 'TO AVOID ELECTRICAL SHOCK. DO NOT REMOVE BACK'), ('', 'COVER. NO USER SERVICEABLE PARTS INSIDE. REFER SERVICING TO'), ('', 'QUALIFIED SERVICE PERSONNEL. DO NOT EXPOSE THIS APPLIANCE TO'), ('', 'RAIN OR MOISTURE.'), ('CAUTION:-', 'THIS IS NOT A TOY AND IS INTENDED FOR USE BY OR'), ('', 'UNDER THE SUPERVISION OF AN ADULT.')]
        fr = [('ATTENTION:-', "AFIN D'EVITER TOUT CHOC ELECTRIQUE, N'ENLEVEZ"), ('', "PAS LE COUVERCLE ARRIERE. IL N'Y A AUCUNE PIECE A L'INTERIEUR QUE"), ('', "L'USAGER PUISSE REPARER. POUR FINS DE SERVICE, S'ADRESSER AU"), ('', 'PERSONNEL DE SERVICE COMPETENT. NE PAS EXPOSER CET APPAREIL'), ('', "A LA PLUIE OU A L'HUMIDITE."), ('ATTENTION:-', "CET APPAREIL N'EST PAS UN JOUET. IL NE DOIT ETRE"), ('', 'UTILISE QUE PAR UN ADULTE OU SOUS LA SURVEILLANCE D UN ADULTE.')]
        y = 26.0
        for h, t in rows + fr:
            a = words(t, 'helvb', W, 0.9); w = 1.95 * a.shape[1] / a.shape[0]; x = -48.0
            if h: b = words(h, 'helvb', W); bw = 2.9 * b.shape[1] / b.shape[0]; p.sign(b, x + bw / 2, y, bw); x += bw + 1.5
            w = min(w, 48.5 - x); p.sign(a, x + w / 2, y, w); y -= 4.35
    put(canvas(105, 60, caution, 18), (-16.5, 297, 234.5), 105, 'back', gloss=0.5, name='caution')
    def plate(p):
        W = '#d6d6d2'; p.box(0, 0, 76, 50, '#1d1d1e', '#3a3a3b', 0.3); p.sign(words('© General Consumer Electronics Corp., 1982', 'helvb', W), 0, 22.0, 66); p.sign(words('All Rights Reserved', 'helvb', W), -18, 19.2, 30); p.sign(name(W, W), 2, 13.0, 29); p.sign(words('ARCADE SYSTEM', 'jost', W), 3, 7.0, 21); p.sign(words('MODEL 3000', 'helvb', W), 3, 3.0, 22)
        p.sign(words('Serial No.', 'helvb', W), -20, -1.6, 15); p.box(4, -1.6, 27, 4.2, '#b9b9b2'); p.box(-5, -8.2, 46, 5.6, None, W, 0.35); p.sign(words('MADE IN TAIWAN', 'helvb', W), -7, -8.2, 31); p.sign(words('120 VAC  60~  40 WATTS', 'helvb', W), -11, -12.6, 31); p.sign(words('CAUTION:-', 'helvb', W), -18, -16.0, 18)
        p.sign(words('This is not a toy and is intended for use', 'helvb', W), -8, -19.2, 39); p.sign(words('by or under the supervision of an adult.', 'helvb', W), -8, -21.8, 39)
    put(canvas(76, 50, plate, 20), (2.2, 297, 180.5), 76, 'back', gloss=0.4, name='plate')
    for i, t in enumerate(('CAUTION - TO AVOID ELECTRICAL SHOCK -', 'DO NOT REMOVE BACK COVER.', 'NO USER SERVICEABLE PARTS INSIDE.', 'REFER SERVICING TO QUALIFIED SERVICE', 'PERSONNEL.', 'DO NOT EXPOSE THIS APPLIANCE TO RAIN', 'OR MOISTURE.')):
        a = words(t, 'helvb', '#3a3a3d', 1.0, 0.04); w = 3.0 * a.shape[1] / a.shape[0]; w = min(w, 84); put(a, (41.5 - w / 2, 297, 147.5 - 7.3 * i), w, 'back', how='raised', deep=0.3, name='word')
    put(words('BRIGHTNESS', 'helvb', '#3a3a3d', 1.0, 0.04), (51, 278, 245.5), 17, 'back', how='raised', deep=0.3, name='word')


PW, PD, PH = 203.0, 74.5, 30.0; B1X, BY = -5.8, 41.6; JX, JY = -52.3, 41.6; NX = 9.4


def pad(at=None):
    T = PH; Z1 = T - 1.2
    def notch(x, y, g=0.0): return np.minimum(length(x - NX, y - 67.0) - 10.6 - g, np.maximum(np.abs(x - NX) - 10.6 - g, 67.0 - y))
    def top(x, y, z):
        a = np.abs(x); e = 0.06 * np.maximum(T - z, 0); d = both(rounded2(x, y - PD / 2, PW - 4 + 2 * e, PD - 3 + 2 * e, 5.0), z - T, 7.0); d = np.maximum(d, 9.5 - z)
        d = cut(d, np.maximum(rounded2(x - 1.0, y - 43.6, 194.0, 54.6, 7.0), Z1 - z), 0.35); d = cut(d, np.maximum(notch(x, y), 11 - z), 1.0)
        d = union(d, np.maximum(np.maximum(notch(x, y, 1.6), -notch(x, y, 0.1)), np.maximum(both(rounded2(x, y - PD / 2, PW - 4, PD - 3, 5.0), z - T, 7.0) + 0.6, 16 - z)), 0.3)
        d = cut(d, np.maximum(length(x - JX, y - JY) - 17.4, 20 - z), 0.3)
        for i in range(4): d = cut(d, np.maximum(length(x - B1X - 26 * i, y - BY) - 8.6, 20 - z), 0.25)
        return d
    Part('top', top, (-106, -4, 7), (106, 78, 33), 'vx_pad', 0.6, 3600, at); Part('low', lambda x, y, z: cut(both(both(rounded2(x, y - PD / 2, PW, PD, 5.5), -z, 2.0), z - 9.2, 0.5), np.maximum(notch(x, y), 2 - z), 0.5), (-104, -2, -1), (104, 77, 11), 'vx_pad', 0.8, 700, at)
    Part('seam', lambda x, y, z: np.maximum(np.maximum(rounded2(x, y - PD / 2, PW - 2.4, PD - 2.4, 5), -notch(x, y)), np.abs(z - 9.4) - 0.5), (-103, -1, 8), (103, 76, 11), 'vx_deep', 0.8, 120, at); block('bed', (0, 40, 20), (190, 56, 1), 'vx_deep', 0.3, light=12, at=at)
    def face(x, y, z):
        d = np.maximum(rounded2(x - 1.0, y - 43.6, 193.6, 54.2, 6.8), np.abs(z - Z1 + 0.6) - 0.6); d = np.maximum(d, -notch(x, y, 1.3)); d = cut(d, length(x - JX, y - JY) - 17.4, 0.05)
        for i in range(4): d = cut(d, length(x - B1X - 26 * i, y - BY) - 8.4, 0.05)
        return d
    Part('face', face, (-98, 15, 26), (100, 73, 30), 'vx_panel', 0.5, 520, at)
    # The stick in its dish, four domed keys each in a ring.
    def dish0(x, y, z): return np.maximum(both(length(x - JX, y - JY) - 17.6 + 0.10 * np.maximum(z - Z1, 0), z - Z1 - 4.0, 1.1), 12 - z)
    Part('dish', lambda x, y, z: cut(dish0(x, y, z), np.maximum(length(x - JX, y - JY) - 7.0 - np.clip(z - Z1 + 4.5, 0, 9) * 0.55, Z1 - 4.5 - z), 0.3), (JX - 20, JY - 20, 10), (JX + 20, JY + 20, 35), 'vx_gloss', 0.45, 620, at)
    def grooves(x, y, z): q = length(x - JX, y - JY); return np.minimum(np.maximum(np.abs(q - 5.6) - 0.6, np.abs(z - Z1 + 4.0) - 0.8), np.maximum(np.abs(q - 3.9) - 0.6, np.abs(z - Z1 + 4.2) - 1.0))
    Part('rings', grooves, (JX - 7, JY - 7, 22), (JX + 7, JY + 7, 28), 'vx_knob', 0.3, 160, at)
    knob('ball', (JX, JY, Z1 - 3.0), 2.6, 5, 'vx_metal', e=1.2, light=90, at=at); Part('stick', lambda x, y, z: both(length(x - JX, y - JY) - 2.1 - 2.3 * np.clip((z - Z1 + 1) / 21, 0, 1), np.abs(z - Z1 - 10.0) - 11.6, 0.9), (JX - 6, JY - 6, 24), (JX + 6, JY + 6, 53), 'vx_metal', 0.35, 260, at)
    for i in range(4):
        c = B1X + 26 * i; Part('ring', lambda x, y, z, c=c: both(np.abs(length(x - c, y - BY) - 9.0) - 1.1, np.abs(z - Z1 - 0.1) - 1.1, 0.5), (c - 12, BY - 12, 25), (c + 12, BY + 12, 32), 'vx_gloss', 0.3, 200, at)
        knob('key', (c, BY, Z1 - 0.5), 7.7, 5.0, 'vx_btn', e=0.9, step=0.3, light=260, at=at, dish=-0.5)
    Part('boot', lambda x, y, z: cut(both(length(x - NX, z - 15) - 3.5 + 0.03 * np.maximum(y - 60, 0), np.abs(y - 65) - 8.5, 0.5), fine(np.maximum(np.maximum(vents(x, y, z, 62, 2.6, 1.0, 1), 2.6 - length(x - NX, z - 15)), np.minimum(0.8 - np.abs(x - NX), 0.8 - np.abs(z - 15)))), 0.1), (NX - 5, 55, 10), (NX + 5, 75, 20), 'vx_wire', 0.3, 300, at)
    def sign(p):
        p.box(1.0, -16.5, 193.0, 2.45, SILVER); p.box(1.0, -19.2, 193.0, 2.45, SILVER); p.box(80.0, 14.9, 31.0, 2.6, SILVER); p.box(80.0, 12.1, 31.0, 2.45, SILVER); p.sign(name(), 40.9, 14.9, 40.9); p.sign(words('TM', 'helvb', WHITE), 62.9, 11.7, 2.6); p.sign(words('ARCADE SYSTEM', 'jost', WHITE, 1.0, 0.0), 76.6, 12.1, 21.6)
        p.sign(gce(WHITE), -86.5, -19.15, 9.8); p.sign(words('Made in Taiwan', 'helvb', WHITE, 1.0, 0.16), -80.5, -26.0, 21.5)
        for i, x in enumerate((-7.2, 18.6, 45.0, 70.6)): p.sign(words(str(i + 1), 'helvi', WHITE, 1.45), x, -21.3, (3.9, 6.2, 6.2, 6.6)[i])
    a = canvas(194, 54, sign, 20); h, w = a.shape[:2]; X, Y = np.meshgrid((np.arange(w) + 0.5) / 20 - 97 + 1.0, 27 - (np.arange(h) + 0.5) / 20 + 45.4); a[..., 3] *= np.clip((length(X - JX, Y - JY) - 17.7) * 20, 0, 1)      # (the stripes end at the dish)
    put(a, (1.0, 45.4, 40), 194, name='sign', frame=at)


def plug():
    """A nine-pin plug in a flat hood; the lead leaves it sideways."""
    Part('grip', lambda x, y, z: cut(both(rounded2(x, z, 31.0, 15.4, 2.0), np.abs(y + 9.5) - 11.0, 1.2), np.maximum(np.maximum(np.abs(np.abs(z) - 3.6) - 0.4, np.abs(y + 9) - 7), 15 - np.abs(x)), 0.1), (-17, -23, -9), (17, 3, 9), 'vx_wire', 0.5, 420)
    Part('front', lambda x, y, z: both(rounded2(x, z, 23.0, 11.5, 2.0), np.abs(y - 10) - 9.5, 0.5), (-13, 0, -7), (13, 21, 7), 'k_steel', 0.4, 90)
    Part('boot', lambda x, y, z: cut(both(length(y + 13, z) - 3.9 - 0.06 * (x + 16), np.abs(x + 19.5) - 5.5, 0.5), fine(np.maximum(vents(x, y, z, -19, 2.6, 1.0), 2.7 - length(y + 13, z))), 0.1), (-27, -19, -6), (-12, -7, 6), 'vx_wire', 0.3, 300)
