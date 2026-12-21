package com.serjog.arsarche.element;

import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ElementJarBlockEntity extends BlockEntity {
    public static final int CAPACITY = 10000;

    public final Element element;
    public final boolean creative;
    private int source;

    public ElementJarBlockEntity(BlockPos pos, BlockState state) {
        super(((ElementJarBlock) state.getBlock()).entityType.get(), pos, state);
        this.element = ((ElementJarBlock) state.getBlock()).element;
        this.creative = ((ElementJarBlock) state.getBlock()).creative;
    }

    /** Same 12 steps as Ars's Source Jar: 0 = empty, 1 = a sliver, then one step per 10%. */
    public static int fillLevel(int amount) {
        if (amount <= 0) return 0;
        return Math.min(amount / 1000 + 1, 11);
    }

    /** Gives up to amount of element's Source to that element's jars within range of from, nearest first, with an orb to each. Returns how much was given. */
    public static int fillNearbyJars(ServerLevel level, BlockPos from, Element element, int range, int amount) {
        List<ElementJarBlockEntity> jars = StreamSupport.stream(BlockPos.betweenClosed(from.offset(-range, -range, -range), from.offset(range, range, range)).spliterator(), false)
                .map(p -> level.getBlockEntity(p) instanceof ElementJarBlockEntity jar && jar.element == element ? jar : null)
                .filter(jar -> jar != null)
                .sorted(Comparator.comparingDouble(jar -> jar.getBlockPos().distSqr(from)))
                .toList();
        int given = 0;
        for (ElementJarBlockEntity jar : jars) {
            if (given == amount) break;
            int added = jar.addSource(amount - given);
            if (added > 0) {
                given += added;
                element.orb(level, from, jar.getBlockPos());
                element.burst(level, jar.getBlockPos());
            }
        }
        return given;
    }

    public int getSource() {
        return creative ? CAPACITY : source;
    }

    /** Adds (or with a negative amount, removes) Source within 0..CAPACITY. Returns the amount actually changed; a creative jar takes and gives any amount. */
    public int addSource(int amount) {
        if (creative) return amount;
        int changed = Math.clamp(amount, -source, CAPACITY - source);
        if (changed != 0) {
            source += changed;
            setChanged();
            if (level != null) {
                level.setBlock(worldPosition, getBlockState().setValue(ElementJarBlock.FILL, fillLevel(source)), 3);
            }
        }
        return changed;
    }

    // NBT key per element ("water_source"), kept from before the elements were shared.
    private String tagKey() {
        return element.id() + "_source";
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(tagKey(), source);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        source = Math.clamp(tag.getInt(tagKey()), 0, CAPACITY);
    }

    // Item <-> block contents use Ars's fill component, so a broken jar keeps its Source like Ars's jar does.
    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        source = Math.clamp(input.getOrDefault(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(0)).amount(), 0, CAPACITY);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (source != 0 && !creative) {
            components.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(source));
        }
    }
}
