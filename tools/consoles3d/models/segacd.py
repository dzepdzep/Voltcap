"""
Sega CD, first model (1992), the tray the Genesis stands on, with its side arm in the Genesis' expansion port. 301 x 212.5 x 112.5 mm with the arm.
Measured on Sega-Genesis-CD-Model-1-Bare / -Back and Sega-CD-Model1-Set (Evan-Amos, public domain); front panel straightened by the body's own edges. Body height with feet about 78 (the arm's 112.5 is the source's).
"""
from kit import *
import genesis, sg

SETS = {'segacd': dict(console=('segacd_console', -45, 75, 20), pad=('genesis_pad', 85, -125, -16), cam=(-4, 30, 1.0), plug='genesis_plug', port=(47, 2.0, 92.2), out=((16, 44, -11), (0.1, 1, 0)), r=2.5, mt='sg_wire', via=[(70, -70), (160, -70), (155, 0)])}
mat('cd_body', '#242426', 0.46, 0.09); mat('cd_low', '#1f1f21', 0.5, 0.08); mat('cd_gloss', '#0a0a0c', 0.12, 0, 0.9); mat('cd_door', '#141416', 0.3, 0, 0.4); mat('cd_lamp', '#6d6f76', 0.35); mat('cd_deep', '#060607', 0.85); mat('cd_foot', '#19191a', 0.7, 0.05)
H = 78.0


def disc_logo(c):
    try: return art('w_CompactDisc', colour=c)
    except FileNotFoundError: return words('disc', 'helvb', c)


