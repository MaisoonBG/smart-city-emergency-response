package smartcity.model;

/**
 * The lifecycle states an emergency can be in.
 * The constants follow the «enumeration» EmergencyStatus of the UML class diagram:
 * Reported, OnScene, Responding, Resolved, Closed and Verified.
 * Each constant carries a human readable label that is used by the user interface.
 */
public enum EmergencyStatus {
    REPORTED("Reported"),
    ON_SCENE("On scene"),
    RESPONDING("Responding"),
    RESOLVED("Resolved"),
    CLOSED("Closed"),
    VERIFIED("Verified");

    /** Text shown to people instead of the constant name. */
    private final String label;

    EmergencyStatus(String label) {
        this.label = label;
    }

    /**
     * @return the human readable label of this status, for example "On scene"
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return the human readable label, so that combo boxes and messages show friendly text
     */
    @Override
    public String toString() {
        return label;
    }
}
