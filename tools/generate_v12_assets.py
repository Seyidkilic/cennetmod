#!/usr/bin/env python3
"""Heaven Dimension v1.2 - Altin Islemeli Cennet Tahtasi (gilded_heaven_planks) dokusu ve JSON'lari.

Calistirma (proje kokunden):  python tools/generate_v12_assets.py
Gereksinim: Pillow. Betik tekrar calistirilabilir (ustune yazar; lang/tag dosyalarini birlestirir).
Bu blok icin TARIF URETILMEZ: yalnizca olusturulan yapilardan (kopru, tapinak, Saturn halkasi koyu) toplanir.
"""
import json, os, random
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
RES = os.path.join(ROOT, "src", "main", "resources")
A = os.path.join(RES, "assets", "heavendimension")
D = os.path.join(RES, "data", "heavendimension")
NS = "heavendimension"
NAME = "gilded_heaven_planks"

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

# ------------------------------------------------------------------ doku (16x16)
GOLD_HI = (255, 240, 150); GOLD = (255, 205, 58); GOLD_MID = (224, 165, 28); GOLD_LO = (160, 104, 12)

def gen_texture():
    """turquoise_planks.png tabani: 4 tahta sirasi (3px), aralarinda 1px derz (y=3,7,11,15) ve dikey eklem (x=0/8).
    Derzler ve eklemler altin damara, kesisim/kose noktalari parlak filigrana donusur; tahtalara kisa capraz damarlar eklenir."""
    src = os.path.join(A, "textures", "block", "turquoise_planks.png")
    img = Image.open(src).convert("RGBA")
    rng = random.Random(1202)
    seam_rows = (3, 7, 11, 15)
    joints = {0: (0, 1, 2, 8, 9, 10), 1: (4, 5, 6, 12, 13, 14)}  # tahta sirasina gore dikey eklem satirlari
    # 1) yatay derzler: degisen tonlu altin serit (ust kenar parlak)
    for y in seam_rows:
        for x in range(16):
            c = GOLD_MID if (x + y) % 4 else GOLD
            if x % 8 == 3: c = GOLD_HI
            img.putpixel((x, y), c + (255,))
        # derzin ustundeki tahta pikseli golgelenir (kabartma etkisi)
        for x in range(16):
            r, g, b, _ = img.getpixel((x, y - 1))
            if (r, g, b) == (0x1e, 0xa0, 0x9b): continue  # dikey eklem sonra altina boyanir
            img.putpixel((x, y - 1), (int(r * 0.88), int(g * 0.9), int(b * 0.9), 255))
    # 2) dikey eklemler: altin
    for y in range(16):
        if y in seam_rows: continue
        for x in range(16):
            r, g, b, _ = img.getpixel((x, y))
            if (r, g, b) == (0x1e, 0xa0, 0x9b):
                img.putpixel((x, y), (GOLD_LO if y % 4 == 0 else GOLD_MID) + (255,))
    # 3) kesisim parlakligi: derz x eklem
    for y in seam_rows:
        for x in (0, 8):
            img.putpixel((x, y), GOLD_HI + (255,))
    # 4) filigran: dokunun dort kosesinde L biciminde altin; her tahtanin icinde 1-2 capraz damar
    for (x, y), (dx, dy) in {(0, 0): (1, 1), (15, 0): (-1, 1), (0, 14): (1, -1), (15, 14): (-1, -1)}.items():
        for ox, oy in ((0, 0), (dx, 0), (0, dy)):
            img.putpixel((x + ox, y + oy), GOLD + (255,))
        img.putpixel((x + dx, y + dy), GOLD_HI + (255,))
    for row in range(4):
        y0 = row * 4
        for _ in range(2):
            x = rng.randint(2, 12); y = y0 + rng.randint(0, 2)
            for k in range(rng.randint(2, 3)):
                xx, yy = x + k, y + (k if rng.random() < 0.5 else 0)
                if xx < 16 and yy <= y0 + 2 and img.getpixel((xx, yy))[:3] not in (GOLD, GOLD_MID, GOLD_HI, GOLD_LO):
                    img.putpixel((xx, yy), (GOLD_MID if k else GOLD) + (255,))
    out = os.path.join(A, "textures", "block", f"{NAME}.png")
    img.save(out)

# ------------------------------------------------------------------ JSON
def gen_json():
    wjson(f"{A}/blockstates/{NAME}.json", {"variants": {"": {"model": f"{NS}:block/{NAME}"}}})
    wjson(f"{A}/models/block/{NAME}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{NAME}"}})
    wjson(f"{A}/models/item/{NAME}.json", {"parent": f"{NS}:block/{NAME}"})
    # El ile de kirilir; balta ile hizlanir; her zaman kendini birakir. Tarif YOK.
    wjson(f"{D}/loot_table/blocks/{NAME}.json", {
        "type": "minecraft:block", "random_sequence": f"{NS}:blocks/{NAME}",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{NS}:{NAME}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    merge_tag(f"{RES}/data/minecraft/tags/block/mineable/axe.json", [f"{NS}:{NAME}"])

def gen_lang():
    names = {"en_us.json": "Gilded Heaven Planks", "tr_tr.json": "Altın İşlemeli Cennet Tahtası"}
    for fn, n in names.items():
        p = f"{A}/lang/{fn}"; d = rjson(p)
        d[f"block.{NS}.{NAME}"] = n
        wjson(p, d)

if __name__ == "__main__":
    gen_texture(); gen_json(); gen_lang()
    print("v1.2 varliklari uretildi.")
