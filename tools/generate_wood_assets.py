#!/usr/bin/env python3
"""Heaven Dimension - turkuaz ahsap ailesinin eksik parcalari (kapi, tabela, tekne, soyulmus kutuk...).

Vanilla "oak" dosyalarini (blockstate/model/loot/tarif/advancement) turkuaza donusturup projeye yazar ve
vanilla oak dokularini turkuaz tahta paletine boyar (yerlesim/UV vanilla ile ayni kalmali).
Gereksinim: Pillow.  Vanilla jar'lar: MC_CLIENT_JAR / MC_COMMON_JAR ortam degiskeni veya ~/mc/{client,common}.jar
Calistirma (proje kokunden):  python tools/generate_wood_assets.py
Soyulmus kutuk dokulari projenin kendi turquoise_log dokularindan turetilir.
"""
import colorsys, io, json, os, re, sys, zipfile
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
RES = os.path.join(ROOT, "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "heavendimension")
DATA = os.path.join(RES, "data", "heavendimension")
TEX = os.path.join(ASSETS, "textures")
CLIENT = os.environ.get("MC_CLIENT_JAR", os.path.expanduser("~/mc/client.jar"))
COMMON = os.environ.get("MC_COMMON_JAR", os.path.expanduser("~/mc/common.jar"))
cz, cc = zipfile.ZipFile(CLIENT), zipfile.ZipFile(COMMON)

def tf_name(n):
    return re.sub(r"(stripped_)?oak_", lambda m: (m.group(1) or "") + "turquoise_", n)

def tf_text(s):
    s = re.sub(r"minecraft:(block|item)/(stripped_)?oak_", lambda m: f"heavendimension:{m.group(1)}/{m.group(2) or ''}turquoise_", s)
    s = re.sub(r"minecraft:blocks/(stripped_)?oak_", lambda m: f"heavendimension:blocks/{m.group(1) or ''}turquoise_", s)
    s = re.sub(r"minecraft:(stripped_)?oak_", lambda m: f"heavendimension:{m.group(1) or ''}turquoise_", s)
    return s

written = []
def out(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    data = json.loads(text)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False); f.write("\n")
    written.append(os.path.relpath(path, ROOT))

def vanilla(z, name): return z.read(name).decode("utf-8")

# ------------------------------------------------------------------ JSON donusumu
WOOD = ["oak_wood", "stripped_oak_log", "stripped_oak_wood"]
BLOCKS = WOOD + ["oak_door", "oak_trapdoor", "oak_pressure_plate", "oak_button", "oak_sign", "oak_wall_sign",
                 "oak_hanging_sign", "oak_wall_hanging_sign"]
ITEMS = WOOD + ["oak_door", "oak_trapdoor", "oak_pressure_plate", "oak_button", "oak_sign", "oak_hanging_sign",
                "oak_boat", "oak_chest_boat"]
LOOT = WOOD + ["oak_door", "oak_trapdoor", "oak_pressure_plate", "oak_button", "oak_sign", "oak_hanging_sign"]
RECIPES = ["oak_wood", "stripped_oak_wood", "oak_door", "oak_trapdoor", "oak_pressure_plate", "oak_button",
           "oak_sign", "oak_hanging_sign", "oak_boat", "oak_chest_boat"]

def convert_json():
    models = set()
    for b in BLOCKS:
        s = tf_text(vanilla(cz, f"assets/minecraft/blockstates/{b}.json"))
        out(os.path.join(ASSETS, "blockstates", tf_name(b) + ".json"), s)
        models.update(re.findall(r"heavendimension:block/([\w]+)", s))
    for m in sorted(models):
        vn = m.replace("turquoise_", "oak_") if not m.startswith("stripped_turquoise") else m.replace("turquoise", "oak")
        s = tf_text(vanilla(cz, f"assets/minecraft/models/block/{vn}.json"))
        out(os.path.join(ASSETS, "models", "block", m + ".json"), s)
    for i in ITEMS:
        out(os.path.join(ASSETS, "models", "item", tf_name(i) + ".json"), tf_text(vanilla(cz, f"assets/minecraft/models/item/{i}.json")))
    for l in LOOT:
        out(os.path.join(DATA, "loot_table", "blocks", tf_name(l) + ".json"), tf_text(vanilla(cc, f"data/minecraft/loot_table/blocks/{l}.json")))
    for r in RECIPES:
        out(os.path.join(DATA, "recipe", tf_name(r) + ".json"), tf_text(vanilla(cc, f"data/minecraft/recipe/{r}.json")))
        adv = [n for n in cc.namelist() if re.fullmatch(rf"data/minecraft/advancement/recipes/[\w]+/{r}\.json", n)]
        assert len(adv) == 1, (r, adv)
        out(os.path.join(DATA, "advancement", "recipes", tf_name(r) + ".json"), tf_text(vanilla(cc, adv[0])))

# ------------------------------------------------------------------ doku boyama
def lerp(a, b, t): return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))
PLANK_RAMP = [(0.0, (22, 100, 104)), (0.5, (60, 190, 185)), (1.0, (140, 238, 228))]      # tahta/kapi/tabela/tekne
STRIP_RAMP = [(0.0, (52, 150, 150)), (0.5, (110, 215, 205)), (1.0, (178, 248, 238))]     # soyulmus kutuk (acik)

