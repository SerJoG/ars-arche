package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.ArsArcheConfig;

import com.hollingsworth.arsnouveau.client.particle.ParticleColor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

/** Every element and its registered blocks and glyph. Adding an element = one Element + its register calls here, plus assets/data. */
public final class Elements {
    public static final Element WATER = new Element("water", "Water", "water", SpellSchools.ELEMENTAL_WATER, new ParticleColor(40, 130, 255),
            // Glass flask: base, body, neck and stopper of models/block/water_jar.
            Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(3, 2, 3, 13, 11.5, 13), Block.box(6, 11.5, 6, 10, 15.5, 10)),
            // Ars sourcelink shape (its model is reused): base, pillar and an arm on each side.
            Shapes.or(Block.box(4, 0, 4, 12, 6, 12), Block.box(6, 6, 6, 10, 16, 10),
                    Block.box(7, 0, 0, 9, 14, 6), Block.box(7, 0, 10, 9, 14, 16), Block.box(0, 0, 7, 6, 14, 9), Block.box(10, 0, 7, 16, 14, 9)),
            JarAmbient.WAVES, 0, 0, ArsArcheConfig.element("water", 50, 100));
    public static final ArsArche.JarBlocks WATER_JAR = ArsArche.registerJar(WATER);
    public static final ArsArche.JarBlocks CREATIVE_WATER_JAR = ArsArche.registerCreativeJar(WATER);
    public static final ArsArche.SourcelinkBlocks WATER_SOURCELINK = ArsArche.registerSourcelink(WATER);
    public static final EffectSiphon WATER_SIPHON = new EffectSiphon(WATER);

    public static final Element FIRE = new Element("fire", "Fire", "lava", SpellSchools.ELEMENTAL_FIRE, new ParticleColor(218, 55, 33),
            // Lantern: base, cage with corner posts, tiered cap and handle of models/block/fire_jar; glows like a lantern when full; so does the brazier sourcelink.
            Shapes.or(Block.box(4, 0, 4, 12, 1, 12), Block.box(4.5, 1, 4.5, 11.5, 10, 11.5), Block.box(4, 10, 4, 12, 11, 12),
                    Block.box(5, 11, 5, 11, 12, 11), Block.box(6, 12, 6, 10, 13, 10), Block.box(6.5, 13, 7.5, 9.5, 16, 8.5)),
            // Brazier of models/block/fire_sourcelink: foot, stem, bowl with rim, fountain and claws (cut at the block top).
            Shapes.or(Block.box(3, 0, 3, 13, 2.5, 13), Block.box(5.5, 2.5, 5.5, 10.5, 6.5, 10.5), Block.box(1, 6.5, 1, 15, 12, 15),
                    Block.box(5, 12, 5, 11, 16, 11),
                    Block.box(1, 12, 1, 3.5, 16, 3.5), Block.box(12.5, 12, 1, 15, 16, 3.5), Block.box(1, 12, 12.5, 3.5, 16, 15), Block.box(12.5, 12, 12.5, 15, 16, 15)),
            JarAmbient.FLAMES, 15, 0, ArsArcheConfig.element("fire", 50, 100));
    public static final ArsArche.JarBlocks FIRE_JAR = ArsArche.registerJar(FIRE);
    public static final ArsArche.JarBlocks CREATIVE_FIRE_JAR = ArsArche.registerCreativeJar(FIRE);
    public static final ArsArche.SourcelinkBlocks FIRE_SOURCELINK = ArsArche.registerSourcelink(FIRE);
    public static final EffectSiphon FIRE_SIPHON = new EffectSiphon(FIRE);

    public static final Element EARTH = new Element("earth", "Earth", "grass", SpellSchools.ELEMENTAL_EARTH, new ParticleColor(23, 171, 50),
            // Hourglass: plates, bulbs, neck and side rods of models/block/earth_jar.
            Shapes.or(Block.box(2.5, 0, 2.5, 13.5, 2, 13.5), Block.box(3.5, 2, 3.5, 12.5, 7, 12.5), Block.box(5, 7, 5, 11, 10, 11),
                    Block.box(3.5, 10, 3.5, 12.5, 13, 12.5), Block.box(2.5, 13, 2.5, 13.5, 15, 13.5),
                    Block.box(1.5, 0.5, 7, 2.5, 14, 9), Block.box(13.5, 0.5, 7, 14.5, 14, 9)),
            // Standing stones of models/block/earth_sourcelink: base, three stones with caps, floating core.
            Shapes.or(Block.box(1, 0, 1, 15, 2.5, 15), Block.box(2, 2.5, 2, 6, 13.5, 6), Block.box(10, 2.5, 2.5, 14, 11.5, 6.5),
                    Block.box(5.5, 2.5, 10, 10.5, 15, 14), Block.box(6.5, 6, 5.5, 9.5, 9, 8.5)),
            JarAmbient.ORBIT, 0, 0, ArsArcheConfig.element("earth", 50, 100));
    public static final ArsArche.JarBlocks EARTH_JAR = ArsArche.registerJar(EARTH);
    public static final ArsArche.JarBlocks CREATIVE_EARTH_JAR = ArsArche.registerCreativeJar(EARTH);
    public static final ArsArche.SourcelinkBlocks EARTH_SOURCELINK = ArsArche.registerSourcelink(EARTH);
    public static final EffectSiphon EARTH_SIPHON = new EffectSiphon(EARTH);

    public static final Element LIGHT = new Element("light", "Light", "glowstone", SpellSchools.CONJURATION, new ParticleColor(255, 245, 205),
            // Orb on a stand: pedestal, stem, cradle, glass orb, cap and spire of models/block/light_jar; always glows a little, fully when full.
            Shapes.or(Block.box(4, 0, 4, 12, 1.5, 12), Block.box(6.5, 1.5, 6.5, 9.5, 3, 9.5), Block.box(3, 3, 3, 13, 3.5, 13),
                    Block.box(2.5, 3.5, 2.5, 13.5, 12.5, 13.5), Block.box(5, 12.5, 5, 11, 13.5, 11), Block.box(7.5, 13.5, 7.5, 8.5, 16, 8.5)),
            // Shrine of models/block/light_sourcelink: base and dais, four columns with the ring, floating star.
            Shapes.or(Block.box(1, 0, 1, 15, 2.5, 15), Block.box(4, 2.5, 4, 12, 4, 12),
                    Block.box(1.5, 2.5, 1.5, 4.5, 14, 4.5), Block.box(11.5, 2.5, 1.5, 14.5, 14, 4.5),
                    Block.box(1.5, 2.5, 11.5, 4.5, 14, 14.5), Block.box(11.5, 2.5, 11.5, 14.5, 14, 14.5),
                    Block.box(1.5, 13, 1.5, 14.5, 14, 14.5), Block.box(4.5, 5, 4.5, 11.5, 12, 11.5)),
            JarAmbient.SPARKLES, 15, 8, ArsArcheConfig.element("light", 50, 100));
    public static final ArsArche.JarBlocks LIGHT_JAR = ArsArche.registerJar(LIGHT);
    public static final ArsArche.JarBlocks CREATIVE_LIGHT_JAR = ArsArche.registerCreativeJar(LIGHT);
    public static final ArsArche.SourcelinkBlocks LIGHT_SOURCELINK = ArsArche.registerSourcelink(LIGHT);
    public static final EffectSiphon LIGHT_SIPHON = new EffectSiphon(LIGHT);

    /** Ars's own Necromancy school has no icons, so Darkness gets its own school (icons from tools/assets/gen_school.py). */
    public static final SpellSchool DARKNESS_SCHOOL = new SpellSchool("darkness",
            new DocAssets.BlitInfo(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "textures/gui/school/darkness.png"), 10, 10));
    public static final Element DARKNESS = new Element("darkness", "Darkness", "sculk", DARKNESS_SCHOOL, new ParticleColor(30, 180, 190),
            // Caged vial of models/block/darkness_jar: base, vial with bars, lid, crescent finial.
            Shapes.or(Block.box(3, 0, 3, 13, 2.5, 13), Block.box(4, 2.5, 4, 12, 14, 12), Block.box(5.5, 14, 7.5, 10.5, 16, 8.5)),
            // Eclipse of models/block/darkness_sourcelink: base, pillar and cradle, and the space the spinning ring and core sweep.
            Shapes.or(Block.box(2, 0, 2, 14, 2.5, 14), Block.box(5, 2.5, 5, 11, 7, 11), Block.box(2.25, 7, 2.25, 13.75, 16, 13.75)),
            JarAmbient.SOULS, 0, 0, ArsArcheConfig.element("darkness", 50, 100));
    public static final ArsArche.JarBlocks DARKNESS_JAR = ArsArche.registerJar(DARKNESS);
    public static final ArsArche.JarBlocks CREATIVE_DARKNESS_JAR = ArsArche.registerCreativeJar(DARKNESS);
    public static final ArsArche.SourcelinkBlocks DARKNESS_SOURCELINK = ArsArche.registerSourcelink(DARKNESS);
    public static final EffectSiphon DARKNESS_SIPHON = new EffectSiphon(DARKNESS);

    public static final Element LIGHTNING = new Element("lightning", "Lightning", "lightning rod", SpellSchools.ELEMENTAL_AIR, new ParticleColor(190, 170, 255),
            // Tesla coil of models/block/lightning_jar: base, coiled column, lid, rod, sphere.
            Shapes.or(Block.box(3, 0, 3, 13, 2.5, 13), Block.box(4, 2.5, 4, 12, 13, 12), Block.box(7.5, 13, 7.5, 8.5, 14, 8.5), Block.box(6, 14, 6, 10, 16, 10)),
            // Storm pylon of models/block/lightning_sourcelink: base, plinth, cell with posts, cap, conductor.
            Shapes.or(Block.box(2, 0, 2, 14, 2.5, 14), Block.box(4, 2.5, 4, 12, 6.5, 12), Block.box(4.5, 6.5, 4.5, 11.5, 10.5, 11.5),
                    Block.box(5.5, 10.5, 5.5, 10.5, 12.5, 10.5), Block.box(6, 12.5, 7.5, 10, 16, 8.5)),
            JarAmbient.SPARKS, 10, 0, ArsArcheConfig.element("lightning", 2500, 500,
                    "Source each Lightning Sourcelink near a rod gets per real lightning strike on that rod (see LightningStrikes)."));
    public static final ArsArche.JarBlocks LIGHTNING_JAR = ArsArche.registerJar(LIGHTNING);
    public static final ArsArche.JarBlocks CREATIVE_LIGHTNING_JAR = ArsArche.registerCreativeJar(LIGHTNING);
    public static final ArsArche.SourcelinkBlocks LIGHTNING_SOURCELINK = ArsArche.registerSourcelink(LIGHTNING);
    public static final net.neoforged.neoforge.common.ModConfigSpec.IntValue LIGHTNING_ROD_COOLDOWN = ArsArcheConfig.lightningRodCooldown();
    public static final EffectSiphon LIGHTNING_SIPHON = new EffectLightningSiphon();

    public static final Element WIND = new Element("wind", "Wind", "air", SpellSchools.ELEMENTAL_AIR, new ParticleColor(200, 235, 225),
            // Weathervane drum of models/block/wind_jar: base, drum with rim, roof, weathervane.
            Shapes.or(Block.box(2.5, 0, 2.5, 13.5, 11, 13.5), Block.box(4, 11, 4, 12, 13, 12), Block.box(4, 13, 7.5, 12, 16, 8.5)),
            Shapes.block(), // shortcut: placeholder until the Wind Sourcelink (#40) has its model.
            JarAmbient.GUSTS, 0, 0, ArsArcheConfig.element("wind", 50, 100));
    public static final ArsArche.JarBlocks WIND_JAR = ArsArche.registerJar(WIND);
    public static final ArsArche.JarBlocks CREATIVE_WIND_JAR = ArsArche.registerCreativeJar(WIND);

    /** Every glyph of the mod, for the creative tab. */
    public static final java.util.List<EffectSiphon> GLYPHS = java.util.List.of(WATER_SIPHON, FIRE_SIPHON, EARTH_SIPHON, LIGHT_SIPHON, DARKNESS_SIPHON, LIGHTNING_SIPHON);

    private Elements() {}
}
