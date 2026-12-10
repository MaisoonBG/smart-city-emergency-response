package smartcity.exception;

/**
 * Raised when a value supplied by the user is missing or not acceptable,
 * for example an empty location or a negative number of beds.
 */
public class InvalidInputException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message explanation of what is wrong with the input
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
