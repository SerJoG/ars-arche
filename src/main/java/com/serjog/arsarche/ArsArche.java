package com.serjog.arsarche;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.setup.registry.CreativeTabRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.serjog.arsarche.element.Element;
import com.serjog.arsarche.element.ElementJarBlock;
import com.serjog.arsarche.element.ElementJarBlockEntity;
import com.serjog.arsarche.element.ElementSourcelinkBlock;
import com.serjog.arsarche.element.ElementSourcelinkBlockEntity;
import com.serjog.arsarche.element.Elements;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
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

    /** Per chunk: how many times a siphon glyph used each source block (key: BlockPos.asLong). Saved with the chunk. */
    public static final Supplier<AttachmentType<Map<Long, Integer>>> SIPHON_USES = ATTACHMENTS.register("siphon_uses",
            () -> AttachmentType.<Map<Long, Integer>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.INT).xmap(HashMap::new, m -> m), m -> !m.isEmpty())
                    .build());

    private static final List<ElementBlocks> ELEMENT_BLOCKS = new ArrayList<>();

    /** An element's registered jar and sourcelink (ids &lt;element&gt;_jar, &lt;element&gt;_sourcelink). */
    public record ElementBlocks(Element element,
                                DeferredBlock<ElementJarBlock> jar,
                                DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementJarBlockEntity>> jarEntity,
                                DeferredBlock<ElementSourcelinkBlock> sourcelink,
                                DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementSourcelinkBlockEntity>> sourcelinkEntity) {}

    public static ElementBlocks registerElement(Element element) {
        String jarId = element.id() + "_jar", linkId = element.id() + "_sourcelink";
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementJarBlockEntity>> jarEntity = DeferredHolder.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, jarId));
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementSourcelinkBlockEntity>> linkEntity = DeferredHolder.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, linkId));
        DeferredBlock<ElementJarBlock> jar = BLOCKS.registerBlock(jarId, p -> new ElementJarBlock(element, jarEntity, p), ElementJarBlock.PROPERTIES);
        DeferredBlock<ElementSourcelinkBlock> link = BLOCKS.registerBlock(linkId, p -> new ElementSourcelinkBlock(element, linkEntity, p), ElementSourcelinkBlock.PROPERTIES);
        BLOCK_ENTITIES.register(jarId, () -> BlockEntityType.Builder.of(ElementJarBlockEntity::new, jar.get()).build(null));
        BLOCK_ENTITIES.register(linkId, () -> BlockEntityType.Builder.of(ElementSourcelinkBlockEntity::new, link.get()).build(null));
        ITEMS.registerSimpleBlockItem(jar);
        ITEMS.registerSimpleBlockItem(link);
        ElementBlocks blocks = new ElementBlocks(element, jar, jarEntity, link, linkEntity);
        ELEMENT_BLOCKS.add(blocks);
        return blocks;
    }

    public ArsArche(IEventBus modEventBus, ModContainer modContainer) {
        GlyphRegistry.registerSpell(Elements.WATER_SIPHON); // Also loads Elements, which registers every element's blocks and config.
        modContainer.registerConfig(ModConfig.Type.COMMON, ArsArcheConfig.spec());
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
        modEventBus.addListener(ArsArche::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == CreativeTabRegistry.BLOCKS.get()) {
            for (ElementBlocks blocks : ELEMENT_BLOCKS) {
                event.accept(blocks.jar());
                event.accept(blocks.sourcelink());
            }
        }
    }
}
