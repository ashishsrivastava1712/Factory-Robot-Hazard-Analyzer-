package com.factory.robot.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("WornRiskStrategy Unit Tests")
class WornRiskStrategyTest {

    @Test
    @DisplayName("Should implement MachineryRiskStrategy interface")
    void shouldImplementMachineryRiskStrategy() {
        WornRiskStrategy strategy = new WornRiskStrategy();

        assertInstanceOf(MachineryRiskStrategy.class, strategy);
    }

    @Test
    @DisplayName("Should return exact risk factor 1.3 for worn machinery")
    void shouldReturnExactWornRiskFactor() {
        WornRiskStrategy strategy = new WornRiskStrategy();

        assertEquals(1.3, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should return consistent value across repeated invocations and instances")
    void shouldBeDeterministicAcrossCallsAndInstances() {
        WornRiskStrategy first = new WornRiskStrategy();
        WornRiskStrategy second = new WornRiskStrategy();

        assertNotSame(first, second);
        assertEquals(1.3, first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), first.getRiskFactor(), 1e-9);
        assertEquals(first.getRiskFactor(), second.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should have a positive risk factor lower than FaultyRiskStrategy")
    void shouldHaveLowerRiskThanFaultyStrategy() {
        WornRiskStrategy worn = new WornRiskStrategy();
        FaultyRiskStrategy faulty = new FaultyRiskStrategy();

        assertTrue(worn.getRiskFactor() > 0.0);
        assertTrue(worn.getRiskFactor() < faulty.getRiskFactor());
    }
}
