package com.serjog.arsarche.element;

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
        helper.setBlock(pos, Elements.WATER_BLOCKS.jar().get());
        ElementJarBlockEntity jar = helper.getBlockEntity(pos);

        helper.assertValueEqual(jar.addSource(1500), 1500, "added");
        helper.assertBlockProperty(pos, ElementJarBlock.FILL, 2);
        helper.assertValueEqual(jar.addSource(20000), ElementJarBlockEntity.CAPACITY - 1500, "added past capacity");
        helper.assertBlockProperty(pos, ElementJarBlock.FILL, 11);
        helper.assertValueEqual(jar.addSource(-20000), -ElementJarBlockEntity.CAPACITY, "removed past empty");
        helper.assertBlockProperty(pos, ElementJarBlock.FILL, 0);

        // Ars Nouveau moves Source only through this capability; the Water Jar must not expose it.
        helper.assertTrue(helper.getLevel().getCapability(CapabilityRegistry.SOURCE_CAPABILITY, helper.absolutePos(pos), null) == null,
                "Water Jar must not accept Ars Source");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void brokenJarKeepsContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Elements.WATER_BLOCKS.jar().get());
        helper.<ElementJarBlockEntity>getBlockEntity(pos).addSource(3000);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);

        ItemEntity drop = helper.getEntities(EntityType.ITEM).getFirst();
        helper.assertTrue(drop.getItem().is(Elements.WATER_BLOCKS.jar().asItem()), "drops a Water Jar");
        helper.assertValueEqual(BlockFillContents.get(drop.getItem()), 3000, "dropped jar contents");
        helper.succeed();
    }
}
