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

    public static boolean XP_ORB_CLUSTERING_ENABLED = true;
    public static int XP_ORB_CLUSTER_RADIUS = 2;
    public static int XP_ORB_RENDER_DISTANCE = 48;
    public static boolean DROPPED_ITEM_CLUSTERING_ENABLED = true;
    public static int DROPPED_ITEM_CLUSTER_RADIUS = 2;
    public static int DROPPED_ITEM_RENDER_DISTANCE = 48;
    public static boolean ITEM_FRAME_CONTENT_CULLING_ENABLED = true;
    public static int ITEM_FRAME_CONTENT_RENDER_DISTANCE = 32;
    public static boolean DISABLE_CHEST_LID_ANIMATION = true;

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

            XP_ORB_CLUSTERING_ENABLED = config.getBoolean(
                "enableXPOrbClustering", "entities", true,
                "Render nearby experience orbs as one larger visual cluster. Orbs remain separate entities."
            );
            XP_ORB_CLUSTER_RADIUS = config.getInt(
                "xpOrbClusterRadius", "entities", 2, 1, 4,
                "Maximum cluster radius in blocks for experience orbs."
            );
            XP_ORB_RENDER_DISTANCE = config.getInt(
                "xpOrbRenderDistance", "entities", 48, 8, 128,
                "Maximum distance for rendering experience orbs on this client."
            );
            DROPPED_ITEM_CLUSTERING_ENABLED = config.getBoolean(
                "enableDroppedItemClustering", "entities", true,
                "Render nearby identical dropped item stacks as one visual pile. Items remain separate entities."
            );
            DROPPED_ITEM_CLUSTER_RADIUS = config.getInt(
                "droppedItemClusterRadius", "entities", 2, 1, 4,
                "Maximum cluster radius in blocks for identical dropped items."
            );
            DROPPED_ITEM_RENDER_DISTANCE = config.getInt(
                "droppedItemRenderDistance", "entities", 48, 8, 128,
                "Maximum distance for rendering dropped items on this client."
            );
            ITEM_FRAME_CONTENT_CULLING_ENABLED = config.getBoolean(
                "enableItemFrameContentCulling", "tileEntities", true,
                "Hide the item displayed inside distant item frames while keeping the frame visible."
            );
            ITEM_FRAME_CONTENT_RENDER_DISTANCE = config.getInt(
                "itemFrameContentRenderDistance", "tileEntities", 32, 4, 128,
                "Maximum distance for rendering items displayed inside item frames."
            );
            DISABLE_CHEST_LID_ANIMATION = config.getBoolean(
                "disableChestLidAnimation", "tileEntities", true,
                "Keep chest lids visually closed. Inventory behavior is unchanged."
            );
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static int getBaseEntityDistance() {
        return LOW_END_PRESET ? Math.min(32, MAX_ENTITY_DISTANCE) : MAX_ENTITY_DISTANCE;
    }

    public static int getMinimumAdaptiveEntityDistance() {
        return Math.min(
            getBaseEntityDistance(),
            Math.max(8, MIN_ADAPTIVE_ENTITY_DISTANCE)
        );
    }
}
