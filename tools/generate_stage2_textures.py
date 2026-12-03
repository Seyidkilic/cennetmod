#!/usr/bin/env python3
"""Heaven Dimension - 2./3. asama dokulari (portal, fidan, esyalar, zirh).

Gereksinim: Pillow + numpy.  Calistirma (proje kokunden):
    python tools/generate_stage2_textures.py
Canli/zirh dokulari vanilla Minecraft dokularinin renk degistirilmis halidir;
bu yuzden Minecraft istemci jar'ina ihtiyac duyar (otomatik bulunur, ya da
MC_CLIENT_JAR ortam degiskeniyle verilir).
"""
import colorsys, glob, io, json, math, os, random, sys, zipfile
from PIL import Image
import numpy as np

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "heavendimension")
TEX = os.path.join(ASSETS, "textures")

def save(img, *parts):
    p = os.path.join(TEX, *parts); os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p); print("yazildi:", os.path.relpath(p, ROOT))

TURQ=(64,224,208,255); DTURQ=(30,150,150,255); LTURQ=(170,250,240,255)
GOLD=(255,214,90,255); DGOLD=(200,140,30,255); WHITE=(250,252,255,255); GREY=(190,205,220,255)
OUT=(20,70,80,255)

def from_ascii(rows, pal):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal: img.putpixel((x, y), pal[ch])
    return img

# ---------------------------------------------------------------- blok: portal (animasyonlu 16x128)
def portal():
    rng = random.Random(7); frames = 8
    img = Image.new("RGBA", (16, 16 * frames), (0, 0, 0, 0))
    for f in range(frames):
        t = f / frames * 2 * math.pi
        for y in range(16):
            for x in range(16):
                v = (math.sin(x * 0.7 + t) + math.sin(y * 0.6 - t) + math.sin((x + y) * 0.45 + 2 * t)) / 3
                k = (v + 1) / 2
                r = int(40 + 90 * k); g = int(190 + 55 * k); b = int(200 + 40 * k)
                img.putpixel((x, f * 16 + y), (r, g, b, int(150 + 70 * k)))
        for _ in range(5):
            sx, sy = rng.randrange(16), rng.randrange(16)
            img.putpixel((sx, f * 16 + sy), (255, 225, 120, 235))
    save(img, "block", "heaven_portal.png")
    mc = os.path.join(TEX, "block", "heaven_portal.png.mcmeta")
    with open(mc, "w") as fh: json.dump({"animation": {"frametime": 3, "interpolate": True}}, fh, indent=2); fh.write("\n")
    print("yazildi:", os.path.relpath(mc, ROOT))

def sapling():
    pal = {"o":(25,100,100,255),"l":(70,215,190,255),"d":(40,170,160,255),"t":(120,85,50,255),"g":GOLD}
    rows = ["................",
            "................",
            ".....oooo.......",
            "....olllldo.....",
            "...ollgllldo....",
            "..olllllllldo...",
            "..ollldlllllo...",
            "...odlllllgdo...",
            "....oodlllo.....",
            "......ottoo.....",
            ".......tt.......",
            ".......tt.......",
            ".......tt.......",
            ".......tt.......",
            "......ttt.......",
            "................"]
    save(from_ascii(rows, pal), "block", "turquoise_sapling.png")

# ---------------------------------------------------------------- esyalar
def feather():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for i in range(13):                      # govde: sol-alttan sag-uste capraz
        x, y = 2 + i, 13 - i
        for w in range(-2, 3):               # kolmaya dik genislik (barb)
            px, py = x + w, y + w
            if 0 <= px < 16 and 0 <= py < 16:
                edge = abs(w) == 2 or i in (11, 12)
                shade = TURQ if w <= 0 else LTURQ
                img.putpixel((px, py), DTURQ if edge else shade)
    for i in range(13):                      # omurga
        img.putpixel((2 + i, 13 - i), GOLD)
    # sap
    img.putpixel((1, 14), DGOLD); img.putpixel((0, 15), DGOLD)
    save(img, "item", "heaven_feather.png")

def candy():
    pal = {"o":(150,60,120,255),"p":(255,120,190,255),"w":(255,255,255,255),"t":TURQ,"g":GOLD}
    rows = ["................",
            "................",
            "..tt........tt..",
            ".tott......ttot.",
            "..tt.oooooo.tt..",
            "...t.opwpwpo.t..",
            ".....opwpwpgo...",
            ".....owpwpwpo...",
            ".....opwpwpwo...",
            "..tt.opgpwpoo.tt",
            ".tott.oooooo.ott",
            "..tt........tt..",
            "................",
            "................",
            "................",
            "................"]
    save(from_ascii(rows, pal), "item", "heaven_candy.png")

