package com.smoothforge;

import com.smoothforge.client.EntityCullingHandler;
import com.smoothforge.config.SmoothForgeConfig;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = SmoothForge.MOD_ID,
    name = SmoothForge.NAME,
    version = SmoothForge.VERSION,
    acceptedMinecraftVersions = "[1.8.9]",
    clientSideOnly = true,
    acceptableRemoteVersions = "*",
    useMetadata = true
)
public class SmoothForge {

    public static final String MOD_ID = "smoothforge";
    public static final String NAME = "SmoothForge";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SmoothForgeConfig.load(event.getSuggestedConfigurationFile());

        event.getModLog().info(
            "Hello World! SmoothForge " + VERSION + " loaded."
        );
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EntityCullingHandler());
    }
}