def ramp(ramp_pts, t):
    t = max(0.0, min(1.0, t))
    for (t0, c0), (t1, c1) in zip(ramp_pts, ramp_pts[1:]):
        if t <= t1: return lerp(c0, c1, (t - t0) / (t1 - t0))
    return ramp_pts[-1][1]

def recolor(img, ramp_pts, vlo=0.12, vhi=0.80, keep_gray=True):
    img = img.convert("RGBA"); px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0: continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if keep_gray and s < 0.18: continue                                  # zincir/metal gibi gri parcalar kalir
            nr = ramp(ramp_pts, (v - vlo) / (vhi - vlo))
            px[x, y] = nr + (a,)
    return img

def load_client_tex(rel): return Image.open(io.BytesIO(cz.read("assets/minecraft/textures/" + rel))).convert("RGBA")
def save(img, rel):
    p = os.path.join(TEX, rel); os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p); written.append(os.path.relpath(p, ROOT))

def textures():
    for src, dst in [("block/oak_door_top.png", "block/turquoise_door_top.png"), ("block/oak_door_bottom.png", "block/turquoise_door_bottom.png"),
                     ("block/oak_trapdoor.png", "block/turquoise_trapdoor.png"), ("item/oak_door.png", "item/turquoise_door.png"),
                     ("item/oak_sign.png", "item/turquoise_sign.png"), ("item/oak_hanging_sign.png", "item/turquoise_hanging_sign.png"),
                     ("item/oak_boat.png", "item/turquoise_boat.png"), ("item/oak_chest_boat.png", "item/turquoise_chest_boat.png"),
                     ("entity/boat/oak.png", "entity/boat/turquoise.png"), ("entity/chest_boat/oak.png", "entity/chest_boat/turquoise.png"),
                     ("entity/signs/oak.png", "entity/signs/turquoise.png"), ("entity/signs/hanging/oak.png", "entity/signs/hanging/turquoise.png"),
                     ("gui/hanging_signs/oak.png", "gui/hanging_signs/turquoise.png")]:
        save(recolor(load_client_tex(src), PLANK_RAMP), dst)
    # Soyulmus kutuk: projenin kendi kutuk dokusundan turetilir (daha acik turkuaz ton).
    for src, dst in [("block/turquoise_log.png", "block/stripped_turquoise_log.png"), ("block/turquoise_log_top.png", "block/stripped_turquoise_log_top.png")]:
        img = Image.open(os.path.join(TEX, src)).convert("RGBA")
        save(recolor(img, STRIP_RAMP, vlo=0.25, vhi=0.90, keep_gray=False), dst)

if __name__ == "__main__":
    convert_json(); textures()
    print(len(written), "dosya yazildi")
    left = []
    for p in written:
        if p.endswith((".json",)):
            t = open(os.path.join(ROOT, p), encoding="utf-8").read()
            if re.search(r"oak", t) : left.append(p)
    print("'oak' kalan dosyalar:", left)
