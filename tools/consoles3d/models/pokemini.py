"""
Nintendo Pokémon mini (2001), Wooper Blue. 58 x 74 x 23 mm (Nintendo's own figure). Front after Nintendo's product picture (bulbapedia), edge, top and back after Nintendo Life's photo set (2016), all looked at only.
The milky clear shell is drawn as a glossy one with what lies under it showing through, placed after the product picture but simplified. Approximate: heights +-0.7 mm, the lower edge's small sockets. The cartridge in its bay
carries the plain "Pokémon mini" head of the real labels, without a game's picture.
"""
import functools
from kit import *
from models.nin import nintendo_oval, cross

SETS = {'pokemini': dict(console=('pokemini_hand', 0, 0, 0), hand=(74, 22), stand='pokemini_stand', pad=None, cam=(-20, 18, 1.0))}
mat('pm_case', '#9fb4d3', 0.15, 0.0, 0.9); mat('pm_blue', '#1b78cf', 0.24, 0.0, 0.5); mat('pm_glass', '#060607', 0.06, 0.0, 1.0); mat('pm_lcd', '#8fa78c', 0.14, 0.0, 0.6); mat('pm_grey', '#8c9298', 0.4); mat('pm_clip', '#aeb9bd', 0.16, 0.0, 0.8); mat('pm_deep', '#07080a', 0.8); mat('pm_ir', '#09090c', 0.08, 0.0, 1.0)
K = 0.0454; P = lambda u, v: ((u - 637) * K, (815 - v) * K)
OUT = Flat(curve([P(*q) for q in ((270, 12), (440, 5), (640, 3), (860, 5), (1000, 18), (1095, 62), (1155, 160), (1196, 330), (1230, 540), (1254, 780), (1268, 1000), (1274, 1250), (1268, 1470), (1240, 1580), (1175, 1628), (1100, 1612), (1030, 1568), (950, 1522), (850, 1494), (700, 1484), (420, 1474), (260, 1458), (150, 1410), (65, 1325), (18, 1215), (5, 1080), (6, 900), (22, 690), (46, 420), (78, 215), (118, 115), (185, 45))], 500, smooth=0.3), 0.12, 5, 0.4)
TF, TB = -10.0, -21.5; EYE = P(636, 572); DP = P(328, 1168); AK = P(1080, 1065); BK = P(858, 1237); PW = P(644, 1143); RS = P(645, 1331)
POSTS = [P(*q) for q in ((380, 97), (890, 88), (1082, 170), (137, 895), (1165, 862), (194, 1375), (1120, 1425), (172, 190))]


def eye(x, y, g=0.0): u = np.abs(x - EYE[0]) / 21.6; v = np.abs(y - EYE[1]) / 16.6; r = np.power(u ** 2.12 + v ** 2.12 + 1e-9, 1 / 2.12); return (r - 1) * np.clip(21.6 - 5.0 * v / np.maximum(u + v, 1e-3), 15, 22) + g


