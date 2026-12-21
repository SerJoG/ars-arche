package com.serjog.arsarche.water;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

// Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class WaterJarGameTest {
    @GameTest(template = "empty")
    public static void fillsClampsAndShowsLevel(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ArsArche.WATER_JAR.get());
        WaterJarBlockEntity jar = helper.getBlockEntity(pos);

        helper.assertValueEqual(jar.addWaterSource(1500), 1500, "added");
        helper.assertBlockProperty(pos, WaterJarBlock.FILL, 2);
        helper.assertValueEqual(jar.addWaterSource(20000), WaterJarBlockEntity.CAPACITY - 1500, "added past capacity");
        helper.assertBlockProperty(pos, WaterJarBlock.FILL, 11);
        helper.assertValueEqual(jar.addWaterSource(-20000), -WaterJarBlockEntity.CAPACITY, "removed past empty");
        helper.assertBlockProperty(pos, WaterJarBlock.FILL, 0);

        // Ars Nouveau moves Source only through this capability; the Water Jar must not expose it.
        helper.assertTrue(helper.getLevel().getCapability(CapabilityRegistry.SOURCE_CAPABILITY, helper.absolutePos(pos), null) == null,
                "Water Jar must not accept Ars Source");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void brokenJarKeepsContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ArsArche.WATER_JAR.get());
        helper.<WaterJarBlockEntity>getBlockEntity(pos).addWaterSource(3000);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);

        ItemEntity drop = helper.getEntities(EntityType.ITEM).getFirst();
        helper.assertTrue(drop.getItem().is(ArsArche.WATER_JAR.asItem()), "drops a Water Jar");
        helper.assertValueEqual(BlockFillContents.get(drop.getItem()), 3000, "dropped jar contents");
        helper.succeed();
    }
}
