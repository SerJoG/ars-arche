package com.serjog.arsarche.water;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.serjog.arsarche.ArsArche;

import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WaterJarBlockEntity extends BlockEntity {
    public static final int CAPACITY = 10000;
    private static final String TAG = "water_source";

    private int waterSource;

    public WaterJarBlockEntity(BlockPos pos, BlockState state) {
        super(ArsArche.WATER_JAR_ENTITY.get(), pos, state);
    }

    /** Same 12 steps as Ars's Source Jar: 0 = empty, 1 = a sliver, then one step per 10%. */
    public static int fillLevel(int amount) {
        if (amount <= 0) return 0;
        return Math.min(amount / 1000 + 1, 11);
    }

    /** Gives up to amount Water Source to Water Jars within range of from, nearest first. Returns how much was given. */
    public static int fillNearbyJars(ServerLevel level, BlockPos from, int range, int amount) {
        List<WaterJarBlockEntity> jars = StreamSupport.stream(BlockPos.betweenClosed(from.offset(-range, -range, -range), from.offset(range, range, range)).spliterator(), false)
                .map(p -> level.getBlockEntity(p) instanceof WaterJarBlockEntity jar ? jar : null)
                .filter(jar -> jar != null)
                .sorted(Comparator.comparingDouble(jar -> jar.getBlockPos().distSqr(from)))
                .toList();
        int given = 0;
        for (WaterJarBlockEntity jar : jars) {
            if (given == amount) break;
            int added = jar.addWaterSource(amount - given);
            if (added > 0) {
                given += added;
                BlockPos p = jar.getBlockPos();
                level.sendParticles(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 8, 0.2, 0.1, 0.2, 0.0);
            }
        }
        return given;
    }

    public int getWaterSource() {
        return waterSource;
    }

    /** Adds (or with a negative amount, removes) Water Source within 0..CAPACITY. Returns the amount actually changed. */
    public int addWaterSource(int amount) {
        int changed = Math.clamp(amount, -waterSource, CAPACITY - waterSource);
        if (changed != 0) {
            waterSource += changed;
            setChanged();
            if (level != null) {
                level.setBlock(worldPosition, getBlockState().setValue(WaterJarBlock.FILL, fillLevel(waterSource)), 3);
            }
        }
        return changed;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG, waterSource);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        waterSource = Math.clamp(tag.getInt(TAG), 0, CAPACITY);
    }

    // Item <-> block contents use Ars's fill component, so a broken jar keeps its Water Source like Ars's jar does.
    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        waterSource = Math.clamp(input.getOrDefault(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(0)).amount(), 0, CAPACITY);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (waterSource != 0) {
            components.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(waterSource));
        }
    }
}
