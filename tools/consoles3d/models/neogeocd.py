"""
SNK Neo Geo CD (1994, top loader, CD-T01) and its control pad. Size from the maker's manual (285 x 285 x 95 mm); two cameras solved together from Neo-Geo-CD-TL-FL and -FR,
the rear panel measured on Neo-Geo-CD-TL-Flat-Back, its rear slope and slats on -BR, the pad's face straightened from Neo-Geo-CD-Controller-FL (all Evan-Amos, public domain).
Approximate: the pad's outer size (no measured source found; 165 mm wide taken), its thickness and its back, the underside.
"""
from kit import *
import sg

SETS = {'neogeocd': dict(console=('neogeocd_console', -8, 40, 8), pad=('neogeocd_pad', 20, -120, -14), cam=(-2, 30, 1.0), plug='neogeocd_plug', port=(-66.0, -1.0, 34.4), out=((4, 40, -11), (0.1, 1, 0)), r=2.5, mt='gc_wire', via=[(70, -58), (-40, -36)])}
mat('gc_body', '#3b3b3d', 0.5, 0.05); mat('gc_low', '#37373a', 0.55, 0.05); mat('gc_deep', '#060607', 0.9); mat('gc_slat', '#2e2e30', 0.6, 0.08); mat('gc_power', '#a3a5a6', 0.42, 0.02); mat('gc_panel', '#333335', 0.6, 0.06); mat('gc_plate', '#0e0e0f', 0.35); mat('gc_paper', '#dededb', 0.6); mat('gc_wire', '#37383a', 0.45, 0.01)
mat('gc_pad', '#343436', 0.5, 0.05); mat('gc_disc', '#303032', 0.42, 0.01); mat('gc_cap', '#242426', 0.4, 0.02); mat('gc_key', '#4c4c4e', 0.4, 0.02); mat('gc_r', '#b5383b', 0.3, 0.0, 0.3); mat('gc_y', '#c29c2b', 0.3, 0.0, 0.3); mat('gc_g', '#4b9d60', 0.3, 0.0, 0.3); mat('gc_b', '#2f6ca6', 0.3, 0.0, 0.3)
SILVER = '#c9cbcc'; PW = 142.5
def smooth(t): t = np.clip(t, 0, 1); return t * t * (3 - 2 * t)
def snk(c): return art('w_SNK', colour=c)


def ground(x, y):
    """The top beside the lid: nearly flat, with the wave in front and the hollow for the fingers."""
    a = np.abs(x); m = smooth((62 - a) / 34.0); c = 21 + 31 * smooth((a - 20) / 28); t = np.clip(y / c, 0, 1.0); D = 20.5 - 13.0 * (1 - np.square(1 - t)) - 3.5 * np.clip((y - c) / 20.0, 0, 1)
    return 66.0 + 0.027 * y - m * D * np.clip((75 - y) / 15.0, 0, 1)
def arc(x, y):
    """The raised middle from side to side: the lid's arch, then a soft fall down to the top."""
    a = np.abs(x); k = np.clip((a - 70.5) / 42.0, 0, 1.2); return 80 + 13.5 * (1 - np.square(np.clip(a / 70.5, 0, 1))) - (80.6 - 66.0 - 0.027 * np.clip(y, 50, 230)) * (1.25 * k - 0.25 * k * k)
def flank(y): w = np.clip((y - 113.0) / 25.9, 0, 6); q = np.mod(w, 1); return np.where((w > 0) & (w < 6), 5.2 * np.power(np.clip(np.sin(np.pi * q), 0, 1), 0.75), 0.0)
def plan(x, y, g=0.0): return both(np.abs(x) - PW + g + flank(y), np.abs(y - PW) - PW + g, 9.0)


