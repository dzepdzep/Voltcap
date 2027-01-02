"""
Nintendo Entertainment System, front loader NES-001 (1985). 256 x 203 x 88.9 mm. Measured on Nintendo-Entertainment-System-NES-Console-FL / FR / BR, NES-Console-Set and NES-Controller-Flat (Evan-Amos, public domain).
"""
from kit import *
import nin

SETS = {'nes': dict(console=('nes_console', -35, 75, 20), pad=('nes_pad', -60, -150, 12), cam=(-2, 30, 1.0), plug='nes_plug', port=(65, 0.5, 28.5), out=((-27, 27, -9), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(62, -105), (20, -130), (-15, -100), (-55, -95)])}
mat('ne_top', '#c9c8c4', 0.5, 0.06); mat('ne_low', '#827e7c', 0.52, 0.06); mat('ne_black', '#1b1b1d', 0.42, 0.05); mat('ne_key', '#7a7775', 0.5, 0.04); mat('ne_deep', '#08080a', 0.8); mat('ne_led', '#c8231c', 0.25, glow=0.8); mat('ne_rib', '#cfcecb', 0.5, 0.04)
mat('ne_pad', '#d0cfcb', 0.45, 0.04); mat('ne_plate', '#2c3032', 0.55, 0.12); mat('ne_stripe', '#98988f', 0.5, 0.05); mat('ne_red', '#c2201c', 0.16, 0, 0.5); mat('ne_rubber', '#1d1e20', 0.6)
W, D, M, H = 128.0, 203.2, 47.5, 88.9


