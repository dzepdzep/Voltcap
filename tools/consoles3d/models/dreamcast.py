"""
Dreamcast (1998/99) and its controller. Console 190 x 195.8 x 75.5 mm (maker). Top view measured on Commons "Dreamcast (top view)" (2.94 px per mm),
front on "Sega Dreamcast (front)", heights and back on Evan-Amos' FL / BL / BR views. Controller outline and controls on "Dreamcast controller,
take one" (3.4 px per mm), depth on Evan-Amos' FL / FR views and the two photos of its back.
"""
from scipy.interpolate import PchipInterpolator
from dualsense import rounded_poly, pill
from kit import *

mat('dc_white', '#e9e9e6', 0.48, 0.03)
mat('dc_grey', '#c3c4c5', 0.40, 0.02)
mat('dc_key', '#c9cacb', 0.36, 0.02)
mat('dc_smoke', '#8a8d90', 0.14, 0.0, 0.7)
mat('dc_dark', '#141517', 0.5)
mat('dc_pin', '#a88f4c', 0.35, metal=0.8)
mat('dc_red', '#dd3a40', 0.24, 0.0, 0.5); mat('dc_yellow', '#eebf1c', 0.24, 0.0, 0.5); mat('dc_green', '#37b98c', 0.24, 0.0, 0.5); mat('dc_blue', '#2f78c9', 0.24, 0.0, 0.5)
mat('dc_wire', '#a9abc4', 0.55)

_t = PchipInterpolator([-12, 0, 18, 50, 97, 150, 196, 210], [38, 45.5, 52.5, 60.5, 67.5, 72, 74.2, 74.5]); _q = np.linspace(-12, 210, 445); _v = _t(_q)


def rise(y): return np.interp(y, _q, _v).astype(F)


