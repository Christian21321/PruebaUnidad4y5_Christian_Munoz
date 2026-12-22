package cl.ufro.isoft.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * White-box tests for PenaltyCalculator.calculate. Each basis-path case
 * covers one of the V(G) = 6 independent paths of the flow graph documented
 * in docs/answers.md (nodes 1..10).
 */
@DisplayName("PenaltyCalculator: caminos independientes")
class PenaltyCalculatorTest {

    private final PenaltyCalculator calculator = new PenaltyCalculator();

    @ParameterizedTest(name = "{0}: exceso={1}, reincidente={2}, zonaReservada={3} -> ${4}")
    @CsvSource({
        "C1 camino 1-10,                   0,   false, false, 0",
        "C2 camino 1-2-3-6-8-10,           30,  false, false, 5000",
        "C3 camino 1-2-3-6-7-10,           30,  false, true,  15000",
        "C4 camino 1-2-3-6-8-9-10,         30,  true,  false, 9000",
        "C5 camino 1-2-3-4-5-3-6-8-10,     90,  false, false, 8000",
        "C6 camino 1-2-3-(4-5-3)x5-4-6-8-10, 400, false, false, 20000"
    })
    void coversEveryIndependentPath(String path, int excessMinutes, boolean repeatOffender,
            boolean reservedZone, int expected) {
        assertEquals(expected, calculator.calculate(excessMinutes, repeatOffender, reservedZone));
    }

    @ParameterizedTest(name = "{0}: exceso={1}, reincidente={2}, zonaReservada={3} -> ${4}")
    @CsvSource({
        "Exceso negativo no multa,               -10,  false, false, 0",
        "Limite del ciclo: 60 min no itera,      60,   false, false, 5000",
        "Limite del ciclo: 61 min itera una vez, 61,   false, false, 8000",
        "Salida por ciclo con 360 min,           360,  false, false, 20000",
        "Zona reservada prevalece sobre reincidencia, 30, true, true, 15000",
        "Multa maxima,                           1000, true,  true,  30000"
    })
    void complementaryBoundaryCases(String description, int excessMinutes, boolean repeatOffender,
            boolean reservedZone, int expected) {
        assertEquals(expected, calculator.calculate(excessMinutes, repeatOffender, reservedZone));
    }
}
