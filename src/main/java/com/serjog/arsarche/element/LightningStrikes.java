package com.serjog.arsarche.element;

import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * A lightning strike on a rod (block tag ars_arche:lightning_rods) gives each Lightning Sourcelink within
 * {@link #STRIKE_RANGE} of the rod a burst of Lightning Source for its jars. Lightning has no passive source blocks.
 */
@EventBusSubscriber(modid = ArsArche.MODID)
public final class LightningStrikes {
    public static final TagKey<Block> RODS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "lightning_rods"));
    public static final int STRIKE_RANGE = 4; // rods often stand on a roof above the sourcelink

    @SubscribeEvent
    static void onBoltTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || bolt.tickCount != 1 || !(bolt.level() instanceof ServerLevel level)) return;
        // Storms put the bolt on top of the rod (vanilla's strike spot is just below the bolt); /summon with the rod's
        // own coordinates (what tab-completion fills in) puts it inside the rod, so check both.
        BlockPos below = BlockPos.containing(bolt.position().subtract(0, 1.0E-6, 0));
        if (level.getBlockState(below).is(RODS)) strike(level, below);
        else if (level.getBlockState(bolt.blockPosition()).is(RODS)) strike(level, bolt.blockPosition());
    }

    /** Gives every Lightning Sourcelink near the rod its burst; returns how much Source the jars took. */
    public static int strike(ServerLevel level, BlockPos rod) {
        int given = 0, perStrike = Elements.LIGHTNING.config().sourcelinkPerBlock().getAsInt();
        for (BlockPos p : BlockPos.betweenClosed(rod.offset(-STRIKE_RANGE, -STRIKE_RANGE, -STRIKE_RANGE), rod.offset(STRIKE_RANGE, STRIKE_RANGE, STRIKE_RANGE))) {
            if (!(level.getBlockEntity(p) instanceof ElementSourcelinkBlockEntity link) || link.element != Elements.LIGHTNING) continue;
            Elements.LIGHTNING.burst(level, p); // shows the strike was caught, even with no jar to fill
            int took = ElementJarBlockEntity.fillNearbyJars(level, p, Elements.LIGHTNING, ElementSourcelinkBlockEntity.JAR_RANGE, perStrike);
            if (took > 0) Elements.LIGHTNING.orb(level, rod, p.immutable());
            given += took;
        }
        return given;
    }

    private LightningStrikes() {}
}