def console():
    def holes(d, x, y, z):
        for s in (-1, 1): d = cut(d, np.maximum(sg.dee(x - s * 66, z - 34.4, 26.6, 11.2, 2.4), y - 9), 0.2)
        return d
    def body(x, y, z):
        lean = (z - 17) * 0.055; d = both(plan(x, y, lean), (z - ground(x, y)) * 0.93, 2.2); d = np.maximum(d, 17.6 - z)
        for s in (-1, 1): d = cut(d, np.maximum(np.maximum(np.abs(x - s * 71) - 18.6, np.abs(z - 34.4) - 7.0), y - 1.4), 0.3)
        d = holes(d, x, y, z); d = cut(d, np.maximum(length(x + 99.5, y - 23.6) - 11.4, 60 - z), 0.3)
        # The slats behind the lid, the bar behind them with its two seams, the recessed panel.
        d = cut(d, np.maximum(np.maximum(np.abs(x) - 74.5, np.abs(y - 254) - 18.5), 64 - z), 0.3); d = cut(d, fine(np.maximum(np.maximum(np.abs(np.abs(x) - 76.3) - 0.3, 272 - y), 69.0 - z)), 0.05)
        return cut(d, np.maximum(np.maximum(np.abs(x) - 101.0, z - 56.5), 277.5 - y), 0.5)
    Part('body', body, (-145, -2, 15), (145, 287, 78), 'gc_body', 1.0, 9000)
    def low(x, y, z):
        mid = np.maximum((np.abs(x + 2) - 41 - 1.25 * np.clip(20.5 - z, 0, 13)) * 0.62, y - 80); lip = both(plan(x, y, 0.2), np.maximum(z - 17.0, 11.5 - z), 1.8); foot = both(both(np.abs(x) - PW + 10.5, np.abs(y - PW) - PW + 6.5, 9.0), np.maximum(z - 16, 0.6 - z), 2.0)
        front = both(np.maximum(mid, plan(x, y, -0.12)), np.maximum(z - 20.5 + 0.0 * x, 0.6 - z), 1.2); back = both(np.maximum(np.maximum(np.abs(x) - 101, 180 - y), plan(x, y, 2.2)), np.maximum(z - 32, 0.6 - z), 1.0); d = np.minimum.reduce([lip, foot, front, back]); return holes(d, x, y, z)
    Part('low', low, (-145, -2, -1), (145, 287, 42), 'gc_low', 1.0, 3400); Part('seam', lambda x, y, z: np.maximum(np.maximum(plan(x, y, 1.0), np.abs(z - 17.3) - 0.7), np.abs(np.maximum(plan(x, y, 4), 0)) - 4), (-144, -1, 15), (144, 286, 20), 'gc_deep', 1.0, 260)
    # The raised middle with the lid: one arch from side to side, cut off by a face in front and one behind.
    def u2(x): return np.square(np.clip(np.abs(x) / 70.5, 0, 1))
    def ye(x): return 57 - 21 * (1 - u2(x))
    def ze(x, y): return np.where(y > 134, 80.0, 80 - 5 * (1 - u2(x)))
    def rear(x, y, z): return (y - 211 - 0.85 * (arc(x, y) - z)) * 0.76
    def ridge(x, y, z):
        f = np.minimum(57 - 0.75 * np.maximum(arc(x, y) - z, 0), np.where(np.abs(x) < 70.5, ye(x) + 4.0, 999)); d = np.maximum(np.maximum((z - arc(x, y)) * 0.95, (f - y) * 0.75), np.maximum(rear(x, y, z), 52 - z)); d = np.maximum(d, np.abs(x) - 118)
        pocket = np.maximum(np.abs(x) - 70.9, np.maximum(-(z - ze(x, y) + 1.3), np.maximum(20 - y, y - 213 - 0.85 * (arc(x, y) - 79.3)))); return cut(d, pocket, 0.1)
    Part('ridge', ridge, (-124, 25, 50), (124, 234, 96), 'gc_body', 0.9, 5200)
    def lid(x, y, z):
        top = arc(x, y); q = np.clip((top - z) / np.maximum(top - ze(x, y), 0.5), 0, 1.4); front = (57 - q * (57 - ye(x)) - y) * 0.72; d = np.maximum(both((z - top) * 0.95, front, 1.1), np.maximum(both(rear(x, y, z), (z - top) * 0.95, 0.8), np.abs(x) - 70.1)); d = both(d, ze(x, y) - z, 1.2)
        for i in range(4):
            for yy, xx in ((70.1, -12.3), (76.4, -12.1)): d = cut(d, fine(np.maximum(length(x - xx - i * 4.9, y - yy) - 0.9, arc(x, y) - 0.8 - z)), 0.1)
        return d
    Part('lid', lid, (-72, 30, 72), (72, 228, 96), 'gc_body', 0.8, 5200)
    Part('gap', lambda x, y, z: np.maximum(np.maximum(np.abs(x) - 70.8, np.maximum(ye(x) + 5.5 - y, y - 210.3 - 0.85 * (arc(x, y) - 79.3))), np.abs(z - ze(x, y) + 1.3) - 1.2), (-72, 30, 70), (72, 228, 82), 'gc_deep', 0.8, 300)
    block('slatbed', (0, 254, 64.8), (149, 38, 0.8), 'gc_deep', 0.1, light=12)
    def slats(x, y, z): q = np.mod(y - 235.5, 6.2); return np.maximum(np.maximum(np.abs(x) - 74.4, np.abs(y - 254) - 18.5), np.maximum(both(np.abs(q - 3.1) - 2.05, z - 66.0 - 0.027 * y + 0.9 + 0.12 * (q - 3.1), 0.4), 65 - z))
    Part('slats', slats, (-76, 234, 63.5), (76, 274, 75), 'gc_slat', 0.6, 900)
    knob('power', (-99.5, 23.6, 64.6), 10.7, 6.5, 'gc_power', e=0.8, light=260); knob('lamp', (0, 13.5, 53.2), 1.3, 3.0, 'gc_plate', e=0.4, light=40)
    # Two sockets of fifteen pins in front.
    for s in (-1, 1):
        cx = s * 66
        Part('shell', lambda x, y, z, cx=cx: np.maximum(np.maximum(sg.dee(x - cx, z - 34.4, 26.4, 11.0, 2.4), np.abs(y - 5) - 4.6), -np.maximum(sg.dee(x - cx, z - 34.4, 24.0, 8.6, 1.8), y - 8.6)), (cx - 15, -1, 27), (cx + 15, 11, 42), 'k_black', 0.25, 160)
        Part('tongue', lambda x, y, z, cx=cx: np.maximum(sg.dee(x - cx, z - 34.4, 20.5, 4.8, 1.4), np.abs(y - 6.0) - 2.6), (cx - 12, 2, 30), (cx + 12, 10, 39), 'gc_plate', 0.25, 60)
        for i in range(15): r, k = divmod(i, 8); knob('pin', (cx - 9.4 + k * 2.69 + r * 1.35, 3.3, 35.7 - r * 2.7), 0.5, 0.6, 'k_gold', 1, 0.1, 0.14, 12)
    # The rear panel.
    def panel(x, y, z):
        d = np.maximum(np.maximum(np.abs(x) - 100.6, np.abs(y - 281.4) - 1.6), np.maximum(z - 56.1, 31 - z)); d = cut(d, np.maximum(np.maximum(np.abs(x - 20) - 13.5, np.abs(z - 41.3) - 13.0), 282.2 - y), 0.2)
        d = cut(d, np.maximum(length(x + 20.4, z - 43.4) - 8.6, 279 - y), 0.4); d = cut(d, np.maximum(length(x + 40.6, z - 40.6) - 6.6, 279 - y), 0.4); return cut(d, np.maximum(rounded2(x + 76.2, z - 41.6, 44.5, 14.2, 7.0), 279 - y), 0.6)
    Part('panel', panel, (-102, 278, 30), (102, 285, 58), 'gc_panel', 0.7, 900); block('panelbed', (-45, 278.6, 42), (80, 0.8, 22), 'gc_plate', 0.1, light=12)
    block('label', (65.4, 283.1, 36.6), (50.6, 0.7, 25.0), 'gc_plate', 0.3, light=30)
    Part('dc', lambda x, y, z: np.maximum(both(rounded2(x - 20, z - 41.6, 14.0, 13.6, 0.8), np.abs(y - 281.6) - 1.6, 0.2), -np.maximum(np.maximum(rounded2(x - 20, z - 41.6, 10.8, 10.4, 1.2), (np.abs(x - 20) + (36.9 - z) - 3.3) * 0.7), 281.0 - y)), (12, 279, 34), (28, 284, 49), 'k_black', 0.25, 120)
    for dx, dz in ((-2.9, 2.1), (2.9, 2.1), (0, -2.2)): knob('dcpin', (20 + dx, 282.0, 42.2 + dz), 1.15, 1.6, 'k_steel', 1, 0.2, 0.2, 24)
    knob('din', (-20.4, 281.6, 43.4), 8.2, 3.2, 'k_steel', 1, 0.3, light=80); knob('dinin', (-20.4, 282.1, 43.4), 7.3, 3.0, 'k_black', 1, 0.3, light=80); knob('dinbed', (-20.4, 283.3, 43.4), 6.2, 0.8, 'gc_plate', 1, 0.1, light=40)
    for i in range(8): a = math.radians(i * 45 + 22.5); knob('pins', (-20.4 + math.cos(a) * 3.9, 283.7, 43.4 + math.sin(a) * 3.9), 0.75, 0.4, 'k_deep', 1, 0.05, 0.2, 12)
    knob('sv', (-40.6, 281.6, 40.6), 6.1, 3.2, 'k_steel', 1, 0.3, light=80); knob('svin', (-40.6, 282.3, 40.6), 5.3, 3.0, 'k_black', 1, 0.3, light=60)
    for dx, dz in ((-2, 1.5), (2, 1.5), (-1.6, -1.9), (1.6, -1.9)): knob('pins', (-40.6 + dx, 283.8, 40.6 + dz), 0.7, 0.4, 'k_steel', 1, 0.05, 0.2, 12)
    for c, cx in (('yellow', -60.6), ('red', -76.2), ('white', -91.4)): socket('rca:' + c, cx, 41.6, 279.4)
    for sx, sz in ((0.0, 46.2), (-50.9, 46.2)): Part('screw', lambda x, y, z, sx=sx, sz=sz: cut(both(length(x - sx, z - sz) - 2.3, np.abs(y - 283) - 0.9, 0.3), fine(np.maximum(np.minimum(np.maximum(np.abs(x - sx) - 0.35, np.abs(z - sz) - 1.4), np.maximum(np.abs(z - sz) - 0.35, np.abs(x - sx) - 1.4)), 283.3 - y)), 0.05), (sx - 3, 281, sz - 3), (sx + 3, 285, sz + 3), 'k_steel', 0.2, 60)
    # Signs.
    t = lambda y: dict(gloss=0.5, name='sign'); put(snk(SILVER), (-4.5, 142.4, 100), 24.5, **t(0)); put(art('s_neogeocd', crop=(0, 0.50, 1, 0.80), colour=SILVER), (-4.2, 120.4, 100), 73, **t(0)); put(art('s_neogeocd', crop=(0, 0.81, 1, 1), colour=SILVER), (-4.2, 110.4, 100), 54, **t(0))
    put(art('w_CompactDisc', colour=SILVER), (47.6, 115, 100), 13, **t(0)); put(words('POWER', 'helv', '#77797b', 1.25, 0.06), (-99.5, 23.6, 80), 15.0, name='word', gloss=0.5)
    for s, x in (('1', -84.5), ('2', 84.5)): put(words(s, 'helvb', '#3b3b3d', 1.3), (x, -5, 34.4), 2.2 if s == '1' else 4.2, 'front', how='raised', deep=0.35, name='num')
    for s, x, z, w in (('DC IN', 20, 25.5, 8.6), ('A/V', -20.4, 27.8, 5.0), ('OUT', -20.4, 24.2, 5.4), ('S-VIDEO', -40.6, 27.8, 11.0), ('OUT', -40.6, 24.2, 5.4), ('VIDEO', -60.6, 27.8, 8.4), ('OUT', -60.6, 24.2, 5.4), ('R', -76.4, 27.8, 1.5), ('L', -90.4, 27.8, 1.3), ('AUDIO OUT', -83.2, 24.2, 15.4)): put(words(s, 'helv', '#37373a', 1.0), (x, 290, z), w, 'back', how='raised', deep=0.3, name='word')
    def tag(p):
        W = '#e9e9e7'; p.sign(snk(W), 0, 9.4, 8.6); p.box(0, 7.6, 45.5, 0.22, W); p.box(5.3, -6.0, 30.6, 4.8, W)
        for s, x, y, w in (('MODEL NO :  NEOGEO-CD', -8.0, 5.6, 25.4), ('ITEM NO     :  CD-T01', -9.9, 3.1, 21.6), ('RATING       :  29W', -11.5, 0.6, 18.4), ('USE CD-POW AC ADAPTOR ONLY', -4.2, -2.0, 33.0), ('SERIAL  JA', -15.5, -6.1, 10.4), ('SNK CORPORATION', -11.2, -10.6, 19.4), ('MADE IN JAPAN', 13.4, -10.6, 15.6)): p.sign(words(s, 'helvb', W, 1.0), x, y, w)
    put(canvas(50, 24.4, tag, 26), (65.4, 290, 36.6), 50, 'back', name='tag', gloss=0.4)
    for sx in (-1, 1):
        for y in (38, 245): knob('foot', (sx * 110, y, 0.4), 8, 1.6, 'k_rubber', e=0.4, light=60)


