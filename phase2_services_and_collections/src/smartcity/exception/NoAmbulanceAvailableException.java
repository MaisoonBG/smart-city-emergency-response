package smartcity.exception;

/**
 * Raised when an ambulance has to be assigned but every ambulance is busy.
 */
public class NoAmbulanceAvailableException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    public NoAmbulanceAvailableException() {
        super("No ambulance is currently available. Try again when an ambulance becomes free.");
    }
}