def console():
    R = 81.3; C = (0.5, 97.0)
    front = [(x, 8.5 * (x / 95) ** 2) for x in np.linspace(-93, 93, 40)]
    o = Flat(rounded_poly(front[:1] + front[1:-1] + front[-1:] + [(95.3, 11), (95.3, 110), (93.6, 195.6), (-93.6, 195.6), (-95.3, 110), (-95.3, 11)], 2.5, 4), 0.3, soft=0.5)

    def lidded(x, y): return length(x - C[0], y - C[1]) - R

    def wedge(x, y): return (np.abs(x) - 65.3 - (y - 145) * 0.432) * 0.918                    # between the two grooves behind the lid

    def top(x, y):
        r = lidded(x, y); inner = np.clip(1 - np.maximum(r, 0) / 2.5, 0, 1); dome = 1.5 * np.clip(-r / R, 0, 1) ** 0.6
        return rise(y) - 2.6 * np.square(x / 95) + 0.7 * inner + dome

    def shell(x, y, z):
        low = np.clip(21 - z, 0, 30); lean = np.where(y > 150, 0.12, 0.12 + 0.55 * np.clip((150 - y) / 60, 0, 1))
        a = both(o(x, y) + low * lean, (z - top(x, y)) * 0.95, 4.2); a = both(a, -z, 1.5)
        a = cut(a, np.maximum(np.abs(z - 21.5) - 0.65, -1.3 - (o(x, y) + low * lean)), 0.3)          # the line between its halves
        t = top(x, y); r = lidded(x, y); w = wedge(x, y)
        a = cut(a, np.maximum(np.maximum(np.abs(r) - 0.62, t - 2.6 - z), -w), 0.5)                     # the gap round the lid
        a = cut(a, np.maximum(np.maximum(np.abs(r) - 0.4, t - 0.55 - z), w), 0.5)                      # only a fine step behind
        a = cut(a, np.maximum(np.maximum(np.abs(w) - 0.75, t - 3.4 - z), np.maximum(-r, 140 - y)), 0.5)
        for s in (-1, 1):
            a = cut(a, ball(x, y, z, (s * 73.0, 22.5, 75.5), (15.5, 14.5, 23.5)), 1.2)               # the bowls of the two keys
            a = cut(a, np.maximum(length(x - s * 72.2, y - 21.4) - 10.35, 46 - z), 0.4)
            for i in range(6): a = cut(a, np.maximum(pill(y, z, 20 + i * 5.2, 36 + i * 0.9, 2.3, 19), 90 - s * x), 0.4)
            for k, yy in enumerate((62.5, 80, 97.5, 115.5, 133)): a = union(a, box(x, y, z, (s * (math.sqrt(89.5 ** 2 - ((yy - 97) * 1.0) ** 2)), yy, float(rise(np.array(yy))) - 2.0), (2.2, 2.2, 3.0), 0.5), 0.3)
        a = cut(a, np.maximum(flap(x, y) - 0.25, t - 1.0 - z), 0.3); a = cut(a, np.maximum(arrow(x, y) - 0.2, t - 3.5 - z), 0.3)
        # Front: the plate with four sockets, each in its own bowl.
        plate = np.maximum(np.maximum(np.abs(x) - 60.5, np.abs(z - 25) - 15.6), y - 24)
        a = cut(a, np.maximum(plate - 0.45, y - 17), 0.3)
        # Back: hinge, louvres, sockets.
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 61, np.abs(z - 53) - 1.4), 186 - y), 0.4)
        a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 62) - 0.5, np.maximum(53 - z, 0)), 190 - y), 0.3)
        for i in range(12): a = cut(a, np.maximum(pill(x, z, -52 + i * 4.2, 20, 2.0, 9.5), 190 - y), 0.3)
        for cx, cz, w0, h0 in BACK: a = cut(a, box(x, y, z, (cx, 196, cz), (w0, 9, h0), 1.0), 0.5)
        return a
    BACK = [(-72, 30, 17, 9), (-72, 14, 14, 8), (-38 + 78, 14, 19, 8), (83, 24, 13, 13)]
    flap = Flat([tuple(p) for p in rounded_poly([(16.2, 37.4), (6.4, 18.2), (-6.4, 18.2), (-16.2, 37.4), (-8, 35.9), (0, 35.3), (8, 35.9)], 0.5, 3)], 0.12, 4, 0.1)
    arrow = Flat([(-5.9, 16.3), (5.9, 16.3), (0, 4.6)], 0.12, 4, 0.15)
    Part('shell', shell, (-98, -2, -1), (98, 198, 80), 'dc_white', 0.62, 8200)
    Part('flap', lambda x, y, z: rim(flap(x, y), np.abs(z - top(x, y) + 1.3) - 1.25, 0.4), (-18, 16, 45), (18, 40, 66), 'dc_grey', 0.35, 160)
    Part('arrow', lambda x, y, z: rim(arrow(x, y), np.abs(z - top(x, y) + 2.2) - 1.3, 0.3), (-8, 2, 40), (8, 18, 56), 'dc_smoke', 0.3, 90)

    def face(x, y, z):
        bow = 8.5 * np.square(x / 95); a = rim(np.maximum(np.abs(x) - 60.0, np.abs(z - 25) - 15.1), np.abs(y - bow - 3.4) - 3.8, 0.7)
        for cx in PORTS:
            d = np.maximum(length(np.maximum(np.abs(x - cx) - 4, 0), np.maximum(np.maximum(26.5 - z, z - 31.5), 0)) - 9.0, 0) * 0 + length(np.maximum(np.abs(x - cx) - 4, 0), np.maximum(np.maximum(24.0 - z, z - 28.8), 0)) - 7.6
            a = cut(a, d + (y - bow + 0.4) * 0.45, 0.8)
            a = cut(a, np.maximum(port(x, z, cx) - 0.2, y - bow - 20), 0.3)
        return a
    PORTS = (-46, -15.4, 15.4, 46)

    def port(x, z, cx):
        X = np.abs(x - cx); Z = z - 29.5; return length(np.maximum(X - 7.0, 0), np.maximum(np.maximum(-Z - 2.8, Z - 3.0), 0)) - np.where(Z < 0, 2.9, 2.0)
    Part('face', face, (-62, -2, 8), (62, 17, 42), 'dc_white', 0.5, 1500)
    for cx in PORTS:
        b = 8.5 * (cx / 95) ** 2
        Part('port', lambda x, y, z, cx=cx, b=b: np.maximum(port(x, z, cx) + 0.1, np.abs(y - b - 9.5) - 4.0), (cx - 12, b, 20), (cx + 12, b + 13, 40), 'dc_dark', 0.5, 50)
        Part('pins', lambda x, y, z, cx=cx, b=b: box(x, y, z, (cx, b + 5.2, 30.0), (10, 2.4, 3.0), 0.6), (cx - 8, b - 1, 26), (cx + 8, b + 8, 34), 'dc_dark', 0.4, 24)
    for s in (-1, 1):
        t0 = float(rise(np.array(21.4))) - 2.2
        def key(x, y, z, s=s, t0=t0):
            a = both(rod(x, y, z, (s * 72.2, 21.4, t0 - 4.3), 9.8, 11, 2, 1.0), length(x - s * 72.2, y - 21.4, z - t0 - 1.3 + 60) - 60, 0.4)
            return cut(a, np.maximum(glyph('I' if s < 0 else 'O', 4.2, 'DejaVuSans')(x - s * 72.2, y - 21.4) * 1.0, t0 + 0.5 - z), 0.1)
        Part('key', key, (s * 72.2 - 12, 9, t0 - 9), (s * 72.2 + 12, 34, t0 + 4), 'dc_grey', 0.35, 320)
    for cx, cz, w0, h0 in BACK: Part('socket', lambda x, y, z, cx=cx, cz=cz, w0=w0, h0=h0: box(x, y, z, (cx, 193, cz), (w0 - 1.0, 3, h0 - 1.0), 0.6), (cx - 12, 190, cz - 9), (cx + 12, 196, cz + 9), 'dc_dark', 0.5, 24)


    # Its signs: the badge on the lid, the maker let into the front slope, the two keys' names.
    Badge(label(), (0, 97, 80), (1, 0, 0), (0, 1, 0), 31, 'print', gloss=0.5, name='badge', reach=40)
    Badge(art('p_MasterSystem', (0.35, 0, 0.66, 0.42), '#8f9498'), (0, 1.2, 47), (1, 0, 0), (0, 0.75, 0.66), 16, 'sunk', 0.35, name='maker', reach=30)


