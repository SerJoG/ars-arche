# Draws an Ars Arche spell school's icons: the 10x10 documentation icon (ars_arche:textures/gui/school/<school>.png)
# and the 16x16 tooltip icon Ars looks up by school id (ars_nouveau:textures/gui/schools/<school>_tooltip.png, a new
# file, nothing of Ars's is replaced). Flat one-colour symbols like Ars's own school icons.
# Usage: gen_school.py <school> <assets/ars_arche> <assets/ars_nouveau>
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import write_png

SYMBOLS = {
    'darkness': ([  # crescent moon and a star
        "..kkkk....",
        ".kkk......",
        "kkk.....k.",
        "kk.....kkk",
        "kk......k.",
        "kk........",
        "kkk.......",
        ".kkk......",
        "..kkkk....",
        "..........",
    ], (160, 120, 240)),
}
school, ours, ars = sys.argv[1], sys.argv[2], sys.argv[3]
shape, colour = SYMBOLS[school]

def icon(size, offset):
    px = [[(0, 0, 0, 0)] * size for _ in range(size)]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch != '.': px[offset + y][offset + x] = colour + (255,)
    return px

for path, px in ((os.path.join(ours, f'textures/gui/school/{school}.png'), icon(10, 0)),
                 (os.path.join(ars, f'textures/gui/schools/{school}_tooltip.png'), icon(16, 3))):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    write_png(path, px)
