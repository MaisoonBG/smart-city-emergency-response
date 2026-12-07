package smartcity.exception;

/**
 * Raised when a request is well formed but not allowed in the current situation,
 * for example verifying an emergency that was already verified, or confirming a
 * patient transfer before a hospital has been selected.
 */
public class InvalidOperationException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message explanation of why the operation is not allowed
     */
    public InvalidOperationException(String message) {
        super(message);
    }
}
