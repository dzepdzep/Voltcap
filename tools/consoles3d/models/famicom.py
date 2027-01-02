"""
Family Computer HVC-001 (1983). 150 x 220 x 60 mm, controller II in its bay, controller I beside it. Measured on Nintendo-Famicom-Console-FL / BR and Nintendo-Famicom-Console-Set-FL (Evan-Amos, public domain).
"""
from kit import *
import nin

SETS = {'famicom': dict(console=('famicom_console', 40, 60, 20), pad=('famicom_pad', -85, -75, 14), cam=(2, 32, 1.0), plug='nin_grommet', port=(-58.5, 219, 10.5), face=180, mouth=-9, out=((-60, -3, -7), (-1, 0, 0)), r=2.2, mt='nn_wire', via=[(-110, 150), (-165, 60), (-185, -40)])}
mat('fc_white', '#d9d5cb', 0.5, 0.06); mat('fc_red', '#8c1420', 0.3, 0.03, 0.15); mat('fc_base', '#7f1420', 0.45, 0.05); mat('fc_gold', '#bda877', 0.3, 0.02, 0, 0.55); mat('fc_black', '#1b1b1d', 0.3, 0.01, 0.2); mat('fc_deep', '#0b0a0a', 0.8); mat('fc_label', '#141414', 0.35)
JP = '/usr/share/fonts/opentype/ipafont-gothic/ipag.ttf'


