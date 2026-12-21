package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// Every element's siphon glyph. Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class SiphonGameTest {
    private static final BlockPos SOURCE = new BlockPos(1, 1, 3);
    private static final BlockPos OTHER = new BlockPos(5, 1, 3);
    private static final BlockPos JAR = new BlockPos(3, 1, 3);

    @GameTest(template = "platform")
    public static void waterDrainsOnLastUse(GameTestHelper helper) {
        drainsOnLastUse(helper, Elements.WATER_SIPHON, Elements.WATER_JAR, Blocks.WATER);
    }

    @GameTest(template = "platform")
    public static void fireDrainsOnLastUse(GameTestHelper helper) {
        drainsOnLastUse(helper, Elements.FIRE_SIPHON, Elements.FIRE_JAR, Blocks.LAVA);
    }

    @GameTest(template = "platform")
    public static void waterNoJarKeepsTheSource(GameTestHelper helper) {
        noJarKeeps(helper, Elements.WATER_SIPHON, Blocks.WATER);
    }

    @GameTest(template = "platform")
    public static void fireNoJarKeepsTheSource(GameTestHelper helper) {
        noJarKeeps(helper, Elements.FIRE_SIPHON, Blocks.LAVA);
    }

    @GameTest(template = "platform")
    public static void waterIgnoresFlowingWaterAndLava(GameTestHelper helper) {
        ignores(helper, Elements.WATER_SIPHON, Elements.WATER_JAR, Blocks.WATER, Blocks.LAVA);
    }

    @GameTest(template = "platform")
    public static void fireIgnoresFlowingLavaAndWater(GameTestHelper helper) {
        ignores(helper, Elements.FIRE_SIPHON, Elements.FIRE_JAR, Blocks.LAVA, Blocks.WATER);
    }

    private static void drainsOnLastUse(GameTestHelper helper, EffectSiphon siphon, ArsArche.JarBlocks jarBlocks, Block source) {
        Element element = siphon.element();
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(siphon.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(SOURCE, source);
        ElementJarBlockEntity jar = helper.getBlockEntity(JAR);
        int perUse = element.config().siphonPerUse().getAsInt(), uses = siphon.resultFor(source.defaultBlockState()).uses();

        for (int use = 1; use <= uses; use++) {
            helper.assertTrue(helper.getBlockState(SOURCE).getFluidState().isSource(), "source still there before use " + use);
            helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), perUse, "given on use " + use);
        }
        helper.assertBlockPresent(Blocks.AIR, SOURCE);
        helper.assertValueEqual(jar.getSource(), uses * perUse, "jar");
        // One use yields less than a sourcelink makes from that block in a minute.
        int sourcelinkPerMinute = element.config().sourcelinkPerBlock().getAsInt() * 1200 / ElementSourcelinkBlockEntity.INTERVAL_TICKS;
        helper.assertTrue(perUse < sourcelinkPerMinute, "glyph yields less than the sourcelink");
        helper.succeed();
    }

    private static void noJarKeeps(GameTestHelper helper, EffectSiphon siphon, Block source) {
        helper.setBlock(SOURCE, source);
        helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "given");
        helper.assertTrue(helper.getBlockState(SOURCE).getFluidState().isSource(), "source kept");
        helper.succeed();
    }

    /** Flowing own fluid and the other element's fluid give nothing. */
    private static void ignores(GameTestHelper helper, EffectSiphon siphon, ArsArche.JarBlocks jarBlocks, Block ownFluid, Block otherFluid) {
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(SOURCE, ownFluid.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        helper.setBlock(OTHER, otherFluid);
        helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "flowing");
        helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(OTHER)), 0, "other element's fluid");
        helper.succeed();
    }
}
