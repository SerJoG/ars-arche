#!/bin/sh
# Regenerates every generated asset of Ars Arche from the scripts in this folder. Run from anywhere.
# Afterwards `git status` should show no changes unless a script was edited on purpose.
set -e
cd "$(dirname "$0")"
ROOT=../..
ASSETS=$ROOT/src/main/resources/assets/ars_arche
DATA=$ROOT/src/main/resources/data/ars_arche
ARS_VERSION=$(sed -n 's/^ars_nouveau_version=//p' $ROOT/gradle.properties)
ARS_JAR=$(find ~/.gradle/caches -name "ars_nouveau-1.21.1-$ARS_VERSION.jar" | head -1)
[ -n "$ARS_JAR" ] || { echo "Ars Nouveau $ARS_VERSION jar not in the Gradle cache; run ./gradlew build first." >&2; exit 1; }

py() { python3 -I "$@"; }
for e in water fire earth light darkness lightning wind; do
  py gen_liquid.py $e $ASSETS/textures/block/${e}_source_still.png
  printf '{\n  "animation": {\n    "frametime": 3\n  }\n}\n' > $ASSETS/textures/block/${e}_source_still.png.mcmeta
  py gen_jar.py $e $ASSETS
done
py gen_sourcelink.py "$ARS_JAR" assets/ars_nouveau/models/block/volcanic_sourcelink.json water $ASSETS/textures/block/water_sourcelink.png
py gen_model.py fire_sourcelink $ASSETS
py gen_model.py earth_sourcelink $ASSETS
py gen_model.py light_sourcelink $ASSETS
py gen_model.py darkness_sourcelink $ASSETS
py gen_model.py lightning_sourcelink $ASSETS
py gen_glyph.py water $ASSETS/textures/item/water_siphon.png
py gen_glyph.py fire $ASSETS/textures/item/fire_siphon.png
py gen_glyph.py earth $ASSETS/textures/item/earth_siphon.png
py gen_glyph.py light $ASSETS/textures/item/light_siphon.png
py gen_glyph.py darkness $ASSETS/textures/item/darkness_siphon.png
py gen_glyph.py lightning $ASSETS/textures/item/lightning_siphon.png
py gen_school.py darkness $ASSETS $ROOT/src/main/resources/assets/ars_nouveau
py gen_structure_empty.py $DATA/structure/empty.nbt
py gen_structure_platform.py $DATA/structure/platform.nbt
echo "Regenerated."
