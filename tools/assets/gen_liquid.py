# Generates the 16x320 (20 frames) animated water liquid shown inside the Water Jar. Usage: gen_liquid.py <out.png>
# Needs <out.png>.mcmeta with {"animation": {"frametime": 3}} next to it.
import math, struct, sys, zlib
W, F = 16, 20
rows = []
for f in range(F):
    t = f / F * 2 * math.pi
    for y in range(W):
        row = bytearray([0])
        for x in range(W):
            v = (math.sin(x * 0.7 + t) + math.sin(y * 0.6 - t) + math.sin((x + y) * 0.45 + 2 * t)) / 3  # -1..1
            k = (v + 1) / 2
            r, g, b = int(20 + 40 * k), int(90 + 90 * k), int(170 + 70 * k)
            row += bytes((r, g, b, 255))
        rows.append(bytes(row))
def chunk(tag, data):
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", W, W * F, 8, 6, 0, 0, 0)) \
    + chunk(b"IDAT", zlib.compress(b"".join(rows), 9)) + chunk(b"IEND", b"")
open(sys.argv[1], "wb").write(png)
