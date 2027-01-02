"""
Nintendo GameCube DOL-001 (2001), indigo, and its controller DOL-003. 150 x 161 x 110 mm without the handle; controller 140 mm wide, 105 long.
Measured on Nintendo-GameCube-Console-FL / BR, GameCube-Set (Evan-Amos, public domain), GameCube_controller and Gamecube-controller-breakdown (front, back and both sides, flat; outline read off every 4 mm).
"""
from kit import *
import nin

SETS = {'gamecube': dict(console=('gamecube_console', -45, 72, 24), pad=('gamecube_pad', 66, -92, -14), cam=(0, 31, 1.06), plug='gamecube_plug', port=(-47.8, -1.0, 62.8), out=((0, 97, -13), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(-112, -45), (-100, -140), (20, -45)])}
mat('gc_body', '#50459a', 0.40, 0.03, 0.12); mat('gc_plate', '#c4c5c4', 0.42, 0.04); mat('gc_disc', '#0b0b0d', 0.14, 0, 0.7); mat('gc_deep', '#0a0910', 0.85); mat('gc_handle', '#1b1b1d', 0.5, 0.05); mat('gc_grey', '#c9cacc', 0.38, 0.02, 0.2); mat('gc_window', '#54555c', 0.25, 0, 0.5); mat('gc_foot', '#141416', 0.8)
mat('gc_pad', '#473a92', 0.34, 0.02, 0.25); mat('gc_a', '#10a374', 0.18, 0, 0.5); mat('gc_b', '#cf1f2c', 0.18, 0, 0.5); mat('gc_c', '#f2b60f', 0.25, 0, 0.4); mat('gc_z', '#2440b4', 0.25, 0, 0.4)
KEYS = (('power', -58.2, 118.3, 'gc_grey'), ('reset', -58.8, 24.8, 'gc_body'), ('open', 56.2, 24.8, 'gc_body')); PORTS = (-47.8, -19.8, 8.0, 36.0)


