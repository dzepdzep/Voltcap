"""Atari's real marks, cut out of VoltCap's own logo files: the emblem, the name and the numbers beside it."""
from kit import *


def emblem(c): return art('i_atari', colour=c)
def name(c): return art('b_Atari7800', crop=(0.172, 0, 0.545, 1), colour=c)
def n7800(c): return art('b_Atari7800', crop=(0.56, 0, 1, 1), colour=c)
def thin7800(c): return np.rot90(art('s_atari7800', crop=(0.933, 0, 1, 1), colour=c), -1).copy()
def n5200(c): return np.rot90(art('p_Atari5200', crop=(0.925, 0, 1, 1), colour=c), -1).copy()
def both_(c): return art('b_Atari7800', crop=(0, 0, 0.545, 1), colour=c)
def rainbow(w, h, stops=((0, (240, 150, 40)), (0.25, (222, 60, 40)), (0.55, (52, 70, 160)), (1, (60, 160, 70)))):
    """The thin coloured line under the name."""
    n = 600; t = np.linspace(0, 1, n); a = np.ones((max(4, int(n * h / w)), n, 4), F)
    for i in range(3): a[..., i] = np.interp(t, [s[0] for s in stops], [s[1][i] / 255 for s in stops])[None, :]
    return a
