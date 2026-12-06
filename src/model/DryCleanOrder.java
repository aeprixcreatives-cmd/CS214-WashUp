package model;

import exceptions.InvalidOrderDataException;
import exceptions.OrderAlreadyClaimedException;
import java.time.LocalDate;

/**
 * Piece-based Dry Clean laundry order (PHP 120.00 per garment plus PHP 30.00 handling fee).
 */
public class DryCleanOrder extends LaundryOrder {

    /** Price per garment in PHP. */
    public static final double RATE_PER_GARMENT = 120.0;
    /** Flat delicate garment handling fee in PHP. */
    public static final double HANDLING_FEE = 30.0;

    private int garmentCount;

    /**
     * Creates a Dry Clean order dated today.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param garmentCount number of garments
     * @throws InvalidOrderDataException if any field fails validation
     */
    public DryCleanOrder(String orderId, String customerName, int garmentCount)
            throws InvalidOrderDataException {
        this(orderId, customerName, garmentCount, LocalDate.now());
    }

    /**
     * Overloaded constructor creating a Dry Clean order with an explicit creation date.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param garmentCount number of garments
     * @param createdDate  creation date
     * @throws InvalidOrderDataException if any field fails validation
     */
    public DryCleanOrder(String orderId, String customerName, int garmentCount, LocalDate createdDate)
            throws InvalidOrderDataException {
        super(orderId, customerName, createdDate);
        this.garmentCount = Validator.requireGarments(garmentCount);
    }

    /**
     * Returns the number of garments.
     *
     * @return garment count
     */
    public int getGarmentCount() {
        return garmentCount;
    }

    /**
     * Sets the garment count after validation.
     *
     * @param garmentCount new garment count
     * @throws InvalidOrderDataException    if count is out of range
     * @throws OrderAlreadyClaimedException if order is already claimed
     */
    public void setGarmentCount(int garmentCount)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        if (getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(getOrderId());
        }
        this.garmentCount = Validator.requireGarments(garmentCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String typeCode() {
        return "DCN";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String serviceType() {
        return "Dry Clean";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double computeBaseCost() {
        return (garmentCount * RATE_PER_GARMENT) + HANDLING_FEE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String specSummary() {
        return garmentCount + (garmentCount == 1 ? " garment" : " garments");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSpec(String rawSpec)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        setGarmentCount(Validator.parseGarments(rawSpec));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toCsvSpec() {
        return Integer.toString(garmentCount);
    }
}
