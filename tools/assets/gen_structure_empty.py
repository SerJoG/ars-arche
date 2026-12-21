# Writes an empty 3x3x3 structure template (gzipped NBT) for GameTests, stdlib only. Usage: gen_structure_empty.py <out.nbt>
import gzip, struct, sys
def name(n): b = n.encode(); return struct.pack(">H", len(b)) + b
def tag_int(n, v): return b"\x03" + name(n) + struct.pack(">i", v)
def tag_empty_list(n, elem_type): return b"\x09" + name(n) + struct.pack(">bi", elem_type, 0)
def tag_int_list(n, vals): return b"\x09" + name(n) + struct.pack(">bi", 3, len(vals)) + b"".join(struct.pack(">i", v) for v in vals)
root = b"\x0a" + name("") + tag_int("DataVersion", 3955) + tag_int_list("size", [3, 3, 3]) \
    + tag_empty_list("palette", 10) + tag_empty_list("blocks", 10) + tag_empty_list("entities", 10) + b"\x00"
open(sys.argv[1], "wb").write(gzip.compress(root, mtime=0))