def hand(at=None):
    """Everything in the handheld's own frame: x right, y up its face, z out."""
    part = lambda n, f, lo, hi, mt, st, li: Part(n, f, lo, hi, mt, st, li, at); sign = lambda a, x, y, w, turn=0, **k: put(a, (x, y, 9), w, turn=turn, frame=at, **{'gloss': 0.5, **k})
    def front(x, y, z):
        p = OUT(x, y); q = np.clip(p + 1.3 + 5.5, 0, 5.5); t = -(5.5 - np.sqrt(30.25 - q * q)) - 0.25 * np.clip(-(z + 8.5), 0, 1); d = np.maximum(np.maximum(p + 1.3 * np.clip((z + 9.0) / 0.5, 0, 1), (z - t) * 0.92), TF - z)
        d = union(d, np.maximum(np.abs(eye(x, y, -0.9)) - 0.75, np.maximum(z - 0.35, -2 - z)), 0.5); d = cut(d, np.maximum(eye(x, y, -0.15), -0.6 - z), 0.1)
        for c, r0, h in ((PW, 4.3, 0.75), (RS, 3.3, 0.6)): r = length(x - c[0], y - c[1]); d = cut(d, np.maximum(r - r0, z * 0 - h + 0.11 * np.square(np.minimum(r, r0) / r0) * h * 7 - z), 0.35)
        d = cut(d, np.maximum(length(x - PW[0], y - PW[1]) - 1.95, -4 - z), 0.15); d = cut(d, np.maximum(length(x - RS[0], y - RS[1]) - 0.85, -4 - z), 0.15)
        X, Y = np.abs(x - DP[0]), np.abs(y - DP[1]); d = cut(d, np.maximum(np.minimum(np.maximum(X - 8.05, Y - 2.95), np.maximum(X - 2.95, Y - 8.05)), -4 - z), 0.35)
        for c in (AK, BK): d = cut(d, np.maximum(length(x - c[0], y - c[1]) - 3.95, -4 - z), 0.3)
        return cut(d, arch(x, z, y), 0.2)
    def arch(x, z, y): return np.maximum(np.maximum(rounded2(x - 0.6, z + 11.5, 17.4, 17.6, 8.0), 33.4 - y), -9.6 - z)
    part('front', front, (-31, -39, TF - 1), (31, 39, 1.5), 'pm_case', 0.3, 4200)
    part('ir', lambda x, y, z: np.maximum(np.maximum(arch(x, z, y) + 0.15, OUT(x, y) + 1.55), 32.8 - y), (-10, 32, -11), (11, 39, -1), 'pm_ir', 0.25, 120)
    def rear(x, y, z):
        p = OUT(x, y); q = np.clip(p + 4.5, 0, 4.5); t = TB + 0.9 * np.clip((y + 6) / 40, 0, 1) + 4.5 - np.sqrt(20.25 - q * q); d = np.maximum(np.maximum(p, (t - z) * 0.92), z - TF + 0.25)
        d = cut(d, np.maximum(np.maximum(np.abs(x - 0.6) - 17.0, 11.5 - 0.016 * np.square(x - 0.6) * 0 - y + 0.0155 * np.square(x - 0.6)), np.maximum(z + 13.6, -99 - z)), 0.35)                                   # the cartridge's bay, open at the top
        cov = np.minimum(rounded2(x - 1.0, y + 14.5, 41, 12.6, 1.2), length(x - 1.0, y + 21.6) - 4.3); d = cut(d, fine(np.maximum(np.abs(cov) - 0.2, z - TB - 1.1)), 0.1); d = cut(d, np.maximum(length(x - 1.0, y + 21.6) - 3.3, z - TB - 0.9), 0.15)
        for a, b in ((-24.3, 27), (21.6, 31), (-22.5, -24), (23.5, -26.5)): d = cut(d, np.maximum(length(x - a, y - b) - 1.7, z + 13), 0.25)
        for i in range(6): d = cut(d, np.maximum(length(x + 15.5 + (i % 3) * 2.6, y + 2.6 + (i // 3) * 2.6) - 0.5, z + 17), 0.08)
        d = cut(d, np.maximum(rounded2(x + 20.4, y - 25.5, 6.2, 10.5, 3.0), z - TB - 2.2), 0.3)
        d = cut(d, np.maximum(rounded2(x - 24.6, y + 32.2, 3.6, 3.2, 0.6), z + 15.5), 0.15); d = cut(d, np.maximum(np.maximum(np.abs(z + 15.2) - 1.0, np.abs(x - 24.4) - 2.3), y + 33.5), 0.15)                        # the strap's eye
        return cut(d, np.maximum(shoulder(x, y, z, 0.35), 0 * x - 9), 0.15)
    def shoulder(x, y, z, g=0.0): a = OUT(x, y); return np.maximum(np.maximum(np.maximum(14.2 - y, y - 35.2), np.maximum(18 - x, -a - 4.0)), np.abs(z + 14.6) - 3.5) - g
    part('rear', rear, (-31, -39, TB - 1), (31, 39, TF + 0.5), 'pm_blue', 0.34, 2800); part('seam', lambda x, y, z: np.maximum(OUT(x, y) + 0.7, np.abs(z - TF + 0.1) - 0.35), (-31, -39, TF - 1), (31, 39, TF + 0.8), 'pm_deep', 0.4, 140)
    part('shoulder', lambda x, y, z: rim(np.maximum(np.maximum(OUT(x, y) - 1.0 * np.clip((y - 14.5) / 5, 0, 1), -OUT(x, y) - 3.6), np.maximum(np.maximum(14.5 - y, y - 34.9), 18 - x)), np.abs(z + 14.6) - 3.2, 0.8), (17, 13, -19), (31, 37, -10), 'pm_blue', 0.25, 320)
    # The cartridge, flush in its bay, its edge showing above.
    bay = lambda x, y, g: np.maximum(np.maximum(np.abs(x - 0.6) - 16.7, 11.8 - y + 0.0155 * np.square(x - 0.6)), OUT(x, y) + 0.3) + g
    def clip(x, y, z): d = rim(bay(x, y, 0.0), np.abs(z + 17.2) - 3.4, 0.5); d = cut(d, np.maximum(rounded2(x - 0.6, y - 32.2, 19, 4.6, 2.2), z + 20.0), 0.3); return cut(d, np.maximum(np.maximum(np.abs(x - 0.6) - 15.0, np.abs(z + 17.4) - 0.35), 34.8 - y), 0.1)
    part('clip', clip, (-18, 10, -21.5), (19, 39, -13), 'pm_clip', 0.3, 320)
    # Glass, display, keys.
    part('glass', lambda x, y, z: rim(eye(x, y, 0.1), np.abs(z + 0.45) - 0.65, 0.3), (-23, -7, -1.5), (23, 29, 1), 'pm_glass', 0.28, 420); lcd = lambda x, y: np.maximum(np.abs(x - EYE[0]) - 14.9 + 0.35 * np.square((y - EYE[1]) / 10), np.abs(y - EYE[1]) - 10.4 + 0.35 * np.square((x - EYE[0]) / 14.5))
    part('lcd', lambda x, y, z: np.maximum(lcd(x, y), np.abs(z - 0.2) - 0.06), (-17, -2, 0), (17, 23, 0.5), 'pm_lcd', 0.2, 60); sign(drawn(lambda x, y: np.maximum(lcd(x + EYE[0], y + EYE[1]), -np.maximum(np.abs(x - 0.35) - 14.6, np.abs(y + 0.3) - 10.1)), 30.4, 21.4, '#5d6f5d'), EYE[0], EYE[1], 30.4, gloss=0.8, name='shade')
    cross(*DP, 7.6, 2.45 * 2, 1.9, -3.5, at, 'pm_blue', light=420)
    for c, t in ((AK, 'A'), (BK, 'B')):
        part('key', lambda x, y, z, c=c: both(length(x - c[0], y - c[1]) - 3.6, np.maximum(z - 1.9 + 0.018 * (np.square(x - c[0]) + np.square(y - c[1])), -4 - z), 0.7), (c[0] - 5, c[1] - 5, -4.5), (c[0] + 5, c[1] + 5, 2.6), 'pm_blue', 0.22, 260); sign(words(t, 'helvb', '#1b78cf'), c[0], c[1], 1.9, how='raised', deep=0.22, lift=0.05, name='letter')
    knob('power', (*PW, -0.6), 1.65, 2.6, 'pm_grey', 2, 0.5, 0.2, 90, at, dish=-0.2); knob('reset', (*RS, -1.6), 0.7, 1.2, 'pm_grey', 2, 0.2, 0.15, 30, at)
    # What shows through the clear shell.
    def inside(p):
        C = lambda c, a: (int(c[1:3], 16), int(c[3:5], 16), int(c[5:7], 16), int(a * 255)); q = lambda u, v: P(u, v); G = '#6f9c8c'; V = '#5f76b4'; W = '#e6eefb'; B = '#1f72c6'
        def bx(u1, v1, u2, v2, c, a, r=0.4): (x1, y1), (x2, y2) = q(u1, v1), q(u2, v2); p.box((x1 + x2) / 2, (y1 + y2) / 2, abs(x2 - x1), abs(y2 - y1), C(c, a), r=r)
        bx(215, 90, 1010, 205, G, 0.30); bx(150, 210, 330, 420, G, 0.42, 1); bx(950, 230, 1120, 460, G, 0.34, 1); bx(80, 590, 210, 690, G, 0.40); bx(215, 780, 350, 915, G, 0.62); bx(930, 780, 1060, 1010, G, 0.58); bx(360, 930, 930, 1000, G, 0.42)
        bx(1090, 540, 1200, 760, B, 0.34, 1.5); bx(1085, 1380, 1215, 1560, B, 0.72, 1.5); bx(820, 1330, 1070, 1530, W, 0.62, 1); bx(1030, 1090, 1215, 1370, W, 0.32, 1); bx(520, 1425, 830, 1475, W, 0.45); bx(90, 1215, 180, 1310, W, 0.5, 1); bx(85, 690, 205, 800, W, 0.72, 2)
        for u in (512, 825): bx(u - 9, 100, u + 9, 215, '#c9963f', 0.55)
        for u1, v1, u2, v2 in ((445, 80, 860, 90), (440, 150, 860, 158), (620, 80, 634, 185), (90, 405, 180, 415), (60, 560, 150, 568), (1120, 350, 1210, 360), (1130, 560, 1225, 572), (1130, 775, 1240, 784), (40, 890, 120, 900), (60, 420, 70, 880), (1195, 380, 1206, 1000), (150, 1380, 480, 1390), (480, 1440, 820, 1448), (1205, 1010, 1214, 1380), (88, 1000, 96, 1300)): bx(u1, v1, u2, v2, V, 0.5, 0.1)
        for u, v in ((860, 1408), (1012, 1408)): p.oval(*q(u, v), 1.6, 1.6, C('#59606c', 0.7))
        for u, v in ((872, 1480), (1000, 1470)): p.oval(*q(u, v), 3.6, 2.8, C('#8a95a5', 0.75)); p.oval(*q(u, v), 1.6, 1.4, C('#3e4654', 0.7))
        for u1, v1, u2, v2 in ((1015, 1290, 1050, 1365), (1065, 1260, 1110, 1335), (880, 905, 920, 965), (235, 245, 262, 300), (1000, 270, 1040, 300), (985, 340, 1060, 356)): bx(u1, v1, u2, v2, '#3c4a5c', 0.62, 0.1)
        for a, b in POSTS: p.oval(a, b, 5.0, 5.0, C(V, 0.34), C(W, 0.34), 0.22); p.oval(a, b, 2.2, 2.2, C(W, 0.4)); p.oval(a + 0.1, b - 0.1, 1.1, 1.1, C(V, 0.6))
        p.oval(*DP, 17.8, 17.8, C(B, 0.93), C('#c9c6ea', 0.55), 0.4)
        for c, angs in ((AK, (140, 215, 318)), (BK, (90, 355, 235))):
            p.oval(*c, 9.4, 9.4, C('#b9bce2', 0.45))
            for g in angs: s, o = math.sin(math.radians(g)), math.cos(math.radians(g)); p.line([(c[0] + o * 3.2, c[1] + s * 3.2), (c[0] + o * 5.6, c[1] + s * 5.6)], C('#b9bce2', 0.6), 3.0); p.line([(c[0] + o * 3.2, c[1] + s * 3.2), (c[0] + o * 5.0, c[1] + s * 5.0)], C(B, 0.85), 1.7)
    px = 12; W_, H_ = 58.0, 74.4; im = canvas(W_, H_, inside, px); im[..., :3] *= im[..., 3:]; im = np.stack([ndimage.gaussian_filter(im[..., i], 0.16 * px) for i in range(4)], -1); im[..., :3] /= np.maximum(im[..., 3:], 1e-3)
    x, y = np.meshgrid((np.arange(im.shape[1]) + 0.5) / px - W_ / 2, H_ / 2 - (np.arange(im.shape[0]) + 0.5) / px); X, Y = np.abs(x - DP[0]), np.abs(y - DP[1])
    keep = np.minimum.reduce([eye(x, y) - 0.9, -OUT(x, y) - 2.6, np.minimum(np.maximum(X - 8.05, Y - 2.95), np.maximum(X - 2.95, Y - 8.05)) - 0.2, *[length(x - c[0], y - c[1]) - r for c, r in ((AK, 4.05), (BK, 4.05), (PW, 2.2), (RS, 1.1))]]); im[..., 3] *= np.clip(keep * 3 + 0.5, 0, 1); sign(im, 0, 0, W_, gloss=0.8, name='inside')
    # Marks: all the letters of the front are the real ones.
    sign(nintendo_oval('#eceff2'), *P(631, 279), 12.1, name='nintendo', gloss=0.8); light = lambda r, g, b: np.clip((np.maximum(r, g) - 0.3) / 0.3, 0, 1); full = art('s_pokemini', keep=light); w = full[..., 2:3] > 0.6; grey = full.copy(); grey[..., :3] = np.where(w, np.array([0.80, 0.81, 0.83]), full[..., :3]); sign(grey, *P(639, 857), 21.9, name='pokemonmini', gloss=0.8)
    for t, c, w in (('POWER', (PW[0], PW[1] + 5.3), 5.4), ('RESET', (RS[0], RS[1] + 4.2), 4.6)): sign(words(t, 'helvb', '#9fb4d3'), *c, w, how='raised', deep=0.16, lift=0.05, name='word')
    # Behind: name plate, cartridge label, unlock key, battery lid's screw.
    back = lambda a, x, y, w, **k: Badge(a, (x, y, -30), (-1, 0, 0), (0, 1, 0), w, k.pop('how', 'print'), k.pop('deep', 0.2), frame=at, **{'gloss': 0.45, **k})
    def plate(p):
        W = '#e9ebec'; p.box(0, 0, 31.5, 14.6, '#3a3d42', r=0.7); p.sign(art('s_pokemini', keep=light, colour=W), -7.2, 4.9, 14); p.sign(words('MODEL NO. MIN-001', 'helv', W), 8.6, 4.6, 12)
        p.sign(words('© 2001 Nintendo  PAT. PEND.', 'helv', W), -4.6, 2.2, 19.5); p.box(-12.4, -0.4, 3.4, 1.4, W); p.box(-10.5, -0.4, 0.5, 0.8, W); p.sign(words('1.5V   LR03/R03(AAA)', 'helv', W), -1.8, -0.4, 15.5); p.sign(words('MADE IN CHINA', 'helv', W), -9.2, -3.0, 10.4); p.sign(words('L-MIN-EUR', 'helv', W), -11.2, -5.4, 6.0); p.sign(words('D-61760 Großostheim', 'helv', W), 6.5, -5.4, 12.5)
        p.sign(ce(W), 10.2, -1.0, 6.2)
    back(canvas(31.5, 14.6, plate, 26), 1.0, 2.4, 31.5, name='plate')
    def lab(p): p.poly([(-14.6, 7.2), (14.6, 7.2), (14.6, -4.6), *[(14.6 * math.cos(a), -4.6 - 3.3 * math.sin(a)) for a in np.linspace(0, math.pi, 24)], (-14.6, -4.6)], '#f2d21f'); p.sign(art('s_pokemini', keep=light, colour='#16161a'), -1.5, 3.2, 20.0); p.sign(nintendo_oval('#16161a'), 0, -1.6, 8.5); p.sign(words('© 2001 Pokémon / Nintendo', 'helv', '#16161a'), 0, -5.2, 15)
    back(canvas(29.4, 16.4, lab, 26), 0.6, 20.6, 29.4, name='label')
    part('unlock', lambda x, y, z: rim(rounded2(x + 20.4, y - 24.3, 5.2, 7.2, 2.5), np.abs(z - TB - 1.9) - 1.5, 0.5), (-25, 19, -23), (-16, 30, -17), 'pm_blue', 0.25, 110); back(drawn(lambda x, y: np.maximum(np.abs(x) * 0.866 - y * 0.5 - 0.7, y - 1.0), 3, 3, '#155fa6'), -20.4, 24.3, 2.6, name='arrow')
    knob('coin', (1.0, -21.6, TB + 0.35), 2.9, 1.3, 'k_steel', 2, 0.3, 0.2, 70, at); block('coinslot', (1.0, -21.6, TB - 0.3), (4.4, 0.9, 0.12), 'k_deep', 0.04, light=12, at=at)
    for x0, y0 in ((-24.3, 27), (21.6, 31), (-22.5, -24), (23.5, -26.5)): knob('post', (x0, y0, -14), 1.2, 1.4, 'k_steel', 2, 0.2, 0.2, 30, at)


def ce(c):
    return drawn(lambda x, y: np.minimum(np.maximum(np.abs(length(x + 2.6, y) - 2.0) - 0.32, x + 2.3), np.minimum(np.maximum(np.abs(length(x - 2.2, y) - 2.0) - 0.32, x - 2.5), np.maximum(np.abs(y) - 0.3, np.abs(x - 1.2) - 1.0))), 9.4, 4.8, c)


def stand(): cradle(58, 74, 22)
