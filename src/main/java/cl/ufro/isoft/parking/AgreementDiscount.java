package cl.ufro.isoft.parking;

/**
 * Applies agreement discounts to an already calculated parking fee.
 */
public class AgreementDiscount {

    public int apply(int fee, String agreement, int purchaseAmount) {
        if ("STUDENT".equals(agreement)) {
            return fee * 70 / 100;
        }
        if ("STAFF".equals(agreement)) {
            return fee * 50 / 100;
        }
        return fee;
    }
}
