"""
Nintendo Switch HAC-001 (2017) in its dock, neon Joy-Con on the Joy-Con grip beside it. Dock 173 x 104 x 54 mm; tablet 173 x 102 x 13.9 mm; Joy-Con 35.9 x 102 x 28.4 mm.
Measured on Nintendo-Switch-wJoyCons-BlRd-Standing-FL (straightened on the 137 x 77 mm screen), -Console-Docked-wJoyConRB, -Dock-Front / Back / Top (Evan-Amos, public domain).
"""
from kit import *
import nin

SETS = {'switch': dict(console=('switch_console', -50, 52, 14), pad=('switch_pad', 72, -82, -14), cam=(-4, 24, 1.0))}
mat('sw_dock', '#39393b', 0.5, 0.05); mat('sw_tab', '#252628', 0.4, 0.02); mat('sw_glass', '#0a0b0d', 0.06, 0, 0.9); mat('sw_black', '#1a1a1c', 0.45, 0.02); mat('sw_deep', '#070708', 0.8); mat('sw_led', '#4fe07a', 0.3, glow=1.0); mat('sw_l', '#14b0e0', 0.45, 0.03); mat('sw_r', '#f0353c', 0.45, 0.03); mat('sw_ring', '#8b8d92', 0.35)


def console():
    def front(x, y, z): return rim(rounded2(x, z - 52, 173.4, 104, 4), np.abs(y - 3.4) - 3.4, 1.4)
    Part('front', front, (-88, -1, -1), (88, 8, 105), 'sw_dock', 0.5, 600)
    def back(x, y, z):
        a = rim(rounded2(x, z - 52, 173.4, 104, 4), np.abs(y - 40.4) - 13.6, 1.6); a = cut(a, np.maximum(np.maximum(np.abs(z - 35) - 6.5, 78 - x), 32 - y), 0.8)
        a = cut(a, np.maximum(np.maximum(np.abs(rounded2(x - 2, z - 44, 156, 78, 2)) - 0.3, 53.2 - y), -99), 0.1)
        a = cut(a, box(x, y, z, (2, 52, 89), (150, 16, 12), 1), 0.4); a = cut(a, np.maximum(vents(x, y, z, -32, 9, 5, 0) + 0, np.maximum(np.abs(x + 36) - 18, np.maximum(np.abs(z - 89) - 3.5, 30 - y))), 0.3)
        for zz in (14, 28): a = cut(a, box(x, y, z, (-87, 34, zz), (6, 5.6, 12.5), 0.6), 0.2)
        return a
    Part('back', back, (-88, 25, -1), (88, 56, 105), 'sw_dock', 0.6, 900)
    Part('base', lambda x, y, z: cut(box(x, y, z, (0, 17, 10.5), (158, 24, 21), 1.5), np.maximum(np.abs(x) - 50, np.maximum(6.5 - z, np.abs(y - 17) - 7)) + 99, 0.1), (-80, 4, -1), (80, 30, 22), 'sw_black', 0.6, 60)
    for s in (-1, 1): block('rail', (s * 76.5, 17, 50), (6, 24, 90), 'sw_black', 0.8, step=0.6)
    for zz in (14, 28): block('usb', (-83.9, 34, zz), (1.2, 5.0, 12), 'k_blue' if False else 'sw_deep', 0.2); block('usbt', (-84.6, 34.8, zz), (4, 1.8, 10), 'sw_black', 0.2)
    block('vin', (-36, 42, 89), (40, 8, 9), 'sw_deep', 0.2)
    for x in (-50, 54): block('hinge', (x, 54.3, 5.5), (10, 1.6, 4), 'sw_black', 0.5)
    # The tablet, its top standing out of the dock.
    T = 70.0
    def tab(x, y, z):
        d = rounded2(x, z - T, 172.6, 102, 3.2); a = rim(d, np.abs(y - 16.2) - 6.95, 1.1); a = cut(a, np.maximum(rounded2(x, z - T, 166, 93.6, 4), y - 9.65), 0.15); top = 116.5
        for cx, w, q in ((-73, 6, 2.6), (-58.5, 15, 2.6), (54, 24, 3.4)): a = cut(a, np.maximum(rounded2(x - cx, y - 16.2, w, q, q / 2 - 0.05), 118.5 - z), 0.15)
        a = cut(a, np.maximum(np.maximum(vents(x, y, z, 0, 6.4, 4.8, 0), np.maximum(np.abs(x) - 22, np.abs(y - 17.8) - 1.4)), 116 - z), 0.2); return cut(a, np.maximum(length(x - 33, y - 16.2) - 2.0, 114 - z), 0.2)
    Part('tablet', tab, (-88, 8, 18), (88, 25, 123), 'sw_tab', 0.5, 800)
    block('glass', (0, 9.9, T), (165.6, 0.7, 93.2), 'sw_glass', 0.2, step=0.6); block('power', (-73, 16.2, 120.6), (5.4, 2.1, 1.0), 'sw_black', 0.3); block('vol', (-58.5, 16.2, 120.6), (14.4, 2.1, 1.0), 'sw_black', 0.3); block('card', (54, 16.2, 120.5), (23.4, 2.9, 1.0), 'sw_tab', 0.3)
    block('led', (-84.6, -0.02, 12.6), (3.0, 0.3, 0.9), 'sw_led', 0.1)
    C = '#1a1a1b'; put(art('b_Switch', (0, 0, 0.22, 1), colour=C), (0, -20, 63.5), 37.5, 'front', gloss=0.55, name='emblem'); put(art('b_Switch', (0.265, 0, 1, 0.33), colour=C), (0, -20, 36.2), 55, 'front', gloss=0.55, name='name'); put(art('b_Switch', (0.265, 0.38, 1, 1), colour=C), (0, -20, 26.6), 55, 'front', gloss=0.55, name='name')
    put(drawn(lambda X, Y: np.minimum(np.abs(rounded2(X, Y, 5.6, 3.4, 0.4)) - 0.18, np.maximum(np.abs(X) - 1.0, np.abs(Y + 2.4) - 0.18)), 7, 6, '#4a4a4c'), (-77.3, -20, 12.2), 6.2, 'front', gloss=0.55, name='sign')
    put(nin.nintendo_oval('#4b4b4e'), (2, 80, 54), 46, 'back', gloss=0.55, name='maker'); put(words('HDMI OUT', 'inter', '#4b4b4e', 1.1), (-62, 80, 10), 14, 'back', gloss=0.55, name='word')


