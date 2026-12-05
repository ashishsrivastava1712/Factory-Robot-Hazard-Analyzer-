package com.factory.robot.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MachineryRiskStrategy Polymorphic Contract Tests")
class MachineryRiskStrategyTest {

    @Test
    @DisplayName("Should be a single-method interface declaring getRiskFactor()")
    void shouldDefineSingleMethodInterfaceContract() throws NoSuchMethodException {
        assertTrue(MachineryRiskStrategy.class.isInterface());

        Method[] declaredMethods = MachineryRiskStrategy.class.getDeclaredMethods();
        assertEquals(1, declaredMethods.length);

        Method method = MachineryRiskStrategy.class.getDeclaredMethod("getRiskFactor");
        assertEquals(double.class, method.getReturnType());
    }

    @Test
    @DisplayName("Should polymorphically resolve WornRiskStrategy to 1.3")
    void shouldReturnWornRiskFactor() {
        MachineryRiskStrategy strategy = new WornRiskStrategy();

        assertEquals(1.3, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should polymorphically resolve FaultyRiskStrategy to 2.0")
    void shouldReturnFaultyRiskFactor() {
        MachineryRiskStrategy strategy = new FaultyRiskStrategy();

        assertEquals(2.0, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should polymorphically resolve CriticalRiskStrategy to 3.0")
    void shouldReturnCriticalRiskFactor() {
        MachineryRiskStrategy strategy = new CriticalRiskStrategy();

        assertEquals(3.0, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should enforce strictly increasing severity ordering: Worn < Faulty < Critical")
    void shouldMaintainStrictSeverityOrdering() {
        MachineryRiskStrategy worn = new WornRiskStrategy();
        MachineryRiskStrategy faulty = new FaultyRiskStrategy();
        MachineryRiskStrategy critical = new CriticalRiskStrategy();

        assertTrue(worn.getRiskFactor() < faulty.getRiskFactor());
        assertTrue(faulty.getRiskFactor() < critical.getRiskFactor());
    }

    @Test
    @DisplayName("Should support custom lambda strategy implementations for extensibility")
    void shouldSupportCustomLambdaStrategyImplementation() {
        MachineryRiskStrategy customStrategy = () -> 4.5;

        assertEquals(4.5, customStrategy.getRiskFactor(), 1e-9);
    }
}
