package exceptions;

/**
 * Thrown when attempting to edit or re-claim an order that has already been claimed.
 */
public class OrderAlreadyClaimedException extends LaundryException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an OrderAlreadyClaimedException for the claimed order.
     *
     * @param orderId identifier of the already-claimed order
     */
    public OrderAlreadyClaimedException(String orderId) {
        super("Order '" + orderId + "' has already been claimed and cannot be modified.");
    }
}
