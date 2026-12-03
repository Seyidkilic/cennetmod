#!/usr/bin/env python3
"""Heaven Dimension - ozel kubik canli modelleri icin SIFIRDAN piksel dokular.

Vanilla doku kullanmaz. Gereksinim: Pillow.  Calistirma (proje kokunden):
    python tools/generate_entity_textures.py
    python tools/generate_entity_textures.py --check   # Java modelleriyle UV uyumunu denetler

Her kutu (u, v, w, h, d) Minecraft'in standart kutu acilimini kullanir:
    ust:   (u+d,       v,   w, d)     alt:  (u+d+w,   v,   w, d)
    sag:   (u,       v+d,   d, h)     on:   (u+d,   v+d,   w, h)
    sol:   (u+d+w,   v+d,   d, h)     arka: (u+2d+w, v+d,   w, h)
"""
import math, os, random, re, sys
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "heavendimension", "textures", "entity")
MODEL_DIR = os.path.join(ROOT, "src", "client", "java", "com", "kyzanaa", "heavendimensionon", "client", "model")

def lerp(a, b, t): return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))
def mul(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
SHADE = {"up": 1.06, "down": 0.74, "right": 0.86, "front": 1.0, "left": 0.86, "back": 0.92}

WHITE = (252, 253, 255); CREAM = (255, 243, 214); SOFTGOLD = (255, 224, 140)
GOLD = (255, 205, 70); DGOLD = (214, 150, 28); LGOLD = (255, 232, 130)
PEARL = (246, 248, 252); PEARL2 = (232, 236, 244)
TURQ = (64, 224, 208); DTURQ = (24, 150, 160); LTURQ = (150, 245, 235)
DARK = (58, 42, 30); NOSE = (176, 112, 70)

def faces(u, v, w, h, d):
    return {"up": (u + d, v, w, d), "down": (u + d + w, v, w, d),
            "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}

def paint_box(img, box, style, seed=0):
    """style(face, x, y, W, H, rng) -> (r,g,b) ; x,y yuz-yerel piksel."""
    u, v, w, h, d = box
    rng = random.Random(seed * 7919 + u * 31 + v)
    for face, (fx, fy, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                c = style(face, x, y, fw, fh, rng)
                img.putpixel((fx + x, fy + y), mul(c, SHADE[face]) + (255,))

def grad(top, bottom, jitter=0.0):
    """Dikey gecisli, hafif titresimli (pürüzsüz) boyama."""
    def f(face, x, y, W, H, rng):
        t = y / max(1, H - 1) if face not in ("up", "down") else 0.0
        return mul(lerp(top, bottom, t), 1 + rng.uniform(-jitter, jitter))
    return f

def flat(c, jitter=0.0):
    return lambda face, x, y, W, H, rng: mul(c, 1 + rng.uniform(-jitter, jitter))

# ===================================================================== kutu tanimlari (Java ile ayni)
SHEEP = dict(size=(64, 64), boxes={
    "wool": (0, 0, 10, 10, 16), "skin": (0, 26, 8, 8, 14), "head": (0, 48, 6, 6, 6),
    "snout": (52, 0, 4, 3, 2), "ear": (52, 25, 3, 1, 2),
    "horn_1": (52, 5, 2, 2, 3), "horn_2": (44, 28, 2, 4, 3), "horn_3": (52, 10, 2, 2, 3), "horn_4": (52, 15, 2, 2, 3),
    "lump_a": (44, 35, 5, 2, 5), "lump_b": (44, 42, 5, 3, 5), "lump_c": (44, 50, 5, 2, 4),
    "leg": (24, 48, 3, 7, 3), "tail": (52, 20, 3, 3, 2)})
DEER = dict(size=(64, 64), boxes={
    "body": (0, 0, 6, 7, 14), "neck": (0, 21, 4, 9, 4), "head": (16, 21, 5, 5, 5), "snout": (16, 31, 3, 2, 4),
    "ear": (40, 10, 2, 3, 1), "leg": (40, 0, 2, 8, 2), "tail": (48, 0, 2, 4, 2),
    "antler_1": (48, 6, 2, 3, 2), "antler_2": (48, 11, 2, 3, 2), "antler_3": (48, 16, 2, 3, 2),
    "antler_fork": (40, 22, 2, 2, 3), "antler_tip": (50, 22, 2, 2, 2)})
BIRD = dict(size=(32, 32), boxes={
    "body": (0, 0, 5, 7, 5), "head": (0, 12, 4, 4, 4), "beak": (16, 13, 2, 2, 2),
    "crest_a": (20, 0, 2, 2, 3), "crest_b": (0, 20, 1, 2, 2), "wing": (20, 5, 1, 5, 3),
    "leg": (6, 20, 1, 3, 1), "tail_center": (0, 24, 1, 1, 7), "tail_side": (16, 24, 1, 1, 6)})

# ===================================================================== bulut koyunu
def cloud_sheep():
    W, H = SHEEP["size"]; img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); B = SHEEP["boxes"]
    # yun: tepede saf beyaz -> altta krem-altin, tek tuk altin ince benek
    def wool(face, x, y, w, h, rng):
        t = (y / max(1, h - 1)) if face not in ("up", "down") else 0.0
        c = lerp(WHITE, SOFTGOLD, 0.15 + 0.65 * t * t) if face != "down" else lerp(CREAM, SOFTGOLD, 0.7)
        if face == "up": c = lerp(WHITE, CREAM, 0.15 + 0.1 * ((x + y) % 3 == 0))
        if rng.random() < 0.035: c = lerp(c, GOLD, 0.6)
        return c
    paint_box(img, B["wool"], wool, 1)
    for k in ("lump_a", "lump_b", "lump_c"): paint_box(img, B[k], wool, 2)
    paint_box(img, B["skin"], grad(CREAM, SOFTGOLD, 0.02), 3)
    paint_box(img, B["tail"], wool, 4)
    def head(face, x, y, w, h, rng):
        c = lerp(CREAM, (255, 234, 178), y / max(1, h - 1) * 0.5)
        if face == "front":
            if y == 2 and x in (0, 1, 4, 5): c = DARK                       # gozler (2x1, koyu)
            if y == 3 and x in (1, 4): c = lerp(DARK, CREAM, 0.35)
            if y == 1 and x in (1, 2, 3, 4): c = lerp(c, SOFTGOLD, 0.35)    # alin golgesi
        return c
    paint_box(img, B["head"], head, 5)
    def snout(face, x, y, w, h, rng):
        c = lerp(WHITE, CREAM, 0.4)
        if face == "front" and y == 0 and x in (1, 2): c = NOSE             # burun delikleri
        if face == "front" and y == 2: c = lerp(c, SOFTGOLD, 0.5)
        return c
    paint_box(img, B["snout"], snout, 6)
    paint_box(img, B["ear"], grad(CREAM, SOFTGOLD), 7)
    for i, k in enumerate(("horn_1", "horn_2", "horn_3", "horn_4")):
        def horn(face, x, y, w, h, rng, i=i):
            c = lerp(DGOLD, LGOLD, 0.25 + 0.2 * i)                          # tabandan uca acilan altin
            if (x + y) % 4 == 0: c = lerp(c, DGOLD, 0.5)                    # halka cizgileri
            return c
        paint_box(img, B[k], horn, 8 + i)
    def leg(face, x, y, w, h, rng):
        if y >= h - 2: return lerp(GOLD, DGOLD, 0.55)                       # altin tirnak
        return lerp(CREAM, SOFTGOLD, y / (h - 1))
    paint_box(img, B["leg"], leg, 20)
    return img

# ===================================================================== isik geyigi
def light_deer():
    W, H = DEER["size"]; img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); B = DEER["boxes"]
    def body(face, x, y, w, h, rng):
        t = (y / max(1, h - 1)) if face in ("left", "right", "front", "back") else 0
        c = lerp(PEARL, CREAM, 0.15 + 0.7 * t)                               # sirt inci beyazi, karin acik krem
        if face == "up" and (x + y) % 5 == 0: c = lerp(c, SOFTGOLD, 0.25)   # sirtta hafif altin parilti
        if face in ("left", "right") and y == 1 and x % 4 == 1: c = lerp(c, SOFTGOLD, 0.6)  # benek sirasi
        return c
    paint_box(img, B["body"], body, 1)
    paint_box(img, B["neck"], lambda f, x, y, w, h, r: lerp(PEARL, CREAM, 0.1 + 0.4 * (y / max(1, h - 1))), 2)
    def head(face, x, y, w, h, rng):
        c = lerp(PEARL, CREAM, 0.2 + 0.2 * (y / max(1, h - 1)))
        if face == "front" and y == 2 and x in (0, 4): c = DARK             # gozler
        return c
    paint_box(img, B["head"], head, 3)
    def snout(face, x, y, w, h, rng):
        c = lerp(CREAM, WHITE, 0.3)
        if face == "front" and y == 0: c = DARK if x != 1 else NOSE        # burun
        return c
    paint_box(img, B["snout"], snout, 4)
    paint_box(img, B["ear"], grad(PEARL, SOFTGOLD), 5)
    def leg(face, x, y, w, h, rng):
        if y >= h - 2: return lerp(GOLD, DGOLD, 0.5)                        # altin toynak
        return lerp(PEARL, CREAM, y / (h - 1) * 0.6)
    paint_box(img, B["leg"], leg, 6)
    paint_box(img, B["tail"], flat(WHITE, 0.01), 7)
    for i, k in enumerate(("antler_1", "antler_2", "antler_3", "antler_fork", "antler_tip")):
        def antler(face, x, y, w, h, rng, i=i):
            c = lerp(DGOLD, LGOLD, 0.35 + 0.12 * i % 0.6)                   # parlak altin, uca dogru acilir
            if face in ("up",): c = lerp(c, (255, 244, 180), 0.5)
            if (x + y) % 3 == 0: c = lerp(c, DGOLD, 0.25)
            return c
        paint_box(img, B[k], antler, 10 + i)
    return img

# ===================================================================== cennet kusu
def heaven_bird():
    W, H = BIRD["size"]; img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); B = BIRD["boxes"]
    def body(face, x, y, w, h, rng):
        t = (y / max(1, h - 1)) if face in ("left", "right", "front", "back") else 0
        c = lerp(TURQ, DTURQ, t * 0.5)
        if face in ("front",) and y >= h // 2: c = lerp(LTURQ, TURQ, 0.3 + 0.1 * (x % 2))  # acik gogus
        if rng.random() < 0.05: c = lerp(c, LTURQ, 0.5)
        return c
    paint_box(img, B["body"], body, 1)
    def head(face, x, y, w, h, rng):
        c = lerp(LTURQ, TURQ, 0.35 + 0.3 * y / max(1, h - 1))
        if face == "front" and y == 1 and x in (0, 3): c = DARK            # gozler
        if face in ("left", "right") and y == 1 and x == 1: c = DARK
        return c
    paint_box(img, B["head"], head, 2)
    paint_box(img, B["beak"], grad(GOLD, DGOLD), 3)
    paint_box(img, B["crest_a"], grad(LGOLD, GOLD), 4)
    paint_box(img, B["crest_b"], grad(GOLD, DGOLD), 5)
    def wing(face, x, y, w, h, rng):                                        # turkuaz kanat, uclari altin
        if y >= h - 2: return lerp(GOLD, DGOLD, 0.2 * (y - h + 2))
        return lerp(TURQ, DTURQ, 0.2 + 0.4 * y / max(1, h - 1))
    paint_box(img, B["wing"], wing, 6)
    paint_box(img, B["leg"], flat(DGOLD), 7)
    def tail(face, x, y, w, h, rng):                                        # altin kuyruk, ucu daha parlak
        t = x / max(1, w - 1) if face in ("up", "down") else (y / max(1, h - 1))
        return lerp(DGOLD, LGOLD, 0.5 + 0.5 * math.sin(t * math.pi) * 0.5)
    paint_box(img, B["tail_center"], tail, 8); paint_box(img, B["tail_side"], tail, 9)
    return img

