package com.serjog.arsarche;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

// Must match mod_id in gradle.properties.
@Mod(ArsArche.MODID)
public class ArsArche {
    public static final String MODID = "ars_arche";
    public static final Logger LOGGER = LogUtils.getLogger();
}
