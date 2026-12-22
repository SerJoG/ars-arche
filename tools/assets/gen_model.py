# Generates an element block with its own model (e.g. the Fire Sourcelink brazier): one 128x128 texture sheet where
# every face has its own area, painted with the shared Ars-style painters (paint.py), plus the block model,
# blockstate and item model. Parts with an external texture (e.g. an animated liquid) aren't painted. A part with a 4th
# value (a group, e.g. 'ring') goes to its own model <design>_<group> instead of the block model, for a renderer to
# animate; the item model still shows every part.
# Usage: gen_model.py <design> <assets/ars_arche>
import json, os, sys
DESIGN, A = sys.argv[1], sys.argv[2]
SIZE = 128
UV = 16 / SIZE  # model UV units per texel
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import PAINTERS, write_png

DESIGNS = {
    # Brazier: foot and stem, a wide bowl with a gold rim, a lava pool with a fountain and droplets, four curling claws.
    'fire_sourcelink': {
        'textures': {'core': 'ars_arche:block/fire_source_still'},
        'parts': [  # (from, to, painter or '#texture')
            ([3, 0, 3], [13, 2, 13], 'purple'),          # foot
            ([3.5, 2, 3.5], [12.5, 2.5, 12.5], 'gold'),  # foot trim
            ([5.5, 2.5, 5.5], [10.5, 6.5, 10.5], 'purple'), # stem
            ([2, 6.5, 2], [14, 7.5, 14], 'gold'),        # bowl bottom
            ([1.5, 7.5, 1.5], [14.5, 11, 2.5], 'purple'),   # bowl walls
            ([1.5, 7.5, 13.5], [14.5, 11, 14.5], 'purple'),
            ([1.5, 7.5, 2.5], [2.5, 11, 13.5], 'purple'),
            ([13.5, 7.5, 2.5], [14.5, 11, 13.5], 'purple'),
            ([1, 11, 1], [15, 12, 2], 'gold'),           # rim
            ([1, 11, 14], [15, 12, 15], 'gold'),
            ([1, 11, 2], [2, 12, 14], 'gold'),
            ([14, 11, 2], [15, 12, 14], 'gold'),
            ([2.5, 7.5, 2.5], [13.5, 10.5, 13.5], '#core'),  # lava pool
            ([5, 10.5, 5], [11, 12.5, 11], '#core'),         # fountain: plume, column, tip
            ([6.5, 12.5, 6.5], [9.5, 15, 9.5], '#core'),
            ([7.25, 15, 7.25], [8.75, 17.5, 8.75], '#core'),
            ([4, 12, 7.5], [5, 13, 8.5], '#core'),           # droplets
            ([11, 13, 7.5], [12, 14, 8.5], '#core'),
            ([7.5, 13.5, 4], [8.5, 14.5, 5], '#core'),
            ([7.5, 12.5, 11], [8.5, 13.5, 12], '#core'),
            # claws: three steps curling in toward the fire
            ([1, 12, 1], [2.5, 14, 2.5], 'gold'),
            ([1.5, 14, 1.5], [3, 15.5, 3], 'gold'),
            ([2, 15.5, 2], [3.5, 16.5, 3.5], 'gold'),
            ([13.5, 12, 1], [15, 14, 2.5], 'gold'),
            ([13, 14, 1.5], [14.5, 15.5, 3], 'gold'),
            ([12.5, 15.5, 2], [14, 16.5, 3.5], 'gold'),
            ([1, 12, 13.5], [2.5, 14, 15], 'gold'),
            ([1.5, 14, 13], [3, 15.5, 14.5], 'gold'),
            ([2, 15.5, 12.5], [3.5, 16.5, 14], 'gold'),
            ([13.5, 12, 13.5], [15, 14, 15], 'gold'),
            ([13, 14, 13], [14.5, 15.5, 14.5], 'gold'),
            ([12.5, 15.5, 12.5], [14, 16.5, 14], 'gold'),
        ],
    },
    # Standing stones: a purple base topped with living moss, three purple stones of different heights with gold bands
    # and caps, and a floating Earth core between them.
    'earth_sourcelink': {
        'textures': {'core': 'ars_arche:block/earth_source_still'},
        'parts': [
            ([1, 0, 1], [15, 2, 15], 'purple'),               # base
            ([1.5, 2, 1.5], [14.5, 2.5, 14.5], '#core'),      # moss
            ([2.5, 2.5, 2.5], [5.5, 13, 5.5], 'purple'),      # stones
            ([10.5, 2.5, 3], [13.5, 11, 6], 'purple'),
            ([6, 2.5, 10.5], [10, 14.5, 13.5], 'purple'),
            ([2.25, 7, 2.25], [5.75, 7.5, 5.75], 'gold'),     # bands
            ([10.25, 6, 2.75], [13.75, 6.5, 6.25], 'gold'),
            ([5.75, 8, 10.25], [10.25, 8.5, 13.75], 'gold'),
            ([2, 13, 2], [6, 13.5, 6], 'gold'),               # caps
            ([10, 11, 2.5], [14, 11.5, 6.5], 'gold'),
            ([5.5, 14.5, 10], [10.5, 15, 14], 'gold'),
            ([6.5, 6, 5.5], [9.5, 9, 8.5], '#core'),          # floating core
        ],
    },
    # Shrine: a purple base with gold trim and a dais, four purple columns with gold capitals holding a gold ring,
    # and a floating star of Light at the centre.
    'light_sourcelink': {
        'textures': {'core': 'ars_arche:block/light_source_still'},
        'parts': [
            ([1, 0, 1], [15, 2, 15], 'purple'),               # base
            ([1.5, 2, 1.5], [14.5, 2.5, 14.5], 'gold'),       # trim
            ([4, 2.5, 4], [12, 4, 12], 'purple'),             # dais
            ([2, 2.5, 2], [4, 12, 4], 'purple'),              # columns
            ([12, 2.5, 2], [14, 12, 4], 'purple'),
            ([2, 2.5, 12], [4, 12, 14], 'purple'),
            ([12, 2.5, 12], [14, 12, 14], 'purple'),
            ([1.5, 12, 1.5], [4.5, 13, 4.5], 'gold'),         # capitals
            ([11.5, 12, 1.5], [14.5, 13, 4.5], 'gold'),
            ([1.5, 12, 11.5], [4.5, 13, 14.5], 'gold'),
            ([11.5, 12, 11.5], [14.5, 13, 14.5], 'gold'),
            ([1.5, 13, 1.5], [14.5, 14, 2.5], 'gold'),        # ring
            ([1.5, 13, 13.5], [14.5, 14, 14.5], 'gold'),
            ([1.5, 13, 2.5], [2.5, 14, 13.5], 'gold'),
            ([13.5, 13, 2.5], [14.5, 14, 13.5], 'gold'),
            ([6, 6.5, 6], [10, 10.5, 10], '#core'),           # star: body and six points
            ([7, 10.5, 7], [9, 12, 9], '#core'),
            ([7, 5, 7], [9, 6.5, 9], '#core'),
            ([4.5, 7.5, 7], [6, 9.5, 9], '#core'),
            ([10, 7.5, 7], [11.5, 9.5, 9], '#core'),
            ([7, 7.5, 4.5], [9, 9.5, 6], '#core'),
            ([7, 7.5, 10], [9, 9.5, 11.5], '#core'),
        ],
    },
    # Eclipse: a purple base with gold trim, a short pillar and gold cradle, a standing gold ring, and a dark core
    # of Darkness Source hanging inside it. Ring and core spin (own models, drawn by SpinningPartsRenderer).
    'darkness_sourcelink': {
        'textures': {'core': 'ars_arche:block/darkness_source_still'},
        'parts': [
            ([2, 0, 2], [14, 2, 14], 'purple'),               # base
            ([2.5, 2, 2.5], [13.5, 2.5, 13.5], 'gold'),       # trim
            ([6, 2.5, 6], [10, 6, 10], 'purple'),             # pillar
            ([5, 6, 5], [11, 7, 11], 'gold'),                 # cradle
            ([4, 7, 7], [12, 8, 9], 'gold', 'ring'),                  # ring: bottom, top, sides, corners
            ([4, 15, 7], [12, 16, 9], 'gold', 'ring'),
            ([2.5, 9, 7], [3.5, 14, 9], 'gold', 'ring'),
            ([12.5, 9, 7], [13.5, 14, 9], 'gold', 'ring'),
            ([3, 8, 7], [4, 9, 9], 'gold', 'ring'),
            ([12, 8, 7], [13, 9, 9], 'gold', 'ring'),
            ([3, 14, 7], [4, 15, 9], 'gold', 'ring'),
            ([12, 14, 7], [13, 15, 9], 'gold', 'ring'),
            ([5.5, 9, 5.5], [10.5, 13, 10.5], '#core', 'core'),       # core, rounded by a taller inner block
            ([6.5, 8.5, 6.5], [9.5, 13.5, 9.5], '#core', 'core'),
        ],
    },
    # Storm pylon: a purple base with gold trim, a purple plinth, a glowing cell of Lightning Source framed by gold
    # posts, a purple cap, and a gold forked conductor on top.
    'lightning_sourcelink': {
        'textures': {'core': 'ars_arche:block/lightning_source_still'},
        'parts': [
            ([2, 0, 2], [14, 2, 14], 'purple'),               # base
            ([2.5, 2, 2.5], [13.5, 2.5, 13.5], 'gold'),       # trim
            ([4, 2.5, 4], [12, 6.5, 12], 'purple'),           # plinth
            ([5, 6.5, 5], [11, 10.5, 11], '#core'),           # charged cell
            ([4.5, 6.5, 4.5], [5.5, 10.5, 5.5], 'gold'),      # posts
            ([10.5, 6.5, 4.5], [11.5, 10.5, 5.5], 'gold'),
            ([4.5, 6.5, 10.5], [5.5, 10.5, 11.5], 'gold'),
            ([10.5, 6.5, 10.5], [11.5, 10.5, 11.5], 'gold'),
            ([5.5, 10.5, 5.5], [10.5, 12.5, 10.5], 'purple'), # cap
            ([6, 12.5, 7.5], [10, 13.5, 8.5], 'gold'),        # conductor: crossbar, prongs, spike
            ([6, 13.5, 7.5], [7, 15.5, 8.5], 'gold'),
            ([9, 13.5, 7.5], [10, 15.5, 8.5], 'gold'),
            ([7.5, 13.5, 7.5], [8.5, 16, 8.5], 'gold'),
        ],
    },
}

