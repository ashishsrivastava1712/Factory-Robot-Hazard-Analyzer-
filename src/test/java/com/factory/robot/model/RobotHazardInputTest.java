package com.factory.robot.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("RobotHazardInput Unit Tests")
class RobotHazardInputTest {

    @Test
    @DisplayName("Should initialize and expose all fields via getters")
    void shouldInitializeRobotHazardInput() {
        RobotHazardInput input = new RobotHazardInput(0.5, 10, "Critical");

        assertEquals(0.5, input.getArmPrecision(), 1e-9);
        assertEquals(10, input.getWorkerDensity());
        assertEquals("Critical", input.getMachineryState());
    }

    @ParameterizedTest(name = "precision={0}, density={1}, state={2}")
    @CsvSource({
            "0.0, 1, Worn",
            "1.0, 20, Critical",
            "0.75, 12, Faulty",
            "0.0001, 2, Worn",
            "0.9999, 19, Faulty"
    })
    @DisplayName("Should accurately store valid boundary and typical inputs")
    void shouldStoreBoundaryAndTypicalInputs(double precision, int density, String state) {
        RobotHazardInput input = new RobotHazardInput(precision, density, state);

        assertEquals(precision, input.getArmPrecision(), 1e-12);
        assertEquals(density, input.getWorkerDensity());
        assertEquals(state, input.getMachineryState());
    }

    @Test
    @DisplayName("Should preserve raw invalid values for downstream validation")
    void shouldPreserveRawValuesIncludingNullAndNonFinite() {
        RobotHazardInput nanInput = new RobotHazardInput(Double.NaN, -5, null);
        RobotHazardInput infInput = new RobotHazardInput(Double.POSITIVE_INFINITY, 25, "   ");

        assertTrue(Double.isNaN(nanInput.getArmPrecision()));
        assertEquals(-5, nanInput.getWorkerDensity());
        assertNull(nanInput.getMachineryState());

        assertTrue(Double.isInfinite(infInput.getArmPrecision()));
        assertEquals(25, infInput.getWorkerDensity());
        assertEquals("   ", infInput.getMachineryState());
    }

    @Test
    @DisplayName("Should enforce immutability with private final fields and no setters")
    void shouldEnforceImmutability() {
        Field[] fields = RobotHazardInput.class.getDeclaredFields();
        assertEquals(3, fields.length);

        for (Field field : fields) {
            assertTrue(Modifier.isPrivate(field.getModifiers()),
                    () -> "Field should be private: " + field.getName());
            assertTrue(Modifier.isFinal(field.getModifiers()),
                    () -> "Field should be final: " + field.getName());
        }

        for (Method method : RobotHazardInput.class.getDeclaredMethods()) {
            assertFalse(method.getName().startsWith("set"),
                    () -> "Immutable model should not declare setter: " + method.getName());
        }
    }

    @Test
    @DisplayName("Should keep separate instances independent")
    void shouldMaintainInstanceIndependence() {
        RobotHazardInput first = new RobotHazardInput(0.2, 4, "Worn");
        RobotHazardInput second = new RobotHazardInput(0.9, 18, "Critical");

        assertNotSame(first, second);
        assertEquals(0.2, first.getArmPrecision(), 1e-9);
        assertEquals(0.9, second.getArmPrecision(), 1e-9);
        assertEquals(4, first.getWorkerDensity());
        assertEquals(18, second.getWorkerDensity());
        assertEquals("Worn", first.getMachineryState());
        assertEquals("Critical", second.getMachineryState());
    }
}
