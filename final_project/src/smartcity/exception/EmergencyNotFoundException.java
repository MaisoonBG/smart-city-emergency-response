package smartcity.exception;

/**
 * Raised when an emergency with the requested incident ID does not exist.
 */
public class EmergencyNotFoundException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    /**
     * @param id the incident ID that could not be found
     */
    public EmergencyNotFoundException(String id) {
        super("No emergency was found with ID: " + id);
    }
}
