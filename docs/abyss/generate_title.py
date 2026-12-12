# SPDX-License-Identifier: GPL-3.0-or-later
# Original title art source for Les Gardiens des Abysses.
# Run from any directory with Python 3 and Pillow installed.
from pathlib import Path
from PIL import Image, ImageDraw

GLYPHS = {
    'A': ('01110','10001','10001','11111','10001','10001','10001'),
    'B': ('11110','10001','10001','11110','10001','10001','11110'),
    'D': ('11110','10001','10001','10001','10001','10001','11110'),
    'E': ('11111','10000','10000','11110','10000','10000','11111'),
    'G': ('01111','10000','10000','10111','10001','10001','01111'),
    'I': ('11111','00100','00100','00100','00100','00100','11111'),
    'L': ('10000','10000','10000','10000','10000','10000','11111'),
    'N': ('10001','11001','10101','10011','10001','10001','10001'),
    'R': ('11110','10001','10001','11110','10100','10010','10001'),
    'S': ('01111','10000','10000','01110','00001','00001','11110'),
    'Y': ('10001','10001','01010','00100','00100','00100','00100'),
    ' ': ('00000',)*7,
}


def text(draw, word, cx, y, scale, color):
    x = cx - ((len(word)*6-1)*scale)//2
    for char in word:
        for row, bits in enumerate(GLYPHS[char]):
            for col, bit in enumerate(bits):
                if bit == '1':
                    px, py = x+col*scale, y+row*scale
                    draw.rectangle((px+1,py+1,px+scale,py+scale), fill='#101923')
                    draw.rectangle((px,py,px+scale-1,py+scale-1), fill=color)
        x += 6*scale


def sigil(draw, cx, y):
    draw.polygon([(cx,y),(cx+8,y+12),(cx,y+24),(cx-8,y+12)], fill='#CDA660')
    draw.polygon([(cx,y+3),(cx+5,y+12),(cx,y+21),(cx-5,y+12)], fill='#254556')
    draw.polygon([(cx,y+5),(cx+3,y+12),(cx,y+18),(cx-3,y+12)], fill='#79D6CD')


def generate(path):
    atlas = Image.new('RGBA',(512,256))
    d = ImageDraw.Draw(atlas)
    # Portrait frame 139x100, landscape frame 240x57. Glow frames intentionally
    # transparent until the artistic milestone; the existing flame VFX remain.
    sigil(d,69,6)
    text(d,'LES',69,34,2,'#D6BD89')
    text(d,'GARDIENS',69,49,2,'#F1DFC0')
    text(d,'DES ABYSSES',69,65,2,'#79D6CD')
    text(d,'LES GARDIENS',120,108,2,'#F1DFC0')
    text(d,'DES ABYSSES',120,127,2,'#79D6CD')
    path.parent.mkdir(parents=True,exist_ok=True)
    atlas.save(path)


if __name__ == '__main__':
    root = Path(__file__).resolve().parents[2]
    generate(root/'core/src/main/assets/interfaces/abyss_banners.png')
