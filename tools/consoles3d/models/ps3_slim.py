"""
PlayStation 3 Slim (CECH-2000, 2009). 290 x 290 x 65 mm. Measured on iFixit 1121 (front and top, left front corner); its back was not in any picture I could look at closely, so the order of the
sockets there is approximate. Matt, sand-rough lid bent in one sweep; glossy front edges; a round-cornered step for the disc slot. Uses the DualShock 3.
"""
from kit import *
import dualshock3

SETS = {'ps3_slim': dict(console=('ps3_slim_console', -20, 75, 16), pad=('dualshock3_pad', 70, -165, -14), cam=(-4, 30, 1.0))}
mat('p3s_top', '#232426', 0.52, 0.10); mat('p3s_edge', '#0c0d0f', 0.14, 0, 0.5); mat('p3s_base', '#2c3032', 0.42, 0.03); mat('p3s_key', '#3b3d40', 0.25, 0, 0.3, 0.3); mat('p3s_lamp', '#48e07c', 0.3, glow=1.5)


def lid(y):
    t = np.clip((y + 145) / 290, 0, 1); return 46.0 + 19.0 * (1 - np.power(1 - t, 2.35)) - 2.2 * np.clip((t - 0.7) / 0.3, 0, 1) ** 2


def console():
    def nook(x, y):
        """The step cut into the front right; its left end is a quarter circle."""
        q = np.maximum(3.0 - x, 0); return np.maximum(length(q, np.maximum(y + 145, 0)) - 28.0, np.maximum(y + 117.0, -28.0 + 3.0 - 0.0 - x))
    def upper(x, y, z):
        d = np.maximum(np.abs(x) - 145, np.abs(y) - 145); a = rim(d, np.maximum((z - lid(y)) * 0.93, 38.7 - z), 1.0)
        return cut(a, np.maximum(nook(x, y), 36 - z), 0.5)
    Part('lid', upper, (-147, -147, 37), (147, 147, 67), 'p3s_top', 0.62, 4200)
    Part('lower', lambda x, y, z: rim(np.maximum(np.abs(x) - 145, np.abs(y) - 145), np.abs(z - 32.9) - 4.9, 0.9), (-147, -147, 27), (147, 147, 39), 'p3s_edge', 0.6, 260)
    # The glossy lip under the lid's front edge, left of the step.
    Part('lip', lambda x, y, z: np.maximum(rim(np.maximum(np.maximum(x + 27.5, -144.6 - x), np.abs(y + 144.2) - 1.1), np.abs(z - 42.0) - 2.6, 0.35), -99), (-147, -147, 37), (-25, -141, 47), 'p3s_edge', 0.35, 60)
    # The step: a polished floor and a polished wall with the slot.
    def wall(x, y, z):
        a = np.maximum(np.maximum(np.abs(nook(x, y)) - 0.8, np.maximum(x - 144.6, -144.4 - y)), np.maximum(z - np.minimum(50.4, lid(y) - 0.7), 37.6 - z))
        return cut(a, np.maximum(rounded2(x - 68.5, z - 42.0, 126, 2.5, 1.0), np.abs(y + 117) - 4), 0.2)
    Part('wall', wall, (-29, -147, 36), (147, -112, 53), 'p3s_edge', 0.4, 700)
    block('slot', (68.5, -115.5, 42), (127, 1, 4), 'k_deep', 0.1)
    for x, n in ((66.8, 'eject'), (134.1, 'power')): knob(n, (x, -137.2, 37.8), 6.6, 1.6, 'p3s_key', e=0.35, dish=0.25)
    knob('lamp', (134.1, -128.0, 37.8), 0.55, 0.5, 'p3s_lamp', e=0.1, step=0.15, light=16)
    def base(x, y, z):
        a = rim(np.maximum(np.abs(x) - 130 + 0.25 * np.maximum(9 - z, 0), np.abs(y) - 130 + 0.25 * np.maximum(9 - z, 0)), np.abs(z - 15.5) - 12.8, 2.0)
        v = np.maximum(np.maximum(vents(x, y, z, 15.5, 4.6, 2.6, 2), np.abs(z - 15.5) - 9.0), np.maximum(np.abs(y) - 105, 127.5 - np.abs(x))); a = cut(a, fine(v), 0.15)
        v = np.maximum(np.maximum(vents(x, y, z, 15.5, 4.6, 2.6, 2), np.abs(z - 15.5) - 9.0), np.maximum(np.abs(x - 62) - 62, 127.5 - y)); return cut(a, fine(v), 0.15)
    Part('base', base, (-132, -132, 2), (132, 132, 30), 'p3s_base', 0.6, 1800)
    for x in (-104, -81.5): socket('usb:black', x, 15.5, -130.2, -1)
    for x in (-53, -38): knob('led', (x, -130.1, 15.5), 0.9, 0.4, 'p3s_edge', 1, 0.1, 0.2, 24)
    socket('mains', -108, 15.5, 130.4); socket('hdmi:black', -78, 15.5, 130.4); socket('lan', -52, 15.5, 130.4); block('optical', (-32, 130.4, 15.5), (8, 1.4, 8), 'k_black', 0.5); socket('slot', -12, 15.5, 130.4, wide=23, tall=7.5)
    for x in (-105, 105):
        for y in (-105, 105): knob('foot', (x, y, 1.6), 10, 3.2, 'k_rubber', e=0.5, light=60)
    top = 72; I = '#c9cdd0'
    put(art('p_PS3', colour='#08090a'), (84, 42, top), 92, how='sunk', deep=0.7, gloss=0.85, name='mark')
    put(art('i_sony', colour=I), (-121, -150, 42.2), 23, 'front', gloss=0.7, name='maker'); put(art('i_ps', colour=I), (66.5, -123, 47.0), 6.6, 'front', gloss=0.8, name='emblem')
    put(eject_sign(I), (66.8, -137.2, 42), 3.4, gloss=0.5); put(beside(words('I /', 'helv', I), power_sign(I), gap=0.25), (134.1, -137.2, 42), 6.0, gloss=0.5)

