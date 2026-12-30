#!/usr/bin/env python3
"""Update 903: twelve invented games (cover, wide picture, logo) drawn here from shapes, for the pictures of the first start's looks.
No real game, maker or character: nothing in the app shows somebody else's artwork.   usage: covers.py <out dir>"""
import math, random, sys, os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

S = 2  # drawn twice as big, then scaled down
FONT = "/usr/share/fonts/opentype/inter/Inter-ExtraBold.otf"
SERIF = "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"

def hexc(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def sky(w, h, *cs):
    im = Image.new("RGB", (1, h)); cs = [hexc(c) for c in cs]
    for y in range(h):
        p = y / (h - 1) * (len(cs) - 1); i = min(int(p), len(cs) - 2)
        im.putpixel((0, y), mix(cs[i], cs[i + 1], p - i))
    return im.resize((w, h)).convert("RGBA")
def glow(im, x, y, r, c, a=170):
    l = Image.new("RGBA", im.size, hexc(c) + (0,)); ImageDraw.Draw(l).ellipse((x - r, y - r, x + r, y + r), fill=hexc(c) + (a,))
    im.alpha_composite(l.filter(ImageFilter.GaussianBlur(r * 0.45)))
def ridge(im, rnd, base, amp, c, step=9, rough=0.55):
    w, h = im.size; n = 1 << step; ys = [0.0] * (n + 1); ys[0], ys[n] = rnd.uniform(-.5, .5), rnd.uniform(-.5, .5); d, k = n, 1.0
    while d > 1:
        for i in range(d // 2, n, d): ys[i] = (ys[i - d // 2] + ys[i + d // 2]) / 2 + rnd.uniform(-k, k)
        d //= 2; k *= rough
    ImageDraw.Draw(im).polygon([(0, h)] + [(i * w / n, base * h - ys[i] * amp * h) for i in range(n + 1)] + [(w, h)], fill=hexc(c))
def stars(im, rnd, n, top=.6, c=(255, 255, 255)):
    d = ImageDraw.Draw(im)
    for _ in range(n):
        x, y, r = rnd.random() * im.width, rnd.random() * im.height * top, rnd.choice((1, 1, 2, 3)) * im.width / 900
        d.ellipse((x - r, y - r, x + r, y + r), fill=c + (rnd.randint(120, 255),))
def water(im, rnd, y0, c1, c2, shine, x):
    w, h = im.size; top = int(y0 * h); im.paste(sky(w, h - top, c1, c2), (0, top)); d = ImageDraw.Draw(im)
    for i in range(46):
        y = top + (h - top) * (i / 46) ** 1.3; l = w * (.04 + .16 * i / 46) * rnd.uniform(.3, 1); cx = x * w + rnd.uniform(-.09, .09) * w
        d.line((cx - l, y, cx + l, y), fill=hexc(shine) + (150,), width=max(2, int(w / 260)))
def pine(d, x, y, s, c):
    for i in range(4): d.polygon([(x, y - s * (1 - i * .17)), (x - s * (.12 + i * .07), y - s * (.62 - i * .2)), (x + s * (.12 + i * .07), y - s * (.62 - i * .2))], fill=c)
    d.rectangle((x - s * .03, y - s * .05, x + s * .03, y), fill=c)

def harbor(im, r):
    w, h = im.size; im.paste(sky(w, h, "#0b1238", "#27417a", "#7f8fc4")); stars(im, r, 90); u = min(w, h)
    glow(im, .68 * w, .26 * h, u * .24, "#cfe0ff", 120); d = ImageDraw.Draw(im); d.ellipse((.68 * w - u * .11, .26 * h - u * .11, .68 * w + u * .11, .26 * h + u * .11), fill="#f4f1dc")
    ridge(im, r, .56, .05, "#1b2a57"); water(im, r, .58, "#30508c", "#0a1534", "#e9ecff", .68); d = ImageDraw.Draw(im); x, y = .36 * w, .74 * h
    d.polygon([(x - u * .22, y), (x + u * .24, y), (x + u * .16, y + u * .09), (x - u * .15, y + u * .09)], fill="#0a1026"); d.rectangle((x - u * .008, y - u * .42, x + u * .008, y), fill="#0a1026")
    d.polygon([(x + u * .02, y - u * .4), (x + u * .02, y - u * .04), (x + u * .22, y - u * .04)], fill="#e8dcc0"); d.polygon([(x - u * .02, y - u * .33), (x - u * .02, y - u * .04), (x - u * .16, y - u * .04)], fill="#c9b893")
def circuit(im, r):
    w, h = im.size; im.paste(sky(w, h, "#3a1a5e", "#d2416b", "#ffb25a", "#ffe2a0")); u = min(w, h); glow(im, .5 * w, .5 * h, u * .3, "#fff0b0", 150)
    d = ImageDraw.Draw(im); d.ellipse((.5 * w - u * .2, .5 * h - u * .2, .5 * w + u * .2, .5 * h + u * .2), fill="#fff1b8"); ridge(im, r, .58, .07, "#7a2a5c"); d = ImageDraw.Draw(im)
    d.rectangle((0, .6 * h, w, h), fill="#3b1a3f"); d.polygon([(.47 * w, .6 * h), (.53 * w, .6 * h), (1.1 * w, h), (-.1 * w, h)], fill="#22182b")
    for i in range(7): a, b = (i / 7) ** 2, ((i + .5) / 7) ** 2; d.polygon([(.5 * w - 2 - a * u * .02, h * (.6 + .4 * a)), (.5 * w + 2 + a * u * .02, h * (.6 + .4 * a)), (.5 * w + 2 + b * u * .02, h * (.6 + .4 * b)), (.5 * w - 2 - b * u * .02, h * (.6 + .4 * b))], fill="#ffd27a")
    x, y, k = .5 * w, .84 * h, u * .2; d.rounded_rectangle((x - k, y - k * .28, x + k, y + k * .34), k * .16, fill="#e4312f"); d.polygon([(x - k * .72, y - k * .26), (x - k * .5, y - k * .72), (x + k * .5, y - k * .72), (x + k * .72, y - k * .26)], fill="#c4232b")
    d.polygon([(x - k * .56, y - k * .28), (x - k * .42, y - k * .63), (x + k * .42, y - k * .63), (x + k * .56, y - k * .28)], fill="#2b2c44"); d.rectangle((x - k * 1.02, y - k * .92, x + k * 1.02, y - k * .8), fill="#8e1722")
    for s in (-1, 1): d.rounded_rectangle((x + s * k * .74 - k * .2, y + k * .2, x + s * k * .74 + k * .2, y + k * .56), k * .06, fill="#120d18"); d.rectangle((x + s * k * .7 - k * .18, y - k * .1, x + s * k * .7 + k * .18, y + k * .06), fill="#ffd76a")
def courier(im, r):
    w, h = im.size; im.paste(sky(w, h, "#080a1e", "#1d1450", "#5a2b8c")); stars(im, r, 190, 1); u = min(w, h); glow(im, .8 * w, .82 * h, u * .5, "#ff7ac0", 90)
    d = ImageDraw.Draw(im); x, y, k = .82 * w, .84 * h, u * .34; d.ellipse((x - k, y - k, x + k, y + k), fill="#e0638f"); d.ellipse((x - k * .86, y - k * .94, x + k * .98, y + k * .9), fill="#f08fa6"); d.arc((x - k * 1.6, y - k * .5, x + k * 1.6, y + k * .5), 160, 385, fill="#ffe3b3", width=int(k * .09))
    l = Image.new("RGBA", (int(u * .8), int(u * .8)), (0, 0, 0, 0)); e = ImageDraw.Draw(l); c = u * .4; k = u * .1
    for s in (-1, 1): e.polygon([(c + s * k * .7, c + k * .3), (c + s * k * 1.5, c + k * 1.9), (c + s * k * .6, c + k * 1.5)], fill="#ff5d5d")
    e.ellipse((c - k * .85, c - k * 2.6, c + k * .85, c + k * 2.4), fill="#f3f4fb"); e.rectangle((c - k * .9, c + k * 1.6, c + k * .9, c + k * 2.6), fill=(0, 0, 0, 0)); e.polygon([(c - k * .5, c + k * 1.7), (c, c + k * 3.4), (c + k * .5, c + k * 1.7)], fill="#ffb347"); e.polygon([(c - k * .25, c + k * 1.7), (c, c + k * 2.6), (c + k * .25, c + k * 1.7)], fill="#fff3c2"); e.rectangle((c - k * .55, c + k * 1.5, c + k * .55, c + k * 1.75), fill="#8a8fae")
    e.ellipse((c - k * .42, c - k * .95, c + k * .42, c - k * .11), fill="#2f7de0", outline="#c8cce2", width=int(k * .12)); im.alpha_composite(l.rotate(-32, resample=Image.BICUBIC), (int(.4 * w - u * .4), int(.4 * h - u * .4)))
def embers(im, r):
    w, h = im.size; im.paste(sky(w, h, "#1a0e14", "#5c1a1c", "#d8572a", "#ffb35c")); u = min(w, h); glow(im, .5 * w, .56 * h, u * .34, "#ffcf6b", 130); ridge(im, r, .66, .1, "#5a1d1b"); d = ImageDraw.Draw(im); x, y, k, c = .5 * w, .76 * h, u * .1, "#1c0d10"
    for dx, ww, hh in ((-2.2, .8, 2.6), (2.2, .8, 2.6), (-1.1, .9, 3.7), (1.1, .9, 3.7), (0, 1.1, 4.8)):
        a, b, t = x + (dx - ww / 2) * k, x + (dx + ww / 2) * k, y - hh * k; d.rectangle((a, t, b, y + k * 2), fill=c); d.polygon([(a - k * .16, t), ((a + b) / 2, t - k * 1.3), (b + k * .16, t)], fill="#3a1216")
        d.rectangle(((a + b) / 2 - k * .1, t + k * .6, (a + b) / 2 + k * .1, t + k * 1), fill="#ffd070")
    d.rectangle((x - k * 2.6, y - k * 1.3, x + k * 2.6, y + k * 2), fill=c); d.pieslice((x - k * .55, y - k * .7, x + k * .55, y + k * .6), 180, 360, fill="#ffb24d"); d.rectangle((x - k * .55, y - k * .06, x + k * .55, y + k * 1), fill="#ffb24d"); ridge(im, r, .86, .06, "#120709")
    d = ImageDraw.Draw(im)
    for _ in range(60): a, b, q = r.random() * w, r.random() * h * .9, u * r.uniform(.002, .006); d.ellipse((a - q, b - q, a + q, b + q), fill=hexc("#ffcb6e") + (r.randint(120, 240),))
def deep(im, r):
    w, h = im.size; im.paste(sky(w, h, "#7fe3e0", "#1f9fc0", "#0c4a86", "#06204a")); u = min(w, h); l = Image.new("RGBA", im.size, (255, 255, 255, 0)); e = ImageDraw.Draw(l)
    for i in range(6): a = (.05 + i * .17) * w; e.polygon([(a, 0), (a + .07 * w, 0), (a - .12 * w, h * .85), (a - .3 * w, h * .85)], fill=(255, 255, 255, 26))
    im.alpha_composite(l.filter(ImageFilter.GaussianBlur(u * .02))); ridge(im, r, .84, .09, "#0a3a66"); ridge(im, r, .93, .06, "#041733"); d = ImageDraw.Draw(im); x, y, k = .5 * w, .47 * h, u * .24
    d.polygon([(x + k * .8, y), (x + k * 1.5, y - k * .55), (x + k * 1.42, y), (x + k * 1.5, y + k * .4)], fill="#e8a53a"); d.ellipse((x - k, y - k * .56, x + k, y + k * .56), fill="#ffc24a"); d.rounded_rectangle((x - k * .3, y - k * .95, x + k * .28, y - k * .35), k * .1, fill="#ffc24a"); d.rectangle((x - k * .06, y - k * 1.25, x + k * .02, y - k * .9), fill="#e8a53a")
    for i in range(3): a = x - k * .62 + i * k * .46; d.ellipse((a - k * .17, y - k * .2, a + k * .17, y + k * .14), fill="#0f3e6d", outline="#fff0c4", width=int(k * .05))
    for _ in range(40): a, b, q = r.random() * w, r.random() * h, u * r.uniform(.004, .014); d.ellipse((a - q, b - q, a + q, b + q), outline=(230, 255, 255, 150), width=max(1, int(u / 300)))
def alley(im, r):
    w, h = im.size; im.paste(sky(w, h, "#120a2c", "#3c1468", "#d6308e")); u = min(w, h); glow(im, .5 * w, .7 * h, u * .4, "#ff5db0", 110)
    for layer, c, lit in ((.42, "#2c1258", "#9b6bff"), (.55, "#190a3a", "#38e8ff"), (.68, "#0c0620", "#ffcf5a")):
        d = ImageDraw.Draw(im); x = -.02 * w
        while x < w:
            b = r.uniform(.09, .17) * u; t = (layer + r.uniform(-.14, .1)) * h; d.rectangle((x, t, x + b, h), fill=c)
            for yy in range(int(t + u * .03), int(h), int(u * .045)):
                for xx in range(int(x + u * .018), int(x + b - u * .02), int(u * .034)):
                    if r.random() < .4: d.rectangle((xx, yy, xx + u * .014, yy + u * .02), fill=hexc(lit) + (220,))
            x += b + r.uniform(0, .02) * u
def pines(im, r):
    w, h = im.size; im.paste(sky(w, h, "#8fd0ef", "#d8f0e8", "#fff3cf")); u = min(w, h); glow(im, .24 * w, .24 * h, u * .2, "#fffbe0", 200); ridge(im, r, .5, .12, "#9cc3d3"); ridge(im, r, .6, .1, "#5f9c94"); ridge(im, r, .72, .06, "#3c7d5c"); d = ImageDraw.Draw(im)
    for i in range(26): pine(d, r.random() * w, h * r.uniform(.7, .82), u * r.uniform(.13, .24), "#2a6149")
    ridge(im, r, .84, .03, "#5fae5b"); d = ImageDraw.Draw(im); x, y, k = .55 * w, .86 * h, u * .13; d.rectangle((x - k, y - k * .8, x + k, y), fill="#8a4b2f"); d.polygon([(x - k * 1.25, y - k * .75), (x, y - k * 1.75), (x + k * 1.25, y - k * .75)], fill="#c2452f"); d.rectangle((x - k * .2, y - k * .55, x + k * .2, y), fill="#4a2618"); d.rectangle((x + k * .42, y - k * .56, x + k * .76, y - k * .24), fill="#ffe08a")
    for s, p in ((-1, .1), (1, .93)): pine(d, p * w, .97 * h, u * .5, "#17402f")
def dunes(im, r):
    w, h = im.size; im.paste(sky(w, h, "#2a6f97", "#8cc7c8", "#ffe0a3", "#ffb56b")); u = min(w, h); d = ImageDraw.Draw(im); d.ellipse((.7 * w - u * .1, .3 * h - u * .1, .7 * w + u * .1, .3 * h + u * .1), fill="#fff6d2")
    for x, k in ((.3, .3), (.56, .2)): x *= w; k *= u; y = .64 * h; d.polygon([(x - k, y), (x, y - k * 1.1), (x + k, y)], fill="#d98a4a"); d.polygon([(x, y - k * 1.1), (x + k, y), (x + k * .2, y)], fill="#a85f34")
    for i, c in enumerate(("#eba95a", "#d98a43", "#b96a35", "#8a4728")):
        b = .62 + i * .1; d.polygon([(0, h)] + [(x * w / 60, h * (b + .035 * math.sin(x / 60 * 5 + i * 2.1))) for x in range(61)] + [(w, h)], fill=c)
def garden(im, r):
    w, h = im.size; im.paste(sky(w, h, "#4a8fe7", "#a9dcff", "#ffe9f2")); u = min(w, h); l = Image.new("RGBA", im.size, (255, 255, 255, 0)); e = ImageDraw.Draw(l)
    for _ in range(9):
        x, y, k = r.random() * w, r.uniform(.1, 1) * h, u * r.uniform(.05, .11)
        for j in range(5): q = k * r.uniform(.6, 1); a = x + (j - 2) * k * .8; e.ellipse((a - q, y - q * .8, a + q, y + q * .8), fill=(255, 255, 255, 215))
    im.alpha_composite(l.filter(ImageFilter.GaussianBlur(u * .006))); d = ImageDraw.Draw(im)
    for x, y, k in ((.5, .52, .27), (.16, .3, .12), (.85, .36, .13)):
        x *= w; y *= h; k *= u; d.polygon([(x - k, y), (x + k, y), (x + k * .45, y + k * .7), (x + k * .08, y + k * 1.25), (x - k * .3, y + k * .8)], fill="#8a5a44"); d.polygon([(x, y), (x + k, y), (x + k * .45, y + k * .7), (x + k * .08, y + k * 1.25)], fill="#6e4335"); d.ellipse((x - k * 1.04, y - k * .2, x + k * 1.04, y + k * .2), fill="#6cc663")
        d.rectangle((x - k * .06, y - k * .62, x + k * .06, y - k * .05), fill="#6e4335")
        for a, b, q in ((0, -.9, .42), (-.3, -.68, .3), (.32, -.7, .32)): d.ellipse((x + (a - q) * k, y + (b - q) * k, x + (a + q) * k, y + (b + q) * k), fill="#ff9ec4" if k > u * .2 else "#ffd36e")
def robot(im, r):
    w, h = im.size; im.paste(sky(w, h, "#ffd166", "#ff9f5a")); u = min(w, h); l = Image.new("RGBA", im.size, (255, 255, 255, 0)); e = ImageDraw.Draw(l); x, y = .5 * w, .55 * h
    for i in range(0, 24, 2): a, b = i * math.pi / 12, (i + 1) * math.pi / 12; e.polygon([(x, y), (x + 3 * u * math.cos(a), y + 3 * u * math.sin(a)), (x + 3 * u * math.cos(b), y + 3 * u * math.sin(b))], fill=(255, 255, 255, 60))
    im.alpha_composite(l); d = ImageDraw.Draw(im); k = u * .22; c, m = "#2f9e9a", "#1f716f"
    for s in (-1, 1): d.rounded_rectangle((x + s * k * .5 - k * .22, y + k * 1.1, x + s * k * .5 + k * .22, y + k * 1.9), k * .1, fill=m); d.rounded_rectangle((x + s * k * 1.25 - k * .2, y + k * .1, x + s * k * 1.25 + k * .2, y + k * 1.15), k * .18, fill=m); d.ellipse((x + s * k * 1.25 - k * .27, y + k * 1, x + s * k * 1.25 + k * .27, y + k * 1.54), fill="#f4efe0")
    d.rounded_rectangle((x - k, y, x + k, y + k * 1.3), k * .22, fill=c); d.rounded_rectangle((x - k * .55, y + k * .3, x + k * .55, y + k * .95), k * .1, fill="#f4efe0"); d.ellipse((x - k * .2, y + k * .42, x + k * .2, y + k * .82), fill="#ef4b4b")
    d.rounded_rectangle((x - k * .9, y - k * 1.3, x + k * .9, y - k * .1), k * .3, fill=c); d.rounded_rectangle((x - k * .68, y - k * 1.05, x + k * .68, y - k * .45), k * .2, fill="#123c44"); d.line((x, y - k * 1.3, x, y - k * 1.7), fill=m, width=int(k * .1)); d.ellipse((x - k * .14, y - k * 1.92, x + k * .14, y - k * 1.64), fill="#ef4b4b")
    for s in (-1, 1): d.ellipse((x + s * k * .32 - k * .15, y - k * .9, x + s * k * .32 + k * .15, y - k * .6), fill="#ffe27a")
def frost(im, r):
    w, h = im.size; im.paste(sky(w, h, "#0d2547", "#2f6ea3", "#a8dcec")); stars(im, r, 70, .4); u = min(w, h); l = Image.new("RGBA", im.size, (90, 255, 190, 0)); e = ImageDraw.Draw(l)
    for j in range(3): e.line([(i * w / 40, h * (.16 + j * .06 + .04 * math.sin(i / 5 + j))) for i in range(41)], fill=((90, 255, 190), (120, 200, 255), (190, 140, 255))[j] + (150,), width=int(u * .06))
    im.alpha_composite(l.filter(ImageFilter.GaussianBlur(u * .035))); d = ImageDraw.Draw(im)
    for x, t, k, c, s in ((.2, .42, .34, "#5f93b8", "#cfe6f0"), (.86, .4, .36, "#5486ae", "#cfe6f0"), (.52, .24, .46, "#3c6d98", "#f5fbff")):
        x *= w; t *= h; k *= u; q = h - t; d.polygon([(x, t), (x - k * 1.95, t + k * 3), (x + k * 1.95, t + k * 3)], fill=c); d.polygon([(x, t), (x - k * .36, t + k * .56), (x - k * .16, t + k * .46), (x, t + k * .66), (x + k * .15, t + k * .44), (x + k * .36, t + k * .56)], fill=s); d.polygon([(x, t), (x + k * 1.95, t + k * 3), (x + k * .2, t + k * 3), (x + k * .02, t + k * .7)], fill=mix(hexc(c), (10, 30, 60), .28))
    ridge(im, r, .84, .06, "#dcedf5"); d = ImageDraw.Draw(im)
    for i in range(12): pine(d, r.random() * w, h * r.uniform(.86, .97), u * r.uniform(.1, .2), "#1d3f57")
def lanterns(im, r):
    w, h = im.size; im.paste(sky(w, h, "#0c1330", "#2b2458", "#7a3a62")); stars(im, r, 70, .7); u = min(w, h); ridge(im, r, .8, .08, "#1b1436"); water(im, r, .84, "#4a2a55", "#120c26", "#ffb866", .5)
    for x, y, k in sorted([(r.uniform(.06, .94), r.uniform(.08, .74), r.uniform(.03, .06)) for _ in range(11)] + [(.34, .5, .1), (.68, .34, .12)], key=lambda t: t[2]):
        x *= w; y *= h; k *= u; glow(im, x, y, k * 1.9, "#ffa03c", 110); d = ImageDraw.Draw(im); d.polygon([(x - k * .8, y - k * .9), (x + k * .8, y - k * .9), (x + k, y + k * .3), (x + k * .62, y + k), (x - k * .62, y + k), (x - k, y + k * .3)], fill="#ff9d45"); d.ellipse((x - k * .5, y, x + k * .5, y + k * .9), fill="#fff0b0"); d.rectangle((x - k * .62, y + k * .94, x + k * .62, y + k * 1.06), fill="#9a4a24")

GAMES = [("Moonlit Harbor", harbor, "#fdf6dc", 0), ("Sunset Circuit", circuit, "#fff3c4", 1), ("Star Courier", courier, "#ffffff", 1), ("Castle of Embers", embers, "#ffd98a", 0), ("Deep Blue Drift", deep, "#ffffff", 1),
         ("Neon Alley", alley, "#7df3ff", 1), ("Pine Valley", pines, "#1e4a37", 0), ("Desert Road", dunes, "#6b2f1c", 0), ("Cloud Garden", garden, "#ffffff", 1), ("Robot Parade", robot, "#1b5a58", 1), ("Frost Peak", frost, "#ffffff", 1), ("Lantern Night", lanterns, "#ffd58a", 0)]

def title(im, name, c, serif, box, shadow=True):
    x0, y0, x1, y1 = box; words = name.upper().split(); lines = words if len(words) < 3 else [" ".join(words[:-1]), words[-1]]; size = int((y1 - y0) / len(lines) / 1.02); f = None
    while size > 8:
        f = ImageFont.truetype(SERIF if serif else FONT, size)
        if max(f.getlength(l) for l in lines) <= x1 - x0: break
        size -= 2
    y = y0; dark = sum(hexc(c)) > 380
    for l in lines:
        x = (x0 + x1 - f.getlength(l)) / 2
        if shadow:
            s = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(s).text((x, y + size * .05), l, font=f, fill=(0, 0, 0, 200) if dark else (255, 255, 255, 200)); im.alpha_composite(s.filter(ImageFilter.GaussianBlur(size * .07)))
        ImageDraw.Draw(im).text((x, y), l, font=f, fill=hexc(c)); y += size * 1.02

def main(out):
    os.makedirs(out, exist_ok=True)
    for i, (name, draw, c, sans) in enumerate(GAMES):
        key = name.replace(" ", "_")
        for kind, w, h in (("box", 600, 840), ("sna", 1280, 720)):
            im = Image.new("RGBA", (w * S, h * S)); draw(im, random.Random(100 + i))
            if kind == "box":  # the picture 60 lower (its sky mirrored above it) and the name inside the middle square: square tiles show it whole
                m = 60 * S; low = Image.new("RGBA", im.size); low.paste(im.crop((0, 0, w * S, m)).transpose(Image.FLIP_TOP_BOTTOM), (0, 0)); low.paste(im, (0, m)); im = low
                title(im, name, c, not sans, (50 * S, 134 * S, 550 * S, 284 * S))
            im.resize((w, h), Image.LANCZOS).convert("RGB").save(f"{out}/{kind}_{key}.png")
        im = Image.new("RGBA", (256, 256)); draw(im, random.Random(100 + i)); im.convert("RGB").save(f"{out}/badge{i}.png")
        lo = Image.new("RGBA", (900, 340), (0, 0, 0, 0)); title(lo, name, "#ffffff" if sum(hexc(c)) < 380 else c, not sans, (20, 20, 880, 320), True); lo.crop(lo.getbbox()).save(f"{out}/logo_{key}.png")
if __name__ == "__main__": main(sys.argv[1])
