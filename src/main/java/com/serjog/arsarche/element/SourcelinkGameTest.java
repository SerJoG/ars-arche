package com.serjog.arsarche.element;

import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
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
    public static void earthGeneratesFromGrassAndKeepsIt(GameTestHelper helper) {
        generatesAndKeeps(helper, Elements.EARTH, Elements.EARTH_SOURCELINK, Elements.EARTH_JAR, Blocks.GRASS_BLOCK);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void lightGeneratesFromGlowstoneAndKeepsIt(GameTestHelper helper) {
        generatesAndKeeps(helper, Elements.LIGHT, Elements.LIGHT_SOURCELINK, Elements.LIGHT_JAR, Blocks.GLOWSTONE);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void lightIgnoresOtherLightBlocks(GameTestHelper helper) {
        ignores(helper, Elements.LIGHT_SOURCELINK, Elements.LIGHT_JAR, Blocks.SEA_LANTERN.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState());
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void lightNoJarInRangeDoesNothing(GameTestHelper helper) {
        noJar(helper, Elements.LIGHT_SOURCELINK, Blocks.GLOWSTONE);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void darknessGeneratesFromSculkAndKeepsIt(GameTestHelper helper) {
        generatesAndKeeps(helper, Elements.DARKNESS, Elements.DARKNESS_SOURCELINK, Elements.DARKNESS_JAR, Blocks.SCULK);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void darknessIgnoresDeepslateAndSculkCatalysts(GameTestHelper helper) {
        ignores(helper, Elements.DARKNESS_SOURCELINK, Elements.DARKNESS_JAR, Blocks.DEEPSLATE.defaultBlockState(), Blocks.SCULK_CATALYST.defaultBlockState());
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void darknessNoJarInRangeDoesNothing(GameTestHelper helper) {
        noJar(helper, Elements.DARKNESS_SOURCELINK, Blocks.SCULK);
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void waterIgnoresFlowingWaterAndLava(GameTestHelper helper) {
        ignores(helper, Elements.WATER_SOURCELINK, Elements.WATER_JAR, Blocks.LAVA.defaultBlockState(), flowing(Blocks.WATER));
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void fireIgnoresFlowingLavaAndWater(GameTestHelper helper) {
        ignores(helper, Elements.FIRE_SOURCELINK, Elements.FIRE_JAR, Blocks.WATER.defaultBlockState(), flowing(Blocks.LAVA));
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void earthIgnoresDirtAndCoarseDirt(GameTestHelper helper) {
        ignores(helper, Elements.EARTH_SOURCELINK, Elements.EARTH_JAR, Blocks.DIRT.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState());
    }

    @GameTest(template = "platform", timeoutTicks = 300)
    public static void earthNoJarInRangeDoesNothing(GameTestHelper helper) {
        noJar(helper, Elements.EARTH_SOURCELINK, Blocks.GRASS_BLOCK);
    }

    private static BlockState flowing(Block fluid) {
        return fluid.defaultBlockState().setValue(LiquidBlock.LEVEL, 1);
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
            helper.assertTrue(element.isSource(helper.getBlockState(LEFT)), "source block kept");
        });
    }

    /** Only blocks that don't count nearby (e.g. flowing fluid, another element's source): nothing is made. */
    private static void ignores(GameTestHelper helper, ArsArche.SourcelinkBlocks link, ArsArche.JarBlocks jarBlocks, BlockState left, BlockState right) {
        helper.setBlock(LINK, link.block().get());
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(LEFT, left);
        helper.setBlock(RIGHT, right);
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
            helper.assertTrue(link.block().get().element.isSource(helper.getBlockState(LEFT)), "source block kept");
            helper.succeed();
        });
    }
}
