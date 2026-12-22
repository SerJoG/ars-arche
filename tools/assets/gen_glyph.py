# Draws an element's siphon glyph symbol onto the glyph frame from the Ars Nouveau example addon
# (glyph_frame_component.png, Unlicense / public domain). Usage: gen_glyph.py <element> <out.png>
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import write_png
from pngread import read

SYMBOLS = {
    'water': ([  # drop; k=outline, d=dark, m=mid, l=light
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
    ], {'k': (18, 40, 92), 'd': (30, 84, 168), 'm': (52, 128, 210), 'l': (150, 210, 245)}),
    'fire': ([  # flame; k=outline, m=red, l=orange, o=cream core (Ars fire essence tones)
        ".....k....",
        "....kmk...",
        "....kmk.k.",
        "...kmlmkmk",
        "..kmmlmmk.",
        "..kmlllmk.",
        ".kmllollmk",
        ".kmlloolmk",
        ".kmlloolmk",
        "..kmllllk.",
        "...kkkkk..",
    ], {'k': (114, 3, 50), 'm': (191, 19, 40), 'l': (235, 137, 95), 'o': (255, 248, 209)}),
    'earth': ([  # moss-capped boulder; k=outline, g=moss, l=light moss, s=stone, d=dark stone (Ars earth essence greens)
        "..........",
        "...kkkk...",
        "..kglggk..",
        ".kgllgggk.",
        ".kggggggk.",
        "kssgsgsssk",
        "ksssssssdk",
        "ksssdsssdk",
        "kdsssssddk",
        ".kddddddk.",
        "..kkkkkk..",
    ], {'k': (8, 90, 58), 'g': (23, 171, 50), 'l': (122, 229, 76), 's': (120, 112, 104), 'd': (84, 78, 72)}),
    'light': ([  # radiant star; k=outline (Ars dark gold), l=pale glow, w=white core (Ars gold and glowstone tones)
        "....kk....",
        "....kk....",
        ".k.kllk.k.",
        "..klwwlk..",
        "kklwwwwlkk",
        "kklwwwwlkk",
        "..klwwlk..",
        ".k.kllk.k.",
        "....kk....",
        "....kk....",
        "..........",
    ], {'k': (166, 116, 22), 'l': (255, 236, 140), 'w': (255, 253, 230)}),
    'darkness': ([  # eclipse: dark disc with a cyan sculk rim lit on one side; k=outline, d=dark, m=mid, c=cyan glint
        "...kkkk...",
        "..kccddk..",
        ".kcdddddk.",
        "kcddmmdddk",
        "kcdmddmddk",
        "kcdmddmddk",
        "kcddmmdddk",
        ".kcdddddk.",
        "..kccddk..",
        "...kkkk...",
        "..........",
    ], {'k': (5, 22, 30), 'd': (13, 62, 72), 'm': (20, 92, 104), 'c': (80, 230, 235)}),
    'lightning': ([  # zigzag bolt; k=outline, v=violet, w=white-hot core
        ".....kkkk.",
        "....kvwvk.",
        "...kvwvk..",
        "..kvwvkkk.",
        ".kvwwwwvk.",
        ".kkkkvwvk.",
        "....kvwk..",
        "...kvwk...",
        "..kvwk....",
        "..kwk.....",
        "..kk......",
    ], {'k': (72, 52, 150), 'v': (190, 170, 255), 'w': (255, 255, 255)}),
}
element, out = sys.argv[1], sys.argv[2]
img = [list(r) for r in read(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'glyph_frame_component.png'))]
shape, colours = SYMBOLS[element]
for y, row in enumerate(shape):
    for x, ch in enumerate(row):
        if ch != '.': img[3 + y][3 + x] = colours[ch] + (255,)
write_png(out, img)
