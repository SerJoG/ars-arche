package com.serjog.arsarche.element;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Turns its element's source blocks nearby into Source for nearby jars of that element. Keeps no state: with no jar in range nothing is made. */
public class ElementSourcelinkBlockEntity extends BlockEntity {
    public static final int INTERVAL_TICKS = 100;   // Same cadence Ars sourcelinks use to push Source.
    public static final int SOURCE_RANGE = 2;       // 5x3x5 area around the sourcelink.
    public static final int JAR_RANGE = 5;          // Same as Ars sourcelinks.
    private static final int ORBS_IN = 3;            // Orbs from source blocks into the sourcelink per pulse; more is just noise.

    public final Element element;

    public ElementSourcelinkBlockEntity(BlockPos pos, BlockState state) {
        super(((ElementSourcelinkBlock) state.getBlock()).entityType.get(), pos, state);
        this.element = ((ElementSourcelinkBlock) state.getBlock()).element;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ElementSourcelinkBlockEntity link) {
        if (level.getGameTime() % INTERVAL_TICKS != 0 || !(level instanceof ServerLevel server)) return;
        List<BlockPos> sources = findSources(level, pos, link.element);
        if (sources.isEmpty()) return;
        int given = ElementJarBlockEntity.fillNearbyJars(server, pos, link.element, JAR_RANGE, sources.size() * link.element.config().sourcelinkPerBlock().getAsInt());
        if (given > 0) {
            Util.shuffle(sources, level.random);
            sources.stream().limit(ORBS_IN).forEach(p -> link.element.orb(server, p, pos));
        }
    }

    static List<BlockPos> findSources(Level level, BlockPos pos, Element element) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-SOURCE_RANGE, -1, -SOURCE_RANGE), pos.offset(SOURCE_RANGE, 1, SOURCE_RANGE))) {
            if (element.isSource(level.getBlockState(p))) found.add(p.immutable());
        }
        return found;
    }
}
