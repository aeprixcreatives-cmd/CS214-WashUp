package exceptions;

/**
 * Thrown when order fields or persisted CSV data fail validation rules.
 */
public class InvalidOrderDataException extends LaundryException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an InvalidOrderDataException describing the validation failure.
     *
     * @param message explanation of the invalid field or record
     */
    public InvalidOrderDataException(String message) {
        super(message);
    }
}
