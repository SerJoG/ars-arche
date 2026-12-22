package com.serjog.arsarche.element;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * What a siphon glyph does to a block: which element's Source it gives, what the block becomes, after how many
 * uses, and what it drops then (optional, e.g. {"id": "minecraft:glowstone_dust", "count": 2}). Data map ars_arche:siphon_result (data/ars_arche/data_maps/block/siphon_result.json), editable by datapacks and KubeJS.
 */
public record SiphonResult(String element, Block result, int uses, ItemStack drop) {
    public static final Codec<SiphonResult> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("element").forGetter(SiphonResult::element),
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("result").forGetter(SiphonResult::result),
            Codec.intRange(1, 1000).optionalFieldOf("uses", 1).forGetter(SiphonResult::uses),
            ItemStack.CODEC.optionalFieldOf("drop", ItemStack.EMPTY).forGetter(SiphonResult::drop)
    ).apply(i, SiphonResult::new));

    public static final DataMapType<Block, SiphonResult> DATA_MAP =
            DataMapType.builder(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "siphon_result"), Registries.BLOCK, CODEC).build();
}
