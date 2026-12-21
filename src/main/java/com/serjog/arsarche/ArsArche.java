package com.serjog.arsarche;

import com.hollingsworth.arsnouveau.setup.registry.CreativeTabRegistry;
import com.serjog.arsarche.water.WaterJarBlock;
import com.serjog.arsarche.water.WaterJarBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// Must match mod_id in gradle.properties.
@Mod(ArsArche.MODID)
public class ArsArche {
    public static final String MODID = "ars_arche";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredBlock<WaterJarBlock> WATER_JAR = BLOCKS.registerBlock("water_jar", WaterJarBlock::new, WaterJarBlock.PROPERTIES);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterJarBlockEntity>> WATER_JAR_ENTITY = BLOCK_ENTITIES.register("water_jar",
            () -> BlockEntityType.Builder.of(WaterJarBlockEntity::new, WATER_JAR.get()).build(null));

    static {
        ITEMS.registerSimpleBlockItem(WATER_JAR);
    }

    public ArsArche(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(ArsArche::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == CreativeTabRegistry.BLOCKS.get()) {
            event.accept(WATER_JAR);
        }
    }
}
