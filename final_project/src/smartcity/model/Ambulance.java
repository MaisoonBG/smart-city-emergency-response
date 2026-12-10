package smartcity.model;

/**
 * An ambulance that can be assigned to an emergency and that transports patients.
 * The only state it keeps is whether it is currently free to be dispatched.
 */
public class Ambulance {
    /** True while the ambulance is free to be assigned to an emergency. */
    private boolean isAvailable;

    /** Creates an ambulance that is available. */
    public Ambulance() {
        this(true);
    }

    /**
     * Creates an ambulance with the given availability. Used when rebuilding an ambulance
     * from stored data.
     *
     * @param isAvailable true if the ambulance can be dispatched
     */
    public Ambulance(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    /**
     * @return true if the ambulance can be assigned to an emergency
     */
    public boolean isAvailable() {
        return isAvailable;
    }

    /**
     * @param available true when the ambulance becomes free, false when it is dispatched
     */
    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    /**
     * @return a short summary of the ambulance
     */
    @Override
    public String toString() {
        return "Ambulance{available=" + isAvailable + "}";
    }
}
