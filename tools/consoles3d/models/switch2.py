"""
Nintendo Switch 2 BEE-001 (2025) in its dock, Joy-Con 2 on their grip beside it. Dock 201 x 115 x 51.2 mm; tablet 198 x 116 x 13.9 mm; Joy-Con 2 35.3 x 116 x 30.7 mm.
Measured on Nintendo Switch 2 20250605 HOF4954, -Spieleequipment and -Joy-Con 2-Grip HOF4442 (PantheraLeo1359531, CC BY 4.0), colours of the rails from Joy-Con 2 Blue
and Orange (Crisco 1492, CC BY-SA 4.0). Logo: Nintendo Switch 2 logo.svg (Commons, public domain text logo). The dock's back was not photographed: approximate.
"""
from kit import *
import nin

SETS = {'switch2': dict(console=('switch2_console', -52, 56, 14), pad=('switch2_pad', 78, -92, -14), cam=(-4, 24, 1.0))}
mat('s2_dock', '#26282c', 0.5, 0.04); mat('s2_body', '#212226', 0.5, 0.03); mat('s2_glass', '#08090b', 0.06, 0, 0.9); mat('s2_black', '#17181b', 0.42, 0.015); mat('s2_deep', '#060607', 0.8); mat('s2_led', '#8fe0ff', 0.3, glow=0.8); mat('s2_l', '#58c4dc', 0.4); mat('s2_r', '#f25a1c', 0.4); mat('s2_gloss', '#0b0c0e', 0.08, 0, 0.9); mat('s2_key', '#2a2b2f', 0.4, 0.01, 0.1)


def console():
    def plate(x, z, g=0.0):
        """The dock from the front: two large round corners above, square ones below."""
        R_ = np.where(z > 50, 28.0, 2.0); qx = np.abs(x) - 100.5 - g + R_; qz = np.abs(z - 58.5) - 56.5 - g + R_; n = 2.25; a = np.maximum(qx, 0); b = np.maximum(qz, 0); return np.power(np.power(a, n) + np.power(b, n) + 1e-6, 1 / n) + np.minimum(np.maximum(qx, qz), 0) - R_
    def front(x, y, z): a = rim(plate(x, z), np.abs(y - 4) - 4, 1.3); a = cut(a, np.maximum(np.abs(z - 20.4) - 0.3, y - 0.9), 0.12); return a
    Part('front', front, (-102, -1, 1), (102, 9, 117), 's2_dock', 0.55, 800)
    def back(x, y, z):
        a = rim(plate(x, z), np.abs(y - 38.6) - 12.6, 2.0); a = cut(a, np.maximum(np.abs(rounded2(x, z - 60, 150, 84, 6)) - 0.35, 50.4 - y), 0.1); a = cut(a, np.maximum(rounded2(x + 30, z - 93, 60, 4.0, 2.0), 48.5 - y), 0.3)
        for zz in (13, 26): a = cut(a, box(x, y, z, (-100, 36, zz), (8, 5.6, 12.5), 0.6), 0.2)
        return cut(a, np.maximum(np.maximum(np.abs(z - 14) - 6, np.abs(x - 62) - 9), 47 - y), 0.6)
    Part('back', back, (-102, 25, 1), (102, 53, 117), 's2_dock', 0.65, 900)
    block('base', (0, 17, 12), (194, 22, 20), 's2_black', 1.0, step=0.8, light=40)
    for zz in (13, 26): block('usb', (-97.6, 36, zz), (1.2, 5.0, 12), 's2_deep', 0.2); block('usbt', (-98.3, 36.8, zz), (4, 1.8, 10), 's2_black', 0.2)
    for x in (-80, 80):
        for y in (8, 42): block('foot', (x, y, 1.0), (13, 5, 2.0), 's2_black', 0.6)
    T = 80.0; top = T + 58
    def tab(x, y, z):
        a = rim(rounded2(x, z - T, 198, 116, 2.4), np.abs(y - 16.4) - 6.95, 1.0); a = cut(a, np.maximum(rounded2(x, z - T, 191.5, 109.5, 3), y - 9.85), 0.15)
        for cx, w, q in ((-75.5, 7, 2.8), (-63.5, 11.5, 2.8)): a = cut(a, np.maximum(rounded2(x - cx, y - 16.4, w, q, q / 2 - 0.05), top - 2 - z), 0.15)
        a = cut(a, np.maximum(np.maximum(vents(x, y, z, 0, 7.0, 5.0, 0), np.maximum(np.abs(x) - 28, np.abs(y - 18.0) - 1.3)), top - 5 - z), 0.2); a = cut(a, np.maximum(rounded2(x - 50, y - 16.4, 9, 2.6, 1.25), top - 5 - z), 0.15); return cut(a, np.maximum(length(x + 52, y - 12.6) - 0.6, top - 3 - z), 0.05)
    Part('tablet', tab, (-100, 8, 21), (100, 25, top + 1), 's2_body', 0.55, 800); block('glass', (0, 10.05, T), (191.1, 0.7, 109.1), 's2_glass', 0.2, step=0.6)
    block('power', (-75.5, 16.4, top - 0.4), (6.4, 2.3, 1.2), 's2_key', 0.3); block('vol', (-63.5, 16.4, top - 0.4), (10.9, 2.3, 1.2), 's2_key', 0.3); block('led', (-98.6, -0.02, 11.4), (3.4, 0.3, 0.9), 's2_led', 0.1)
    C = '#0c0d0f'; put(art('w_Switch2', (0, 0, 1, 0.60), colour=C), (-1.6, -20, 65.8), 48, 'front', gloss=0.35, name='emblem'); put(art('w_Switch2', (0, 0.665, 1, 1), colour=C), (-1.6, -20, 42.3), 44.3, 'front', gloss=0.35, name='name')
    put(drawn(lambda X, Y: np.minimum(np.abs(rounded2(X, Y, 5.4, 3.3, 0.4)) - 0.16, np.maximum(np.abs(X) - 1.0, np.abs(Y + 2.3) - 0.16)), 7, 6, '#55575c'), (-92.6, -20, 11.0), 6.0, 'front', gloss=0.55, name='sign'); put(nin.nintendo_oval('#3c3e43'), (0, 80, 60), 46, 'back', gloss=0.55, name='maker')


