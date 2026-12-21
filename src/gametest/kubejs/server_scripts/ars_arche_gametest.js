// Test-only script, copied into the game-test server's kubejs folder by build.gradle (#9).
// Proves a pack can make its own blocks feed Water Source generators through the tag.
ServerEvents.tags('block', event => {
  event.add('ars_arche:water_sources', 'minecraft:blue_ice')
})