# ===================================================================== UV <-> Java denetimi
def check():
    ok = True
    spec = {"CloudSheepModel": SHEEP, "LightDeerModel": DEER, "HeavenBirdModel": BIRD}
    names = {"CloudSheepModel": {"skin": "skin", "wool": "wool", "head": "head", "snout": "snout", "left_ear": "ear", "right_ear": "ear",
              "lump_a": "lump_a", "lump_b": "lump_b", "lump_c": "lump_c", "tail": "tail"},
             "LightDeerModel": {}, "HeavenBirdModel": {}}
    pat = re.compile(r'texOffs\((\d+),\s*(\d+)\)\.addBox\(([^)]*)\)')
    for cls, sp in spec.items():
        src = open(os.path.join(MODEL_DIR, cls + ".java"), encoding="utf-8").read()
        W, H = sp["size"]; used = []
        by_uvd = {}
        for m in pat.finditer(src):
            u, v = int(m.group(1)), int(m.group(2))
            nums = [float(x.replace("F", "")) for x in m.group(3).split(",")]
            w, h, d = (int(n) for n in nums[3:6])
            by_uvd[(u, v, w, h, d)] = True
        defined = set(sp["boxes"].values())
        for key in by_uvd:
            if key not in defined:
                print(f"[HATA] {cls}: Java kutusu {key} betikteki tanimlarda yok"); ok = False
        for name, key in sp["boxes"].items():
            if key not in by_uvd:
                print(f"[HATA] {cls}: betikteki '{name}' {key} Java'da yok"); ok = False
        # cakisma / sinir
        rects = []
        for name, (u, v, w, h, d) in sp["boxes"].items():
            fw, fh = 2 * d + 2 * w, d + h
            if u + fw > W or v + fh > H: print(f"[HATA] {cls}.{name} doku disina tasiyor"); ok = False
            for on, (ou, ov, ow, oh) in rects:
                if u < ou + ow and ou < u + fw and v < ov + oh and ov < v + fh:
                    print(f"[HATA] {cls}: {name} ile {on} UV cakisiyor"); ok = False
            rects.append((name, (u, v, fw, fh)))
        print(f"{cls}: {len(by_uvd)} kutu denetlendi, {'OK' if ok else 'HATA'}")
    return ok

def main():
    if "--check" in sys.argv: sys.exit(0 if check() else 1)
    os.makedirs(OUT, exist_ok=True)
    for name, fn in (("cloud_sheep", cloud_sheep), ("light_deer", light_deer), ("heaven_bird", heaven_bird)):
        p = os.path.join(OUT, name + ".png"); fn().save(p); print("yazildi:", os.path.relpath(p, ROOT))

if __name__ == "__main__":
    main()
