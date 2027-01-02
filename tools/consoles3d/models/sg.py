"""What Sega's machines share: the real marks (cut out of VoltCap's own logo files), the nine-pin sockets and plugs, and the black lead."""
from kit import *

mat('sg_wire', '#161617', 0.5); mat('sg_deep', '#070708', 0.85); mat('sg_plug', '#1c1c1e', 0.45, 0.05); mat('sg_core', '#111113', 0.5)


def paper(r, g, b): return np.clip((r - 0.35) * 1.9, 0, 1)                  # the white plate between them


def genesis(colour): return art('p_Genesis', colour=colour, keep=paper)     # as printed on the machine: a light plate, letters left open
def sega(colour): return art('b_MasterSystem', crop=(0.18, 0, 0.82, 0.512), colour=colour)


def dee(x, z, w=18.0, h=9.4, r=2.4):
    """The D of a nine-pin socket, wide side up."""
    q = np.abs(x) - w / 2 + 0.17 * (h / 2 - z) + r; p = np.abs(z) - h / 2 + r
    return length(np.maximum(q, 0), np.maximum(p, 0)) + np.minimum(np.maximum(q, p), 0) - r


def nine(cx, y, cz, out=-1):
    """Its pins, standing in the dark on a wall at [y] and pointing [out]."""
    block('sg_bed', (cx, y, cz), (20, 0.8, 10.5), 'sg_deep', 0.2)
    for row, n, z in ((0, 5, 1.5), (1, 4, -1.5)):
        for i in range(n): rodpin(cx + (i - (n - 1) / 2) * 2.77, y + out * 2.6, cz + z)


def rodpin(x, y, z): knob('pin', (x, y, z), 0.55, 5.0, 'k_steel', 1, 0.2, 0.2, 24)


def plug9(name='sg_plug'):
    """The moulded nine-pin plug of the pads: flat hood with two ribs of grip on each side, then a ribbed boot."""
    def grip(x, y, z):
        w = np.interp(np.asarray(y, F).ravel(), [-40, -33, -26, -8, 2], [6.0, 8.5, 14.2, 15.4, 15.4]).reshape(np.shape(y)).astype(F); a = both(both(np.abs(x) - w, np.abs(z) - np.minimum(w * 0.9, 6.8), 2.2), np.abs(y + 18.5) - 19.5, 1.2)
        g = np.maximum(vents(x, y, z, -20, 2.6, 1.2, 1), np.maximum(w - 0.8 - np.abs(x), np.abs(y + 14) - 8)); a = cut(a, fine(g), 0.15); return cut(a, np.maximum(rounded2(x, y + 15, 17, 13, 2.5), 6.0 - z), 0.3)
    Part('grip', grip, (-17, -40, -8), (17, 2, 8), name, 0.42, 420)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.6 + 0.10 * np.maximum(-y - 38, 0), np.abs(y + 45) - 8.5), fine(np.maximum(vents(x, y, z, -41, 3, 1.1, 1), 3.2 - length(x, z))), 0.2), (-7, -55, -7), (7, -35, 7), 'sg_wire', 0.38, 200)


def phones(c): return drawn(lambda x, y: np.minimum(np.maximum(np.abs(length(x, y) - 1.5) - 0.16, -y - 0.5), box2(np.abs(x) - 1.45, y + 1.0, 0.75, 1.5)), 4.2, 4.4, c)
def box2(x, y, w, h): return np.maximum(np.abs(x) - w / 2, np.abs(y) - h / 2)
