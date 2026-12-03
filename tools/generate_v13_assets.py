#!/usr/bin/env python3
"""Heaven Dimension v1.3 - Celestite cevheri/ekipmani + Goksel Koylu (4 meslek) dokulari ve JSON'lari.

Calistirma (proje kokunden):  python tools/generate_v13_assets.py
Gereksinim: Pillow. Betik tekrar calistirilabilir (ustune yazar; lang/tag dosyalarini birlestirir).

Uretir: celestite_ore/celestite_block/celestite_crystal/celestite_ingot, 5 alet, 4 zirh parcasi (esya + zirh katmani dokulari),
modeller, blockstate, loot, tarifler (+tarif advancement), etiketler, dunya uretimi (ada altlarinda ince damarlar), lang (en_us/tr_tr),
64x64 goksel koylu tip dokusu + 4 meslek dokusu (+ .mcmeta) + 4 kemer rozeti.
"""
import json, math, os, random
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
RES = os.path.join(ROOT, "src", "main", "resources")
A = os.path.join(RES, "assets", "heavendimension")
D = os.path.join(RES, "data", "heavendimension")
MC = os.path.join(RES, "data", "minecraft")
NS = "heavendimension"

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False); f.write("\n")

def rjson(path):
    with open(path, encoding="utf-8") as f: return json.load(f)

def merge_tag(path, values):
    d = rjson(path) if os.path.exists(path) else {"replace": False, "values": []}
    for v in values:
        if v not in d["values"]: d["values"].append(v)
    wjson(path, d)

def merge_lang(en, tr):
    for fn, entries in (("en_us.json", en), ("tr_tr.json", tr)):
        p = f"{A}/lang/{fn}"; d = rjson(p); d.update(entries); wjson(p, d)

def save(img, *parts):
    p = os.path.join(A, "textures", *parts)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)

# ------------------------------------------------------------------ palet
PAL = {
    "O": (14, 38, 92), "D": (26, 84, 176), "M": (46, 140, 232), "L": (120, 206, 255), "H": (224, 246, 255),
    "S": (92, 60, 30), "T": (138, 96, 50), "G": (255, 205, 58), "g": (176, 120, 20),
}
OUTLINE = PAL["O"]