def console():
    def upper(x, y, z):
        a = box(x, y, z, (0, D / 2, (M + 0.5 + H) / 2), (2 * W, D, H - M - 0.5), 1.6)
        a = cut(a, np.maximum(np.maximum(np.abs(x - 74) - 20.6, np.minimum(y - 0.9, H - 0.9 - z)), -99), 0.15)                      # the black band's bed: face, top
        a = cut(a, np.maximum(np.abs(x - 74) - 20.6, D - 0.9 - y), 0.15)
        d = np.maximum(np.abs(x + 21) - 73.5, np.maximum(y - 37.8, 56.5 - z)); line = np.maximum(np.abs(d) - 0.35, np.minimum(y - 1.3, H - 1.3 - z)); return cut(a, line, 0.1)
    Part('upper', upper, (-W - 1, -1, M - 1), (W + 1, D + 1, H + 1), 'ne_top', 0.62, 1300)
    def lower(x, y, z):
        s = np.abs(x) - W + 14.5 * np.clip((M - z) / 43, 0, 1.2); a = both(both(s * 0.95, np.abs(y - D / 2) - D / 2, 1.4), np.abs(z - 26) - 21.5, 0.6)
        a = cut(a, np.maximum(np.abs(x - 74) - 20.7, y - 1.2), 0.1); a = cut(a, np.maximum(np.maximum(np.abs(x - 79.5) - 30.5, z - 36), 190 - y), 0.5)
        e = np.maximum(np.abs(x + 66.2) - 35.2, np.abs(z - 29.5) - 14.5); a = cut(a, np.maximum(np.abs(e) - 0.22, y - 0.5), 0.1)
        for cx in (-76.7, -48.4): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - 12.9, np.abs(z - 24.2) - 6.8), y - 3), 0.2)
        a = cut(a, np.maximum(np.maximum(np.abs(x - 74.2) - 17.6, np.abs(z - 28.6) - 11.6), y - 9), 0.2)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 94.3) - 2.3, np.abs(z - 24.5) - 2.3), y - 2), 0.1)
        sl = np.maximum(vents(x, y, z, 78, 7.2, 3.6, 1), np.maximum(np.abs(y - 78) - 55, np.abs(z - 20) - 8.5)); a = cut(a, np.maximum(sl, W - 14 - np.abs(x)), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(y - 155) - 15, np.abs(z - 23.5) - 9), W - 16 - x), 0.5); a = cut(a, np.maximum(np.maximum(np.abs(x + 20) - 7, z - 14), 195 - y), 0.5)
        return a
    Part('lower', lower, (-W - 1, -1, 3), (W + 1, D + 1, M + 1), 'ne_low', 0.62, 1700)
    block('seam', (0, D / 2, M + 0.2), (2 * W - 1.6, D - 1.6, 1.4), 'ne_deep', 0.2, step=0.8, light=12)
    # The flap's own face a hair proud, with its finger lip.
    Part('flap', lambda x, y, z: np.maximum(box(x, y, z, (-21, 18.4, 73.0), (146, 38.0, 32.8), 1.8), np.minimum(y - 1.0, H - 1.0 - z)), (-96, -2, 55), (54, 39, 91), 'ne_top', 0.5, 320)
    block('lip', (-22, -1.6, 57.4), (30, 2.8, 1.8), 'ne_top', 0.7)
    # The black band: face, top front, ribs, top back, back.
    def band(x, y, z):
        a = np.maximum(np.abs(x - 74) - 20.2, np.maximum(-0.3 - y, np.maximum(z - H - 0.3, np.minimum(y - 1.6, H - 1.6 - z)))); a = np.maximum(a, np.maximum(4.9 - z, y - 37.3))
        a = cut(a, np.minimum(np.minimum(np.minimum(np.maximum(np.abs(z - 75) - 0.3, y - 0.5), np.maximum(np.abs(z - 54.5) - 0.3, y - 0.5)), np.maximum(np.abs(z - 46.5) - 0.3, y - 0.5)), np.maximum(np.maximum(np.abs(z - 12.5) - 0.3, y - 0.5), -99)), 0.1)
        a = cut(a, np.maximum(np.abs(y - 19) - 0.3, H - 0.5 - z), 0.1)
        for cx in (64.8, 83.6): a = cut(a, np.maximum(mouth(x - cx, z - 28.6), y - 9), 0.2)
        return a
    mouth = Flat([(-7.6, -9.5), (-5.6, -11), (5.4, -11), (7.6, -8.8), (7.6, 4.4), (1.2, 11), (-5.6, 11), (-7.6, 9.2)], 0.15, 6, 0.2)
    Part('band', band, (53, -1, 4), (95, 38, H + 1), 'ne_black', 0.4, 420)
    for cx in (64.8, 83.6):
        block('portbed', (cx, 8.0, 28.6), (16, 1.0, 22.6), 'ne_deep', 0.2)
        Part('portcore', lambda x, y, z, cx=cx: cut(np.maximum(mouth(x - cx, z - 28.6) + 2.4, np.abs(y - 4.6) - 4.0), _pins(x - cx, y, z - 28.6), 0.1), (cx - 8, -1, 17), (cx + 8, 10, 40), 'ne_black', 0.3, 260)
    Part('ribs', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 74) - 20.2, np.abs(y - 101.2) - 63.6), np.maximum(vents(x, y, z, 41.2, 7.3, 4.9, 1), np.abs(z - H + 0.6) - 0.85)), (53, 36, H - 2), (95, 166, H + 1), 'ne_rib', 0.45, 260)
    block('ribbed', (74, 101.2, H - 1.2), (40.6, 127.5, 0.8), 'ne_stripe', 0.1, step=0.6, light=12)
    def rear(x, y, z):
        a = np.maximum(np.abs(x - 74) - 20.2, np.maximum(165.6 - y, np.maximum(y - D - 0.3, np.maximum(z - H - 0.3, np.minimum(D - 1.6 - y, H - 1.6 - z))))); a = np.maximum(a, M + 0.6 - z)
        return cut(a, np.minimum(np.maximum(np.abs(y - 185) - 0.3, H - 0.5 - z), np.minimum(np.maximum(np.abs(z - 75) - 0.3, D - 0.5 - y), np.maximum(np.abs(z - 55) - 0.3, D - 0.5 - y))), 0.1)
    Part('rear', rear, (53, 165, M), (95, D + 1, H + 1), 'ne_black', 0.4, 200)
    # Keys, lamp, jacks.
    for cx in (-76.7, -48.4): block('key', (cx, -0.6, 24.2), (24.6, 6.4, 12.2), 'ne_key', 0.9, step=0.35)
    block('led', (-94.3, 0.4, 24.5), (4.2, 1.6, 4.2), 'ne_led', 0.3)
    red = '#b5302a'; put(nin.nes('POWER', red), (-76.7, -8, 24.2), 13.5, 'front', gloss=0.5); put(nin.nes('RESET', red), (-48.4, -8, 24.2), 13.5, 'front', gloss=0.5); put(nin.nes('1', red), (64.0, -8, 43), 2.4, 'front', gloss=0.5); put(nin.nes('2', red), (83.5, -8, 43), 4.6, 'front', gloss=0.5)
    put(nin.nintendo('#c02a25'), (-71.2, -8, 77.0), 39.0, 'front', gloss=0.55, name='maker')
    put(beside(art('p_NES', (0, 0.62, 1, 0.83), '#c02a25'), art('p_NES', (0.25, 0.83, 0.80, 1), '#c02a25'), gap=0.55, heights=(1, 1)), (-52.6, -8, 67.0), 76.5, 'front', gloss=0.55, name='name')
    for y, k in ((163, 'yellow'), (147, 'red')):                                         # picture and sound, on the right
        x = 110.6; knob('rca', (x + 0.6, y, 23.5), 4.6, 2.6, 'k_' + k, 0, 0.4); knob('rcapin', (x + 3.4, y, 23.5), 3.1, 6, 'k_steel', 0, 0.3, light=60); knob('rcahole', (x + 6.35, y, 23.5), 1.4, 0.4, 'k_deep', 0, 0.1, light=30)
    b = 190.4; block('ac', (97, b, 28), (10, 1.4, 11), 'ne_deep', 0.3); knob('acpin', (97, b + 1.2, 28), 1.5, 2, 'k_steel', 1, 0.3, 0.25, 30); block('chan', (77, b, 27), (9, 1.4, 7), 'ne_deep', 0.3); block('chank', (75.5, b + 1.0, 27), (3.6, 2, 5), 'ne_black', 0.3); socket('rca:white', 62.5, 26, b - 0.4)
    block('strip', (79.5, b - 0.2, 15.5), (56, 0.8, 5), 'ne_key', 0.2)
    for x, t, w in ((96, 'AC ADAPTER', 14), (78, 'CH3-CH4', 10), (62, 'RF SWITCH', 13)): put(words(t, 'helvb', red, 1.35), (x, b + 8, 15.5), w, 'back', gloss=0.5)
    for s in (-1, 1):
        for y in (22, 181): block('foot', (s * 96, y, 2.5), (14, 14, 5), 'ne_deep', 1.0)


