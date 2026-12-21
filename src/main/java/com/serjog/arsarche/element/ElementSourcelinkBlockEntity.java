package com.serjog.arsarche.element;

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

    public final Element element;

    public ElementSourcelinkBlockEntity(BlockPos pos, BlockState state) {
        super(((ElementSourcelinkBlock) state.getBlock()).entityType.get(), pos, state);
        this.element = ((ElementSourcelinkBlock) state.getBlock()).element;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ElementSourcelinkBlockEntity link) {
        if (level.getGameTime() % INTERVAL_TICKS != 0 || !(level instanceof ServerLevel server)) return;
        int sources = countSources(level, pos, link.element);
        if (sources == 0) return;
        int given = ElementJarBlockEntity.fillNearbyJars(server, pos, link.element, JAR_RANGE, sources * link.element.config().sourcelinkPerBlock().getAsInt());
        if (given > 0) {
            server.sendParticles(link.element.particle(), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
        }
    }

    static int countSources(Level level, BlockPos pos, Element element) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-SOURCE_RANGE, -1, -SOURCE_RANGE), pos.offset(SOURCE_RANGE, 1, SOURCE_RANGE))) {
            if (element.isSource(level.getBlockState(p))) count++;
        }
        return count;
    }
}
