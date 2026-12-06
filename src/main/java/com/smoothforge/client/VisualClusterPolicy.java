package com.smoothforge.client;

/**
 * Minecraft-independent helpers used by the client-side visual entity clusterers.
 */
public final class VisualClusterPolicy {

    private VisualClusterPolicy() {
        // Utility class.
    }

    public static boolean withinRadius(
        double ax, double ay, double az,
        double bx, double by, double bz,
        double radius
    ) {
        double dx = ax - bx;
        double dy = ay - by;
        double dz = az - bz;
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }

    public static int getDisplayedItemStackSize(int totalItems) {
        if (totalItems < 1) {
            return 1;
        }
        return Math.min(64, totalItems);
    }

    public static float getOrbScale(int memberCount) {
        if (memberCount <= 1) {
            return 1.0F;
        }
        double scale = 1.0D + Math.log(memberCount) / Math.log(2.0D) * 0.12D;
        return (float)Math.min(1.8D, scale);
    }
}