def _pins(x, y, z):
    d = None
    for i, (px, pz) in enumerate([(-2.6, 7.0), (-2.6, 2.4), (-2.6, -2.2), (-2.6, -6.8), (2.5, 2.4), (2.5, -2.2), (2.5, -6.8)]):
        q = np.maximum(length(x - px, z - pz) - 1.95, y - 6); d = q if d is None else np.minimum(d, q)
    return d


def plug():
    def grip(x, y, z): w = 8.2 - 0.10 * np.maximum(-y - 12, 0); return both(both(np.abs(x) - w + 1, np.abs(z) - w - 3.4 + 0.10 * np.maximum(-y - 12, 0), 2.0), np.abs(y + 11.5) - 11.5, 1.2)
    Part('grip', lambda x, y, z: cut(grip(x, y, z), np.maximum(np.abs(y + 5) - 0.35, -(grip(x, y, z) + 0.6)), 0.2), (-10, -25, -14), (10, 2, 14), 'ne_black', 0.4, 300)
    Part('neck', lambda x, y, z: np.maximum(length(x, z) - 4.0 + 0.09 * np.maximum(-y - 24, 0), np.abs(y + 30) - 8) + 0.0, (-6, -39, -6), (6, -21, 6), 'nn_wire', 0.4, 140)


