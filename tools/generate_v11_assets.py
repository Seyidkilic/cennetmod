#!/usr/bin/env python3
"""Heaven Dimension v1.1 - kizil tas tugla ailesi, kule parcalari, boss/golem dokulari ve JSON'lari uretir.

Calistirma (proje kokunden):  python tools/generate_v11_assets.py
Gereksinim: Pillow. Betik tekrar calistirilabilir (ustune yazar; lang/tag dosyalarini birlestirir).
"""
import json, math, os, random
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
RES = os.path.join(ROOT, "src", "main", "resources")
A = os.path.join(RES, "assets", "heavendimension")
D = os.path.join(RES, "data", "heavendimension")
NS = "heavendimension"

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False); f.write("\n")

def rjson(path):
    with open(path, encoding="utf-8") as f: return json.load(f)

def clamp(v): return max(0, min(255, int(v)))
def shade(c, k): return tuple(clamp(v * k) for v in c)
def add(c, d): return tuple(clamp(v + d) for v in c)

# ------------------------------------------------------------------ blok dokulari (16x16)
BASE = (86, 26, 38)       # Red Nether Bricks (69,7,9) ile Crimson planks (101,48,70) arasi
HI = (106, 40, 54); LO = (64, 17, 28); MORTAR = (36, 9, 16)

