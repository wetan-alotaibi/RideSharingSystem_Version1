package pkg212_project2;
import java.util.Scanner;

// The command-line menu of Section 4: all input and output happens here.
public class Main {
   static Scanner input = new Scanner(System.in);
   static final boolean BALANCED = false ;
   static RideSharingSystem system = new RideSharingSystem(BALANCED);

    // Loads the three CSV files, then runs the menu until the user chooses 0.
    public static void main(String[] args) {
       printLoaded(system.loadRidersFromCSV("212_Project2/src/pkg212_project2/data/riders_100.csv"), "riders", "riders_100.csv");
       printLoaded(system.loadDriversFromCSV("212_Project2/src/pkg212_project2/data/drivers_30.csv"), "drivers", "drivers_30.csv");
       printLoaded(system.loadRidesFromCSV("212_Project2/src/pkg212_project2/data/rides_40.csv"), "rides", "rides_40.csv");
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    printRiders(system.getAllRiders());
                    break;
                case 2:
                    searchRider();
                    break;
                case 3:
                    printRiders(system.searchRidersByHomeCity(readText("Home city: ")));
                    break;
                case 4:
                    printRides(system.getAllRidesAlphabetically());
                    break;
                case 5:
                    showSchedule();
                    break;
                case 6:
                    showIndexes();
                    break;
                case 7:
                    addRider();
                    break;
                case 8:
                    ridesInTimeRange();
                    break;
                case 9:
                    availableDrivers();
                    break;
                case 10:
                    addRide();
                    break;
                case 11:
                    cancelRide();
                    break;
                case 12:
                    removeRider();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Wrong choice, try again.");
            }
        } while (choice != 0);
    }

    // Prints how many records a load method added (-1 means the file could not be opened).
    static void printLoaded(int count, String what, String fileName) {
        if (count == -1)
            System.out.println("Could not open " + fileName);
        else
            System.out.println("Loaded " + count + " " + what + " from " + fileName);
    }

    // Prints the twelve options and 0, numbered as in the assignment.
    static void printMenu() {
        System.out.println();
        System.out.println("===== Ride-Sharing System (Phase 2) =====");
        System.out.println("1. List all riders");
        System.out.println("2. Search for a rider by ID (with key comparisons)");
        System.out.println("3. Search for riders by home city");
        System.out.println("4. List all rides alphabetically by pickup location");
        System.out.println("5. Show the schedule of a rider or a driver");
        System.out.println("6. Show the size and height of the nine indexes");
        System.out.println("7. Add a rider");
        System.out.println("8. List the rides whose pickup time is in a range");
        System.out.println("9. Find the available drivers of a vehicle type for a time slot");
        System.out.println("10. Add a ride");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider (and cascade to their rides)");
        System.out.println("0. Exit");
    }

    // Option 2: one search in the rider-ID index, and how many nodes it visited.
    static void searchRider() {
        int id = readInt("Rider ID: ");
        IRider rider = system.searchRiderById(id);
        if (rider == null)
            System.out.println("No rider with ID " + id + ".");
        else
            System.out.println(rider);
        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
    }

    // Option 5: the rides of a rider's or a driver's schedule BST, in time order.
    static void showSchedule() {
        String who = readText("Rider or driver? (R/D): ").toUpperCase();
        IPerson person;
        if (who.equals("R")) {
            int id = readInt("Rider ID: ");
            person = system.searchRiderById(id);
        } else if (who.equals("D")) {
            int id = readInt("Driver ID: ");
            person = system.searchDriverById(id);
        } else {
            System.out.println("Failed: answer R or D.");
            return;
        }
        if (person == null) {
            System.out.println("Failed: no one with this ID.");
            return;
        }
        System.out.println(person);
        printRides(person.getSchedule().inOrder());
    }

    // Option 6: the size, the height and the smallest possible height of each index.
    static void showIndexes() {
        System.out.println(String.format("%-26s %5s %7s %16s", "Index", "Size", "Height",
                                         "Smallest height"));
        IndexName[] names = IndexName.values();
        for (int i = 0; i < names.length; i++) {
            int n = system.indexSize(names[i]);
            System.out.println(String.format("%-26s %5d %7d %16d", names[i], n,
                                             system.indexHeight(names[i]), smallestHeight(n)));
        }
    }

    // Returns ceil(log2(n + 1)): the height of the shortest BST with n keys.
    static int smallestHeight(int n) {
        int h = 0;
        int full = 0;                   // a full tree of height h holds 2^h - 1 keys
        while (full < n) {
            h++;
            full = 2 * full + 1;
        }
        return h;
    }

    // Option 7: reads a rider and adds it.
    static void addRider() {
        int id = readInt("Rider ID: ");
        String name = readText("Full name: ");
        String email = readText("Email: ");
        String phone = readText("Phone (10 digits): ");
        String city = readText("Home city: ");
        try {
            Rider rider = new Rider(id, name, email, phone, city);
            if (system.addRider(rider))
                System.out.println("Rider added.");
            else
                System.out.println("Failed: a rider with this ID already exists.");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    // Option 8: the rides whose pickup date/time is between two date/times.
    static void ridesInTimeRange() {
        IDateTime from = readDateTime("From (MM/DD/YYYY HH:MM): ");
        if (from == null)
            return;
        IDateTime to = readDateTime("To (MM/DD/YYYY HH:MM): ");
        if (to == null)
            return;
        printRides(system.searchRidesByPickupTimeRange(from, to));
    }

    // Option 9: the drivers of a vehicle type who are free during a time slot.
    static void availableDrivers() {
        VehicleType type = readVehicleType();
        if (type == null)
            return;
        ITimeSlot slot = readTimeSlot();
        if (slot == null)
            return;
        printDrivers(system.findAvailableDrivers(slot, type));
    }

    // Option 10: reads a private or a shared ride and schedules it.
    static void addRide() {
        String kind = readText("Private or shared ride? (P/S): ").toUpperCase();
        if (!kind.equals("P") && !kind.equals("S")) {
            System.out.println("Failed: answer P or S.");
            return;
        }
        String pickupLocation = readText("Pickup location: ");
        String dropoffLocation = readText("Drop-off location: ");
        ITimeSlot slot = readTimeSlot();
        if (slot == null)
            return;

        int rideId;
        if (kind.equals("P")) {
            int riderId = readInt("Rider ID: ");
            int driverId = readInt("Driver ID: ");
            rideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, slot,
                                                riderId, driverId);
        } else {
            int n = readInt("How many riders? (at least 2): ");
            if (n < 2) {
                System.out.println("Failed: a shared ride needs at least 2 riders.");
                return;
            }
            int[] riderIds = new int[n];
            for (int i = 0; i < n; i++)
                riderIds[i] = readInt("Rider ID " + (i + 1) + ": ");
            int driverId = readInt("Driver ID: ");
            rideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, slot,
                                               riderIds, driverId);
        }
        if (rideId == -1)
            System.out.println("Failed: wrong ID, a rider listed twice, or someone is busy then.");
        else
            System.out.println("Ride scheduled with ID " + rideId + ".");
    }

    // Option 11: cancels a ride by its ID.
    static void cancelRide() {
        int id = readInt("Ride ID: ");
        if (system.cancelRide(id))
            System.out.println("Ride " + id + " cancelled.");
        else
            System.out.println("Failed: no ride with ID " + id + ".");
    }

    // Option 12: removes a rider; their rides are updated by the system.
    static void removeRider() {
        int id = readInt("Rider ID: ");
        if (system.removeRider(id))
            System.out.println("Rider " + id + " removed.");
        else
            System.out.println("Failed: no rider with ID " + id + ".");
    }

    // Prints one rider per line, or a no-results message.
    static void printRiders(LinkedList<IRider> list) {
        if (list.empty()) {
            System.out.println("No results found.");
            return;
        }
        list.findFirst();
        while (!list.last()) {
            System.out.println(list.retrieve());
            list.findNext();
        }
        System.out.println(list.retrieve());
    }

    // Prints one driver per line, or a no-results message.
    static void printDrivers(LinkedList<IDriver> list) {
        if (list.empty()) {
            System.out.println("No results found.");
            return;
        }
        list.findFirst();
        while (!list.last()) {
            System.out.println(list.retrieve());
            list.findNext();
        }
        System.out.println(list.retrieve());
    }

    // Prints one ride per line, or a no-results message.
    static void printRides(LinkedList<IRide> list) {
        if (list.empty()) {
            System.out.println("No results found.");
            return;
        }
        list.findFirst();
        while (!list.last()) {
            System.out.println(list.retrieve());
            list.findNext();
        }
        System.out.println(list.retrieve());
    }

    // Reads a pickup and a drop-off date/time; null (after a message) if they are wrong.
    static ITimeSlot readTimeSlot() {
        IDateTime pickup = readDateTime("Pickup date/time (MM/DD/YYYY HH:MM): ");
        if (pickup == null)
            return null;
        IDateTime dropoff = readDateTime("Drop-off date/time (MM/DD/YYYY HH:MM): ");
        if (dropoff == null)
            return null;
        try {
            return new TimeSlot(pickup, dropoff);
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage() + ".");
            return null;
        }
    }

    // Reads a date/time written MM/DD/YYYY HH:MM; null (after a message) if it is wrong.
    static IDateTime readDateTime(String message) {
        String text = readText(message);
        try {
            return DateTime.parse(text);
        } catch (Exception e) {
            System.out.println("Failed: write the date/time like 10/28/2026 08:45");
            return null;
        }
    }

    // Prints the message and returns the line typed, without spaces around it.
    static String readText(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }

    // Prints the message until a whole number is typed, and returns it.
    static int readInt(String message) {
        int number = 0;
        boolean ok = false;
        while (!ok) {
            String text = readText(message);
            try {
                number = Integer.parseInt(text);
                ok = true;
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number.");
            }
        }
        return number;
    }

    // Reads a vehicle type; null (after a message) if it is unknown.
    static VehicleType readVehicleType() {
        String text = readText("Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ");
        text = text.toUpperCase();
        try {
            return VehicleType.valueOf(text);
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown vehicle type.");
            return null;
        }
    }
}
