package smartcity.exception;

/**
 * Raised when stored data cannot be read, written or understood. It wraps the lower level
 * problem (for example an IOException) so the rest of the program only deals with one type.
 */
public class DataStorageException extends EmergencyResponseException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message explanation of the storage problem
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * @param message explanation of the storage problem
     * @param cause   the lower level exception that caused it
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
