# Ride-Sharing System

A ride-sharing management system written in **Java**. It manages riders, drivers, and both private and shared rides, and it checks every booking rule itself. All lookups run on custom **binary search tree (BST)** indexes instead of Java's built-in collections.

> Course project: _[course name / code]_ · _[university]_ · _[semester / year]_

---

## Overview

The system keeps **nine BST indexes** so that searching, listing, and conflict checking stay fast:

| Entity  | Index                  | Structure                      |
|---------|------------------------|--------------------------------|
| Riders  | by ID                  | BST (unique key)               |
| Riders  | by name                | BST of BSTs (grouped by name)  |
| Riders  | by home city           | BST of BSTs (grouped by city)  |
| Drivers | by ID                  | BST (unique key)               |
| Drivers | by vehicle plate       | BST (unique key)               |
| Drivers | by vehicle type        | BST of BSTs                    |
| Rides   | by ID                  | BST (unique key)               |
| Rides   | by pickup location     | BST of BSTs                    |
| Rides   | by pickup time         | BST of BSTs                    |

For the "BST of BSTs" indexes, each outer key holds an inner BST sorted by ID. When an inner BST becomes empty, its key is removed from the outer BST automatically.

The class `RideSharingSystem` never prints anything. Every method **returns** its result, and the caller (for example, `Main`) decides how to display it.

---

## Features

- **Rider and driver management:** add, search, list, and remove.
- **Ride scheduling:** private rides (one rider) and shared rides (two or more riders).
- **Conflict detection:** each rider's and driver's schedule is a BST keyed by time slot, so one search tells whether they are busy.
- **Cascading removal:**
  - Removing a rider takes them out of their shared rides, and a shared ride with nobody left is deleted. Their private rides are deleted too.
  - Removing a driver deletes all of that driver's rides.
- **Searching:**
  - Riders by ID, name, or home city
  - Drivers by ID or vehicle type
  - Rides by pickup location or rider name
  - Rides in a pickup-time range
  - Participants of a shared ride
  - Available drivers for a time slot and vehicle type
- **CSV import:** load riders, drivers, and rides from files. Invalid lines are skipped.
- **Index statistics:** size and height of every index, and the number of key comparisons for a rider search.

---

## Booking rules

A booking either passes every rule, or it fails and **nothing in the system changes**.

**Riders and drivers**
- A rider ID must be unique.
- A driver ID must be unique.
- A driver's vehicle plate must be unique.

**Private rides**
- The rider and the driver must both exist.
- The rider must be free for the time slot.
- The driver must be free for the time slot.

**Shared rides**
- There must be at least 2 riders.
- The driver must exist and be free for the time slot.
- Every rider must exist and be free for the time slot.
- The same rider cannot be listed twice.

Ride IDs start at 1, increase by 1 for each new ride, and are never reused.

---

## CSV formats

Each method returns the number of records added, or `-1` if the file is not found.

**Riders** (`loadRidersFromCSV`)
```
riderId,name,email,phoneNumber,homeCity
```

**Drivers** (`loadDriversFromCSV`)
```
driverId,name,phoneNumber,vehiclePlate,vehicleType
```

**Rides** (`loadRidesFromCSV`)
```
rideType,pickupLocation,pickupDateTime,dropoffDateTime,dropoffLocation,driverId,riderIds
```
- `rideType` is `PRIVATE` or `SHARED`.
- For a shared ride, `riderIds` are separated by semicolons, for example `27;15`.
- Each ride line goes through the same checks as a manual booking.

---

## Usage

```java
IRideSharingSystem system = new RideSharingSystem();

// Load data
system.loadRidersFromCSV("riders.csv");
system.loadDriversFromCSV("drivers.csv");
system.loadRidesFromCSV("rides.csv");

// Schedule a private ride (returns the new ride ID, or -1 if a rule fails)
ITimeSlot slot = new TimeSlot(DateTime.parse("<start>"), DateTime.parse("<end>"));
int rideId = system.schedulePrivateRide("Pickup", "Dropoff", slot, riderId, driverId);

// Search
LinkedList<IRider> riders = system.searchRidersByHomeCity("Riyadh");
LinkedList<IDriver> free  = system.findAvailableDrivers(slot, VehicleType.SUV);

// Cancel and remove
system.cancelRide(rideId);
system.removeRider(riderId);
```

---

## Main API

| Area      | Methods |
|-----------|---------|
| Loading   | `loadRidersFromCSV`, `loadDriversFromCSV`, `loadRidesFromCSV` |
| Riders    | `addRider`, `searchRiderById`, `searchRidersByName`, `searchRidersByHomeCity`, `getAllRiders`, `removeRider` |
| Drivers   | `addDriver`, `searchDriverById`, `searchDriversByVehicleType`, `getAllDrivers`, `removeDriver`, `findAvailableDrivers` |
| Rides     | `schedulePrivateRide`, `scheduleSharedRide`, `cancelRide`, `searchRidesByPickupLocation`, `searchRidesByRiderName`, `searchRidesByPickupTimeRange`, `getAllRidesAlphabetically`, `getSharedRideParticipants` |
| Statistics | `nbKeyCompRiderById`, `indexSize`, `indexHeight` |

---

## Concepts demonstrated

- Binary search trees and nested BSTs
- Generics (`IBST<K, V>`) and generic helper methods
- Interface-based design
- Custom linked list traversal
- Range search on a BST
- Input validation and rule enforcement
- Keeping several indexes consistent when data is added or removed

---

## Getting started

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd <your-repo-folder>
   ```
2. Compile the project:
   ```bash
   javac *.java
   ```
3. Run it:
   ```bash
   java Main
   ```

---

## Author

**_[Your name]_** · [GitHub](https://github.com/your-username) · [LinkedIn](https://linkedin.com/in/your-profile)

