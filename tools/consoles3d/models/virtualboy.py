"""
Nintendo Virtual Boy VUE-001 (1995) on its stand, with its two-handed controller. Head 254 x 214 x 110 mm (magazine figures, see nintendo.json).
After Virtual-Boy-wController, -Set, -Stand-FL, -Visor-FL / BR, -Controller (Evan-Amos, public domain) and VoltCap's straight front picture (console_hw/virtualboy).
The stand and the controller have no published size: scaled from the same photos against the head and the cross key, +-4 mm.
"""
from kit import *
import nin

ST = 62.0     # where the stand stands under the head, from its front
SETS = {'virtualboy': dict(console=('virtualboy_console', -52, 30, 20), pad=('virtualboy_pad', 118, -92, -16), cam=(-4, 15, 1.04), start=((-82, 52, 116), (0.0, -0.05, -1.0)), out=((4, 12, -11), (0, 1, 0)), r=2.0, mt='vb_wire', via=[(-118, -60), (-70, -128), (30, -60), (100, -20)])}
mat('vb_red', '#b40f17', 0.3, 0.012, 0.4); mat('vb_black', '#151517', 0.42, 0.03); mat('vb_grey', '#5d5c61', 0.45, 0.02); mat('vb_cloth', '#141416', 0.95, 0.12); mat('vb_deep', '#050506', 0.8); mat('vb_glass', '#1b0a10', 0.06, 0, 1.0); mat('vb_wire', '#101012', 0.5); mat('vb_rod', '#0e0e10', 0.3, 0, 0.4); mat('vb_rub', '#131315', 0.85)
mat('vb_pad', '#1a1a1c', 0.5, 0.03); mat('vb_hand', '#0e0e10', 0.28, 0.01, 0.4); mat('vb_key', '#141416', 0.3, 0.005, 0.3); mat('vb_ab', '#a3061d', 0.25, 0, 0.5); mat('vb_ss', '#8e8c91', 0.4); mat('vb_pack', '#3c3b3e', 0.5, 0.03)


BX = np.linspace(0, 140, 281); BZ = np.convolve(np.pad(np.interp(np.abs(np.linspace(-20, 160, 361)), [0, 36, 46, 120, 160], [9.5, -3.6, -4.8, 0, 0]), 8, mode='edge'), np.ones(17) / 17, mode='valid')[40:321]


def brow(x):
    """The red shell's lower edge: dips beside the nose, rises over it."""
    a = np.asarray(np.abs(x), F); return (205.0 + np.interp(a.ravel(), BX, BZ).reshape(a.shape)).astype(F)


