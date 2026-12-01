package pkg212_project2;

public class Rider extends Person implements IRider {
    private final String email;
    private final String homeCity;

    // Builds the rider; a wrong phone number throws IllegalArgumentException (in Person).
    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        this.email = email;
        this.homeCity = homeCity;
    }

    // Returns the email address.
    public String getEmail() {
        return email;
    }

    // Returns the home city.
    public String getHomeCity() {
        return homeCity;
    }

    // Compares riders by ID.
    public int compareTo(IRider other) {
        return getId() - other.getId();
    }

    // Returns "Rider id | name | phone | email | city".
    public String toString() {
        return "Rider " + super.toString() + " | " + email + " | " + homeCity;
    }
}
