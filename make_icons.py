#!/usr/bin/env python3
"""Onyz Agent launcher icons — indigo/violet gradient + white AI spark (Onyz family style)."""
from PIL import Image, ImageDraw
import os, math

TOP = (67, 56, 202)   # #4338CA
BOT = (124, 58, 237)  # #7C3AED
WHITE = (255, 255, 255)

def gradient_square(size, radius_frac=0.225):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    grad = Image.new("RGBA", (size, size))
    d = ImageDraw.Draw(grad)
    for y in range(size):
        t = y / max(1, size - 1)
        c = tuple(int(TOP[i] + (BOT[i] - TOP[i]) * t) for i in range(3))
        d.line([(0, y), (size, y)], fill=c + (255,))
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=int(size * radius_frac), fill=255)
    img.paste(grad, (0, 0), mask)
    return img

def spark(draw, cx, cy, r, color=WHITE):
    """Four-point AI sparkle star."""
    pts = []
    for i in range(8):
        ang = math.pi / 2 * (i / 2) if i % 2 == 0 else 0
        rad = r if i % 2 == 0 else r * 0.32
        a = math.radians(i * 45)
        pts.append((cx + rad * math.cos(a), cy + rad * math.sin(a)))
    draw.polygon(pts, fill=color + (255,))
    d = r * 0.30
    draw.ellipse([cx + r * 0.95 - d, cy - r * 1.15 - d, cx + r * 0.95 + d, cy - r * 1.15 + d], fill=color + (255,))

def composed(size=512):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    sq = gradient_square(int(size * 0.92))
    off = (size - sq.size[0]) // 2
    img.paste(sq, (off, off), sq)
    spark(ImageDraw.Draw(img), size * 0.5, size * 0.5, size * 0.26)
    return img

def foreground(size=512):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    spark(ImageDraw.Draw(img), size * 0.5, size * 0.5, size * 0.17)
    return img

base = "/home/user/onyz-agent/app/src/main/res"
dens = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
full = composed(512)
fg = foreground(512)
for name, px in dens.items():
    d = f"{base}/mipmap-{name}"
    os.makedirs(d, exist_ok=True)
    full.resize((px, px), Image.LANCZOS).save(f"{d}/ic_launcher.png")
    full.resize((px, px), Image.LANCZOS).save(f"{d}/ic_launcher_round.png")
    fg.save(f"{d}/ic_launcher_foreground.png")
os.makedirs("/home/user/onyz-agent/fastlane/metadata/android/en-US/images/screenshots", exist_ok=True)
full.save("/home/user/onyz-agent/fastlane/metadata/android/en-US/images/icon.png")
print("icons generated")
