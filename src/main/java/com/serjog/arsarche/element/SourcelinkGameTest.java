package com.serjog.arsarche.element;

import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// Every element's sourcelink. "platform" is 7x3x7 with a stone floor at y=0. Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class SourcelinkGameTest {
    private static final BlockPos LINK = new BlockPos(3, 1, 3);
    private static final BlockPos LEFT = new BlockPos(1, 1, 3);
    private static final BlockPos RIGHT = new BlockPos(5, 1, 3);
    private static final BlockPos JAR = new BlockPos(3, 1, 5);
    private static final int WAIT = ElementSourcelinkBlockEntity.INTERVAL_TICKS * 2 + 1;

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void waterGeneratesFromStillWaterAndKeepsIt(GameTestHelper helper) {
        generatesAndKeeps(helper, Elements.WATER, Elements.WATER_SOURCELINK, Elements.WATER_JAR, Blocks.WATER);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void fireGeneratesFromStillLavaAndKeepsIt(GameTestHelper helper) {
        generatesAndKeeps(helper, Elements.FIRE, Elements.FIRE_SOURCELINK, Elements.FIRE_JAR, Blocks.LAVA);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void waterIgnoresFlowingWaterAndLava(GameTestHelper helper) {
        ignores(helper, Elements.WATER_SOURCELINK, Elements.WATER_JAR, Blocks.LAVA, Blocks.WATER);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void fireIgnoresFlowingLavaAndWater(GameTestHelper helper) {
        ignores(helper, Elements.FIRE_SOURCELINK, Elements.FIRE_JAR, Blocks.WATER, Blocks.LAVA);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void waterNoJarInRangeDoesNothing(GameTestHelper helper) {
        noJar(helper, Elements.WATER_SOURCELINK, Blocks.WATER);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void fireNoJarInRangeDoesNothing(GameTestHelper helper) {
        noJar(helper, Elements.FIRE_SOURCELINK, Blocks.LAVA);
    }

    private static void generatesAndKeeps(GameTestHelper helper, Element element, ArsArche.SourcelinkBlocks link, ArsArche.JarBlocks jarBlocks, Block source) {
        helper.setBlock(LINK, link.block().get());
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(LEFT, source);
        helper.setBlock(RIGHT, source);
        ElementJarBlockEntity jar = helper.getBlockEntity(JAR);

        helper.succeedWhen(() -> {
            int stored = jar.getSource();
            helper.assertTrue(stored > 0, "jar filled");
            // Two source blocks per pulse.
            helper.assertValueEqual(stored % (2 * element.config().sourcelinkPerBlock().getAsInt()), 0, "stored is a multiple of 2 source blocks");
            helper.assertTrue(helper.getBlockState(LEFT).getFluidState().isSource(), "source block kept");
        });
    }

    /** Only flowing own fluid and the other element's fluid nearby: nothing is made. */
    private static void ignores(GameTestHelper helper, ArsArche.SourcelinkBlocks link, ArsArche.JarBlocks jarBlocks, Block otherFluid, Block ownFluid) {
        helper.setBlock(LINK, link.block().get());
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(LEFT, otherFluid);
        helper.setBlock(RIGHT, ownFluid.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        ElementJarBlockEntity jar = helper.getBlockEntity(JAR);

        helper.runAfterDelay(WAIT, () -> {
            helper.assertValueEqual(jar.getSource(), 0, "nothing generated");
            helper.succeed();
        });
    }

    private static void noJar(GameTestHelper helper, ArsArche.SourcelinkBlocks link, Block source) {
        helper.setBlock(LINK, link.block().get());
        helper.setBlock(LEFT, source);

        helper.runAfterDelay(WAIT, () -> {
            helper.assertTrue(helper.getBlockState(LEFT).getFluidState().isSource(), "source block kept");
            helper.succeed();
        });
    }
}
