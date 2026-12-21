# Writes a 7x3x7 structure template with a stone floor at y=0 (gzipped NBT), stdlib only. Usage: gen_structure_platform.py <out.nbt>
import gzip, struct, sys
def name(n): b = n.encode(); return struct.pack(">H", len(b)) + b
def i(n, v): return b"\x03" + name(n) + struct.pack(">i", v)
def s(n, v): return b"\x08" + name(n) + name(v)
def ilist(n, vals): return b"\x09" + name(n) + struct.pack(">bi", 3, len(vals)) + b"".join(struct.pack(">i", v) for v in vals)
def clist(n, comps): return b"\x09" + name(n) + struct.pack(">bi", 10, len(comps)) + b"".join(c + b"\x00" for c in comps)
blocks = [ilist("pos", [x, 0, z]) + i("state", 0) for x in range(7) for z in range(7)]
root = b"\x0a" + name("") + i("DataVersion", 3955) + ilist("size", [7, 3, 7]) \
    + clist("palette", [s("Name", "minecraft:stone")]) + clist("blocks", blocks) + clist("entities", []) + b"\x00"
open(sys.argv[1], "wb").write(gzip.compress(root, mtime=0))
