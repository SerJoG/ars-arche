# Generates an element's jar: one texture sheet (64x64 unless the design needs more) where every face has its own area, painted with the shared
# Ars-style painters (paint.py), plus 12 fill-level block models. Each element has its own design below.
# Usage: gen_jar.py <element> <assets/ars_arche>
import json, os, sys
ELEMENT, A = sys.argv[1], sys.argv[2]

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import PAINTERS, write_png

DESIGNS = {
    # Rounded glass flask: liquid fills the body.
    'water': {
        'parts': [  # (from, to, material)
            ([2, 0, 2], [14, 1.5, 14], 'purple'),          # base
            ([2.5, 1.5, 2.5], [13.5, 2, 13.5], 'gold'),    # band
            ([3, 2, 3], [13, 10, 13], 'glass'),            # body
            ([4, 10, 4], [12, 11.5, 12], 'glass'),         # shoulders
            ([6, 11.5, 6], [10, 13, 10], 'glass'),         # neck
            ([5.5, 12.5, 5.5], [10.5, 13, 10.5], 'gold'),  # collar
            ([6.5, 13, 6.5], [9.5, 15.5, 9.5], 'purple'),  # stopper
        ],
        'liquid': ([3.5, 3.5], [12.5, 12.5], 2, 9.5),     # x/z min, x/z max, bottom y, full y
    },
    # Lantern: slim base, glass cage with thin gold corner posts, tiered cap and a carrying handle on top.
    'fire': {
        'parts': [
            ([4, 0, 4], [12, 1, 12], 'purple'),            # base
            ([5, 1, 5], [11, 10, 11], 'glass'),            # cage
            ([4.5, 1, 4.5], [5.5, 10, 5.5], 'gold'),       # corner posts
            ([10.5, 1, 4.5], [11.5, 10, 5.5], 'gold'),
            ([4.5, 1, 10.5], [5.5, 10, 11.5], 'gold'),
            ([10.5, 1, 10.5], [11.5, 10, 11.5], 'gold'),
            ([4, 10, 4], [12, 11, 12], 'purple'),          # cap, three tiers
            ([5, 11, 5], [11, 12, 11], 'gold'),
            ([6, 12, 6], [10, 13, 10], 'purple'),
            ([6.5, 13, 7.5], [7.5, 15, 8.5], 'gold'),      # handle
            ([8.5, 13, 7.5], [9.5, 15, 8.5], 'gold'),
            ([6.5, 15, 7.5], [9.5, 16, 8.5], 'gold'),
        ],
        'liquid': ([5.5, 5.5], [10.5, 10.5], 1, 9.5),
    },
    # Hourglass: purple plates held by two gold side rods, two glass bulbs joined by a neck; Earth Source builds up in
    # the lower bulb, with a thin trickle through the neck while it isn't full. Gold rims face the glass.
    'earth': {
        'parts': [
            ([2.5, 0, 2.5], [13.5, 1.5, 13.5], 'purple'),  # bottom plate
            ([3, 1.5, 3], [13, 2, 13], 'gold'),            # bottom rim
            ([3.5, 2, 3.5], [12.5, 7, 12.5], 'glass'),     # lower bulb
            ([5, 7, 5], [11, 8, 11], 'glass'),             # taper
            ([7, 8, 7], [9, 9, 9], 'glass'),               # neck
            ([5, 9, 5], [11, 10, 11], 'glass'),            # taper
            ([3.5, 10, 3.5], [12.5, 13, 12.5], 'glass'),   # upper bulb
            ([3, 13, 3], [13, 13.5, 13], 'gold'),          # top rim
            ([2.5, 13.5, 2.5], [13.5, 15, 13.5], 'purple'),# top plate
            ([1.5, 0.5, 7], [2.5, 14, 9], 'gold'),         # side rods
            ([13.5, 0.5, 7], [14.5, 14, 9], 'gold'),
        ],
        'liquid': ([4, 4], [12, 12], 2, 7),
        'trickle': ([7.5, 7.5], [8.5, 8.5], 13),         # stream from the upper bulb, shown while not full
        # Creative jar: everything filled, not just the lower bulb.
        'creative_liquid': [([4, 2, 4], [12, 7, 12]), ([5.5, 7, 5.5], [10.5, 8, 10.5]), ([7.5, 8, 7.5], [8.5, 9, 8.5]),
                            ([5.5, 9, 5.5], [10.5, 10, 10.5]), ([4, 10, 4], [12, 13, 12])],
        'size': 128,
    },
    # Orb on a stand: purple pedestal, gold stem and cradle ring, a large stepped glass orb, gold cap and spire.
    'light': {
        'parts': [
            ([4, 0, 4], [12, 1.5, 12], 'purple'),         # pedestal
            ([6.5, 1.5, 6.5], [9.5, 3, 9.5], 'gold'),     # stem
            ([3, 3, 3], [13, 3.5, 13], 'gold'),           # cradle ring
            ([3.5, 3.5, 3.5], [12.5, 4.5, 12.5], 'glass'),# orb, bottom to top
            ([2.5, 4.5, 2.5], [13.5, 11.5, 13.5], 'glass'),
            ([3.5, 11.5, 3.5], [12.5, 12.5, 12.5], 'glass'),
            ([5, 12.5, 5], [11, 13, 11], 'glass'),
            ([6.5, 13, 6.5], [9.5, 13.5, 9.5], 'gold'),   # cap
            ([7.5, 13.5, 7.5], [8.5, 16, 8.5], 'gold'),   # spire
        ],
        'liquid': ([3, 3], [13, 13], 4.5, 11.5),
        'creative_liquid': [([4, 3.5, 4], [12, 4.5, 12]), ([3, 4.5, 3], [13, 11.5, 13]), ([4, 11.5, 4], [12, 12.5, 12]), ([5.5, 12.5, 5.5], [10.5, 13, 10.5])],
        'size': 128,
    },
    # Caged vial: purple base with gold trim, a tall glass prism held by four gold bars, purple lid, gold crescent finial.
    'darkness': {
        'parts': [
            ([3, 0, 3], [13, 2, 13], 'purple'),           # base
            ([3.5, 2, 3.5], [12.5, 2.5, 12.5], 'gold'),   # trim
            ([4.5, 2.5, 4.5], [11.5, 13, 11.5], 'glass'), # vial
            ([4, 2.5, 4], [5, 13, 5], 'gold'),            # cage bars
            ([11, 2.5, 4], [12, 13, 5], 'gold'),
            ([4, 2.5, 11], [5, 13, 12], 'gold'),
            ([11, 2.5, 11], [12, 13, 12], 'gold'),
            ([4, 13, 4], [12, 14, 12], 'purple'),         # lid
            ([7.5, 14, 7.5], [8.5, 14.5, 8.5], 'gold'),   # crescent: stem, bowl, horns
            ([5.5, 14.5, 7.5], [10.5, 15.5, 8.5], 'gold'),
            ([5.5, 15.5, 7.5], [6.5, 16, 8.5], 'gold'),
            ([9.5, 15.5, 7.5], [10.5, 16, 8.5], 'gold'),
        ],
        'liquid': ([5, 5], [11, 11], 2.5, 13),
        'creative_liquid': [([5, 2.5, 5], [11, 13, 11])],
        'size': 128,
    },
    # Tesla coil: purple base with gold trim, a glass column wound with two gold coils, purple lid, gold rod and
    # a gold discharge sphere on top.
    'lightning': {
        'parts': [
            ([3, 0, 3], [13, 2, 13], 'purple'),           # base
            ([3.5, 2, 3.5], [12.5, 2.5, 12.5], 'gold'),   # trim
            ([4.5, 2.5, 4.5], [11.5, 12, 11.5], 'glass'), # column
            ([4, 5, 4], [12, 6, 12], 'gold'),             # coils
            ([4, 8.5, 4], [12, 9.5, 12], 'gold'),
            ([4, 12, 4], [12, 13, 12], 'purple'),         # lid
            ([7.5, 13, 7.5], [8.5, 14, 8.5], 'gold'),     # rod
            ([6.5, 14, 6.5], [9.5, 16, 9.5], 'gold'),     # sphere, rounded by a wider middle
            ([6, 14.5, 6], [10, 15.5, 10], 'gold'),
        ],
        'liquid': ([5, 5], [11, 11], 2.5, 12),
        'creative_liquid': [([5, 2.5, 5], [11, 12, 11])],
        'size': 128,
    },
    # Weathervane drum: purple base with gold trim, a wide glass drum with a gold rim, a stepped purple roof, and a
    # gold weathervane (pole, arrow, tail fin) on top.
    'wind': {
        'parts': [
            ([2.5, 0, 2.5], [13.5, 1.5, 13.5], 'purple'),  # base
            ([3, 1.5, 3], [13, 2, 13], 'gold'),            # trim
            ([3, 2, 3], [13, 10, 13], 'glass'),            # drum
            ([2.5, 10, 2.5], [13.5, 11, 13.5], 'gold'),    # rim
            ([4, 11, 4], [12, 12, 12], 'purple'),          # roof
            ([5.5, 12, 5.5], [10.5, 13, 10.5], 'purple'),
            ([7.5, 13, 7.5], [8.5, 15, 8.5], 'gold'),      # weathervane: pole, shaft, head, fin
            ([5, 14.5, 7.75], [11, 15, 8.25], 'gold'),
            ([10.5, 14, 7.5], [12, 15.5, 8.5], 'gold'),
            ([4, 14.5, 7.5], [5, 16, 8.5], 'gold'),
        ],
        'liquid': ([3.5, 3.5], [12.5, 12.5], 2, 10),
        'creative_liquid': [([3.5, 2, 3.5], [12.5, 10, 12.5])],
        'size': 128,
    },
}
PARTS = DESIGNS[ELEMENT]['parts']
SIZE = DESIGNS[ELEMENT].get('size', 64)  # texture sheet size; big designs need more room
UV = 16 / SIZE  # model UV units per texel
def face_dims(frm, to, face):
    dx, dy, dz = (to[i] - frm[i] for i in range(3))
    return {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}[face]

