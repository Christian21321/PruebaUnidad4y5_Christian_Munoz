package cl.ufro.isoft.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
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
}
