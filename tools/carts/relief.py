"""Update 859: cartridge fronts lit like moulded plastic.

A cartridge is described in millimetres as a height map: raised and sunken shapes, grooves, ridges, screws. This lights it (key light from
the upper left, soft sky, shine, contact shadows) and writes one overlay picture per cartridge, res/drawable-nodpi/cr_<id>.webp: the light
and the shadow only, so the app lays it over any plastic colour. Parts with a colour of their own (gold pads, a yellow tab): cr_<id>_p.webp.
No photograph is used in the pictures: photographs are only looked at and measured (CLAUDE.md, reference-first physical media).

Front view, origin top left, x right, y down, everything in mm. Outline points are (x, y, corner radius), clockwise, as in CartShells.kt.
"""
import cv2
import numpy as np
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"


def _smooth(t):
    t = np.clip(t, 0, 1)
    return t * t * (3 - 2 * t)


class Cart:
    def __init__(self, id, w, h, outline, label, *, label_r=(0.8, 0.8), label_arc=0.0, label_fold=0.0, colour="#8a8b8e",
                 edge=1.2, edge_h=0.9, label_depth=0.35, label_gap=0.35, label_top_open=False, gloss=0.5, grain=0.5, refs="", px=1100):
        """label (x, y, w, h): the sticker itself. label_r (top, bottom) corner radii. label_arc: diameter of an arched top edge (0 straight).
        label_fold: mm of the sticker folded over the top edge. label_top_open: the sticker's bed runs off the cartridge's top.
        edge / edge_h: the outer edge's rounding (how far in, how deep). gloss 0..1: matt .. shiny. grain 0..1: fine texture."""
        self.id, self.w, self.h = id, float(w), float(h)
        self.outline = [tuple(map(float, p)) for p in outline]
        self.label = tuple(map(float, label)); self.label_r = label_r; self.label_arc = label_arc; self.label_fold = label_fold
        self.colour, self.gloss, self.grain, self.refs = colour, gloss, grain, refs
        self.k = px / max(w, h)                      # px per mm
        self.W, self.H = int(round(w * self.k)), int(round(h * self.k))
        self.y, self.x = np.mgrid[0:self.H, 0:self.W].astype(np.float32)
        self.x = (self.x + 0.5) / self.k; self.y = (self.y + 0.5) / self.k   # each pixel's place in mm
        self.z = np.zeros((self.H, self.W), np.float32)
        self.paint = np.zeros((self.H, self.W, 4), np.float32)              # parts with a colour of their own (rgb 0..1, how much)
        self.metal = np.zeros((self.H, self.W), np.float32)
        self.body = self.sd(self.poly(self.outline))
        self.z += -edge_h * (1 - np.sqrt(np.clip(1 - (1 - np.clip(self.body / edge, 0, 1)) ** 2, 0, 1)))
        self._bed = (label_depth, label_gap, label_top_open)

    # ---- shapes: each gives a mask 0..1 (float) at 1:1; feed it to raise_/sink/paint_ ----
    def _fill(self, pts):
        ss = 4
        m = np.zeros((self.H * ss, self.W * ss), np.uint8)
        a = np.round(np.array(pts, np.float64) * self.k * ss * 16).astype(np.int32)
        cv2.fillPoly(m, [a], 255, lineType=cv2.LINE_AA, shift=4)
        return cv2.resize(m, (self.W, self.H), interpolation=cv2.INTER_AREA).astype(np.float32) / 255

    def poly(self, pts):
        """A closed shape; points (x, y) or (x, y, corner radius)."""
        pts = [tuple(p) + ((0.0,) if len(p) == 2 else ()) for p in pts]; out = []; n = len(pts)
        for i, (x, y, r) in enumerate(pts):
            px, py, _ = pts[i - 1]; nx, ny, _ = pts[(i + 1) % n]
            dp = max(np.hypot(px - x, py - y), 1e-3); dn = max(np.hypot(nx - x, ny - y), 1e-3); r = min(r, dp / 2, dn / 2)
            ax, ay = x + (px - x) / dp * r, y + (py - y) / dp * r; bx, by = x + (nx - x) / dn * r, y + (ny - y) / dn * r
            for t in (np.linspace(0, 1, 13) if r > 0 else [0.0]):
                out.append(((1 - t) ** 2 * ax + 2 * t * (1 - t) * x + t * t * bx, (1 - t) ** 2 * ay + 2 * t * (1 - t) * y + t * t * by))
        return self._fill(out)

    def rect(self, x, y, w, h, r=0.0):
        """r: one corner radius, or (top-left, top-right, bottom-right, bottom-left)."""
        a, b, c, d = r if isinstance(r, tuple) else (r,) * 4
        return self.poly([(x, y, a), (x + w, y, b), (x + w, y + h, c), (x, y + h, d)])

    def circle(self, x, y, r): return self.ellipse(x, y, r, r)

    def ellipse(self, x, y, rx, ry):
        t = np.linspace(0, 2 * np.pi, 97)[:-1]; return self._fill(np.stack([x + rx * np.cos(t), y + ry * np.sin(t)], 1))

    def line(self, x0, y0, x1, y1, w):
        """A straight strip of width w, square ends."""
        d = np.hypot(x1 - x0, y1 - y0); nx, ny = -(y1 - y0) / d * w / 2, (x1 - x0) / d * w / 2
        return self._fill([(x0 + nx, y0 + ny), (x1 + nx, y1 + ny), (x1 - nx, y1 - ny), (x0 - nx, y0 - ny)])

    def curve(self, pts, w):
        """A strip of width w along a list of points."""
        ss = 4; m = np.zeros((self.H * ss, self.W * ss), np.uint8)
        a = np.round(np.array(pts, np.float64) * self.k * ss * 16).astype(np.int32)
        cv2.polylines(m, [a], False, 255, max(1, int(round(w * self.k * ss))), cv2.LINE_AA, 4)
        return cv2.resize(m, (self.W, self.H), interpolation=cv2.INTER_AREA).astype(np.float32) / 255

    def text(self, s, x, y, size, *, font=FONT, spacing=0.0, stretch=1.0, slant=0.0):
        """Moulded letters centred on (x, y); size = letter height in mm. Not for makers' logos (see README)."""
        f = ImageFont.truetype(font, 200); ws = [f.getlength(ch) + spacing * 200 for ch in s]
        im = Image.new("L", (int(sum(ws)) + 200, 320)); d = ImageDraw.Draw(im); cx = 100.0
        for ch, a in zip(s, ws): d.text((cx, 40), ch, font=f, fill=255); cx += a
        im = im.crop(im.getbbox()); cap = f.getbbox("H"); k = size * self.k / (cap[3] - cap[1])
        if slant: im = im.transform((im.width + int(im.height * slant), im.height), Image.AFFINE, (1, slant, -im.height * slant, 0, 1, 0), Image.BICUBIC)
        im = im.resize((max(1, int(im.width * k * stretch)), max(1, int(im.height * k))), Image.LANCZOS)
        out = Image.new("L", (self.W, self.H)); out.paste(im, (int(x * self.k - im.width / 2), int(y * self.k - im.height / 2)))
        return np.asarray(out, np.float32) / 255

    def union(self, *ms): return np.maximum.reduce(ms)
    def cut(self, a, b): return np.clip(a - b, 0, 1)
    def both(self, a, b): return np.minimum(a, b)

    def sd(self, m):
        """How far inside the shape each place is, in mm (0 outside)."""
        # (Three times finer than the picture, or a gently curved edge comes out in little steps.)
        f = 3; b = (cv2.resize(m, None, fx=f, fy=f, interpolation=cv2.INTER_LINEAR) > 0.5).astype(np.uint8)
        # (The picture's border counts as outside, or a cartridge that fills it would have no edge.)
        d = cv2.distanceTransform(cv2.copyMakeBorder(b, 1, 1, 1, 1, cv2.BORDER_CONSTANT, value=0), cv2.DIST_L2, cv2.DIST_MASK_PRECISE)[1:-1, 1:-1]
        return cv2.resize(np.maximum(0, d - 0.5), (self.W, self.H), interpolation=cv2.INTER_AREA) / (self.k * f)

    # ---- working the surface ----
    def raise_(self, m, h, bevel=0.5, round_=False):
        """Lift the shape by h mm (negative: sink it). bevel: the slope's width in mm, inside the shape. round_: a pillow edge."""
        t = np.clip(self.sd(m) / max(bevel, 1e-3), 0, 1)
        self.z += h * (np.sqrt(np.clip(1 - (1 - t) ** 2, 0, 1)) if round_ else _smooth(t))

    def sink(self, m, h, bevel=0.3, round_=False): self.raise_(m, -h, bevel, round_)

    def ridges(self, x, y, w, h, n, *, across=True, depth=0.7, duty=0.5, r=0.3, raised=True):
        """n bars filling a box. across: lying bars stacked down it; else upright bars side by side. duty: a bar's share of its step."""
        ms = []
        for i in range(n):
            if across: s = h / n; ms.append(self.rect(x, y + s * i + s * (1 - duty) / 2, w, s * duty, r))
            else: s = w / n; ms.append(self.rect(x + s * i + s * (1 - duty) / 2, y, s * duty, h, r))
        s = (h if across else w) / n * duty
        self.raise_(self.union(*ms), depth if raised else -depth, bevel=s / 2, round_=True)

    def slope(self, m, dz_right=0.0, dz_down=0.0):
        """Tilt a shape's face: how many mm its height changes per mm to the right / down (a slanted face catches the light evenly)."""
        ys, xs = np.nonzero(m > 0.5)
        if len(xs): self.z += m * ((self.x - self.x[0, xs.min()]) * dz_right + (self.y - self.y[ys.min(), 0]) * dz_down)

    def screw(self, x, y, d=3.4, *, kind="security", hole=None, deep=1.5):
        """kind: security (the round-headed game bit), cross, tri, slot. hole: the well's width."""
        hole = hole or d * 1.45
        self.sink(self.circle(x, y, hole / 2), deep, 0.25); head = self.circle(x, y, d / 2)
        self.raise_(head, deep * 0.55, 0.3, True); self.colour_(head, "#8f9194", metal=1)
        r = d / 2
        if kind == "security":
            self.sink(self.circle(x, y, r * 0.62), 0.7, 0.12); self.raise_(self.circle(x, y, r * 0.42), 0.6, 0.2, True)
        else:
            arms = {"cross": (0, 90, 180, 270), "slot": (20, 200), "tri": (-90, 30, 150)}[kind]
            self.sink(self.union(*[self.line(x, y, x + r * .72 * np.cos(np.radians(a)), y + r * .72 * np.sin(np.radians(a)), r * .3) for a in arms]), 0.6, 0.1)

    def colour_(self, m, hexcol, much=1.0, metal=0.0):
        """Give a shape a colour of its own (it stays that colour on every plastic)."""
        c = [int(hexcol.lstrip("#")[i:i + 2], 16) / 255 for i in (0, 2, 4)]; a = (m * much)[..., None]
        self.paint[..., :3] = self.paint[..., :3] * (1 - a) + np.array(c, np.float32) * a
        self.paint[..., 3] = np.maximum(self.paint[..., 3] * (1 - a[..., 0]), 0) + a[..., 0]; self.metal = self.metal * (1 - m) + metal * m

    def darken(self, m, much=0.8): self.colour_(m, "#050506", much)

    def pads(self, x, y, w, h, n, *, duty=0.72):
        """A row of gold contact pads."""
        s = w / n; m = self.union(*[self.rect(x + s * i + s * (1 - duty) / 2, y, s * duty, h, 0.15) for i in range(n)])
        self.raise_(m, 0.05, 0.1); self.colour_(m, "#c9a24a", metal=0.8)

    # ---- the sticker ----
    def label_mask(self, grow=0.0):
        x, y, w, h = self.label; x -= grow; y -= grow; w += 2 * grow; h += 2 * grow; rt, rb = (r + grow if r > 0 else 0 for r in self.label_r)
        if not self.label_arc: return self.rect(x, y, w, h, (rt, rt, rb, rb))
        # The arched top, its two corners rounded like the others (points far enough apart for their radius).
        R = self.label_arc / 2; xs = [x, *np.linspace(x + 2 * rt + .01, x + w - 2 * rt - .01, 29), x + w]
        ys = [y + R - np.sqrt(max(R * R - (a - x - w / 2) ** 2, 0)) for a in xs]
        return self.poly([(xs[0], ys[0], rt)] + [(a, b, 0.0) for a, b in zip(xs[1:-1], ys[1:-1])] + [(xs[-1], ys[-1], rt), (x + w, y + h, rb), (x, y + h, rb)])

    # ---- light ----
    def light(self):
        depth, gap, open_ = self._bed
        if depth > 0:
            m = self.label_mask(gap)
            if open_:
                x, y, w, h = self.label; m = self.union(m, self.rect(x - gap, -1, w + 2 * gap, y + h / 2))
            self.sink(m, depth, 0.18)
        k = self.k; z = cv2.GaussianBlur(self.z, (0, 0), 0.045 * k + 0.3)
        # A soft pillow edge everywhere, so nothing looks cut out of paper.
        rnd = np.random.default_rng(7); g = rnd.normal(0, 1, z.shape).astype(np.float32)
        g = cv2.GaussianBlur(g, (0, 0), 0.09 * k); g /= g.std() + 1e-6
        zt = z + g * 0.0035 * self.grain
        dy, dx = np.gradient(zt, 1.0 / k); nz = 1 / np.sqrt(dx * dx + dy * dy + 1); nx, ny = -dx * nz, -dy * nz
        L = np.array([-0.42, -0.62, 0.66]); L /= np.linalg.norm(L)
        diff = np.clip(nx * L[0] + ny * L[1] + nz * L[2], 0, 1) / L[2]           # 1.0 on a flat face
        sky = 0.5 + 0.5 * (nz * 0.8 - ny * 0.6); sky /= 0.9
        # Shadow: walk towards the light and see what stands in the way.
        sh = np.zeros_like(z)
        for i in range(1, 15):
            d = 0.16 * i; s = np.float32([[1, 0, -L[0] / np.hypot(L[0], L[1]) * d * k], [0, 1, -L[1] / np.hypot(L[0], L[1]) * d * k]])
            t = cv2.warpAffine(z, s, (self.W, self.H), flags=cv2.INTER_LINEAR, borderMode=cv2.BORDER_REPLICATE)
            sh = np.maximum(sh, np.clip((t - z - d * L[2] / np.hypot(L[0], L[1])) / 0.35, 0, 1) * (1 - i / 22))
        sh = cv2.GaussianBlur(sh, (0, 0), 0.10 * k)
        ao = np.zeros_like(z)
        for s, a in ((0.5, 0.45), (1.4, 0.30), (4.0, 0.12)):
            ao += a * np.clip((cv2.GaussianBlur(z, (0, 0), s * k) - z), 0, 1.2)
        ao = 1 - np.clip(ao, 0, 0.6)
        def shine(p):
            H = np.array([L[0], L[1], L[2] + 1]); H /= np.linalg.norm(H)
            flat = H[2] ** p; return np.clip(np.clip(nx * H[0] + ny * H[1] + nz * H[2], 0, 1) ** p - flat, 0, 1)
        spec = (shine(14) * 0.30 + shine(60) * 0.42 * self.gloss) * (1 - sh)
        fresnel = np.clip(1 - nz, 0, 1) ** 1.5 * np.clip(-ny * 0.7 - nx * 0.5, 0, 1) * 0.35
        # The big soft lamp over the whole piece, as on a photographed cartridge.
        gx, gy = self.x / self.w, self.y / self.h; lamp = np.exp(-(((gx - 0.24) / 0.62) ** 2 + ((gy - 0.10) / 0.60) ** 2))
        mul = (0.62 * diff * (1 - 0.75 * sh) + 0.38 * sky) * ao * (0.90 + 0.13 * lamp - 0.05 * gy)
        add = spec + fresnel + lamp * (0.045 + 0.05 * self.gloss) * (1 - 0.6 * sh)
        return np.clip(mul, 0.02, 2), np.clip(add, 0, 1), sh

    def render(self):
        """The overlay (straight alpha RGBA): black that darkens, white that lights, coloured parts opaque."""
        mul, add, _ = self.light()
        dark = np.clip(1 - mul, 0, 1); white = 1 - (1 - np.clip((mul - 1) * 0.45, 0, 1)) * (1 - add)
        a = 1 - (1 - dark) * (1 - white); rgb = np.repeat((white / np.maximum(a, 1e-4))[..., None], 3, 2)
        pa = self.paint[..., 3:4]
        if pa.max() > 0:
            shine = np.clip(add * (1 + 1.5 * self.metal), 0, 1)[..., None]; lit = np.clip(self.paint[..., :3] * mul[..., None], 0, 1) * (1 - shine) + shine
            A = pa[..., 0] + a * (1 - pa[..., 0]); rgb = (lit * pa + rgb * (a[..., None]) * (1 - pa)) / np.maximum(A, 1e-4)[..., None]; a = A
        body = self.poly(self.outline); out = np.dstack([rgb, a * (body > 0.02)])
        self.body_mask = body
        return Image.fromarray((np.clip(out, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")

    def files(self):
        """What the app gets: the light in one grey picture (shadow on top, shine under it: tiny as a file), and the coloured parts, lit, or None."""
        mul, add, _ = self.light(); pa = self.paint[..., 3]
        g = np.vstack([np.clip(mul / 1.5, 0, 1), np.sqrt(np.clip(add, 0, 1))]); parts = None
        if pa.max() > 0.01:
            shine = np.clip(add * (1 + 1.5 * self.metal), 0, 1)[..., None]; lit = np.clip(self.paint[..., :3] * mul[..., None], 0, 1) * (1 - shine) + shine
            parts = Image.fromarray((np.dstack([lit, pa]) * 255 + 0.5).astype(np.uint8), "RGBA")
        return Image.fromarray((g * 255 + 0.5).astype(np.uint8)).convert("RGB"), parts

    def preview(self, colour=None, sticker=None, bg=(150, 152, 156)):
        """What the app shows: the plastic, this overlay, a sticker. sticker: a PIL picture, None (a sample one) or False (bare)."""
        ov = self.render(); col = tuple(int((colour or self.colour).lstrip("#")[i:i + 2], 16) for i in (0, 2, 4))
        im = Image.new("RGBA", ov.size, col + (255,)); im.alpha_composite(ov)
        if sticker is not False:
            m = Image.fromarray((self.label_mask() * 255).astype(np.uint8)); x, y, w, h = [int(round(v * self.k)) for v in self.label]
            if sticker is None:
                sticker = Image.new("RGB", (max(w, 1), max(h, 1)), (196, 60, 48)); d = ImageDraw.Draw(sticker)
                d.rectangle([0, 0, w, h * 0.17], fill=(236, 232, 222)); d.ellipse([w * .3, h * .3, w * .7, h * .3 + w * .4], fill=(240, 190, 60)); d.rectangle([w * .1, h * .8, w * .9, h * .9], fill=(30, 34, 60))
            lay = Image.new("RGBA", ov.size); lay.paste(sticker.convert("RGB").resize((max(w, 1), max(h, 1)), Image.LANCZOS), (x, y)); lay.putalpha(m)
            g = np.zeros((self.H, self.W, 4), np.uint8); g[..., :3] = 255; g[..., 3] = (np.clip(0.16 - 0.16 * (self.x / self.w + self.y / self.h), 0, 1) * 255 * self.label_mask()).astype(np.uint8)
            im.alpha_composite(lay); im.alpha_composite(Image.fromarray(g, "RGBA"))
        im.putalpha(Image.fromarray((self.body_mask * 255).astype(np.uint8)))
        back = Image.new("RGBA", (im.width + 80, im.height + 80), bg + (255,)); back.alpha_composite(im, (40, 40)); return back.convert("RGB")
