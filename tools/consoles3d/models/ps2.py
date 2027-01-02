"""
PlayStation 2 (SCPH-30001, 2000). 302 x 183 x 78 mm. Measured on iFixit 1253 (front) and 1250 (back), checked on Sony-PlayStation-2-30001-Console-FL and PS2-Fat-Console-Set
(Evan-Amos, public domain). Its look: a wide slab whose sides are a stack of thin fins, over a smaller foot that stands back. With the DualShock 2.
"""
from kit import *
import dualshock3, psx

SETS = {'ps2': dict(console=('ps2_console', -40, 65, 16), pad=('ps2_pad', 85, -135, -16), cam=(-8, 27, 1.0), plug='ps2_plug', port=(-109, -91.0, 48.3), out=((0, 28, -13), (0, 1, 0)), r=2.0, mt='d2_wire', via=[(-120, -95), (-90, -160), (10, -95)])}
mat('p2_body', '#1c1d1f', 0.42, 0.05); mat('p2_fin', '#17181a', 0.40, 0.04); mat('p2_core', '#070708', 0.8); mat('p2_gloss', '#121315', 0.22, 0, 0.4); mat('p2_key', '#1e2123', 0.35, 0.02); mat('p2_blue', '#1f4bb0', 0.35, 0.02)

ZS = [68.75, 62.25, 55.75, 49.25, 42.0]                                     # the middle of every fin below the top slab