def brick_cells():
    """Vanilla Stone Bricks benzeri: iki sira, keskin 1px harc cizgileri. -> (harc_maskesi, tugla_id)"""
    mortar = [[False] * 16 for _ in range(16)]
    ids = [[0] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            row = 0 if y < 8 else 1
            if y in (7, 15) or x == 15: mortar[y][x] = True
            if row == 0 and x == 7: mortar[y][x] = True
            if row == 1 and x in (3, 11): mortar[y][x] = True
            if row == 0: ids[y][x] = 0 if x < 7 else 1
            else: ids[y][x] = 2 if x < 3 else (3 if x < 11 else 4)
    return mortar, ids

def bricks_texture(kind, seed):
    rng = random.Random(seed)
    mortar, ids = brick_cells()
    img = Image.new("RGBA", (16, 16))
    tone = {i: rng.uniform(-7, 7) for i in range(5)}
    for y in range(16):
        for x in range(16):
            if mortar[y][x]:
                c = add(MORTAR, rng.randint(-3, 3))
            else:
                c = add(BASE, tone[ids[y][x]] + rng.randint(-5, 5))
                up = y == 0 or mortar[y - 1][x]; left = x == 0 or mortar[y][x - 1]
                dn = y == 15 or mortar[y + 1][x]; rt = x == 15 or mortar[y][x + 1]
                if up or left: c = tuple(clamp(c[i] + (HI[i] - BASE[i]) * 0.8) for i in range(3))
                if dn or rt: c = tuple(clamp(c[i] + (LO[i] - BASE[i]) * 0.9) for i in range(3))
            img.putpixel((x, y), c + (255,))
    if kind == "cracked":
        for _ in range(4):
            x, y = rng.randint(1, 14), rng.randint(0, 3)
            for _ in range(rng.randint(6, 11)):
                if 0 <= x < 16 and 0 <= y < 16:
                    img.putpixel((x, y), (28, 6, 10, 255))
                    if rng.random() < 0.4 and x + 1 < 16: img.putpixel((x + 1, y), shade(MORTAR, 0.8) + (255,))
                y += 1; x += rng.choice((-1, 0, 0, 1))
    if kind == "weathered":
        for _ in range(3):  # soluk lekeler
            cx, cy, r = rng.randint(0, 15), rng.randint(0, 15), rng.randint(2, 3)
            for y in range(16):
                for x in range(16):
                    if (x - cx) ** 2 + (y - cy) ** 2 <= r * r and not mortar[y][x] and rng.random() < 0.8:
                        img.putpixel((x, y), add((122, 70, 70), rng.randint(-8, 8)) + (255,))
        for _ in range(3):  # koyu akinti izleri
            x = rng.randint(1, 14)
            for y in range(rng.randint(0, 4), rng.randint(8, 14)):
                if not mortar[y][x]: img.putpixel((x, y), add((46, 16, 24), rng.randint(-4, 4)) + (255,))
    return img

def chiseled_texture():
    rng = random.Random(77)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 7: c = MORTAR
            elif d > 6: c = HI
            elif d > 4.6: c = add(BASE, rng.randint(-4, 4))
            elif d > 3.6: c = LO
            else:
                c = shade(BASE, 0.78)
                dd = abs(x - 7.5) + abs(y - 7.5)
                if dd < 3.2: c = (190, 48, 40)
                if dd < 1.8: c = (255, 120, 70)
            img.putpixel((x, y), tuple(c) + (255,))
    return img

def lamp_texture(lit):
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(5 if lit else 6)
    for y in range(16):
        for x in range(16):
            frame = x in (0, 15) or y in (0, 15) or x in (7, 8) or y in (7, 8)
            if frame: c = (110, 28, 22) if lit else (30, 8, 12)
            else:
                cx, cy = (3.5 if x < 7 else 11.5), (3.5 if y < 7 else 11.5)
                d = math.hypot(x - cx, y - cy)
                if lit: c = (255, 236, 160) if d < 1.6 else ((255, 150, 70) if d < 3.2 else (232, 84, 44))
                else: c = add((78, 22, 30), rng.randint(-4, 4))
            img.putpixel((x, y), tuple(c) + (255,))
    return img

def key_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    gold = (255, 205, 70); dg = (190, 120, 20); red = (200, 40, 50)
    for y in range(2, 8):
        for x in range(2, 8):
            d = math.hypot(x - 4.5, y - 4.5)
            if 1.6 <= d <= 3.3: img.putpixel((x, y), gold + (255,))
            if d < 1.6: img.putpixel((x, y), red + (255,))
    for i in range(7, 14):
        img.putpixel((i, i), gold + (255,)); img.putpixel((i + 0, i - 1), dg + (255,))
    for (x, y) in ((11, 13), (12, 12), (13, 11), (9, 13), (13, 9)):
        img.putpixel((x, y), gold + (255,))
    for (x, y) in ((12, 14), (14, 12)): img.putpixel((x, y), dg + (255,))
    return img

# ------------------------------------------------------------------ canli dokulari
def faces(u, v, w, h, d):
    return {"up": (u + d, v, w, d), "down": (u + d + w, v, w, d),
            "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}
SH = {"up": 1.08, "down": 0.7, "right": 0.86, "front": 1.0, "left": 0.86, "back": 0.92}

def paint(img, box, style, seed=0):
    u, v, w, h, d = box
    rng = random.Random(seed * 131 + u * 17 + v)
    for face, (fx, fy, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                c = style(face, x, y, fw, fh, rng)
                img.putpixel((fx + x, fy + y), tuple(clamp(k * SH[face]) for k in c) + (255,))

def lerpc(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))

def make_warden(path):
    """Kizil Muhafiz 128x128: kömür-kızıl zırh, zincir bantları, lanetli çekirdek, akan kara-kan izleri."""
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    CHAR = (40, 33, 38); CRIM = (112, 20, 32); DARK = (16, 11, 14); ICHOR = (34, 3, 9); IRON = (128, 130, 142)

    def streak(x, y, W, H, seed):
        """Yukaridan asagi sarkan kara kan izi: sutun basina belirlenimci uzunluk."""
        h = (x * 7919 + seed * 104729 + 13) % 97
        if h % 4 != 0: return 0.0
        length = H * (0.25 + (h % 11) / 14.0)
        return 1.0 if y < length else (0.6 if y < length + 1.5 else 0.0)

    def plate(seed, glow_edge=False, drip=True):
        def f(face, x, y, W, H, rng):
            n = rng.randint(-6, 6)
            c = add(lerpc(CHAR, CRIM, 0.18 + 0.25 * ((x + 2 * y) % 9 == 0)), n)
            if x in (0, W - 1) or y in (0, H - 1): c = DARK if not glow_edge else lerpc(DARK, CRIM, 0.6)
            elif (x * 3 + y * 5 + seed) % 11 == 0 and rng.random() < 0.6: c = shade(c, 0.7)
            if drip and face != "up" and face != "down":
                k = streak(x, y, W, H, seed)
                if k >= 1.0: c = add(ICHOR, rng.randint(-3, 5))
                elif k > 0: c = lerpc(c, (120, 12, 22), 0.7)
            return c
        return f

    def chain(face, x, y, W, H, rng):
        link = ((x % 4 in (0, 3)) == (y % 2 == 0))
        c = add(IRON, rng.randint(-10, 6)) if link else (28, 28, 34)
        if link and y % 2 == 0: c = shade(c, 1.12)
        if rng.random() < 0.05: c = (150, 24, 30)
        return c

    def head(face, x, y, W, H, rng):
        c = plate(1)(face, x, y, W, H, rng)
        if face == "front":
            if y in (5, 6) and (2 <= x <= 5 or 8 <= x <= 11):
                return (255, 235, 120) if (y == 5 and x in (3, 4, 9, 10)) else (255, 60, 40)
            if y == 4 and (2 <= x <= 5 or 8 <= x <= 11): return (60, 6, 14)
            if y >= 9 and 3 <= x <= 10 and (x + y) % 2 == 0: return (10, 6, 8)
            if y >= 9 and 3 <= x <= 10: return (120, 20, 28)
        return c

    def core(face, x, y, W, H, rng):
        d = math.hypot(x - (W - 1) / 2.0, y - (H - 1) / 2.0)
        if face == "front":
            if d < 1.4: return (255, 240, 170)
            if d < 2.6: return (255, 120, 50)
            if d < 3.6: return (200, 30, 36)
            return (60, 8, 14)
        return (150, 24, 30)

    def horn(face, x, y, W, H, rng):
        t = y / max(1.0, H - 1.0)
        return add(lerpc((54, 46, 48), (120, 24, 34), t), rng.randint(-5, 5))

    def body(face, x, y, W, H, rng):
        c = plate(3)(face, x, y, W, H, rng)
        if face == "front" and abs(x - W / 2.0) < 4.5 and 5 <= y <= 16:   # cekirdegin cevresinde catlak izleri
            if (x + y) % 3 == 0 and abs(x - W / 2.0) > 2.5: return (190, 30, 34)
        return c

    paint(img, (0, 0, 14, 14, 10), head, 1)
    paint(img, (50, 0, 3, 6, 3), horn, 2)
    paint(img, (62, 0, 2, 6, 2), horn, 3)
    paint(img, (70, 0, 2, 4, 9), plate(4, True, False), 4)
    paint(img, (0, 24, 18, 21, 11), body, 5)
    paint(img, (60, 24, 7, 7, 2), core, 6)
    paint(img, (66, 34, 19, 2, 12), chain, 7)
    paint(img, (0, 56, 8, 28, 8), plate(8), 8)
    paint(img, (34, 56, 10, 5, 10), plate(9, True, False), 9)
    paint(img, (34, 72, 12, 5, 12), plate(10, True, False), 10)
    paint(img, (84, 72, 2, 6, 2), horn, 11)
    paint(img, (92, 72, 9, 2, 9), chain, 12)
    paint(img, (0, 92, 7, 14, 7), plate(13), 13)
    paint(img, (30, 92, 2, 12, 2), horn, 14)
    img.save(path)

def make_golem(path):
    """Altin Gokyuzu Golemi 128x128: mermer beyazindan kraliyet altinina gecis, oyma zirh levhalari, mavi-altin gozler."""
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    MARBLE = (240, 242, 248); VEIN = (186, 196, 216); GOLD = (222, 172, 52); LGOLD = (255, 230, 130); DGOLD = (170, 120, 24)

    def marble(x, y, face, rng, seed):
        v = math.sin((x * 0.9 + y * 0.45 + seed) * 0.8) + math.sin((x * 0.3 - y * 0.7 + seed * 2) * 0.6)
        c = add(MARBLE, rng.randint(-4, 3))
        if abs(v) < 0.18: c = lerpc(c, VEIN, 0.8)
        elif abs(v) < 0.35: c = lerpc(c, VEIN, 0.3)
        return c

    def armor(seed, g0=0.55, trim=True, engrave=True):
        """g0: yuksekligin hangi oranindan itibaren altina gecilir."""
        def f(face, x, y, W, H, rng):
            t = (y / max(1.0, H - 1.0) - g0) / max(0.01, 1.0 - g0)
            c = marble(x, y, face, rng, seed)
            c = lerpc(c, add(GOLD, rng.randint(-8, 8)), t)
            if trim and (x in (0, W - 1) or y in (0, H - 1)): c = LGOLD if (x + y) % 2 == 0 else GOLD
            elif engrave and y % 6 == 3: c = lerpc(c, DGOLD, 0.35)
            elif engrave and face in ("front", "back") and (x * 2 + y) % 13 == 0: c = lerpc(c, GOLD, 0.7)
            return tuple(clamp(v) for v in c)
        return f

    def head(face, x, y, W, H, rng):
        c = armor(1, 0.8)(face, x, y, W, H, rng)
        if face == "front":
            if y in (3, 4) and (1 <= x <= 2 or 5 <= x <= 6):
                return (255, 245, 170) if (y == 3 and x in (1, 6)) else (110, 190, 255)
            if y == 2 and (1 <= x <= 2 or 5 <= x <= 6): return GOLD
            if y >= 8 and 2 <= x <= 5: return LGOLD if y == 8 else GOLD
        return c

    def feather(g0):
        def f(face, x, y, W, H, rng):
            t = (y / max(1.0, H - 1.0) - g0) / max(0.01, 1.0 - g0)
            c = lerpc(add(MARBLE, rng.randint(-3, 3)), LGOLD, t)
            if y % 3 == 2: c = lerpc(c, VEIN, 0.4)
            if x in (0, W - 1) or y in (0, H - 1): c = GOLD
            return tuple(clamp(v) for v in c)
        return f

    def halo(face, x, y, W, H, rng):
        return (255, 244, 170) if (x + y) % 2 == 0 else (255, 214, 90)

    paint(img, (0, 0, 8, 10, 8), head, 1)
    paint(img, (24, 0, 2, 4, 2), armor(2, 0.0, False, False), 2)
    paint(img, (0, 40, 18, 12, 11), armor(3, 0.7), 3)
    paint(img, (0, 70, 9, 5, 6), armor(4, 0.0), 4)
    paint(img, (60, 21, 4, 30, 6), armor(5, 0.45), 5)
    paint(img, (37, 0, 6, 16, 5), armor(6, 0.5), 6)
    for (u, v, L), g0, sd in zip(((90, 0, 22), (102, 0, 20), (90, 28, 17), (102, 28, 14)), (0.55, 0.5, 0.45, 0.4), (7, 8, 9, 10)):
        paint(img, (u, v, 1, L, 5), feather(g0), sd)
    paint(img, (90, 52, 5, 1, 1), halo, 11)
    img.save(path)

# ------------------------------------------------------------------ blok ailesi
BLOCKS = {  # id -> TR/EN ad
    "crimson_stone_bricks": ("Crimson Stone Bricks", "Kızıl Taş Tuğla"),
    "cracked_crimson_stone_bricks": ("Cracked Crimson Stone Bricks", "Çatlak Kızıl Taş Tuğla"),
    "weathered_crimson_stone_bricks": ("Weathered Crimson Stone Bricks", "Aşınmış Kızıl Taş Tuğla"),
    "chiseled_crimson_stone_bricks": ("Chiseled Crimson Stone Bricks", "Oyma Kızıl Taş Tuğla"),
    "crimson_stone_brick_slab": ("Crimson Stone Brick Slab", "Kızıl Taş Tuğla Basamağı"),
    "crimson_stone_brick_stairs": ("Crimson Stone Brick Stairs", "Kızıl Taş Tuğla Merdiveni"),
    "crimson_stone_brick_wall": ("Crimson Stone Brick Wall", "Kızıl Taş Tuğla Duvarı"),
    "crimson_tower_lamp": ("Crimson Tower Lamp", "Kızıl Kule Lambası"),
    "crimson_tower_core": ("Crimson Tower Core", "Kızıl Kule Çekirdeği"),
}
CUBES = {"crimson_stone_bricks": "crimson_stone_bricks", "cracked_crimson_stone_bricks": "cracked_crimson_stone_bricks",
         "weathered_crimson_stone_bricks": "weathered_crimson_stone_bricks", "chiseled_crimson_stone_bricks": "chiseled_crimson_stone_bricks",
         "crimson_tower_core": "chiseled_crimson_stone_bricks"}
EXTRA_LANG = {
    "item.heavendimension.crimson_warden_key": ("Crimson Warden Key", "Kızıl Muhafız Anahtarı"),
    "item.heavendimension.crimson_warden_spawn_egg": ("Crimson Warden Spawn Egg", "Kızıl Muhafız Canlandırma Yumurtası"),
    "item.heavendimension.golden_sky_golem_spawn_egg": ("Golden Sky Golem Spawn Egg", "Altın Gökyüzü Golemi Canlandırma Yumurtası"),
    "entity.heavendimension.crimson_tower_boss": ("Crimson Warden", "Kızıl Muhafız"),
    "entity.heavendimension.golden_sky_golem": ("Golden Sky Golem", "Altın Gökyüzü Golemi"),
    "message.heavendimension.tower_awakens": ("The crimson tower awakens...", "Kızıl kule uyanıyor..."),
    "message.heavendimension.chest_locked": ("The chest is locked. It needs the Crimson Warden Key.", "Sandık kilitli. Kızıl Muhafız Anahtarı gerekiyor."),
    "message.heavendimension.chest_unlocked": ("The key turns. The chest is unlocked.", "Anahtar döndü. Sandığın kilidi açıldı."),
}

def gen_blocks():
    tex = os.path.join(A, "textures", "block")
    os.makedirs(tex, exist_ok=True)
    bricks_texture("plain", 11).save(os.path.join(tex, "crimson_stone_bricks.png"))
    bricks_texture("cracked", 12).save(os.path.join(tex, "cracked_crimson_stone_bricks.png"))
    bricks_texture("weathered", 13).save(os.path.join(tex, "weathered_crimson_stone_bricks.png"))
    chiseled_texture().save(os.path.join(tex, "chiseled_crimson_stone_bricks.png"))
    lamp_texture(False).save(os.path.join(tex, "crimson_tower_lamp_off.png"))
    lamp_texture(True).save(os.path.join(tex, "crimson_tower_lamp_on.png"))
    ti = os.path.join(A, "textures", "item"); os.makedirs(ti, exist_ok=True)
    key_texture().save(os.path.join(ti, "crimson_warden_key.png"))

    B = f"{NS}:block/"
    for name, t in CUBES.items():
        wjson(f"{A}/blockstates/{name}.json", {"variants": {"": {"model": B + name}}})
        wjson(f"{A}/models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": B + t}})
        wjson(f"{A}/models/item/{name}.json", {"parent": B + name})
    # lamba
    wjson(f"{A}/blockstates/crimson_tower_lamp.json", {"variants": {
        "lit=false": {"model": B + "crimson_tower_lamp_off"}, "lit=true": {"model": B + "crimson_tower_lamp_on"}}})
    for s in ("off", "on"):
        wjson(f"{A}/models/block/crimson_tower_lamp_{s}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": B + f"crimson_tower_lamp_{s}"}})
    wjson(f"{A}/models/item/crimson_tower_lamp.json", {"parent": B + "crimson_tower_lamp_off"})
    # basamak + merdiven: turkuaz dosyalarindan turetilir (ayni sema)
    sub = lambda s: s.replace("turquoise_planks", "crimson_stone_bricks").replace("turquoise_stairs", "crimson_stone_brick_stairs").replace("turquoise_slab", "crimson_stone_brick_slab")
    for src in ("blockstates/turquoise_slab", "blockstates/turquoise_stairs", "models/block/turquoise_slab", "models/block/turquoise_slab_top",
                "models/block/turquoise_stairs", "models/block/turquoise_stairs_inner", "models/block/turquoise_stairs_outer",
                "models/item/turquoise_slab", "models/item/turquoise_stairs"):
        with open(f"{A}/{src}.json", encoding="utf-8") as f: txt = f.read()
        dst = sub(src)
        os.makedirs(os.path.dirname(f"{A}/{dst}.json"), exist_ok=True)
        with open(f"{A}/{dst}.json", "w", encoding="utf-8", newline="\n") as f: f.write(sub(txt))
    # duvar
    T = {"wall": B + "crimson_stone_bricks"}
    for suffix, parent in (("post", "template_wall_post"), ("side", "template_wall_side"), ("side_tall", "template_wall_side_tall")):
        wjson(f"{A}/models/block/crimson_stone_brick_wall_{suffix}.json", {"parent": f"minecraft:block/{parent}", "textures": T})
    wjson(f"{A}/models/block/crimson_stone_brick_wall_inventory.json", {"parent": "minecraft:block/wall_inventory", "textures": T})
    wjson(f"{A}/models/item/crimson_stone_brick_wall.json", {"parent": B + "crimson_stone_brick_wall_inventory"})
    mp = [{"when": {"up": "true"}, "apply": {"model": B + "crimson_stone_brick_wall_post"}}]
    for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for kind, suffix in (("low", "side"), ("tall", "side_tall")):
            ap = {"model": B + "crimson_stone_brick_wall_" + suffix, "uvlock": True}
            if y: ap["y"] = y
            mp.append({"when": {side: kind}, "apply": ap})
    wjson(f"{A}/blockstates/crimson_stone_brick_wall.json", {"multipart": mp})
    # esya / yumurta modelleri
    wjson(f"{A}/models/item/crimson_warden_key.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/crimson_warden_key"}})
    for egg in ("crimson_warden_spawn_egg", "golden_sky_golem_spawn_egg"):
        wjson(f"{A}/models/item/{egg}.json", {"parent": "minecraft:item/template_spawn_egg"})

    # blok loot tablolari
    for name in BLOCKS:
        if name == "crimson_tower_core": continue
        if name == "crimson_stone_brick_slab":
            with open(f"{D}/loot_table/blocks/turquoise_slab.json", encoding="utf-8") as f: txt = f.read()
            with open(f"{D}/loot_table/blocks/{name}.json", "w", encoding="utf-8", newline="\n") as f: f.write(txt.replace("turquoise_slab", name))
            continue
        wjson(f"{D}/loot_table/blocks/{name}.json", {
            "type": "minecraft:block", "random_sequence": f"{NS}:blocks/{name}",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

    # tarifler
    def shaped(name, pattern, key, count, group=None):
        wjson(f"{D}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
              "key": {k: {"item": v} for k, v in key.items()}, "result": {"id": f"{NS}:{name}", "count": count}})
    CB = f"{NS}:crimson_stone_bricks"
    shaped("crimson_stone_bricks", ["SR", "RS"], {"S": f"{NS}:heaven_stone", "R": "minecraft:red_nether_bricks"}, 4)
    wjson(f"{D}/recipe/cracked_crimson_stone_bricks.json", {"type": "minecraft:smelting", "category": "blocks", "cookingtime": 200, "experience": 0.1,
          "ingredient": {"item": CB}, "result": {"id": f"{NS}:cracked_crimson_stone_bricks"}})
    wjson(f"{D}/recipe/weathered_crimson_stone_bricks.json", {"type": "minecraft:crafting_shapeless", "category": "building",
          "ingredients": [{"item": CB}, {"item": "minecraft:bone_meal"}], "result": {"id": f"{NS}:weathered_crimson_stone_bricks", "count": 1}})
    shaped("chiseled_crimson_stone_bricks", ["S", "S"], {"S": f"{NS}:crimson_stone_brick_slab"}, 1)
    shaped("crimson_stone_brick_slab", ["XXX"], {"X": CB}, 6)
    shaped("crimson_stone_brick_stairs", ["X  ", "XX ", "XXX"], {"X": CB}, 4)
    shaped("crimson_stone_brick_wall", ["XXX", "XXX"], {"X": CB}, 6)
    for res, cnt in (("crimson_stone_brick_slab", 2), ("crimson_stone_brick_stairs", 1), ("crimson_stone_brick_wall", 1), ("chiseled_crimson_stone_bricks", 1)):
        wjson(f"{D}/recipe/{res}_from_crimson_stone_bricks_stonecutting.json", {"type": "minecraft:stonecutting",
              "ingredient": {"item": CB}, "result": {"id": f"{NS}:{res}", "count": cnt}})
    ingredient_of = {"crimson_stone_bricks": f"{NS}:heaven_stone", "chiseled_crimson_stone_bricks": f"{NS}:crimson_stone_brick_slab"}
    for res in ("crimson_stone_bricks", "cracked_crimson_stone_bricks", "weathered_crimson_stone_bricks", "chiseled_crimson_stone_bricks",
                "crimson_stone_brick_slab", "crimson_stone_brick_stairs", "crimson_stone_brick_wall"):
        ing = ingredient_of.get(res, CB)
        crit = "has_" + ing.split(":")[1]
        wjson(f"{D}/advancement/recipes/{res}.json", {"parent": "minecraft:recipes/root",
              "criteria": {crit: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": ing}]}},
                           "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{NS}:{res}"}}},
              "requirements": [[crit, "has_the_recipe"]], "rewards": {"recipes": [f"{NS}:{res}"]}})

