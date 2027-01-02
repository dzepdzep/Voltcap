"""
Super Nintendo Entertainment System, North America SNS-001 (1991). 200 x 242 x 72 mm. Measured on SNES-Mod1-Console-Set and Oxidized-snes (Evan-Amos, public domain). Its back was not photographed: taken from the matching
Japanese machine, approximate.
"""
from kit import *
import nin, snes

SETS = {'snesna': dict(console=('snesna_console', -35, 70, 18), pad=('snesna_pad', 62, -130, -14), cam=(-2, 32, 1.0), plug='snes_plug', port=(-46.5, -1.5, 30), out=((-0.7, 32, -8), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(-95, -95), (-70, -165), (15, -60)])}
mat('su_body', '#bcbbc1', 0.47, 0.05); mat('su_plate', '#b9b8c4', 0.46, 0.04); mat('su_eject', '#918f98', 0.5, 0.05); mat('su_purple', '#5b419f', 0.3, 0.02, 0.2); mat('su_core', '#77757f', 0.5, 0.03); mat('su_deep', '#0a0a0b', 0.8); mat('su_led', '#c02a22', 0.3, glow=0.5)


def console():
    def top(x, y):
        h = np.interp(np.asarray(y).ravel(), [-5, 97, 98.5, 103, 110, 122, 134, 150, 165, 175.5, 176.5, 245], [55, 55, 63.5, 67.0, 69.8, 72, 71.6, 69.6, 66.8, 64, 61, 61]).reshape(np.shape(y)).astype(F); return h
    def front(x): return np.where(np.abs(x - 26) < 42, -3.0 + 0.0 * x, 0.0)
    def body(x, y, z):
        s = np.abs(x) - 100 + 2.5 * np.clip((32 - z) / 26, 0, 1) + 2.5 * np.clip((z - 32) / 23, 0, 1); hump = np.clip((z - 60) / 12, 0, 1) ** 2 * 5; s = s + hump
        a = both(both(s, np.maximum(front(x) - y, y - 242), 2.0), np.maximum(6 - z, (z - top(x, y)) * 0.96), 2.6)
        a = cut(a, np.maximum(np.abs(z - 32) - 0.35, -(np.maximum(s, np.maximum(front(x) - y, y - 242)) + 0.6)), 0.15)
        for cx in (-16.3, 68.3): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - 0.55, y - 98), np.minimum(top(x, y) - 1.4 - z, 99) * 1.0 if False else np.maximum(top(x, y) - 1.6 - z, -99) * (y > 3)), 0.3)
        a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 67.7) - 0.35, np.abs(y - 136) - 38.5), top(x, y) - 1.0 - z), 0.12); a = cut(a, np.maximum(np.abs(x) - 67.7, np.maximum(np.minimum(np.abs(y - 128) - 0.35, np.abs(y - 142) - 0.35), top(x, y) - 1.0 - z)), 0.12)
        for cx in (-45.5, 45.5): a = cut(a, np.maximum(np.maximum(np.abs(x - cx) - 0.3, np.abs(y - 135) - 7), top(x, y) - 0.8 - z), 0.12)
        for cx, y0 in ((-46.5, 0.0), (38.0, -3.0)):
            a = cut(a, np.maximum(np.maximum(np.abs(x - cx - 0.5) - 28, np.abs(z - 29) - 9.6), y - y0 - 9), 0.3)
        a = cut(a, np.maximum(rounded2(x, z - 19, 122, 19, 2), 239 - y), 0.5)
        a = cut(a, np.maximum(np.maximum(vents(x, y, z, 3, 6, 3, 0), np.maximum(np.abs(x) - 66, np.maximum(36 - z, 236 - y))), 0), 0.3) if False else a
        return a
    Part('body', body, (-101, -4, 5), (101, 243, 73.5), 'su_body', 0.65, 4200)
    def tray(x, y, z): d = rounded2(x, y - 121, 188, 230, 12); w = 1.3 * np.cos(np.where(np.abs(x) > 82, y, x) * 2 * math.pi / 6.1); return np.maximum(d + w - 0.5, np.abs(z - 3.4) - 3.4)
    Part('tray', tray, (-97, 3, -0.5), (97, 239, 7.5), 'su_body', 0.55, 900)
    for cx, y0 in ((-46.5, 0.0), (38.0, -3.0)):
        sd = 1 if cx < 0 else -1
        def plate(x, y, z, cx=cx, y0=y0, sd=sd):
            a = rim(rounded2(x - cx - 0.5, z - 29, 55, 18.4, 1.6), np.abs(y - y0 - 3) - 5.0 + 0.0011 * np.square(x - cx), 0.9); h = snes.port_hole((x - cx) * sd, z - 30, 1); a = cut(a, np.maximum(h - 1.3, y - y0 + 0.4), 0.4); return cut(a, h, 0.2)
        Part('plate', plate, (cx - 29, y0 - 3, 19), (cx + 30, y0 + 9, 40), 'su_plate', 0.4, 420); block('portbed', (cx, y0 + 7.6, 30), (38, 0.8, 13), 'su_deep', 0.2); snes.port_core('portcore', cx, 30, y0 - 0.6, sd, 'su_core')
    # The sliding keys with their dished tops, and the eject plate between them.
    def slider(x, y, z, cx, cy):
        a = both(rounded2(x - cx, y - cy, 59, 26.6, 2.6), np.maximum(z - 60.2, 52 - z), 1.6); a = union(a, box(x, y, z, (cx, cy - 11.2, 55.4), (59, 4, 9.6), 1.2), 0.5); e = length(np.maximum(np.abs(x - cx) - 17, 0), (y - cy - 0.5) * 1.0) - 8.6
        return cut(a, np.maximum(e, 58.6 - z + 0.0), 1.2)
    for cx, cy in ((-39.5, 69), (43.5, 67.5)): Part('slider', lambda x, y, z, cx=cx, cy=cy: slider(x, y, z, cx, cy), (cx - 31, cy - 15, 49), (cx + 31, cy + 15, 62), 'su_purple', 0.4, 420)
    Part('eject', lambda x, y, z: rim(rounded2(x + 1, y - 59, 33.6, 73, 1.2), np.abs(z - 54.4) - 1.3, 0.5), (-19, 21, 52), (17, 97, 57), 'su_eject', 0.4, 100)
    knob('led', (-83.2, -0.1, 31.8), 1.8, 1.6, 'su_led', 1, 0.5, 0.25, 50)
    L = '#dedbea'; z = 80; G = '#77747f'
    put(words('POWER', 'helvi', L, 0.9), (-39.5, 69.5, z), 14, gloss=0.6, name='word')
    put(beside(words('RESET', 'helvi', L, 0.9), drawn(lambda X, Y: np.maximum(-Y - 0.8, np.abs(X) * 0.86 + Y * 0.5 - 0.5), 2, 2, L), gap=0.3, heights=(1, 1)), (43.5, 68, z), 17, gloss=0.6, name='word'); put(words('EJECT', 'helvi', L, 0.9), (-1, 33, z), 13, gloss=0.5, name='word')
    put(nin.super_nintendo(G), (-34, 112, z), 54, lean=-15, gloss=0.5, name='name')
    put(nin.nintendo_oval('#9a98a2'), (65, 209, z), 29, gloss=0.5, name='maker')
    for cx, y0, t in ((-46.5, -8, '1'), (38, -11, '2')): put(words(t, 'helvb', '#8a8892'), (cx + 0.5, y0, 22.2), 1.3 if t == '1' else 1.9, 'front', gloss=0.5, name='number')
    b = 239.2; block('rear', (0, b, 19), (121, 0.8, 18.4), 'su_core', 0.2); socket('av', 30, 20, b + 0.4, wide=24, tall=8); socket('rca:steel', 4, 20, b); block('chan', (-16, b + 0.5, 20), (7, 0.8, 4), 'su_deep', 0.2); knob('dc', (-38, b + 0.5, 20), 4.2, 1.0, 'su_deep', 1, 0.1); knob('dcpin', (-38, b + 1.0, 20), 1.1, 1.4, 'k_steel', 1, 0.3, 0.25, 30)
    for x, t, w in ((30, 'MULTI OUT', 16), (4, 'RF OUT', 10), (-16, 'CH3-CH4', 10), (-38, 'AC ADAPTER', 15)): put(words(t, 'helvb', '#a5a3ac', 1.1), (x, b + 8, 12.4), w, 'back', gloss=0.5, name='word')


def pad(at=None): snes.pad(at, 'us')
