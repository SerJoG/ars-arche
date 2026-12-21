# Generates the Water Jar (a rounded glass flask): one 64x64 texture sheet where every face has its own area,
# painted with the shared Ars-style painters (paint.py), plus 12 fill-level block models.
# Usage: gen_water_jar.py <assets/ars_arche>
import json, os, sys
A = sys.argv[1]
SIZE = 64
UV = 16 / SIZE  # model UV units per texel

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import PAINTERS, write_png

PARTS = [  # (from, to, material)
    ([2, 0, 2], [14, 1.5, 14], 'purple'),        # base
    ([2.5, 1.5, 2.5], [13.5, 2, 13.5], 'gold'), # band
    ([3, 2, 3], [13, 10, 13], 'glass'),        # body
    ([4, 10, 4], [12, 11.5, 12], 'glass'),     # shoulders
    ([6, 11.5, 6], [10, 13, 10], 'glass'),     # neck
    ([5.5, 12.5, 5.5], [10.5, 13, 10.5], 'gold'),# collar
    ([6.5, 13, 6.5], [9.5, 15.5, 9.5], 'purple'),  # stopper
]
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
for old in ('water_jar_glass.png', 'water_jar_wood.png', 'water_jar_gold.png'):
    if os.path.exists(os.path.join(T, old)): os.remove(os.path.join(T, old))
write_png(os.path.join(T, 'water_jar.png'), sheet)

def liquid(top):
    faces = {f: {'texture': '#liquid'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
    return {'from': [3.5, 2, 3.5], 'to': [12.5, top, 12.5], 'faces': faces}

M = os.path.join(A, 'models/block/water_jar'); os.makedirs(M, exist_ok=True)
for f in os.listdir(M): os.remove(os.path.join(M, f))
textures = {'sheet': 'ars_arche:block/water_jar', 'liquid': 'ars_arche:block/water_source_still', 'particle': 'ars_arche:block/water_jar'}
names = ['0', '_sliver'] + [str(i) for i in range(10, 101, 10)]
for level, name in enumerate(names):
    els = list(elements)
    if level > 0:
        els.insert(2, liquid(2.5 if level == 1 else 2 + 7.5 * (level - 1) / 10))  # fills the body from y=2 to 9.5
    model = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'texture_size': [SIZE, SIZE], 'textures': textures, 'elements': els}
    open(os.path.join(M, f'water_jar{name}.json'), 'w').write(json.dumps(model, indent=2) + '\n')
print('ok', cy + row_h, 'rows used')
