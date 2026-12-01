package pkg212_project2;
public abstract class Person implements IPerson {
    private final int id;
    private final String name;
    private String phoneNumber;
    private IBST<ITimeSlot, IRide> schedule;    // this person's rides, keyed by time slot

    // Builds the person with an empty schedule; a wrong phone number throws IllegalArgumentException.
    public Person(int id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber);
        schedule = new BST<ITimeSlot, IRide>();
    }

    // Returns the ID.
    public int getId() {
        return id;
    }

    // Returns the full name.
    public String getName() {
        return name;
    }

    // Returns the phone number.
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Changes the phone number (the only setter: the phone is not a key of any index).
    public void setPhoneNumber(String phoneNumber) {
        // rule: the phone number has exactly 10 characters ...
        if (phoneNumber == null || phoneNumber.length() != 10)
            throw new IllegalArgumentException("the phone must have exactly 10 digits");
        // rule: ... and every one is a digit
        for (int i = 0; i < 10; i++) {
            char c = phoneNumber.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("the phone must have digits only");
        }
        this.phoneNumber = phoneNumber;
    }

    // Returns the schedule BST itself: the system inserts and removes rides in it.
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    // Returns "id | name | phone".
    public String toString() {
        return id + " | " + name + " | " + phoneNumber;
    }
}
