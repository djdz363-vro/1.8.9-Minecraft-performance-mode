package com.smoothforge.client;

import com.smoothforge.config.SmoothForgeConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class EntityCullingHandler {

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre<?> event) {
        if (!SmoothForgeConfig.ENTITY_CULLING_ENABLED) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();

        if (minecraft.theWorld == null || minecraft.thePlayer == null) {
            return;
        }

        // Never hide local or remote player entities.
        if (event.entity instanceof EntityPlayer) {
            return;
        }

        int maxDistance = SmoothForgeConfig.getEffectiveEntityDistance();
        double maxDistanceSquared = (double) maxDistance * (double) maxDistance;

        double distanceSquared =
            event.entity.getDistanceSqToEntity(minecraft.thePlayer);

        if (distanceSquared > maxDistanceSquared) {
            event.setCanceled(true);
        }
    }
}
