package cl.ufro.isoft.parking;

/**
 * Calculates the fee for a parking stay.
 */
public class ParkingFeeCalculator {

    private static final int MIN_MINUTES = 0;
    private static final int MAX_MINUTES = 1440;
    private static final int FREE_MINUTES = 15;
    private static final int MINUTES_PER_HOUR = 60;
    private static final int MAX_BILLABLE_HOURS = 8;
    private static final int WEEKEND_SURCHARGE_PERCENT = 20;
    private static final int FULL_PERCENT = 100;

    /**
     * Returns the fee for a stay.
     *
     * @param minutes     length of the stay, between 0 and 1440
     * @param vehicleType {@code CAR}, {@code MOTORCYCLE} or {@code PICKUP}
     * @param weekend     whether the weekend surcharge applies
     * @return fee in pesos
     * @throws IllegalArgumentException if the minutes are out of range or the vehicle type is unknown
     */
    public int calculate(int minutes, String vehicleType, boolean weekend) {
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException(
                    "Minutes must be between " + MIN_MINUTES + " and " + MAX_MINUTES);
        }
        VehicleType type = VehicleType.fromCode(vehicleType);
        if (minutes <= FREE_MINUTES) {
            return 0;
        }
        int fee = billableHours(minutes) * type.hourlyRate();
        return weekend ? withWeekendSurcharge(fee) : fee;
    }

    /** Every started hour is charged, up to the daily cap of 8 hours. */
    private static int billableHours(int minutes) {
        return Math.min(Math.ceilDiv(minutes, MINUTES_PER_HOUR), MAX_BILLABLE_HOURS);
    }

    /** The surcharge is applied to the already capped fee. */
    private static int withWeekendSurcharge(int fee) {
        return fee * (FULL_PERCENT + WEEKEND_SURCHARGE_PERCENT) / FULL_PERCENT;
    }
}
