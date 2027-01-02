"""trace.py <photo> <name> <mm wide> [thr] [turn] : the outline of a controller on a plain background, made symmetrical and smooth, in mm
(x from its middle, y upwards from its middle) -> outlines.json. A measurement of the real thing; no picture is kept."""
import sys, json, os, math
import numpy as np
from PIL import Image
from scipy import ndimage
from skimage import measure
photo, name, wide = sys.argv[1], sys.argv[2], float(sys.argv[3]); thr = float(sys.argv[4]) if len(sys.argv) > 4 else 24; turn = float(sys.argv[5]) if len(sys.argv) > 5 else 0
im = Image.open(photo)
if im.mode in ('RGBA', 'LA', 'P'):
    im = im.convert('RGBA'); m = np.asarray(im)[..., 3] > 128
else:
    a = np.asarray(im.convert('RGB')).astype(float); bg = np.median(np.concatenate([a[:4].reshape(-1, 3), a[-4:].reshape(-1, 3)]), 0); m = np.abs(a - bg).max(-1) > thr
if turn: m = np.asarray(Image.fromarray((m * 255).astype('uint8')).rotate(turn, expand=True)) > 127
m = ndimage.binary_closing(np.pad(m, 20), iterations=6); m = ndimage.binary_fill_holes(m); l, n = ndimage.label(m); m = l == 1 + np.argmax(ndimage.sum(m, l, range(1, n + 1)))
m = ndimage.binary_opening(m, iterations=4)
ys, xs = np.nonzero(m); x0, x1, y0, y1 = xs.min(), xs.max(), ys.min(), ys.max(); k = wide / (x1 - x0)
m = m[y0 - 10:y1 + 11, x0 - 10:x1 + 11]
d = ndimage.distance_transform_edt(m) - ndimage.distance_transform_edt(~m); d = ndimage.gaussian_filter((d + d[:, ::-1]) / 2, 2.0)
c = max(measure.find_contours(d, 0), key=len); h, w = d.shape
p = np.c_[(c[:, 1] - (w - 1) / 2) * k, -(c[:, 0] - (h - 1) / 2) * k]
s = np.r_[0, np.cumsum(np.hypot(*np.diff(p, axis=0).T))]; t = np.linspace(0, s[-1], 181)[:-1]; p = np.c_[np.interp(t, s, p[:, 0]), np.interp(t, s, p[:, 1])]
f = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'outlines.json'); j = json.load(open(f)) if os.path.exists(f) else {}
j[name] = [[round(float(a), 2), round(float(b), 2)] for a, b in p]; open(f, 'w').write('{\n' + ',\n'.join(f' "{q}": {json.dumps(v)}' for q, v in j.items()) + '\n}\n')
print(name, 'photo px', x0 - 20, x1 - 20, y0 - 20, y1 - 20, '->', '%.1f x %.1f mm' % (np.ptp(p[:, 0]), np.ptp(p[:, 1])), 'px per mm %.3f' % (1 / k))