# ---------------------------------------------------------------- the controller
def label():
    """The badge: the orange-red swirl over the grey name, both in one fine outline."""
    sw = art('p_Dreamcast', colour='#c8401a'); wd = art('b_Dreamcast', (0.215, 0, 1, 1), '#6d7377'); from PIL import Image
    k = 900 / wd.shape[1]; W = Image.fromarray((wd * 255).astype(np.uint8)).resize((900, int(wd.shape[0] * k))); S = Image.fromarray((sw * 255).astype(np.uint8)).resize((470, int(470 * sw.shape[0] / sw.shape[1]))); im = Image.new('RGBA', (1060, S.height + W.height + 110)); im.paste(S, (300, 40)); im.paste(W, (80, S.height + 60)); a = np.asarray(im).astype(F) / 255
    h, w = a.shape[:2]; X, Y = np.meshgrid(np.arange(w), np.arange(h)); cy = S.height + 60 + W.height / 2; d = union(length(X - 535, Y - 40 - S.height / 2) - S.height / 2 - 34, rim(np.abs(X - 530) - 515, np.abs(Y - cy) - W.height / 2 - 24, 60), 60); line = np.clip(4 - np.abs(d), 0, 1)[..., None]
    c = a[..., 3:4]; out = a.copy(); out[..., :3] = a[..., :3] * c + (1 - c) * 0.62; out[..., 3:4] = np.maximum(c, line); return out