sheet = [[(0, 0, 0, 0)] * SIZE for _ in range(SIZE)]
cx = cy = row_h = 0
elements = []
for frm, to, mat in PARTS:
    faces = {}
    for face in ('up', 'north', 'east', 'south', 'west', 'down'):
        fw, fh = face_dims(frm, to, face)
        w, h = max(1, round(fw)), max(1, round(fh))
        if cx + w > SIZE: cx, cy, row_h = 0, cy + row_h, 0
        assert cy + h <= SIZE, 'texture sheet full'
        for y in range(h):
            for x in range(w):
                sheet[cy + y][cx + x] = PAINTERS[mat](x, y, w, h, face)
        faces[face] = {'texture': '#sheet', 'uv': [cx * UV, cy * UV, (cx + w) * UV, (cy + h) * UV]}
        cx += w; row_h = max(row_h, h)
    elements.append({'from': frm, 'to': to, 'faces': faces})

T = os.path.join(A, 'textures/block'); os.makedirs(T, exist_ok=True)
write_png(os.path.join(T, f'{ELEMENT}_jar.png'), sheet)

(lx0, lz0), (lx1, lz1), BOTTOM, FULL = DESIGNS[ELEMENT]['liquid']
def liquid(top):
    faces = {f: {'texture': '#liquid'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
    return {'from': [lx0, BOTTOM, lz0], 'to': [lx1, top, lz1], 'faces': faces}

M = os.path.join(A, f'models/block/{ELEMENT}_jar'); os.makedirs(M, exist_ok=True)
for f in os.listdir(M): os.remove(os.path.join(M, f))
textures = {'sheet': f'ars_arche:block/{ELEMENT}_jar', 'liquid': f'ars_arche:block/{ELEMENT}_source_still', 'particle': f'ars_arche:block/{ELEMENT}_jar'}
names = ['0', '_sliver'] + [str(i) for i in range(10, 101, 10)]
for level, name in enumerate(names):
    els = list(elements)
    if level > 0:
        top = BOTTOM + 0.5 if level == 1 else BOTTOM + (FULL - BOTTOM) * (level - 1) / 10
        els.insert(2, liquid(top))
        if 'trickle' in DESIGNS[ELEMENT] and level < len(names) - 1:
            (tx0, tz0), (tx1, tz1), ttop = DESIGNS[ELEMENT]['trickle']
            els.insert(3, {'from': [tx0, top, tz0], 'to': [tx1, ttop, tz1], 'faces': {f: {'texture': '#liquid'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}})
    model = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'texture_size': [SIZE, SIZE], 'textures': textures, 'elements': els}
    open(os.path.join(M, f'{ELEMENT}_jar{name}.json'), 'w').write(json.dumps(model, indent=2) + '\n')
# Blockstate (fill=0..11 -> the models above) and item model (the empty jar).
os.makedirs(os.path.join(A, 'blockstates'), exist_ok=True)
open(os.path.join(A, f'blockstates/{ELEMENT}_jar.json'), 'w').write(json.dumps(
    {'variants': {f'fill={i}': {'model': f'ars_arche:block/{ELEMENT}_jar/{ELEMENT}_jar{n}'} for i, n in enumerate(names)}}, indent=2) + '\n')
os.makedirs(os.path.join(A, 'models/item'), exist_ok=True)
open(os.path.join(A, f'models/item/{ELEMENT}_jar.json'), 'w').write(json.dumps({'parent': f'ars_arche:block/{ELEMENT}_jar/{ELEMENT}_jar0'}, indent=2) + '\n')
# Creative jar: always full, so every state and the item use the full model, or a completely filled one if the design
# has its own (e.g. the hourglass, whose "full" only fills the lower bulb).
full = f'ars_arche:block/{ELEMENT}_jar/{ELEMENT}_jar100'
if 'creative_liquid' in DESIGNS[ELEMENT]:
    els = list(elements)
    for i, (frm, to) in enumerate(DESIGNS[ELEMENT]['creative_liquid']):
        els.insert(2 + i, {'from': frm, 'to': to, 'faces': {f: {'texture': '#liquid'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}})
    model = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'texture_size': [SIZE, SIZE], 'textures': textures, 'elements': els}
    open(os.path.join(M, f'creative_{ELEMENT}_jar.json'), 'w').write(json.dumps(model, indent=2) + '\n')
    full = f'ars_arche:block/{ELEMENT}_jar/creative_{ELEMENT}_jar'
open(os.path.join(A, f'blockstates/creative_{ELEMENT}_jar.json'), 'w').write(json.dumps(
    {'variants': {f'fill={i}': {'model': full} for i in range(len(names))}}, indent=2) + '\n')
open(os.path.join(A, f'models/item/creative_{ELEMENT}_jar.json'), 'w').write(json.dumps({'parent': full}, indent=2) + '\n')
print('ok', cy + row_h, 'rows used')
