# Paints an original 32x32 sourcelink texture onto the UV areas of a sourcelink model (read for its UV rects only).
# Ars sourcelink family style: purple base, gold arms; the pillar carries the element's painter (e.g. water).
# The model is read from the Ars Nouveau jar (Gradle cache) for its UV layout only; no Ars pixels are used.
# Usage: gen_sourcelink.py <ars_nouveau jar> <model path in jar> <pillar painter> <out.png>
#   e.g. gen_sourcelink.py ~/.gradle/.../ars_nouveau-1.21.1-5.14.0.1471.jar assets/ars_nouveau/models/block/volcanic_sourcelink.json water out.png
import json, os, sys, zipfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import PAINTERS, write_png
jar, model_path, pillar, out = sys.argv[1:5]

img = [[(0, 0, 0, 0)] * 32 for _ in range(32)]
for i, e in enumerate(json.loads(zipfile.ZipFile(jar).read(model_path))['elements']):
    mat = 'purple' if i == 0 else pillar if i == 1 else 'gold'
    for face, f in e['faces'].items():
        u0, v0, u1, v1 = f['uv']
        x0, x1 = sorted((round(u0 * 2), round(u1 * 2))); y0, y1 = sorted((round(v0 * 2), round(v1 * 2)))
        x1, y1 = max(x1, x0 + 1), max(y1, y0 + 1)
        w, h = x1 - x0, y1 - y0
        for y in range(h):
            for x in range(w):
                img[y0 + y][x0 + x] = PAINTERS[mat](x, y, w, h, face)
write_png(out, img)
