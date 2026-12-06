package exceptions;

/**
 * Thrown when an order status transition violates the RECEIVED -> READY -> CLAIMED lifecycle.
 */
public class InvalidStatusTransitionException extends LaundryException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an InvalidStatusTransitionException with an explanation of the disallowed step.
     *
     * @param message explanation of the invalid lifecycle transition
     */
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
