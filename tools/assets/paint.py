# Shared Ars-style face painter: clean bevels, inset panels, inlays and gems; no random noise.
# Palettes are Ars Nouveau's own colour values (purple, gold, mauve, lavender; teal/cyan from its glass and the
# public-domain glyph frame), so our original pixels sit in the same family.
import struct, zlib

PURPLE = [(49, 43, 77), (56, 45, 80), (65, 51, 86), (73, 57, 96), (75, 59, 93), (104, 75, 109)]
GOLD = [(212, 176, 56), (220, 197, 69), (226, 211, 94), (237, 229, 116), (242, 231, 141), (255, 253, 156)]
MAUVE = [(104, 64, 117), (117, 71, 121), (132, 83, 127), (142, 96, 130)]
GEM = [(179, 142, 243), (207, 160, 243), (254, 203, 230)]
WATER = [(17, 114, 122), (28, 145, 154), (26, 170, 167), (139, 193, 205), (168, 208, 217), (208, 234, 233)]
FIRE = [(114, 3, 50), (147, 9, 43), (191, 19, 40), (218, 55, 33), (235, 137, 95), (255, 248, 209)]  # Ars fire essence
EARTH = [(8, 90, 58), (15, 121, 54), (23, 171, 50), (37, 204, 37), (122, 229, 76), (228, 255, 203)]  # Ars earth essence
GLOW = [(242, 231, 141), (250, 242, 196), (255, 252, 219), (255, 254, 238), (255, 255, 252)]  # pale cream-white, a hint of Ars gold
DARK = [(5, 22, 30), (8, 40, 50), (13, 62, 72), (20, 92, 104), (41, 160, 170), (80, 230, 235)]  # sculk: blue-black with cyan glints
STORM = [(72, 52, 150), (98, 74, 180), (140, 110, 230), (190, 170, 255), (235, 225, 255), (255, 255, 255)]  # electric violet to white
AIR = [(150, 190, 180), (180, 215, 205), (205, 232, 225), (228, 244, 238), (245, 252, 250)]  # pale mint-white breeze
GLASS = [(139, 193, 205), (168, 208, 217), (208, 234, 233)]

LIGHT = {'up': 1, 'west': 1, 'north': 0, 'south': 0, 'east': -1, 'down': -2}  # ramp offset per face

def _pick(ramp, i):
    return ramp[max(0, min(len(ramp) - 1, i))] + (255,)

def purple(x, y, w, h, face):
    o = LIGHT[face]
    if y == 0 and h > 1: return _pick(PURPLE, 4 + o)                 # lit top edge
    if y == h - 1 and h > 1: return _pick(PURPLE, 0 + o)             # shadowed bottom edge
    # Pale lavender-white band, as on Ars blocks: side faces only, edge to edge so it wraps around corners.
    if h >= 4 and face not in ('up', 'down') and y == max(2, h // 3):
        return (GEM[2] if x % 3 != 1 else GEM[1]) + (255,)
    if w >= 6 and h >= 6 and (x in (1, w - 2) or y in (1, h - 2)):
        return _pick(PURPLE, 1 + o)                                       # inset panel frame
    return _pick(PURPLE, 2 + o + (1 if y < h // 3 else 0))            # body, slightly lighter near the top

def gold(x, y, w, h, face):
    o = LIGHT[face]
    if h <= 2:                                                        # thin trim: bright centre, darker ends
        return _pick(GOLD, (4 if 0 < x < w - 1 else 2) + o)
    if y == 0: return _pick(GOLD, 5 + o)
    if y == h - 1: return _pick(GOLD, 0 + o)
    if x == 0: return _pick(GOLD, 4 + o)
    if x == w - 1: return _pick(GOLD, 1 + o)
    if h >= 4 and y == h // 2: return MAUVE[1 + (x % 2)] + (255,)    # mauve inlay line
    return _pick(GOLD, 3 + o)

def water(x, y, w, h, face):
    o = LIGHT[face]
    if y == 0: return _pick(WATER, 5 + o)
    if y == h - 1: return _pick(WATER, 0 + o)
    if (y + x // 3) % 4 == 1: return _pick(WATER, 4 + o)             # soft wave highlight
    return _pick(WATER, (2 if y < h // 2 else 1) + o)

def glass(x, y, w, h, face):
    if x in (0, w - 1) or y in (0, h - 1):
        return GLASS[2 if (x == 0 or y == 0) else 0] + (255,)
    if face not in ('up', 'down') and x == 1 and 1 <= y <= h - 3 and h > 4:
        return GLASS[2] + (255,)                                      # highlight streak
    return (0, 0, 0, 0)

PAINTERS = {'purple': purple, 'gold': gold, 'water': water, 'glass': glass}

def write_png(path, px):
    h, w = len(px), len(px[0])
    rows = b''.join(b'\x00' + bytes(v for p in row for v in p) for row in px)
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
                           + chunk(b'IDAT', zlib.compress(rows, 9)) + chunk(b'IEND', b''))