def note(lines, colour='#3a3835'):
    """The little warning with its frame and arrow."""
    from PIL import Image
    a = words(lines, JP, colour); w, h = a.shape[1], a.shape[0]; m = int(h * 0.13); box_ = np.zeros((h + 2 * m, w + 2 * m, 4), a.dtype); box_[..., :3] = a[0, 0, :3]; box_[m:m + h, m:m + w] = a; t = max(3, h // 90); box_[:t, :, 3] = box_[-t:, :, 3] = 1; box_[:, :t, 3] = box_[:, -t:, 3] = 1
    k = h / 220 * 1.0; ah = int(h * 0.62); Y, X = np.mgrid[0:ah, 0:box_.shape[1]].astype(float); X = (X - box_.shape[1] / 2) / ah; Y = Y / ah; d = np.minimum(np.maximum(np.abs(X) - 0.26, Y - 0.42), np.maximum(np.abs(X) * 0.66 + (Y - 0.95) * 0.75, 0.42 - Y)); ar = np.zeros((ah, box_.shape[1], 4), a.dtype); ar[..., :3] = a[0, 0, :3]; ar[..., 3] = np.abs(d + 0.02) < 0.016
    return np.concatenate([box_, ar], 0)


def console():
    def top(x, y): return np.minimum(np.where(y < 27, 21.5 + y * 14.5 / 27, 36.0), np.where(y < 169, 99, np.where(np.abs(x - 1) < 42, 38.5 - (y - 169) * 18.5 / 51, 33.0)))
    def shell(x, y, z):
        lean = np.clip(z - 21.5, 0, 16) * 0.42; side = np.abs(x) - 75 + lean; bay = np.maximum(np.abs(np.abs(x) - 69.5) - 8.5, np.maximum(np.abs(y - 134) - 62.5, 7 - z))
        a = both(both(side, np.maximum(-y, y - 220), 1.6), np.maximum(4.5 - z, (z - top(x, y)) * 0.88), 1.0); a = cut(a, bay, 0.8)
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 22, np.abs(y - 75) - 28.5), 34.6 - z), 0.3); a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 9.5) - 1.4, np.abs(y - 84) - 17), 25 - z), 0.2)   # the eject channel
        for cx, w in ((-35.5, 17), (36.2, 16.4)): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - w / 2, np.abs(y - 43.7) - 8.2), 31 - z), 0.25)
        for cx in (-38, 38): e = rounded2(x - cx, y - 43.5, 42, 22, 1.5); a = cut(a, np.maximum(np.abs(e) - 0.3, 35.5 - z), 0.1)
        for y0, y1, w in ((104, 120, 114),): e = np.maximum(np.abs(x) - w / 2, np.abs(y - (y0 + y1) / 2) - (y1 - y0) / 2); a = cut(a, np.maximum(np.abs(e) - 0.3, 35.3 - z), 0.1)
        a = cut(a, np.maximum(rounded2(x, y - 135.5, 120.4, 32, 1), 34 - z), 0.2)
        a = cut(a, np.maximum(np.maximum(vents(x, y, z, 1, 5.7, 2.6, 0), np.maximum(np.abs(x - 1) - 38, np.abs(y - 197) - 16)), top(x, y) - 7 - z), 0.3)
        return a
    Part('shell', shell, (-76, -1, 4), (76, 221, 40), 'fc_white', 0.5, 2600)
    Part('base', lambda x, y, z: cut(box(x, y, z, (0, 110, 2.9), (149.4, 219.4, 4.2), 1.2), np.maximum(np.maximum(np.abs(np.abs(x) - 55) - 9, np.abs(np.abs(y - 110) - 90) - 9), z - 0.9), 0.2), (-76, -1, 0), (76, 221, 6), 'fc_base', 0.6, 260)
    for s in (-1, 1):
        for y in (20, 200): block('foot', (s * 55, y, 0.9), (14, 14, 1.8), 'k_rubber', 0.6)
    block('inside', (1, 190, 18), (80, 50, 8), 'fc_deep', 0.5, step=0.8, light=12); block('chute', (0, 75, 24), (30, 50, 2), 'fc_deep', 0.3, step=0.8, light=12)
    q = math.atan2(14.5, 27); slope = lambda y: 21.5 + y * 14.5 / 27
    Part('banner', lambda x, y, z: np.maximum(rounded2(x, (y - 14.25) / math.cos(q), 130.6, 13.2, 0.8), np.abs((z - slope(y)) * 0.88) - 0.32), (-67, 7, 24), (67, 22, 36), 'fc_red', 0.35, 90)
    gold = '#d3c08a'; zc = slope(14.25) + 6
    def on(a, x, d, w, n='print'): y = 14.25 + d * math.cos(q); put(a, (x, y - 3, slope(y) + 5), w, lean=-math.degrees(q), gloss=0.7, name=n)
    on(art('p_Famicom', colour=gold), -1.0, 1.0, 60, 'name'); on(words('TM', 'helvb', gold), 31.5, 3.2, 2.4); on(nin.nintendo(gold), 50, -4.0, 17, 'maker')
    on(drawn(lambda X, Y: np.abs(Y) - 0.3, 104, 1.2, gold, 1800), -11.5, -4.3, 104, 'line'); on(drawn(lambda X, Y: np.abs(Y) - 0.3, 4.2, 1.2, gold, 200), 61.3, -4.3, 4.2, 'line')
    Part('hood', lambda x, y, z: cut(rim(rounded2(x, y - 135.5, 119.4, 31, 1.2), np.abs(z - 36.4) - 2.6, 0.9), np.maximum(rounded2(x, y - 135.5, 113, 25, 0.8), 38.4 - z), 0.3), (-61, 119, 33), (61, 152, 40), 'fc_red', 0.42, 220)
    Part('lever', lambda x, y, z: both(both((np.abs(x) - 20.2 + (z - 36) * 0.17), np.maximum(47.5 - y + (z - 35) * 0.62, y - 69 + (z - 35) * 0.16), 1.2), np.abs(z - 44) - 10, 1.0), (-22, 45, 33), (22, 71, 56), 'fc_red', 0.4, 240)
    Part('leverfoot', lambda x, y, z: box(x, y, z, (0, 58.5, 36.2), (43, 24, 3.0), 0.8), (-23, 45, 34), (23, 72, 39), 'fc_red', 0.4, 90)
    block('powerbed', (-35.5, 43.7, 32), (17, 16.4, 1), 'fc_red', 0.1); Part('power', lambda x, y, z: both(box(x, y, z, (-35.5, 40.5, 35.2), (15.6, 8, 6.4), 0.8), (z - 38.6) * 0.9 + np.abs(y - 41.5) * 0.35, 0.4), (-45, 35, 31), (-26, 46, 41), 'fc_red', 0.35, 120)
    block('reset', (36.2, 43.7, 35), (15.4, 15.4, 5.6), 'fc_red', 1.0)
    put(note('●カセットを抜き\n　差しする時は、\n　必ず本体の電源を\n　切ってください。'), (-37.5, 79, 44), 22, gloss=0.4, name='note'); put(note('●リセットスイッチ\n　を押すと、それまで\n　記憶されていた\n　得点が消去されます。'), (38, 79, 44), 22, gloss=0.4, name='note')
    for t, x, y, w in (('POWER', -50, 48, 9), ('EJECT', 0, 41.5, 11), ('RESET', 51, 40, 9)): put(words(t, 'helvb', '#bab6ab'), (x, y, 44), w, gloss=0.45, name='word')
    Part('tab', lambda x, y, z: rim(rounded2(x - 18.5, z - 6.2, 33, 10.4, 4), np.abs(y + 0.2) - 1.7, 0.7), (0, -3, 0), (37, 3, 13), 'fc_red', 0.35, 130)
    # Behind: the labels and sockets, two fixed leads.
    b = 220.0; block('label', (1.8, b, 15.4), (95.5, 0.7, 6.6), 'fc_label', 0.2)
    for x, t, w in ((38, 'AC ADAPTER', 17), (14, 'TV ◂▸ GAME', 18), (-13, 'CH1 ◂▸ CH2', 18), (-36, 'RF SWITCH', 16)): put(words(t, '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', '#dcdad2'), (x, b + 8, 15.4), w, 'back', gloss=0.5)
    block('ac', (33, b, 7.6), (9, 1, 8), 'fc_deep', 0.2); knob('acpin', (33, b + 0.4, 7.6), 1.3, 1.4, 'k_steel', 1, 0.3, 0.25, 30); socket('rca:steel', -26, 8, b)
    for x in (9, -15): block('switch', (x, b, 8), (10, 1, 4), 'fc_deep', 0.2); block('knob', (x - 2, b + 0.6, 8), (4, 1.8, 3.4), 'fc_black', 0.3)
    for s in (-1, 1): knob('bush', (s * 58.5, b + 0.5, 10.5), 6.4, 3.0, 'nn_wire', 1, 0.6)
    M = np.array([[0, 0, 1, 75.0], [1, 0, 0, 134.0], [0, 1, 0, 33.5], [0, 0, 0, 1]], float); _pad(M, 2)
    # Its short lead from the far end round to the back.
    tube('loop', [(68, 194, 22), (68, 202, 21), (68, 214, 24), (66, 226, 24), (61, 233, 17), (58.5, 230, 11), (58.5, 222, 10.5)], 2.1, 'nn_wire')


