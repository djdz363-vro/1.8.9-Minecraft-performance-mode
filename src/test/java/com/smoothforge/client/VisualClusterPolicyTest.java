package com.smoothforge.client;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VisualClusterPolicyTest {

    @Test
    public void combinesObjectsWithinConfiguredRadius() {
        assertTrue(VisualClusterPolicy.withinRadius(0, 0, 0, 1, 0, 0, 1));
    }

    @Test
    public void doesNotCombineObjectsOutsideConfiguredRadius() {
        assertFalse(VisualClusterPolicy.withinRadius(0, 0, 0, 1.01, 0, 0, 1));
    }

    @Test
    public void radiusUsesThreeDimensionalDistance() {
        assertFalse(VisualClusterPolicy.withinRadius(0, 0, 0, 0.8, 0.8, 0.8, 1));
    }

    @Test
    public void itemPileUsesVanillaStackDisplayLimits() {
        assertEquals(1, VisualClusterPolicy.getDisplayedItemStackSize(0));
        assertEquals(1, VisualClusterPolicy.getDisplayedItemStackSize(1));
        assertEquals(2, VisualClusterPolicy.getDisplayedItemStackSize(2));
        assertEquals(64, VisualClusterPolicy.getDisplayedItemStackSize(64));
        assertEquals(64, VisualClusterPolicy.getDisplayedItemStackSize(900));
    }

    @Test
    public void orbScaleGrowsWithClusterSizeAndIsCapped() {
        assertEquals(1.0F, VisualClusterPolicy.getOrbScale(1), 0.0001F);
        assertTrue(VisualClusterPolicy.getOrbScale(4) > VisualClusterPolicy.getOrbScale(2));
        assertEquals(1.8F, VisualClusterPolicy.getOrbScale(10000), 0.0001F);
    }
}
