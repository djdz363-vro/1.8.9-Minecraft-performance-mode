package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderXPOrb;
import net.minecraft.entity.item.EntityXPOrb;

public final class ClusteredXPOrbRenderer extends RenderXPOrb {

    private final EntityClusterManager clusters;

    public ClusteredXPOrbRenderer(RenderManager renderManager, EntityClusterManager clusters) {
        super(renderManager);
        this.clusters = clusters;
    }

    @Override
    public void doRender(
        EntityXPOrb orb,
        double x,
        double y,
        double z,
        float entityYaw,
        float partialTicks
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (SmoothForgeConfig.XP_ORB_RENDER_DISTANCE > 0
            && minecraft.thePlayer != null
            && orb.getDistanceSqToEntity(minecraft.thePlayer)
                > (double)SmoothForgeConfig.XP_ORB_RENDER_DISTANCE
                * (double)SmoothForgeConfig.XP_ORB_RENDER_DISTANCE) {
            return;
        }

        if (!SmoothForgeConfig.XP_ORB_CLUSTERING_ENABLED) {
            super.doRender(orb, x, y, z, entityYaw, partialTicks);
            return;
        }

        EntityClusterManager.OrbCluster cluster = clusters.getOrbCluster(orb);
        if (cluster == null || cluster.memberCount <= 1) {
            super.doRender(orb, x, y, z, entityYaw, partialTicks);
            return;
        }
        if (cluster.representative != orb) {
            return;
        }

        float scale = VisualClusterPolicy.getOrbScale(cluster.memberCount);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate((float)x, (float)y, (float)z);
            GlStateManager.scale(scale, scale, scale);
            GlStateManager.translate((float)-x, (float)-y, (float)-z);
            super.doRender(orb, x, y, z, entityYaw, partialTicks);
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
