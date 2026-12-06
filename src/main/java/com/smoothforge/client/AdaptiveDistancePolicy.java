package com.smoothforge.client;

/**
 * Small, Minecraft-independent policy for adaptive entity render distance.
 * Kept separate so the adjustment rules can be unit-tested without launching a client.
 */
public final class AdaptiveDistancePolicy {

    private int currentDistance = -1;
    private int recoverySamples;

    public void reset(int initialDistance) {
        currentDistance = initialDistance;
        recoverySamples = 0;
    }

    public int update(int fps, int targetFps, int minimumDistance, int maximumDistance) {
        if (maximumDistance < minimumDistance) {
            minimumDistance = maximumDistance;
        }

        if (currentDistance < 0) {
            currentDistance = maximumDistance;
        }

        currentDistance = Math.max(
            minimumDistance,
            Math.min(maximumDistance, currentDistance)
        );

        if (fps > 0 && fps < targetFps - 3) {
            currentDistance = Math.max(minimumDistance, currentDistance - 4);
            recoverySamples = 0;
        } else if (fps >= targetFps + 8) {
            recoverySamples++;
            if (recoverySamples >= 2) {
                currentDistance = Math.min(maximumDistance, currentDistance + 2);
                recoverySamples = 0;
            }
        } else {
            recoverySamples = 0;
        }

        return currentDistance;
    }
}
