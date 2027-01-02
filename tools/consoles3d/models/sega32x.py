"""
Sega 32X (1994) in the cartridge slot of a first-model Genesis. 210 x 110 mm, shell 52 high (100 with its plug).
Measured on Sega-Genesis-32X-01 / -02 / -03 (Evan-Amos, public domain): plan, wave and gloss field worked out from the three-quarter view (about 3 mm either way).
"""
from kit import *
import genesis, sg

SETS = {'sega32x': dict(console=('sega32x_console', -45, 70, 20), pad=('genesis_pad', 80, -115, -16), cam=(-4, 33, 1.0), plug='genesis_plug', port=(47, 2.0, 14.2), out=((16, 44, -11), (0.1, 1, 0)), r=2.5, mt='sg_wire', via=[(60, -70), (150, -60), (150, 10)])}
mat('tx_body', '#212123', 0.34, 0.03, 0.25); mat('tx_gloss', '#09090b', 0.08, 0, 1.0); mat('tx_pill', '#252527', 0.42, 0.04); mat('tx_deep', '#060607', 0.85); mat('tx_low', '#19191b', 0.5, 0.05)


def box32():
    o = Flat(curve([(0, -56), (40, -54.6), (78, -50), (95, -45), (102.5, -36), (105, -15), (104.5, 10), (101, 34), (95, 46.5), (84, 51.5), (45, 53.6), (0, 54.5), (-45, 53.6), (-84, 51.5), (-95, 46.5), (-101, 34), (-104.5, 10), (-105, -15), (-102.5, -36), (-95, -45), (-78, -50), (-40, -54.6)], 400, smooth=0.5), 0.3, 10, 0.5)
    pill = lambda x, y: rounded2(x, y - 27, 150, 31, 15.5)
    gl = Flat(curve([(0, -33), (14, -31), (28, -24), (45, -11), (62, 1), (80, 11), (88, 20), (87, 33), (78, 43), (60, 46.6), (0, 47.6), (-60, 46.6), (-78, 43), (-87, 33), (-88, 20), (-80, 11), (-62, 1), (-45, -11), (-28, -24), (-14, -31)], 400, smooth=1.0), 0.3, 10, 0.5)
    def roof(x, y): return 51.5 - 0.0009 * np.square(x) - 0.0016 * np.square(np.maximum(20 - y, 0)) - 0.00000012 * np.abs(x) ** 4
    def wave(x, y):
        """How far this spot lies outside the raised cap."""
        t = np.abs(x) / 96; return -(y + 45.5 - 46 * np.clip(t, 0, 1.2) ** 1.7 * (1.35 - 0.35 * np.clip(t, 0, 1.2)))
    def skin(x, y, z, more=0.0):
        d = o(x, y); up = np.maximum(z - 13, 0); dn = np.maximum(13 - z, 0); a = d + 0.16 * up + 0.0095 * up * up + 0.02 * dn * dn + more; return both(a, z - roof(x, y) + more, 9.0)
    def shell(x, y, z):
        cap = np.clip(0.5 - wave(x, y) / 2.2, 0, 1); cap = cap * cap * (3 - 2 * cap); cap = np.where((y > -2) & (z < 27), cap * np.clip((z - 25.5) / 1.5, 0, 1), cap); a = both(skin(x, y, z, 1.5 * (1 - cap)), 1.0 - z, 0.5)
        a = cut(a, np.maximum(np.abs(z - 9.5) - 0.3, -(skin(x, y, z) + 2.3)), 0.12)
        a = cut(a, np.maximum(np.abs(gl(x, y)) - 0.3, -(skin(x, y, z) + 1.1)), 0.12); a = cut(a, np.maximum(pill(x, y) + 7.0 - 0.9 * np.maximum(z - roof(x, y) + 4.0, 0), roof(x, y) - 4.0 - z), 1.0)
        a = cut(a, np.maximum(rounded2(x, y - 27, 122, 15.5, 2), 30 - z), 0.4); X = np.abs(x); v = np.maximum(vents(x, y, z, 28, 4.6, 2.3, 1), np.maximum(np.abs(X - 91) - 8.5 + 0.10 * np.abs(y - 28), np.abs(y - 28) - 11.4)); a = cut(a, np.maximum(v, 24 - z), 0.4)
        return cut(a, np.maximum(np.maximum(np.abs(x + 14) - 33, 49 - y), z - 27), 0.4)
    Part('shell', shell, (-107, -59, 0), (107, 57, 54), 'tx_body', 0.62, 3800)
    Part('ventbed', lambda x, y, z: np.maximum(np.maximum(np.abs(np.abs(x) - 88) - 7, np.abs(y - 28) - 11), np.abs(z - 27 + 0.35 * (np.abs(x) - 88)) - 1), (-96, 16, 22), (96, 40, 33), 'tx_deep', 0.7, 40)
    def gloss(x, y, z):
        s = skin(x, y, z); a = np.maximum(np.maximum(gl(x, y) + 0.5, 1.0 - pill(x, y)), np.abs(s + 0.15) - 0.35); q = np.maximum(length(x / 41, (y + 30) / 27.5) - 1, -99) * 27; return cut(a, np.maximum(np.abs(q) - 0.25, -0.3 - s), 0.1)
    Part('gloss', gloss, (-90, -36, 30), (90, 49, 54), 'tx_gloss', 0.34, 1300)
    def well(x, y, z): r = roof(x, y); p = pill(x, y); a = np.maximum(np.maximum(p, np.abs(z - r + 0.1) - 0.55 - 0.0 * p), -(p + 7.0 - 0.9 * np.maximum(z - r + 4, 0))); return a
    Part('rim', well, (-77, 10, 40), (77, 44, 54), 'tx_pill', 0.36, 420)
    Part('wall', lambda x, y, z: np.maximum(np.abs(pill(x, y) + 6.4 - 0.9 * np.maximum(z - roof(x, y) + 4.0, 0)) - 0.8, np.maximum(roof(x, y) - 5.5 - z, z - roof(x, y) - 0.2)), (-77, 10, 38), (77, 44, 54), 'tx_pill', 0.4, 420)
    fl = lambda x, y: roof(x, y) - 3.9
    Part('floor', lambda x, y, z: cut(np.maximum(pill(x, y) + 6.4, np.abs(z - fl(x, y) + 0.7) - 0.7), np.maximum(rounded2(x, y - 27, 120, 14.6, 1.5), -99), 0.2), (-77, 10, 38), (77, 44, 52), 'tx_pill', 0.45, 240)
    Part('bed', lambda x, y, z: box(x, y, z, (0, 27, 36), (124, 17, 1), 0.2), (-64, 17, 34), (64, 37, 38), 'tx_deep', 0.6, 12)
    for s in (-1, 1): Part('flap', lambda x, y, z, s=s: cut(np.maximum(np.maximum(np.maximum(s * x - 59.2, 33.5 - s * x), np.abs(y - 27) - 7.0 + 0.004 * np.square(np.maximum(s * x - 36, 0)) * (y < 27)), np.abs(z - fl(x, y) + 1.2) - 0.8), np.maximum(np.minimum(np.abs(s * x - 47) - 0.3, np.maximum(np.abs(y - 29) - 0.3, 47 - s * x)), fl(x, y) - 0.9 - z), 0.1), (min(s * 32, s * 61), 18, 38), (max(s * 32, s * 61), 36, 52), 'tx_pill', 0.4, 130)
    Part('door', lambda x, y, z: both(np.maximum(np.abs(x) - 33, np.abs(y - 27) - 7.0), np.maximum(z - fl(x, y) - 0.6 + 0.022 * np.square(y - 29), fl(x, y) - 4 - z), 0.5), (-34, 19, 36), (34, 35, 52), 'tx_pill', 0.4, 160)
    W = '#d9d9d9'
    put(art('b_32X', colour=W), (-1, -19.5, 90), 29, gloss=0.6, name='name', reach=60); put(on_plate(words('GENESIS', 'helv', '#0c0c0e', 1.5, 0.28), W, (0.4, 0.33), 0.0), (1, -8.3, 90), 31, gloss=0.6, name='plate', reach=60)
    Part('flange', lambda x, y, z: both(rounded2(x, y - 6, 150, 78, 20), np.maximum(z - 2, -7.5 - z), 1.5), (-77, -35, -9), (77, 47, 3), 'tx_low', 0.8, 160)
    Part('foot', lambda x, y, z: both(rounded2(x, y - 27, 118, 30, 10), np.maximum(z + 6, -13 - z), 0.5), (-61, 10, -14), (61, 44, -5), 'tx_low', 0.8, 90)
    b = 52.2; Part('backbed', lambda x, y, z: box(x, y, z, (-14, 50, 15), (64, 3, 25), 0.3), (-48, 47, 1), (20, 53, 29), 'tx_low', 0.7, 20)
    for u in (4, -16): socket('din', u, 16, 51.4)
    knob('dc', (-35, 52, 16), 4.6, 1.0, 'tx_deep', 1, 0.1); knob('dcpin', (-35, 52.6, 16), 1.1, 1.8, 'k_steel', 1, 0.3, 0.25, 30)
    for t, u, w in (('A/V OUT', 4, 9), ('A/V IN', -16, 8), ('ADAPTOR', -36, 9.5)): put(words(t, 'helvb', '#3c3c40', 1.2), (u, 62, 6.3), w, 'back', how='raised', deep=0.3, gloss=0.5, name='word')


def console():
    genesis.console(); on((21.5, 139, 60.5), box32)
    # Its own short lead: the Genesis' picture goes into the 32X.
    tube('lead', [(46, 219, 14), (46, 236, 14), (40, 247, 24), (20, 247, 48), (6, 238, 70), (5.5, 222, 76.5), (5.5, 206, 76.5)], 2.4, 'sg_wire', 70)
    for p, e in (((46, 217, 14), 1), ((5.5, 199, 76.5), 1)): knob('plug', p, 6.4, 13, 'sg_plug', 1, 1.0, light=90); knob('plugneck', (p[0], p[1] + 9, p[2]), 3.6, 7, 'sg_plug', 1, 0.8, light=60)
