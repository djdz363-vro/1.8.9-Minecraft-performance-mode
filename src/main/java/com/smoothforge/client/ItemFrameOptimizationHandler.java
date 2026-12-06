package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ItemFrameOptimizationHandler {

    @SubscribeEvent
    public void onRenderItemInFrame(RenderItemInFrameEvent event) {
        if (!SmoothForgeConfig.ITEM_FRAME_CONTENT_CULLING_ENABLED) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.thePlayer == null
            || event.entityItemFrame == null || event.item == null) {
            return;
        }

        int distance = SmoothForgeConfig.ITEM_FRAME_CONTENT_RENDER_DISTANCE;
        if (event.entityItemFrame.getDistanceSqToEntity(minecraft.thePlayer)
            > (double)distance * (double)distance) {
            // Cancel only the item inside the frame. The frame remains visible.
            event.setCanceled(true);
        }
    }
}
