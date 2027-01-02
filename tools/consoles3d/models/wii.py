"""
Nintendo Wii RVL-001 (2006), white, leaning in its grey stand, with the Wii Remote and the Nunchuk. Body 44 x 157 x 215 mm; remote 36.2 x 148 x 30.8 mm.
Measured on Wii-console, Wii-Console-Back, Nintendo-Wii-Remote-wNunchuk, Wii_Remote_Image (Commons). Front positions +-3 mm; the Nunchuk from one photo and its given size (38 x 113 x 37 mm).
"""
from kit import *
import nin

SETS = {'wii': dict(console=('wii_console', -62, 48, 30), pad=('wii_pad', 88, -62, 14), cam=(-4, 27, 1.0))}
mat('wi_body', '#dcdddd', 0.20, 0, 0.5); mat('wi_front', '#d3d4d4', 0.34, 0.02); mat('wi_trough', '#c5c8ca', 0.3, 0.01); mat('wi_glow', '#9fd8f2', 0.3, glow=0.35); mat('wi_slot', '#050506', 0.6); mat('wi_led', '#5fd43a', 0.3, glow=0.9); mat('wi_stand', '#8f9092', 0.38, 0.03); mat('wi_foot', '#26272a', 0.7); mat('wi_disc', '#a9b0b4', 0.06, 0, 0.8); mat('wi_orange', '#c0451d', 0.4)
mat('wi_pad', '#dedfdf', 0.24, 0, 0.4); mat('wi_key', '#d5d6d7', 0.3, 0, 0.2); mat('wi_a', '#b3b6bb', 0.08, 0, 0.9); mat('wi_black', '#1c1c1e', 0.4); mat('wi_lead', '#d0d0ce', 0.45); mat('wi_lit', '#3f8ff0', 0.3, glow=1.0)
M = pose((0, 9, 44.5), 0, -9.0)