def face_dims(frm, to, face):
    dx, dy, dz = (to[i] - frm[i] for i in range(3))
    return {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}[face]

design = DESIGNS[DESIGN]
sheet = [[(0, 0, 0, 0)] * SIZE for _ in range(SIZE)]
cx = cy = row_h = 0
elements, groups = [], {}
for frm, to, mat, *group in design['parts']:
    faces = {}
    for face in ('up', 'north', 'east', 'south', 'west', 'down'):
        if mat.startswith('#'):
            # Explicit UVs so stacked parts (e.g. a fountain reaching above the block) continue the texture
            # instead of being cut off at y=16: v runs from TOP down, u follows x or z.
            TOP = 18
            if face in ('up', 'down'):
                uv = [frm[0], frm[2], to[0], to[2]]
            else:
                a0, a1 = (frm[0], to[0]) if face in ('north', 'south') else (frm[2], to[2])
                uv = [a0, max(0, TOP - to[1]), a1, min(16, TOP - frm[1])]
            faces[face] = {'texture': mat, 'uv': uv}
            continue
        fw, fh = face_dims(frm, to, face)
        w, h = max(1, round(fw)), max(1, round(fh))
        if cx + w > SIZE: cx, cy, row_h = 0, cy + row_h, 0
        assert cy + h <= SIZE, 'texture sheet full'
        for y in range(h):
            for x in range(w):
                sheet[cy + y][cx + x] = PAINTERS[mat](x, y, w, h, face)
        faces[face] = {'texture': '#sheet', 'uv': [cx * UV, cy * UV, (cx + w) * UV, (cy + h) * UV]}
        cx += w; row_h = max(row_h, h)
    (groups.setdefault(group[0], []) if group else elements).append({'from': frm, 'to': to, 'faces': faces})

os.makedirs(os.path.join(A, 'textures/block'), exist_ok=True)
write_png(os.path.join(A, f'textures/block/{DESIGN}.png'), sheet)
textures = {'sheet': f'ars_arche:block/{DESIGN}', 'particle': f'ars_arche:block/{DESIGN}', **design['textures']}
def model(els):
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'texture_size': [SIZE, SIZE], 'textures': textures, 'elements': els}
files = [(f'models/block/{DESIGN}.json', model(elements)),
         (f'blockstates/{DESIGN}.json', {'variants': {'': {'model': f'ars_arche:block/{DESIGN}'}}}),
         (f'models/item/{DESIGN}.json', model(elements + sum(groups.values(), [])) if groups else {'parent': f'ars_arche:block/{DESIGN}'})]
files += [(f'models/block/{DESIGN}_{g}.json', model(els)) for g, els in groups.items()]
for path, data in files:
    os.makedirs(os.path.dirname(os.path.join(A, path)), exist_ok=True)
    open(os.path.join(A, path), 'w').write(json.dumps(data, indent=2) + '\n')
print('ok', cy + row_h, 'rows used')