def joycon(side, ox, at):
    """One Joy-Con; [ox]: where its inner edge lies. Coordinates of the face, 32.5 mm wide, 102 tall."""
    s = -1 if side == 'l' else 1; m = 'sw_' + side; U = lambda x: (x - ox) * s          # u: from the inner edge outwards
    def plan(x, y):
        u = U(x); return np.maximum(rounded2(u - 2.2, y, 60.6, 101.6, 27.5), -u)
    SU = 18.0; SY = 24.8 if side == 'l' else -3.6; BU = 15.4; BY = -3.6 if side == 'l' else 24.8; TY = 40.2
    KEYS = [(BU + dx * s, BY + dy) for dx, dy in ((0, 7.9), (-7.9, 0), (7.9, 0), (0, -7.9))]
    def body(x, y, z):
        d = plan(x, y); u = U(x); a = rim(np.maximum(d, -u), np.abs(z + 6.95) - 6.95, 2.6); a = np.maximum(a, 0.0 - u)
        a = cut(a, np.maximum(np.abs(z + 7.6) - 0.2, -(d + 0.5)), 0.1)
        a = cut(a, np.maximum(length(u - SU, y - SY) - 8.9 - 0.2 * np.maximum(z + 3, 0), -6 - z), 0.5)
        for cx, cy in KEYS: a = cut(a, np.maximum(length(x - ox - cx * s, y - cy) - 4.0, -3 - z), 0.15)
        t = rounded2(u - 7.0, y - TY, 6.0, 2.0, 0.3); t = np.minimum(t, rounded2(u - 7.0, y - TY, 2.0, 6.0, 0.3)) if side == 'r' else t; a = cut(a, np.maximum(t - 0.3, -2 - z), 0.1)
        h = rounded2(u - 9.6, y + 22.3, 6.4, 6.4, 0.5) if side == 'l' else length(u - 9.4, y + 22.3) - 4.0; a = cut(a, np.maximum(h, -2 - z), 0.12)
        return cut(a, np.maximum(np.maximum(-(rounded2(u - 2.2, y, 57.4, 98.4, 26)), np.maximum(36.5 - y, 3.5 - u)), np.abs(z + 5.6) - 4.0), 0.3)
    lo, hi = sorted((ox - s * 1, ox + s * 34)); Part('joycon', body, (lo, -52, -15), (hi, 52, 1), m, 0.45, 1500, at)
    Part('shoulder', lambda x, y, z: both(np.maximum(plan(x, y) - 0.5, np.maximum(37.0 - y, 4.0 - U(x))), np.maximum(np.abs(z + 5.6) - 3.7, -rounded2(U(x) - 2.2, y, 57.6, 98.6, 26)), 0.9), (lo, 35, -11), (hi, 53, 0), 'sw_black', 0.34, 360, at)
    Part('trigger', lambda x, y, z: both(np.maximum(plan(x, y) + 1.0, np.maximum(33 - y, 5 - U(x))), np.abs(z + 15) - 3.0, 1.5), (lo, 31, -20), (hi, 53, -10), 'sw_black', 0.42, 260, at)
    cx = ox + s * SU
    def stick(x, y, z):
        X = x - cx; Y = y - SY; r = length(X, Y); dome = ball(x, y, z, (cx, SY, -5.5), (8.6, 8.6, 7.4)); stem = np.maximum(r - 3.6, np.abs(z - 4) - 8); cap = both(r - 7.5, np.maximum(z - 13.6, 9.4 - z + 0.03 * np.square(np.minimum(7.5 - r, 0)) + 0.02 * r * r), 1.0); cap = cut(cap, np.maximum(ball(x, y, z, (cx, SY, 32.4), (19.6, 19.6, 19.6)), r - 5.6), 0.3)
        q = np.abs(np.abs(np.arctan2(Y, X)) % (math.pi / 2)); notch = np.maximum(np.minimum(np.abs(X), np.abs(Y)) - 0.4, np.maximum(5.7 - r, 13.1 - z)); return union(union(dome, stem, 1.0), cut(cap, notch, 0.1), 0.8)
    Part('stick', stick, (cx - 10, SY - 10, -8), (cx + 10, SY + 10, 15), 'sw_black', 0.3, 560, at); knob('well', (cx, SY, -5.6), 9.0, 0.8, 'sw_deep', e=0.1, at=at)
    for kx, ky in KEYS: knob('button', (ox + kx * s, ky, -0.3), 3.65, 4.0, 'sw_black', e=0.5, light=150, at=at, dish=-0.35)
    block('sign', (ox + s * 7.0, TY, -0.3), (6.0, 2.0, 3.0), 'sw_black', 0.3, at=at)
    if side == 'r': block('sign', (ox + s * 7.0, TY, -0.3), (2.0, 6.0, 3.0), 'sw_black', 0.3, at=at)
    G = '#c9cacc'; z = 30; tri = drawn(lambda X, Y: np.maximum(-Y - 1.0, np.abs(X) * 0.87 + Y * 0.5 - 0.7), 4, 4, '#7c7e82')
    for i, (kx, ky) in enumerate(KEYS):
        if side == 'l': put(tri, (ox + kx * s, ky, z), 2.1, turn=(0, 90, -90, 180)[i], gloss=0.6, name='mark', frame=at)
        else: put(words('XYAB'[i], 'inter', '#e9eaec'), (ox + kx * s, ky, z), 2.5, gloss=0.6, name='mark', frame=at)
    if side == 'l': block('capture', (ox - 9.6, -22.3, -0.9), (5.8, 5.8, 2.4), 'sw_black', 0.4, at=at); put(drawn(lambda X, Y: np.abs(length(X, Y) - 1.9) - 0.09, 5, 5, '#4a4b4e'), (ox - 9.6, -22.3, z), 3.9, gloss=0.6, name='mark', frame=at)
    else:
        Part('ring', lambda x, y, z: np.maximum(np.abs(length(x - ox - 9.4, y + 22.3) - 3.5) - 0.45, np.abs(z + 0.7) - 0.85), (ox + 5, -27, -2), (ox + 14, -18, 1), 'sw_ring', 0.2, 120, at); knob('home', (ox + 9.4, -22.3, -0.9), 2.95, 2.0, 'sw_black', e=0.3, light=100, at=at)
        put(drawn(lambda X, Y: np.minimum(np.maximum(np.abs(X) - 1.0, np.abs(Y + 0.45) - 0.85), np.maximum(-Y + 0.1, np.abs(X) * 0.72 + Y * 0.69 - 1.1)), 4, 4, '#77797e'), (ox + 9.4, -22.3, z), 2.9, gloss=0.6, name='mark', frame=at)


