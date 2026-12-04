package pkg212_project2;

public class BooleanWrapper {
    private boolean value;

    // Builds the box with its first value.
    public BooleanWrapper(boolean value) {
        this.value = value;
    }

    // Returns the value in the box.
    public boolean get() {
        return value;
    }

    // Changes the value in the box.
    public void set(boolean value) {
        this.value = value;
    }
}

    

