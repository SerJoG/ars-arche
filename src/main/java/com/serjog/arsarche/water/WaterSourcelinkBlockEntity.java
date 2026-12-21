package com.serjog.arsarche.water;

import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Turns nearby still water into Water Source for nearby Water Jars. Keeps no state: with no jar in range nothing is made. */
public class WaterSourcelinkBlockEntity extends BlockEntity {
    public static final int INTERVAL_TICKS = 100;   // Same cadence Ars sourcelinks use to push Source.
    public static final int PER_WATER_BLOCK = 5;
    public static final int WATER_RANGE = 2;        // 5x3x5 area around the sourcelink.
    public static final int JAR_RANGE = 5;          // Same as Ars sourcelinks.
    /** Blocks that feed the sourcelink; a tag so datapacks and KubeJS can add their own. */
    public static final TagKey<Block> SOURCES = BlockTags.create(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "water_sourcelink_sources"));

    public WaterSourcelinkBlockEntity(BlockPos pos, BlockState state) {
        super(ArsArche.WATER_SOURCELINK_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterSourcelinkBlockEntity link) {
        if (level.getGameTime() % INTERVAL_TICKS != 0 || !(level instanceof ServerLevel server)) return;
        int water = countStillWater(level, pos);
        if (water == 0) return;
        int given = WaterJarBlockEntity.fillNearbyJars(server, pos, JAR_RANGE, water * PER_WATER_BLOCK);
        if (given > 0) {
            server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
        }
    }

    /** Counts tagged blocks; a fluid only counts as a full source block, so flowing water never does. */
    static int countStillWater(Level level, BlockPos pos) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-WATER_RANGE, -1, -WATER_RANGE), pos.offset(WATER_RANGE, 1, WATER_RANGE))) {
            BlockState s = level.getBlockState(p);
            if (s.is(SOURCES) && (s.getFluidState().isEmpty() || s.getFluidState().isSource())) count++;
        }
        return count;
    }
}
