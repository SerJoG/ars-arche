package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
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
    public static void earthDegradesGrassToDirtToCoarseDirt(GameTestHelper helper) {
        helper.setBlock(JAR, Elements.EARTH_JAR.block().get());
        helper.setBlock(SOURCE, Blocks.GRASS_BLOCK);
        int perUse = Elements.EARTH.config().siphonPerUse().getAsInt();
        BlockPos at = helper.absolutePos(SOURCE);

        helper.assertValueEqual(Elements.EARTH_SIPHON.siphon(helper.getLevel(), at), perUse, "grass");
        helper.assertBlockPresent(Blocks.DIRT, SOURCE);
        helper.assertValueEqual(Elements.EARTH_SIPHON.siphon(helper.getLevel(), at), perUse, "dirt");
        helper.assertBlockPresent(Blocks.COARSE_DIRT, SOURCE);
        helper.assertValueEqual(Elements.EARTH_SIPHON.siphon(helper.getLevel(), at), 0, "coarse dirt gives nothing");
        helper.assertValueEqual(helper.<ElementJarBlockEntity>getBlockEntity(JAR).getSource(), 2 * perUse, "jar");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void earthNoJarKeepsTheGrass(GameTestHelper helper) {
        helper.setBlock(SOURCE, Blocks.GRASS_BLOCK);
        helper.assertValueEqual(Elements.EARTH_SIPHON.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "given");
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, SOURCE);
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void lightCrumblesGlowstoneToDustOnLastUse(GameTestHelper helper) {
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(Elements.LIGHT_SIPHON.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, Elements.LIGHT_JAR.block().get());
        helper.setBlock(SOURCE, Blocks.GLOWSTONE);
        BlockPos at = helper.absolutePos(SOURCE);
        int perUse = Elements.LIGHT.config().siphonPerUse().getAsInt();

        for (int use = 1; use <= 3; use++) {
            helper.assertBlockPresent(Blocks.GLOWSTONE, SOURCE);
            helper.assertValueEqual(Elements.LIGHT_SIPHON.siphon(helper.getLevel(), at), perUse, "given on use " + use);
        }
        helper.assertBlockPresent(Blocks.AIR, SOURCE);
        helper.assertItemEntityCountIs(Items.GLOWSTONE_DUST, SOURCE, 2, 2);
        helper.assertValueEqual(helper.<ElementJarBlockEntity>getBlockEntity(JAR).getSource(), 3 * perUse, "jar");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void lightNoJarKeepsTheGlowstone(GameTestHelper helper) {
        helper.setBlock(SOURCE, Blocks.GLOWSTONE);
        helper.assertValueEqual(Elements.LIGHT_SIPHON.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "given");
        helper.assertBlockPresent(Blocks.GLOWSTONE, SOURCE);
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void lightIgnoresNetherrackAndSeaLanterns(GameTestHelper helper) {
        ignores(helper, Elements.LIGHT_SIPHON, Elements.LIGHT_JAR, Blocks.NETHERRACK.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
    }

    @GameTest(template = "platform")
    public static void darknessFadesSculkToDeepslateOnLastUse(GameTestHelper helper) {
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(Elements.DARKNESS_SIPHON.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, Elements.DARKNESS_JAR.block().get());
        helper.setBlock(SOURCE, Blocks.SCULK);
        BlockPos at = helper.absolutePos(SOURCE);
        int perUse = Elements.DARKNESS.config().siphonPerUse().getAsInt();

        for (int use = 1; use <= 3; use++) {
            helper.assertBlockPresent(Blocks.SCULK, SOURCE);
            helper.assertValueEqual(Elements.DARKNESS_SIPHON.siphon(helper.getLevel(), at), perUse, "given on use " + use);
        }
        helper.assertBlockPresent(Blocks.DEEPSLATE, SOURCE);
        helper.assertValueEqual(Elements.DARKNESS_SIPHON.siphon(helper.getLevel(), at), 0, "deepslate gives nothing");
        helper.assertValueEqual(helper.<ElementJarBlockEntity>getBlockEntity(JAR).getSource(), 3 * perUse, "jar");
        helper.assertTrue(Elements.DARKNESS_SIPHON.getSchools().contains(Elements.DARKNESS_SCHOOL), "darkness school");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void darknessNoJarKeepsTheSculk(GameTestHelper helper) {
        helper.setBlock(SOURCE, Blocks.SCULK);
        helper.assertValueEqual(Elements.DARKNESS_SIPHON.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "given");
        helper.assertBlockPresent(Blocks.SCULK, SOURCE);
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void darknessIgnoresDeepslateAndSculkCatalysts(GameTestHelper helper) {
        ignores(helper, Elements.DARKNESS_SIPHON, Elements.DARKNESS_JAR, Blocks.DEEPSLATE.defaultBlockState(), Blocks.SCULK_CATALYST.defaultBlockState());
    }

    /** Own batch: the thunderstorm is world-wide, so no other test runs during it. */
    @GameTest(template = "platform", batch = "thunderstorm", timeoutTicks = 900)
    public static void lightningSiphonsRodsInThunderstormsWithCooldown(GameTestHelper helper) {
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(Elements.LIGHTNING_SIPHON.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, Elements.LIGHTNING_JAR.block().get());
        helper.setBlock(SOURCE, Blocks.LIGHTNING_ROD);
        helper.setBlock(OTHER, Blocks.COPPER_BLOCK);
        ServerLevel level = helper.getLevel();
        BlockPos rod = helper.absolutePos(SOURCE);
        int perUse = Elements.LIGHTNING.config().siphonPerUse().getAsInt();
        helper.assertValueEqual(Elements.LIGHTNING_SIPHON.siphon(level, rod), 0, "clear weather");
        level.setWeatherParameters(0, 6000, true, true);

        // Rain and thunder fade in over about 100 ticks before the world counts as thundering.
        helper.runAfterDelay(120, () -> {
            helper.assertValueEqual(Elements.LIGHTNING_SIPHON.siphon(level, helper.absolutePos(OTHER)), 0, "not a rod");
            helper.assertValueEqual(Elements.LIGHTNING_SIPHON.siphon(level, rod), perUse, "first use");
            helper.assertValueEqual(Elements.LIGHTNING_SIPHON.siphon(level, rod), 0, "cooling down");
            helper.assertBlockPresent(Blocks.LIGHTNING_ROD, SOURCE);
            helper.runAfterDelay(Elements.LIGHTNING_ROD_COOLDOWN.getAsInt() * 20L + 1, () -> {
                helper.assertValueEqual(Elements.LIGHTNING_SIPHON.siphon(level, rod), perUse, "cooled down");
                level.setWeatherParameters(6000, 0, false, false);
                helper.assertValueEqual(helper.<ElementJarBlockEntity>getBlockEntity(JAR).getSource(), 2 * perUse, "jar");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "platform")
    public static void waterIgnoresFlowingWaterAndLava(GameTestHelper helper) {
        ignores(helper, Elements.WATER_SIPHON, Elements.WATER_JAR, flowing(Blocks.WATER), Blocks.LAVA.defaultBlockState());
    }

    @GameTest(template = "platform")
    public static void fireIgnoresFlowingLavaAndWater(GameTestHelper helper) {
        ignores(helper, Elements.FIRE_SIPHON, Elements.FIRE_JAR, flowing(Blocks.LAVA), Blocks.WATER.defaultBlockState());
    }

    @GameTest(template = "platform")
    public static void earthIgnoresCoarseDirtAndWater(GameTestHelper helper) {
        ignores(helper, Elements.EARTH_SIPHON, Elements.EARTH_JAR, Blocks.COARSE_DIRT.defaultBlockState(), Blocks.WATER.defaultBlockState());
    }

    private static BlockState flowing(Block fluid) {
        return fluid.defaultBlockState().setValue(LiquidBlock.LEVEL, 1);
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

    /** Blocks the glyph must not take (e.g. flowing fluid, another element's source) give nothing. */
    private static void ignores(GameTestHelper helper, EffectSiphon siphon, ArsArche.JarBlocks jarBlocks, BlockState first, BlockState second) {
        helper.setBlock(JAR, jarBlocks.block().get());
        helper.setBlock(SOURCE, first);
        helper.setBlock(OTHER, second);
        helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(SOURCE)), 0, "first block");
        helper.assertValueEqual(siphon.siphon(helper.getLevel(), helper.absolutePos(OTHER)), 0, "second block");
        helper.succeed();
    }
}
