package com.serjog.arsarche;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.serjog.arsarche.element.Element;
import com.serjog.arsarche.element.ElementJarBlock;
import com.serjog.arsarche.element.ElementJarBlockEntity;
import com.serjog.arsarche.element.ElementSourcelinkBlock;
import com.serjog.arsarche.element.ElementSourcelinkBlockEntity;
import com.serjog.arsarche.element.Elements;
import com.serjog.arsarche.element.SiphonResult;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

// Must match mod_id in gradle.properties.
@Mod(ArsArche.MODID)
public class ArsArche {
    public static final String MODID = "ars_arche";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    /** A block chunk orbiting a point (Earth Jar's asteroid ring); drawn by client.OrbitingBlockParticle. */
    public static final DeferredHolder<ParticleType<?>, ParticleType<BlockParticleOption>> ORBITING_BLOCK = PARTICLES.register("orbiting_block",
            () -> new ParticleType<BlockParticleOption>(false) {
                @Override
                public MapCodec<BlockParticleOption> codec() {
                    return BlockParticleOption.codec(this);
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec() {
                    return BlockParticleOption.streamCodec(this);
                }
            });
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    /** Per chunk: how many times a siphon glyph used each source block (key: BlockPos.asLong). Saved with the chunk. */
    public static final Supplier<AttachmentType<Map<Long, Integer>>> SIPHON_USES = ATTACHMENTS.register("siphon_uses",
            () -> AttachmentType.<Map<Long, Integer>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.INT).xmap(HashMap::new, m -> m), m -> !m.isEmpty())
                    .build());

    /** Per chunk: game time at which each lightning rod can be siphoned again (key: BlockPos.asLong). Saved with the chunk. */
    public static final Supplier<AttachmentType<Map<Long, Long>>> ROD_COOLDOWNS = ATTACHMENTS.register("rod_cooldowns",
            () -> AttachmentType.<Map<Long, Long>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.LONG).xmap(HashMap::new, m -> m), m -> !m.isEmpty())
                    .build());


    /** An element's jar block (id &lt;element&gt;_jar) and its block entity type. */
    public record JarBlocks(DeferredBlock<ElementJarBlock> block, DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementJarBlockEntity>> entity) {}

    /** An element's sourcelink block (id &lt;element&gt;_sourcelink) and its block entity type. */
    public record SourcelinkBlocks(DeferredBlock<ElementSourcelinkBlock> block, DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementSourcelinkBlockEntity>> entity) {}

    public static JarBlocks registerJar(Element element) {
        return registerJar(element, false);
    }

    /** Always-full jar for creative mode (id creative_&lt;element&gt;_jar), like Ars's Creative Source Jar. */
    public static JarBlocks registerCreativeJar(Element element) {
        return registerJar(element, true);
    }

    private static JarBlocks registerJar(Element element, boolean creative) {
        String id = (creative ? "creative_" : "") + element.id() + "_jar";
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementJarBlockEntity>> entity = DeferredHolder.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, id));
        DeferredBlock<ElementJarBlock> block = BLOCKS.registerBlock(id, p -> new ElementJarBlock(element, creative, entity, p), ElementJarBlock.properties(element));
        BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(ElementJarBlockEntity::new, block.get()).build(null));
        ITEMS.registerSimpleBlockItem(block);
        return new JarBlocks(block, entity);
    }

    public static SourcelinkBlocks registerSourcelink(Element element) {
        String id = element.id() + "_sourcelink";
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ElementSourcelinkBlockEntity>> entity = DeferredHolder.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, id));
        DeferredBlock<ElementSourcelinkBlock> block = BLOCKS.registerBlock(id, p -> new ElementSourcelinkBlock(element, entity, p), ElementSourcelinkBlock.properties(element));
        BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(ElementSourcelinkBlockEntity::new, block.get()).build(null));
        ITEMS.registerSimpleBlockItem(block);
        return new SourcelinkBlocks(block, entity);
    }

    /** The Ars Arche tab: every item of this mod plus its glyphs. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("ars_arche", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ars_arche"))
            .icon(() -> Elements.CREATIVE_WATER_JAR.block().asItem().getDefaultInstance())
            .displayItems((params, output) -> {
                ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                Elements.GLYPHS.forEach(glyph -> output.accept(glyph.getGlyph()));
            })
            .build());

    public ArsArche(IEventBus modEventBus, ModContainer modContainer) {
        Elements.GLYPHS.forEach(GlyphRegistry::registerSpell); // Also loads Elements, which registers every element's blocks and config.
        modContainer.registerConfig(ModConfig.Type.COMMON, ArsArcheConfig.spec());
        modContainer.registerConfig(ModConfig.Type.CLIENT, ArsArcheConfig.CLIENT_SPEC);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        PARTICLES.register(modEventBus);
        modEventBus.addListener((RegisterDataMapTypesEvent event) -> event.register(SiphonResult.DATA_MAP));
    }
}
