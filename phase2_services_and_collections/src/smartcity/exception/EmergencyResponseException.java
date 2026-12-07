package smartcity.exception;

/**
 * Base class of every checked exception raised by the Smart City Emergency Response System.
 * Catching this type handles all the specific problems below in one place.
 */
public class EmergencyResponseException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param message explanation of the problem, written so it can be shown to the user
     */
    public EmergencyResponseException(String message) {
        super(message);
    }

    /**
     * @param message explanation of the problem, written so it can be shown to the user
     * @param cause   the lower level exception that triggered this one
     */
    public EmergencyResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