def merge_tag(path, values):
    cur = rjson(path)["values"] if os.path.exists(path) else []
    for v in values:
        if v not in cur: cur.append(v)
    wjson(path, {"replace": False, "values": cur})

def gen_tags():
    mc = f"{RES}/data/minecraft/tags"
    pick = [f"{NS}:{n}" for n in BLOCKS]
    merge_tag(f"{mc}/block/mineable/pickaxe.json", pick)
    merge_tag(f"{mc}/block/slabs.json", [f"{NS}:crimson_stone_brick_slab"])
    merge_tag(f"{mc}/block/stairs.json", [f"{NS}:crimson_stone_brick_stairs"])
    merge_tag(f"{mc}/block/walls.json", [f"{NS}:crimson_stone_brick_wall"])
    merge_tag(f"{mc}/item/slabs.json", [f"{NS}:crimson_stone_brick_slab"])
    merge_tag(f"{mc}/item/stairs.json", [f"{NS}:crimson_stone_brick_stairs"])
    merge_tag(f"{mc}/item/walls.json", [f"{NS}:crimson_stone_brick_wall"])

def gen_lang():
    for fn, idx in (("en_us.json", 0), ("tr_tr.json", 1)):
        p = f"{A}/lang/{fn}"; d = rjson(p)
        for name, names in BLOCKS.items():
            d[f"block.{NS}.{name}"] = names[idx]
        for k, names in EXTRA_LANG.items(): d[k] = names[idx]
        wjson(p, d)