def console():
    G = '#6f7173'
    def body(x, y, z):
        a = box(x, y, z, (0, 107.7, 78.5), (44, 215.4, 157), 1.6); out = np.maximum(np.maximum(np.abs(x) - 22, np.abs(z - 78.5) - 78.5), np.abs(y - 107.7) - 107.7)
        a = cut(a, np.maximum(np.abs(y - 9.0) - 0.28, -(out + 0.6)), 0.1)                                          # the front bezel's joint
        a = cut(a, np.maximum(np.maximum(np.abs(z - 153.8) - 0.3, np.abs(y - 110) - 96), 21.2 - np.abs(x)), 0.1)     # the long flap
        for yy in (62, 148): a = cut(a, np.maximum(np.maximum(np.abs(y - yy) - 9, np.abs(z - 154.5) - 1.1), 20.9 - x), 0.3)
        a = cut(a, np.maximum(rounded2(x - 9, z - 79, 11.8, 137, 5.9), y - 1.0), 1.2); a = cut(a, np.maximum(rounded2(x - 9.2, z - 79.2, 7.0, 131.5, 3.5), y - 9), 0.3)
        for cx, cz, w, h in ((-14.2, 140.4, 13.4, 6.4), (-14.2, 125.6, 13.4, 5.8), (-14.6, 18.0, 13.2, 6.2)): a = cut(a, np.maximum(rounded2(x - cx, z - cz, w, h, 0.9), y - 2.4), 0.15)
        a = cut(a, np.maximum(np.maximum(np.abs(rounded2(x + 15.0, z - 78, 13.6, 64.5, 1)) - 0.26, x - 99), y - 0.7), 0.1); a = cut(a, np.maximum(np.maximum(np.abs(x + 8.3) - 0.5, np.abs(z - 78) - 8), y - 0.8), 0.15)
        # Left side: the flaps over the older controller and card sockets.
        a = cut(a, np.maximum(np.maximum(np.abs(np.maximum(np.abs(y - 14) - 2, np.abs(z - 78) - 68)) - 0.26, x + 21.4), -99), 0.1)
        for zz in (38, 66, 92, 118): a = cut(a, np.maximum(np.maximum(np.abs(z - zz) - 0.3, np.abs(y - 14) - 2.4), x + 21.4), 0.1)
        v = np.maximum(np.maximum(vents(x, y, z, 2.3, 6.5, 4.9, 0), vents(x, y, z, 83.5, 6.9, 5.2, 2)), np.maximum(np.maximum(np.abs(x - 2.3) - 15.8, np.abs(z - 83.5) - 17.0), 206 - y)); a = cut(a, v, 0.2)
        for cx, cz, w, h in ((-0.5, 139.5, 15, 15.5), (-7.5, 44.5, 13, 23.5), (-5.5, 22.0, 14.5, 10.5), (6.5, 44.5, 7.5, 8.5)): a = cut(a, np.maximum(rounded2(x - cx, z - cz, w, h, 1.4), 205 - y), 0.25)
        return a
    Part('body', body, (-23, -1, -1), (23, 217, 158), 'wi_body', 0.62, 4600, M)
    block('slotbed', (9.2, 7.6, 79.2), (8, 0.8, 133), 'wi_slot', 0.2, at=M); Part('trough', lambda x, y, z: cut(np.maximum(rounded2(x - 9.2, z - 79.2, 7.7, 132.2, 3.8), np.abs(y - 2.2) - 1.3), rounded2(x - 9.2, z - 79.2, 6.3, 130.8, 3.1), 0.1), (4, 0, 11), (15, 4.4, 147), 'wi_glow', 0.3, 260, M)
    for cx, cz, w, h in ((-14.2, 140.4, 12.8, 5.8), (-14.2, 125.6, 12.8, 5.2), (-14.6, 18.0, 12.6, 5.6)): block('key', (cx, 0.9, cz), (w, 3.4, h), 'wi_front', 0.7, at=M)
    knob('led', (-18.7, -0.75, 140.4), 0.75, 0.5, 'wi_led', 1, 0.15, 0.14, 24, M)
    block('grille', (2.3, 205.4, 83.5), (34, 0.8, 36), 'wi_slot', 0.2, at=M); block('usbbed', (-0.5, 205.6, 139.5), (16, 0.8, 16), 'wi_slot', 0.2, at=M); block('avbed', (-7.5, 205.6, 44.5), (14, 0.8, 24.5), 'wi_slot', 0.2, at=M); block('dcbed', (-5.5, 205.6, 22), (15, 0.8, 11), 'wi_slot', 0.2, at=M); block('sensor', (6.5, 206.2, 44.5), (6.6, 1.6, 7.6), 'wi_orange', 0.5, at=M)
    for s in (-1, 1): block('usb', (-0.5 + s * 3.4, 210, 139.5), (2.2, 9, 12), 'wi_black', 0.4, at=M); knob('dcpin', (-5.5 + s * 2.7, 209, 22), 1.0, 7, 'k_steel', 1, 0.3, 0.25, 30, M)
    block('avtongue', (-7.5, 210, 44.5), (3.0, 9, 18), 'wi_black', 0.4, at=M)
    put(art('b_Wii', colour=G), (-14.6, -20, 8.6), 11.4, 'front', gloss=0.5, name='name', frame=M)
    for t, cx, cz, w in (('POWER', -14.2, 135.3, 7.6), ('RESET', -14.2, 120.8, 7.0), ('EJECT', -14.6, 23.3, 7.0)): put(words(t, 'inter', G, 1.1), (cx, -20, cz), w, 'front', gloss=0.5, name='word', frame=M)
    put(power_sign(G), (-12.6, -20, 140.4), 2.9, 'front', gloss=0.5, name='sign', frame=M); put(eject_sign(G), (-14.6, -20, 18.0), 3.0, 'front', gloss=0.5, name='sign', frame=M)
    put(nin.nintendo_oval('#c2c4c5'), (60, 190, 146), 24, 'right', gloss=0.7, name='maker', frame=M)
    # The stand: a grey tray leaning like the console, open at the back for the plugs, on a clear round plate.
    def stand(x, y, z):
        lean = math.tan(math.radians(9.0)) * z; Y = y - lean; a = both(np.maximum(np.abs(x) - 27.7, np.maximum(-Y, Y - 225.6)), np.maximum(z - 44.5, 3 - z), 0.9)
        u = (y - 9) * math.cos(math.radians(9)) - (z - 44.5) * math.sin(math.radians(9)); w = (y - 9) * math.sin(math.radians(9)) + (z - 44.5) * math.cos(math.radians(9)); a = cut(a, np.maximum(np.maximum(np.abs(x) - 22.4, -0.4 - u), -0.3 - w), 0.3)
        return cut(a, np.maximum(np.maximum(np.abs(x) - 19.5, 205 - y), 12 - z), 0.4)
    Part('stand', stand, (-29, -1, 2), (29, 235, 49), 'wi_stand', 0.55, 900)
    for y in (26, 202): block('foot', (0, y, 1.8), (48, 38, 3.4), 'wi_foot', 0.8)
    Part('plate', lambda x, y, z: rim(length(x, y - 112) - 65, np.abs(z - 1.2) - 1.2, 0.6), (-67, 45, -1), (67, 179, 4), 'wi_disc', 0.55, 300)


