package exceptions;

/**
 * Thrown when attempting to add a laundry order with an Order ID that already exists.
 */
public class DuplicateOrderIdException extends LaundryException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a DuplicateOrderIdException for the conflicting Order ID.
     *
     * @param orderId duplicate order identifier
     */
    public DuplicateOrderIdException(String orderId) {
        super("Order ID '" + orderId + "' already exists.");
    }
}