def pad(at=None):
    """The Joy-Con grip: a black middle with the emblem, and two full handles behind."""
    joycon('l', -23.6, at); joycon('r', 23.6, at); gy = np.linspace(-72, 42, 400); sm = lambda V: np.convolve(np.pad(V, 14, mode='edge'), np.ones(29) / 29, mode='valid'); I = lambda a, b: np.interp(gy, a, b); tip = np.sqrt(np.clip(1 - np.square(np.clip((-49 - gy) / 14.2, 0, 1)), 1e-4, 1)) * np.sqrt(np.clip(1 - np.square(np.clip((gy - 2) / 26, 0, 1)), 1e-4, 1))
    CX = sm(I([-63, -40, -10, 30], [58.5, 57.0, 54.0, 48])); HW = sm(I([-63, -40, -10, 30], [11, 13.2, 14.0, 13])) * tip; CZ = sm(I([-63, -40, -10, 30], [-24, -21, -18.5, -16])); HD = sm(I([-63, -40, -10, 30], [11, 13.5, 13.5, 9])) * tip
    def handle(x, y, z): q = np.asarray(y, F); f = lambda V: np.interp(q.ravel(), gy, V).reshape(q.shape).astype(F); X = (np.abs(x) - f(CX)) / f(HW); Z = (z - f(CZ)) / f(HD); return np.maximum((np.power(np.power(np.abs(X), 2.2) + np.power(np.abs(Z), 2.2), 1 / 2.2) - 1) * np.minimum(f(HW), f(HD)) * 0.9, np.maximum(y - 28.5, -63.3 - y))
    def frame(x, y, z):
        a = union(handle(x, y, z), box(x, y, z, (0, -3, -19.5), (104, 80, 9), 3), 4.0); return cut(a, np.maximum(np.maximum(rounded2(x, y, 113.5, 102.4, 28), 23.3 - np.abs(x)), -14.4 - z), 0.2)
    Part('frame', frame, (-73, -65, -36), (73, 42, -2), 'sw_black', 0.55, 2200, at)
    def mid(x, y, z):
        a = both(rounded2(x, y, 46.6, 101.6, 2.2), np.abs(z + 9) - 9.6, 1.3)
        for s in (-1, 1):
            for i in range(4): a = cut(a, np.maximum(np.maximum(np.abs(x - s * 17.5) - 0.8, np.abs(y - 11.5 + i * 4.0) - 0.8), 0.25 - z), 0.06)
        return a
    Part('middle', mid, (-25, -52, -20), (25, 52, 2), 'sw_dock', 0.5, 420, at)
    C = '#5b5c60'; put(art('b_Switch', (0, 0, 0.22, 1), colour=C), (0, 11.5, 30), 17.5, gloss=0.55, name='emblem', frame=at); put(art('b_Switch', (0.265, 0, 1, 0.33), colour=C), (0, -1.2, 30), 25, gloss=0.55, name='name', frame=at); put(art('b_Switch', (0.265, 0.38, 1, 1), colour=C), (0, -5.8, 30), 25, gloss=0.55, name='name', frame=at)
