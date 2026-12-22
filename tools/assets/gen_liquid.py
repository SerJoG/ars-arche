# Generates an element's 16x320 (20 frames) animated liquid shown inside its jar. Usage: gen_liquid.py <element> <out.png>
# Needs <out.png>.mcmeta with {"animation": {"frametime": 3}} next to it.
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import AIR, DARK, EARTH, FIRE, GLOW, STORM, write_png

def ramp(colors, k):  # k in 0..1 across the colour ramp
    i = min(len(colors) - 2, int(k * (len(colors) - 1))); f = k * (len(colors) - 1) - i
    return tuple(int(colors[i][c] + (colors[i + 1][c] - colors[i][c]) * f) for c in range(3))

COLOUR = {
    'water': lambda k: (int(20 + 40 * k), int(90 + 90 * k), int(170 + 70 * k)),
    'fire': lambda k: ramp(FIRE[1:], k),   # lava: deep red to cream, slower churn below
    'earth': lambda k: ramp(EARTH[:5], k),  # living green, without the near-white top
    'light': lambda k: ramp(GLOW, k),      # warm glowing gold to cream
    'darkness': lambda k: ramp(DARK, k ** 3),  # mostly blue-black, rare cyan glints like sculk
    'lightning': lambda k: ramp(STORM, k ** 2),  # violet charge with white-hot arcs
    'wind': lambda k: ramp(AIR, k),  # pale mint-white swirls
}
GAPS = {'wind': 0.05}  # see-through liquids: where the swirl is below this, the pixel is empty (cutout, no blending)
element, out = sys.argv[1], sys.argv[2]
W, F = 16, 20
px = []
for f in range(F):
    t = f / F * 2 * math.pi
    for y in range(W):
        row = []
        for x in range(W):
            v = (math.sin(x * 0.7 + t) + math.sin(y * 0.6 - t) + math.sin((x + y) * 0.45 + 2 * t)) / 3  # -1..1
            row.append((0, 0, 0, 0) if v < GAPS.get(element, -2) else COLOUR[element]((v + 1) / 2) + (255,))
        px.append(row)
write_png(out, px)
