package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketANEffect;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * One element (water, fire, ...): its own kind of Source, the blocks it is drawn from, and its balance numbers.
 *
 * @param id          used in block, tag, glyph and config names (e.g. "water" -> water_jar, ars_arche:water_sources)
 * @param name        display name ("Water")
 * @param sourceBlock what the Source is drawn from, for descriptions ("water", "lava")
 * @param color       of its Ars-style particles
 * @param jarShape        collision/outline shape of its jar, matching the jar's own model
 * @param sourcelinkShape collision/outline shape of its sourcelink, matching its model
 * @param ambient     its jar's idle particles
 * @param light       light (0-15) of its sourcelink, and of its jar when full (scaled by fill level)
 * @param jarBaseLight light its jar always gives, even empty (0 for most elements)
 */
public record Element(String id, String name, String sourceBlock, SpellSchool school, ParticleColor color, VoxelShape jarShape, VoxelShape sourcelinkShape, JarAmbient ambient, int light, int jarBaseLight, Config config) {

    /** Balance numbers from config/ars_arche-common.toml. */
    public record Config(ModConfigSpec.IntValue sourcelinkPerBlock, ModConfigSpec.IntValue siphonPerUse) {}

    /** Blocks this element's sourcelink draws from; a tag so datapacks and KubeJS can add their own. Glyphs use the siphon_result data map. */
    public TagKey<Block> sources() {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, id + "_sources"));
    }

    /** Tagged blocks count; a fluid only as a full source block, so flowing fluid never does. */
    public boolean isSource(BlockState state) {
        return state.is(sources()) && (state.getFluidState().isEmpty() || state.getFluidState().isSource());
    }

    /** Ars-style glowing orb flying from one block to another, like Ars sourcelinks sending Source to jars. */
    public void orb(ServerLevel level, BlockPos from, BlockPos to) {
        ParticleUtil.spawnFollowProjectile(level, from, to, color);
    }

    /** Ars-style burst of glow particles above a block, where Source is drawn. */
    public void burst(ServerLevel level, BlockPos pos) {
        Networking.sendToNearbyClient(level, pos, new PacketANEffect(PacketANEffect.EffectType.BURST, pos, color));
    }
}