def slab(x, y, w, front, back, k):
    """A plan with two bevelled-round front corners."""
    qx = np.abs(x) - w + k; qy = front - y + k; d = length(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - k; return np.maximum(d, y - back)


def console():
    def red(x, y, z):
        t = np.clip((z - 228) / 50, 0, 1); upper = np.maximum(slab(x, y, 119 - 19 * t, 7 + 14 * t, 112, 16) * 0.93, np.maximum(z - 278 + 3.5 * np.square(x / 100), brow(x) + 1.0 - z)); upper = np.maximum(upper, ((z - 278) * 0.8 + (20 - y) * 0.6 + 1.5))
        b = brow(x); brim = both(slab(x, y, 125, 0, 104, 15), np.maximum(z - b * 0.72 - 205 * 0.28 - 23.0, b - z), 4.0); a = union(upper, brim, 3.0)
        a = cut(a, np.maximum(np.abs(np.abs(x) - 91 - 0.02 * (z - 230)) - 0.25, np.maximum(-(a + 0.5), b + 24 - z)), 0.1)
        # The raised bar across the top that carries the slide.
        a = union(a, both(box(x, y, z, (0, 74, 277.5), (158, 18, 11), 4.5), np.abs(x) - 79, 2.0), 3.0); a = union(a, box(x, y, z, (0, 68, 279), (62, 40, 11), 4), 3.0); a = cut(a, box(x, y, z, (0, 70, 285), (36, 29, 9), 2), 0.5)
        return a
    Part('red', red, (-127, -2, 198), (127, 114, 288), 'vb_red', 0.9, 4200)
    def rim_(x, y, z): b = brow(x); return both(slab(x, y, 123.4, 1.6, 110, 14), np.abs(z - b + 2.2) - 3.0, 1.0)
    Part('rim', rim_, (-126, 0, 190), (126, 112, 216), 'vb_black', 0.8, 900)
    def under(x, y, z):
        t = np.clip((z - 174) / 30, 0, 1); a = np.maximum(slab(x, y, 74 + 36 * t, 22 - 10 * t, 106, 10) * 0.8, np.maximum(174 - z, z - 206)); a = cut(a, np.maximum(np.abs(x) - 30, np.maximum(np.abs(z - 180) - 9, y - 30)), 3.0)
        for s in (-1, 1): a = union(a, box(x, y, z, (s * 96, 60, 197), (26, 58, 17), 5), 4.0)
        return cut(a, np.maximum(np.abs(x - 0) - 15, np.maximum(z - 182, np.abs(y - ST) - 17)), 1.0)
    Part('under', under, (-114, 8, 172), (114, 110, 208), 'vb_black', 1.0, 900)
    def rear(x, y, z):
        a = box(x, y, z, (0, 88, 237), (243, 56, 66), 14); a = cut(a, np.maximum(np.abs(((z - 250) % 4.4) - 2.2) - 1.0, np.maximum(np.maximum(np.abs(z - 258) - 9, np.abs(y - 90) - 16), 119.5 - np.abs(x))), 0.4); return a
    Part('rear', rear, (-124, 58, 202), (124, 118, 272), 'vb_black', 1.0, 900)
    for s in (-1, 1): Part('dial', lambda x, y, z, s=s: both(rounded2(y - 92, z - 232, 30, 15, 7.4) + 0.35 * np.cos(y * 1.9), np.abs(x - s * 123.6) - 4.0, 1.5), (min(s * 118, s * 129), 75, 222), (max(s * 118, s * 129), 109, 242), 'vb_black', 0.5, 320)
    Part('slide', lambda x, y, z: both(union(box(x, y, z, (0, 74, 283.5), (36, 14, 8), 2), box(x, y, z, (0, 60, 281.5), (30, 17, 8), 2.5), 2.0), z - 288 + 0.16 * (74 - y), 1.0), (-19, 50, 276), (19, 82, 289), 'vb_grey', 0.5, 320)
    for i in (-1, 1): block('mark', (i * 21.5, 74, 284.5), (5, 11, 5), 'vb_red', 1.2)
    # Eye shade: a soft cloth tube, cut to the face, open for the nose.
    def tube_(x, y, z, g=0.0):
        t = np.clip((y - 112) / 90, 0, 1); w = 104 - 10 * t; h = 41 - 1.5 * t; q = np.power(np.power(np.abs(x) / w, 2.9) + np.power(np.abs(z - 238) / h, 2.9) + 1e-9, 1 / 2.9); return (q - 1) * h * 0.85 - g
    def shade(x, y, z):
        end = 158 + 50 * np.square(np.clip(np.abs(x) / 98, 0, 1)); a = np.maximum(np.abs(tube_(x, y, z) + 2.4) - 2.4, np.maximum(109 - y, (y - end) * 0.75)); a = cut(a, np.maximum(np.abs(x) - 24 - 0.12 * (y - 110), z - 226), 5.0); fold = np.abs(y - 134 - 0.1 * np.abs(x)) - 0.8; return cut(a, np.maximum(fold, -(tube_(x, y, z) + 0.9)), 1.0)
    Part('shade', shade, (-107, 107, 194), (107, 212, 282), 'vb_cloth', 1.1, 2200)
    Part('plate', lambda x, y, z: np.maximum(np.maximum(tube_(x, y, z) + 3.2, np.abs(y - 117) - 1.5), -np.minimum(rounded2(x - 36, z - 240, 50, 31, 4), rounded2(x + 36, z - 240, 50, 31, 4))), (-104, 114, 196), (104, 120, 280), 'vb_black', 0.8, 260)
    for s in (-1, 1): block('glass', (s * 36, 115.6, 240), (52, 1.2, 33), 'vb_glass', 0.3, step=0.6, light=12)
    for x, z in ((-48, 279.4), (48, 279.4)): Part('stud', lambda px, py, pz, x=x, z=z: ball(px, py, pz, (x, 121, z - 1), 3.2), (x - 4, 117, z - 6), (x + 4, 125, z + 4), 'vb_black', 0.4, 70)
    stand_()
    # The controller's plug and its ferrite bead hang under the head.
    def plug(x, y, z):
        X = x + 82; Y = y - 52; a = both(rounded2(X, Y, 23, 15, 3), np.abs(z - 181) - 12, 1.5); a = cut(a, np.maximum(np.abs(z - 181) - 0.3, -(rounded2(X, Y, 23, 15, 3) + 0.5)), 0.1); a = union(a, both(rounded2(X, Y, 14, 11, 3), np.abs(z - 165) - 6, 1.5), 1.0)
        b = both(rounded2(X, Y, 19, 17, 4), np.abs(z - 131) - 15, 2.0); b = cut(b, np.maximum(np.abs(X) - 0.3, np.abs(np.abs(z - 131) - 9) * 0 - (rounded2(X, Y, 19, 17, 4) + 0.6)), 0.1); a = np.minimum(a, b)
        return union(a, np.maximum(length(X, Y) - 3.2 + 0.5 * np.cos(z * 2.0) * (np.abs(z - 156) < 5), np.abs(z - 142) - 26), 0.5)
    Part('plug', plug, (-95, 42, 114), (-69, 63, 196), 'vb_wire', 0.5, 900); tube('cord', [(-82, 52, 172), (-82, 52, 155), (-82, 52, 136), (-82, 52, 117)], 2.0, 'vb_wire', 12, 10)
    L = '#1a0405'; put(art('b_VirtualBoy', (0, 0, 1, 1), colour=L), (-60.5, -40, 242.5), 59, 'front', gloss=0.35, name='name')


def stand_():
    c = (0, ST)
    def clamp(x, y, z):
        Y = y - ST; a = box(x, Y, z, (0, 0, 176), (40, 30, 7), 2); a = union(a, box(x, Y, z, (0, 0, 158), (27, 25, 32), 3), 2.0); ribs = np.abs(((z - 150) % 3.0) - 1.5) - 0.6; a = cut(a, np.maximum(np.maximum(ribs, np.abs(z - 154) - 7), np.maximum(np.abs(x) - 8, Y + 11.7)), 0.3)
        a = union(a, rod(x, Y, z, (0, 0, 141), 10.5, 34, 0, 2), 2.0); return union(a, box(x, Y, z, (0, 3, 134), (20, 7, 30), 2.5), 3.0)
    Part('clamp', clamp, (-22, ST - 18, 116), (22, ST + 18, 181), 'vb_black', 0.6, 900)
    def grip(x, y, z): X = x - 33; r = length(y - ST, z - 156); w = 9.5 + 2.6 * np.cos(np.arctan2(z - 156, y - ST) * 3); return union(both(r - w, np.abs(X) - 6.5, 1.8), np.maximum(r - 4.2, np.abs(x - 20) - 9), 1.0)
    Part('grip', grip, (11, ST - 14, 142), (42, ST + 14, 170), 'vb_black', 0.5, 420)
    def joint(x, y, z): d = rounded2(x, z - 113, 42, 25, 11); a = both(d + 0.25 * np.square(np.clip((z - 113) / 12, -1, 1)), np.abs(y - ST) - 8.5, 3.0); return cut(a, np.maximum(np.abs(rounded2(x, z - 113, 27, 11.5, 5.6)) - 0.5, y - ST + 7.9), 0.2)
    Part('joint', joint, (-23, ST - 11, 98), (23, ST + 11, 128), 'vb_black', 0.5, 420); put(nin.nintendo('#3b3b3f'), (0, -60, 113), 19, 'front', gloss=0.4, name='maker')
    def seg(x, y, z, a, b, r0, r1):
        a = np.array(a, F); b = np.array(b, F); d = b - a; L2 = float(d @ d); t = np.clip(((x - a[0]) * d[0] + (y - a[1]) * d[1] + (z - a[2]) * d[2]) / L2, 0, 1); return length(x - a[0] - t * d[0], y - a[1] - t * d[1], z - a[2] - t * d[2]) - (r0 + (r1 - r0) * t)
    for s in (-1, 1):
        top = (s * 13, ST, 104); bend = (s * 104, ST - 52, 3.2); tip = (s * 58, ST + 62, 7.5); mix = lambda p, q, t: tuple(p[i] + (q[i] - p[i]) * t for i in range(3)); knee = (bend[0], bend[1] + 4, bend[2] + 2)
        def rods(x, y, z, top=top, bend=bend, tip=tip, mix=mix): a = seg(x, y, z, top, bend, 2.7, 2.5); return union(a, seg(x, y, z, bend, tip, 2.5, 2.7), 2.0)
        lo = np.minimum(np.minimum(top, bend), tip) - 9; hi = np.maximum(np.maximum(top, bend), tip) + 9; Part('rod', rods, lo, hi, 'vb_rod', 0.75, 420)
        def sleeve(x, y, z, top=top, bend=bend, tip=tip, mix=mix):
            p = mix(top, bend, 0.50); q = mix(top, bend, 0.90); r = mix(bend, tip, 0.10); u = mix(bend, tip, 0.46); a = seg(x, y, z, p, q, 4.4, 4.4); a = union(a, seg(x, y, z, r, u, 4.2, 4.2), 2.0); v1 = np.array(mix(top, bend, 0.68)); v2 = np.array(mix(top, bend, 0.88)); v3 = np.array(mix(bend, tip, 0.36)); v4 = np.array(mix(bend, tip, 0.12)); n = np.cross(v2 - v1, v3 - v1); n /= np.linalg.norm(n); d = np.abs((x - v1[0]) * n[0] + (y - v1[1]) * n[1] + (z - v1[2]) * n[2]) - 1.8
            loop = [v1, v2, v4, v3]; m = sum(loop) / 4
            for i in range(4): A = loop[i]; B = loop[(i + 1) % 4]; e = np.cross(B - A, n); e /= np.linalg.norm(e); e = e if (m - A) @ e < 0 else -e; d = np.maximum(d, (x - A[0]) * e[0] + (y - A[1]) * e[1] + (z - A[2]) * e[2])
            return union(a, d, 2.0)
        Part('sleeve', sleeve, lo, hi, 'vb_black', 0.75, 620); Part('tip', lambda x, y, z, tip=tip, bend=bend, mix=mix: seg(x, y, z, mix(bend, tip, 0.90), tip, 4.2, 7.3), np.array(tip) - 20, np.array(tip) + 20, 'vb_rub', 0.6, 160)


def pad(at=None):
    gy = np.linspace(-122, 20, 400); sm = lambda V: np.convolve(np.pad(V, 12, mode='edge'), np.ones(25) / 25, mode='valid'); I = lambda b, K=(-112, -85, -50, -20, 10): sm(np.interp(gy, K, b)); tip = np.sqrt(np.clip(1 - np.square(np.clip((-98 - gy) / 12.5, 0, 1)), 1e-4, 1))
    CX = I([61, 62.5, 61, 56.5, 52]); HW = I([11.5, 12.0, 12.2, 13.5, 16]) * tip; CZ = I([-27, -24, -18, -12, -10]); HD = I([11, 12, 12.5, 12, 9]) * tip
    def handle(x, y, z): q = np.asarray(y, F); f = lambda V: np.interp(q.ravel(), gy, V).reshape(q.shape).astype(F); X = (np.abs(x) - f(CX)) / f(HW); rear = np.clip(-(z - f(CZ)) / 12, 0, 1) * 1.1 * np.cos((y + 20) * 0.30) * (y < -20) * (y > -75); Z = (z - f(CZ)) / (f(HD) - rear); return np.maximum((np.power(np.power(np.abs(X), 2.1) + np.power(np.abs(Z), 2.1), 1 / 2.1) - 1) * np.minimum(f(HW), f(HD)) * 0.9, np.maximum(y - 8, -111 - y))
    def lobe(x, y, g=0.0):
        a = np.array((50.5, 2.3)); b = np.array((25.0, -10.0)); d = b - a; X = np.abs(x); t = np.clip(((X - a[0]) * d[0] + (y - a[1]) * d[1]) / float(d @ d), 0, 1); return length(X - a[0] - t * d[0], y - a[1] - t * d[1]) - (24.5 - 4.5 * t) - g
    K = ((-31.0, -6.8, 'vb_ss'), (-20.0, -12.6, 'vb_ss'), (20.0, -12.6, 'vb_ab'), (31.0, -6.8, 'vb_ab'))
    def keys(a, x, y, z, top):
        for cx, cy, _ in K: a = cut(a, np.maximum(length(x - cx, y - cy) - 5.0, top - 4 - z), 0.25)
        for s in (-1, 1): cr = np.minimum(rounded2(x - s * 50.5, y - 2.3, 23.6, 8.6, 1.0), rounded2(x - s * 50.5, y - 2.3, 8.6, 23.6, 1.0)); a = cut(a, np.maximum(cr, top - 4 - z), 0.3)
        return a
    def body(x, y, z):
        a = both(lobe(x, y), np.abs(z + 10) - 9.6, 4.0); a = union(a, handle(x, y, z), 5.0); a = union(a, both(rounded2(x, y + 5, 62, 30, 5), np.abs(z + 11.5) - 8.0, 2.5), 1.5); a = cut(a, np.maximum(lobe(x, y, -1.6), -1.0 - z), 0.1) ; a = cut(a, np.maximum(np.abs(z + 11.5) - 0.25, -(both(lobe(x, y), np.abs(z + 10) - 9.6, 4.0) + 0.6)) + 50 * (y < -16), 0.1); return keys(a, x, y, z, 0)
    Part('body', body, (-78, -114, -42), (78, 30, 2), 'vb_hand', 0.62, 4800, at)
    Part('face', lambda x, y, z: keys(rim(lobe(x, y, -1.75), np.abs(z + 0.2) - 0.95, 0.5), x, y, z, 0), (-76, -32, -2), (76, 28, 2), 'vb_pad', 0.42, 700, at)
    def pack(x, y, z):
        top = -3.5 - 0.0 * y; a = both(rounded2(x, y + 38, 56, 40, 3), np.maximum(z - np.minimum(-2.0, -2.0 - (-(y + 47)) * 0.9), -38 - z), 2.0); return cut(a, np.maximum(np.abs(z + 17) - 0.3, -(rounded2(x, y + 38, 56, 40, 3) + 0.6)), 0.1)
    Part('pack', pack, (-30, -60, -40), (30, -16, 0), 'vb_pack', 0.55, 620, at)
    for s in (-1, 1): nin.cross(s * 50.5, 2.3, 11.3, 7.8, 3.4, -3.4, at, 'vb_key')
    for cx, cy, m in K: knob('button', (cx, cy, 0.6), 4.65, 5.4, m, e=0.7, light=200, at=at, dish=-0.4)
    block('slidebed', (0, 3.2, -3.4), (17, 6.2, 0.6), 'vb_deep', 0.2, light=12, at=at); Part('power', lambda x, y, z: cut(both(rounded2(x + (y - 3.2) * 0.5, y - 3.2, 14, 5.6, 0.8), np.abs(z + 2.4) - 1.6, 0.4), np.maximum(np.abs(((x + 60) % 1.8) - 0.9) - 0.3, np.maximum(np.abs(x) - 3, -1.5 - z)), 0.15), (-10, -1, -5), (10, 7, 0), 'vb_ss', 0.25, 220, at)
    Part('exit', lambda x, y, z: np.maximum(length(x - 4, z + 11) - 4.0 + 0.5 * np.cos(y * 2.2), np.abs(y - 13) - 5), (-2, 7, -17), (10, 19, -5), 'vb_wire', 0.35, 120, at)
    G = '#a9a8ad'; z = 40; put(art('b_VirtualBoy', (0, 0, 1, 1), colour=G), (0, -31.5, z), 33, gloss=0.5, name='name', frame=at); put(nin.nintendo_oval('#4f4e52'), (0, -50.5, z), 18, gloss=0.4, name='maker', frame=at)
    for t, cx, cy, w, r in (('SELECT', -27.0, 1.0, 9.0, -27), ('START', -16.0, -5.0, 8.0, -27), ('B', 20, -5.0, 2.2, 0), ('A', 31, 0.8, 2.2, 0)): put(words(t, 'helvb', G, 1.05), (cx, cy, z), w, turn=r, gloss=0.5, name='word', frame=at)
