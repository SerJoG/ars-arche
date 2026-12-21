# Upscales a PNG by an integer factor over a grey checkerboard, for reviewing textures. Usage: zoom.py in.png out.png factor
import os, struct, sys, zlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pngread import read
img = read(sys.argv[1]); k = int(sys.argv[3]); h, w = len(img), len(img[0])
rows = []
for y in range(h * k):
    row = bytearray([0])
    for x in range(w * k):
        r, g, b, a = img[y // k][x // k]
        bg = 90 if ((x // 4) + (y // 4)) % 2 else 120
        row += bytes((r if a else bg, g if a else bg, b if a else bg))
    rows.append(bytes(row))
def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
open(sys.argv[2], 'wb').write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w * k, h * k, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(b''.join(rows), 9)) + chunk(b'IEND', b''))
