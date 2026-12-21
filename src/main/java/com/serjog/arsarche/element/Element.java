package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * One element (water, fire, ...): its own kind of Source, the blocks it is drawn from, and its balance numbers.
 *
 * @param id          used in block, tag, glyph and config names (e.g. "water" -> water_jar, ars_arche:water_sources)
 * @param name        display name ("Water")
 * @param sourceBlock what the Source is drawn from, for descriptions ("water", "lava")
 * @param particle    shown where Source is drawn and received
 */
public record Element(String id, String name, String sourceBlock, SpellSchool school, ParticleOptions particle, Config config) {

    /** Balance numbers from config/ars_arche-common.toml. */
    public record Config(ModConfigSpec.IntValue sourcelinkPerBlock, ModConfigSpec.IntValue siphonPerUse, ModConfigSpec.IntValue siphonUsesPerBlock) {}

    /** Blocks this element's Source is drawn from; a tag so datapacks and KubeJS can add their own. */
    public TagKey<Block> sources() {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, id + "_sources"));
    }

    /** Tagged blocks count; a fluid only as a full source block, so flowing fluid never does. */
    public boolean isSource(BlockState state) {
        return state.is(sources()) && (state.getFluidState().isEmpty() || state.getFluidState().isSource());
    }
}