def boots():
    pal = {"o":OUT,"t":TURQ,"d":DTURQ,"l":LTURQ,"g":GOLD,"w":WHITE,"G":DGOLD}
    rows = ["................",
            "................",
            "................",
            "..oooo..oooo....",
            "..owwo..owwo....",
            "..otlo..otlo....",
            "..otdo..otdo....",
            "..otto..otto....",
            "..otto..otto....",
            ".ootto.ooutto...",
            ".otttooottttoo..",
            ".otttttotttttto.",
            ".ogggggoggggggo.",
            ".oGGGGGoGGGGGGo.",
            "..ooooo.oooooo..",
            "................"]
    rows = [r.replace("u", "t") for r in rows]
    save(from_ascii(rows, pal), "item", "heaven_boots.png")

def orb():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); cx = cy = 7.5; R = 6.2
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if d <= R:
                k = 1 - ((x - cx + 2) ** 2 + (y - cy + 2) ** 2) ** 0.5 / (R * 1.6)
                k = max(0.0, min(1.0, k))
                c = (int(150 + 100 * k), int(215 + 40 * k), 255, 255)
                if d > R - 1: c = (90, 170, 215, 255)
                img.putpixel((x, y), c)
    for p in [(5, 5), (6, 4), (5, 6)]: img.putpixel(p, WHITE)
    for p in [(9, 9), (10, 8), (8, 10)]: img.putpixel(p, GOLD)
    save(img, "item", "cloud_bridge_orb.png")

def horn():
    pal = {"o":(110,90,60,255),"w":WHITE,"c":(235,240,250,255),"g":GOLD,"G":DGOLD,"s":GREY}
    rows = ["................",
            "..........ooo...",
            ".........owwco..",
            "........owwcco..",
            ".......owwcco...",
            "......owwcco....",
            ".....owwccso....",
            "....owwccso.....",
            "...owwccso......",
            "..owwccso.......",
            "..owcsso........",
            ".ogGGGGo........",
            ".ogggggo........",
            ".oGGGGGo........",
            "..ooooo.........",
            "................"]
    save(from_ascii(rows, pal), "item", "light_horn.png")

# ---------------------------------------------------------------- canlilar (vanilla dokulardan renk degisimi)
def find_jar():
    cands = [os.environ.get("MC_CLIENT_JAR", ""), os.path.expanduser("~/mc/client.jar")]
    cands += glob.glob(os.path.join(ROOT, ".gradle", "loom-cache", "**", "minecraft-client*.jar"), recursive=True)
    cands += glob.glob(os.path.join(ROOT, ".gradle", "loom-cache", "**", "*client*.jar"), recursive=True)
    cands += glob.glob(os.path.expanduser("~/.gradle/caches/fabric-loom/**/*.jar"), recursive=True)
    for c in cands:
        if c and os.path.isfile(c):
            try:
                with zipfile.ZipFile(c) as z: z.getinfo("assets/minecraft/textures/entity/sheep/sheep.png"); return c
            except Exception: pass
    sys.exit("Vanilla istemci jar'i bulunamadi (MC_CLIENT_JAR ayarlayin).")

def load(z, p): return Image.open(io.BytesIO(z.read("assets/minecraft/textures/" + p))).convert("RGBA")

def recolor(img, hue, sat_mul=1.0, val_mul=1.0, sat_add=0.0, val_add=0.0, only=None):
    a = np.asarray(img).astype(np.float32) / 255.0
    out = a.copy()
    flat = a.reshape(-1, 4); o = out.reshape(-1, 4)
    for i, (r, g, b, al) in enumerate(flat):
        if al == 0: continue
        h, s, v = colorsys.rgb_to_hsv(r, g, b)
        if only and not only(h, s, v): continue
        s = min(1, s * sat_mul + sat_add); v = min(1, v * val_mul + val_add)
        o[i, :3] = colorsys.hsv_to_rgb(hue, s, v)
    return Image.fromarray((out * 255 + 0.5).astype(np.uint8), "RGBA")

def armor():
    """Zirh katmani (vanilla altin zirh dokusunun turkuaza boyanmis hali).
    Canli dokulari artik tools/generate_entity_textures.py ile sifirdan uretilir."""
    jar = find_jar(); print("jar:", jar)
    with zipfile.ZipFile(jar) as z:
        arm = recolor(load(z, "models/armor/gold_layer_1.png"), 0.49, 0.9, 0.95, 0.05, 0.0)
        save(arm, "models", "armor", "heaven_layer_1.png")

def main():
    portal(); sapling(); feather(); candy(); boots(); orb(); horn(); armor()

if __name__ == "__main__":
    main()
