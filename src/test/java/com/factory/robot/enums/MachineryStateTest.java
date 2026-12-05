package com.factory.robot.enums;

import com.factory.robot.exception.RobotSafetyException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("MachineryState Enum Unit Tests")
class MachineryStateTest {

    private static final String UNSUPPORTED_STATE_ERROR = "Error: Unsupported machinery state";

    @Test
    @DisplayName("Should define exactly three machinery states in order")
    void shouldDefineExactlyThreeStates() {
        MachineryState[] states = MachineryState.values();

        assertEquals(3, states.length);
        assertArrayEquals(
                new MachineryState[]{MachineryState.Worn, MachineryState.Faulty, MachineryState.Critical},
                states
        );
    }

    @Test
    @DisplayName("Should convert exact string 'Worn' to MachineryState.Worn")
    void shouldConvertWornState() throws RobotSafetyException {
        assertEquals(MachineryState.Worn, MachineryState.fromString("Worn"));
    }

    @Test
    @DisplayName("Should convert exact string 'Faulty' to MachineryState.Faulty")
    void shouldConvertFaultyState() throws RobotSafetyException {
        assertEquals(MachineryState.Faulty, MachineryState.fromString("Faulty"));
    }

    @Test
    @DisplayName("Should convert exact string 'Critical' to MachineryState.Critical")
    void shouldConvertCriticalState() throws RobotSafetyException {
        assertEquals(MachineryState.Critical, MachineryState.fromString("Critical"));
    }

    @ParameterizedTest(name = "Should reject case-mismatched state: \"{0}\"")
    @ValueSource(strings = {"worn", "WORN", "wOrN", "faulty", "FAULTY", "critical", "CRITICAL"})
    void shouldRejectCaseMismatchedStates(String invalidCaseState) {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> MachineryState.fromString(invalidCaseState)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Should reject unsupported or blank state: \"{0}\"")
    @ValueSource(strings = {"", " ", "   ", "\t\n", " Worn", "Worn ", "Faulty ", "Optimal", "Healthy", "Broken", "123"})
    void shouldRejectUnsupportedBlankOrPaddedStates(String invalidState) {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> MachineryState.fromString(invalidState)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null state with exact unsupported state message")
    void shouldRejectNullState() {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> MachineryState.fromString(null)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }
}
