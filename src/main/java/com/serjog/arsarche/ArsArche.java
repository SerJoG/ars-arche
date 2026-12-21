package com.serjog.arsarche;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.setup.registry.CreativeTabRegistry;
import com.serjog.arsarche.water.EffectWaterSiphon;
import com.serjog.arsarche.water.WaterJarBlock;
import com.serjog.arsarche.water.WaterJarBlockEntity;
import com.serjog.arsarche.water.WaterSourcelinkBlock;
import com.serjog.arsarche.water.WaterSourcelinkBlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// Must match mod_id in gradle.properties.
@Mod(ArsArche.MODID)
public class ArsArche {
    public static final String MODID = "ars_arche";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    /** Per chunk: how many times the Water Siphon glyph used each water block (key: BlockPos.asLong). Saved with the chunk. */
    public static final Supplier<AttachmentType<Map<Long, Integer>>> SIPHON_USES = ATTACHMENTS.register("siphon_uses",
            () -> AttachmentType.<Map<Long, Integer>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.INT).xmap(HashMap::new, m -> m), m -> !m.isEmpty())
                    .build());

    public static final DeferredBlock<WaterJarBlock> WATER_JAR = BLOCKS.registerBlock("water_jar", WaterJarBlock::new, WaterJarBlock.PROPERTIES);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterJarBlockEntity>> WATER_JAR_ENTITY = BLOCK_ENTITIES.register("water_jar",
            () -> BlockEntityType.Builder.of(WaterJarBlockEntity::new, WATER_JAR.get()).build(null));
    public static final DeferredBlock<WaterSourcelinkBlock> WATER_SOURCELINK = BLOCKS.registerBlock("water_sourcelink", WaterSourcelinkBlock::new, WaterSourcelinkBlock.PROPERTIES);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterSourcelinkBlockEntity>> WATER_SOURCELINK_ENTITY = BLOCK_ENTITIES.register("water_sourcelink",
            () -> BlockEntityType.Builder.of(WaterSourcelinkBlockEntity::new, WATER_SOURCELINK.get()).build(null));

    static {
        ITEMS.registerSimpleBlockItem(WATER_JAR);
        ITEMS.registerSimpleBlockItem(WATER_SOURCELINK);
    }

    public ArsArche(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ArsArcheConfig.SPEC);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
        GlyphRegistry.registerSpell(EffectWaterSiphon.INSTANCE);
        modEventBus.addListener(ArsArche::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == CreativeTabRegistry.BLOCKS.get()) {
            event.accept(WATER_JAR);
            event.accept(WATER_SOURCELINK);
        }
    }
}
