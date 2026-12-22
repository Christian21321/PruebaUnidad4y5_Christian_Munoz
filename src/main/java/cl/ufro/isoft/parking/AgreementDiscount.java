package cl.ufro.isoft.parking;

/**
 * Applies agreement discounts to an already calculated parking fee.
 */
public class AgreementDiscount {

    private static final int STUDENT_DISCOUNT_PERCENT = 30;
    private static final int STAFF_DISCOUNT_PERCENT = 50;
    private static final int PURCHASE_THRESHOLD = 20_000;
    private static final int PURCHASE_REBATE = 1_000;
    private static final int FULL_PERCENT = 100;

    /**
     * Returns the final amount to pay.
     *
     * @param fee            fee already calculated; must not be negative
     * @param agreement      {@code STUDENT}, {@code STAFF}, or null/blank for no agreement
     * @param purchaseAmount total purchases; must not be negative
     * @return final amount, never below 0
     * @throws IllegalArgumentException for an unknown agreement or a negative amount
     */
    public int apply(int fee, String agreement, int purchaseAmount) {
        requireNonNegative(fee, "Fee must not be negative");
        requireNonNegative(purchaseAmount, "Purchase amount must not be negative");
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

    /** Integer division drops the decimals of the discounted amount. */
    private static int discount(int fee, int percent) {
        return (int) ((long) fee * (FULL_PERCENT - percent) / FULL_PERCENT);
    }

    private static void requireNonNegative(int value, String message) {
        if (value < 0) {
            throw new IllegalArgumentException(message);
        }
    }
}
