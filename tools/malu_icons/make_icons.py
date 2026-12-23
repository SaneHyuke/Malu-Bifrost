#!/usr/bin/env python3
"""
Malu Bifrost icon generator (clean-slate project).

Draws a Samsung One UI inspired squircle: blue -> violet gradient with a
white "M" monogram plus two four-point sparkles. Generates Android launcher
PNGs, desktop icon.png / .ico / .icns, the Compose common-resources logo and
the 1024px marketing image.

Run from the repo root:
    python3 tools/malu_icons/make_icons.py

Requires: Pillow, numpy.
"""

import math
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))

# ---------------------------------------------------------------- palette
SAMSUNG_BLUE = np.array([31, 122, 255], dtype=float)    # #1F7AFF
SAMSUNG_VIOLET = np.array([138, 92, 246], dtype=float)  # #8A5CF6
WHITE = (255, 255, 255, 255)

# ------------------------------------------------------- glyph geometry (512 space)
M_POINTS = [(178, 362), (178, 168), (256, 294), (334, 168), (334, 362)]
M_STROKE = 36

# Four-point sparkles: (center-x, center-y, outer-radius, inner-radius)
STARS = [
    (386, 134, 42, 12),
    (138, 150, 18, 6),
]

GLYPH_CENTER = (279, 241)

DENSITIES = [
    ("mdpi", 48, 108),
    ("hdpi", 72, 162),
    ("xhdpi", 96, 216),
    ("xxhdpi", 144, 324),
    ("xxxhdpi", 192, 432),
]


def diagonal_gradient(size, c1=SAMSUNG_BLUE, c2=SAMSUNG_VIOLET):
    yy, xx = np.mgrid[0:size, 0:size].astype(float)
    t = (xx / (size - 1) * 0.5 + yy / (size - 1) * 0.5)
    rgb = c1[None, None, :] * (1 - t[..., None]) + c2[None, None, :] * t[..., None]
    return Image.fromarray(rgb.astype(np.uint8), "RGB")


def draw_glyph(layer, s=1.0, ox=0.0, oy=0.0, color=WHITE):
    mask = Image.new("L", layer.size, 0)
    d = ImageDraw.Draw(mask)
    w = max(2, int(M_STROKE * s))
    pts = [(ox + s * x, oy + s * y) for x, y in M_POINTS]
    d.line(pts, fill=255, width=w, joint="curve")
    for (cx, cy) in pts:
        d.ellipse((cx - w / 2, cy - w / 2, cx + w / 2, cy + w / 2), fill=255)
    for cx, cy, r_out, r_in in STARS:
        star = []
        for k in range(8):
            angle = -math.pi / 2 + k * math.pi / 4
            r = r_out if k % 2 == 0 else r_in
            star.append((ox + s * (cx + r * math.cos(angle)),
                         oy + s * (cy + r * math.sin(angle))))
        d.polygon(star, fill=255)
    layer.paste(Image.new("RGBA", layer.size, color), (0, 0), mask)


def standalone_icon(size, shadow=True, opaque_background=False):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    inset = size * 0.055
    radius = size * 0.235
    gradient = diagonal_gradient(size).convert("RGBA")
    squircle = Image.new("L", (size, size), 0)
    ImageDraw.Draw(squircle).rounded_rectangle(
        (inset, inset, size - inset, size - inset), radius=radius, fill=255
    )
    img.paste(gradient, (0, 0), squircle)

    s = size * 0.66 / 512.0
    ox = size * 0.5 - s * GLYPH_CENTER[0]
    oy = size * 0.5 - s * GLYPH_CENTER[1]

    if shadow:
        shadow_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        draw_glyph(shadow_layer, s, ox, oy, color=(18, 22, 70, 38))
        shadow_layer = shadow_layer.filter(ImageFilter.GaussianBlur(size * 0.006))
        shadow_layer = shadow_layer.transform(
            shadow_layer.size, Image.AFFINE, (1, 0, 0, 0, 1, size * 0.007)
        )
        img.alpha_composite(shadow_layer)

    glyph = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw_glyph(glyph, s, ox, oy)
    img.alpha_composite(glyph)

    if opaque_background:
        bg = Image.new("RGBA", (size, size), (0, 0, 0, 255))
        bg.alpha_composite(img)
        img = bg
    return img


def foreground_glyph(size):
    layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    s = size * 0.66 / 512.0
    ox = size * 0.5 - s * GLYPH_CENTER[0]
    oy = size * 0.5 - s * GLYPH_CENTER[1]
    draw_glyph(layer, s, ox, oy)
    return layer


def adaptive_background(size):
    return diagonal_gradient(size).convert("RGBA")


def circle_crop(img):
    size = img.size[0]
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size, size), fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out


def save(path, img):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("wrote", os.path.relpath(path, REPO_ROOT))


def main():
    res = os.path.join(REPO_ROOT, "android", "src", "main", "res")
    for folder, launcher_px, fg_px in DENSITIES:
        mip = os.path.join(res, f"mipmap-{folder}")
        save(os.path.join(mip, "ic_launcher.png"), standalone_icon(launcher_px))
        save(os.path.join(mip, "ic_launcher_round.png"),
             circle_crop(standalone_icon(launcher_px)))
        save(os.path.join(mip, "ic_launcher_foreground.png"), foreground_glyph(fg_px))
        save(os.path.join(mip, "ic_launcher_background.png"), adaptive_background(fg_px))

    desktop_res = os.path.join(REPO_ROOT, "desktop", "src", "jvmMain", "resources")
    icon512 = standalone_icon(512)
    save(os.path.join(desktop_res, "icon.png"), icon512)
    icon512.save(os.path.join(desktop_res, "icon.ico"),
                 sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64),
                        (128, 128), (256, 256)])
    print("wrote", os.path.relpath(os.path.join(desktop_res, "icon.ico"), REPO_ROOT))
    icons = [icon512.resize(s, Image.LANCZOS) for s in
             [(16, 16), (32, 32), (128, 128), (256, 256), (512, 512)]]
    icons[0].save(os.path.join(desktop_res, "icon.icns"), append_images=icons[1:])
    print("wrote", os.path.relpath(os.path.join(desktop_res, "icon.icns"), REPO_ROOT))

    save(os.path.join(REPO_ROOT, "common", "src", "commonMain",
                      "composeResources", "drawable", "logo.png"),
         standalone_icon(256, shadow=False))
    save(os.path.join(REPO_ROOT, "marketing", "icon-1024.png"), standalone_icon(1024))


if __name__ == "__main__":
    main()
