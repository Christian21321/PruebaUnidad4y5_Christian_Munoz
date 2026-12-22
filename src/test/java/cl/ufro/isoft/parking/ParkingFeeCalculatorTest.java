package cl.ufro.isoft.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Black-box tests derived from the fee rules (equivalence partitioning and
 * boundary value analysis). Case ids (TC-xx) match docs/answers.md.
 */
@DisplayName("ParkingFeeCalculator: reglas de cobro")
class ParkingFeeCalculatorTest {

    private static final String CASE_NAME = "{0}: {1} min, {2}, finDeSemana={3} -> ${4}";

    private final ParkingFeeCalculator calculator = new ParkingFeeCalculator();

    @Nested
    @DisplayName("Regla 1: duración entre 0 y 1440 minutos")
    class Duration {

        @ParameterizedTest(name = "{0}: {1} min lanza IllegalArgumentException")
        @CsvSource({
            "TC-01, -1",
            "TC-02, 1441",
            "TC-03, -2147483648",
            "TC-04, 2147483647"
        })
        void rejectsMinutesOutOfRange(String id, int minutes) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(minutes, "CAR", false));
        }

        @ParameterizedTest(name = CASE_NAME)
        @CsvSource({
            "TC-05, 0,    CAR, false, 0",
            "TC-06, 1440, CAR, false, 9600"
        })
        void acceptsBoundaryMinutes(String id, int minutes, String type, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, type, weekend));
        }
    }

    @Nested
    @DisplayName("Regla 2: estadías de hasta 15 minutos no pagan")
    class FreeTime {

        @ParameterizedTest(name = CASE_NAME)
        @CsvSource({
            "TC-07, 10, CAR,        false, 0",
            "TC-08, 15, CAR,        false, 0",
            "TC-09, 15, MOTORCYCLE, false, 0",
            "TC-10, 15, PICKUP,     true,  0",
            "TC-11, 16, CAR,        false, 1200"
        })
        void staysUpToFifteenMinutesAreFree(String id, int minutes, String type, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, type, weekend));
        }
    }

    @Nested
    @DisplayName("Regla 3: cobro por hora o fracción según tipo de vehículo")
    class HourlyRate {

        @ParameterizedTest(name = CASE_NAME)
        @CsvSource({
            "TC-12, 60, CAR,        false, 1200",
            "TC-13, 61, CAR,        false, 2400",
            "TC-14, 90, CAR,        false, 2400",
            "TC-15, 60, MOTORCYCLE, false, 600",
            "TC-16, 61, MOTORCYCLE, false, 1200",
            "TC-17, 60, PICKUP,     false, 1500",
            "TC-18, 61, PICKUP,     false, 3000"
        })
        void chargesEveryStartedHour(String id, int minutes, String type, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, type, weekend));
        }

        @ParameterizedTest(name = "TC-19..20: tipo \"{0}\" lanza IllegalArgumentException")
        @ValueSource(strings = {"BUS", "car"})
        void rejectsUnknownVehicleType(String type) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(90, type, false));
        }

        @ParameterizedTest(name = "TC-21..22: tipo nulo o vacío lanza IllegalArgumentException")
        @NullAndEmptySource
        void rejectsMissingVehicleType(String type) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(90, type, false));
        }

        @Test
        @DisplayName("TC-23: tipo inválido se rechaza aunque la estadía sea gratis")
        void rejectsUnknownVehicleTypeEvenWhenFree() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(10, "BUS", false));
        }
    }

    @Nested
    @DisplayName("Regla 4: tope diario de 8 horas")
    class DailyCap {

        @ParameterizedTest(name = CASE_NAME)
        @CsvSource({
            "TC-24, 420,  CAR,        false, 8400",
            "TC-25, 437,  CAR,        false, 9600",
            "TC-26, 480,  CAR,        false, 9600",
            "TC-27, 481,  CAR,        false, 9600",
            "TC-28, 480,  MOTORCYCLE, false, 4800",
            "TC-29, 481,  MOTORCYCLE, false, 4800",
            "TC-30, 1440, MOTORCYCLE, false, 4800",
            "TC-31, 480,  PICKUP,     false, 12000",
            "TC-32, 600,  PICKUP,     false, 12000",
            "TC-33, 1440, PICKUP,     false, 12000"
        })
        void neverChargesMoreThanEightHours(String id, int minutes, String type, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, type, weekend));
        }
    }

    @Nested
    @DisplayName("Regla 5: recargo de 20 % en fin de semana, después del tope")
    class WeekendSurcharge {

        @ParameterizedTest(name = CASE_NAME)
        @CsvSource({
            "TC-34, 90,   MOTORCYCLE, true, 1440",
            "TC-35, 90,   CAR,        true, 2880",
            "TC-36, 61,   PICKUP,     true, 3600",
            "TC-37, 600,  PICKUP,     true, 14400",
            "TC-38, 1440, MOTORCYCLE, true, 5760",
            "TC-39, 1440, CAR,        true, 11520"
        })
        void addsTwentyPercentAfterCap(String id, int minutes, String type, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, type, weekend));
        }
    }
}
