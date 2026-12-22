package cl.ufro.isoft.parking;

/**
 * Calculates the penalty for exceeding the maximum stay.
 */
public class PenaltyCalculator {

    public int calculate(int excessMinutes, boolean repeatOffender, boolean reservedZone) {
        int penalty = 0;
        if (excessMinutes > 0) {
            penalty = 5000;
            while (excessMinutes > 60 && penalty < 20000) {
                penalty += 3000;
                excessMinutes -= 60;
            }
            if (reservedZone) {
                penalty += 10000;
            } else if (repeatOffender) {
                penalty += 4000;
            }
        }
        return penalty;
    }
}
