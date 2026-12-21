package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.ArsArcheConfig;

import com.hollingsworth.arsnouveau.client.particle.ParticleColor;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

/** Every element and its registered blocks and glyph. Adding an element = one Element + one register call here, plus assets/data. */
public final class Elements {
    public static final Element WATER = new Element("water", "Water", "water", SpellSchools.ELEMENTAL_WATER, new ParticleColor(40, 130, 255),
            // Glass flask: base, body, neck and stopper of models/block/water_jar.
            Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(3, 2, 3, 13, 11.5, 13), Block.box(6, 11.5, 6, 10, 15.5, 10)),
            ArsArcheConfig.element("water", 50, 100, 3));
    public static final ArsArche.ElementBlocks WATER_BLOCKS = ArsArche.registerElement(WATER);
    public static final EffectSiphon WATER_SIPHON = new EffectSiphon(WATER);

    private Elements() {}
}
