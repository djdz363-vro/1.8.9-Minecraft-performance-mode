package com.smoothforge.config;

import java.io.File;
import java.util.Locale;
import net.minecraftforge.common.config.Configuration;

public final class SmoothForgeConfig {

    public static boolean ENTITY_CULLING_ENABLED = true;
    public static boolean LOW_END_PRESET = false;
    public static int MAX_ENTITY_DISTANCE = 48;
    public static boolean ADAPTIVE_ENTITY_CULLING = true;
    public static int MIN_ADAPTIVE_ENTITY_DISTANCE = 16;
    public static int TARGET_FPS = 30;
    public static int ADJUSTMENT_INTERVAL_TICKS = 60;
    public static String GRAPHICS_PROFILE = "BALANCED";

    private SmoothForgeConfig() {
        // Utility class.
    }

    public static void load(File configFile) {
        Configuration config = new Configuration(configFile);
        try {
            config.load();

            ENTITY_CULLING_ENABLED = config.getBoolean(
                "enableEntityCulling", Configuration.CATEGORY_GENERAL, true,
                "Cancel rendering of non-player living entities beyond the configured distance."
            );
            LOW_END_PRESET = config.getBoolean(
                "lowEndPreset", Configuration.CATEGORY_GENERAL, false,
                "Use 32 blocks as the maximum entity render distance."
            );
            MAX_ENTITY_DISTANCE = config.getInt(
                "maxEntityRenderDistance", Configuration.CATEGORY_GENERAL, 48, 8, 256,
                "Maximum entity render distance in blocks when the low-end preset is disabled."
            );

            ADAPTIVE_ENTITY_CULLING = config.getBoolean(
                "adaptiveEntityCulling", "adaptive", true,
                "Reduce entity render distance when measured FPS falls below the target."
            );
            MIN_ADAPTIVE_ENTITY_DISTANCE = config.getInt(
                "minimumAdaptiveEntityDistance", "adaptive", 16, 8, 256,
                "Lowest entity render distance adaptive mode may use."
            );
            TARGET_FPS = config.getInt(
                "targetFPS", "adaptive", 30, 15, 120,
                "FPS threshold used by adaptive entity culling."
            );
            ADJUSTMENT_INTERVAL_TICKS = config.getInt(
                "adjustmentIntervalTicks", "adaptive", 60, 20, 600,
                "Ticks between adaptive checks; 20 ticks are approximately one second."
            );

            GRAPHICS_PROFILE = config.getString(
                "graphicsProfile", "graphics", "BALANCED",
                "UNCHANGED, BALANCED, or LOW_END. The profile applies while a world is active."
            ).trim().toUpperCase(Locale.ROOT);
            if (!"UNCHANGED".equals(GRAPHICS_PROFILE)
                && !"BALANCED".equals(GRAPHICS_PROFILE)
                && !"LOW_END".equals(GRAPHICS_PROFILE)) {
                GRAPHICS_PROFILE = "BALANCED";
            }
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static int getBaseEntityDistance() {
        return LOW_END_PRESET
            ? Math.min(32, MAX_ENTITY_DISTANCE)
            : MAX_ENTITY_DISTANCE;
    }

    public static int getMinimumAdaptiveEntityDistance() {
        return Math.min(
            getBaseEntityDistance(),
            Math.max(8, MIN_ADAPTIVE_ENTITY_DISTANCE)
        );
    }
}
