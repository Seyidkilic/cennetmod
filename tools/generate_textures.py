#!/usr/bin/env python3
"""Heaven Dimension - 16x16 piksel sanati doku ureticisi.

Sadece Python standart kutuphanesini kullanir (Pillow gerekmez).
Calistirma (proje kokunden):  python tools/generate_textures.py
Ayni tohum (seed) kullanildigi icin her calistirmada ayni dokular uretilir.
"""
import os
import random
import struct
import zlib

SIZE = 16
OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir,
                       "src", "main", "resources", "assets", "heavendimension",
                       "textures", "block")


def write_png(path, pixels):
    """pixels: 16x16 satir listesi, her oge (r, g, b, a)."""
    raw = b"".join(b"\x00" + b"".join(bytes(p) for p in row) for row in pixels)

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)


def clamp(v):
    return max(0, min(255, int(v)))


def shade(color, delta, alpha=None):
    r, g, b = color[:3]
    a = color[3] if len(color) > 3 else 255
    return (clamp(r + delta), clamp(g + delta), clamp(b + delta), a if alpha is None else alpha)


def noise_tex(rng, base, spread, alpha=255):
    """Rastgele parlaklik farkli piksellerden olusan temel doku."""
    return [[shade(base, rng.randint(-spread, spread), alpha) for _ in range(SIZE)] for _ in range(SIZE)]


# --- Renk paleti -----------------------------------------------------------
TURQ = (64, 224, 208)
LIGHT_BLUE = (120, 210, 240)
DIRT = (150, 160, 175)        # acik gri-mavi
STONE = (222, 226, 232)       # beyazimsi gumus
LOG_BARK = (38, 150, 150)
PLANK = (60, 190, 185)
LEAF = (70, 215, 190)
GOLD = (255, 214, 90)
CLOUD = (250, 252, 255)


def heaven_dirt(rng):
    px = noise_tex(rng, DIRT, 12)
    for _ in range(14):  # koyu/acik benekler
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        px[y][x] = shade(DIRT, rng.choice((-34, -26, 22)))
    return px


def heaven_grass_top(rng):
    px = noise_tex(rng, TURQ, 14)
    for _ in range(20):
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        px[y][x] = shade(LIGHT_BLUE, rng.randint(-10, 25))
    return px


def heaven_grass_side(rng):
    px = heaven_dirt(rng)
    for x in range(SIZE):
        depth = rng.choice((3, 4, 4, 5, 6))  # duzensiz gecis
        for y in range(depth):
            px[y][x] = shade(TURQ, rng.randint(-14, 14))
        if depth < 6 and rng.random() < 0.5:  # sarkan parcalar
            px[depth][x] = shade(TURQ, -22)
    return px


def heaven_stone(rng):
    px = noise_tex(rng, STONE, 9)
    for _ in range(4):  # kucuk catlaklar
        x, y = rng.randrange(1, SIZE - 3), rng.randrange(SIZE)
        for i in range(rng.randint(2, 3)):
            px[y][x + i] = shade(STONE, -38)
    for _ in range(8):  # gumus parlamalar
        px[rng.randrange(SIZE)][rng.randrange(SIZE)] = (255, 255, 255, 255)
    return px


def turquoise_log(rng):
    px = [[None] * SIZE for _ in range(SIZE)]
    for x in range(SIZE):
        col = rng.randint(-14, 14)  # dikey kabuk seritleri
        if x % 4 == 0:
            col -= 22
        for y in range(SIZE):
            px[y][x] = shade(LOG_BARK, col + rng.randint(-6, 6))
    return px


def turquoise_log_top(rng):
    px = [[None] * SIZE for _ in range(SIZE)]
    for y in range(SIZE):
        for x in range(SIZE):
            ring = max(abs(x - 7.5), abs(y - 7.5))
            if ring > 6.5:       # kabuk cercevesi
                px[y][x] = shade(LOG_BARK, rng.randint(-8, 8))
            else:                # halkalar
                tone = 0 if int(ring) % 2 == 0 else -20
                px[y][x] = shade(PLANK, tone + rng.randint(-5, 5))
    return px


def turquoise_planks(rng):
    px = noise_tex(rng, PLANK, 6)
    for y in range(SIZE):
        for x in range(SIZE):
            if y % 4 == 3:  # tahta araligi
                px[y][x] = shade(PLANK, -42)
            elif (x + (y // 4) * 8) % 16 == 0:  # tahta ucu
                px[y][x] = shade(PLANK, -30)
    return px


def heaven_leaves(rng):
    px = noise_tex(rng, LEAF, 18)
    for _ in range(22):  # delikler (alpha=0) -> cutout
        px[rng.randrange(SIZE)][rng.randrange(SIZE)] = (0, 0, 0, 0)
    for _ in range(18):  # altin parilti
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        if px[y][x][3]:
            px[y][x] = shade(GOLD, rng.randint(-25, 0))
    return px


def cloud_block(rng):
    px = noise_tex(rng, CLOUD, 5, alpha=200)  # yari saydam beyaz
    for _ in range(20):
        x, y = rng.randrange(SIZE), rng.randrange(SIZE)
        px[y][x] = shade(CLOUD, rng.choice((-16, -10, 0)), alpha=rng.choice((150, 170, 230)))
    return px


TEXTURES = {
    "heaven_dirt": heaven_dirt,
    "heaven_grass_top": heaven_grass_top,
    "heaven_grass_side": heaven_grass_side,
    "heaven_stone": heaven_stone,
    "turquoise_log": turquoise_log,
    "turquoise_log_top": turquoise_log_top,
    "turquoise_planks": turquoise_planks,
    "heaven_leaves": heaven_leaves,
    "cloud_block": cloud_block,
}


def main():
    out = os.path.normpath(OUT_DIR)
    for i, (name, fn) in enumerate(TEXTURES.items()):
        rng = random.Random(1000 + i)  # her doku icin sabit tohum
        write_png(os.path.join(out, name + ".png"), fn(rng))
        print("yazildi:", os.path.join(out, name + ".png"))
    print(f"{len(TEXTURES)} doku uretildi.")


if __name__ == "__main__":
    main()
