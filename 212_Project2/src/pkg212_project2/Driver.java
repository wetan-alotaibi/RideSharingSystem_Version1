package pkg212_project2;

public class Driver extends Person implements IDriver {
    private final String vehiclePlate;
    private final VehicleType vehicleType;

    // Builds the driver; a wrong phone number or plate throws IllegalArgumentException.
    public Driver(int id, String name, String phoneNumber, String vehiclePlate,
                  VehicleType vehicleType) {
        super(id, name, phoneNumber);
        checkPlate(vehiclePlate);
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // Throws IllegalArgumentException unless the plate is 3 capital letters and 4 digits.
    private static void checkPlate(String plate) {
        // rule: the plate has 7 characters ...
        if (plate == null || plate.length() != 7)
            throw new IllegalArgumentException("the plate must have 7 characters");
        // rule: ... 3 capital letters first ...
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (c < 'A' || c > 'Z')
                throw new IllegalArgumentException("the plate must start with 3 capitals");
        }
        // rule: ... then 4 digits
        for (int i = 3; i < 7; i++) {
            char c = plate.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("the plate must end with 4 digits");
        }
    }

    // Returns the vehicle plate.
    public String getVehiclePlate() {
        return vehiclePlate;
    }

    // Returns the vehicle type.
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // Compares drivers by ID.
    public int compareTo(IDriver other) {
        return getId() - other.getId();
    }

    // Returns "Driver id | name | phone | plate | type".
    public String toString() {
        return "Driver " + super.toString() + " | " + vehiclePlate + " | " + vehicleType;
    }
}
