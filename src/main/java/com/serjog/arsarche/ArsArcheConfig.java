package com.serjog.arsarche;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Balance numbers modpacks may want to change (config/ars_arche-common.toml). */
public final class ArsArcheConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SOURCELINK_PER_WATER_BLOCK = BUILDER
            .comment("Water Source a Water Sourcelink makes per still water block in range, every 5 seconds.")
            .defineInRange("water.sourcelinkPerWaterBlock", 50, 0, 10000);
    public static final ModConfigSpec.IntValue SIPHON_PER_USE = BUILDER
            .comment("Water Source the Water Siphon glyph gives per use of a water block.")
            .defineInRange("water.siphonPerUse", 100, 0, 10000);
    public static final ModConfigSpec.IntValue SIPHON_USES_PER_WATER_BLOCK = BUILDER
            .comment("Water Siphon uses before a water block is drained.")
            .defineInRange("water.siphonUsesPerWaterBlock", 3, 1, 1000);

    static final ModConfigSpec SPEC = BUILDER.build();

    private ArsArcheConfig() {}
}
