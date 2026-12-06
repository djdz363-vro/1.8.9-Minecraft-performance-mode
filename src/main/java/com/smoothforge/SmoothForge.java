package com.smoothforge;

import com.smoothforge.client.EntityCullingHandler;
import com.smoothforge.client.ItemFrameOptimizationHandler;
import com.smoothforge.client.PerformanceController;
import com.smoothforge.client.SmoothForgeCommand;
import com.smoothforge.config.SmoothForgeConfig;

import net.minecraftforge.client.ClientCommandHandler;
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
    public static final String VERSION = "0.3.0-beta1";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SmoothForgeConfig.load(event.getSuggestedConfigurationFile());
        event.getModLog().info("SmoothForge " + VERSION + " configuration loaded.");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Renderers are installed by the client tick controller after a world
        // is active, when Minecraft's RenderManager is guaranteed to exist.
        PerformanceController controller = new PerformanceController();

        MinecraftForge.EVENT_BUS.register(new EntityCullingHandler());
        MinecraftForge.EVENT_BUS.register(controller);
        MinecraftForge.EVENT_BUS.register(new ItemFrameOptimizationHandler());

        ClientCommandHandler.instance.registerCommand(new SmoothForgeCommand());
    }
}
