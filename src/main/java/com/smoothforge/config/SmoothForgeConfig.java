package com.smoothforge.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class SmoothForgeConfig {

    public static boolean ENTITY_CULLING_ENABLED = true;
    public static boolean LOW_END_PRESET = false;
    public static int MAX_ENTITY_DISTANCE = 48;

    private SmoothForgeConfig() {
        // Utility class.
    }

    public static void load(File configFile) {
        Configuration config = new Configuration(configFile);

        try {
            config.load();

            ENTITY_CULLING_ENABLED = config.getBoolean(
                "enableEntityCulling",
                Configuration.CATEGORY_GENERAL,
                true,
                "Enable or disable living-entity render-distance culling."
            );

            LOW_END_PRESET = config.getBoolean(
                "lowEndPreset",
                Configuration.CATEGORY_GENERAL,
                false,
                "Use a shorter living-entity render distance for weaker devices."
            );

            MAX_ENTITY_DISTANCE = config.getInt(
                "maxEntityRenderDistance",
                Configuration.CATEGORY_GENERAL,
                48,
                8,
                256,
                "Maximum distance, in blocks, for rendering non-player living entities."
            );
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static int getEffectiveEntityDistance() {
        return LOW_END_PRESET ? 32 : MAX_ENTITY_DISTANCE;
    }
}
