#!/usr/bin/env python3
"""Adapt the IE 1.12 turret GUI artwork to the 1.7.10 prototype layout.

Requires Pillow to regenerate; the checked-in PNG is used directly by the game.
Original texture by BluSunrize (see CREDITS-1.7.10.md).
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/textures/gui'


def convert(original):
    if original.size != (256, 256):
        raise ValueError('Expected a 256x256 source texture')
    src = original.convert('RGBA')
    out = Image.new('RGBA', (256, 256))
    # Preserve the upstream wood frame, extending its sides to the prototype's taller controls.
    out.paste(src.crop((0, 0, 176, 6)), (0, 0))
    for y in range(6, 135):
        source_y = 6 + ((y-6) % 94)
        out.paste(src.crop((0, source_y, 6, source_y+1)), (0, y))
        out.paste(src.crop((170, source_y, 176, source_y+1)), (170, y))
    # Clear upstream-specific widgets; tile its plain metal panel behind prototype controls.
    panel = src.crop((76, 10, 132, 50))
    for y in range(6, 135, panel.height):
        for x in range(6, 170, panel.width):
            w, h = min(panel.width, 170-x), min(panel.height, 135-y)
            out.paste(panel.crop((0, 0, w, h)), (x, y))
    # Keep exact slot spacing from the original lower inventory section.
    out.paste(src.crop((0, 101, 176, 163)), (0, 135))
    out.paste(src.crop((0, 163, 176, 190)), (0, 195))
    # Two blank source-style slot wells for the ammunition and casing slots.
    well = src.crop((7, 107, 25, 125))
    out.paste(well, (43, 34)); out.paste(well, (79, 34))
    return out


if __name__ == '__main__':
    convert(Image.open(ROOT / 'turret_upstream.png')).save(ROOT / 'turret_prototype.png', optimize=False)
