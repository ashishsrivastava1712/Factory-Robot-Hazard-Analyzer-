package com.factory.robot.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("FaultyRiskStrategy Unit Tests")
class FaultyRiskStrategyTest {

    @Test
    @DisplayName("Should implement MachineryRiskStrategy interface")
    void shouldImplementMachineryRiskStrategy() {
        FaultyRiskStrategy strategy = new FaultyRiskStrategy();

        assertInstanceOf(MachineryRiskStrategy.class, strategy);
    }

    @Test
    @DisplayName("Should return exact risk factor 2.0 for faulty machinery")
    void shouldReturnExactFaultyRiskFactor() {
        FaultyRiskStrategy strategy = new FaultyRiskStrategy();

        assertEquals(2.0, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should return consistent value across repeated invocations and instances")
    void shouldBeDeterministicAcrossCallsAndInstances() {
        FaultyRiskStrategy first = new FaultyRiskStrategy();
        FaultyRiskStrategy second = new FaultyRiskStrategy();

        assertNotSame(first, second);
        assertEquals(2.0, first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), second.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should sit strictly between Worn and Critical risk factors")
    void shouldSitBetweenWornAndCriticalFactors() {
        WornRiskStrategy worn = new WornRiskStrategy();
        FaultyRiskStrategy faulty = new FaultyRiskStrategy();
        CriticalRiskStrategy critical = new CriticalRiskStrategy();

        assertTrue(faulty.getRiskFactor() > worn.getRiskFactor());
        assertTrue(faulty.getRiskFactor() < critical.getRiskFactor());
    }
}
