"""
Sammy Atomiswave (2003): the red system box with its game cartridge, and a second cartridge beside it. After Sammy's own sales sheet: the dimensioned drawing (222 x 211.6 mm, 63.8 high, its plate 271 x 201.2, the JAMMA edge
sticking out 12 mm) and the two product pictures, both looked at only. Not on any picture found, so kept plain: the back beyond its tab, the underside. The port plate's small sockets +-1.5 mm; the label without a game's name.
"""
from kit import *

SETS = {'atomiswave': dict(console=('atomiswave_console', -40, 20, 20), pad=('atomiswave_cart', 148, -70, -24), cam=(-14, 34, 1.0))}
mat('aw_red', '#cf3a28', 0.36, 0.025, 0.1); mat('aw_deep', '#120605', 0.85); mat('aw_plate', '#9aa0a3', 0.34, 0.01, 0, 0.85); mat('aw_ports', '#b9b6a8', 0.4, 0.01, 0, 0.5); mat('aw_pcb', '#8a6a3c', 0.5, 0.02); mat('aw_gold', '#d2a655', 0.28, 0, 0, 0.9); mat('aw_grey', '#a6a6a2', 0.5, 0.02); mat('aw_badge', '#c9c9c4', 0.25, 0.0, 0.5, 0.35); mat('aw_black', '#141416', 0.5)
H = 64.0; B = 7.3; D = 211.6; DARK = '#3a3c44'
MARK = lambda: art('s_atomiswave', crop=(0, 0, 0.267, 1)); WORD = lambda c='#101012': art('s_atomiswave', crop=(0.267, 0, 0.968, 1), colour=c)
U = lambda x: x - 111.0


def line(d, w=0.45): return np.abs(d) - w / 2


def body():
    def f(x, y, z):
        w = 222 + (H - z) * 0.045; d = rim(rounded2(x, y - D / 2, w, D, 4.5), np.abs(z - (H + B) / 2) - (H - B) / 2, 2.0)
        # The well with the cartridge: its opening, the three places for fingers.
        hole = rounded2(x - U(84.3), y - 122, 101.5, 95.8, 3.5)
        for cx, cy, a, b in ((105, 181, 42, 26), (104.5, 62, 41, 26), (146, 113, 24, 42)): hole = np.minimum(hole, rounded2(x - U(cx), y - cy, a, b, 2.0))
        d = cut(d, np.maximum(hole, H - 21 - z), 0.6)
        # Panel lines on top, running down the front and the right side.
        t = np.maximum(line(x - U(16)), np.maximum(y - 186, y * 0 - 1)); t = np.minimum(t, np.maximum(line(y - 188.7), np.maximum(U(19) - x, x - 113))); t = np.minimum(t, line(length(np.minimum(x - U(19), 0), np.maximum(y - 185.7, 0)) - 3.0) + 9 * ((x > U(19)) | (y < 185.7)))
        t = np.minimum(t, np.maximum(line(y - 54), np.maximum(U(16) - x, x - U(147)))); t = np.minimum(t, np.maximum(line(x - U(147.4)), y - 54)); t = np.minimum(t, np.maximum(line(rounded2(x - U(196), y - 131.5, 85, 114.4, 3)), 0 * x - 1)); t = np.minimum(t, np.maximum(line(x - U(188)), np.maximum(74.6 - y, y - 188.7)))
        d = cut(d, fine(np.maximum(t, H - 0.55 - z)), 0.25)
        fr = np.minimum(np.maximum(np.minimum(line(x - U(16)), line(x - U(147.4))), 33.6 - z), np.maximum(line(z - 33.6), np.maximum(U(16) - x, x - U(147.4)))); d = cut(d, fine(np.maximum(fr, y - 0.55)), 0.25)
        sd = np.minimum(np.maximum(line(y - 74.6), 37 - z), np.minimum(np.maximum(line(y - 188.7), 37 - z), np.maximum(line(z - 37), np.maximum(74.6 - y, y - 188.7)))); d = cut(d, fine(np.maximum(sd, w / 2 - 0.55 - x)), 0.25)
        # Openings in front.
        for a, b, z0, z1, k in ((29, 65, 40, 51, 14), (68, 94.5, 40, 51, 14), (97, 134.5, 40, 51, 14), (12.6, 131.5, 15, 26, 30)): d = cut(d, np.maximum(rounded2(x - U((a + b) / 2), z - (z0 + z1) / 2, b - a, z1 - z0, 0.6), y - k), 0.4)
        return cut(d, np.maximum(ports(x, z), y - 1.6), 0.25)
    Part('body', f, (-114, -1, 6), (114, 213, 66), 'aw_red', 0.5, 4200)
    block('tab', (U(61), 214, 18.5), (61, 7, 22), 'aw_red', 1.0, light=60)
    def plate(x, y, z): d = rim(rounded2(x, y - 105.8, 271, 201.2, 4), np.abs(z - 0.9) - 0.8, 0.2); s = np.minimum.reduce([rounded2(np.abs(x) - 128.5, y - c, 5.2, 19.5, 2.6) for c in (24.5, 110.5, 196.5)]); return np.minimum(cut(d, s, 0.1), np.maximum(rim(rounded2(x, y - 105.8, 219, 196, 3), np.abs(z - 4.5) - 4.0, 0.2), -9 - x * 0))
    Part('plate', plate, (-137, 4, -0.5), (137, 208, 9), 'aw_plate', 0.5, 260)


