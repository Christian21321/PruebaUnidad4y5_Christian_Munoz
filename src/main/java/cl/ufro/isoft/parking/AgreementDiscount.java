package cl.ufro.isoft.parking;

/**
 * Applies agreement discounts to an already calculated parking fee.
 */
public class AgreementDiscount {

    private static final int STUDENT_DISCOUNT_PERCENT = 30;
    private static final int STAFF_DISCOUNT_PERCENT = 50;
    private static final int PURCHASE_THRESHOLD = 20_000;
    private static final int PURCHASE_REBATE = 1_000;

    public int apply(int fee, String agreement, int purchaseAmount) {
        if (fee < 0) {
            throw new IllegalArgumentException("Fee must not be negative");
        }
        if (purchaseAmount < 0) {
            throw new IllegalArgumentException("Purchase amount must not be negative");
        }
        int amount = applyAgreement(fee, agreement);
        if (purchaseAmount >= PURCHASE_THRESHOLD) {
            amount -= PURCHASE_REBATE;
        }
        return Math.max(0, amount);
    }

    private static int applyAgreement(int fee, String agreement) {
        if (agreement == null || agreement.isBlank()) {
            return fee;
        }
        return switch (agreement) {
            case "STUDENT" -> discount(fee, STUDENT_DISCOUNT_PERCENT);
            case "STAFF" -> discount(fee, STAFF_DISCOUNT_PERCENT);
            default -> throw new IllegalArgumentException("Agreement without barrier");
        };
    }

    private static int discount(int fee, int percent) {
        return (int) ((long) fee * (100 - percent) / 100);
    }
}