def joycon(side, at):
    s = -1 if side == 'l' else 1; ox = s * 24.1; U = lambda x: (x - ox) * s
    def plan(x, y, g=0.0):
        """Square inside, very round outside."""
        u = U(x); rx = np.where(y > 0, 31.0, 29.0); qx = u - 35.2 - g + rx; qy = np.abs(y) - 58 - g + rx; n = 2.15; a = np.maximum(qx, 0); b = np.maximum(qy, 0); return np.power(np.power(a, n) + np.power(b, n) + 1e-6, 1 / n) + np.minimum(np.maximum(qx, qy), 0) - rx
    SY = 29.3 if side == 'l' else -0.6; BY = -0.6 if side == 'l' else 29.3; CX = 17.1; KEYS = [(CX + dx * s, BY + dy) for dx, dy in ((0, 8.4), (-8.6, 0), (8.6, 0), (0, -8.4))]
    def body(x, y, z):
        d = np.maximum(plan(x, y), -U(x)); u = U(x); a = np.maximum(rim(plan(x, y), np.abs(z + 6.95) - 6.95, 3.2), rim(-u, np.abs(z + 6.95) - 6.95, 0.6)); a = cut(a, np.maximum(np.abs(z + 8.6) - 0.2, -(d + 0.5)), 0.1)
        a = cut(a, np.maximum(length(u - CX, y - SY) - 9.7, -6 - z), 0.3)
        for cx, cy in KEYS: a = cut(a, np.maximum(length(x - ox - cx * s, y - cy) - 4.45, -3 - z), 0.15)
        t = rounded2(u - 6.4, y - 46, 6.2, 2.1, 0.3); t = np.minimum(t, rounded2(u - 6.4, y - 46, 2.1, 6.2, 0.3)) if side == 'r' else t; a = cut(a, np.maximum(t - 0.25, -2 - z), 0.1)
        h = rounded2(u - 9.6, y + 21.8, 6.5, 6.5, 0.6) if side == 'l' else np.minimum(length(u - 9.1, y + 21.9) - 4.15, rounded2(u - 9.1, y + 34.2, 6.5, 6.5, 0.6)); a = cut(a, np.maximum(h, -2 - z), 0.12)
        return cut(a, np.maximum(np.maximum(-plan(x, y, -2.0), np.maximum(36.0 - y, 4.0 - u)), np.abs(z + 6.4) - 4.6), 0.3)
    lo, hi = sorted((ox - s, ox + s * 36.5)); Part('joycon', body, (lo, -59, -15), (hi, 59, 1), 's2_body', 0.48, 1500, at)
    Part('shoulder', lambda x, y, z: both(np.maximum(plan(x, y, 0.5), np.maximum(36.6 - y, 4.6 - U(x))), np.maximum(np.abs(z + 6.4) - 4.3, -plan(x, y, -1.9)), 1.0), (lo, 35, -12), (hi, 60, 0), 's2_black', 0.36, 360, at)
    Part('trigger', lambda x, y, z: both(np.maximum(plan(x, y, -1.0), np.maximum(37 - y, 5 - U(x))), np.abs(z + 17) - 4.0, 2.0), (lo, 35, -23), (hi, 60, -11), 's2_black', 0.45, 260, at)
    Part('rail', lambda x, y, z: box(x, y, z, (ox - s * 0.15, 0, -4.6), (0.55, 113.5, 7.6), 0.2), (ox - 1, -58, -9), (ox + 1, 58, 0), 's2_' + side, 0.3, 30, at)
    cx = ox + s * CX
    Part('ring', lambda x, y, z: both(np.abs(length(x - cx, y - SY) - 8.9) - 0.68, np.abs(z + 0.5) - 1.6, 0.4), (cx - 11, SY - 11, -3), (cx + 11, SY + 11, 2), 's2_' + side, 0.22, 360, at)
    def stick(x, y, z):
        X = x - cx; Y = y - SY; r = length(X, Y); dome = ball(x, y, z, (cx, SY, -5.5), (8.2, 8.2, 7.4)); stem = np.maximum(r - 3.8, np.abs(z - 4) - 8); cap = both(r - 8.0, np.maximum(z - 13.6, 9.2 - z + 0.02 * r * r), 1.1); cap = cut(cap, np.maximum(ball(x, y, z, (cx, SY, 34.4), (21.6, 21.6, 21.6)), r - 6.2), 0.3)
        return union(union(dome, stem, 1.0), cut(cap, np.maximum(np.minimum(np.abs(X), np.abs(Y)) - 0.35, np.maximum(6.3 - r, 13.1 - z)), 0.1), 0.8)
    Part('stick', stick, (cx - 10, SY - 10, -8), (cx + 10, SY + 10, 15), 's2_black', 0.3, 560, at); knob('well', (cx, SY, -5.6), 8.4, 0.8, 's2_deep', e=0.1, at=at)
    for kx, ky in KEYS: knob('button', (ox + kx * s, ky, -0.3), 4.1, 4.0, 's2_key', e=0.55, light=160, at=at, dish=-0.3)
    block('sign', (ox + s * 6.4, 46, -0.3), (6.1, 2.0, 2.4), 's2_key', 0.3, at=at); G = '#b9bbc0'; D = '#0b0b0d'; z = 30; tri = drawn(lambda X, Y: np.maximum(-Y - 1.0, np.abs(X) * 0.87 + Y * 0.5 - 0.7), 4, 4, D)
    for i, (kx, ky) in enumerate(KEYS):
        if side == 'l': put(tri, (ox + kx * s, ky, z), 2.7, turn=(0, 90, -90, 180)[i], gloss=0.4, name='mark', frame=at)
        else: put(words('XYAB'[i], 'inter', G), (ox + kx * s, ky, z), 2.9, gloss=0.6, name='mark', frame=at)
    if side == 'l': block('capture', (ox - 9.6, -21.8, -0.9), (5.9, 5.9, 2.2), 's2_key', 0.4, at=at); put(drawn(lambda X, Y: np.abs(length(X, Y) - 1.9) - 0.1, 5, 5, D), (ox - 9.6, -21.8, z), 3.9, gloss=0.6, name='mark', frame=at)
    else:
        block('sign', (ox + 6.4, 46, -0.3), (2.0, 6.1, 2.4), 's2_key', 0.3, at=at); knob('home', (ox + 9.1, -21.9, -0.9), 3.85, 2.2, 's2_key', e=0.3, light=110, at=at); block('chat', (ox + 9.1, -34.2, -0.9), (5.9, 5.9, 2.2), 's2_key', 0.4, at=at); put(words('C', 'inter', D), (ox + 9.1, -34.2, z), 2.5, gloss=0.5, name='mark', frame=at)
        put(drawn(lambda X, Y: np.maximum(np.minimum(np.maximum(np.abs(X) - 1.1, np.abs(Y + 0.5) - 0.95), np.maximum(-Y + 0.1, np.abs(X) * 0.72 + Y * 0.69 - 1.25)), -np.maximum(np.abs(X) - 0.42, np.abs(Y + 0.55) - 0.42)), 4, 4, D), (ox + 9.1, -21.8, z), 3.6, gloss=0.5, name='mark', frame=at)


