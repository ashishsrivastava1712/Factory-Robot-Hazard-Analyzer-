package com.factory.robot.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CriticalRiskStrategy Unit Tests")
class CriticalRiskStrategyTest {

    @Test
    @DisplayName("Should implement MachineryRiskStrategy interface")
    void shouldImplementMachineryRiskStrategy() {
        CriticalRiskStrategy strategy = new CriticalRiskStrategy();

        assertInstanceOf(MachineryRiskStrategy.class, strategy);
    }

    @Test
    @DisplayName("Should return exact risk factor 3.0 for critical machinery")
    void shouldReturnExactCriticalRiskFactor() {
        CriticalRiskStrategy strategy = new CriticalRiskStrategy();

        assertEquals(3.0, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should return consistent value across repeated invocations and instances")
    void shouldBeDeterministicAcrossCallsAndInstances() {
        CriticalRiskStrategy first = new CriticalRiskStrategy();
        CriticalRiskStrategy second = new CriticalRiskStrategy();

        assertNotSame(first, second);
        assertEquals(3.0, first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), second.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should yield the highest risk factor among built-in strategies")
    void shouldBeHighestBuiltInRiskFactor() {
        WornRiskStrategy worn = new WornRiskStrategy();
        FaultyRiskStrategy faulty = new FaultyRiskStrategy();
        CriticalRiskStrategy critical = new CriticalRiskStrategy();

        assertTrue(critical.getRiskFactor() > worn.getRiskFactor());
        assertTrue(critical.getRiskFactor() > faulty.getRiskFactor());
    }
}
