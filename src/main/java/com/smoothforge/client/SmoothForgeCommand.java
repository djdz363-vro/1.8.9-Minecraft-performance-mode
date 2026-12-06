package com.smoothforge.client;

import com.smoothforge.SmoothForge;
import com.smoothforge.config.SmoothForgeConfig;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

public final class SmoothForgeCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "smoothforge";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/smoothforge status";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 1 || (args.length == 1 && !"status".equalsIgnoreCase(args[0]))) {
            throw new CommandException(getCommandUsage(sender));
        }

        sender.addChatMessage(new ChatComponentText("§6[SmoothForge] §f" + SmoothForge.VERSION));
        sender.addChatMessage(new ChatComponentText(
            "§7FPS: §f" + net.minecraft.client.Minecraft.getDebugFPS()
                + "  §7Entity culling: §f"
                + (SmoothForgeConfig.ENTITY_CULLING_ENABLED ? "ON" : "OFF")
        ));
        sender.addChatMessage(new ChatComponentText(
            "§7Entity distance: §f"
                + PerformanceController.getCurrentEntityDistance() + " blocks"
                + "  §7Adaptive: §f"
                + (SmoothForgeConfig.ADAPTIVE_ENTITY_CULLING ? "ON" : "OFF")
        ));

        EntityClusterManager clusters = PerformanceController.getClusters();
        sender.addChatMessage(new ChatComponentText(
            "§7Visual clusters: §f"
                + clusters.getOrbClusterCount() + " XP groups, "
                + clusters.getItemClusterCount() + " item piles"
        ));
        sender.addChatMessage(new ChatComponentText(
            "§7Item-frame contents: §f"
                + (SmoothForgeConfig.ITEM_FRAME_CONTENT_CULLING_ENABLED ? "LOD ON" : "FULL")
                + "  §7Chest lid animation: §f"
                + (SmoothForgeConfig.DISABLE_CHEST_LID_ANIMATION ? "OFF" : "ON")
        ));
        sender.addChatMessage(new ChatComponentText(
            "§7Graphics profile: §f" + SmoothForgeConfig.GRAPHICS_PROFILE
                + "  §7Target FPS: §f" + SmoothForgeConfig.TARGET_FPS
        ));
    }
}
