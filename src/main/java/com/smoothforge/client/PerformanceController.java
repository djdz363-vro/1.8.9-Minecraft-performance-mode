package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

public final class PerformanceController {

    private Object lastWorld;
    private static int activeEntityDistance = -1;
    private int ticksUntilAdjustment;
    private int recoverySamples;
    private GraphicsSnapshot graphicsSnapshot;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.CLIENT) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.thePlayer == null) {
            restoreGraphicsProfile();
            lastWorld = null;
            activeEntityDistance = -1;
            ticksUntilAdjustment = 0;
            recoverySamples = 0;
            return;
        }

        if (lastWorld != minecraft.theWorld) {
            restoreGraphicsProfile();
            lastWorld = minecraft.theWorld;
            activeEntityDistance = SmoothForgeConfig.getBaseEntityDistance();
            ticksUntilAdjustment = 0;
            recoverySamples = 0;
            applyGraphicsProfile(minecraft.gameSettings);
        }

        int baseDistance = SmoothForgeConfig.getBaseEntityDistance();
        if (!SmoothForgeConfig.ENTITY_CULLING_ENABLED
            || !SmoothForgeConfig.ADAPTIVE_ENTITY_CULLING) {
            activeEntityDistance = baseDistance;
            return;
        }

        if (activeEntityDistance < 0) {
            activeEntityDistance = baseDistance;
        }

        ticksUntilAdjustment++;
        if (ticksUntilAdjustment < SmoothForgeConfig.ADJUSTMENT_INTERVAL_TICKS) {
            return;
        }
        ticksUntilAdjustment = 0;

        int fps = Minecraft.getDebugFPS();
        int target = SmoothForgeConfig.TARGET_FPS;

        // Reduce in small steps below target to avoid sudden visibility changes.
        if (fps > 0 && fps < target - 3) {
            activeEntityDistance = Math.max(
                SmoothForgeConfig.getMinimumAdaptiveEntityDistance(),
                activeEntityDistance - 4
            );
            recoverySamples = 0;
            return;
        }

        // Recover more slowly than we reduce, limiting distance oscillation.
        if (fps >= target + 8) {
            recoverySamples++;
            if (recoverySamples >= 2) {
                activeEntityDistance = Math.min(baseDistance, activeEntityDistance + 2);
                recoverySamples = 0;
            }
        } else {
            recoverySamples = 0;
        }
    }

    public static int getCurrentEntityDistance() {
        if (!SmoothForgeConfig.ADAPTIVE_ENTITY_CULLING || activeEntityDistance < 0) {
            return SmoothForgeConfig.getBaseEntityDistance();
        }
        return Math.max(
            SmoothForgeConfig.getMinimumAdaptiveEntityDistance(),
            Math.min(SmoothForgeConfig.getBaseEntityDistance(), activeEntityDistance)
        );
    }

    private void applyGraphicsProfile(GameSettings settings) {
        if ("UNCHANGED".equals(SmoothForgeConfig.GRAPHICS_PROFILE)) {
            return;
        }

        graphicsSnapshot = new GraphicsSnapshot(settings);
        if ("LOW_END".equals(SmoothForgeConfig.GRAPHICS_PROFILE)) {
            settings.particleSetting = 2;
            settings.entityShadows = false;
            settings.fancyGraphics = false;
            settings.ambientOcclusion = 0;
            settings.clouds = 0;
        } else {
            settings.particleSetting = Math.max(1, settings.particleSetting);
            settings.entityShadows = false;
        }
        graphicsSnapshot.captureAppliedValues(settings);
    }

    private void restoreGraphicsProfile() {
        if (graphicsSnapshot != null) {
            graphicsSnapshot.restoreIfUnchanged();
            graphicsSnapshot = null;
        }
    }

    private static final class GraphicsSnapshot {
        private final GameSettings settings;
        private final int originalParticles;
        private final boolean originalEntityShadows;
        private final boolean originalFancyGraphics;
        private final int originalAmbientOcclusion;
        private final int originalClouds;
        private int appliedParticles;
        private boolean appliedEntityShadows;
        private boolean appliedFancyGraphics;
        private int appliedAmbientOcclusion;
        private int appliedClouds;

        private GraphicsSnapshot(GameSettings settings) {
            this.settings = settings;
            originalParticles = settings.particleSetting;
            originalEntityShadows = settings.entityShadows;
            originalFancyGraphics = settings.fancyGraphics;
            originalAmbientOcclusion = settings.ambientOcclusion;
            originalClouds = settings.clouds;
        }

        private void captureAppliedValues(GameSettings current) {
            appliedParticles = current.particleSetting;
            appliedEntityShadows = current.entityShadows;
            appliedFancyGraphics = current.fancyGraphics;
            appliedAmbientOcclusion = current.ambientOcclusion;
            appliedClouds = current.clouds;
        }

        private void restoreIfUnchanged() {
            // Keep any video option the player manually changed while in the world.
            if (settings.particleSetting == appliedParticles) {
                settings.particleSetting = originalParticles;
            }
            if (settings.entityShadows == appliedEntityShadows) {
                settings.entityShadows = originalEntityShadows;
            }
            if (settings.fancyGraphics == appliedFancyGraphics) {
                settings.fancyGraphics = originalFancyGraphics;
            }
            if (settings.ambientOcclusion == appliedAmbientOcclusion) {
                settings.ambientOcclusion = originalAmbientOcclusion;
            }
            if (settings.clouds == appliedClouds) {
                settings.clouds = originalClouds;
            }
        }
    }
}
