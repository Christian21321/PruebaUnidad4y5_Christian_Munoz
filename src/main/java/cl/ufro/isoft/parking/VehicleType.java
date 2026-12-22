package cl.ufro.isoft.parking;

/**
 * Vehicle types accepted by the parking lot, with their hourly rate.
 * Adding a new type only requires a new constant here.
 */
enum VehicleType {
    CAR(1200),
    MOTORCYCLE(600),
    PICKUP(1500);

    private final int hourlyRate;

    VehicleType(int hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    int hourlyRate() {
        return hourlyRate;
    }

    /**
     * Resolves a vehicle type by its exact (case-sensitive) name.
     *
     * @throws IllegalArgumentException if the code is null or unknown
     */
    static VehicleType fromCode(String code) {
        for (VehicleType type : values()) {
            if (type.name().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid vehicle type: " + code);
    }
}
