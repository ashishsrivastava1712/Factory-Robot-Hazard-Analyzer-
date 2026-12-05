package com.factory.robot.factory;

import com.factory.robot.enums.MachineryState;
import com.factory.robot.exception.RobotSafetyException;
import com.factory.robot.strategy.CriticalRiskStrategy;
import com.factory.robot.strategy.FaultyRiskStrategy;
import com.factory.robot.strategy.MachineryRiskStrategy;
import com.factory.robot.strategy.WornRiskStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MachineryRiskFactory Unit Tests")
class MachineryRiskFactoryTest {

    private final MachineryRiskFactory factory = new MachineryRiskFactory();

    @Test
    @DisplayName("Should dispatch MachineryState.Worn to WornRiskStrategy (1.3)")
    void shouldCreateWornRiskStrategy() throws RobotSafetyException {
        MachineryRiskStrategy strategy = factory.createStrategy(MachineryState.Worn);

        assertInstanceOf(WornRiskStrategy.class, strategy);
        assertEquals(1.3, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should dispatch MachineryState.Faulty to FaultyRiskStrategy (2.0)")
    void shouldCreateFaultyRiskStrategy() throws RobotSafetyException {
        MachineryRiskStrategy strategy = factory.createStrategy(MachineryState.Faulty);

        assertInstanceOf(FaultyRiskStrategy.class, strategy);
        assertEquals(2.0, strategy.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should dispatch MachineryState.Critical to CriticalRiskStrategy (3.0)")
    void shouldCreateCriticalRiskStrategy() throws RobotSafetyException {
        MachineryRiskStrategy strategy = factory.createStrategy(MachineryState.Critical);

        assertInstanceOf(CriticalRiskStrategy.class, strategy);
        assertEquals(3.0, strategy.getRiskFactor(), 1e-9);
    }

    @ParameterizedTest(name = "Should create a valid strategy for enum constant {0}")
    @EnumSource(MachineryState.class)
    void shouldDispatchEverySupportedMachineryState(MachineryState state) throws RobotSafetyException {
        MachineryRiskStrategy strategy = factory.createStrategy(state);

        assertNotNull(strategy);
        assertTrue(strategy.getRiskFactor() > 0.0);
    }

    @Test
    @DisplayName("Should instantiate a fresh strategy object on each factory call")
    void shouldReturnFreshStrategyInstanceEachCall() throws RobotSafetyException {
        MachineryRiskStrategy first = factory.createStrategy(MachineryState.Critical);
        MachineryRiskStrategy second = factory.createStrategy(MachineryState.Critical);

        assertNotSame(first, second);
        assertEquals(first.getRiskFactor(), second.getRiskFactor(), 1e-9);
    }

    @Test
    @DisplayName("Should reject null MachineryState with exact RobotSafetyException message")
    void shouldRejectNullMachineryState() {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> factory.createStrategy(null)
        );

        assertEquals("Error: Unsupported machinery state", exception.getMessage());
    }
}
