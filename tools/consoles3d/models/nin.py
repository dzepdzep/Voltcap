"""What several Nintendo machines share: the real wordmark, the cross key, the NES's own lettering, leads that end in a grommet."""
from kit import *

mat('nn_wire', '#141416', 0.5); mat('nn_cross', '#17181a', 0.3, 0.01)


_RED = lambda r, g, b: np.clip((r - g - 0.15) * 2.5, 0, 1)
def nintendo(colour): return art('p_NES', (0.115, 0.12, 0.91, 0.46), colour, _RED)
def nintendo_oval(colour): return art('p_NES', (0, 0, 1, 0.56), colour, _RED)


_L = {'A': [[(0, 0), (0, 3), (1, 4), (4, 4), (5, 3), (5, 0)], [(0, 1.7), (5, 1.7)]], 'B': [[(0, 0), (4, 0), (5, 1), (4.4, 2), (5, 3), (4, 4), (0, 4), (0, 0)], [(0, 2), (4.4, 2)]], 'C': [[(5, 4), (1, 4), (0, 3), (0, 1), (1, 0), (5, 0)]],
      'E': [[(5, 4), (1, 4), (0, 3), (0, 1), (1, 0), (5, 0)], [(0, 2), (4.4, 2)]], 'L': [[(0, 4), (0, 1), (1, 0), (5, 0)]], 'O': [[(1, 0), (4, 0), (5, 1), (5, 3), (4, 4), (1, 4), (0, 3), (0, 1), (1, 0)]], 'P': [[(0, 0), (0, 4), (4, 4), (5, 3.3), (5, 2.3), (4, 1.6), (0, 1.6)]],
      'R': [[(0, 0), (0, 4), (4, 4), (5, 3.3), (5, 2.4), (4, 1.8), (0, 1.8)], [(3.4, 1.8), (5, 0)]], 'S': [[(5, 4), (1, 4), (0, 3.3), (0, 2.7), (1, 2), (4, 2), (5, 1.3), (5, 0.7), (4, 0), (0, 0)]], 'T': [[(-0.2, 4), (5.2, 4)], [(2.5, 4), (2.5, 0)]], 'W': [[(0, 4), (0, 1), (1, 0), (4, 0), (5, 1), (5, 4)], [(2.5, 0), (2.5, 3)]],
      '1': [[(1.6, 4), (2.9, 4), (2.9, 0)]], '2': [[(0, 4), (4, 4), (5, 3.3), (5, 2.7), (4, 2), (1, 2), (0, 1.3), (0, 0), (5, 0)]], 'D': [[(0, 0), (0, 4), (4, 4), (5, 3), (5, 1), (4, 0), (0, 0)]], 'I': [[(2.5, 0), (2.5, 4)]], 'V': [[(0, 4), (0, 2), (2.5, 0), (5, 2), (5, 4)]], 'U': [[(0, 4), (0, 1), (1, 0), (4, 0), (5, 1), (5, 4)]], 'F': [[(5, 4), (1, 4), (0, 3), (0, 0)], [(0, 2), (4.4, 2)]], 'H': [[(0, 0), (0, 4)], [(5, 0), (5, 4)], [(0, 2), (5, 2)]]}


def nes(text, colour):
    """The squared lettering of the NES (SELECT, START, POWER, RESET, A, B), drawn after the photographs."""
    w = len(text) * 6.5
    def f(x, y):
        d = np.full_like(x, 99)
        for i, c in enumerate(text):
            for line in _L.get(c, []):
                for (ax, ay), (bx, by) in zip(line, line[1:]):
                    ax += i * 6.5 - w / 2 + 0.75; bx += i * 6.5 - w / 2 + 0.75; ay, by = ay - 2, by - 2; ux, uy = bx - ax, by - ay; t = np.clip(((x - ax) * ux + (y - ay) * uy) / (ux * ux + uy * uy), 0, 1); d = np.minimum(d, length((x - ax - t * ux), (y - ay - t * uy)))
        return d - 0.47
    return drawn(f, w + 1, 5.4, colour, px=min(1600, 260 * len(text)))


def cross(cx, cy, half, arm, top, low, at=None, mt='nn_cross', dish=0.8, light=420, name='cross', arrows=True, e=0.6):
    """The cross key: arms [arm] wide reaching [half], top at [top]; a small hollow in the middle, its arrows cut in."""
    def f(x, y, z):
        X = np.abs(x - cx); Y = np.abs(y - cy); d = np.minimum(np.maximum(X - half, Y - arm / 2), np.maximum(X - arm / 2, Y - half)); q = length(X, Y)
        a = rim(d, np.maximum(z - top + 0.5 * np.clip(1 - q / half, 0, 1), low - z), e); a = cut(a, ball(x, y, z, (cx, cy, top + 3.6), (4.4, 4.4, 4.4)), 0.25)
        if arrows:
            u = np.maximum(X, Y); v = np.minimum(X, Y); s = half * 0.66; tip = np.maximum(np.abs(v) * 0.8 + (u - s - arm * 0.18) * 0.72, s - 0.4 - u); stem = np.maximum(v - arm * 0.16, np.abs(u - s + arm * 0.22) - arm * 0.22); a = cut(a, fine(np.maximum(np.minimum(tip, stem), top - 0.45 - z)), 0.1)
        return a
    Part(name, f, (cx - half - 1.5, cy - half - 1.5, low - 1), (cx + half + 1.5, cy + half + 1.5, top + 1.5), mt, 0.3, light, at)


def grommet():
    """Not a plug: where a fixed lead leaves the case. Goes in towards +y."""
    Part('grommet', lambda x, y, z: np.maximum(length(x, z) - 4.6 - 0.12 * np.clip(y + 9, 0, 9), np.abs(y + 4) - 6), (-7, -11, -7), (7, 3, 7), 'nn_wire', 0.4, 120)


def super_nintendo(colour):
    """The slanted SUPER NINTENDO with its bar underneath, the letters of the bar left open."""
    top = art('b_SNES', colour=colour); h, w = top.shape[:2]; bar = int(h * 0.34); gap = int(h * 0.10); out = np.zeros((h + gap + bar, w, 4), top.dtype); out[..., :3] = top[h // 2, w // 2, :3] if top[h // 2, w // 2, 3] > 0.5 else np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)]) / 255
    out[:h, :, 3] = top[..., 3]; t = words('ENTERTAINMENT SYSTEM', 'helvi', colour, 0.9, 0.30)
    from PIL import Image
    k = int(bar * 0.62); m = np.asarray(Image.fromarray((t[..., 3] * 255).astype(np.uint8)).resize((int(w * 0.95), k))).astype(top.dtype) / 255; b = np.ones((bar, w), top.dtype); y = (bar - k) // 2; x = (w - m.shape[1]) // 2; b[y:y + k, x:x + m.shape[1]] -= m; out[h + gap:, :, 3] = b; return out


def super_emblem(): return art('p_SNES', (0, 0, 0.198, 1))
