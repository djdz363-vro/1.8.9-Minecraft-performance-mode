package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderXPOrb;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

public final class PerformanceController {

    private static final EntityClusterManager CLUSTERS = new EntityClusterManager();

    private Object lastWorld;
    private static int activeEntityDistance = -1;
    private int ticksUntilAdjustment;
    private int ticksUntilClusterRefresh;
    private final AdaptiveDistancePolicy adaptivePolicy = new AdaptiveDistancePolicy();
    private GraphicsSnapshot graphicsSnapshot;

    public static EntityClusterManager getClusters() {
        return CLUSTERS;
    }

    /**
     * Replace only exact vanilla renderer classes. Subclasses supplied by other
     * mods are left intact to reduce renderer compatibility conflicts.
     */
    public void installRenderers() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.getRenderManager() == null) {
            return;
        }

        RenderManager renderManager = minecraft.getRenderManager();

        Render<?> xpRenderer = renderManager.entityRenderMap.get(EntityXPOrb.class);
        if (xpRenderer != null && xpRenderer.getClass() == RenderXPOrb.class) {
            renderManager.entityRenderMap.put(
                EntityXPOrb.class,
                new ClusteredXPOrbRenderer(renderManager, CLUSTERS)
            );
        }

        Render<?> itemEntityRenderer = renderManager.entityRenderMap.get(EntityItem.class);
        if (itemEntityRenderer != null
            && itemEntityRenderer.getClass() == RenderEntityItem.class) {
            RenderItem itemRenderer = minecraft.getRenderItem();
            if (itemRenderer != null) {
                renderManager.entityRenderMap.put(
                    EntityItem.class,
                    new ClusteredDroppedItemRenderer(renderManager, itemRenderer, CLUSTERS)
                );
            }
        }
    }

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
            adaptivePolicy.reset(-1);
            ticksUntilAdjustment = 0;
            ticksUntilClusterRefresh = 0;
            CLUSTERS.clear();
            return;
        }

        if (lastWorld != minecraft.theWorld) {
            restoreGraphicsProfile();
            lastWorld = minecraft.theWorld;
            activeEntityDistance = SmoothForgeConfig.getBaseEntityDistance();
            adaptivePolicy.reset(activeEntityDistance);
            ticksUntilAdjustment = 0;
            ticksUntilClusterRefresh = 0;
            CLUSTERS.clear();
            applyGraphicsProfile(minecraft.gameSettings);
            installRenderers();
        }

        if (SmoothForgeConfig.DISABLE_CHEST_LID_ANIMATION) {
            freezeLoadedChestLids(minecraft);
        }

        ticksUntilClusterRefresh++;
        if (ticksUntilClusterRefresh >= 5) {
            ticksUntilClusterRefresh = 0;
            CLUSTERS.rebuild(minecraft.theWorld, minecraft.thePlayer);
        }

        int baseDistance = SmoothForgeConfig.getBaseEntityDistance();
        if (!SmoothForgeConfig.ENTITY_CULLING_ENABLED
            || !SmoothForgeConfig.ADAPTIVE_ENTITY_CULLING) {
            activeEntityDistance = baseDistance;
            adaptivePolicy.reset(baseDistance);
            return;
        }

        if (activeEntityDistance < 0) {
            activeEntityDistance = baseDistance;
            adaptivePolicy.reset(baseDistance);
        }

        ticksUntilAdjustment++;
        if (ticksUntilAdjustment < SmoothForgeConfig.ADJUSTMENT_INTERVAL_TICKS) {
            return;
        }
        ticksUntilAdjustment = 0;

        activeEntityDistance = adaptivePolicy.update(
            Minecraft.getDebugFPS(),
            SmoothForgeConfig.TARGET_FPS,
            SmoothForgeConfig.getMinimumAdaptiveEntityDistance(),
            baseDistance
        );
    }

    private void freezeLoadedChestLids(Minecraft minecraft) {
        for (Object tileObject : minecraft.theWorld.loadedTileEntityList) {
            if (tileObject instanceof TileEntityChest) {
                TileEntityChest chest = (TileEntityChest)tileObject;
                if (chest.lidAngle != 0.0F || chest.prevLidAngle != 0.0F) {
                    chest.prevLidAngle = 0.0F;
                    chest.lidAngle = 0.0F;
                }
            }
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