def console():
    def plan(x, y, z): w = 140.5 - 0.10 * np.maximum(z - 36, 0) - 0.22 * np.maximum(36 - z, 0); return w
    def body(x, y, z):
        w = 140.5 - 0.10 * np.maximum(z - 36, 0) - 0.18 * np.maximum(36 - z, 0); sx = np.abs(x) - w; d = both(sx, np.maximum(-y + 0.05 * np.maximum(36 - z, 0), y - 212), 1.5); d = both(d, (np.abs(x) - 133 - y * 0.8) * 0.78, 1.2); d = both(d, (np.abs(x) - 134 + (y - 212) * 0.8 + 0) * 0.78, 1.2)
        a = both(d, np.maximum(z - H, 9.5 - z), 1.5); a = both(a, length(np.maximum(9 - y, 0), np.maximum(z - H + 9, 0)) - 9 - 30 * ((y > 9) & (z < H - 9)), 0.1) if False else both(a, (z - H + 7.0 - y * 0.75) * 0.8, 6.0)
        a = both(a, (np.abs(x) - 128 + (z - H) * 0.55) * 0.87, 1.5)                                           # the bevelled long edges
        a = cut(a, np.maximum(np.abs(z - 35) - 0.35, -(d + 0.9)), 0.15)
        pill = rounded2(x, z - 38.5, 245, 46.5, 21); a = cut(a, np.maximum(pill, y - 1.8), 0.5)
        for u in (-95, 92):
            for v, k in ((16, 1), (192, 1)): a = cut(a, np.maximum(rounded2(x - u, y - v, 46, 7.5, 3.5), H - 2.5 - z), 0.5)
        for u in (-78, 64):
            for v in (52, 156): a = cut(a, np.maximum(np.maximum(np.maximum(np.abs(x - u) - 7, np.abs(y - v) - 7), -np.maximum(x - u - 0, v - y + 0) - 0 * z), H - 4 - z), 0.4)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 104) - 0.35, np.abs(y - 106) - 86), H - 0.9 - z), 0.12); a = cut(a, np.maximum(np.maximum(np.abs(y - 192.5) - 0.35, np.abs(x - 10) - 114), H - 0.9 - z), 0.12)
        v = np.maximum(vents(x, y, z, 92, 5.4, 2.7, 0), np.maximum(np.maximum(np.abs(x - 88) - 33, 199 - y), 46 - z)); a = cut(a, np.maximum(v, -(both(d, z - H, 4) + 3.0)), 0.3)
        g = np.maximum(vents(x, y, z, 0, 4.2, 2.1, 0), np.maximum(np.maximum(np.abs(x - 5) - 74, y - 6), z - 11.5)); return cut(a, g, 0.3)
    Part('body', body, (-143, -2, 8), (143, 214, H + 1), 'cd_body', 0.8, 2600)
    Part('panel', lambda x, y, z: cut(cut(both(rounded2(x, z - 38.5, 243.6, 45.2, 20.4), np.maximum(-0.1 - y, y - 3), 0.5), np.maximum(np.abs(rounded2(x + 44, z - 43, 131, 27, 1.5)) - 0.4, y - 0.9), 0.15), np.maximum(rounded2(x - 67.5, z - 42, 22, 7.5, 0.5), 9 - y), 0.1), (-123, -1, 14), (123, 4, 63), 'cd_gloss', 0.5, 420)
    Part('drawer', lambda x, y, z: cut(both(rounded2(x + 44, z - 43, 130, 26, 1.2), np.maximum(-1.5 - y, y - 2), 0.6), np.maximum(np.maximum(np.abs(z - 53.4) - 0.3, np.abs(x + 44) - 63), y + 0.9), 0.15), (-111, -3, 28), (23, 3, 58), 'cd_door', 0.45, 200)
    for u, w in ((45.5, 22.5), (89.5, 22.5)): block('lamp', (u, -0.25, 41.5), (w, 0.7, 7.5), 'cd_lamp', 0.3)
    M = '#b9b9b8'
    put(art('p_SegaCD', keep=lambda r, g, b: np.clip((r - 0.18) * 1.7, 0, 1), colour=M), (-44, -9, 42), 86, 'front', gloss=0.55, name='name')
    put(drawn(lambda x, y: np.abs(rounded2(x, y, 75, 14.6, 2.0)) - 0.22, 76, 16, M), (67.5, -9, 42.3), 76, 'front', gloss=0.55, name='frame')
    for t, u, w in (('READY', 45.5, 14.2), ('ACCESS', 89.5, 16.6)): put(words(t, 'helvb', '#1b1c20', 1.3), (u, -9, 41.5), w, 'front', gloss=0.5, name='word')
    put(disc_logo(M), (67.5, -9, 42.0), 16.2, 'front', gloss=0.55, name='disc'); put(sg.sega(M), (97.5, -9, 22.8), 19.5, 'front', gloss=0.55, name='maker')
    # The arm: it reaches up beside the Genesis and into its side port.
    def arm(x, y, z):
        a = both(both(x - 160.5, 146.5 - x, 1.2), np.maximum(np.maximum(56 - y, y - 205), np.maximum(z - 112.5, 27 - z)), 4.0); a = both(a, (x - 160.5 + (z - 106) * 0.75) * 0.8, 1.2); a = both(a, (x - 160.5 + (62 - y) * 0.8) * 0.78, 1.2); a = both(a, (x - 160.5 + (y - 199) * 0.8) * 0.78, 1.2)
        a = both(a, (y - 205 + (z - 92) * 0.55) * 0.87, 2.0); return cut(a, ball(x, y, z, (176, 140, 30), (26, 52, 32)), 2.5)
    Part('arm', arm, (145, 54, 25), (162, 207, 114), 'cd_body', 0.7, 760)
    Part('neck', lambda x, y, z: np.maximum(box(x, y, z, (143.5, 130, 84), (9, 128, 46), 0.8), 62 - z), (138, 64, 60), (149, 196, 109), 'cd_low', 0.7, 60)
    Part('shoulder', lambda x, y, z: both(box(x, y, z, (143.5, 130, 50), (9, 136, 40), 1.0), (x - 141 + (z - 66) * 1.2) * 0.64, 1.0), (138, 60, 28), (149, 200, 72), 'cd_low', 0.7, 60)
    for s in (-1, 1):
        Part('foot', lambda x, y, z, s=s: both(np.maximum(np.maximum(s * x - 122, 70 - s * x), np.maximum(6 - y, y - 62 + 0.010 * np.square(s * x - 122))), np.maximum(z - 11, -z + 0.02 * np.maximum(70 + 12 - s * x, 0) ** 2), 1.5), (min(s * 68, s * 124), 4, -1), (max(s * 68, s * 124), 66, 12), 'cd_foot', 0.7, 160)
        block('foot', (s * 96, 188, 5.5), (48, 30, 11), 'cd_foot', 2.0)
    b = 212.2; block('jackbed', (-62, b - 0.4, 24), (76, 1, 20), 'cd_low', 0.3); socket('rca:red', -44 + 0, 25, b); socket('rca:white', -58, 25, b); socket('jack:steel', -76, 22, b); knob('dc', (-89, b + 0.5, 22.5), 4.4, 1.0, 'cd_deep', 1, 0.1); knob('dcpin', (-89, b + 1.0, 22.5), 1.1, 1.6, 'k_steel', 1, 0.3, 0.25, 30)
    for t, u, w in (('LINE OUT', -51, 11), ('MIXING', -76, 8), ('DC IN 9V', -91, 10)): put(words(t, 'helvb', '#3c3c40', 1.2), (u, b + 8, 15.6 if t != 'MIXING' else 29.5), w, 'back', how='raised', deep=0.3, gloss=0.5, name='word')
    on((0, 0, H), genesis.console)
