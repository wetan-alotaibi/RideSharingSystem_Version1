package pkg212_project2;

public class PrivateRide extends Ride implements IPrivateRide {
    private final IRider rider;

    // Builds the private ride with the ID chosen by the system.
    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
                       ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    // Returns the rider.
    public IRider getRider() {
        return rider;
    }

    // Returns true if the rider of this ride has this ID.
    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

    // Returns the ride's text followed by its rider.
    public String toString() {
        return "Private " + super.toString() + " | Rider " + rider.getId() + " "
                + rider.getName();
    }
}
