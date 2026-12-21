package com.serjog.arsarche.water;

import com.serjog.arsarche.ArsArche;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** What counts as still water for Water Source generators (sourcelink and glyph). */
public final class WaterSource {
    /** A tag so datapacks and KubeJS can add their own blocks. */
    public static final TagKey<Block> SOURCES = BlockTags.create(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "water_sources"));

    private WaterSource() {}

    /** Tagged blocks count; a fluid only as a full source block, so flowing water never does. */
    public static boolean isStillWater(BlockState state) {
        return state.is(SOURCES) && (state.getFluidState().isEmpty() || state.getFluidState().isSource());
    }
}
