package exceptions;

/**
 * Thrown when an expected laundry order cannot be found by its Order ID.
 */
public class OrderNotFoundException extends LaundryException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an OrderNotFoundException for the missing Order ID.
     *
     * @param orderId order identifier that was not found
     */
    public OrderNotFoundException(String orderId) {
        super("Order '" + orderId + "' was not found.");
    }
}