def console():
    def slab(x, y, z): return box(x, y, z, (0, 0, 75.5), (302, 183, 5), 0.5)
    def fins(x, y, z):
        d = np.maximum(np.abs(x) - 151, np.abs(y) - 91.5); a = np.full_like(x, 99)
        for i, c in enumerate(ZS): a = np.minimum(a, rim(d + 0.45 * (i + 0.3), np.abs(z - c) - (1.9 if i < 4 else 2.9), 0.35))
        return np.maximum(a, -(d + 8))
    def face(x, y, z):                                                       # what is let into the fins in front
        return np.minimum(np.minimum(box(x, y, z, (-82.5, -80, 54), (103, 18, 33), 0.4), box(x, y, z, (58.5, -80, 60), (134, 18, 15.5), 0.4)), box(x, y, z, (139.3, -80, 55), (23.4, 18, 33), 0.4))
    Part('top', slab, (-153, -93, 72), (153, 93, 79), 'p2_body', 0.6, 300)
    Part('fins', lambda x, y, z: cut(cut(fins(x, y, z), face(x, y, z), 0.1), box(x, y, z, (-15, 92, 50), (270, 14, 44), 0.3), 0.1), (-153, -93, 37), (153, 93, 72), 'p2_fin', 0.5, 5200)
    block('core', (0, 0.5, 56), (291, 171, 36), 'p2_core', 1.0, step=0.8, light=40)
    # The foot, with the long grille, the blue corner and its own feet.
    def foot(x, y, z):
        a = box(x, y, z, (-15, 11.6, 20.4), (268, 159, 38), 1.4); g = np.maximum(np.maximum(vents(x, y, z, -2, 13.6, 11.4), vents(x, y, z, 14.5, 3.3, 1.9, 2)), np.maximum(np.maximum(np.abs(x + 2) - 95, np.abs(z - 14.5) - 8.2), np.abs(y + 68) - 2.6))
        a = cut(a, fine(g), 0.15); a = cut(a, box(x, y, z, (-131, -68, 16), (35.6, 2.4, 24.4), 0.5), 0.2)
        s = np.maximum(np.maximum(vents(x, y, z, 10, 11.0, 2.2, 1), np.abs(z - 20) - 11), np.maximum(np.abs(y - 10) - 60, 2.0 - (np.abs(x + 15) - 132))); return cut(a, fine(s), 0.15)
    Part('foot', foot, (-151, -71, 0), (121, 93, 41), 'p2_body', 0.5, 2600)
    block('grille', (-2, -65.5, 14.5), (193, 1.0, 18), 'k_deep', 0.2)
    block('blue', (-131, -67.0, 16), (35.2, 1.6, 24), 'p2_blue', 0.4)
    for z in (9.5, 20.5): socket('usb:black', -138, z, -67.6, -1)
    socket('slot', -121, 20, -67.6, -1, wide=7, tall=6)
    # The left front: two memory cards over two controller ports.
    Part('cards', lambda x, y, z: cards(x, y, z), (-136, -92.5, 37), (-29, -80, 72), 'p2_fin', 0.34, 1500)
    for c in (-109, -57):
        block('flap', (c, -90.0, 62.2), (41.4, 1.4, 5.6), 'p2_key', 0.4)
        def port(x, y, z, c=c):
            a = box(x, y, z, (c, -89.4, 48.3), (39.4, 3.4, 7.2), 2.0)
            for i in range(9): a = cut(a, np.maximum(length(x - c - (i - 4) * 4.0 - (i // 3 - 1) * 1.0, z - 48.3) - 1.05, y + 89.4), 0.12)
            for g in (-1, 1): a = cut(a, np.maximum(np.abs(x - c - g * 6.6) - 0.35, np.abs(y + 91.1) - 0.7), 0.1)
            return a
        Part('port', port, (c - 21, -92.5, 43), (c + 21, -86, 54), 'p2_gloss', 0.24, 400)
        for i in range(9): knob('pins', (c + (i - 4) * 4.0 + (i // 3 - 1) * 1.0, -90.0, 48.3), 0.55, 1.2, 'k_gold', 1, 0.2, 0.2, 12)
    # The disc tray: two fins of its own on a smooth front.
    def tray(x, y, z):
        a = box(x, y, z, (58.5, -84, 60.0), (131, 13.6, 14.2), 0.5)
        for c in (62.25, 55.75): a = np.minimum(a, rim(np.maximum(np.abs(x - 58.5) - 65.5, np.abs(y + 86) - 5.6), np.abs(z - c) - 1.9, 0.35))
        return a
    Part('tray', tray, (-9, -93, 52), (126, -76, 68), 'p2_fin', 0.4, 420)
    for z, h in ((66.3, 10.2), (47.6, 10.2)): block('key', (135.0, -90.6, z), (12.0, 3.4, h), 'p2_key', 0.7)
    block('end', (146.4, -89.9, 56), (8.0, 3.0, 32), 'p2_fin', 0.4); block('between', (135, -89.0, 56.9), (12, 3, 7), 'p2_fin', 0.3)
    # Behind: the lid of the expansion bay, the fan, switch, mains and sockets.
    block('wall', (-15, 88.6, 38), (267, 4, 68), 'p2_body', 0.8, step=0.6)
    Part('bay', lambda x, y, z: cut(box(x, y, z, (52, 90.6, 34), (128, 3, 58), 0.8), np.maximum(np.minimum(np.abs(z - 56), np.abs(z - 12)) - 0.4, 91.4 - y), 0.15), (-14, 88, 3), (118, 93, 65), 'p2_body', 0.5, 90)
    def fan(x, y, z): return cut(box(x, y, z, (-57, 90.8, 36), (74, 2.2, 56), 0.6), np.maximum(np.maximum(vents(x, y, z, 36, 8.4, 5.8, 2), np.minimum(vents(x, y, z, -57, 34.0, 31.0), 99)), np.maximum(np.abs(x + 57) - 33.6, np.abs(z - 36) - 24.8)), 0.25)
    Part('fan', fan, (-96, 89, 6), (-18, 93, 66), 'p2_body', 0.4, 500); block('dark', (-57, 89.9, 36), (70, 1.0, 52), 'k_deep', 0.2)
    block('switch', (-122, 91.4, 57), (19, 3, 12), 'k_black', 0.8); Part('rocker', lambda x, y, z: box(x, y + 0.10 * (x + 122), z, (-122, 92.8, 57), (14, 2.6, 8), 0.5), (-131, 90, 52), (-113, 96, 62), 'p2_gloss', 0.3, 60)
    socket('mains', -122, 40, 91.2); socket('slot', -129, 14, 91.2, wide=23, tall=7.5); block('optical', (-104, 91.2, 14), (8.5, 2, 8.5), 'k_black', 0.6)
    for x in (-130, 100):
        for y in (-50, 75): knob('foot', (x, y, 0.8), 8, 1.6, 'k_rubber', e=0.3, light=60)
    # Its signs.
    top = 84; r = (0, -1, 0); u = (1, 0, 0)
    Badge(art('p_PS2'), (15, 6, top), r, u, 104, 'print', gloss=0.85, name='mark'); Badge(art('s_ps2', (0.30, 0, 1, 1), '#050506'), (-8.5, 6, top), r, u, 53, 'raised', 0.18, gloss=0.85, name='name')
    put(art('p_PS1'), (64, -97, 58.9), 11.5, 'front', gloss=0.7, name='emblem')
    Badge(art('i_sony', colour='#dfe2e4'), (146.4, -97, 56), (0, 0, -1), (1, 0, 0), 27, 'print', gloss=0.6, name='maker')
    G = '#21c0a4'; B = '#4a8fe6'; I = '#8e9194'
    put(power_sign(G), (135, -97, 67.6), 4.6, 'front', gloss=0.5); put(words('RESET', 'helv', G, 1.1), (135, -97, 62.9), 7.6, 'front', gloss=0.5); put(eject_sign(B), (135, -97, 47.6), 4.6, 'front', gloss=0.5)
    for c, n in ((-109, '1'), (-57, '2')): put(words('MEMORY CARD', 'helv', I, 1.15), (c, -97, 62.2), 25, 'front', gloss=0.5); put(words(n, 'helv', I), (c, -97, 68.6), 1.1 if n == '1' else 1.8, 'front', gloss=0.5)
    put(words('MagicGate', 'helvi', I), (-83, -97, 68.6), 15, 'front', gloss=0.5)
    put(words('USB', 'helv', '#c9d6f2'), (-127.0, -72, 15), 5, 'front', gloss=0.5); put(words('S400', 'helv', '#c9d6f2'), (-121, -72, 14.5), 5, 'front', gloss=0.5) if False else None
    put(words('AC IN', 'helv', I), (-122, 97, 48.2), 7, 'back', gloss=0.5); put(words('AV MULTI OUT', 'helv', I), (-129, 97, 20.5), 17, 'back', gloss=0.5); put(words('DIGITAL OUT (OPTICAL)', 'helv', I), (-103, 97, 21.5), 19, 'back', gloss=0.5)


def cards(x, y, z):
    a = box(x, y, z, (-82.5, -84.5, 54.3), (103, 11.5, 32.5), 0.4)
    for c in (-109, -57): a = cut(a, box(x, y, z, (c, -91, 62.2), (42.2, 5.0, 6.4), 0.4), 0.2); a = cut(a, box(x, y, z, (c, -91, 48.3), (42.0, 6.0, 9.0), 2.2), 0.3)
    for c in (65.5, 59.0, 52.5, 46.0, 39.2): a = cut(a, np.maximum(np.maximum(np.abs(z - c) - 0.9, y + 86.0), np.minimum(np.abs(np.abs(x + 83) - 0) * -1 + 49.5, 99)), 0.1) if False else a
    gap = np.minimum(np.abs(x + 83) - 4.0, np.minimum(np.abs(x + 132.6) - 1.6, np.abs(x + 33.0) - 2.4))     # between the stations the fins run on
    for c in (65.5, 59.0, 52.5, 45.8): a = cut(a, np.maximum(np.maximum(np.abs(z - c) - 1.35, y + 84.0), gap), 0.1)
    return a


def pad(at=None): dualshock3.pad(at, 2)


def plug(): psx.sony_plug('p2_body', 'p2_gloss', 'd2_wire')
