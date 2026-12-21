package com.serjog.arsarche;

import com.serjog.arsarche.element.Element;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Balance numbers modpacks may want to change (config/ars_arche-common.toml), one section per element. */
public final class ArsArcheConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static Element.Config element(String id, int sourcelinkPerBlock, int siphonPerUse) {
        BUILDER.push(id);
        var config = new Element.Config(
                BUILDER.comment("Source a sourcelink makes per " + id + " source block in range, every 5 seconds.")
                        .defineInRange("sourcelinkPerBlock", sourcelinkPerBlock, 0, 10000),
                BUILDER.comment("Source the siphon glyph gives per use of a source block.")
                        .defineInRange("siphonPerUse", siphonPerUse, 0, 10000));
                // Uses before a block changes, and what it becomes, are data: data_maps/block/siphon_result.json.
        BUILDER.pop();
        return config;
    }

    // Built on first use, after Elements has defined every element's section.
    private static ModConfigSpec spec;

    static ModConfigSpec spec() {
        if (spec == null) spec = BUILDER.build();
        return spec;
    }

    private ArsArcheConfig() {}
}