def ports(x, z): return np.minimum(rounded2(x - U(183), z - 27.5, 60, 41, 1.0), rounded2(x - U(158), z - 16.8, 34, 19.6, 1.0))


def dsub(cx, cz, male):
    def shell(x, y, z): q = np.abs(z - cz) - 3.9 + 1.5; p = np.abs(x - cx) - 8.3 + 0.17 * (cz - z) * (-1 if male else 1) + 1.5; return length(np.maximum(q, 0), np.maximum(p, 0)) + np.minimum(np.maximum(q, p), 0) - 1.5
    block('dflange', (cx, 0.9, cz), (30.6, 0.9, 12.2), 'k_steel', 0.3, light=24); Part('dshell', lambda x, y, z: rim(np.maximum(shell(x, y, z), -shell(x, y, z) - 0.7), np.abs(y + 1.9) - 2.9, 0.1), (cx - 11, -5.5, cz - 6), (cx + 11, 2, cz + 6), 'k_steel', 0.22, 140)
    Part('dcore', lambda x, y, z: np.maximum(shell(x, y, z) + 0.6, np.abs(y - (0.4 if male else -2.0)) - (0.5 if male else 2.3)), (cx - 10, -5, cz - 5), (cx + 10, 2, cz + 5), 'aw_black', 0.25, 30)
    for i in range(9 if male else 15):
        px, pz = ((i * 2.76 - 5.5, 1.4) if i < 5 else ((i - 5) * 2.76 - 4.1, -1.4)) if male else ((i % 5) * 2.3 - 4.6 + (i // 5 - 1) * 0.5, 2.0 - (i // 5) * 2.0)
        if male: knob('pin', (cx + px, -1.6, cz + pz), 0.5, 4.2, 'k_steel', 1, 0.2, 0.15, 12)
        else: knob('hole', (cx + px, -4.32, cz + pz), 0.55, 0.12, 'k_deep', 1, 0.02, 0.15, 12)
    for s in (-1, 1): knob('nut', (cx + s * 12.5, -2.0, cz), 2.1, 5.2, 'k_steel', 1, 0.4, 0.22, 36); knob('nuthole', (cx + s * 12.5, -4.65, cz), 1.1, 0.14, 'k_deep', 1, 0.02, 0.2, 12)


def front():
    Part('ports', lambda x, y, z: np.maximum(ports(x, z) + 0.15, np.abs(y - 1.0) - 0.5), (U(139), 0, 5), (U(215), 2, 50), 'aw_ports', 0.35, 90)
    dsub(U(196), 39.5, True); dsub(U(196), 18.0, False)
    block('slot', (U(167), 0.45, 44.5), (15, 0.2, 2.2), 'k_deep', 0.05, light=12); block('sq', (U(149), 0.3, 18.5), (9.5, 0.6, 9.5), 'aw_black', 0.3, light=24); block('sq2', (U(149.6), -0.05, 18.5), (5, 0.2, 5), 'k_deep', 0.05, light=12); block('dip', (U(170), 0.2, 17.5), (15, 1.0, 8.6), 'aw_black', 0.3, light=24)
    for i in range(4): block('sw', (U(164.6 + i * 3.6), -0.4, 18.6), (1.7, 0.5, 3.0), 'k_white', 0.1, light=12)
    # The JAMMA edge: 28 fingers above and below, its key between the seventh and the eighth.
    Part('edge', lambda x, y, z: cut(box(x, y, z, (U(72), 0, 19.5), (113, 24, 1.6), 0.15), rounded2(x - U(15.6 + 7 * 3.96 + 0.25), y + 9, 1.6, 9, 0.4), 0.05), (U(14), -13, 18), (U(130), 13, 21), 'aw_pcb', 0.35, 60)
    for s in (-1, 1): Part('fingers', lambda x, y, z, s=s: np.maximum(np.maximum(np.abs(np.mod(x - U(15.6), 3.96) - 1.98) - 1.2, np.abs(x - U(72)) - 56 + 0.6), np.maximum(np.abs(y + 2.2) - 9.0, np.abs(z - 19.5 - s * 0.84) - 0.07)), (U(14), -12, 19.5 + s * 0.84 - 0.3), (U(130), 8, 19.5 + s * 0.84 + 0.3), 'aw_gold', 0.14, 700)
    block('in', (U(72), 22, 20.5), (118, 0.8, 10.6), 'k_deep', 0.1, light=12)
    for (a, b), n in (((29, 65), 20), ((68, 94.5), 11), ((97, 134.5), 17)):
        cx = U((a + b) / 2); w = b - a - 1.6; Part('head', lambda x, y, z, cx=cx, w=w: cut(box(x, y, z, (cx, 6.6, 45.5), (w, 8.4, 8.6), 0.3), box(x, y, z, (cx, 2.5, 45.5), (w - 2.0, 5.4, 5.8), 0.2), 0.1), (cx - w / 2 - 1, 1.5, 40), (cx + w / 2 + 1, 12, 51), 'aw_grey', 0.3, 60)
        Part('pins', lambda x, y, z, cx=cx, w=w, n=n: np.maximum(np.maximum(np.abs(np.mod(x - cx + w / 2 - 1.6, (w - 3.2) / n) - (w - 3.2) / n / 2) - 0.36, np.abs(x - cx) - w / 2 + 1.6), np.maximum(np.abs(np.abs(z - 45.5) - 1.2) - 0.36, np.abs(y - 4.4) - 1.6)), (cx - w / 2, 2, 43), (cx + w / 2, 7, 48), 'k_steel', 0.15, 500)
    knob('screw', (U(137), -0.3, 13.0), 3.0, 1.2, 'k_steel', 1, 0.4, light=40); block('cross', (U(137), -0.95, 13.0), (3.0, 0.12, 0.6), 'k_deep', 0.05, light=12); block('cross', (U(137), -0.95, 13.0), (0.6, 0.12, 3.0), 'k_deep', 0.05, light=12)
    Part('badge', lambda x, y, z: rim(rounded2(x - U(186), y - 30.5, 49, 46, 3.0), np.abs(z - H - 0.2) - 1.0, 0.5), (U(160), 6, 62), (U(212), 55, 66), 'aw_badge', 0.35, 90)
    put(MARK(), (U(186.5), 34.5, 70), 38, gloss=0.6, name='mark'); put(WORD(), (U(186), 15.0, 70), 40, gloss=0.6, name='word')


def label(p):
    w, h = 90.7, 85.0; p.box(0, 0, w, h, '#ecebe7', r=1.2); p.box(0, -h / 2 + 14.5, w, 29, DARK, r=1.0); p.box(0, -h / 2 + 27.0, w, 4, DARK)
    p.sign(MARK(), 3, 14.5, 46); p.sign(WORD(), 2, -6.8, 52); p.oval(-37.0, 37.0, 2.3, 2.3, '#2f9a3c'); p.oval(-36.0, 38.0, 0.8, 0.8, '#1b1b1d'); p.sign(words('Sammy', 'helvb', '#1b1b1d'), -26.3, 36.6, 15.5)
    p.box(9.5, -22.5, 15, 13, '#b9c0bb', r=0.8); p.box(9.5, -22.5, 11, 9, '#a3b5aa', r=0.6); p.box(32, -24.5, 17, 17.5, '#1b1c20', r=0.8); p.sign(MARK(), 32, -21.5, 12.5); p.sign(WORD('#e8e8e6'), 32, -30.0, 14)


def cart(cx, cy, z1, t, lip, at=None):
    """A cartridge, its top at [z1]. The front wall has two slits for its spring clip."""
    def f(x, y, z):
        X, Y = x - cx, y - cy; d = rim(rounded2(X, Y, 100.3 - 2 * lip, 94.6 - 2 * lip, 2.5), np.abs(z - z1 + t / 2) - t / 2, 0.7)
        if lip: d = np.minimum(d, rim(rounded2(X, Y, 100.3, 94.6, 3.2), np.abs(z - z1 + 1.9) - 1.9, 0.7))
        d = cut(d, np.maximum(rounded2(X, Y, 92.0, 86.2, 1.6), z1 - 0.35 - z), 0.1)
        return cut(d, np.maximum(np.maximum(np.abs(np.abs(X + 2) - 9.5) - 0.7, Y + 94.6 / 2 - lip - 5), z - z1 + 5), 0.1)
    Part('cart', f, (cx - 52, cy - 49, z1 - t - 1), (cx + 52, cy + 49, z1 + 1), 'aw_red', 0.4, 700, at); put(canvas(90.7, 85.0, label, 10), (cx, cy, z1 + 8), 90.7, gloss=0.45, frame=at, name='label')


def console(): body(); front(); cart(U(84.3), 122, H - 0.6, 20.0, 0)


def pad(): cart(0, 0, 25.0, 25.0, 2.6); block('contact', (0, 46.2, 9), (62, 1.0, 8), 'k_deep', 0.2, light=12)
