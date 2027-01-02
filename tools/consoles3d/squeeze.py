"""squeeze.py <bake folder> <assets folder> [set ...]: the last step after every set is baked. From the exact pictures pack.py left (<set>_a/_x/_y/_g.png) it writes the app's pictures again,
tighter, and puts the shine of glass and piano lacquer into <set>_f.webp, which is kept without any loss: a compressed picture has squares in it, and a mirror shows every one of them.
_f.webp: blue (and red) = exactly flat here, green = the shine (0: take it from _g.webp)."""
import os, sys, glob, json
import numpy as np
from PIL import Image
src, out = sys.argv[1:3]; Q = dict(a=82, x=58, y=58, g=72)
SETS = json.load(open(os.path.join(out, 'sets.json')))
def grey(p): return np.asarray(Image.open(p).convert('L')).astype(int)
keys = sys.argv[3:] or sorted(os.path.basename(p)[:-4] for p in glob.glob(os.path.join(out, '*.vcm'))); was = now = 0
for k in keys:
    if not os.path.exists(os.path.join(src, k + '_x.png')): print('no exact pictures:', k); continue
    looks = [l for l in SETS.get(k, {}).get('looks', []) if os.path.exists(os.path.join(src, f'{k}_{l}_a.png'))]
    names = [f'{k}_{s}' for s in 'axyg'] + [f'{k}_{l}_{s}' for l in looks for s in 'ag']; was += sum(os.path.getsize(os.path.join(out, n + '.webp')) for n in names)
    for n in names: Image.open(os.path.join(src, n + '.png')).convert('RGB').save(os.path.join(out, n + '.webp'), quality=Q[n[-1]], method=6)
    now += sum(os.path.getsize(os.path.join(out, n + '.webp')) for n in names)
    f = np.asarray(Image.open(os.path.join(out, k + '_f.webp')).convert('RGB')).copy(); g = grey(os.path.join(src, k + '_g.png')); same = g > 158
    for l in looks: same &= np.abs(grey(os.path.join(src, f'{k}_{l}_g.png')) - g) < 6
    shine = np.where(same, np.minimum((g + 1) // 3 * 3, 246), 0).astype(np.uint8); z = f.shape[0] // g.shape[0]; f[..., 1] = np.repeat(np.repeat(shine, z, 0), z, 1); f[..., 0] = f[..., 2]
    Image.fromarray(f).save(os.path.join(out, k + '_f.webp'), lossless=True, quality=90, method=6); print(k, len(looks), 'colours, glass sheet', os.path.getsize(os.path.join(out, k + '_f.webp')) // 1024, 'KB', flush=True)
print(f'{was / 1e6:.1f} MB before, {now / 1e6:.1f} MB now')
