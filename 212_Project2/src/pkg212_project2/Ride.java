package pkg212_project2;

public abstract class Ride implements IRide {
    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    // Builds the ride with the ID chosen by the system.
    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                IDriver driver) {
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    // Returns the ride ID.
    public int getRideId() {
        return rideId;
    }

    // Returns the pickup location.
    public String getPickupLocation() {
        return pickupLocation;
    }

    // Returns the drop-off location.
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    // Returns the time slot [pickup, drop-off).
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    // Returns the driver.
    public IDriver getDriver() {
        return driver;
    }

    // Compares rides by ride ID.
    public int compareTo(IRide other) {
        return rideId - other.getRideId();
    }

    // Returns "Ride id | from pickup time -> to drop-off time | Driver id name".
    public String toString() {
        return "Ride " + rideId + " | " + pickupLocation + " " + timeSlot.getStart().format()
                + " -> " + dropoffLocation + " " + timeSlot.getEnd().format()
                + " | Driver " + driver.getId() + " " + driver.getName();
    }
}
