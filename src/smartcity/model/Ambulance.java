package smartcity.model;

/**
 * An ambulance that can be assigned to emergencies (0..* ambulances per emergency link).
 */
public class Ambulance {
    private boolean isAvailable;

    public Ambulance() {
        this.isAvailable = true;
    }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    @Override
    public String toString() {
        return "Ambulance{available=" + isAvailable + "}";
    }
}
