# Asset generators

Python 3, standard library only. They make every texture, block model and GameTest structure that isn't hand-made.

```sh
tools/assets/generate.sh   # regenerate everything; `git status` should then show no changes
```

| Script | Makes |
|---|---|
| `paint.py` | Shared Ars-style painters and palettes (used by the others) |
| `gen_jar.py` | An element's jar texture sheet + 12 fill-level models (one design per element) |
| `gen_model.py` | An element block with its own model (e.g. the Fire Sourcelink brazier): sheet, model, blockstate, item model |
| `gen_sourcelink.py` | A sourcelink texture on an Ars sourcelink model's UV layout (`<pillar painter>` = element) |
| `gen_liquid.py` | An element's animated liquid inside its jar |
| `gen_glyph.py` | An element's siphon glyph icon on `glyph_frame_component.png` |
| `gen_school.py` | A new spell school's documentation and tooltip icons (for elements Ars has no iconed school for) |
| `gen_structure_*.py` | GameTest templates `empty` (3x3x3) and `platform` (7x3x7, stone floor) |
| `zoom.py` | Enlarged preview of a texture, for review |

## Art style rules

- Use Ars Nouveau's own colour values (`paint.py`), painted as clean shapes: lit top edge, dark bottom edge, inset panels, mauve inlays in gold, and a pale lavender-white band on purple side faces taller than 4 px, wrapping around the corners. No random noise, no plain fills.
- Every pixel is ours. Ars Nouveau's assets are All Rights Reserved, so they are never copied or recoloured; its models are only read for their UV layout. `glyph_frame_component.png` comes from the Ars Nouveau example addon, which is Unlicense (public domain).
- Every face gets its own area on the texture sheet.
