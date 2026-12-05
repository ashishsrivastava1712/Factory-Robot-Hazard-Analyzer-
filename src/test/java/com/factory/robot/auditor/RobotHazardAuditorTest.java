package com.factory.robot.auditor;

import com.factory.robot.enums.MachineryState;
import com.factory.robot.exception.RobotSafetyException;
import com.factory.robot.factory.MachineryRiskFactory;
import com.factory.robot.model.RobotHazardInput;
import com.factory.robot.strategy.MachineryRiskStrategy;
import com.factory.robot.validation.HazardInputValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("RobotHazardAuditor Unit & Integration Tests")
class RobotHazardAuditorTest {

    private static final String NULL_INPUT_ERROR = "Error: Robot hazard input cannot be null";
    private static final String ARM_PRECISION_ERROR = "Error: Arm precision must be 0.0-1.0";
    private static final String WORKER_DENSITY_ERROR = "Error: Worker density must be 1-20";
    private static final String UNSUPPORTED_STATE_ERROR = "Error: Unsupported machinery state";

    private RobotHazardAuditor auditor;

    @BeforeEach
    void setUp() {
        auditor = new RobotHazardAuditor(
                new HazardInputValidator(),
                new MachineryRiskFactory()
        );
    }

    @ParameterizedTest(name = "precision={0}, density={1}, state={2} => expectedRisk={3}")
    @CsvSource({
            // Typical mid-range calculations across all 3 states
            "0.5, 10, Worn, 20.5",
            "0.5, 10, Faulty, 27.5",
            "0.5, 10, Critical, 37.5",
            "0.2, 5, Worn, 18.5",
            "0.8, 15, Faulty, 33.0",
            "0.75, 8, Critical, 27.75",
            // Lower precision (0.0) & lower density (1) corner across all 3 states
            "0.0, 1, Worn, 16.3",
            "0.0, 1, Faulty, 17.0",
            "0.0, 1, Critical, 18.0",
            // Upper precision (1.0) & lower density (1) corner (minimum possible scores)
            "1.0, 1, Worn, 1.3",
            "1.0, 1, Faulty, 2.0",
            "1.0, 1, Critical, 3.0",
            // Lower precision (0.0) & upper density (20) corner (maximum possible scores)
            "0.0, 20, Worn, 41.0",
            "0.0, 20, Faulty, 55.0",
            "0.0, 20, Critical, 75.0",
            // Upper precision (1.0) & upper density (20) corner
            "1.0, 20, Worn, 26.0",
            "1.0, 20, Faulty, 40.0",
            "1.0, 20, Critical, 60.0"
    })
    @DisplayName("Should calculate exact hazard risk formula across all states and boundary corners")
    void shouldCalculateExactFormulaAcrossStatesAndBoundaries(
            double armPrecision, int workerDensity, String machineryState, double expectedScore)
            throws RobotSafetyException {

        RobotHazardInput input = new RobotHazardInput(armPrecision, workerDensity, machineryState);

        assertEquals(expectedScore, auditor.calculateHazardRisk(input), 1e-9);
    }

    @ParameterizedTest(name = "Should reject invalid arm precision: {0}")
    @ValueSource(doubles = {-0.001, -1.0, 1.001, 1.3, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void shouldRejectInvalidAndNonFiniteArmPrecision(double invalidPrecision) {
        RobotHazardInput input = new RobotHazardInput(invalidPrecision, 10, "Worn");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> auditor.calculateHazardRisk(input)
        );

        assertEquals(ARM_PRECISION_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Should reject invalid worker density: {0}")
    @ValueSource(ints = {-5, 0, 21, 26})
    void shouldRejectInvalidWorkerDensity(int invalidDensity) {
        RobotHazardInput input = new RobotHazardInput(0.7, invalidDensity, "Critical");

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> auditor.calculateHazardRisk(input)
        );

        assertEquals(WORKER_DENSITY_ERROR, exception.getMessage());
    }

    @ParameterizedTest(name = "Should reject invalid machinery state: \"{0}\"")
    @ValueSource(strings = {"", "   ", "worn", "FAULTY", "critical", "Optimal"})
    void shouldRejectInvalidMachineryStateStrings(String invalidState) {
        RobotHazardInput input = new RobotHazardInput(0.3, 14, invalidState);

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> auditor.calculateHazardRisk(input)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null machinery state inside input")
    void shouldRejectNullMachineryState() {
        RobotHazardInput input = new RobotHazardInput(0.5, 10, null);

        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> auditor.calculateHazardRisk(input)
        );

        assertEquals(UNSUPPORTED_STATE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null RobotHazardInput")
    void shouldRejectNullInput() {
        RobotSafetyException exception = assertThrows(
                RobotSafetyException.class,
                () -> auditor.calculateHazardRisk(null)
        );

        assertEquals(NULL_INPUT_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Should delegate strategy creation to injected MachineryRiskFactory")
    void shouldUseInjectedRiskFactoryDependency() throws RobotSafetyException {
        MachineryRiskFactory customFactory = new MachineryRiskFactory() {
            @Override
            public MachineryRiskStrategy createStrategy(MachineryState state) {
                return () -> 4.0;
            }
        };

        RobotHazardAuditor customAuditor = new RobotHazardAuditor(
                new HazardInputValidator(),
                customFactory
        );

        // ((1.0 - 0.5) * 15.0) + (10 * 4.0) = 7.5 + 40.0 = 47.5
        RobotHazardInput input = new RobotHazardInput(0.5, 10, "Worn");
        assertEquals(47.5, customAuditor.calculateHazardRisk(input), 1e-9);
    }
}
