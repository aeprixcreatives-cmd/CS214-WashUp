package exceptions;

/**
 * Base checked exception for domain, validation, and storage errors in WashUp.
 */
public class LaundryException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a new LaundryException with a user-friendly detail message.
     *
     * @param message explanation of the error
     */
    public LaundryException(String message) {
        super(message);
    }

    /**
     * Creates a new LaundryException with a detail message and underlying cause.
     *
     * @param message explanation of the error
     * @param cause   original exception cause
     */
    public LaundryException(String message, Throwable cause) {
        super(message, cause);
    }
}
