"""
Nintendo Wii U WUP-101 (2012), black, with its GamePad WUP-010. Console 172 x 268.5 x 46 mm; GamePad 255.4 x 133 x 41 mm with the sticks.
Measured on Nintendo-Wii-U-Console-FL / BR (Evan-Amos, public domain) and Wii_U_Console_and_Gamepad (Takimata, CC BY-SA 3.0), the faces straightened on the known 137 x 77 mm screen. The GamePad's underside was not photographed: approximate.
"""
from kit import *
import nin

SETS = {'wiiu': dict(console=('wiiu_console', -55, 92, 20), pad=('wiiu_pad', 40, -95, -6), cam=(-3, 34, 1.0))}
mat('wu_top', '#3a3b3f', 0.36, 0.015, 0.15); mat('wu_gloss', '#0c0c0f', 0.07, 0, 0.9); mat('wu_front', '#2b2c30', 0.3, 0.01, 0.2); mat('wu_deep', '#050506', 0.8); mat('wu_sync', '#9e1f2a', 0.3); mat('wu_led', '#38a8ff', 0.3, glow=1.0); mat('wu_yellow', '#c9a322', 0.4); mat('wu_red', '#a8300f', 0.4); mat('wu_foot', '#1a1a1c', 0.8)
mat('wu_pad', '#121215', 0.12, 0, 0.8); mat('wu_screen', '#040507', 0.05, 0, 1.0); mat('wu_key', '#1d1d21', 0.25, 0, 0.5); mat('wu_rub', '#232327', 0.5)


def side(x, z): return length(np.maximum(np.abs(x) - 74.5, 0) * 2.0, np.maximum(np.abs(z - 24.2) - 0.8, 0)) - 21.0     # the long sides bulge like half rounds