OUT = [(-82.5, 0), (-81.7, 8), (-78.5, 18.5), (-71.5, 30.5), (-62.5, 37.8), (-52, 41.6), (-42.5, 42.6), (-30.5, 41.0), (-18, 38.2), (0, 36.6)]
LOW = [(0, -35.3), (-14, -36.2), (-29, -39.2), (-43.2, -42.6), (-54, -42.3), (-64.5, -38.3), (-73, -30.5), (-79, -18), (-82, -8)]


def pad(at=None):
    p = OUT + [(-x, y) for x, y in OUT[-2::-1]]; q = [(-x, y) for x, y in LOW[::-1]]; pts = p + q + LOW[1:]
    o = Flat(curve(pts, 420, smooth=1.5), 0.25, soft=0.5); tw = lambda a: a + [(-x, y, v) for x, y, v in a if x]
    face = sheet(tw([(0, 34, -1.2), (0, 0, 0), (0, -33, -1.0), (43, 4, 0.2), (80, 0, -3), (60, 34, -2), (58, -36, -2.5), (43, 40, -1.5), (43, -40, -2), (20, 10, 0)]), 0.02); back = sheet(tw([(0, 34, -20), (0, 0, -21), (0, -33, -19), (43, 4, -27), (80, 0, -23), (60, 34, -25), (58, -36, -27), (43, 40, -24), (43, -40, -26)])); body = Blown(o, face, back, 9.5, 2.6)
    K = (('A', 41.0, -5.4, 'gc_r'), ('B', 58.8, 5.9, 'gc_y'), ('C', 30.8, 13.1, 'gc_g'), ('D', 48.8, 24.6, 'gc_b')); D = (-43.0, 4.5); T = math.radians(33)
    def f0(x, y): return float(face(np.array([x], F), np.array([y], F))[0])
    zd = f0(*D); OV = ((6.9, 4.6), (7.6, -15.1))
    def oval(x, y, c, g=0.0): a = (x - c[0]) * math.cos(T) + (y - c[1]) * math.sin(T); b = -(x - c[0]) * math.sin(T) + (y - c[1]) * math.cos(T); return (length(a / (7.6 + g), b / (2.9 + g)) - 1) * (2.9 + g)
    def shell(x, y, z):
        d = body(x, y, z); d = cut(d, np.maximum(np.abs(z + 12.5) - 0.4, -(o(x, y) + 1.0)), 0.2); f = face(x, y)
        for _, cx, cy, _m in K: d = cut(d, np.maximum(length(x - cx, y - cy) - 8.5, f - 4 - z), 0.4)
        for c in OV: d = cut(d, np.maximum(oval(x, y, c, 0.7), f - 3 - z), 0.4)
        r = length(x - D[0], y - D[1]); d = cut(d, np.maximum(r - 29.5, zd - 3.0 - z), 0.1); return cut(d, np.maximum(rounded2(x - 3.8, y - 38.0, 15, 9.0, 1.0), -4.5 - z), 0.5)
    Part('shell', shell, (-85, -46, -31), (85, 46, 3), 'gc_pad', 0.5, 5200, at)
    def disc(x, y, z):
        r = length(x - D[0], y - D[1]); f = face(x, y); d = np.maximum(both(r - 29.1, z - f - 0.05, 0.4), zd - 9 - z); return cut(d, np.maximum(r - 19.7 - 0.25 * np.maximum(z - zd + 2, 0), zd - 6.5 - z), 0.6)
    Part('disc', disc, (D[0] - 31, D[1] - 31, zd - 10), (D[0] + 31, D[1] + 31, zd + 2), 'gc_disc', 0.45, 700, at)
    def stick(x, y, z):
        r = length(x - D[0], y - D[1]); R = 36.0; skirt = np.maximum(both(r - 15.4, z - zd + 1.0 + 0.030 * r * r * 0.35, 1.0), zd - 6.8 - z); neck = np.maximum(r - 10.6 - 0.05 * np.maximum(zd + 8 - z, 0), np.maximum(z - zd - 9, zd - 5 - z))
        cap = both(np.maximum(r - 11.6, zd + 3.5 - z), length(r, z - zd - 10.8 + R) - R, 1.6); return union(union(skirt, neck, 1.2), cap, 0.6)
    Part('stick', stick, (D[0] - 17, D[1] - 17, zd - 7.5), (D[0] + 17, D[1] + 17, zd + 13), 'gc_cap', 0.35, 1100, at)
    for t, cx, cy, m in K: knob('button', (cx, cy, f0(cx, cy) - 0.2), 7.85, 7.2, m, e=1.0, light=300, at=at, dish=-0.35)
    for c in OV: Part('oval', lambda x, y, z, c=c: both(oval(x, y, c), np.maximum(z - face(x, y) - 1.5 + 0.10 * np.square(-(x - c[0]) * math.sin(T) + (y - c[1]) * math.cos(T)), face(x, y) - 4 - z), 0.5), (c[0] - 9, c[1] - 7, -5), (c[0] + 9, c[1] + 7, 3), 'gc_key', 0.28, 200, at)
    W = '#c8c9ca'; k = dict(gloss=0.5, frame=at); put(snk(W), (2.9, 27.4, 20), 18.8, name='maker', **k); put(art('b_NeoGeo', colour=W), (2.2, 20.9, 20), 24.0, name='name', **k); put(words('SELECT', 'helvb', W, 1.05), (3.1, 12.7, 20), 15.8, name='word', **k); put(words('START', 'helvb', W, 1.05), (1.3, -8.9, 20), 13.4, name='word', **k)
    for t, x, y in (('A', 36.0, -18.4), ('B', 69.0, -1.2), ('C', 28.4, -0.2), ('D', 60.2, 19.8)): put(words(t, 'helvi', W, 1.1), (x, y, 20), 5.0, name='letter', **k)
    for i in range(8):
        big = i % 2 == 0; a = math.radians(90 + 45 * i); w = 7.4 if big else 5.2; tri = drawn(lambda X, Y: both(-Y - 1.15, np.abs(X) * 0.90 + Y * 0.42 - 0.62, 0.15), 3.2, 3.4, W); put(tri, (D[0] + math.cos(a) * 24.0, D[1] + math.sin(a) * 24.0, 20), w * 0.95, turn=45 * i, name='mark', **k)
    Part('boot', lambda x, y, z: cut(both(length(x - 4, z + 11) - 3.9 + 0.05 * np.maximum(y - 36, 0), np.abs(y - 38) - 8, 0.5), fine(np.maximum(vents(x, y, z, 38, 2.7, 1.0, 1), 2.9 - length(x - 4, z + 11))), 0.15), (-1, 29, -16), (9, 47, -6), 'gc_wire', 0.35, 260, at)
    for sx, sy in ((-62, 20), (62, 20), (-58, -24), (58, -24), (0, 0)): knob('screw', (sx, sy, float(body.low(np.array([sx], F), np.array([sy], F))[0]) + 0.4), 2.6, 1.0, 'gc_plate', e=0.2, light=30, at=at)


def plug():
    def grip(x, y, z):
        w = np.interp(np.asarray(y, F).ravel(), [-40, -30, -22, 2], [6.0, 12.0, 17.6, 17.6]).reshape(np.shape(y)).astype(F); d = both(both(np.abs(x) - w, np.abs(z) - 7.2, 1.8), np.abs(y + 19) - 20, 1.0)
        return cut(d, fine(np.maximum(np.maximum(vents(x, y, z, 0, 3.0, 1.2), np.abs(x) - 9), np.maximum(np.abs(y + 12) - 7, 6.6 - np.abs(z)))), 0.1)
    Part('grip', grip, (-19, -41, -9), (19, 3, 9), 'gc_wire', 0.5, 520); Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.2 + 0.07 * np.maximum(-y - 40, 0), np.abs(y + 45) - 8), fine(np.maximum(vents(x, y, z, -45, 2.8, 1.0, 1), 3.0 - length(x, z))), 0.15), (-6, -55, -6), (6, -36, 6), 'gc_wire', 0.35, 240)
    Part('front', lambda x, y, z: np.maximum(sg.dee(x, z, 23.6, 8.2, 1.8), np.abs(y - 2) - 3.5), (-13, -2, -6), (13, 7, 6), 'k_steel', 0.35, 60)
