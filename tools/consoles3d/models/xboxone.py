"""
Xbox One (2013). 333 x 274 x 79 mm. Measured on iFixit 19718 (front left, back with its sockets) and Microsoft-Xbox-One-Console-Set-wKinect (Evan-Amos, public domain); the slats' slant (26 degrees,
9 mm apart along the edge) from both pictures straightened. Pad from Microsoft-Xbox-One-controller (Evan-Amos, public domain).
"""
from kit import *
import series_s

SETS = {'xboxone': dict(console=('xboxone_console', -25, 70, 16), pad=('xboxone_pad', 95, -145, -16), cam=(-5, 28, 1.0))}
mat('xo_matt', '#1f2022', 0.46, 0.04); mat('xo_slat', '#2b2c2f', 0.42, 0.03); mat('xo_silver', '#a3a9ad', 0.28, 0, 0, 0.8); mat('xo_deep', '#060607', 0.7); mat('xo_gloss', '#0b0c0e', 0.07, 0, 1.0)


def console():
    def block2(x, y, z, x0, x1, r=0.7):
        """Half of the case; the underside is cut back all round."""
        d = np.maximum(np.maximum(x0 - x, x - x1), np.abs(y) - 137); g = np.maximum(np.abs(x) - 166.5 + (8 - z) * 0.9, np.abs(y) - 137 + (8 - z) * 0.9) * 0.74
        return np.maximum(rim(d, np.abs(z - 40) - 39, r), g)
    Part('left', lambda x, y, z: cut(block2(x, y, z, -166.5, -0.7), np.maximum(np.maximum(np.abs(z - 41) - 4.2, y + 134.6), x + 2), 0.2), (-168, -139, 0), (1, 139, 80), 'xo_gloss', 0.62, 700)
    def right(x, y, z):
        a = block2(x, y, z, 0.7, 166.5); m = np.maximum(np.maximum(np.abs(x - 81) - 77.5, np.abs(y - 3) - 130.5), 75.4 - z); return cut(a, m, 0.2)
    Part('right', right, (-1, -139, 0), (168, 139, 80), 'xo_matt', 0.62, 700)
    q = math.radians(-26); pitch = 9.0 * math.cos(q)
    def slats(x, y, z):
        v = -math.sin(q) * x + math.cos(q) * y; t = (v % pitch) / pitch; top = 78.8 - 2.6 * np.clip((t - 0.30) / 0.70, 0, 1) * 0 - 3.2 * (t < 0.26); a = np.maximum(np.minimum(np.abs(v - (np.floor(v / pitch) + 0.63) * pitch) - pitch * 0.37, 99), np.abs(z - 76.6) - 2.0)
        return np.maximum(a, np.maximum(np.abs(x - 81) - 77.2, np.abs(y - 3) - 130.2))
    Part('slats', slats, (2, -129, 74), (160, 135, 80), 'xo_slat', 0.5, 1400); block('under', (81, 3, 75.2), (155, 261, 1.0), 'xo_deep', 0.2, step=0.8, light=12)
    # The silver strip with the slot and the eject key.
    def strip(x, y, z): return cut(box(x, y, z, (-84, -135.8, 41), (164.4, 3.0, 8.0), 0.3), np.maximum(rounded2(x + 78.5 , z - 41.0, 136 - 0.9 * np.maximum(-137 - y, 0), 3.6, 0.5), y + 133), 0.6)
    Part('strip', strip, (-168, -138.5, 35), (1, -133, 47), 'xo_silver', 0.35, 200); block('slot', (-78.5, -134.0, 41), (135, 0.8, 3.4), 'k_deep', 0.1); block('eject', (-6.8, -137.3, 41), (4.6, 0.9, 4.6), 'xo_silver', 0.3)
    block('edge', (-83.6, -136.2, 78.0), (165, 1.8, 2.0), 'xo_silver', 0.5, step=0.35)
    # Ribbed cheeks.
    for s in (-1, 1):
        Part('cheek', lambda x, y, z, s=s: np.maximum(np.maximum(np.abs(s * x - 166.6) - 0.7, vents(x, y, z, 0, 4.4, 2.6, 1)), np.maximum(np.abs(y - 8) - 112, np.abs(z - 37) - 22)), (s * 166.6 - 1.5, -106, 13), (s * 166.6 + 1.5, 122, 61), 'xo_matt', 0.45, 60) if not MODE['plain'] else None
    socket_side = block('sideusb', (-166.4, -112, 30), (1.0, 15, 7), 'k_steel', 0.3); block('sideusbin', (-166.9, -112, 30), (0.6, 13, 5), 'k_deep', 0.1)
    # Behind: the slanted vent and the long row of sockets.
    b = 137.0
    def vent(x, y, z): v = (x - (z - 57) * 0.75) ; return np.maximum(np.maximum(np.abs((v + 2.9) % 5.8 - 2.9) - 1.0, np.abs(z - 57) - 6.6), np.maximum(np.abs(x - 52) - 107, np.abs(y - b) - 1.0))
    block('ventbed', (52, b - 0.4, 57), (216, 1.4, 14), 'k_deep', 0.2); Part('vent', vent, (-57, b - 2, 49), (161, b + 2, 65), 'xo_slat', 0.5, 200)
    block('row', (52, b - 0.3, 24), (218, 1.4, 30), 'xo_deep', 0.3)
    socket('mains', 125, 22, b + 0.6); socket('hdmi:black', 98, 20, b + 0.6); block('optical', (76, b + 0.8, 22), (8, 1.6, 8), 'k_black', 0.5); socket('hdmi:black', 52, 20, b + 0.6)
    socket('usb:blue', 27, 28, b + 0.6); socket('usb:blue', 27, 18, b + 0.6); socket('slot', 5, 21, b + 0.6, wide=17, tall=11); socket('jack', -24, 21, b + 0.6); socket('lan', -46, 21, b + 0.6)
    knob('lock', (-112, b + 0.2, 21), 2.4, 0.6, 'k_deep', 1, 0.1)
    for x in (-130, 130):
        for y in (-95, 95): block('foot', (x, y, 0.8), (34, 14, 1.8), 'k_rubber', 0.6)
    put(art('p_XboxSeries', colour='#eef0f2'), (131.2, -142, 43), 15.0, 'front', gloss=0.7, glow=0.7, name='emblem')
    put(beside(art('p_XboxSeries', colour='#aeb3b7'), art('p_Xbox', (0.36, 0, 1, 1), '#aeb3b7'), gap=0.3, heights=(1, 0.62)), (-133, -113, 84), 42, gloss=0.8, name='mark')
    put(eject_sign('#3c4044'), (-6.8, -142, 41), 2.0, 'front', gloss=0.5)
    for x, t, w in ((98, 'HDMI OUT', 12), (76, 'S/PDIF', 8), (52, 'HDMI IN', 11), (5, 'KINECT', 9), (-24, 'IR', 2.4), (-46, 'NETWORK', 11)): put(words(t, 'inter', '#9ea2a6'), (x, 142, 33.5), w, 'back', gloss=0.5)


def pad(at=None): series_s.pad(at, 'one')
