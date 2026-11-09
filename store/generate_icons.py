"""Ilova ikonkasi va Play Market grafikalarini bitta dizayndan generatsiya qiladi.

Ishga tushirish (repo ildizidan):  python store/generate_icons.py
Kerak: Pillow (pip install pillow)

Natija:
  app/src/main/res/drawable/ic_launcher_{background,foreground,monochrome}.xml  — adaptive icon (vektor)
  app/src/main/res/mipmap-*/ic_launcher(_round).png                           — API 24-25 uchun
  store/play/icon-512.png, store/play/feature-graphic-1024x500.png             — Play Console uchun
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res"
PLAY = ROOT / "store/play"

APP_NAME = "Kubik"
TAGLINE = "Block Puzzle"

BG_TOP = "#4A6FC4"
BG_BOTTOM = "#2B3F7E"

# O'yindagi ranglar (Blocks.kt bilan bir xil)
RED, ORANGE, YELLOW, GREEN, CYAN, BLUE, PURPLE = (
    "#E53935", "#FB8C00", "#FDD835", "#43A047", "#00ACC1", "#1E88E5", "#8E24AA",
)

# Dizayn 108x108 adaptive-icon koordinatalarida. Ko'rinadigan qism markazdagi 72x72,
# doira maskada (Pixel) esa radiusi 36 bo'lgan doira — barcha burchaklar shu doira ichida.
# 3x3 to'r, o'rtadagi yuqori blok "portlab" ko'tarilyapti.
CELL = 15.5
GAP = 2.0
ORIGIN = 54 - (3 * CELL + 2 * GAP) / 2  # = 28.75
LAYOUT = [  # (qator, ustun, rang, dx, dy)
    (0, 0, ORANGE, 0, 0), (0, 2, CYAN, 0, 0),
    (1, 0, RED, 0, 0), (1, 1, PURPLE, 0, 0), (1, 2, YELLOW, 0, 0),
    (2, 0, GREEN, 0, 0), (2, 1, BLUE, 0, 0), (2, 2, ORANGE, 0, 0),
    (0, 1, YELLOW, 0, -4.5),  # ko'tarilayotgan blok
]
SPARKS = [(67.5, 22.0, 3.4), (41.0, 22.5, 2.0)]  # (x, y, radius)


def hex_rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def mix(color, other, t):
    a, b = hex_rgb(color), hex_rgb(other)
    return "#%02X%02X%02X" % tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def block_rects(x, y, size, color):
    """O'yindagi drawBlock() bilan bir xil 3 qatlam: (x, y, w, h, radius, rang)."""
    bevel = size * 0.14
    r = size * 0.12
    return [
        (x, y, size, size, r, mix(color, "#000000", 0.35)),
        (x, y, size - bevel, size - bevel, r, mix(color, "#FFFFFF", 0.35)),
        (x + bevel * 0.6, y + bevel * 0.6, size - bevel * 1.2, size - bevel * 1.2, r * 0.8, color),
    ]


def blocks():
    for row, col, color, dx, dy in LAYOUT:
        yield ORIGIN + col * (CELL + GAP) + dx, ORIGIN + row * (CELL + GAP) + dy, color


def spark_points(cx, cy, r):
    """4 qirrali yulduzcha."""
    k = r * 0.28
    return [(cx, cy - r), (cx + k, cy - k), (cx + r, cy), (cx + k, cy + k),
            (cx, cy + r), (cx - k, cy + k), (cx - r, cy), (cx - k, cy - k)]


# ---------------------------------------------------------------- vektor (XML)

def f(v):
    return f"{v:.2f}".rstrip("0").rstrip(".")


def rrect_path(x, y, w, h, r):
    return (f"M{f(x + r)},{f(y)}h{f(w - 2 * r)}a{f(r)},{f(r)} 0,0 1,{f(r)},{f(r)}"
            f"v{f(h - 2 * r)}a{f(r)},{f(r)} 0,0 1,{f(-r)},{f(r)}"
            f"h{f(-(w - 2 * r))}a{f(r)},{f(r)} 0,0 1,{f(-r)},{f(-r)}"
            f"v{f(-(h - 2 * r))}a{f(r)},{f(r)} 0,0 1,{f(r)},{f(-r)}z")


def poly_path(points):
    head, *tail = points
    return f"M{f(head[0])},{f(head[1])}" + "".join(f"L{f(x)},{f(y)}" for x, y in tail) + "z"


VECTOR_HEAD = """<?xml version="1.0" encoding="utf-8"?>
<!-- store/generate_icons.py tomonidan generatsiya qilingan. Qo'lda o'zgartirmang. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"{extra}
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
"""


