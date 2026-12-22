package cl.ufro.isoft.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("AgreementDiscount: descuentos por convenio")
class AgreementDiscountTest {

    private final AgreementDiscount discount = new AgreementDiscount();

    @ParameterizedTest(name = "R1: convenio \"{0}\" no aplica descuento")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void withoutAgreementKeepsFee(String agreement) {
        assertEquals(2400, discount.apply(2400, agreement, 0));
    }

    @ParameterizedTest(name = "R2: STUDENT sobre ${0} -> ${1}")
    @CsvSource({
        "2400, 1680",
        "1001, 700"
    })
    void studentGetsThirtyPercentOff(int fee, int expected) {
        assertEquals(expected, discount.apply(fee, "STUDENT", 0));
    }

    @ParameterizedTest(name = "R2: STAFF sobre ${0} -> ${1}")
    @CsvSource({
        "2400, 1200",
        "999,  499"
    })
    void staffGetsFiftyPercentOff(int fee, int expected) {
        assertEquals(expected, discount.apply(fee, "STAFF", 0));
    }

    @ParameterizedTest(name = "R3: ${0}, convenio {1}, compras ${2} -> ${3}")
    @CsvSource(nullValues = "null", value = {
        "2400, null,    20000, 1400",
        "2400, null,    19999, 2400",
        "2400, STUDENT, 25000, 680"
    })
    void purchasesOfTwentyThousandOrMoreTakeOffOneThousand(int fee, String agreement, int purchases, int expected) {
        assertEquals(expected, discount.apply(fee, agreement, purchases));
    }

    @ParameterizedTest(name = "R4: ${0}, convenio {1}, compras ${2} -> ${3}")
    @CsvSource(nullValues = "null", value = {
        "1200, STAFF, 25000, 0",
        "500,  null,  20000, 0",
        "1000, null,  20000, 0"
    })
    void finalAmountIsNeverNegative(int fee, String agreement, int purchases, int expected) {
        assertEquals(expected, discount.apply(fee, agreement, purchases));
    }

    @ParameterizedTest(name = "R5: convenio desconocido \"{0}\" lanza IllegalArgumentException")
    @ValueSource(strings = {"VIP", "student"})
    void rejectsUnknownAgreement(String agreement) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discount.apply(2400, agreement, 0));
        assertEquals("Agreement without barrier", exception.getMessage());
    }

    @ParameterizedTest(name = "R5: tarifa negativa ${0} lanza IllegalArgumentException")
    @ValueSource(ints = {-1, -2400})
    void rejectsNegativeFee(int fee) {
        assertThrows(IllegalArgumentException.class, () -> discount.apply(fee, "STUDENT", 0));
    }

    @Test
    @DisplayName("R5: tarifa $0 es válida")
    void acceptsZeroFee() {
        assertEquals(0, discount.apply(0, "STUDENT", 0));
    }

    @ParameterizedTest(name = "R5: compras negativas ${0} lanzan IllegalArgumentException")
    @ValueSource(ints = {-1, -20000})
    void rejectsNegativePurchaseAmount(int purchases) {
        assertThrows(IllegalArgumentException.class, () -> discount.apply(2400, null, purchases));
    }

    @ParameterizedTest(name = "R2: tarifa máxima ${0} con {1} no desborda -> ${2}")
    @CsvSource({
        "2147483647, STUDENT, 1503238552",
        "2147483647, STAFF,   1073741823"
    })
    void largeFeesDoNotOverflow(int fee, String agreement, int expected) {
        assertEquals(expected, discount.apply(fee, agreement, 0));
    }
}
