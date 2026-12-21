package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.ArsArcheConfig;

import com.hollingsworth.arsnouveau.client.particle.ParticleColor;

/** Every element and its registered blocks and glyph. Adding an element = one Element + one register call here, plus assets/data. */
public final class Elements {
    public static final Element WATER = new Element("water", "Water", "water", SpellSchools.ELEMENTAL_WATER, new ParticleColor(40, 130, 255),
            ArsArcheConfig.element("water", 50, 100, 3));
    public static final ArsArche.ElementBlocks WATER_BLOCKS = ArsArche.registerElement(WATER);
    public static final EffectSiphon WATER_SIPHON = new EffectSiphon(WATER);

    private Elements() {}
}
