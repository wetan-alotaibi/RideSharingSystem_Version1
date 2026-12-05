package pkg212_project2;
public class SharedRide extends Ride implements ISharedRide {
    private IBST<Integer, IRider> participants;

    // Builds the shared ride, with no participants yet.
    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
                      ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // Returns the participants sorted by rider ID (an in-order walk).
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Adds the rider; false if already a participant (insert refuses a repeated key).
    public boolean addParticipant(IRider rider) {
        return participants.insert(rider.getId(), rider);
    }

    // Removes the rider with this ID; false if not a participant.
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // Returns true if nobody is left on the ride.
    public boolean isEmpty() {
        return participants.empty();
    }

    // Returns true if the rider with this ID is a participant: one search, O(h).
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    // Returns the ride's text followed by its riders, by ID.
    public String toString() {
        String s = "Shared  " + super.toString() + " | Riders: ";
        LinkedList<IRider> list = participants.inOrder();
        if (list.empty())
            return s + "none";
        list.findFirst();
        while (!list.last()) {
            IRider r = list.retrieve();
            s = s + r.getId() + " " + r.getName() + ", ";
            list.findNext();
        }
        IRider r = list.retrieve();
        return s + r.getId() + " " + r.getName();
    }
}
