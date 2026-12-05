package com.factory.robot.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("RobotSafetyException Unit Tests")
class RobotSafetyExceptionTest {

    @ParameterizedTest(name = "Should preserve domain error message: \"{0}\"")
    @ValueSource(strings = {
            "Error: Robot hazard input cannot be null",
            "Error: Arm precision must be 0.0-1.0",
            "Error: Worker density must be 1-20",
            "Error: Unsupported machinery state"
    })
    void shouldStoreAllDomainExceptionMessages(String expectedMessage) {
        RobotSafetyException exception = new RobotSafetyException(expectedMessage);

        assertEquals(expectedMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    @DisplayName("Should extend checked Exception and not RuntimeException")
    void shouldBeCheckedException() {
        RobotSafetyException exception = new RobotSafetyException("Robot safety error");

        assertInstanceOf(Exception.class, exception);
        assertFalse(RuntimeException.class.isAssignableFrom(RobotSafetyException.class));
    }

    @Test
    @DisplayName("Should allow empty error message without throwing")
    void shouldAllowEmptyMessage() {
        RobotSafetyException exception = new RobotSafetyException("");

        assertEquals("", exception.getMessage());
    }

    @Test
    @DisplayName("Should allow null error message without throwing")
    void shouldAllowNullMessage() {
        RobotSafetyException exception = new RobotSafetyException(null);

        assertNull(exception.getMessage());
    }

    @Test
    @DisplayName("Should be throwable and catchable with exact message intact")
    void shouldBeThrowableAndCatchable() {
        String message = "Error: Arm precision must be 0.0-1.0";

        RobotSafetyException thrown = assertThrows(
                RobotSafetyException.class,
                () -> {
                    throw new RobotSafetyException(message);
                }
        );

        assertEquals(message, thrown.getMessage());
    }
}
