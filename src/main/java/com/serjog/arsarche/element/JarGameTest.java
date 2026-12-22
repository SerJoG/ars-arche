package com.serjog.arsarche.element;

import java.util.List;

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

// Every element's jar. Run with ./gradlew runGameTestServer
@GameTestHolder(ArsArche.MODID)
@PrefixGameTestTemplate(false)
public class JarGameTest {
    private static final List<ArsArche.JarBlocks> JARS = List.of(Elements.WATER_JAR, Elements.FIRE_JAR, Elements.EARTH_JAR, Elements.LIGHT_JAR, Elements.DARKNESS_JAR, Elements.LIGHTNING_JAR, Elements.WIND_JAR);

    @GameTest(template = "empty")
    public static void fillsClampsAndShowsLevel(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (ArsArche.JarBlocks jarBlocks : JARS) {
            helper.setBlock(pos, jarBlocks.block().get());
            ElementJarBlockEntity jar = helper.getBlockEntity(pos);
            String name = jarBlocks.block().getId().getPath();

            helper.assertValueEqual(jar.addSource(1500), 1500, name + " added");
            helper.assertBlockProperty(pos, ElementJarBlock.FILL, 2);
            helper.assertValueEqual(jar.addSource(20000), ElementJarBlockEntity.CAPACITY - 1500, name + " added past capacity");
            helper.assertBlockProperty(pos, ElementJarBlock.FILL, 11);
            helper.assertValueEqual(helper.getBlockState(pos).getLightEmission(), jarBlocks.block().get().element.light(), name + " light when full");
            helper.assertValueEqual(jar.addSource(-20000), -ElementJarBlockEntity.CAPACITY, name + " removed past empty");
            helper.assertBlockProperty(pos, ElementJarBlock.FILL, 0);
            helper.assertValueEqual(helper.getBlockState(pos).getLightEmission(), jarBlocks.block().get().element.jarBaseLight(), name + " light when empty");
            // Ars Nouveau moves Source only through this capability; elemental jars must not expose it.
            helper.assertTrue(helper.getLevel().getCapability(CapabilityRegistry.SOURCE_CAPABILITY, helper.absolutePos(pos), null) == null,
                    name + " must not accept Ars Source");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void brokenJarKeepsContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (ArsArche.JarBlocks jarBlocks : JARS) {
            helper.setBlock(pos, jarBlocks.block().get());
            helper.<ElementJarBlockEntity>getBlockEntity(pos).addSource(3000);
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);

            ItemEntity drop = helper.getEntities(EntityType.ITEM).stream().filter(e -> e.getItem().is(jarBlocks.block().asItem())).findFirst()
                    .orElseThrow(() -> new AssertionError(jarBlocks.block().getId() + " dropped no jar"));
            helper.assertValueEqual(BlockFillContents.get(drop.getItem()), 3000, jarBlocks.block().getId().getPath() + " dropped contents");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void jarsOnlyTakeTheirOwnElement(GameTestHelper helper) {
        BlockPos waterPos = new BlockPos(0, 1, 1), firePos = new BlockPos(2, 1, 1);
        helper.setBlock(waterPos, Elements.WATER_JAR.block().get());
        helper.setBlock(firePos, Elements.FIRE_JAR.block().get());
        ElementJarBlockEntity water = helper.getBlockEntity(waterPos), fire = helper.getBlockEntity(firePos);

        ElementJarBlockEntity.fillNearbyJars(helper.getLevel(), helper.absolutePos(waterPos), Elements.WATER, 5, 500);
        ElementJarBlockEntity.fillNearbyJars(helper.getLevel(), helper.absolutePos(waterPos), Elements.FIRE, 5, 300);
        helper.assertValueEqual(water.getSource(), 500, "water jar");
        helper.assertValueEqual(fire.getSource(), 300, "fire jar");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void creativeJarsStayFull(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (ArsArche.JarBlocks jarBlocks : List.of(Elements.CREATIVE_WATER_JAR, Elements.CREATIVE_FIRE_JAR, Elements.CREATIVE_EARTH_JAR, Elements.CREATIVE_LIGHT_JAR, Elements.CREATIVE_DARKNESS_JAR, Elements.CREATIVE_LIGHTNING_JAR, Elements.CREATIVE_WIND_JAR)) {
            helper.setBlock(pos, jarBlocks.block().get());
            ElementJarBlockEntity jar = helper.getBlockEntity(pos);
            String name = jarBlocks.block().getId().getPath();

            helper.assertValueEqual(jar.addSource(-50000), -50000, name + " gives any amount");
            helper.assertValueEqual(jar.addSource(50000), 50000, name + " takes any amount");
            helper.assertValueEqual(jar.getSource(), ElementJarBlockEntity.CAPACITY, name + " stays full");
            helper.assertBlockProperty(pos, ElementJarBlock.FILL, 11);
            helper.assertValueEqual(helper.getBlockState(pos).getLightEmission(), jar.element.light(), name + " light");
        }
        helper.succeed();
    }
}
