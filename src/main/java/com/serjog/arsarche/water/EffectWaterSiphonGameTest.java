package com.serjog.arsarche.water;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.ArsArcheConfig;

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
        helper.assertTrue(GlyphRegistry.getSpellpartMap().containsKey(EffectWaterSiphon.INSTANCE.getRegistryName()), "glyph registered");
        helper.setBlock(JAR, ArsArche.WATER_JAR.get());
        helper.setBlock(WATER, Blocks.WATER);
        WaterJarBlockEntity jar = helper.getBlockEntity(JAR);

        for (int use = 1; use <= ArsArcheConfig.SIPHON_USES_PER_WATER_BLOCK.getAsInt(); use++) {
            helper.assertTrue(helper.getBlockState(WATER).getFluidState().isSource(), "water still there before use " + use);
            helper.assertValueEqual(EffectWaterSiphon.siphon(helper.getLevel(), helper.absolutePos(WATER)), ArsArcheConfig.SIPHON_PER_USE.getAsInt(), "given on use " + use);
        }
        helper.assertBlockPresent(Blocks.AIR, WATER);
        helper.assertValueEqual(jar.getWaterSource(), ArsArcheConfig.SIPHON_USES_PER_WATER_BLOCK.getAsInt() * ArsArcheConfig.SIPHON_PER_USE.getAsInt(), "jar");
        // One use yields less than a sourcelink makes from that block in a minute.
        int sourcelinkPerMinute = ArsArcheConfig.SOURCELINK_PER_WATER_BLOCK.getAsInt() * 1200 / WaterSourcelinkBlockEntity.INTERVAL_TICKS;
        helper.assertTrue(ArsArcheConfig.SIPHON_PER_USE.getAsInt() < sourcelinkPerMinute, "glyph yields less than the sourcelink");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void noJarKeepsTheWater(GameTestHelper helper) {
        helper.setBlock(WATER, Blocks.WATER);
        helper.assertValueEqual(EffectWaterSiphon.siphon(helper.getLevel(), helper.absolutePos(WATER)), 0, "given");
        helper.assertTrue(helper.getBlockState(WATER).getFluidState().isSource(), "water kept");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void ignoresFlowingWaterAndLava(GameTestHelper helper) {
        helper.setBlock(JAR, ArsArche.WATER_JAR.get());
        helper.setBlock(WATER, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        BlockPos lava = new BlockPos(5, 1, 3);
        helper.setBlock(lava, Blocks.LAVA);

        helper.assertValueEqual(EffectWaterSiphon.siphon(helper.getLevel(), helper.absolutePos(WATER)), 0, "flowing water");
        helper.assertValueEqual(EffectWaterSiphon.siphon(helper.getLevel(), helper.absolutePos(lava)), 0, "lava");
        helper.succeed();
    }
}
