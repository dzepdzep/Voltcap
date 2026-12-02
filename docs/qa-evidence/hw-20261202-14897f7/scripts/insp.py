"""insp.py RUN OUTDIR LAYOUT... - inspection sheets (2 layouts per sheet, x1.0 / x1.3 / crowded) for Claude's own look."""
import glob, sys
from PIL import Image, ImageDraw, ImageFont
run, od, lays = sys.argv[1], sys.argv[2], sys.argv[3:]
F = ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 18); CW = 640
def frame(l, sc):
    p = sorted(glob.glob(f'qa-out/{run}/{run}_*_{l}_on_{sc}.png'))
    return Image.open(p[0]).convert('RGB') if p else None
for i in range(0, len(lays), 2):
    rows = []
    for l in lays[i:i + 2]:
        ims = [frame(l, s) for s in ('x10', 'x13', 'x13c')]
        ims = [m.resize((CW, round(m.height * CW / m.width))) if m else Image.new('RGB', (CW, 100)) for m in ims]
        rows.append((l, ims))
    H = sum(max(m.height for m in r[1]) + 24 for r in rows)
    s = Image.new('RGB', (3 * CW + 16, H), (20, 20, 20)); d = ImageDraw.Draw(s); y = 0
    for l, ims in rows:
        for j, m in enumerate(ims):
            d.text((j * (CW + 8) + 4, y + 1), f'{l} {("x1.0", "x1.3", "x1.3 crowded")[j]}', fill=(255, 220, 120), font=F); s.paste(m, (j * (CW + 8), y + 24))
        y += max(m.height for m in ims) + 24
    s.save(f'{od}/{"_".join(lays[i:i + 2])}.jpg', quality=85)
