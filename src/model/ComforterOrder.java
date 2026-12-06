package model;

import exceptions.InvalidOrderDataException;
import exceptions.OrderAlreadyClaimedException;
import java.time.LocalDate;

/**
 * Tiered Comforter cleaning order priced by bed size (SINGLE, QUEEN, or KING).
 */
public class ComforterOrder extends LaundryOrder {

    /** Fixed PHP rate for a SINGLE comforter. */
    public static final double RATE_SINGLE = 180.0;
    /** Fixed PHP rate for a QUEEN comforter. */
    public static final double RATE_QUEEN = 240.0;
    /** Fixed PHP rate for a KING comforter. */
    public static final double RATE_KING = 300.0;

    private String sizeTier;

    /**
     * Creates a Comforter order dated today.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param sizeTier     comforter size tier (SINGLE, QUEEN, or KING)
     * @throws InvalidOrderDataException if any field fails validation
     */
    public ComforterOrder(String orderId, String customerName, String sizeTier)
            throws InvalidOrderDataException {
        this(orderId, customerName, sizeTier, LocalDate.now());
    }

    /**
     * Overloaded constructor creating a Comforter order with an explicit creation date.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param sizeTier     comforter size tier (SINGLE, QUEEN, or KING)
     * @param createdDate  creation date
     * @throws InvalidOrderDataException if any field fails validation
     */
    public ComforterOrder(String orderId, String customerName, String sizeTier, LocalDate createdDate)
            throws InvalidOrderDataException {
        super(orderId, customerName, createdDate);
        this.sizeTier = Validator.requireSizeTier(sizeTier);
    }

    /**
     * Returns the normalized comforter size tier.
     *
     * @return SINGLE, QUEEN, or KING
     */
    public String getSizeTier() {
        return sizeTier;
    }

    /**
     * Updates the comforter size tier after validation.
     *
     * @param sizeTier SINGLE, QUEEN, or KING
     * @throws InvalidOrderDataException    if size tier is invalid
     * @throws OrderAlreadyClaimedException if order is already claimed
     */
    public void setSizeTier(String sizeTier)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        if (getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(getOrderId());
        }
        this.sizeTier = Validator.requireSizeTier(sizeTier);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String typeCode() {
        return "CMF";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String serviceType() {
        return "Comforter";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double computeBaseCost() {
        switch (sizeTier) {
            case "SINGLE":
                return RATE_SINGLE;
            case "QUEEN":
                return RATE_QUEEN;
            case "KING":
                return RATE_KING;
            default:
                return RATE_SINGLE;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String specSummary() {
        String pretty = sizeTier.charAt(0) + sizeTier.substring(1).toLowerCase();
        return pretty + " size";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSpec(String rawSpec)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        setSizeTier(rawSpec);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toCsvSpec() {
        return sizeTier;
    }
}