HALF = [(0, 59.7), (-14, 58.2), (-27.6, 53.8), (-36, 49), (-44, 42.5), (-49.5, 35.2), (-54, 33.8), (-62, 32.4), (-70.5, 28.8), (-74.5, 20), (-77.4, 6), (-78.0, -7), (-76.7, -22), (-73.8, -40),
        (-69.2, -58), (-63.5, -78), (-58.8, -92.5), (-55.6, -101), (-52.8, -103), (-50.8, -99.5), (-48.6, -92), (-45.9, -84), (-43.2, -79.4), (-36, -77.2), (-22, -74.8), (0, -74)]


def pad(at=None, cable=True):
    pts = HALF + [(-x, y) for x, y in HALF[-2:0:-1]]
    o = Flat(curve(pts, 420, smooth=0.35), 0.25, soft=0.5)

    def twin(p): return p + [(-x, y, v) for x, y, v in p if x]
    face = sheet(twin([(0, 62, -4), (0, 30, 0), (0, -10, 0.5), (0, -58, -2.5), (0, -74, -10), (27, 54, -4), (28, 10, 0), (28, -30, 0), (45, 38, -6), (70, 26, -10), (60, 8, -4), (77, 0, -14), (48, -29, -1.5),
                       (72, -32, -13), (62, -66, -14), (54, -96, -25), (38, -58, -6), (46, -80, -15.5), (28, -74, -13.5)]), 0.02)
    back = sheet(twin([(0, 60, -20), (0, 0, -36), (0, -50, -30), (0, -74, -24), (45, 38, -24), (70, 26, -25), (60, 0, -32), (77, 0, -22), (60, -50, -37), (54, -96, -36), (30, -70, -25)]))
    body = Blown(o, face, back, lambda x, y: np.clip(6.0 + np.abs(x) * 0.07, 6, 12), 2.3)
    apron = Flat([(-33, -49), (-38.5, -62), (-43.5, -80), (-46, -96), (46, -96), (43.5, -80), (38.5, -62), (33, -49), (20, -57), (0, -61), (-20, -57)], 0.25, 8, 0.5)
    plate = Flat([(27.6, 70)] + [(27.6 * math.cos(a), 2.0 - 27.6 * math.sin(a)) for a in np.linspace(0, math.pi, 50)] + [(-27.6, 70)], 0.2, 8, 0.2)
    window = Flat(rounded_poly([(19.8, 34), (19.0, -5.6), (-19.0, -5.6), (-19.8, 34)], 4.5), 0.15, 6, 0.1)
    hole = Flat(rounded_poly([(17.0, 27.8), (16.4, -3.0), (-16.4, -3.0), (-17.0, 27.8)], 2.0), 0.15, 6, 0.1)
    start = Flat(rounded_poly([(0, -51.6), (8.6, -65.6), (-8.6, -65.6)], 1.2), 0.1, 5, 0.1)
    STICK = (-60.6, 8.2); CROSS = (-48.5, -28.8); KEYS = (('A', 53.8, -20.6, 'dc_red'), ('B', 67.6, -6.8, 'dc_blue'), ('X', 39.9, -6.8, 'dc_yellow'), ('Y', 53.8, 7.0, 'dc_green'))

    def crossed(x, y, more=0.0):
        X = np.abs(x - CROSS[0]); Y = np.abs(y - CROSS[1]); return np.minimum(rim(X - 4.9, Y - 13.6, 1.0), rim(X - 13.6, Y - 4.9, 1.0)) - more

    def belly(x, y, z):
        t = np.clip((-14 - z) / 36, 0, 1); a = np.maximum(np.abs(x) - 34.5 + 6 * t, np.maximum(y - 55 + 3 * t, -24 + 10 * t - y)); return both(a, np.maximum(-50 - z, z + 12), 7.0)

    SEAT = {c: seat(body, cx, cy, lean=0.7) for c, cx, cy, _ in KEYS}

    def shell(x, y, z):
        fold = 2.3 * np.square(np.clip(0.5 - apron(x, y) / 3.2, 0, 1)) * np.clip((-54 - y) / 14, 0, 1) * np.clip((z - body.middle(x, y)) / 8, 0, 1)
        a = body(x, y, z + fold); a = union(a, cone(x, y, z, (*STICK, face0(STICK) + 0.5), 18.2, 13.2, 9.0, 2, 1.8), 2.0); f = face(x, y)
        a = union(a, belly(x, y, z), 3.0)
        ring_ = np.abs(length(x, y) - 59.0) - 0.5; a = cut(a, np.maximum(np.maximum(ring_, f - 1.1 - z), np.maximum(-(length(x - STICK[0], y - STICK[1]) - 19.5), y - 47)), 0.4)
        a = cut(a, np.maximum(plate(x, y) - 0.35, f - 3.2 - z), 0.4)
        a = cut(a, np.maximum(hole(x, y) + 1.0, -99 - z), 0.5)                                       # one sees through to the card bays
        a = cut(a, np.maximum(crossed(x, y, 1.0), f - 4.5 - z), 0.5); a = cut(a, np.maximum(start(x, y) - 0.5, f - 3.5 - z), 0.4)
        a = cut(a, np.maximum(length(x - STICK[0], y - STICK[1]) - 12.5, face0(STICK) - 6 - z), 0.8)
        for st in SEAT.values(): u, v, w = st(x, y, z); a = cut(a, np.maximum(length(u, v) - 6.55, np.abs(w) - 5), 0.35)
        a = a + (0 if MODE['plain'] else 0.45) * np.exp(-np.square((z - body.middle(x, y) + 3) / 0.55))
        # The hollows behind, where the triggers swing.
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 55, 34, -37), (23, 34, 26), 6), 1.0)
        return a

    def face0(p): return float(face(np.array([p[0]], F), np.array([p[1]], F))[0])
    Part('shell', shell, (-80, -105, -51), (80, 62, 8), 'dc_white', 0.55, 7200, at)

    def panel(x, y, z):
        d = np.maximum(plate(x, y), o(x, y) + 1.0); a = rim(d, np.abs(z - face(x, y) + 1.6) - 2.0, 1.0)
        a = cut(a, np.maximum(window(x, y), face(x, y) - 0.6 - z), 0.8); dish = window(x, y) + (face(x, y) - z) * 0.8
        return cut(cut(a, dish, 0.5), hole(x, y), 0.4)
    Part('panel', panel, (-30, -28, -12), (30, 62, 4), 'dc_grey', 0.4, 900, at)
    # Inside: the two bays for the memory cards, empty.
    Part('bay', lambda x, y, z: cut(box(x, y, z, (0, 12.5, -24), (40, 36, 28), 1.0), box(x, y, z, (0, 12.5, -18), (36, 31, 30), 0.6)), (-22, -8, -40), (22, 32, -8), 'dc_smoke', 0.7, 120, at)
    Part('bar', lambda x, y, z: np.minimum(box(x, y, z, (0, 14, -22), (36, 1.6, 20), 0.4), box(x, y, z, (-3, 21, -26), (1.4, 14, 14), 0.4)), (-20, 10, -36), (20, 30, -10), 'dc_grey', 0.5, 48, at)

    def cross(x, y, z):
        f = face0(CROSS); q = length(x - CROSS[0], y - CROSS[1]); up = f + 2.2 + 0.0075 * q * q
        return union(rim(crossed(x, y), np.maximum(z - up, f - 5 - z), 1.0), ball(x, y, z, (*CROSS, f + 0.6), 3.4), 0.5)
    Part('cross', cross, (CROSS[0] - 15, CROSS[1] - 15, -10), (CROSS[0] + 15, CROSS[1] + 15, 6), 'dc_key', 0.35, 640, at)
    Part('start', lambda x, y, z: rim(start(x, y), np.maximum(z - face(x, y) - 1.6 + 0.05 * (y + 58), face(x, y) - 5 - z), 1.0), (-11, -68, -12), (11, -49, 4), 'dc_key', 0.3, 200, at)
    for c, cx, cy, m in KEYS:
        st = SEAT[c]; f = st.z

        def key(x, y, z, c=c, st=st):
            u, v, w = st(x, y, z); a = both(rod(u, v, w, (0, 0, -0.9), 6.0, 8.0, 2, 0.9), length(u, v, w - (3.0 - 24)) - 24, 0.8)
            return cut(a, np.maximum(glyph(c, 5.4, 'DejaVuSans')(u, v) - 0.12, 2.25 - w), 0.15)
        Part('key', key, (cx - 8.5, cy - 8.5, f - 7), (cx + 8.5, cy + 8.5, f + 5), m, 0.26, 420, at)

    def stick(x, y, z):
        f = face0(STICK); X = x - STICK[0]; Y = y - STICK[1]; q = length(X, Y)
        a = both(rod(x, y, z, (*STICK, f + 9), 11.9, 6.4, 2, 2.2), length(X, Y, z - (f + 12.8 - 38)) - 38, 1.0)
        ang = np.arctan2(Y, X)
        for r, n in ((2.6, 6), (5.2, 12), (7.8, 18)): a = a - 0.34 * np.exp(-np.square((q - r) / 0.55)) * np.clip(np.cos(ang * n), 0, 1) ** 3 * (z > f + 8)
        return union(a, cone(x, y, z, (*STICK, f + 3), 8.5, 6.5, 9, 2, 0.5), 1.0)
    Part('stick', stick, (-74, -6, -6), (-46, 22, 14), 'dc_key', 0.32, 900, at)
    for s in (-1, 1):
        def trigger(x, y, z, s=s):
            reach = 37 - 9 * np.square((z + 33) / 13); return both(rim(np.maximum(y - reach, 20 - y), np.abs(z + 33) - 12.5, 1.5), np.abs(x - s * 55) - 8.2, 2.5)
        Part('trigger', trigger, (s * 55 - 11, 16, -48), (s * 55 + 11, 46, -18), 'dc_grey', 0.45, 360, at)
    def relief(x, y, z):
        t = y + 88; a = np.maximum(length(x, z + 15.5) - 3.9 + 0.03 * np.maximum(-t, 0), np.abs(t) - 13)
        return cut(a, np.maximum(np.abs(((y + 100) % 4.0) - 2.0) - 0.7, np.maximum(2.7 - length(x, z + 15.5), y + 84)), 0.3)
    Part('relief', relief, (-6, -102, -21), (6, -74, -10), 'dc_wire', 0.3, 320, at)
    if cable:
        tube('wire', [(0, -98, -15.5), (0.5, -108, -18), (8, -124, -32), (34, -138, -46), (78, -128, -47), (112, -84, -47), (120, -20, -47), (108, 50, -47), (96, 96, -47)], 2.3, 'dc_wire', 120, 14, None, at)
    Badge(label(), (0, 47.5, 8), (1, 0, 0), (0, 1, 0), 21, 'print', gloss=0.5, name='badge', frame=at)


def plug():
    """Its plug: a flat grey block with a stepped nose. Frame: goes into the port towards +y; origin at the port's mouth."""
    def grip(x, y, z):
        a = both(both(np.abs(x) - 10.2 + 0.06 * np.maximum(-y - 12, 0), np.abs(z) - 6.0, 2.6), np.abs(y + 11) - 11, 1.4)
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 11.2, -12, 0), (2.4, 10, 7), 0.8), 0.4)
        return a
    Part('grip', grip, (-12, -24, -8), (12, 2, 8), 'dc_grey', 0.45, 320)
    Part('nose', lambda x, y, z: box(x, y, z, (0, 3, 0), (13, 8, 7), 1.0), (-8, -2, -5), (8, 8, 5), 'dc_dark', 0.5, 40)
    Part('neck', lambda x, y, z: np.maximum(length(x, z) - 3.4 + 0.09 * np.maximum(-y - 21, 0), np.abs(y + 27) - 7), (-5, -35, -5), (5, -19, 5), 'dc_wire', 0.4, 120)
