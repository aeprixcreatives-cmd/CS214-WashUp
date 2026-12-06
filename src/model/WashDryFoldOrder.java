package model;

import exceptions.InvalidOrderDataException;
import exceptions.OrderAlreadyClaimedException;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Weight-based Wash-Dry-Fold laundry order (PHP 35.00/kg, minimum PHP 105.00 load charge).
 */
public class WashDryFoldOrder extends LaundryOrder {

    /** Price per kilogram in PHP. */
    public static final double RATE_PER_KG = 35.0;
    /** Minimum flat load charge in PHP (equivalent to 3.0 kg). */
    public static final double MIN_LOAD_CHARGE = 105.0;

    private double weightKg;

    /**
     * Creates a Wash-Dry-Fold order dated today.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param weightKg     laundry weight in kilograms
     * @throws InvalidOrderDataException if any field fails validation
     */
    public WashDryFoldOrder(String orderId, String customerName, double weightKg)
            throws InvalidOrderDataException {
        this(orderId, customerName, weightKg, LocalDate.now());
    }

    /**
     * Overloaded constructor creating a Wash-Dry-Fold order with an explicit creation date.
     *
     * @param orderId      unique order identifier
     * @param customerName customer name
     * @param weightKg     laundry weight in kilograms
     * @param createdDate  creation date
     * @throws InvalidOrderDataException if any field fails validation
     */
    public WashDryFoldOrder(String orderId, String customerName, double weightKg, LocalDate createdDate)
            throws InvalidOrderDataException {
        super(orderId, customerName, createdDate);
        this.weightKg = Validator.requireWeight(weightKg);
    }

    /**
     * Returns the laundry weight in kilograms.
     *
     * @return weight in kg
     */
    public double getWeightKg() {
        return weightKg;
    }

    /**
     * Sets the laundry weight in kilograms after validation.
     *
     * @param weightKg new weight in kg
     * @throws InvalidOrderDataException    if weight is out of range
     * @throws OrderAlreadyClaimedException if order is already claimed
     */
    public void setWeightKg(double weightKg)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        if (getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(getOrderId());
        }
        this.weightKg = Validator.requireWeight(weightKg);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String typeCode() {
        return "WDF";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String serviceType() {
        return "Wash-Dry-Fold";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double computeBaseCost() {
        double computed = Math.round(weightKg * RATE_PER_KG * 100.0) / 100.0;
        return Math.max(MIN_LOAD_CHARGE, computed);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String specSummary() {
        return String.format(Locale.US, "%.1f kg", weightKg);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSpec(String rawSpec)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        setWeightKg(Validator.parseWeight(rawSpec));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toCsvSpec() {
        return String.format(Locale.US, "%.1f", weightKg);
    }
}
