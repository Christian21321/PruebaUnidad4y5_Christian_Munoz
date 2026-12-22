package cl.ufro.isoft.parking;

/**
 * Applies agreement discounts to an already calculated parking fee.
 */
public class AgreementDiscount {

    public int apply(int fee, String agreement, int purchaseAmount) {
        int amount = fee;
        if ("STUDENT".equals(agreement)) {
            amount = fee * 70 / 100;
        }
        if ("STAFF".equals(agreement)) {
            amount = fee * 50 / 100;
        }
        if (purchaseAmount >= 20000) {
            amount = amount - 1000;
        }
        return Math.max(0, amount);
    }
}
