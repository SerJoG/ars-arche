package com.serjog.arsarche.water;

import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.ArsArcheConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// "platform" is 7x3x7 with a stone floor at y=0. Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class WaterSourcelinkGameTest {
    private static final BlockPos LINK = new BlockPos(3, 1, 3);
    private static final BlockPos LEFT = new BlockPos(1, 1, 3);
    private static final BlockPos RIGHT = new BlockPos(5, 1, 3);
    private static final BlockPos JAR = new BlockPos(3, 1, 5);
    private static final int WAIT = WaterSourcelinkBlockEntity.INTERVAL_TICKS * 2 + 1;

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void generatesFromStillWaterAndKeepsIt(GameTestHelper helper) {
        helper.setBlock(LINK, ArsArche.WATER_SOURCELINK.get());
        helper.setBlock(JAR, ArsArche.WATER_JAR.get());
        helper.setBlock(LEFT, Blocks.WATER);
        helper.setBlock(RIGHT, Blocks.WATER);
        WaterJarBlockEntity jar = helper.getBlockEntity(JAR);

        helper.succeedWhen(() -> {
            int stored = jar.getWaterSource();
            helper.assertTrue(stored > 0, "jar filled");
            // Two still water blocks per interval.
            helper.assertValueEqual(stored % (2 * ArsArcheConfig.SOURCELINK_PER_WATER_BLOCK.getAsInt()), 0, "stored is a multiple of 2 water blocks");
            helper.assertTrue(helper.getBlockState(LEFT).getFluidState().isSource(), "water kept");
        });
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void ignoresFlowingWaterAndLava(GameTestHelper helper) {
        helper.setBlock(LINK, ArsArche.WATER_SOURCELINK.get());
        helper.setBlock(JAR, ArsArche.WATER_JAR.get());
        helper.setBlock(LEFT, Blocks.LAVA);
        helper.setBlock(RIGHT, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        WaterJarBlockEntity jar = helper.getBlockEntity(JAR);

        helper.runAfterDelay(WAIT, () -> {
            helper.assertValueEqual(jar.getWaterSource(), 0, "nothing generated");
            helper.succeed();
        });
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void noJarInRangeDoesNothing(GameTestHelper helper) {
        helper.setBlock(LINK, ArsArche.WATER_SOURCELINK.get());
        helper.setBlock(LEFT, Blocks.WATER);

        helper.runAfterDelay(WAIT, () -> {
            helper.assertTrue(helper.getBlockState(LEFT).getFluidState().isSource(), "water kept");
            helper.succeed();
        });
    }
}