# ------------------------------------------------------------------ loot (sandik + canli) ve worldgen
def cnt(a, b=None):
    return {"function": "minecraft:set_count", "count": a if b is None else {"type": "minecraft:uniform", "min": a, "max": b}, "add": False}
def item(name, weight, a=None, b=None):
    e = {"type": "minecraft:item", "name": name, "weight": weight}
    if a is not None: e["functions"] = [cnt(a, b)]
    return e
def pool(rolls, entries):
    return {"rolls": rolls if isinstance(rolls, (int, float)) else {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
            "bonus_rolls": 0.0, "entries": entries}

def gen_loot():
    hook = {"type": "minecraft:loot_table", "value": f"{NS}:chests/modular/heaven_ores"}
    wjson(f"{D}/loot_table/chests/modular/heaven_ores.json", {"type": "minecraft:chest", "pools": []})
    wjson(f"{D}/loot_table/chests/crimson_tower_floor.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/crimson_tower_floor", "pools": [
        pool((1, 2), [item(f"{NS}:cloud_bridge_orb", 4, 1, 3), item(f"{NS}:heaven_candy", 8, 2, 6), item(f"{NS}:heaven_feather", 5, 1, 3), item(f"{NS}:light_horn", 1, 1)]),
        pool((1, 3), [item("minecraft:gold_ingot", 8, 1, 4), item("minecraft:quartz", 10, 2, 6), item("minecraft:glowstone_dust", 8, 2, 5),
                      item("minecraft:nether_wart", 8, 2, 5), item("minecraft:blaze_rod", 3, 1, 2), item("minecraft:magma_cream", 4, 1, 3),
                      item("minecraft:crying_obsidian", 3, 1, 2), item("minecraft:diamond", 2, 1, 2), item("minecraft:netherite_scrap", 1, 1)]),
        pool(1, [item("minecraft:experience_bottle", 1, 2, 6)]),
        pool((0, 1), [dict(hook, weight=1)])]})
    wjson(f"{D}/loot_table/chests/crimson_tower_summit.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/crimson_tower_summit", "pools": [
        pool((3, 4), [item(f"{NS}:cloud_bridge_orb", 6, 3, 8), item(f"{NS}:heaven_candy", 8, 6, 14), item(f"{NS}:heaven_feather", 5, 3, 8),
                      item(f"{NS}:heaven_boots", 2, 1), item(f"{NS}:light_horn", 2, 1)]),
        pool((3, 5), [item("minecraft:gold_ingot", 8, 4, 10), item("minecraft:diamond", 6, 3, 6), item("minecraft:netherite_scrap", 4, 2, 4),
                      item("minecraft:blaze_rod", 4, 2, 5), item("minecraft:crying_obsidian", 4, 2, 5), item("minecraft:golden_apple", 3, 1, 2),
                      item("minecraft:ancient_debris", 2, 1, 2), item("minecraft:emerald", 4, 3, 8)]),
        pool(1, [item("minecraft:experience_bottle", 1, 8, 16)]),
        pool((0, 2), [dict(hook, weight=1)])]})
    wjson(f"{D}/loot_table/entities/crimson_tower_boss.json", {"type": "minecraft:entity", "pools": [
        pool(1, [item(f"{NS}:crimson_warden_key", 1, 1)]),
        pool(1, [item("minecraft:gold_ingot", 1, 4, 9)]),
        dict(pool(1, [item("minecraft:netherite_scrap", 1, 1, 2)]), conditions=[{"condition": "minecraft:random_chance", "chance": 0.5}])]})
    wjson(f"{D}/loot_table/entities/golden_sky_golem.json", {"type": "minecraft:entity", "pools": [
        pool(1, [item("minecraft:gold_ingot", 1, 1, 3)]),
        dict(pool(1, [item(f"{NS}:heaven_feather", 1, 1, 2)]), conditions=[{"condition": "minecraft:random_chance", "chance": 0.4}])]})

def gen_worldgen():
    wjson(f"{D}/worldgen/structure/crimson_capital_island.json", {
        "type": f"{NS}:crimson_capital_island", "biomes": f"{NS}:heaven_meadow", "step": "top_layer_modification",
        "spawn_overrides": {}, "terrain_adaptation": "none"})
    # aralik: 66 parca (~1056 blok) komsuluk mesafesi 54..78 parca (864..1248 blok)
    wjson(f"{D}/worldgen/structure_set/crimson_capital_island.json", {
        "structures": [{"structure": f"{NS}:crimson_capital_island", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 66, "separation": 54, "salt": 1101102}})

def gen_entity_textures():
    out = os.path.join(A, "textures", "entity"); os.makedirs(out, exist_ok=True)
    make_warden(os.path.join(out, "crimson_warden.png"))
    make_golem(os.path.join(out, "golden_sky_golem.png"))

if __name__ == "__main__":
    gen_blocks(); gen_tags(); gen_lang(); gen_loot(); gen_worldgen(); gen_entity_textures()
    print("v1.1 varliklari uretildi.")
