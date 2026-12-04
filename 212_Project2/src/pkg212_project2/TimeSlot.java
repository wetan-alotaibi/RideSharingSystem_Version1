package pkg212_project2;

public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    // Builds the slot; throws IllegalArgumentException unless start is before end.
    public TimeSlot(IDateTime start, IDateTime end) {
        // rule: the drop-off must be after the pickup
        if (start == null || end == null || start.compareTo(end) >= 0)
            throw new IllegalArgumentException("the drop-off must be after the pickup");
        this.start = start;
        this.end = end;
    }

    // Returns the start (pickup date/time).
    public IDateTime getStart() {
        return start;
    }

    // Returns the end (drop-off date/time).
    public IDateTime getEnd() {
        return end;
    }

    // Negative if this slot is entirely before other, positive if entirely after, 0 if they overlap.
    public int compareTo(ITimeSlot other) {
        // rule: ending exactly when the other starts is not an overlap
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        // rule: starting exactly when the other ends is not an overlap
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }

    // Returns the slot written [start, end).
    public String toString() {
        return "[" + start.format() + ", " + end.format() + ")";
    }
}

    

