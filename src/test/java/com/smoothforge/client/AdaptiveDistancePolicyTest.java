package com.smoothforge.client;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class AdaptiveDistancePolicyTest {

    @Test
    public void startsAtConfiguredMaximum() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        assertEquals(48, policy.update(30, 30, 16, 48));
    }

    @Test
    public void reducesDistanceInFourBlockSteps() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        assertEquals(44, policy.update(20, 30, 16, 48));
        assertEquals(40, policy.update(20, 30, 16, 48));
    }

    @Test
    public void neverDropsBelowConfiguredMinimum() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        for (int i = 0; i < 20; i++) {
            policy.update(10, 30, 16, 48);
        }

        assertEquals(16, policy.update(10, 30, 16, 48));
    }

    @Test
    public void recoveryRequiresTwoGoodSamplesAndUsesSmallerSteps() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        assertEquals(44, policy.update(20, 30, 16, 48));
        assertEquals(44, policy.update(40, 30, 16, 48));
        assertEquals(46, policy.update(40, 30, 16, 48));
        assertEquals(46, policy.update(40, 30, 16, 48));
        assertEquals(48, policy.update(40, 30, 16, 48));
    }

    @Test
    public void normalFpsClearsPartialRecovery() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        assertEquals(44, policy.update(20, 30, 16, 48));
        assertEquals(44, policy.update(40, 30, 16, 48));
        assertEquals(44, policy.update(30, 30, 16, 48));
        assertEquals(44, policy.update(40, 30, 16, 48));
    }

    @Test
    public void neverExceedsConfiguredMaximum() {
        AdaptiveDistancePolicy policy = new AdaptiveDistancePolicy();
        policy.reset(48);

        for (int i = 0; i < 20; i++) {
            policy.update(60, 30, 16, 48);
        }

        assertEquals(48, policy.update(60, 30, 16, 48));
    }
}
