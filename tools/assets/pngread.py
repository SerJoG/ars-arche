# Minimal PNG reader (8-bit palette or RGBA, non-interlaced) -> list of rows of RGBA tuples. Analysis only.
import struct, zlib
def read(path):
    d = open(path, 'rb').read(); i = 8; chunks = {}; idat = b''
    while i < len(d):
        n, t = struct.unpack('>I4s', d[i:i+8]); body = d[i+8:i+8+n]; i += 12 + n
        if t == b'IDAT': idat += body
        else: chunks.setdefault(t, body)
    w, h, depth, ctype = struct.unpack('>IIBB', chunks[b'IHDR'][:10])
    assert depth == 8
    bpp = {3: 1, 6: 4, 2: 3}[ctype]
    raw = zlib.decompress(idat); stride = w * bpp; out = []; prev = bytearray(stride); p = 0
    for _ in range(h):
        f = raw[p]; line = bytearray(raw[p+1:p+1+stride]); p += 1 + stride
        for x in range(stride):
            a = line[x-bpp] if x >= bpp else 0; b = prev[x]; c = prev[x-bpp] if x >= bpp else 0
            if f == 1: line[x] = (line[x] + a) & 255
            elif f == 2: line[x] = (line[x] + b) & 255
            elif f == 3: line[x] = (line[x] + (a + b) // 2) & 255
            elif f == 4:
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                line[x] = (line[x] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        prev = line
        if ctype == 3:
            pal = chunks[b'PLTE']; trns = chunks.get(b'tRNS', b'')
            out.append([(pal[3*k], pal[3*k+1], pal[3*k+2], trns[k] if k < len(trns) else 255) for k in line])
        elif ctype == 6:
            out.append([tuple(line[x:x+4]) for x in range(0, stride, 4)])
        else:
            out.append([tuple(line[x:x+3]) + (255,) for x in range(0, stride, 3)])
    return out