def sprite(pixels):
    """pixels: {(x,y): harf|renk}. Komsu bos pikseller otomatik koyu kontur alir."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for (x, y), c in pixels.items():
        if 0 <= x < 16 and 0 <= y < 16: img.putpixel((x, y), (PAL[c] if isinstance(c, str) else c) + (255,))
    for (x, y) in list(pixels):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nx, ny = x + dx, y + dy
            if 0 <= nx < 16 and 0 <= ny < 16 and img.getpixel((nx, ny))[3] == 0: img.putpixel((nx, ny), OUTLINE + (255,))
    return img

def fill(pix, y, x0, s):
    for i, ch in enumerate(s):
        if ch != ".": pix[(x0 + i, y)] = ch

def stick(pix, a=1, b=10):
    for i in range(a, b + 1): pix[(i, 15 - i)] = "S" if i % 2 else "T"

# ------------------------------------------------------------------ blok dokulari
def gen_ore():
    img = Image.open(os.path.join(A, "textures", "block", "heaven_stone.png")).convert("RGBA")
    rng = random.Random(1301)
    clusters = [(3, 3, "L"), (10, 4, "M"), (6, 10, "L"), (12, 11, "M"), (2, 12, "M"), (9, 8, "D")]
    for cx, cy, tone in clusters:
        cells = [(0, 0)] + rng.sample([(1, 0), (0, 1), (1, 1), (-1, 0), (0, -1), (-1, 1)], rng.randint(2, 3))
        for dx, dy in cells:
            x, y = cx + dx, cy + dy
            if 0 <= x < 16 and 0 <= y < 16:
                img.putpixel((x, y), PAL["D" if (dx, dy) != (0, 0) and tone != "D" and (dx + dy) % 2 else tone] + (255,))
        img.putpixel((cx, cy), PAL["H"] + (255,))
        if 0 <= cy + 1 < 16: img.putpixel((cx, min(15, cy + 1)), PAL["O"] + (255,)) if tone == "D" else None
    save(img, "block", "celestite_ore.png")

def gen_block():
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(1302)
    for y in range(16):
        for x in range(16):
            k = (x * 3 + y * 5 + (x ^ y)) % 9
            c = PAL["L"] if k < 2 else PAL["M"] if k < 6 else PAL["D"]
            if x in (0, 15) or y in (0, 15): c = PAL["D"] if (x + y) % 2 else PAL["M"]
            if (x == 0 or y == 0) and x + y > 0: c = PAL["L"]
            img.putpixel((x, y), c + (255,))
    for _ in range(7):
        img.putpixel((rng.randint(2, 13), rng.randint(2, 13)), PAL["H"] + (255,))
    for i in range(3, 13): img.putpixel((i, 15 - i), PAL["H"] + (255,)) if i % 3 == 0 else None
    save(img, "block", "celestite_block.png")

# ------------------------------------------------------------------ esya dokulari (16x16)
def gen_items():
    p = {}
    fill(p, 1, 9, "HL"); fill(p, 2, 8, "HLLM"); fill(p, 3, 7, "LLMMD"); fill(p, 4, 6, "LMMMMD"); fill(p, 5, 5, "LMMMMDD")
    fill(p, 6, 4, "LMMMMDD"); fill(p, 7, 4, "MMMMDD"); fill(p, 8, 3, "MMMDD"); fill(p, 9, 3, "MMDD"); fill(p, 10, 3, "MDD")
    fill(p, 8, 9, "HM"); fill(p, 9, 8, "LMMD"); fill(p, 10, 8, "LMMDD"); fill(p, 11, 8, "MMDD"); fill(p, 12, 9, "MD")
    save(sprite(p), "item", "celestite_crystal.png")
    p = {}
    fill(p, 4, 6, "HHHHHHHH"); fill(p, 5, 5, "LMMMMMMMMD"); fill(p, 6, 4, "LMMMMMMMMMD"); fill(p, 7, 3, "LGGGGGGGGGGD")
    fill(p, 8, 3, "DMMMMMMMMMMD"); fill(p, 9, 3, "DDDDDDDDDDDD")
    save(sprite(p), "item", "celestite_ingot.png")
    # kilic
    p = {}
    for i in range(10):
        x, y = 14 - i, 1 + i
        p[(x - 1, y)] = "D"; p[(x, y)] = "H" if i % 3 == 1 else "M"; p[(x + 1, y)] = "L"
    for q in ((2, 9), (3, 10), (4, 11), (5, 12), (6, 13), (3, 9), (5, 11)): p[q] = "G" if q in ((3, 10), (4, 11), (5, 12)) else "g"
    p[(3, 12)] = "S"; p[(2, 13)] = "T"; p[(1, 14)] = "G"
    save(sprite(p), "item", "celestite_sword.png")
    # kazma
    p = {}
    stick(p)
    for n in range(41):
        t = n / 40.0
        x = (1 - t) ** 2 * 5 + 2 * (1 - t) * t * 15 + t * t * 15
        y = (1 - t) ** 2 * 1 + 2 * (1 - t) * t * 0 + t * t * 10
        xi, yi = int(round(x)), int(round(y))
        p[(xi, yi)] = "H" if 0.2 < t < 0.3 else "L" if t < 0.4 else "M" if t < 0.75 else "D"
        p[(xi - 1, yi + 1)] = "D" if t > 0.15 else "M"
    save(sprite(p), "item", "celestite_pickaxe.png")
    # balta
    p = {}
    stick(p, 1, 9)
    for y, x0, s in ((2, 9, "HLL"), (3, 8, "LMMMD"), (4, 8, "LMMMMD"), (5, 9, "MMMMD"), (6, 10, "MDD"), (7, 10, "DD")): fill(p, y, x0, s)
    save(sprite(p), "item", "celestite_axe.png")
    # kurek
    p = {}
    stick(p, 1, 9)
    for y in range(0, 7):
        for x in range(9, 16):
            d = ((x - 12) / 2.8) ** 2 + ((y - 3) / 3.4) ** 2
            if d <= 1.0: p[(x, y)] = "H" if (x, y) == (11, 1) else "L" if x + y < 14 else "M" if d < 0.6 else "D"
    save(sprite(p), "item", "celestite_shovel.png")
    # capa
    p = {}
    stick(p, 1, 10)
    for y, x0, s in ((2, 6, "HLLLL"), (3, 6, "LMMMMD"), (4, 11, "MD"), (5, 11, "MD")): fill(p, y, x0, s)
    save(sprite(p), "item", "celestite_hoe.png")
    # miğfer
    p = {}
    fill(p, 2, 4, "GGGGGGGG"); fill(p, 3, 3, "LMMMMMMMMD"); fill(p, 4, 2, "LMMMMMMMMMMD"); fill(p, 5, 2, "LMMMMMMMMMMD")
    fill(p, 6, 2, "LMMGGGGGGMMD"); fill(p, 7, 2, "LMD......DMD"); fill(p, 8, 2, "LMD......DMD"); fill(p, 9, 2, "DDD......DDD")
    save(sprite(p), "item", "celestite_helmet.png")
    # gogusluk
    p = {}
    fill(p, 1, 2, "LLL"); fill(p, 1, 11, "DDD"); fill(p, 2, 1, "LMMMLLLLLLMMMD"); fill(p, 3, 1, "LMMMMMMMMMMMMD")
    fill(p, 4, 1, "LMMMMMGGMMMMMD"); fill(p, 5, 2, "LMMMMGGMMMMD"); fill(p, 6, 3, "LMMMGGMMMD"); fill(p, 7, 3, "LMMMGGMMMD")
    fill(p, 8, 3, "LMMMMMMMMD"); fill(p, 9, 3, "DMMMMMMMDD"); fill(p, 10, 4, "DDDDDDDD")
    save(sprite(p), "item", "celestite_chestplate.png")
    # pantolon
    p = {}
    fill(p, 2, 3, "GGGGGGGGGG"); fill(p, 3, 3, "LMMMMMMMMD"); fill(p, 4, 3, "LMMMMMMMMD"); fill(p, 5, 3, "LMMM..MMMD")
    for y in range(6, 13): fill(p, y, 3, "LMMD..DMMD")
    fill(p, 13, 3, "DDDD..DDDD")
    save(sprite(p), "item", "celestite_leggings.png")
    # cizme
    p = {}
    for x0 in (3, 10):
        fill(p, 6, x0, "LMD"); fill(p, 7, x0, "LMD"); fill(p, 8, x0, "LMD")
    fill(p, 9, 2, "LMMMD"); fill(p, 9, 9, "LMMMD"); fill(p, 10, 1, "LMMMMD"); fill(p, 10, 9, "LMMMMD")
    fill(p, 11, 1, "GGGGGG"); fill(p, 11, 9, "GGGGGG")
    save(sprite(p), "item", "celestite_boots.png")

# ------------------------------------------------------------------ zirh katmanlari (64x32)
def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}

def armor_color(rng, face, x, y, w, h, trim_rows):
    k = rng.random()
    c = PAL["M"] if k < 0.6 else PAL["L"] if k < 0.8 else PAL["D"]
    if y in trim_rows: c = PAL["G"] if (x + y) % 3 else PAL["g"]
    if y == h - 1 and face not in ("top", "bottom"): c = PAL["D"]
    if x in (0, w - 1) and face in ("front", "back"): c = PAL["D"] if x else PAL["L"]
    return c

def paint(img, rng, box, rows, trim_rows):
    u, v, w, h, d = box
    for face, (fx, fy, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            if face in ("right", "front", "left", "back") and y not in rows: continue
            for x in range(fw):
                img.putpixel((fx + x, fy + y), armor_color(rng, face, x, y, fw, fh, trim_rows) + (255,))

def gen_armor():
    rng = random.Random(1303)
    l1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint(l1, rng, (0, 0, 8, 8, 8), range(8), (2,))                 # miğfer (kafa)
    paint(l1, rng, (16, 16, 8, 12, 4), range(12), (0, 5))           # gogusluk (govde)
    paint(l1, rng, (40, 16, 4, 12, 4), range(10), (0,))             # kollar
    paint(l1, rng, (0, 16, 4, 12, 4), range(8, 12), (8,))           # cizme (bacagin alti)
    l2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint(l2, rng, (16, 16, 8, 12, 4), range(8, 12), (8,))          # pantolon kemeri (govde alti)
    paint(l2, rng, (0, 16, 4, 12, 4), range(0, 10), (0,))           # bacaklar
    save(l1, "models", "armor", "celestite_layer_1.png")
    save(l2, "models", "armor", "celestite_layer_2.png")

# ------------------------------------------------------------------ goksel koylu (64x64)
IVORY = (240, 232, 212); IVORY_S = (222, 212, 188); TURQ = (30, 170, 165); TURQ_D = (18, 128, 126); GOLD = (255, 205, 58); GOLD_D = (200, 150, 30)
SKIN = (236, 222, 206); SKIN_D = (214, 194, 176); SILVER = (232, 238, 246); CYAN = (80, 240, 255)

class Tex:
    def __init__(self): self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    def px(self, box, face, x, y, c):
        fx, fy, fw, fh = faces(*box)[face]
        if 0 <= x < fw and 0 <= y < fh: self.img.putpixel((fx + x, fy + y), tuple(c) + (255,))
    def rect(self, box, face, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): self.px(box, face, x, y, c)
    def all(self, box, c, which=("top", "bottom", "right", "front", "left", "back")):
        for f in which:
            fw, fh = faces(*box)[f][2:]
            self.rect(box, f, 0, 0, fw - 1, fh - 1, c)

HEAD = (0, 0, 8, 10, 8); HAT = (32, 0, 8, 10, 8); NOSE = (24, 0, 2, 4, 1); BODY = (16, 20, 8, 12, 6); JACKET = (0, 38, 8, 20, 6)
ARM = (44, 22, 4, 8, 4); ARMS = (40, 38, 8, 4, 4); LEG = (0, 22, 4, 12, 4); RIM = (30, 47, 16, 16, 1)
SIDES = ("right", "front", "left", "back")

def robe(t, base, shade, trim, accent, hem_rows=(17, 18, 19)):
    """Govde + ceket + kol + bacak icin ortak cüppe; trim = orta serit rengi."""
    t.all(BODY, base, SIDES); t.all(BODY, shade, ("top", "bottom"))
    for f in SIDES: t.rect(BODY, f, 0, 0, faces(*BODY)[f][2] - 1, 0, accent)
    t.rect(BODY, "front", 3, 1, 4, 11, trim)
    t.all(JACKET, base)
    for f in SIDES:
        fw = faces(*JACKET)[f][2]
        t.rect(JACKET, f, 0, hem_rows[0], fw - 1, hem_rows[1], trim); t.rect(JACKET, f, 0, hem_rows[2], fw - 1, hem_rows[2], accent)
        t.rect(JACKET, f, 0, 0, fw - 1, 1, accent)
    t.rect(JACKET, "top", 0, 0, 7, 5, accent); t.rect(JACKET, "top", 2, 1, 5, 4, shade)
    t.rect(JACKET, "front", 3, 2, 4, 16, trim)
    for f in ("right", "left"): t.rect(JACKET, f, 2, 2, 3, 16, shade)
    t.all(ARM, base); t.rect(ARM, "front", 0, 0, 3, 1, accent); t.rect(ARM, "back", 0, 0, 3, 1, accent)
    for f in ("right", "left"): t.rect(ARM, f, 0, 0, 3, 1, accent)
    for f in SIDES: t.rect(ARM, f, 0, 6, 3, 7, trim)
    t.all(ARMS, base, ("front", "back", "top", "bottom")); t.all(ARMS, shade, ("right", "left"))
    t.rect(ARMS, "front", 0, 0, 0, 3, accent); t.rect(ARMS, "front", 7, 0, 7, 3, accent); t.rect(ARMS, "front", 3, 1, 4, 2, SKIN)
    t.all(LEG, IVORY_S); t.rect(LEG, "front", 0, 9, 3, 11, trim)
    for f in ("right", "left", "back"): t.rect(LEG, f, 0, 9, 3, 11, trim)

def gen_celestial_type():
    t = Tex()
    t.all(HEAD, SKIN)
    t.all(HEAD, SILVER, ("top",)); t.all(HEAD, SILVER, ("back",))
    for f in ("right", "left"): t.rect(HEAD, f, 0, 0, 7, 3, SILVER); t.rect(HEAD, f, 5, 4, 7, 9, SILVER)
    t.rect(HEAD, "front", 0, 0, 7, 1, SILVER); t.rect(HEAD, "front", 0, 2, 0, 3, SILVER); t.rect(HEAD, "front", 7, 2, 7, 3, SILVER)
    t.rect(HEAD, "bottom", 0, 0, 7, 7, SKIN_D)
    t.rect(HEAD, "front", 1, 4, 2, 4, (200, 210, 225)); t.rect(HEAD, "front", 5, 4, 6, 4, (200, 210, 225))        # kaslar
    for x0 in (1, 5):                                                                                           # parlayan camgobegi gozler
        t.px(HEAD, "front", x0, 5, (190, 252, 255)); t.px(HEAD, "front", x0 + 1, 5, CYAN)
        t.px(HEAD, "front", x0, 6, (60, 170, 215)); t.px(HEAD, "front", x0 + 1, 6, (90, 205, 235))
    t.rect(HEAD, "front", 3, 8, 4, 8, (196, 150, 140))                                                          # agiz
    t.all(NOSE, SKIN_D)
    robe(t, IVORY, IVORY_S, TURQ, GOLD)
    t.rect(BODY, "front", 0, 1, 0, 2, GOLD); t.rect(BODY, "front", 7, 1, 7, 2, GOLD)                         # altin omuz vurgulari
    for f in ("front", "back", "right", "left"): t.rect(ARM, f, 0, 0, 3, 0, GOLD_D); t.rect(ARM, f, 0, 1, 3, 1, GOLD)
    save(t.img, "entity", "villager", "type", "celestial.png")

def disc(t, box, face, cx, cy, r, c, edge=None):
    fw, fh = faces(*box)[face][2:]
    for y in range(fh):
        for x in range(fw):
            d = math.hypot(x - cx, y - cy)
            if d <= r: t.px(box, face, x, y, edge if edge and d > r - 1.1 else c)

def save_prof(name, t, hat="partial"):
    save(t.img, "entity", "villager", "profession", f"{name}.png")
    p = os.path.join(A, "textures", "entity", "villager", "profession", f"{name}.png.mcmeta")
    wjson(p, {"villager": {"hat": hat}})

def gen_blacksmith():
    t = Tex(); NAVY = (28, 40, 74); NAVY_D = (16, 24, 48); NAVY_L = (44, 62, 108); GEM = (60, 170, 255); GEM_H = (170, 235, 255)
    t.rect(JACKET, "front", 1, 3, 6, 17, NAVY); t.rect(JACKET, "front", 1, 3, 6, 3, NAVY_L); t.rect(JACKET, "front", 1, 17, 6, 17, NAVY_D)
    t.rect(JACKET, "front", 1, 0, 1, 2, NAVY); t.rect(JACKET, "front", 6, 0, 6, 2, NAVY)
    t.rect(JACKET, "front", 3, 5, 4, 7, NAVY_L)                                                    # dikis/cep
    for x, y in ((1, 3), (6, 3), (1, 16), (6, 16)): t.px(JACKET, "front", x, y, GOLD)             # altin perçinler
    for f in ("right", "left"): t.rect(JACKET, f, 0, 3, 5, 3, NAVY); t.rect(JACKET, f, 0, 10, 5, 10, NAVY_D)
    t.rect(JACKET, "back", 0, 2, 7, 3, NAVY); t.rect(JACKET, "back", 1, 0, 2, 5, NAVY); t.rect(JACKET, "back", 5, 0, 6, 5, NAVY)
    for f in SIDES: t.rect(ARM, f, 0, 4, 3, 7, NAVY); t.px(ARM, f, 1, 5, GOLD)
    t.rect(ARMS, "front", 0, 0, 1, 3, NAVY); t.rect(ARMS, "front", 6, 0, 7, 3, NAVY); t.px(ARMS, "front", 1, 1, GOLD); t.px(ARMS, "front", 6, 1, GOLD)
    for f in SIDES:                                                                                 # alin bandi
        t.rect(HAT, f, 0, 2, 7, 3, NAVY); t.rect(HAT, f, 0, 4, 7, 4, NAVY_D)
    t.rect(HAT, "front", 3, 1, 4, 4, GEM); t.px(HAT, "front", 3, 1, GEM_H); t.px(HAT, "front", 4, 2, (30, 110, 220))
    for x in (2, 5): t.rect(HAT, "front", x, 2, x, 3, GOLD)
    save_prof("sky_blacksmith", t)

def gen_alchemist():
    t = Tex(); PUR = (92, 52, 140); PUR_D = (66, 34, 104); PUR_L = (122, 78, 176); PINK = (250, 120, 200); BELT = (150, 100, 40); POT = (60, 220, 210)
    t.all(JACKET, PUR); t.rect(JACKET, "top", 0, 0, 7, 5, GOLD); t.rect(JACKET, "top", 2, 1, 5, 4, PUR_D)
    for f in SIDES:
        fw = faces(*JACKET)[f][2]
        t.rect(JACKET, f, 0, 0, fw - 1, 1, GOLD); t.rect(JACKET, f, 0, 18, fw - 1, 19, GOLD); t.rect(JACKET, f, 0, 17, fw - 1, 17, PUR_D)
        t.rect(JACKET, f, 0, 10, fw - 1, 11, BELT)
    t.rect(JACKET, "front", 3, 2, 3, 17, GOLD); t.rect(JACKET, "front", 4, 2, 4, 17, PUR_L)
    t.rect(JACKET, "front", 0, 12, 1, 13, POT); t.px(JACKET, "front", 0, 12, (190, 255, 250))                 # turkuaz sise
    t.rect(JACKET, "front", 2, 12, 3, 13, PINK); t.px(JACKET, "front", 2, 12, (255, 200, 235)); t.rect(JACKET, "front", 4, 12, 4, 13, POT)
    t.rect(JACKET, "front", 0, 11, 4, 11, GOLD_D)
    for x, y in ((1, 5), (6, 8), (2, 14), (5, 4)): t.px(JACKET, "back", x, y, GOLD)                           # sirma yildizlari
    for f in SIDES:
        t.rect(ARM, f, 0, 0, 3, 7, PUR); t.rect(ARM, f, 0, 0, 3, 0, GOLD); t.rect(ARM, f, 0, 6, 3, 7, GOLD)
    t.rect(ARMS, "front", 0, 0, 7, 3, PUR); t.rect(ARMS, "front", 0, 0, 0, 3, GOLD); t.rect(ARMS, "front", 7, 0, 7, 3, GOLD); t.rect(ARMS, "front", 3, 1, 4, 2, SKIN)
    t.rect(ARMS, "top", 0, 0, 7, 3, PUR); t.rect(ARMS, "bottom", 0, 0, 7, 3, PUR_D)
    t.all(HAT, PUR, ("top",))                                                                          # kademeli sapka
    for f in SIDES:
        t.rect(HAT, f, 0, 0, 7, 4, PUR); t.rect(HAT, f, 0, 4, 7, 4, GOLD); t.rect(HAT, f, 0, 2, 7, 2, GOLD_D)
    t.rect(HAT, "front", 3, 0, 4, 1, PUR_L)
    disc(t, RIM, "front", 7.5, 7.5, 7.5, PUR, GOLD); disc(t, RIM, "back", 7.5, 7.5, 7.5, PUR_D, GOLD_D)
    save_prof("alchemist", t)

def gen_librarian():
    t = Tex(); BR = (110, 74, 42); BR_D = (88, 58, 32); BR_L = (136, 96, 58); PAPER = (235, 225, 195); PAPER_D = (200, 188, 150)
    t.all(JACKET, BR)
    t.rect(JACKET, "top", 0, 0, 7, 5, TURQ); t.rect(JACKET, "top", 2, 1, 5, 4, BR_D)
    for f in SIDES:
        fw = faces(*JACKET)[f][2]
        t.rect(JACKET, f, 0, 0, fw - 1, 1, TURQ); t.rect(JACKET, f, 0, 17, fw - 1, 18, TURQ); t.rect(JACKET, f, 0, 19, fw - 1, 19, GOLD)
    t.rect(JACKET, "front", 3, 2, 4, 16, TURQ); t.rect(JACKET, "front", 0, 2, 0, 16, BR_L); t.rect(JACKET, "front", 7, 2, 7, 16, BR_D)
    t.rect(JACKET, "back", 2, 3, 5, 15, PAPER); t.rect(JACKET, "back", 5, 3, 5, 15, PAPER_D)                 # sirt parsomeni
    t.rect(JACKET, "back", 1, 2, 6, 2, GOLD); t.rect(JACKET, "back", 1, 16, 6, 16, GOLD)
    for y in (5, 7, 9, 11, 13): t.rect(JACKET, "back", 3, y, 4, y, BR_D)
    for f in SIDES: t.rect(ARM, f, 0, 0, 3, 7, BR); t.rect(ARM, f, 0, 6, 3, 7, TURQ)
    t.rect(ARMS, "front", 0, 0, 7, 3, BR); t.rect(ARMS, "front", 0, 0, 0, 3, TURQ); t.rect(ARMS, "front", 7, 0, 7, 3, TURQ); t.rect(ARMS, "front", 3, 1, 4, 2, SKIN)
    t.rect(ARMS, "top", 0, 0, 7, 3, BR); t.rect(ARMS, "bottom", 0, 0, 7, 3, BR_D)
    t.all(HAT, TURQ, ("top",)); t.rect(HAT, "top", 0, 3, 7, 3, GOLD); t.rect(HAT, "top", 3, 3, 4, 4, GOLD_D)   # turkuaz-altin sarik
    for f in SIDES:
        t.rect(HAT, f, 0, 0, 7, 3, TURQ)
        for x in range(8): t.px(HAT, f, x, (x // 2) % 3, GOLD)
        t.rect(HAT, f, 0, 4, 7, 4, TURQ_D)
    t.rect(HAT, "front", 3, 1, 4, 2, GOLD); t.px(HAT, "front", 3, 1, (255, 240, 170))
    for x, y in ((4, 4), (5, 4), (6, 4), (7, 4), (4, 5), (7, 5), (4, 6), (5, 6), (6, 6), (7, 6), (7, 7), (7, 8)): t.px(HAT, "front", x, y, GOLD)  # monokl + zincir
    save_prof("celestial_librarian", t)

def gen_architect():
    t = Tex(); WHITE = (248, 246, 238); WHITE_D = (226, 222, 208); STEEL = (180, 186, 198); BELT = (150, 100, 40)
    t.all(JACKET, WHITE); t.rect(JACKET, "top", 0, 0, 7, 5, GOLD); t.rect(JACKET, "top", 2, 1, 5, 4, WHITE_D)
    for f in SIDES:
        fw = faces(*JACKET)[f][2]
        t.rect(JACKET, f, 0, 0, fw - 1, 1, GOLD); t.rect(JACKET, f, 0, 19, fw - 1, 19, GOLD); t.rect(JACKET, f, 0, 17, fw - 1, 17, WHITE_D)
        t.rect(JACKET, f, 0, 11, fw - 1, 11, BELT)
    for x in range(8):                                                                                      # capraz altin kusak
        y = 2 + int(x * 1.15)
        t.px(JACKET, "front", x, y, GOLD); t.px(JACKET, "front", x, y + 1, GOLD); t.px(JACKET, "front", x, y + 2, GOLD_D)
        yb = 2 + int((7 - x) * 1.15)
        t.px(JACKET, "back", x, yb, GOLD); t.px(JACKET, "back", x, yb + 1, GOLD_D)
    t.rect(JACKET, "front", 0, 12, 0, 16, STEEL); t.px(JACKET, "front", 0, 12, (230, 232, 240))              # cetvel
    for x, y in ((2, 12), (3, 13), (2, 14), (3, 15), (1, 15)): t.px(JACKET, "front", x, y, STEEL if (x + y) % 2 else GOLD)  # pergel
    t.rect(JACKET, "front", 1, 13, 1, 14, TURQ)                                                              # gönye ucu
    for f in SIDES: t.rect(ARM, f, 0, 0, 3, 7, WHITE); t.rect(ARM, f, 0, 0, 3, 0, GOLD); t.rect(ARM, f, 0, 6, 3, 7, GOLD)
    t.rect(ARMS, "front", 0, 0, 7, 3, WHITE); t.rect(ARMS, "front", 0, 0, 0, 3, GOLD); t.rect(ARMS, "front", 7, 0, 7, 3, GOLD); t.rect(ARMS, "front", 3, 1, 4, 2, SKIN)
    t.rect(ARMS, "top", 0, 0, 7, 3, WHITE); t.rect(ARMS, "bottom", 0, 0, 7, 3, WHITE_D)
    t.all(HAT, WHITE, ("top",)); t.rect(HAT, "top", 0, 0, 7, 0, GOLD); t.rect(HAT, "top", 0, 7, 7, 7, GOLD)
    for f in SIDES: t.rect(HAT, f, 0, 0, 7, 2, WHITE); t.rect(HAT, f, 0, 2, 7, 2, GOLD)
    disc(t, RIM, "front", 7.5, 7.5, 6, WHITE, GOLD); disc(t, RIM, "back", 7.5, 7.5, 6, WHITE_D, GOLD_D)
    save_prof("architect", t)

def gen_level_badges():
    """Kemer rozeti (ceket on yuzu, kemer hizasi). Seviye 1 Tas, 2 Demir, 3 Altin, 4-5 parlayan Celestite."""
    specs = {
        "stone": ((120, 120, 124), (170, 170, 176), None),
        "iron": ((176, 178, 186), (232, 234, 240), None),
        "gold": (GOLD_D, (255, 240, 150), None),
        "celestite": ((40, 150, 235), (190, 245, 255), (90, 210, 255)),
    }
    for name, (ring, core, glow) in specs.items():
        t = Tex(); cx, cy = 6, 11
        if glow:
            for dx in range(-2, 3):
                for dy in range(-2, 3):
                    if max(abs(dx), abs(dy)) == 2 and not (abs(dx) == 2 and abs(dy) == 2):
                        fx, fy, _, _ = faces(*JACKET)["front"]; t.img.putpixel((fx + cx + dx, fy + cy + dy), glow + (150,))
        for dx in range(-1, 2):
            for dy in range(-1, 2): t.px(JACKET, "front", cx + dx, cy + dy, ring)
        t.px(JACKET, "front", cx, cy, core)
        save(t.img, "entity", "villager", "profession_level", f"{name}.png")

# ------------------------------------------------------------------ JSON: blok / esya / modeller
BLOCKS = ["celestite_ore", "celestite_block"]
FLAT = ["celestite_crystal", "celestite_ingot", "celestite_helmet", "celestite_chestplate", "celestite_leggings", "celestite_boots"]
HANDHELD = ["celestite_sword", "celestite_pickaxe", "celestite_axe", "celestite_shovel", "celestite_hoe"]

def gen_models():
    for b in BLOCKS:
        wjson(f"{A}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
        wjson(f"{A}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{b}"}})
        wjson(f"{A}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
    for i in FLAT:
        wjson(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{i}"}})
    for i in HANDHELD:
        wjson(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/{i}"}})

def sk(name): return {"type": "minecraft:item", "name": f"{NS}:{name}"}

def gen_loot():
    wjson(f"{D}/loot_table/blocks/celestite_ore.json", {
        "type": "minecraft:block", "random_sequence": f"{NS}:blocks/celestite_ore",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"{NS}:celestite_ore", "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                "predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]},
            {"type": "minecraft:item", "name": f"{NS}:celestite_crystal", "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}]}]}]})
    wjson(f"{D}/loot_table/blocks/celestite_block.json", {
        "type": "minecraft:block", "random_sequence": f"{NS}:blocks/celestite_block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [sk("celestite_block")], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

def item(i): return {"item": i if ":" in i else f"{NS}:{i}"}

def recipe(name, body, trigger):
    wjson(f"{D}/recipe/{name}.json", body)
    wjson(f"{D}/advancement/recipes/{name}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{NS}:{trigger}"}]}},
                     "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{NS}:{name}"}}},
        "requirements": [["has_item", "has_the_recipe"]], "rewards": {"recipes": [f"{NS}:{name}"]}})

def shaped(pattern, key, result, cat="misc", count=1):
    return {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key, "result": {"id": f"{NS}:{result}", "count": count}}

def gen_recipes():
    recipe("celestite_ingot", shaped(["GCG", "C C", "GCG"], {"G": item("minecraft:gold_ingot"), "C": item("celestite_crystal")}, "celestite_ingot"), "celestite_crystal")
    recipe("celestite_block", shaped(["CCC", "CCC", "CCC"], {"C": item("celestite_crystal")}, "celestite_block", "building"), "celestite_crystal")
    recipe("celestite_crystal_from_block", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item("celestite_block")],
                                            "result": {"id": f"{NS}:celestite_crystal", "count": 9}}, "celestite_block")
    I, S = item("celestite_ingot"), item("minecraft:stick")
    gear = {
        "celestite_sword": (["I", "I", "S"], "equipment"), "celestite_pickaxe": (["III", " S ", " S "], "equipment"),
        "celestite_axe": (["II", "IS", " S"], "equipment"), "celestite_shovel": (["I", "S", "S"], "equipment"),
        "celestite_hoe": (["II", " S", " S"], "equipment"), "celestite_helmet": (["III", "I I"], "equipment"),
        "celestite_chestplate": (["I I", "III", "III"], "equipment"), "celestite_leggings": (["III", "I I", "I I"], "equipment"),
        "celestite_boots": (["I I", "I I"], "equipment"),
    }
    for name, (pat, cat) in gear.items():
        recipe(name, shaped(pat, {"I": I, "S": S} if any("S" in r for r in pat) else {"I": I}, name, cat), "celestite_ingot")

def gen_tags():
    merge_tag(f"{MC}/tags/block/mineable/pickaxe.json", [f"{NS}:celestite_ore", f"{NS}:celestite_block"])
    merge_tag(f"{MC}/tags/block/needs_diamond_tool.json", [f"{NS}:celestite_ore"])
    merge_tag(f"{MC}/tags/block/needs_iron_tool.json", [f"{NS}:celestite_block"])
    wjson(f"{D}/tags/block/incorrect_for_celestite_tool.json", {"replace": False, "values": []})
    for tag, names in (("swords", ["sword"]), ("pickaxes", ["pickaxe"]), ("axes", ["axe"]), ("shovels", ["shovel"]), ("hoes", ["hoe"]),
                       ("head_armor", ["helmet"]), ("chest_armor", ["chestplate"]), ("leg_armor", ["leggings"]), ("foot_armor", ["boots"])):
        merge_tag(f"{MC}/tags/item/{tag}.json", [f"{NS}:celestite_{n}" for n in names])

# ------------------------------------------------------------------ dunya uretimi
def gen_worldgen():
    def configured(name, size):
        wjson(f"{D}/worldgen/configured_feature/{name}.json", {
            "type": "minecraft:ore",
            "config": {"size": size, "discard_chance_on_air_exposure": 0.0, "targets": [{
                "target": {"predicate_type": "minecraft:block_match", "block": f"{NS}:heaven_stone"},
                "state": {"Name": f"{NS}:celestite_ore"}}]}})

    def placed(name, rarity, count_min, count_max):
        # Rastgele (x, y, z) -> havada baslayip YUKARI tarar, ilk heaven_stone'u (ada alti / sarkit) bulur -> damar orada.
        wjson(f"{D}/worldgen/placed_feature/{name}.json", {
            "feature": f"{NS}:{name}",
            "placement": [
                {"type": "minecraft:rarity_filter", "chance": rarity},
                {"type": "minecraft:count", "count": {"type": "minecraft:uniform", "min_inclusive": count_min, "max_inclusive": count_max}},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": 30}, "max_inclusive": {"absolute": 200}}},
                {"type": "minecraft:environment_scan", "direction_of_search": "up", "max_steps": 16,
                 "target_condition": {"type": "minecraft:matching_blocks", "blocks": f"{NS}:heaven_stone"},
                 "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
                {"type": "minecraft:biome"}]})
    configured("celestite_ore", 4); configured("celestite_ore_small", 2)
    placed("celestite_ore", 3, 4, 8); placed("celestite_ore_small", 2, 2, 4)
    p = f"{D}/worldgen/biome/heaven_meadow.json"
    b = rjson(p)
    step = b["features"][6]                      # UNDERGROUND_ORES
    for f in (f"{NS}:celestite_ore", f"{NS}:celestite_ore_small"):
        if f not in step: step.append(f)
    wjson(p, b)

# ------------------------------------------------------------------ lang
def gen_lang():
    en = {"block.heavendimension.celestite_ore": "Celestite Ore", "block.heavendimension.celestite_block": "Block of Celestite",
          "item.heavendimension.celestite_crystal": "Celestite Crystal", "item.heavendimension.celestite_ingot": "Celestite Ingot",
          "item.heavendimension.celestite_sword": "Celestite Sword", "item.heavendimension.celestite_pickaxe": "Celestite Pickaxe",
          "item.heavendimension.celestite_axe": "Celestite Axe", "item.heavendimension.celestite_shovel": "Celestite Shovel",
          "item.heavendimension.celestite_hoe": "Celestite Hoe", "item.heavendimension.celestite_helmet": "Celestite Helmet",
          "item.heavendimension.celestite_chestplate": "Celestite Chestplate", "item.heavendimension.celestite_leggings": "Celestite Leggings",
          "item.heavendimension.celestite_boots": "Celestite Boots",
          "entity.minecraft.villager.sky_blacksmith": "Sky Blacksmith",
          "entity.minecraft.villager.alchemist": "Alchemist",
          "entity.minecraft.villager.celestial_librarian": "Celestial Librarian",
          "entity.minecraft.villager.architect": "Architect"}
    tr = {"block.heavendimension.celestite_ore": "Selestit Cevheri", "block.heavendimension.celestite_block": "Selestit Bloğu",
          "item.heavendimension.celestite_crystal": "Selestit Kristali", "item.heavendimension.celestite_ingot": "Selestit Külçesi",
          "item.heavendimension.celestite_sword": "Selestit Kılıç", "item.heavendimension.celestite_pickaxe": "Selestit Kazma",
          "item.heavendimension.celestite_axe": "Selestit Balta", "item.heavendimension.celestite_shovel": "Selestit Kürek",
          "item.heavendimension.celestite_hoe": "Selestit Çapa", "item.heavendimension.celestite_helmet": "Selestit Miğfer",
          "item.heavendimension.celestite_chestplate": "Selestit Göğüslük", "item.heavendimension.celestite_leggings": "Selestit Pantolon",
          "item.heavendimension.celestite_boots": "Selestit Çizme",
          "entity.minecraft.villager.sky_blacksmith": "Gökyüzü Demircisi",
          "entity.minecraft.villager.alchemist": "Simyacı",
          "entity.minecraft.villager.celestial_librarian": "Göksel Kütüphaneci",
          "entity.minecraft.villager.architect": "Mimar"}
    merge_lang(en, tr)

if __name__ == "__main__":
    gen_ore(); gen_block(); gen_items(); gen_armor()
    gen_celestial_type(); gen_blacksmith(); gen_alchemist(); gen_librarian(); gen_architect(); gen_level_badges()
    gen_models(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_lang()
    print("v1.3 varliklari uretildi.")
