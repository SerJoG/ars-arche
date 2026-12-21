# Ars Arche

An [Ars Nouveau](https://github.com/baileyholl/Ars-Nouveau) addon for NeoForge 1.21.1 that adds new elemental kinds of Source and new ways to generate them.

**Water** (first element):
- **Water Jar**: stores Water Source (separate from Ars Nouveau's Source).
- **Water Sourcelink**: makes Water Source from still water nearby and keeps the water.
- **Water Siphon** glyph: turns still water into Water Source; a water block is drained after 3 uses.

## For modpacks

Everything below works with plain datapacks and with [KubeJS](https://kubejs.com).

### Config

`config/ars_arche-common.toml`:

| Key | Default | Meaning |
|---|---|---|
| `water.sourcelinkPerWaterBlock` | 50 | Water Source per still water block, every 5 seconds |
| `water.siphonPerUse` | 100 | Water Source per Water Siphon use of a water block |
| `water.siphonUsesPerWaterBlock` | 3 | Uses before the water block is drained |

The glyph's mana cost and tier are in Ars Nouveau's own glyph config.

### Tags

`ars_arche:water_sources` (block tag): blocks that feed the Water Sourcelink and the Water Siphon. Contains `minecraft:water`. A fluid counts only as a full source block, never flowing.

```js
// kubejs/server_scripts/water_sources.js
ServerEvents.tags('block', event => {
  event.add('ars_arche:water_sources', 'minecraft:blue_ice')
})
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

Public static entry points, usable from other mods or KubeJS (`Java.loadClass`):
- `com.serjog.arsarche.water.WaterJarBlockEntity.fillNearbyJars(ServerLevel, BlockPos, int range, int amount)`
- `com.serjog.arsarche.water.EffectWaterSiphon.siphon(ServerLevel, BlockPos)`
- `com.serjog.arsarche.water.WaterSource.isStillWater(BlockState)`

## Development

- `./gradlew runClient`: dev game (includes KubeJS for testing scripts).
- `./gradlew runGameTestServer`: runs all GameTests on a dedicated server, in `run-gametest/` with the test KubeJS script from `src/gametest/kubejs`.
- CI also runs the GameTests in a real client with [mc-runtime-test](https://github.com/headlesshq/mc-runtime-test).