def console():
    def lid(x, y):
        front = 18 + 6 * np.square(np.clip(np.abs(x + 0.5) / 44, 0, 1)); d = np.maximum(np.abs(x + 0.5) - 57, front - y)
        for _, cx, cy, _ in KEYS: d = np.maximum(d, 11.0 - length(x - cx, y - cy))
        return d
    def body(x, y, z):
        a = box(x, y, z, (0, 77.5, 57.0), (150, 155, 106), 1.8); out = np.maximum(np.abs(x) - 75, np.abs(y - 77.5) - 77.5)
        a = cut(a, np.maximum(np.abs(z - 25.3) - 0.32, -(out + 0.55)), 0.12)
        a = cut(a, np.maximum(np.abs(lid(x, y)) - 0.38, 109.0 - z), 0.12)
        for _, cx, cy, _ in KEYS: a = cut(a, np.maximum(length(x - cx, y - cy) - 8.7, 107 - z), 0.25)
        a = cut(a, np.maximum(length(x + 1, y - 79) - 39.3, 109.0 - z), 0.2)
        e = np.maximum(ball(x, y, z, (-1, -24, 110), (60, 45.5, 60)), 15.0 + 0.002 * x * x - y + 0) ; a = cut(a, np.maximum(np.maximum(e, np.abs(x + 1) - 17), 107.5 - z), 0.2)
        g = np.maximum(np.maximum(vents(y, x, z, 80.2, 6.7, 4.9, 0), vents(z, x, y, 62.2, 6.9, 5.1, 0)), np.maximum(np.maximum(np.abs(y - 80.2) - 26.6, np.abs(z - 62.2) - 27.4), 66 - np.abs(x)))
        for cx in PORTS: a = cut(a, np.maximum(length(x - cx, z - 62.8) - 7.2, y - 11), 0.2)
        for o in (3.35, ): g = np.maximum(np.maximum(vents(y, x, z, 80.2 + o, 6.7, 4.9, 0), vents(z, x, y, 62.2 + 3.45, 6.9, 5.1, 0)), np.maximum(np.maximum(np.abs(y - 80.2) - 26.6, np.abs(z - 62.2) - 27.4), 61 - np.abs(x)))
        a = cut(a, g, 0.25); lip = ball(x, y, z, (0, 80.2, 31.5), (77.2, 24, 3.2)); a = union(a, np.maximum(lip, 60 - np.abs(x)), 0.8)
        for s, y0, y1 in ((1, 26, 52), (1, 82, 100)): a = cut(a, np.maximum(np.maximum(np.abs(np.maximum(np.maximum(y0 - y, y - y1), z - 23.5)) - 0.3, 74.4 - x), z - 25), 0.1)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 3) - 60.5 - 4.5 * (1 - np.square((z - 56) / 30.5)), np.abs(z - 56) - 30.8), y - 2.4), 0.25)
        return cut(a, np.maximum(np.maximum(np.abs(x) - 62, np.abs(z - 53) - 45), 146 - y), 0.6)
    Part('body', body, (-78, -1, 3), (78, 156, 111), 'gc_body', 0.62, 4200)
    def plate(x, y, z):
        d = np.maximum(np.abs(x + 3) - 60 - 4.5 * (1 - np.square((z - 56) / 30.5)), np.abs(z - 56) - 30.3); a = both(d * 0.95, np.abs(y - 1.6) - 2.8 + 0.00025 * np.square(x + 3), 1.1)
        for cx in PORTS: r = length(x - cx, z - 62.8); a = cut(a, np.maximum(r - 8.7 + 0.55 * np.maximum(y + 1.2, 0), y - 3.5), 0.4); a = cut(a, r - 6.7, 0.25)
        for cx in (-33.5, 18.0): a = cut(a, np.maximum(np.abs(rounded2(x - cx, z - 35.8, 37.5, 9.0, 0.8)) - 0.28, y + 0.4), 0.1); a = cut(a, np.maximum(np.maximum(rounded2(x - cx, z - 35.8, 37, 8.6, 0.8), np.abs(z - 35.8) - 99), y + 0.95), 0.15)
        for i, cx in enumerate(PORTS):
            for k in range(i + 1): a = union(a, ball(x, y, z, (cx + (k - i / 2) * 2.7, -1.0, 76.2), (0.85, 0.8, 0.85)), 0.2)
        return a
    Part('plate', plate, (-70, -3, 24), (64, 6, 88), 'gc_plate', 0.45, 1300)
    for cx in PORTS:
        Part('well', lambda x, y, z, cx=cx: cut(np.maximum(length(x - cx, z - 62.8) - 7.0, np.abs(y - 5.5) - 5), np.maximum(length(x - cx, z - 62.8) - 5.9, y - 9), 0.2), (cx - 8, -1, 55), (cx + 8, 12, 71), 'gc_handle', 0.4, 160); knob('wellbed', (cx, 9.4, 62.8), 6.2, 0.8, 'gc_deep', 1, 0.1)
        Part('pins', lambda x, y, z, cx=cx: np.maximum(np.maximum(np.abs(x - cx) - 3.6, np.abs(z - 62.4) - 1.6), np.abs(y - 6.4) - 2.8), (cx - 5, 3, 60), (cx + 5, 10, 65), 'gc_handle', 0.3, 40)
    for cx in (-47.5, 50): block('foot', (cx, 2.0, 2.8), (10, 5, 5.6), 'gc_foot', 0.8)
    for x in (-56, 56): knob('foot', (x, 140, 1.8), 7, 3.6, 'gc_foot', light=60)
    block('bottom', (0, 78, 2.6), (136, 140, 2), 'gc_body', 0.6, light=12); block('inside', (0, 80, 62), (128, 56, 57), 'gc_deep', 0.5, step=1.2, light=12)
    for s in (-1, 1):
        for i in (-1, 1): block('coil', (s * 65.5, 80 + i * 13, 62), (1.2, 2, 50), 'gc_handle', 0.3, light=12)
    for n, cx, cy, m in KEYS: knob('key', (cx, cy, 108.6), 8.25, 4.6 if n == 'power' else 3.8, m, e=0.8, light=200, dish=-0.5 if n == 'power' else 0.3)
    knob('disc', (-1, 79, 109.9), 38.9, 1.9, 'gc_disc', e=0.35, step=0.5, light=260); block('window', (-1, 19.5, 108.0), (35, 9, 1.0), 'gc_window', 0.2)
    # The back: a raised frame, the sockets low in it, and the black handle.
    def frame(x, y, z):
        a = both(rounded2(x, z - 51.5, 136, 99, 4), np.abs(y - 156) - 5.0, 1.5); a = cut(a, np.maximum(rounded2(x, z - 53.5, 119, 89, 2), 148.5 - y), 0.5); return a
    Part('frame', frame, (-70, 149, 0), (70, 163, 103), 'gc_body', 0.6, 420)
    def backwall(x, y, z):
        w = 151.5 - 0.0 * z; a = np.maximum(rounded2(x, z - 53.5, 120, 90, 2), np.abs(y - w + 1.5) - 2.0); v = np.maximum(vents(x, y, z, 0, 6, 3, 0), np.maximum(np.abs(x) - 42, np.abs(z - 15.5) - 4.5)); a = cut(a, v, 0.2)
        return a
    Part('backwall', backwall, (-61, 147, 7), (61, 155, 100), 'gc_body', 0.5, 260); block('ventbed', (0, 147.5, 15), (90, 1, 12), 'gc_deep', 0.2)
    socket('av', -44, 31, 152.4, wide=22, tall=10); socket('av', -14, 31, 152.4, wide=26, tall=10); socket('av', 20, 31, 152.4, wide=24, tall=10)
    for x, t, w in ((-44, 'DC IN 12V', 15), (-14, 'DIGITAL AV OUT', 23), (20, 'ANALOG AV OUT', 23)): put(words(t, 'helvb', '#4a3f92', 1.1), (x, 175, 41), w, 'back', gloss=0.6, name='word')
    def handle(x, y, z):
        q = np.sqrt(np.square((x - 0) / 60.0) + np.square((y - 152) / 46.0)); d = np.abs((q - 1) * 50 * 1.0 + 4.4) - 4.4; return both(d, np.maximum(np.abs(z - 76.7) - 12.7, 152.5 - y), 1.6)
    Part('handle', handle, (-62, 151, 62), (62, 199, 91), 'gc_handle', 0.6, 900)
    w = art('b_GameCube', (0.2465, 0.10, 1, 0.90), colour='#d8d8da'); put(w, (-1, 79, 130), 36, gloss=0.8, name='name'); put(nin.nintendo_oval('#6a5eb0'), (36, 139, 130), 27, gloss=0.6, name='maker')
    for t, cx, cy, tu in (('POWER', -44.5, 110, -58), ('RESET', -45, 30.5, 62), ('OPEN', 43, 31, -58)): put(words(t, 'helvb', '#655ab0', 1.25), (cx, cy, 130), 10, turn=tu, gloss=0.6, name='word')
    for t, cx in (('SLOT A', -24, ), ('SLOT B', 27.5, )): put(words(t, 'helvb', '#a3a4a4', 1.3), (cx, -9, 28.6), 9.5, 'front', gloss=0.6, name='word')


