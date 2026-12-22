package com.serjog.arsarche.element;

import java.util.Map;

import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Lightning's glyph: cast on a lightning rod (block tag ars_arche:lightning_rods) during a thunderstorm, it draws
 * Lightning Source from the storm into nearby Lightning Jars. The rod is kept, then needs to cool down.
 */
public class EffectLightningSiphon extends EffectSiphon {
    public EffectLightningSiphon() {
        super(Elements.LIGHTNING);
    }

    /** Rods only; the siphon_result data map isn't used, since the rod never changes. */
    @Override
    public SiphonResult resultFor(BlockState state) {
        return state.is(LightningStrikes.RODS) ? new SiphonResult(element().id(), state.getBlock(), 1, ItemStack.EMPTY) : null;
    }

    @Override
    public int siphon(ServerLevel level, BlockPos pos) {
        if (!level.isThundering() || resultFor(level.getBlockState(pos)) == null) return 0;
        LevelChunk chunk = level.getChunkAt(pos);
        Map<Long, Long> readyAt = chunk.getData(ArsArche.ROD_COOLDOWNS);
        long now = level.getGameTime();
        if (now < readyAt.getOrDefault(pos.asLong(), 0L)) return 0;
        int given = ElementJarBlockEntity.fillNearbyJars(level, pos, element(), ElementSourcelinkBlockEntity.JAR_RANGE, element().config().siphonPerUse().getAsInt());
        if (given == 0) return 0;
        readyAt.values().removeIf(t -> t <= now); // forget rods that have cooled down
        readyAt.put(pos.asLong(), now + Elements.LIGHTNING_ROD_COOLDOWN.getAsInt() * 20L);
        chunk.setUnsaved(true);
        element().burst(level, pos);
        return given;
    }

    @Override
    public String getBookDescription() {
        return "Cast on a lightning rod during a thunderstorm to draw Lightning Source from the storm into nearby Lightning Jars. The rod then needs to cool down.";
    }
}