def write_vectors():
    drawable = RES / "drawable"

    bg = VECTOR_HEAD.format(extra='\n    xmlns:aapt="http://schemas.android.com/aapt"') + f"""    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="54" android:startY="0"
                android:endX="54" android:endY="108"
                android:startColor="{BG_TOP}"
                android:endColor="{BG_BOTTOM}" />
        </aapt:attr>
    </path>
</vector>
"""
    (drawable / "ic_launcher_background.xml").write_text(bg, encoding="utf-8")

    fg = [VECTOR_HEAD.format(extra="")]
    # yumshoq soya
    for x, y, _ in blocks():
        fg.append(f'    <path android:fillColor="#33000000" android:pathData="{rrect_path(x + 1, y + 1.6, CELL, CELL, CELL * 0.12)}" />\n')
    for x, y, color in blocks():
        for rx, ry, w, h, r, c in block_rects(x, y, CELL, color):
            fg.append(f'    <path android:fillColor="{c}" android:pathData="{rrect_path(rx, ry, w, h, r)}" />\n')
    for cx, cy, r in SPARKS:
        fg.append(f'    <path android:fillColor="#FFFFFF" android:pathData="{poly_path(spark_points(cx, cy, r))}" />\n')
    fg.append("</vector>\n")
    (drawable / "ic_launcher_foreground.xml").write_text("".join(fg), encoding="utf-8")

    # Android 13+ "Themed icons": bitta rang, tizim o'zi bo'yaydi
    mono = [VECTOR_HEAD.format(extra="")]
    for x, y, _ in blocks():
        mono.append(f'    <path android:fillColor="#FFFFFFFF" android:pathData="{rrect_path(x + 0.6, y + 0.6, CELL - 1.2, CELL - 1.2, CELL * 0.14)}" />\n')
    for cx, cy, r in SPARKS:
        mono.append(f'    <path android:fillColor="#FFFFFFFF" android:pathData="{poly_path(spark_points(cx, cy, r))}" />\n')
    mono.append("</vector>\n")
    (drawable / "ic_launcher_monochrome.xml").write_text("".join(mono), encoding="utf-8")


# ---------------------------------------------------------------- rastr (PNG)

SS = 4  # supersampling


def gradient(w, h):
    top, bottom = hex_rgb(BG_TOP), hex_rgb(BG_BOTTOM)
    img = Image.new("RGB", (1, h))
    for y in range(h):
        t = y / max(h - 1, 1)
        img.putpixel((0, y), tuple(round(a + (b - a) * t) for a, b in zip(top, bottom)))
    return img.resize((w, h)).convert("RGBA")


def draw_art(img, scale, ox=0.0, oy=0.0):
    """108-birlikli dizaynni img ustiga scale masshtabida chizadi."""
    shadow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    for x, y, _ in blocks():
        sd.rounded_rectangle(
            [ox + (x + 1) * scale, oy + (y + 1.6) * scale, ox + (x + 1 + CELL) * scale, oy + (y + 1.6 + CELL) * scale],
            radius=CELL * 0.12 * scale, fill=(0, 0, 0, 0x33))
    img.alpha_composite(shadow)
    d = ImageDraw.Draw(img)
    for x, y, color in blocks():
        for rx, ry, w, h, r, c in block_rects(x, y, CELL, color):
            d.rounded_rectangle([ox + rx * scale, oy + ry * scale, ox + (rx + w) * scale, oy + (ry + h) * scale],
                                radius=r * scale, fill=c)
    for cx, cy, r in SPARKS:
        d.polygon([(ox + px * scale, oy + py * scale) for px, py in spark_points(cx, cy, r)], fill="#FFFFFF")


def full_icon(px, zoom=1.0):
    """Kvadrat, to'liq to'ldirilgan ikonka. zoom>1 — chetlarni kesib, rasmni kattalashtiradi."""
    big = px * SS
    img = gradient(big, big)
    scale = big / 108 * zoom
    off = -(108 * scale - big) / 2
    draw_art(img, scale, off, off)
    return img.resize((px, px), Image.LANCZOS)


def masked(img, shape):
    px = img.size[0]
    mask = Image.new("L", (px * SS, px * SS), 0)
    md = ImageDraw.Draw(mask)
    if shape == "circle":
        md.ellipse([0, 0, px * SS - 1, px * SS - 1], fill=255)
    else:
        md.rounded_rectangle([0, 0, px * SS - 1, px * SS - 1], radius=px * SS * 0.18, fill=255)
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    out.paste(img, (0, 0), mask.resize(img.size, Image.LANCZOS))
    return out


def write_legacy_mipmaps():
    for density, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        folder = RES / f"mipmap-{density}"
        for old in folder.glob("ic_launcher*.webp"):
            old.unlink()
        icon = full_icon(px, zoom=1.45)  # legacy ikonkada 108 emas, 72 qismi ko'rinadi
        masked(icon, "rounded").save(folder / "ic_launcher.png", optimize=True)
        masked(icon, "circle").save(folder / "ic_launcher_round.png", optimize=True)


def font(size, bold=True):
    for name in (["seguibl.ttf", "ariblk.ttf", "arialbd.ttf"] if bold else ["segoeuib.ttf", "arialbd.ttf"]):
        p = Path("C:/Windows/Fonts") / name
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default(size)


def write_play_assets():
    PLAY.mkdir(parents=True, exist_ok=True)
    # Play: 512x512, 32-bit PNG, kvadrat (burchaklarni Play o'zi yumaloqlaydi)
    full_icon(512, zoom=1.45).convert("RGB").save(PLAY / "icon-512.png", optimize=True)

    w, h = 1024, 500
    img = gradient(w * SS, h * SS)
    grid = 3 * CELL + 2 * GAP
    art = h * SS * 0.72 / grid  # to'r balandlikning 72% ni egallaydi
    draw_art(img, art, ox=w * SS * 0.08 - ORIGIN * art, oy=(h * SS - 108 * art) / 2 + 4.5 * art / 2)
    img = img.resize((w, h), Image.LANCZOS)
    d = ImageDraw.Draw(img)
    title, sub = font(150), font(56, bold=False)
    tx = round(w * 0.08 + grid * art / SS + 70)
    d.text((tx + 4, 150 + 6), APP_NAME, font=title, fill=(0, 0, 0, 80))
    d.text((tx, 150), APP_NAME, font=title, fill="#FFFFFF")
    d.text((tx + 6, 330), TAGLINE, font=sub, fill="#FFD54F")
    img.convert("RGB").save(PLAY / "feature-graphic-1024x500.png", optimize=True)


if __name__ == "__main__":
    write_vectors()
    write_legacy_mipmaps()
    write_play_assets()
    print("OK")
