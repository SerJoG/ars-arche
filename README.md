# Ars Arche

An [Ars Nouveau](https://github.com/baileyholl/Ars-Nouveau) addon for NeoForge 1.21.1 that adds new elemental kinds of Source and new ways to generate them.

**Water** (first element):
- **Water Jar**: stores Water Source (separate from Ars Nouveau's Source).
- **Water Sourcelink**: makes Water Source from still water nearby and keeps the water.
- **Water Siphon** glyph: turns still water into Water Source; a water block is drained after 3 uses.

**Fire**:
- **Fire Jar**: stores Fire Source.
- **Fire Sourcelink**: a brazier that makes Fire Source from still lava nearby and keeps the lava; glows like a lantern.
- **Fire Siphon** glyph: turns still lava into Fire Source; a lava block is drained after 3 uses.

**Earth**:
- **Earth Jar**: stores Earth Source.
- **Earth Sourcelink**: standing stones that make Earth Source from grass blocks nearby and keep them.
- **Earth Siphon** glyph: draws Earth Source from the ground one step per use: grass → dirt → coarse dirt.

**Light**:
- **Light Jar**: stores Light Source; always gives a soft light, as bright as a lantern when full.
- **Light Sourcelink**: a shrine with a floating star that makes Light Source from glowstone nearby and keeps it.
- **Light Siphon** glyph: draws the Light out of glowstone; a glowstone block lasts 3 uses, then crumbles into 2 glowstone dust.

**Darkness**:
- **Darkness Jar**: stores Darkness Source; a caged vial with sculk souls drifting around it.
- **Darkness Sourcelink**: an eclipse, a spinning gold ring around a dark core turning the other way, that makes Darkness Source from sculk nearby and keeps it.
- **Darkness Siphon** glyph: draws the Darkness out of sculk; a sculk block lasts 3 uses, then fades back to deepslate. Its spell school is Darkness.

**Lightning**:
- **Lightning Jar**: stores Lightning Source; a tesla coil throwing small lightning bolts that glows brighter as it fills.
- **Lightning Sourcelink**: a storm pylon. A real lightning strike on a lightning rod within 4 blocks gives it a big burst of Lightning Source (2500 by default); rods alone give nothing.
- **Lightning Siphon** glyph: cast on a lightning rod during a thunderstorm to draw Lightning Source from the storm; the rod is kept but then cools down (30 s by default).

**Wind** (in progress):
- **Wind Jar**: stores Wind Source; a glass drum under a weathervane, with a breeze whirling around it.

Every element also has a **Creative Jar** (always full, gives and takes any amount). Everything is in the **Ars Arche** creative tab.

## For modpacks

Everything below works with plain datapacks and with [KubeJS](https://kubejs.com).

### Config

`config/ars_arche-common.toml`, one section per element (`[water]`, ...):

| Key | Default | Meaning |
|---|---|---|
| `sourcelinkPerBlock` | 50 | Source per source block in range, every 5 seconds |
| `siphonPerUse` | 100 | Source per siphon glyph use of a source block |

For `[lightning]`, `sourcelinkPerBlock` (default 2500) is the Source per real lightning strike on a rod near the sourcelink, `siphonPerUse` defaults to 500, and `rodCooldownSeconds` (default 30) is how long a rod rests after the Lightning Siphon used it.

The glyphs' mana cost and tier are in Ars Nouveau's own glyph config.

Client: `config/ars_arche-client.toml` → `ambientJarParticles` (default `true`) turns the idle glow around jars on or off.

### Tags

`ars_arche:<element>_sources` (block tags): blocks that feed that element's sourcelink and siphon glyph. `ars_arche:water_sources` contains `minecraft:water`, `ars_arche:fire_sources` contains `minecraft:lava`, `ars_arche:earth_sources` contains `minecraft:grass_block`, `ars_arche:light_sources` contains `minecraft:glowstone`, `ars_arche:darkness_sources` contains `minecraft:sculk`. Lightning is different: `ars_arche:lightning_rods` (default `minecraft:lightning_rod`) are the rods whose strikes feed the Lightning Sourcelink. A fluid counts only as a full source block, never flowing.

```js
// kubejs/server_scripts/water_sources.js
ServerEvents.tags('block', event => {
  event.add('ars_arche:water_sources', 'minecraft:blue_ice')
})
```

### Siphon results

`data/ars_arche/data_maps/block/siphon_result.json` (NeoForge data map): what each siphon glyph does to a block, i.e. which element's Source it gives, what the block becomes and after how many uses. Defaults: water and lava become air after 3 uses; grass becomes dirt, and dirt becomes coarse dirt, on each use; glowstone becomes air after 3 uses and drops 2 glowstone dust (optional `drop` item); sculk becomes deepslate after 3 uses.

```json
{ "values": { "minecraft:water": { "element": "water", "result": "minecraft:air", "uses": 3 } } }
```

### Recipes

All recipes are datapack JSON under `data/ars_arche/recipe/`, so they can be removed or replaced:

```js
// kubejs/server_scripts/recipes.js
ServerEvents.recipes(event => {
  event.remove({ id: 'ars_arche:water_jar' })
  event.custom({
    type: 'ars_nouveau:glyph',
    exp: 27,
    inputs: [{ item: 'ars_nouveau:water_essence' }, { item: 'minecraft:heart_of_the_sea' }],
    output: { id: 'ars_arche:glyph_water_siphon', count: 1 }
  }).id('ars_arche:glyph_water_siphon')
})
```

### Java API

Usable from other mods or KubeJS (`Java.loadClass`), with an element from `com.serjog.arsarche.element.Elements` (e.g. `Elements.WATER`):
- `ElementJarBlockEntity.fillNearbyJars(ServerLevel, BlockPos, Element, int range, int amount)`
- `Elements.WATER_SIPHON.siphon(ServerLevel, BlockPos)` (also `FIRE_SIPHON`, `EARTH_SIPHON`, `LIGHT_SIPHON`, `DARKNESS_SIPHON`, `LIGHTNING_SIPHON`)
- `Element.isSource(BlockState)`

## Development

- `./gradlew runClient`: dev game (includes KubeJS for testing scripts).
- `./gradlew runGameTestServer`: runs all GameTests on a dedicated server, in `run-gametest/` with the test KubeJS script from `src/gametest/kubejs`.
- CI also runs the GameTests in a real client with [mc-runtime-test](https://github.com/headlesshq/mc-runtime-test).