def _pad(at, kind):
    def body(x, y, z):
        d = rounded2(x, y, 120, 51, 5); a = rim(d, np.abs(z + 7) - 7, 2.4); a = cut(a, np.maximum(np.abs(z + 8.6) - 0.7, -(d + 1.2)), 0.5)
        return a
    Part('body', body, (-61, -27, -15), (61, 27, 1), 'fc_red', 0.42, 560, at)
    if kind == 1: red = lambda x, y: np.maximum(-11.5 - x, 1.5 - y)
    else: red = lambda x, y: np.minimum(np.maximum(-11.5 - x, 1.5 - y), np.minimum(rounded2(x - 2, y - 6.5, 17, 18, 0.8), rounded2(x + 25.5, y - 13.8, 23.5, 5.6, 0.6)))
    def holes(x, y):
        d = np.minimum(np.maximum(np.abs(x + 37.5) - 13, np.abs(y + 2) - 5), np.maximum(np.abs(x + 37.5) - 5, np.abs(y + 2) - 13)); d = np.minimum(d, np.minimum(length(x - 28.4, y + 8.1) - 6.9, length(x - 45.1, y + 8.1) - 6.9))
        return np.minimum(d, rounded2(x + 0.8, y + 7.5, 36.5, 14, 7)) if kind == 1 else d
    Part('gold', lambda x, y, z: cut(cut(np.maximum(rounded2(x, y - 0.5, 112, 44, 1.4), np.abs(z) - 0.35), red(x, y), 0.15), holes(x, y), 0.1), (-58, -24, -1), (58, 24, 1), 'fc_gold', 0.28, 200, at)
    nin.cross(-37.5, -2, 11.8, 7.8, 2.6, -2, at, 'fc_black')
    for cx, t in ((28.4, 'B'), (45.1, 'A')):
        knob('button', (cx, -8.1, 0.6), 6.0, 3.4, 'fc_black', e=0.7, light=220, at=at, dish=0.7)
        put(on_plate(words(t, 'helvb', '#c9b684'), '#1a1a1a', (0.95, 0.3)), (cx, 1.2, 8), 8.2, gloss=0.5, name='letter', frame=at)
    for y0 in (-9.3, -11.5):                                                                 # the two dark lines
        for x0, x1 in ((-56, -49.5), (-25, -19 if kind == 1 else 21.8), (17.5, 21.8) if kind == 1 else (35, 38.4), (35, 38.4), (51.8, 56)):
            if x1 > x0: put(drawn(lambda X, Y: np.abs(Y) - 0.35, x1 - x0, 0.9, '#2a2622', 400), ((x0 + x1) / 2, y0, 8), x1 - x0, gloss=0.5, name='line', frame=at)
    if kind == 1:
        Part('tray', lambda x, y, z: cut(rim(rounded2(x + 0.8, y + 7.5, 36.0, 13.5, 6.7), np.abs(z + 0.4) - 1.1, 0.4), np.maximum(rounded2(x + 0.8, y + 7.5, 32.6, 10.2, 5), -0.3 - z), 0.3), (-20, -16, -2), (19, 1, 1.5), 'fc_red', 0.3, 200, at)
        for cx in (-9.0, 7.5): Part('pillkey', lambda x, y, z, cx=cx: rim(rounded2(x - cx, y + 8.8, 11, 4.4, 1.6), np.abs(z) - 1.9, 0.7), (cx - 7, -13, -2.5), (cx + 7, -5, 2.5), 'fc_black', 0.25, 110, at)
        for cx, t, w in ((-9, 'SELECT', 9.5), (7.5, 'START', 8)): put(words(t, 'helv', '#221f1c'), (cx, 0.9, 8), w, gloss=0.5, name='word', frame=at)
    else:
        put(words('VOLUME', 'helv', '#221f1c'), (-19, 8.0, 8), 9, gloss=0.5, name='word', frame=at); put(drawn(lambda X, Y: np.maximum(-Y - 1.3, Y - 1.3 * X / 6), 12, 2.8, '#221f1c'), (-31, 8.4, 8), 11, gloss=0.5, name='wedge', frame=at); put(words('MIC', 'helv', '#221f1c'), (2, -7.5, 8), 5, gloss=0.5, name='word', frame=at)
        block('slide', (-33, 13.8, 0.6), (4.6, 4.2, 2.6), 'fc_black', 0.5, at=at)
        def mic(x, y, z): a = rim(rounded2(x - 2, y - 6.5, 15.6, 16.6, 0.8), np.abs(z + 0.2) - 0.9, 0.3); u = (x - 2) + (y - 6.5); v = (x - 2) - (y - 6.5); p = 3.9; return cut(a, fine(np.maximum(length(u - np.round(u / p) * p, v - np.round(v / p) * p) - 0.95 * 1.2, np.maximum(np.abs(x - 2) - 6.9, np.abs(y - 6.5) - 7.3))), 0.15)
        Part('mic', mic, (-7, -3, -2), (11, 16, 1.5), 'fc_red', 0.25, 90, at)
    n = words('I' * kind, '/usr/share/fonts/truetype/liberation/LiberationSerif-Bold.ttf', '#c9b684'); put(on_plate(n, '#1a1a1a', (0.75 - n.shape[1] / n.shape[0] / 2, 0.25), 0.03), (-50, 15.2, 8), 6.8, gloss=0.5, name='number', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(y + 3, z + 7) - 3.3, np.abs(x + 61) - 3), (-65, -8, -12), (-57, 2, -2), 'nn_wire', 0.4, 80, at)


def pad(at=None): _pad(at, 1)