def console():
    def prof(x, z): q = np.maximum(np.abs(x) - 73, 0) / 13.0; h = 21.9 * np.sqrt(np.clip(1 - q ** 2.6, 0, 1)); return np.where(np.abs(x) < 86, np.abs(z - 24.1) - h, 1.0) * np.where(np.abs(x) > 80, 0.45, 1.0) + np.maximum(np.abs(x) - 86, 0)
    def body(x, y, z):
        p = prof(x, z); a = both(p, np.abs(y - 134.25) - 134.25, 0.9); skin = np.maximum(p, np.abs(y - 134.25) - 134.25)
        for yy in (20, ): a = cut(a, np.maximum(np.abs(y - yy) - 0.25, -(skin + 0.5)), 0.1)
        a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 71.5) - 0.25, np.abs(z - 46) - 1.0), 20 - y), 0.1)
        sl = np.maximum(np.maximum(np.abs(x - 6.5) - 61.5, np.abs(z - 33.2) - 1.0 - 1.1 * np.clip(1 - np.abs(x - 6.5) / 45, 0, 1)), y - 8); a = cut(a, sl, 0.35)
        a = cut(a, np.maximum(np.abs(np.maximum(np.abs(x - 19) - 41.5, np.abs(z - 14.5) - 6.3)) - 0.28, y - 0.8), 0.1); a = cut(a, np.maximum(np.maximum(np.abs(x - 19) - 5, np.abs(z - 20.9) - 0.5), y - 0.9), 0.1)
        a = cut(a, np.maximum(rounded2(x + 70.5, z - 32.8, 12.6, 6.4, 3.0), y - 1.6), 0.2); a = cut(a, np.maximum(length(x + 70.5, z - 12.2) - 6.4, y - 1.6), 0.2); a = cut(a, np.maximum(length(x + 29, z - 13) - 2.5, y - 1.4), 0.4)
        for cz in (18.6, 39.4): a = cut(a, np.maximum(length(x + 70.5 + (0.5 if cz < 30 else -1.0), z - cz) - 0.6, y - 0.6), 0.1)
        # Right side: two grilles; on the top three little rows of slits over them.
        def grid(u, v, cu, cv, w, h, su, sv, bar): return np.maximum(np.maximum(vents(u, v, v, cu + su / 2, su, su - bar, 0), vents(v, u, u, cv + sv / 2, sv, sv - bar, 0)), np.maximum(np.abs(u - cu) - w / 2, np.abs(v - cv) - h / 2))
        a = cut(a, np.maximum(grid(y, z, 184, 24, 56, 28, 8.0, 4.0, 1.4), 79.5 - x), 0.25); a = cut(a, np.maximum(grid(y, z, 92, 20, 56, 16, 8.0, 4.0, 1.4), 79.5 - x), 0.25)
        a = cut(a, np.maximum(np.abs(np.maximum(np.abs(y - 138) - 82, np.abs(z - 23) - 17.5)) - 0.25, 81 - x), 0.1)
        a = cut(a, np.maximum(grid(y, x, 172, 66.5, 56, 9.5, 14.0, 3.17, 1.1), 42 - z), 0.2)
        # The back: fan grille and its sockets.
        a = cut(a, np.maximum(grid(x, z, -28, 24, 42, 34, 7.0, 4.9, 1.5), 260 - y), 0.2)
        for cx, cz, w, h in ((60, 25, 15, 14), (38, 31, 9, 8), (36, 17, 22, 8), (10.5, 15, 17, 7), (-66, 21, 12, 18)): a = cut(a, np.maximum(rounded2(x - cx, z - cz, w, h, 1.2), 258 - y), 0.2)
        return a
    Part('body', body, (-87, -1, 1), (87, 270, 48), 'wu_front', 0.62, 5200)
    # The matt cover on top and the glossy long sides, as thin skins over the body.
    Part('cover', lambda x, y, z: cut(np.maximum(np.maximum(np.abs(x) - 71.2, np.abs(y - 144.0) - 123.7), np.maximum(np.abs(z - 45.75) - 0.5, -99)), np.maximum(np.maximum(np.abs(y - 172) - 29, np.abs(x - 66.5) - 5.2), -99), 0.1), (-72, 19, 44), (72, 269, 47), 'wu_top', 0.5, 120)
    for s in (-1, 1): Part('side', lambda x, y, z, s=s: np.maximum(np.maximum(np.maximum(prof(x, z) - 0.28, -prof(x, z) - 2.6), 74.5 - x * s), np.maximum(np.abs(y - 144.2) - 123.8, (np.maximum(np.abs(y - 138) - 82.3, np.abs(z - 23) - 17.8) * -1) if s > 0 else -99)), (min(s * 74, s * 87), 19, 1), (max(s * 74, s * 87), 269, 48), 'wu_gloss', 0.45, 700)
    block('slotbed', (3.5, 7.6, 33.2), (134, 0.8, 5), 'wu_deep', 0.2); block('inside', (0, 140, 24), (150, 220, 30), 'wu_deep', 1, step=1.6, light=12)
    Part('eject', lambda x, y, z: both(rounded2(x + 70.5, z - 32.8, 11.8, 5.6, 2.6), np.abs(y - 1.4) - 1.6, 0.5), (-78, -1, 28), (-63, 4, 38), 'wu_gloss', 0.3, 120); knob('power', (-70.5, 1.4, 12.2), 6.0, 3.2, 'wu_gloss', 1, 0.6); knob('sync', (-29, 1.3, 13), 2.1, 1.8, 'wu_sync', 1, 0.5, light=60); knob('led', (-71.0, 0.35, 18.6), 0.5, 0.5, 'wu_led', 1, 0.1, 0.12, 24)
    block('dcin', (60, 261, 25), (14, 5, 13), 'wu_yellow', 0.5); block('sensor', (38, 261, 31), (8, 5, 7), 'wu_red', 0.5); block('avin', (36, 262, 17), (18, 5, 3), 'wu_front', 0.4); block('hdmiin', (10.5, 262, 15), (12, 5, 2), 'wu_front', 0.3); [block('usb', (-66, 262, 21 + d), (11, 6, 2.2), 'k_white', 0.3) for d in (-4.5, 4.5)]
    for x in (-62, 62):
        for y in (30, 240): knob('foot', (x, y, 1.5), 7, 3, 'wu_foot', light=60)
    G = '#a9abaf'; put(art('b_WiiU', (0, 0, 0.945, 1), colour='#b9bbbf'), (71.5, -20, 16.6), 17.5, 'front', gloss=0.8, name='name'); put(eject_sign(G), (-70.5, -20, 32.8), 2.6, 'front', gloss=0.8, name='sign'); put(power_sign('#d6d8da'), (-70.5, -20, 12.2), 5.2, 'front', gloss=0.8, name='sign')
    for t, x, z, w in (('DISC', -69.5, 37.4, 5.2), ('EJECT', -70.5, 28.2, 6.2), ('POWER', -70.0, 4.6, 7.0), ('SYNC', -28.5, 7.6, 5.0)): put(words(t, 'inter', '#8a8c90', 1.1), (x, -20, z), w, 'front', gloss=0.6, name='word')
    put(nin.nintendo_oval('#55575c'), (48, 254, 70), 30, gloss=0.6, name='maker')
    put(words('HDMI OUT', 'inter', '#77797d', 1.1), (10.5, 290, 20.6), 9, 'back', gloss=0.6, name='word'); put(words('AV MULTI OUT', 'inter', '#77797d', 1.1), (36, 290, 23.6), 13, 'back', gloss=0.6, name='word'); put(words('DC IN 15V', 'inter', '#77797d', 1.1), (60, 290, 34.2), 10, 'back', gloss=0.6, name='word')