def pad(at=None):
    """The Joy-Con 2 grip: two long handles, glossy on the inside, behind the Joy-Con."""
    joycon('l', at); joycon('r', at); gy = np.linspace(-66, 52, 400); sm = lambda V: np.convolve(np.pad(V, 14, mode='edge'), np.ones(29) / 29, mode='valid'); I = lambda a, b: np.interp(gy, a, b); tip = np.sqrt(np.clip(1 - np.square(np.clip((-42 - gy) / 14.2, 0, 1)), 1e-4, 1)) * np.sqrt(np.clip(1 - np.square(np.clip((gy - 8) / 26, 0, 1)), 1e-4, 1))
    CX = sm(I([-56, -38, -10, 30], [57.0, 57.5, 54.5, 47])); HW = sm(I([-56, -38, -10, 30], [12, 14.0, 14.0, 12])) * tip; CZ = sm(I([-56, -38, -10, 30], [-25, -23, -20, -17])); HD = sm(I([-56, -38, -10, 30], [11, 13.5, 13.0, 8])) * tip
    def handle(x, y, z): q = np.asarray(y, F); f = lambda V: np.interp(q.ravel(), gy, V).reshape(q.shape).astype(F); X = (np.abs(x) - f(CX)) / f(HW); Z = (z - f(CZ)) / f(HD); return np.maximum((np.power(np.power(np.abs(X), 2.3) + np.power(np.abs(Z), 2.3), 1 / 2.3) - 1) * np.minimum(f(HW), f(HD)) * 0.9, np.maximum(y - 34.5, -56.3 - y))
    def frame(x, y, z): a = union(handle(x, y, z), box(x, y, z, (0, 2, -19.5), (104, 92, 9), 3), 4.0); return cut(a, np.maximum(np.maximum(rounded2(x, y, 119.5, 117, 30), 23.9 - np.abs(x)), -14.4 - z), 0.2)
    Part('frame', frame, (-74, -58, -38), (74, 50, -2), 's2_black', 0.58, 2200, at)
    Part('inlay', lambda x, y, z: np.maximum(np.maximum(frame(x, y, z) - 0.45, -0.8 - frame(x, y, z)), np.maximum(np.maximum(14.9 + z, -999) * 0 + np.abs(z + 20.5) - 5.5, np.maximum(np.maximum(-48 - y, y - 14), 59.5 - np.abs(x)))), (-74, -50, -28), (74, 16, -13), 's2_gloss', 0.42, 500, at)
    def mid(x, y, z):
        a = both(rounded2(x, y, 47.4, 116, 1.2), np.abs(z + 9) - 9.4, 1.0)
        for s in (-1, 1):
            for i in range(4): a = cut(a, np.maximum(np.maximum(np.abs(x - s * 21) - 0.8, np.abs(y - 6 + i * 4.0) - 0.8), 0.05 - z), 0.06)
        return a
    Part('middle', mid, (-25, -59, -20), (25, 59, 2), 's2_dock', 0.5, 420, at)
    C = '#0c0d0f'; put(art('w_Switch2', (0, 0, 1, 0.60), colour=C), (0, 6.0, 30), 31.7, gloss=0.35, name='emblem', frame=at); put(art('w_Switch2', (0, 0.665, 1, 1), colour=C), (0, -10.0, 30), 29.6, gloss=0.35, name='name', frame=at)
