package com.factory.robot.validation;

import com.factory.robot.enums.MachineryState;
import com.factory.robot.exception.RobotSafetyException;
import com.factory.robot.model.RobotHazardInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("HazardInputValidator Unit Tests")
class HazardInputValidatorTest {

    private static final String NULL_INPUT_ERROR = "Error: Robot hazard input cannot be null";
    private static final String ARM_PRECISION_ERROR = "Error: Arm precision must be 0.0-1.0";
    private static final String WORKER_DENSITY_ERROR = "Error: Worker density must be 1-20";
    private static final String UNSUPPORTED_STATE_ERROR = "Error: Unsupported machinery state";

    private final HazardInputValidator validator = new HazardInputValidator();

    @ParameterizedTest(name = "Valid boundary/typical input: precision={0}, density={1}, state={2}")
    @CsvSource({
            "0.0, 1, Worn, Worn",
            "1.0, 20, Critical, Critical",
            "0.0, 20, Faulty, Faulty",
            "1.0, 1, Worn, Worn",
            "0.5, 10, Faulty, Faulty",
            "0.25, 15, Critical, Critical"
    })
    @DisplayName("Should accept valid boundary and mid-range inputs")
    void shouldValidateValidInputsAndReturnMachineryState(
            double precision, int density, String stateText, MachineryState expectedState)
            throws RobotSafetyException {

        RobotHazardInput input = new RobotHazardInput(precision, density, stateText);

        assertEquals(expectedState, validator.validate(input));
    }

    @Test
    @DisplayName("Should reject null RobotHazardInput with exact error message")
    void shouldRejectNullInput() {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(null)
        );

        assertEquals(NULL_INPUT_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Invalid arm precision: {0}")
    @ValueSource(doubles = {
            -0.001, -0.5, -1.0, -Double.MIN_VALUE,
            1.001, 1.5, 100.0,
            Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    })
    @DisplayName("Should reject out-of-range and non-finite arm precision values")
    void shouldRejectInvalidArmPrecision(double invalidPrecision) {
        RobotHazardInput input = new RobotHazardInput(invalidPrecision, 10, "Worn");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(ARM_PRECISION_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Invalid worker density: {0}")
    @ValueSource(ints = {Integer.MIN_VALUE, -5, -1, 0, 21, 25, 100, Integer.MAX_VALUE})
    @DisplayName("Should reject worker density outside inclusive 1-20 range")
    void shouldRejectInvalidWorkerDensity(int invalidDensity) {
        RobotHazardInput input = new RobotHazardInput(0.5, invalidDensity, "Worn");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(WORKER_DENSITY_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Invalid machinery state string: \"{0}\"")
    @ValueSource(strings = {"", " ", "   ", "worn", "WORN", "faulty", "FAULTY", "critical", "CRITICAL", "Optimal", " Worn "})
    @DisplayName("Should reject blank, case-mismatched, padded, and unsupported machinery states")
    void shouldRejectInvalidMachineryStateStrings(String invalidState) {
        RobotHazardInput input = new RobotHazardInput(0.5, 10, invalidState);

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null machinery state string with exact error message")
    void shouldRejectNullMachineryState() {
        RobotHazardInput input = new RobotHazardInput(0.5, 10, null);

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should fail fast on arm precision before checking worker density or machinery state")
    void shouldValidateArmPrecisionBeforeWorkerDensityAndState() {
        RobotHazardInput input = new RobotHazardInput(-0.001, 0, "InvalidState");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(ARM_PRECISION_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should fail fast on worker density before checking machinery state")
    void shouldValidateWorkerDensityBeforeMachineryState() {
        RobotHazardInput input = new RobotHazardInput(0.5, 21, "InvalidState");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> validator.validate(input)
        );

        assertEquals(WORKER_DENSITY_ERROR, exception.getMessage());
    }
}
