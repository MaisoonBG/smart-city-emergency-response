package smartcity.exception;

/**
 * Raised when a hospital with the requested ID does not exist.
 */
public class HospitalNotFoundException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    /**
     * @param id the hospital ID that could not be found
     */
    public HospitalNotFoundException(String id) {
        super("No hospital was found with ID: " + id);
    }
}
