package com.factory.robot;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("FactoryRobotHazardAnalyzer CLI End-to-End Tests")
class FactoryRobotHazardAnalyzerTest {

    @Test
    @DisplayName("Should print startup banner and all interactive prompts in order")
    void shouldDisplayStartupBannerAndPrompts() {
        String output = executeApplication("0.5\n10\nCritical\n");

        int bannerIdx = output.indexOf("Factory Robot Hazard Analyzer");
        int precisionPromptIdx = output.indexOf("Enter Arm Precision:");
        int densityPromptIdx = output.indexOf("Enter Worker Density:");
        int statePromptIdx = output.indexOf("Enter Machinery State:");
        int resultIdx = output.indexOf("Robot Hazard Risk Score: 37.5");

        assertTrue(bannerIdx >= 0);
        assertTrue(precisionPromptIdx > bannerIdx);
        assertTrue(densityPromptIdx > precisionPromptIdx);
        assertTrue(statePromptIdx > densityPromptIdx);
        assertTrue(resultIdx > statePromptIdx);
    }

    @ParameterizedTest(name = "CLI happy path: precision={0}, density={1}, state={2} => score={3}")
    @CsvSource({
            "0.5, 10, Worn, 20.5",
            "0.5, 10, Faulty, 27.5",
            "0.5, 10, Critical, 37.5",
            "0.0, 1, Worn, 16.3",
            "1.0, 1, Faulty, 2.0",
            "1.0, 20, Critical, 60.0",
            "0.0, 20, Critical, 75.0"
    })
    @DisplayName("Should display exact calculated hazard risk score for all valid states and boundaries")
    void shouldDisplayHazardRiskScoreForValidInputs(
            String precision, String density, String state, String expectedScore) {

        String simulatedInput = precision + "\n" + density + "\n" + state + "\n";
        String output = executeApplication(simulatedInput);

        assertTrue(output.contains("Robot Hazard Risk Score: " + expectedScore),
                () -> "Expected score " + expectedScore + " in output:\n" + output);
        assertFalse(output.contains("Error:"));
    }

    @ParameterizedTest(name = "CLI precision error: precision={0}")
    @CsvSource({
            "-0.001, 10, Worn",
            "1.001, 10, Worn",
            "1.3, 10, Critical"
    })
    @DisplayName("Should display arm precision error message without printing risk score")
    void shouldDisplayArmPrecisionValidationError(String precision, String density, String state) {
        String output = executeApplication(precision + "\n" + density + "\n" + state + "\n");

        assertTrue(output.contains("Error: Arm precision must be 0.0-1.0"));
        assertFalse(output.contains("Robot Hazard Risk Score:"));
    }

    @ParameterizedTest(name = "CLI density error: density={1}")
    @CsvSource({
            "0.5, 0, Worn",
            "0.5, -5, Faulty",
            "0.5, 21, Critical"
    })
    @DisplayName("Should display worker density error message without printing risk score")
    void shouldDisplayWorkerDensityValidationError(String precision, String density, String state) {
        String output = executeApplication(precision + "\n" + density + "\n" + state + "\n");

        assertTrue(output.contains("Error: Worker density must be 1-20"));
        assertFalse(output.contains("Robot Hazard Risk Score:"));
    }

    @ParameterizedTest(name = "CLI machinery state error: state=\"{2}\"")
    @CsvSource({
            "0.5, 10, Optimal",
            "0.5, 10, worn",
            "0.5, 10, CRITICAL"
    })
    @DisplayName("Should display unsupported machinery state error message for invalid or case-mismatched states")
    void shouldDisplayMachineryStateValidationError(String precision, String density, String state) {
        String output = executeApplication(precision + "\n" + density + "\n" + state + "\n");

        assertTrue(output.contains("Error: Unsupported machinery state"));
        assertFalse(output.contains("Robot Hazard Risk Score:"));
    }

    @Test
    @DisplayName("Should display unsupported machinery state error when blank line is entered")
    void shouldDisplayErrorForBlankMachineryState() {
        String output = executeApplication("0.5\n10\n\n");

        assertTrue(output.contains("Error: Unsupported machinery state"));
        assertFalse(output.contains("Robot Hazard Risk Score:"));
    }

    private String executeApplication(String simulatedInput) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;

        ByteArrayInputStream input = new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        );
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            FactoryRobotHazardAnalyzer.main(new String[]{});

            return output.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }
}
