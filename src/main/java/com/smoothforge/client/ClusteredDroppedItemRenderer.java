package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

public final class ClusteredDroppedItemRenderer extends RenderEntityItem {

    private final EntityClusterManager clusters;

    public ClusteredDroppedItemRenderer(
        RenderManager renderManager,
        RenderItem itemRenderer,
        EntityClusterManager clusters
    ) {
        super(renderManager, itemRenderer);
        this.clusters = clusters;
    }

    @Override
    public void doRender(
        EntityItem entity,
        double x,
        double y,
        double z,
        float entityYaw,
        float partialTicks
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (SmoothForgeConfig.DROPPED_ITEM_RENDER_DISTANCE > 0
            && minecraft.thePlayer != null
            && entity.getDistanceSqToEntity(minecraft.thePlayer)
                > (double)SmoothForgeConfig.DROPPED_ITEM_RENDER_DISTANCE
                * (double)SmoothForgeConfig.DROPPED_ITEM_RENDER_DISTANCE) {
            return;
        }

        if (!SmoothForgeConfig.DROPPED_ITEM_CLUSTERING_ENABLED) {
            super.doRender(entity, x, y, z, entityYaw, partialTicks);
            return;
        }

        EntityClusterManager.ItemCluster cluster = clusters.getItemCluster(entity);
        if (cluster == null || cluster.memberCount <= 1) {
            super.doRender(entity, x, y, z, entityYaw, partialTicks);
            return;
        }
        if (cluster.representative != entity) {
            return;
        }

        ItemStack stack = entity.getEntityItem();
        if (stack == null) {
            return;
        }

        int originalStackSize = stack.stackSize;
        stack.stackSize = VisualClusterPolicy.getDisplayedItemStackSize(cluster.totalStackSize);
        try {
            super.doRender(entity, x, y, z, entityYaw, partialTicks);
        } finally {
            stack.stackSize = originalStackSize;
        }
    }
}
