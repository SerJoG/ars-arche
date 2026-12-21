package com.serjog.arsarche.water;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.NotNull;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.util.SpellUtil;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAOE;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentPierce;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;

/** Glyph: turns targeted still water into Water Source for nearby Water Jars, using the water up (unlike the sourcelink). */
public class EffectWaterSiphon extends AbstractEffect {
    public static final EffectWaterSiphon INSTANCE = new EffectWaterSiphon();
    /** Per use. Less than a Water Sourcelink over time: it gives 50 per block every 5 seconds, keeps the water and needs no mana. */
    public static final int PER_WATER_BLOCK = 100;
    /** A water block is drained on this use. */
    public static final int USES_PER_WATER_BLOCK = 3;

    private EffectWaterSiphon() {
        super(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "glyph_water_siphon"), "Water Siphon");
    }

    @Override
    public void onResolveBlock(BlockHitResult ray, Level level, @NotNull LivingEntity shooter, SpellStats stats, SpellContext context, SpellResolver resolver) {
        if (!(level instanceof ServerLevel server)) return;
        Set<BlockPos> water = new LinkedHashSet<>();
        for (BlockPos p : SpellUtil.calcAOEBlocks(shooter, ray.getBlockPos(), ray, stats)) {
            // Spells pass through fluids and hit the block behind, so also check the water on the hit face.
            if (WaterSource.isStillWater(level.getBlockState(p))) water.add(p.immutable());
            else if (WaterSource.isStillWater(level.getBlockState(p.relative(ray.getDirection())))) water.add(p.relative(ray.getDirection()));
        }
        for (BlockPos p : water) siphon(server, p);
    }

    /**
     * Turns one still water block at pos into Water Source for Water Jars near it; the block is drained on its
     * USES_PER_WATER_BLOCK-th use. A use only counts if a jar took some. Returns how much was given.
     */
    public static int siphon(ServerLevel level, BlockPos pos) {
        if (!WaterSource.isStillWater(level.getBlockState(pos))) return 0;
        int given = WaterJarBlockEntity.fillNearbyJars(level, pos, WaterSourcelinkBlockEntity.JAR_RANGE, PER_WATER_BLOCK);
        if (given == 0) return 0;

        // shortcut: a count stays if the water is removed some other way (e.g. a bucket), so new water there starts used; clear counts on block change if that matters.
        LevelChunk chunk = level.getChunkAt(pos);
        Map<Long, Integer> uses = chunk.getData(ArsArche.SIPHON_USES);
        int used = uses.merge(pos.asLong(), 1, Integer::sum);
        if (used >= USES_PER_WATER_BLOCK) {
            uses.remove(pos.asLong());
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        chunk.setUnsaved(true);
        level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.02);
        return given;
    }

    @Override
    protected int getDefaultManaCost() {
        return 15;
    }

    @Override
    protected @NotNull Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAOE.INSTANCE, AugmentPierce.INSTANCE);
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentAOE.INSTANCE, "Siphons a wider area of water.");
        map.put(AugmentPierce.INSTANCE, "Siphons deeper into the water.");
    }

    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.ELEMENTAL_WATER);
    }

    @Override
    public String getBookDescription() {
        return "Turns still water into Water Source for nearby Water Jars. Each water block lasts 3 uses. Flowing water and other fluids give nothing, and nothing is used without a Water Jar in range.";
    }
}
