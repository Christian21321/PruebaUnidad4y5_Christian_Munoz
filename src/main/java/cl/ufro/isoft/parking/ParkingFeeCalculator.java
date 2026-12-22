package cl.ufro.isoft.parking;

/**
 * Calculates the fee for a parking stay.
 * Legacy code: it has never been tested.
 */
public class ParkingFeeCalculator {

    public int calculate(int minutes, String vehicleType, boolean weekend) {
        int total = 0;
        int hours = 0;
        int discount = 0;
        if (minutes < 0 || minutes > 1440) {
            throw new IllegalArgumentException("Minutes must be between 0 and 1440");
        }
        if (vehicleType != null) {
            if (vehicleType.equals("CAR")) {
                if (minutes <= 15) {
                    total = 0;
                } else {
                    hours = minutes / 60;
                    if (minutes % 60 > 0) {
                        hours = hours + 1;
                    }
                    total = hours * 1200;
                    if (total > 9600) {
                        total = 9600;
                    }
                    if (weekend == true) {
                        total = total + total * 20 / 100;
                    }
                }
            } else {
                if (vehicleType.equals("MOTORCYCLE")) {
                    if (minutes <= 15) {
                        total = 0;
                    } else {
                        hours = minutes / 60;
                        if (minutes % 60 > 0) {
                            hours = hours + 1;
                        }
                        total = hours * 600;
                        if (total > 4800) {
                            total = 4800;
                        }
                        if (weekend == true) {
                            total = total + total * 20 / 100;
                        }
                    }
                } else {
                    if (vehicleType.equals("PICKUP")) {
                        if (minutes <= 15) {
                            total = 0;
                        } else {
                            hours = minutes / 60;
                            if (minutes % 60 > 0) {
                                hours = hours + 1;
                            }
                            total = hours * 1500;
                            if (total > 12000) {
                                total = 12000;
                            }
                            if (weekend == true) {
                                total = total + total * 20 / 100;
                            }
                        }
                    } else {
                        throw new IllegalArgumentException("Invalid vehicle type");
                    }
                }
            }
        } else {
            throw new IllegalArgumentException("Invalid vehicle type");
        }
        // if (minutes > 600) {
        //     total = total - 500;
        // }
        System.out.println("Calculated total: " + total);
        return total;
    }
}
