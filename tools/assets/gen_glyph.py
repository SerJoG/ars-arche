# Draws the Water Siphon's water-drop symbol onto the glyph frame from the Ars Nouveau example addon
# (glyph_frame_component.png, Unlicense / public domain). Usage: gen_glyph.py <out.png>
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import write_png
from pngread import read
img = [list(r) for r in read(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'glyph_frame_component.png'))]
DROP = [  # 10x11 drop, k=outline, d=dark, m=mid, l=light
    "....kk....",
    "...kmmk...",
    "...kmmk...",
    "..kmmmmk..",
    "..kmlmmk..",
    ".kmllmmmk.",
    ".kmlmmmdk.",
    ".kmmmmmdk.",
    ".kdmmmddk.",
    "..kdddk...",
    "...kkk....",
]
C = {'k': (18, 40, 92), 'd': (30, 84, 168), 'm': (52, 128, 210), 'l': (150, 210, 245)}
for y, row in enumerate(DROP):
    for x, ch in enumerate(row):
        if ch != '.': img[3 + y][3 + x] = C[ch] + (255,)
write_png(sys.argv[1], img)
