"""
PlayStation 2 Slim (SCPH-75004). 231 x 152 x 28 mm. Measured on iFixit 9694 (top, underside) and checked on PS2-slim-console (Evan-Amos, public domain). Two lids with a glossy strip between
them, two fins under them, a low foot that stands back. Shares the DualShock 2 with the first PS2.
"""
from kit import *
import psx, ps2

SETS = {'ps2_slim': dict(console=('ps2_slim_console', -30, 55, 16), pad=('ps2_pad', 75, -110, -16), cam=(-8, 32, 1.0), plug='ps2_plug', port=(-92, -66.5, 6.2), out=((0, 28, -13), (0, 1, 0)), r=2.0, mt='d2_wire', via=[(-110, -70), (-80, -130), (5, -72)])}
mat('p2s_top', '#1b1c1e', 0.46, 0.09)


def console():
    Part('left', lambda x, y, z: box(x, y, z, (-74.6, 0, 25.6), (81.4, 152, 4.8), 0.6), (-117, -78, 22), (-32, 78, 29), 'p2s_top', 0.5, 80)
    Part('lid', lambda x, y, z: box(x, y, z, (48.5, 0, 25.6), (133.6, 152, 4.8), 0.6), (-20, -78, 22), (117, 78, 29), 'p2s_top', 0.5, 80)
    Part('strip', lambda x, y, z: box(x, y, z, (-26.0, 0, 25.0), (15.0, 151.6, 4.6), 0.4), (-35, -78, 21), (-17, 78, 29), 'p2_gloss', 0.4, 60)
    def fins(x, y, z):
        d = np.maximum(np.abs(x) - 115.5, np.abs(y) - 76); a = np.minimum(rim(d + 0.2, np.abs(z - 20.2) - 1.5, 0.35), rim(d + 0.6, np.abs(z - 15.6) - 1.5, 0.35)); a = np.minimum(a, rim(d + 3.0, np.abs(z - 18.5) - 5.5, 0.3))
        a = cut(a, box(x, y, z, (-66, -78, 18), (96, 10, 8.4), 0.3), 0.1); a = cut(a, box(x, y, z, (-3.5, -78, 20.2), (24.0, 8, 4.2), 0.3), 0.1); return cut(a, box(x, y, z, (98.5, -78, 20.2), (24, 8, 4.2), 0.3), 0.1)
    Part('fins', fins, (-117, -78, 12), (117, 78, 25), 'p2_fin', 0.42, 2400)
    for c in (-89, -40.5):
        block('station', (c, -73.0, 18), (46.5, 6, 8.2), 'p2_fin', 0.5); block('flap', (c, -75.6, 18.0), (42.4, 1.2, 5.6), 'p2_key', 0.4)
    block('open', (-3.5, -75.0, 20.2), (23, 2.8, 3.2), 'p2_key', 0.5); block('powerkey', (98.5, -75.0, 20.2), (22.8, 2.8, 3.2), 'p2_key', 0.5); knob('lamp', (92.5, -76.5, 20.2), 0.7, 0.5, 'p2s_lamp', 1, 0.15, 0.15, 20)
    def foot(x, y, z):
        a = box(x, y, z, (-9.5, 2.5, 7.4), (212, 139, 14), 1.0)
        g = np.maximum(np.maximum(vents(x, y, z, 58, 10.4, 8.6), vents(x, y, z, 6.6, 3.0, 1.5, 2)), np.maximum(np.maximum(np.abs(x - 58) - 20.6, np.abs(z - 6.6) - 3.8), np.abs(y + 67) - 3)); a = cut(a, fine(g), 0.1)
        for c in (-92, -43): a = cut(a, box(x, y, z, (c, -68, 6.2), (42.4, 5, 8.8), 2.0), 0.25)
        s = np.maximum(np.maximum(vents(x, y, z, 0, 7.0, 2.0, 1), np.abs(z - 7) - 3.6), np.maximum(np.abs(y) - 55, 2.0 - (np.abs(x + 9.5) - 104))); return cut(a, fine(s), 0.12)
    Part('foot', foot, (-117, -69, 0), (98, 73, 15), 'p2_body', 0.42, 2200); block('dark', (58, -65.0, 6.6), (42, 1, 8), 'k_deep', 0.2)
    for c in (-92, -43):
        def port(x, y, z, c=c):
            a = box(x, y, z, (c, -65.6, 6.2), (39.4, 3.0, 7.2), 2.0)
            for i in range(9): a = cut(a, np.maximum(length(x - c - (i - 4) * 4.0 - (i // 3 - 1) * 1.0, z - 6.2) - 1.05, y + 65.6), 0.12)
            for g in (-1, 1): a = cut(a, np.maximum(np.abs(x - c - g * 6.6) - 0.35, np.abs(y + 67.1) - 0.7), 0.1)
            return a
        Part('port', port, (c - 21, -68, 1), (c + 21, -63, 12), 'p2_gloss', 0.24, 400)
        for i in range(9): knob('pins', (c + (i - 4) * 4.0 + (i // 3 - 1) * 1.0, -66.2, 6.2), 0.55, 1.2, 'k_gold', 1, 0.2, 0.2, 12)
    for c in (-5, 21): socket('usb:black', c, 6.2, -67, -1)
    block('eye', (88, -66.8, 6.0), (7, 1.0, 6.4), 'p2s_eye', 0.3)
    block('wall', (-9.5, 74.2, 12), (212, 3, 20), 'p2_body', 0.6)
    for k, x, kw in (('jack', -95, {}), ('slot', -60, dict(wide=23, tall=7.5)), ('lan', 20, {}), ('slot', 52, dict(wide=10, tall=6))): socket(k, x, 9.5, 75.6, **kw)
    block('optical', (-30, 75.8, 9.5), (8, 1.4, 8), 'k_black', 0.5)
    for x in (-100, 82):
        for y in (-55, 60): knob('foot', (x, y, 0.3), 6, 1.2, 'k_rubber', e=0.3, light=50)
    top = 33; r = (0, -1, 0); u = (1, 0, 0); I = '#85888c'
    put(art('i_sony', colour='#060607'), (-99, 68, top), 22, how='raised', deep=0.15, gloss=0.8, name='maker')
    Badge(art('i_ps2', colour='#56595e'), (-24.6, 46, top), r, u, 27, 'print', gloss=0.9, name='mark'); Badge(art('s_ps2', (0.30, 0, 1, 1), '#56595e'), (-31.2, 46, top), r, u, 20, 'print', gloss=0.9, name='name')
    put(art('p_PS1'), (47, -82, 20.9), 8.6, 'front', gloss=0.7, name='emblem')
    put(eject_sign('#4a8fe6'), (-3.5, -82, 20.2), 2.6, 'front', gloss=0.5); put(power_sign('#21c0a4'), (98.5, -82, 20.2), 2.6, 'front', gloss=0.5)
    for c, n in ((-89, '1'), (-40.5, '2')): put(words('MEMORY CARD', 'helv', I, 1.15), (c, -82, 18.0), 23, 'front', gloss=0.5); put(words(n, 'helv', I), (c, -82, 12.2), 0.9 if n == '1' else 1.5, 'front', gloss=0.5)


mat('p2s_lamp', '#3fe07a', 0.3, glow=1.5); mat('p2s_eye', '#2a0d11', 0.1, 0, 0.6)