def pad(at=None):
    LS = (-104.5, 36.0); RS = (104.5, 36.0); D = (-94.5, 7.5); K = (('X', 93.8, 16.6), ('Y', 83.4, 6.5), ('A', 104.2, 6.5), ('B', 93.8, -3.6))
    def plan(x, y): r = 42 + 3 * (y < 0); return rounded2(x, y, 255.4, 131.5, 42)
    def shell(x, y, z):
        d = plan(x, y); u = np.maximum(z + 0.00012 * np.square(np.maximum(np.abs(x) - 80, 0)) * 3, -18.5 - z); k = 6.0; a = length(np.maximum(d + k, 0), np.maximum(u + k, 0)) + np.minimum(np.maximum(d, u) + k, 0) - k
        for s in (-1, 1): a = union(a, both(rounded2(x - s * 98, y - 8, 44, 88, 16), np.abs(z + 17) - 8.5, 5.5), 4.0)
        a = union(a, both(rounded2(x, y - 30, 190, 22, 9), np.abs(z + 17) - 7.0, 4.5), 3.0)
        a = cut(a, np.maximum(np.abs(z + 9.5) - 0.24, -(d + 0.6)), 0.1); a = cut(a, np.maximum(np.maximum(np.abs(x) - 71.0, np.abs(y) - 41.5), -1.0 - z), 0.2)
        a = cut(a, np.maximum(rounded2(x, y - 55.3, 72.4, 9.2, 4.6), -0.8 - z), 0.15)
        for c in (LS, RS): r = length(x - c[0], y - c[1]); a = cut(a, np.maximum(r - 10.0 - 0.25 * np.maximum(z + 4, 0), -7.5 - z), 0.6)
        cr = np.minimum(np.maximum(np.abs(x - D[0]) - 12.3, np.abs(y - D[1]) - 4.5), np.maximum(np.abs(x - D[0]) - 4.5, np.abs(y - D[1]) - 12.3)); a = cut(a, np.maximum(cr, -3 - z), 0.3)
        for _, cx, cy in K: a = cut(a, np.maximum(length(x - cx, y - cy) - 5.3, -3 - z), 0.2)
        for cx, cy, r in ((82.6, -19.5, 3.6), (82.6, -32.2, 3.6), (-1.0, -53, 5.5), (65.3, -53.5, 3.5)): a = cut(a, np.maximum(length(x - cx, y - cy) - r, -3 - z), 0.2)
        a = cut(a, np.maximum(rounded2(x - 52.3, y + 53.5, 6.9, 6.9, 1.2), -3 - z), 0.2)
        for cx in (-84, 84): a = cut(a, np.maximum(rounded2(x - cx, y + 53, 5.0, 2.1, 1.0), -4 - z), 0.3)
        for cx in (-16, 39.5): a = cut(a, np.maximum(length(x - cx, y + 53.3) - 0.55, -1.5 - z), 0.1)
        for s in (-1, 1): a = cut(a, np.maximum(np.maximum(-(rounded2(x, y, 245, 121.5, 38)), np.maximum(58 - s * x, 22 - y)), np.abs(z + 8.0) - 4.6), 0.4)
        return a
    Part('shell', shell, (-129, -68, -27), (129, 68, 1), 'wu_pad', 0.62, 4200, at)
    block('screen', (0, 0, -0.9), (141.6, 82.6, 0.8), 'wu_screen', 0.25, light=12, at=at); Part('glass', lambda x, y, z: both(rounded2(x, y - 55.3, 71.8, 8.6, 4.3), np.abs(z + 0.7) - 0.5, 0.3), (-37, 50, -2), (37, 61, 0.5), 'wu_screen', 0.35, 90, at)
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(np.maximum(plan(x, y) - 0.45, np.maximum(59.5 - s * x, 24 - y)), np.maximum(np.abs(z + 8.0) - 4.1, -(rounded2(x, y, 246, 122, 38))), 1.2), (min(s * 58, s * 130), 22, -14), (max(s * 58, s * 130), 69, -2), 'wu_key', 0.42, 420, at); Part('trigger', lambda x, y, z, s=s: both(rounded2(x - s * 92, y - 50, 48, 20, 7), np.abs(z + 21) - 6, 3), (s * 92 - 26, 38, -29), (s * 92 + 26, 62, -14), 'wu_key', 0.5, 260, at)
    for c in (LS, RS):
        def stick(x, y, z, c=c): r = length(x - c[0], y - c[1]); return union(union(np.maximum(r - 3.8, np.abs(z - 2) - 8), ball(x, y, z, (c[0], c[1], -6.5), (9.3, 9.3, 7)), 1.0), cut(both(r - 7.9, np.maximum(z - 10.4, 6.2 - z + 0.02 * r * r), 1.2), ball(x, y, z, (c[0], c[1], 31.3), (21.5, 21.5, 21.5)), 0.5), 0.8)
        Part('stick', stick, (c[0] - 11, c[1] - 11, -9), (c[0] + 11, c[1] + 11, 12), 'wu_rub', 0.34, 460, at); knob('well', (c[0], c[1], -7.4), 10.2, 0.8, 'wu_deep', e=0.1, at=at)
    nin.cross(*D, 11.9, 8.2, 2.0, -2.8, at, 'wu_key')
    for t, cx, cy in K: knob('button', (cx, cy, -0.2), 4.9, 5.0, 'wu_key', e=0.7, light=180, at=at, dish=-0.5)
    for cx, cy, r in ((82.6, -19.5, 3.2), (82.6, -32.2, 3.2), (-1.0, -53, 5.0), (65.3, -53.5, 3.1)): knob('small', (cx, cy, -0.9), r, 2.9, 'wu_key', e=0.4, light=120, at=at)
    block('tv', (52.3, -53.5, -0.9), (6.2, 6.2, 2.9), 'wu_key', 0.9, at=at)
    G = '#b4b6ba'; z = 30
    for t, cx, cy in K: put(words(t, 'inter', G), (cx, cy, z), 3.0, gloss=0.8, name='sign', frame=at)
    bar = drawn(lambda X, Y: np.maximum(np.abs(X) - 1.2, np.abs(Y) - 0.22), 2.8, 2.8, G); plus = drawn(lambda X, Y: np.minimum(np.maximum(np.abs(X) - 1.2, np.abs(Y) - 0.22), np.maximum(np.abs(X) - 0.22, np.abs(Y) - 1.2)), 2.8, 2.8, G)
    put(plus, (82.6, -19.5, z), 2.4, gloss=0.8, name='sign', frame=at); put(bar, (82.6, -32.2, z), 2.4, gloss=0.8, name='sign', frame=at)
    put(drawn(lambda X, Y: np.minimum(np.abs(length(X, Y) - 3.9) - 0.35, np.maximum(np.minimum(np.maximum(np.abs(X) - 1.5, np.abs(Y + 0.7) - 1.3), np.maximum(-Y + 0.3, np.abs(X) * 0.72 + Y * 0.69 - 1.75)), -np.maximum(np.abs(X) - 0.5, np.abs(Y + 1.2) - 0.9))), 10, 10, G), (-1, -53, z), 8.6, gloss=0.8, name='sign', frame=at)
    put(power_sign('#d23a34'), (65.3, -53.5, z), 3.0, gloss=0.8, name='sign', frame=at); put(words('TV', 'inter', '#3ba7dc'), (52.3, -53.5, z), 4.0, gloss=0.8, name='sign', frame=at)
    put(drawn(lambda X, Y: np.minimum(np.abs(rounded2(X + 0.5, Y + 0.3, 9.6, 6.2, 1.0)) - 0.2, np.maximum(np.abs(rounded2(X - 0.5, Y - 0.3, 9.6, 6.2, 1.0)) - 0.2, 0.2 - rounded2(X + 0.5, Y + 0.3, 9.6, 6.2, 1.0))), 12, 9, '#85878b'), (-94.5, -24.5, z), 10.8, gloss=0.8, name='sign', frame=at)
    for dx, dy, h in ((0, 8.2, 1), (0, -8.2, 1), (8.2, 0, 0), (-8.2, 0, 0)): put(drawn(lambda X, Y: np.maximum(np.abs(X) - 0.2, np.abs(Y) - 2.0), 0.7, 4.3, '#55575b'), (D[0] + dx, D[1] + dy, z), 0.5, turn=0 if h else 90, gloss=0.8, name='mark', frame=at)
    for t, x, y, w in (('START', 82.6, -25.2, 6.4), ('SELECT', 82.6, -38.0, 7.4), ('HOME', -1, -60.3, 6.4), ('MIC', -16, -60.3, 4.0), ('BATTERY', 39.5, -60.6, 9.0), ('CONTROL', 52.3, -60.6, 9.4), ('POWER', 65.3, -60.6, 7.4)): put(words(t, 'inter', '#8f9195', 1.1), (x, y, z), w, gloss=0.7, name='word', frame=at)
    put(art('b_WiiU', (0, 0, 0.945, 1), colour='#a9abb0'), (-60.5, -52.5, z), 19.5, gloss=0.8, name='name', frame=at)