def pad(at=None):
    BH = (-42.3, 70.5); SH = (-23.0, 39.2)
    def hub(x, y):
        X = np.abs(x); a = length((X - 42.3), y - 70.5) - 24.9; b = length(X - 23.0, y - 39.2) - 17.5; k = 16.0; h = np.clip(0.5 + 0.5 * (b - a) / k, 0, 1); return b * (1 - h) + a * h - k * h * (1 - h)
    def face(x, y): return -2.2 - 0.0016 * np.square(y - 78) - 0.0006 * x * x
    gy = np.linspace(-6, 110, 500); f1 = lambda Y, V: np.convolve(np.pad(np.interp(gy, Y, V), 15, mode='edge'), np.ones(31) / 31, mode='valid')
    tip = np.sqrt(np.clip(1 - np.square(np.clip((14 - gy) / 14.0, 0, 1)), 1e-4, 1)); GX = f1([0, 8, 20, 40, 52, 70, 90], [58.8, 58.8, 58.4, 56.6, 54.4, 51.5, 48]); GW = f1([8, 20, 40, 52, 70, 90], [10.6, 11.2, 13.0, 14.4, 15.8, 14]) * tip; GZ = f1([0, 8, 20, 40, 55, 70, 90], [-38, -36.5, -33, -26.5, -22.5, -21, -21]); GD = f1([0, 8, 20, 40, 55, 70, 90], [19, 20, 21.5, 22.5, 20.5, 18, 15]) * tip
    def grips(x, y, z):
        q = np.asarray(y, F); s = q.shape; f = lambda V: np.interp(q.ravel(), gy, V).reshape(s).astype(F); X = (np.abs(x) - f(GX)) / f(GW); Z = (z - f(GZ)) / f(GD); return np.maximum((np.sqrt(X * X + Z * Z) - 1) * np.minimum(f(GW), f(GD)) * 0.9, np.maximum(y - 86, -0.1 - y))
    def top_edge(x): X = np.abs(x); return 104.6 - 0.0044 * X * X - 0.0000007 * X ** 4
    def bridge(x, y, z): low = 60 - 0.007 * x * x; d = np.maximum(np.maximum(y - top_edge(x), low - y), np.abs(x) - 56); u = np.maximum(z - face(x, y), -23 + 0.010 * np.square(y - 80) - z); k = 5.0; return length(np.maximum(d + k, 0), np.maximum(u + k, 0)) + np.minimum(np.maximum(d, u) + k, 0) - k
    L = (-43.0, 70.2); C = (22.6, 39.0); D = (-23.2, 39.2); A = (42.2, 70.0); B = (26.4, 62.0); ST = (-0.5, 69.2)
    def octo(X, Y, r, turn=22.5): q = math.radians(turn); u = X * math.cos(q) + Y * math.sin(q); v = -X * math.sin(q) + Y * math.cos(q); c = math.cos(math.radians(22.5)); return np.maximum(np.maximum(np.abs(u), np.abs(v)), (np.abs(u) + np.abs(v)) * 0.70711) - r * c
    def bean(x, y, mid): X = x - A[0]; Y = y - A[1]; q = np.arctan2(Y, X) - math.radians(mid); h = math.radians(14.5); qq = np.clip(q, -h, h) + math.radians(mid); return length(X - np.cos(qq) * 15.7, Y - np.sin(qq) * 15.7) - 3.95
    def shell(x, y, z):
        pods = np.maximum(ball(x, y, z, (39, 82, -27), (22, 21, 27)) if False else (np.sqrt(np.square((np.abs(x) - 39) / 22) + np.square((y - 80) / 21) + np.square((z + 28) / 26)) - 1) * 20, z + 14)
        a = union(bridge(x, y, z), pods, 7.0); g = grips(x, y, z); a = union(a, g, 6.0)
        zz = np.interp(np.asarray(y, F).ravel(), [0, 20, 40, 60, 80, 105], [-37, -32, -25, -18, -14, -11.5]).reshape(np.shape(y)); a = cut(a, np.maximum(np.abs(z - zz) - 0.24, -(a + 0.55)), 0.1)
        d = hub(x, y); deep = np.where(y > 54, -20.0, -13.0); u = np.maximum(z, -13.5 - np.clip((y - 50) * 0.5, 0, 7) - z); k = 2.6; h = length(np.maximum(d + k, 0), np.maximum(u + k, 0)) + np.minimum(np.maximum(d, u) + k, 0) - k
        h = cut(h, np.maximum(np.abs(z + 11.2) - 0.2, np.maximum(-(d + 0.5), y - 52)), 0.1); a = union(a, h, 0.5)
        r = length(x - L[0], y - L[1]); collar = np.maximum(both(r - 16.4 + 0.72 * np.maximum(z, 0) + 0.02 * np.square(np.maximum(z, 0)), np.maximum(z - 4.6, -3 - z), 1.0), -99); a = union(a, collar, 0.6); a = cut(a, np.maximum(octo(x - L[0], y - L[1], 11.6 + 0) - np.maximum(z - 2, 0) * 0.15, -9 - z), 0.35)
        a = cut(a, np.maximum(octo(x - C[0], y - C[1], 11.9) - np.maximum(z + 2, 0) * 0.3, -8 - z), 0.35)
        a = cut(a, np.maximum(ball(x, y, z, (D[0], D[1], 58), (59.3, 59.3, 59.3)), length(x - D[0], y - D[1]) - 11.8), 0.4); cr = np.minimum(np.maximum(np.abs(x - D[0]) - 9.8, np.abs(y - D[1]) - 3.6), np.maximum(np.abs(x - D[0]) - 3.6, np.abs(y - D[1]) - 9.8)); a = cut(a, np.maximum(cr, -6 - z), 0.3)
        a = cut(a, np.maximum(length(x - A[0], y - A[1]) - 8.5, -5 - z), 0.3); a = cut(a, np.maximum(length(x - B[0], y - B[1]) - 5.5, -5 - z), 0.3); a = cut(a, np.maximum(length(x - ST[0], y - ST[1]) - 3.6, -8 - z), 0.25)
        for m in (104, 12): a = cut(a, np.maximum(bean(x, y, m) - 0.4, -5 - z), 0.3)
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 46, 98, -25), (24, 22, 17), 3), 0.6)
        q = np.maximum(np.maximum(np.abs(x - 46) - 12.5, 88 - y), np.abs(z + 9.0) - 3.9); return cut(a, q, 0.4)
    Part('shell', shell, (-71, -1, -57), (71, 106, 7), 'gc_pad', 0.5, 7000, at)
    knob('button', (A[0], A[1], 0.6), 8.0, 7.6, 'gc_a', e=1.1, light=300, at=at, dish=-1.1); knob('button', (B[0], B[1], 0.3), 5.05, 6.4, 'gc_b', e=0.9, light=220, at=at, dish=-0.7); knob('button', (ST[0], ST[1], -3.6), 3.15, 6.4, 'gc_grey', e=0.7, light=140, at=at, dish=-0.4)
    for m, c in ((104, 'Y'), (12, 'X')): cx = A[0] + 15.7 * math.cos(math.radians(m)); cy = A[1] + 15.7 * math.sin(math.radians(m)); Part('bean', lambda x, y, z, m=m: rim(bean(x, y, m), np.maximum(z - 3.8, -4 - z), 1.2), (cx - 10, cy - 10, -5), (cx + 10, cy + 10, 5), 'gc_grey', 0.32, 300, at)
    def stick(x, y, z, c, m):
        X = x - c[0]; Y = y - c[1]; r = length(X, Y); w = 0 if MODE['plain'] else 0.3 * np.cos(r * 2 * math.pi / 2.1) * (r < 6.6)
        if m == 'L': base = np.maximum(octo(X, Y, 11.0) + 0.10 * np.maximum(z, 0), np.maximum(z - 2.0 + 0.012 * r * r, -8 - z)); stem = np.maximum(r - 4.3, np.maximum(-8 - z, z - 10)); cap = both(r - 8.0, np.maximum(z - 12.6 + 0.006 * r * r - w, 8.6 - z + 0.02 * r * r), 1.1); return union(union(base, stem, 1.5), cap, 0.8)
        base = np.maximum(octo(X, Y, 11.3), np.maximum(z + 0.8 + 0.012 * r * r, -7.5 - z)); nub = both(r - 6.0, np.maximum(z - 5.2 + 0.02 * r * r, -6 - z), 1.4); return union(base, nub, 1.0)
    Part('stick', lambda x, y, z: stick(x, y, z, L, 'L'), (L[0] - 12, L[1] - 12, -9), (L[0] + 12, L[1] + 12, 14), 'gc_grey', 0.32, 760, at); Part('cstick', lambda x, y, z: stick(x, y, z, C, 'C'), (C[0] - 12.5, C[1] - 12.5, -8.5), (C[0] + 12.5, C[1] + 12.5, 7), 'gc_c', 0.34, 480, at)
    nin.cross(*D, 9.15, 6.2, 1.9, -6, at, 'gc_grey')
    for s in (-1, 1):
        def trig(x, y, z, s=s): X = x - s * 45.5; return both(both(np.abs(X) - 11.2, np.abs(z + 25) - 7.6, 2.5), np.maximum(y - 100.0 + 0.017 * X * X + 0.05 * np.square(np.minimum(np.abs(z + 25) - 8, 0)) * 1.0 * 0.6 + 0.016 * X * X, 84 - y), 1.3)
        Part('trigger', trig, (s * 45.5 - 13, 83, -34), (s * 45.5 + 13, 103, -16), 'gc_grey', 0.45, 420, at)
    Part('zkey', lambda x, y, z: both(both(np.abs(x - 46) - 12, np.abs(z + 9.0) - 3.5, 1.5), np.maximum(y - 102.4 + 0.0072 * np.square(x - 28), 86 - y), 0.9), (32, 85, -14), (60, 103, -4), 'gc_z', 0.38, 260, at)
    put(art('b_GameCube', (0.2465, 0.10, 1, 0.90), colour='#dcdce0'), (0, 93.6, 30), 34, gloss=0.6, name='name', frame=at); put(words('START/PAUSE', 'helvi', '#5b4fa6', 0.62), (0, 76.2, 30), 16.5, gloss=0.6, name='word', frame=at)
    for t, x, y, w, c in (('A', 42.2, 70, 3.2, '#0c7f5a'), ('B', 26.4, 62, 2.6, '#8f121c'), ('Y', 38.3, 85.2, 3.0, '#9fa0a4'), ('X', 57.6, 73.3, 3.0, '#9fa0a4'), ('C', 22.6, 39, 2.6, '#c08a08')): put(words(t, 'helvi', c, 0.68), (x, y, 30), w, gloss=0.7, name='mark', frame=at)
    tri = drawn(lambda X, Y: np.abs(np.maximum(-Y - 1.3, np.abs(X) * 0.87 + Y * 0.5 - 0.8)) - 0.15, 5, 5, '#9a9ba0')
    for i, (dx, dy) in enumerate(((0, 6.2), (-6.2, 0), (0, -6.2), (6.2, 0))): put(tri, (D[0] + dx, D[1] + dy, 30), 3.2, turn=i * 90, gloss=0.6, name='mark', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(x, z + 13) - 3.0, np.abs(y - 102) - 4), (-4, 97, -17), (4, 107, -9), 'nn_wire', 0.4, 80, at)


def plug():
    """A round purple plug with two flat sides."""
    def grip(x, y, z): a = both(np.maximum(length(x, z) - 8.2, np.abs(x) - 7.2), np.abs(y + 15) - 15.5, 1.2); a = cut(a, np.maximum(np.abs(y + 24) - 0.35, -(length(x, z) - 7.5)), 0.1); return union(a, np.maximum(length(x, z) - 5.6, np.abs(y - 2) - 4), 0.3)
    Part('grip', grip, (-9.5, -32, -9.5), (9.5, 7, 9.5), 'gc_body', 0.42, 420); Part('boot', lambda x, y, z: np.maximum(length(x, z) - 3.4, np.abs(y + 33) - 4), (-5, -38, -5), (5, -28, 5), 'nn_wire', 0.38, 100)
