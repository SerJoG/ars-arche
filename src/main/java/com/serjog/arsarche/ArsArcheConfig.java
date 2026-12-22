package com.serjog.arsarche;

import com.serjog.arsarche.element.Element;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Balance numbers modpacks may want to change (config/ars_arche-common.toml), one section per element. */
public final class ArsArcheConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static Element.Config element(String id, int sourcelinkPerBlock, int siphonPerUse) {
        return element(id, sourcelinkPerBlock, siphonPerUse, "Source a sourcelink makes per " + id + " source block in range, every 5 seconds.");
    }

    /** With its own description of sourcelinkPerBlock, for an element whose sourcelink works differently (lightning: per strike). */
    public static Element.Config element(String id, int sourcelinkPerBlock, int siphonPerUse, String sourcelinkComment) {
        BUILDER.push(id);
        var config = new Element.Config(
                BUILDER.comment(sourcelinkComment)
                        .defineInRange("sourcelinkPerBlock", sourcelinkPerBlock, 0, 10000),
                BUILDER.comment("Source the siphon glyph gives per use of a source block.")
                        .defineInRange("siphonPerUse", siphonPerUse, 0, 10000));
                // Uses before a block changes, and what it becomes, are data: data_maps/block/siphon_result.json.
        BUILDER.pop();
        return config;
    }

    /** Lightning only: how long a rod rests after the Lightning Siphon used it. */
    public static ModConfigSpec.IntValue lightningRodCooldown() {
        BUILDER.push("lightning");
        var value = BUILDER.comment("Seconds a lightning rod needs to cool down after the Lightning Siphon glyph used it.")
                .defineInRange("rodCooldownSeconds", 30, 0, 3600);
        BUILDER.pop();
        return value;
    }

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    /** config/ars_arche-client.toml */
    public static final ModConfigSpec.BooleanValue AMBIENT_JAR_PARTICLES = CLIENT_BUILDER
            .comment("Idle glow particles around jars that hold Source.")
            .define("ambientJarParticles", true);
    static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    // Built on first use, after Elements has defined every element's section.
    private static ModConfigSpec spec;

    static ModConfigSpec spec() {
        if (spec == null) spec = BUILDER.build();
        return spec;
    }

    private ArsArcheConfig() {}
}
