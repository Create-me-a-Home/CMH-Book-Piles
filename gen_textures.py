"""Paints the placed-book textures, the chiseled bookshelf overlays and book_colors.json (32x16, UV layout of supplementaries:block/books/book_enchanted)
from the item textures in kubejs/assets/cmh/textures/item/enchanted_book: cover and accent colours are
sampled from each item book; nothing is copied from Supplementaries' own texture. Needs Pillow.
Usage: python gen_textures.py <pack>/kubejs/assets/cmh/textures/item/enchanted_book
"""
import colorsys, json, random, sys
from collections import Counter
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parent / 'src/main/resources/assets/cmh_book_piles'
PAGE, PAGE_LINE = (232, 224, 201), (196, 184, 156)

def hsv(c): return colorsys.rgb_to_hsv(*(v / 255 for v in c[:3]))
def rgb(h, s, v): return tuple(round(x * 255) for x in colorsys.hsv_to_rgb(h, max(0, min(1, s)), max(0, min(1, v)))) + (255,)
def shade(c, f):
    h, s, v = hsv(c); return rgb(h, s, v * f)

def palette(item):
    px = [p for p in Image.open(item).convert('RGBA').get_flattened_data() if p[3] > 200]
    cover = [p for p in px if 0.18 < hsv(p)[2] < 0.8 and not (hsv(p)[1] < 0.12 and hsv(p)[2] > 0.6)]
    q = Counter((p[0] // 24, p[1] // 24, p[2] // 24) for p in cover)
    key = q.most_common(1)[0][0]
    base = tuple(sum(p[i] for p in cover if (p[0] // 24, p[1] // 24, p[2] // 24) == key) // q[key] for i in range(3)) + (255,)
    bh = hsv(base)[0]
    # Accent: the most frequent saturated colour clearly away from the cover hue (the book's motif).
    acc = [p for p in px if hsv(p)[1] > 0.35 and hsv(p)[2] > 0.35 and min(abs(hsv(p)[0] - bh), 1 - abs(hsv(p)[0] - bh)) > 0.06]
    if acc:
        qa = Counter((p[0] // 32, p[1] // 32, p[2] // 32) for p in acc).most_common(1)[0][0]
        sel = [p for p in acc if (p[0] // 32, p[1] // 32, p[2] // 32) == qa]
        accent = tuple(sum(p[i] for p in sel) // len(sel) for i in range(3)) + (255,)
    else:
        h, s, v = hsv(base); accent = rgb(h, s * 0.8, min(1, v * 1.6 + 0.15))
    return base, accent

def rect(im, x0, y0, x1, y1, color_fn):
    for y in range(y0, y1):
        for x in range(x0, x1):
            im.putpixel((x, y), color_fn(x, y))

def paint(base, accent, seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    dark, light = shade(base, 0.7), shade(base, 1.15)
    cover = lambda x, y: rnd.choice([base, base, base, dark, light])
    # Covers and spine: east cover x0-8, spine x8-12, west cover x12-20, rows 6-16; band and emblem in the accent colour.
    rect(im, 0, 6, 20, 16, cover)
    rect(im, 8, 6, 12, 16, lambda x, y: shade(base, 0.8))
    rect(im, 0, 6, 20, 7, lambda x, y: dark); rect(im, 0, 15, 20, 16, lambda x, y: dark)
    rect(im, 0, 10, 20, 12, lambda x, y: accent if y == 10 else shade(accent, 0.75))
    for cx in (3, 15):
        rect(im, cx, 7, cx + 2, 9, lambda x, y: accent if (x + y) % 2 else shade(accent, 1.2))
        rect(im, cx, 13, cx + 2, 14, lambda x, y: shade(accent, 0.85))
    # Cover thickness at the front (element faces at x20-21, x24-26) and the odd 1px north strip.
    rect(im, 20, 6, 21, 16, lambda x, y: dark); rect(im, 24, 6, 26, 16, lambda x, y: dark)
    rect(im, 0, 0, 1, 10, lambda x, y: dark)
    # Fore-edge pages x21-25 between the cover edges.
    rect(im, 21, 6, 24, 16, lambda x, y: PAGE_LINE if (y + x) % 3 == 0 else PAGE)
    rect(im, 21, 6, 22, 16, lambda x, y: dark)
    # Top and bottom: pages with a cover rim on both long sides and on the spine end.
    for x0, spine_x in ((0, 7), (12, 12)):
        rect(im, x0, 2, x0 + 8, 6, lambda x, y: PAGE_LINE if x % 2 else PAGE)
        rect(im, x0, 2, x0 + 8, 3, lambda x, y: base); rect(im, x0, 5, x0 + 8, 6, lambda x, y: base)
        rect(im, spine_x, 2, spine_x + 1, 6, lambda x, y: dark)
    # Clasp (south 28-30 x 3-5, up 25-27 x 2, down 27-29 x 2).
    gold = shade(accent, 1.1)
    rect(im, 28, 3, 30, 5, lambda x, y: gold); rect(im, 25, 2, 29, 3, lambda x, y: shade(accent, 0.9))
    return im

def shelf_textures():
    # Chiseled bookshelf overlay, grayscale (tinted at render time): book bodies, then the band on top.
    slots = [(1, 2, 5, 7), (6, 1, 10, 7), (11, 1, 15, 7), (1, 9, 5, 15), (6, 10, 10, 15), (11, 9, 15, 15)]
    body = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); band = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    shades, band_rows = (235, 212, 186, 160), ((205, 255, 228, 172), (165, 212, 188, 140))
    for u0, v0, u1, v1 in slots:
        top = 4 if v0 < 8 else 11
        for x in range(u0, u1):
            for y in range(v0, v1):
                g = shades[x - u0] - (18 if y == v1 - 1 else 0)
                body.putpixel((x, y), (g, g, g, 255))
            for i, row in enumerate(band_rows):
                g = row[x - u0]; band.putpixel((x, top + i), (g, g, g, 255))
    tex = OUT / 'textures/block'; tex.mkdir(parents=True, exist_ok=True)
    body.save(tex / 'shelf_book.png'); band.save(tex / 'shelf_band.png')

def hexcolor(c, gain):
    return '#%02x%02x%02x' % tuple(min(255, round(v * gain)) for v in c[:3])

shelf_textures()
colors = {}
src = Path(sys.argv[1])
for item in sorted(src.rglob('*.png')):
    name = item.relative_to(src).with_suffix('').as_posix()
    base, accent = palette(item)
    colors[name] = [hexcolor(base, 1.25), hexcolor(accent, 1.1)]
    tex = OUT / f'textures/block/book_pile/{name}.png'; tex.parent.mkdir(parents=True, exist_ok=True)
    paint(base, accent, name).save(tex)
    model = OUT / f'models/block/book_pile/{name}.json'; model.parent.mkdir(parents=True, exist_ok=True)
    t = f'cmh_book_piles:block/book_pile/{name}'
    model.write_text(json.dumps({'parent': 'supplementaries:block/books/book_enchanted', 'textures': {'0': t, 'particle': t}}, indent=2) + '\n')
(OUT / 'book_colors.json').write_text(json.dumps(colors, indent=1) + '\n')
print(len(colors), 'books')
