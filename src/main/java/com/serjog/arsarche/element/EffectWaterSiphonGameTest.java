package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class EffectWaterSiphonGameTest {
    private static final BlockPos WATER = new BlockPos(1, 1, 3);
    private static final BlockPos JAR = new BlockPos(3, 1, 3);

    @GameTest(template = "platform")
    public static void drainsWaterOnThirdUse(GameTestHelper helper) {
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(Elements.WATER_SIPHON.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, Elements.WATER_BLOCKS.jar().get());
        helper.setBlock(WATER, Blocks.WATER);
        ElementJarBlockEntity jar = helper.getBlockEntity(JAR);

        for (int use = 1; use <= Elements.WATER.config().siphonUsesPerBlock().getAsInt(); use++) {
            helper.assertTrue(helper.getBlockState(WATER).getFluidState().isSource(), "water still there before use " + use);
            helper.assertValueEqual(Elements.WATER_SIPHON.siphon(helper.getLevel(), helper.absolutePos(WATER)), Elements.WATER.config().siphonPerUse().getAsInt(), "given on use " + use);
        }
        helper.assertBlockPresent(Blocks.AIR, WATER);
        helper.assertValueEqual(jar.getSource(), Elements.WATER.config().siphonUsesPerBlock().getAsInt() * Elements.WATER.config().siphonPerUse().getAsInt(), "jar");
        // One use yields less than a sourcelink makes from that block in a minute.
        int sourcelinkPerMinute = Elements.WATER.config().sourcelinkPerBlock().getAsInt() * 1200 / ElementSourcelinkBlockEntity.INTERVAL_TICKS;
        helper.assertTrue(Elements.WATER.config().siphonPerUse().getAsInt() < sourcelinkPerMinute, "glyph yields less than the sourcelink");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void noJarKeepsTheWater(GameTestHelper helper) {
        helper.setBlock(WATER, Blocks.WATER);
        helper.assertValueEqual(Elements.WATER_SIPHON.siphon(helper.getLevel(), helper.absolutePos(WATER)), 0, "given");
        helper.assertTrue(helper.getBlockState(WATER).getFluidState().isSource(), "water kept");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void ignoresFlowingWaterAndLava(GameTestHelper helper) {
        helper.setBlock(JAR, Elements.WATER_BLOCKS.jar().get());
        helper.setBlock(WATER, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        BlockPos lava = new BlockPos(5, 1, 3);
        helper.setBlock(lava, Blocks.LAVA);

        helper.assertValueEqual(Elements.WATER_SIPHON.siphon(helper.getLevel(), helper.absolutePos(WATER)), 0, "flowing water");
        helper.assertValueEqual(Elements.WATER_SIPHON.siphon(helper.getLevel(), helper.absolutePos(lava)), 0, "lava");
        helper.succeed();
    }
}