def pad(at=None):
    Part('body', lambda x, y, z: cut(cut(both(rim(rounded2(x, y, 123.4, 53.2, 2.6), np.abs(z + 8.75) - 8.75, 1.3), -99 + 0 * x), np.maximum(rounded2(x, y + 2.4, 116.2, 41.0, 1.0), -0.35 - z), 0.1), np.maximum(np.abs(z + 8.2) - 0.2, -(rounded2(x, y, 123.4, 53.2, 2.6) + 0.45)), 0.1), (-63, -28, -19), (63, 28, 1), 'ne_pad', 0.42, 620, at)
    L = [(-4.7, 15.0, 5.9), (-4.7, 7.3, 5.8), (-4.7, -0.4, 5.8), (-4.7, -21.1, 3.2)]
    def plate(x, y, z):
        a = np.maximum(rounded2(x, y + 2.4, 115.9, 40.6, 0.9), np.abs(z + 0.25) - 0.45); a = cut(a, np.minimum(np.maximum(np.abs(x + 40) - 12.1, np.abs(y + 4.8) - 4.9), np.maximum(np.abs(x + 40) - 4.9, np.abs(y + 4.8) - 12.1)), 0.1)
        for cx in (25.0, 41.1): a = cut(a, rounded2(x - cx, y + 10.9, 13.7, 13.7, 0.8), 0.1)
        return cut(a, rounded2(x + 4.4, y + 10.9, 34.4, 12.6, 1.4), 0.1)
    Part('plate', plate, (-59, -24, -1), (59, 19, 1), 'ne_plate', 0.25, 200, at)
    for cx, cy, h in L: Part('stripe', lambda x, y, z, cx=cx, cy=cy, h=h: np.maximum(rounded2(x - cx, y - cy, 34.7, h, 0.9), np.abs(z + 0.1) - 0.42), (-23, cy - 4, -1), (14, cy + 4, 1), 'ne_stripe', 0.3, 60, at)
    def rimmed(d, r=0.35): return lambda x, y, z: rim(d(x, y), np.abs(z + 0.4) - 1.0, r)
    Part('crossrim', lambda x, y, z: cut(rimmed(lambda x, y: np.minimum(np.maximum(np.abs(x + 40) - 11.9, np.abs(y + 4.8) - 4.7), np.maximum(np.abs(x + 40) - 4.7, np.abs(y + 4.8) - 11.9)))(x, y, z), np.maximum(np.minimum(np.maximum(np.abs(x + 40) - 10.6, np.abs(y + 4.8) - 3.7), np.maximum(np.abs(x + 40) - 3.7, np.abs(y + 4.8) - 10.6)), -3 - z), 0.1), (-53, -18, -3), (-27, 8, 2), 'ne_pad', 0.28, 200, at)
    block('crossbed', (-40, -4.8, -2.6), (22, 22, 1), 'ne_deep', 0.1, at=at); nin.cross(-40, -4.8, 10.1, 6.6, 2.6, -2.4, at)
    Part('tray', lambda x, y, z: cut(cut(rim(rounded2(x + 4.4, y + 10.9, 34.1, 12.2, 1.4), np.abs(z + 0.4) - 1.0, 0.35), np.maximum(rounded2(x + 4.4, y + 10.9, 30.6, 8.8, 0.9), 0.05 - z), 0.15), np.minimum(rounded2(x + 12.5, y + 11, 10.5, 4.5, 2.2), rounded2(x - 3.5, y + 11, 10.5, 4.5, 2.2)), 0.1), (-23, -18, -2), (14, -4, 1.5), 'ne_pad', 0.28, 220, at)
    for cx in (-12.5, 3.5): Part('pill', lambda x, y, z, cx=cx: rim(rounded2(x - cx, y + 11, 9.9, 3.9, 1.95), np.abs(z) - 1.7, 0.7), (cx - 6, -14, -2.5), (cx + 6, -8, 2.5), 'ne_rubber', 0.25, 120, at)
    for cx in (25.0, 41.1):
        Part('square', lambda x, y, z, cx=cx: cut(rim(rounded2(x - cx, y + 10.9, 13.4, 13.4, 0.8), np.abs(z + 0.4) - 1.0, 0.3), length(x - cx, y + 10.9) - 5.75, 0.15), (cx - 8, -19, -2), (cx + 8, -3, 1.5), 'ne_pad', 0.28, 120, at)
        knob('button', (cx, -10.9, 0.3), 5.45, 3.6, 'ne_red', e=0.6, light=220, at=at, dish=0.9)
    r = '#b9302b'; put(nin.nintendo(r), (33.8, 8.1, 8), 25, gloss=0.5, name='maker', frame=at); put(nin.nes('SELECT', r), (-12.3, -0.4, 8), 14.3, gloss=0.5, name='word', frame=at); put(nin.nes('START', r), (4.9, -0.4, 8), 12.9, gloss=0.5, name='word', frame=at)
    put(nin.nes('B', r), (30.6, -20.9, 8), 3.0, gloss=0.5, name='word', frame=at); put(nin.nes('A', r), (46.6, -20.9, 8), 3.1, gloss=0.5, name='word', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(x + 27, z + 9) - 3.2, np.abs(y - 27) - 3), (-32, 22, -14), (-22, 31, -4), 'nn_wire', 0.4, 80, at)