def pad(at=None):
    low = -30.8; R = pose((0, 0, 0), 0, 0)
    tilt = math.degrees(math.asin(6.6 / 104)); R = pose((26, 0, 0), 0, tilt); R[2, 3] = low - min((R[2, 1] * y + R[2, 2] * z) for y, z in ((0, -24), (112, low)))
    def remote(x, y, z):
        d = rounded2(x, y - 74, 36.2, 148, 4.5); up = np.maximum(z + 0.0035 * np.square(np.maximum(np.abs(x) - 6, 0)), 0) * 0; a = both(rim(d, np.abs(z + 12) - 12, 2.8), np.sqrt(np.square(x / 1.0) + np.square(z - 30)) * 0 + z + 0.0016 * x * x, 1.0)
        under = np.maximum(both(both(np.abs(x) - 12.5 - 0.0 * z, np.maximum(y - 131, 96 - y) * 0.8, 3.0), np.maximum(-30.8 + 0.020 * np.square(y - 110) * (y > 110) + 0.055 * np.square(y - 110) * (y <= 110) - z, z + 20), 2.5), -99); a = union(a, under, 2.5)
        a = cut(a, np.maximum(np.abs(z + 9.5) - 0.24, -(d + 0.55)), 0.1)
        for cx, cy, r in ((0, 98.5, 6.6), (-10.3, 75, 3.3), (0, 75, 3.5), (10.3, 75, 3.3), (0, 37.5, 4.4), (0, 25, 4.4), (-10.6, 138, 3.4)): a = cut(a, np.maximum(length(x - cx, y - cy) - r, -2.5 - z), 0.2)
        cr = np.minimum(np.maximum(np.abs(x) - 10.0, np.abs(y - 122.5) - 3.7), np.maximum(np.abs(x) - 3.7, np.abs(y - 122.5) - 10.0)); a = cut(a, np.maximum(cr, -2.5 - z), 0.25)
        px = np.abs((x + 1.6) % 3.2 - 1.6); py = np.abs((y - 56.5 + 1.6) % 3.2 - 1.6); dots = np.maximum(np.maximum(length(px, py) - 0.72, np.maximum(np.abs(x) - 5.6, np.abs(y - 56.5) - 7.4)), -1.6 - z); a = cut(a, fine(dots), 0.1)
        for cx in (-9.8, -3.3, 3.3, 9.8): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - 0.95, np.abs(y - 15.2) - 0.95), -0.8 - z), 0.08)
        return cut(a, box(x, y, z, (0, 0, -13.5), (17, 14, 8.5), 1), 0.3)
    Part('remote', remote, (-19, -1, -32), (19, 149, 1), 'wi_pad', 0.42, 2200, R)
    for i, cx in enumerate((-9.8, -3.3, 3.3, 9.8)): block('light', (cx, 15.2, -0.9), (1.9, 1.9, 0.9), 'wi_lit' if i == 0 else 'wi_black', 0.1, at=R)
    block('conn', (0, 5.0, -13.5), (16.5, 0.8, 8), 'wi_black', 0.2, at=R); block('speaker', (0, 56.5, -2.0), (13, 17, 0.6), 'wi_black', 0.1, at=R)
    nin.cross(0, 122.5, 9.5, 6.5, 1.5, -2.4, R, 'wi_key')
    knob('a', (0, 98.5, -0.5), 6.1, 4.0, 'wi_a', e=0.9, light=240, at=R, dish=-0.8)
    for cx, cy, r in ((-10.3, 75, 2.95), (0, 75, 3.1), (10.3, 75, 2.95), (0, 37.5, 4.0), (0, 25, 4.0), (-10.6, 138, 3.0)): knob('key', (cx, cy, -0.7), r, 3.2, 'wi_key', e=0.5, light=140, at=R, dish=-0.25)
    G = '#8d9195'; z = 20; bar = lambda w, h: drawn(lambda X, Y: np.maximum(np.abs(X) - w, np.abs(Y) - h), 2.6, 2.6, G); plus = drawn(lambda X, Y: np.minimum(np.maximum(np.abs(X) - 1.1, np.abs(Y) - 0.2), np.maximum(np.abs(X) - 0.2, np.abs(Y) - 1.1)), 2.6, 2.6, G)
    put(power_sign('#cc4a44'), (-10.6, 138, z), 3.1, gloss=0.6, name='sign', frame=R); put(drawn(lambda X, Y: np.minimum(np.maximum(np.abs(X) - 1.0, np.abs(Y + 0.5) - 0.85), np.maximum(-Y + 0.1, np.abs(X) * 0.75 + Y * 0.66 - 1.1)), 4, 4, '#4bb4e0'), (0, 75, z), 3.1, gloss=0.6, name='sign', frame=R)
    put(bar(1.1, 0.2), (-10.3, 75, z), 2.2, gloss=0.6, name='sign', frame=R); put(plus, (10.3, 75, z), 2.2, gloss=0.6, name='sign', frame=R)
    for t, y, w, f in (('1', 37.5, 0.9, 'inter'), ('2', 25, 1.5, 'inter')): put(words(t, f, G), (0, y, z), w, gloss=0.6, name='sign', frame=R)
    put(words('A', 'inter', '#8b9098'), (0, 98.5, z), 3.2, gloss=0.8, name='sign', frame=R); put(words('POWER', 'inter', G, 1.1), (-10.6, 133.2, z), 5.6, gloss=0.6, name='word', frame=R); put(words('HOME', 'inter', G, 1.1), (0, 70.0, z), 5.0, gloss=0.6, name='word', frame=R)
    put(art('b_Wii', colour='#9a9da1'), (0, 7.6, z), 9.6, gloss=0.5, name='name', frame=R)
    for dx, dy, h in ((0, 6.3, 1), (0, -6.3, 1), (6.3, 0, 0), (-6.3, 0, 0)): put(drawn(lambda X, Y: np.maximum(np.abs(X) - 0.16, np.abs(Y) - 1.3), 0.6, 2.8, '#b9bcbf'), (dx, 122.5 + dy, z), 0.4, turn=0 if h else 90, gloss=0.6, name='mark', frame=R)
    # The Nunchuk, lying on its belly to the left, its lead run to the remote's foot.
    N = pose((-34, 16, low), 9, 0); gy = np.linspace(-4, 118, 400); sm = lambda V: np.convolve(np.pad(V, 14, mode='edge'), np.ones(29) / 29, mode='valid'); I = lambda a, b: np.interp(gy, a, b)
    cap = lambda a, n: np.sqrt(np.clip(1 - np.square(np.clip((a - gy) / n, 0, 1)), 1e-4, 1)) * np.sqrt(np.clip(1 - np.square(np.clip((gy - 101) / 12.6, 0, 1)), 1e-4, 1)); HW = sm(I([0, 12, 35, 60, 85, 113], [9.5, 11.5, 15.6, 18.2, 19.1, 18.4])) * cap(9, 9.5); TOP = sm(I([0, 12, 30, 55, 80, 100, 113], [13, 18, 25.5, 32.5, 36, 35.5, 33])); BOT = sm(I([0, 12, 30, 50, 66, 82, 100, 113], [2.5, 0.8, 0, 1.5, 5.5, 10.5, 12, 12]))
    def nunchuk(x, y, z):
        q = np.asarray(y, F); f = lambda V: np.interp(q.ravel(), gy, V).reshape(q.shape).astype(F); t = f(TOP); b = f(BOT); hw = f(HW); m = b + (t - b) * 0.52; X = np.abs(x) / hw; Z = np.where(z > m, (z - m) / ((t - m)), (m - z) / ((m - b))); a = (np.power(np.power(X, 2.3) + np.power(Z, 2.3), 1 / 2.3) - 1) * np.minimum(hw, (t - b) / 2) * 0.9
        a = np.maximum(a, np.maximum(-0.3 - y, y - 113.2)); a = cut(a, np.maximum(np.abs(z - m - 2.5) - 0.22, -(a + 0.5)), 0.1); a = cut(a, np.maximum(length(x, y - 90) - 9.6, 33.0 - z), 0.6); return cut(a, np.maximum(length(x, y - 90) - 6.3, 27 - z), 0.4)
    Part('nunchuk', nunchuk, (-20.5, -1, -1), (20.5, 114.5, 38), 'wi_pad', 0.45, 2200, N)
    Part('nstick', lambda x, y, z: (lambda r: union(union(np.maximum(length(x, y - 90) - 3.4, np.abs(z - 36) - 7), ball(x, y, z, (0, 90, 28), (7.5, 7.5, 7.0)), 1.0), both(r - 7.6, np.maximum(z - 47.2 + 0.25 * np.clip((r - 4.0) * 1, 0, 1), 43.4 - z + 0.02 * r * r), 1.1), 0.8))(length(x, y - 90)), (-9, 81, 21), (9, 99, 49), 'wi_pad', 0.32, 460, N)
    Part('ckey', lambda x, y, z: both(rounded2(x, z - 29.0, 13.5, 6.0, 2.6), np.abs(y - 111.6) - 3.0, 0.9), (-8, 107, 25), (8, 116, 33), 'wi_key', 0.33, 180, N); Part('zkey', lambda x, y, z: both(rounded2(x, z - 18.2, 19.5, 11.5, 2.4), np.abs(y - 111.2) - 4.0, 1.2), (-11, 105, 11), (11, 117, 26), 'wi_key', 0.36, 220, N)
    for t, cz in (('C', 29.0), ('Z', 18.2)): put(words(t, 'inter', G), (0, 140, cz), 2.3, 'back', gloss=0.6, name='sign', frame=N)
    Part('nneck', lambda x, y, z: cut(np.maximum(length(x, z - 7.6) - 3.6 + 0.10 * np.maximum(-y - 4, 0), np.abs(y + 5) - 8), fine(np.maximum(vents(x, y, z, -3, 2.8, 1.1, 1), 2.6 - length(x, z - 7.6))), 0.2), (-5, -14, 3), (5, 4, 13), 'wi_lead', 0.34, 200, N)
    s = (N @ np.array([0, -12, 7.6, 1]))[:3]; s2 = (N @ np.array([0, -26, 3.5, 1]))[:3]; e = (R @ np.array([0, -18, -13.5, 1]))[:3]; e2 = (R @ np.array([0, -28, -15.5, 1]))[:3]; zz = low + 2.0
    tube('lead', [s, s2, (-24, -42, zz), (-2, -62, zz), (22, -52, zz), e2, e], 1.9, 'wi_lead', n=90, at=None if at is None else at)
    Part('nplug', lambda x, y, z: cut(both(rounded2(x, z + 13.5, 21, 14.5, 3.5), np.abs(y + 9) - 9.6, 1.8), np.maximum(np.abs(np.abs(x) - 8.6) - 0.25, 3 - 99 * 0 - np.abs(z + 13.5)), 0.1), (-12, -20, -22), (12, 2, -5), 'wi_pad', 0.42, 300, R)
