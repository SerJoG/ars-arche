package com.serjog.arsarche.element;

import com.serjog.arsarche.ArsArche;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// Needs KubeJS and src/gametest/kubejs; both are set up for ./gradlew runGameTestServer.
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class KubeJSGameTest {
    @GameTest(template = "empty")
    public static void kubeJsScriptCanAddWaterSources(GameTestHelper helper) {
        if (!ModList.get().isLoaded("kubejs")) {
            helper.succeed(); // The CI client run has no KubeJS; the game-test server run does.
            return;
        }
        helper.assertTrue(Elements.WATER.isSource(Blocks.BLUE_ICE.defaultBlockState()), "blue ice added to ars_arche:water_sources by the KubeJS test script");
        helper.succeed();
    }
}
