package model;

import exceptions.InvalidOrderDataException;
import exceptions.InvalidStatusTransitionException;
import exceptions.OrderAlreadyClaimedException;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Abstract base class representing a customer laundry order in WashUp.
 * Encapsulates common fields, payment handling, lifecycle state, and CSV export.
 */
public abstract class LaundryOrder implements Payable, Comparable<LaundryOrder> {

    private final String orderId;
    private String customerName;
    private OrderStatus status;
    private boolean paid;
    private double discountPercent;
    private double amountPaid;
    private final LocalDate createdDate;

    /**
     * Creates a new laundry order dated today with initial status RECEIVED.
     *
     * @param orderId      unique order identifier (e.g., WDF-001)
     * @param customerName validated customer name
     * @throws InvalidOrderDataException if orderId or customerName is invalid
     */
    protected LaundryOrder(String orderId, String customerName) throws InvalidOrderDataException {
        this(orderId, customerName, LocalDate.now());
    }

    /**
     * Overloaded constructor creating a laundry order with an explicit creation date.
     *
     * @param orderId      unique order identifier
     * @param customerName validated customer name
     * @param createdDate  creation date (defaults to today if null)
     * @throws InvalidOrderDataException if orderId or customerName is invalid
     */
    protected LaundryOrder(String orderId, String customerName, LocalDate createdDate)
            throws InvalidOrderDataException {
        this.orderId = Validator.requireOrderId(orderId);
        this.customerName = Validator.requireName(customerName);
        this.createdDate = (createdDate != null) ? createdDate : LocalDate.now();
        this.status = OrderStatus.RECEIVED;
        this.paid = false;
        this.discountPercent = 0.0;
        this.amountPaid = 0.0;
    }

    /**
     * Returns the immutable Order ID.
     *
     * @return unique order ID
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Returns the customer name.
     *
     * @return customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Updates the customer name after validation.
     *
     * @param customerName new customer name
     * @throws InvalidOrderDataException    if name is invalid or contains commas
     * @throws OrderAlreadyClaimedException if order is already claimed
     */
    public void setCustomerName(String customerName)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        if (this.status == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(this.orderId);
        }
        this.customerName = Validator.requireName(customerName);
    }

    /**
     * Returns the current lifecycle status.
     *
     * @return order status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the date the order was created.
     *
     * @return creation date
     */
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPaid() {
        return paid;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getAmountPaid() {
        return amountPaid;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getDiscountPercent() {
        return discountPercent;
    }

    /**
     * Returns the short 3-letter CSV type code (WDF, DCN, or CMF).
     *
     * @return service type code
     */
    public abstract String typeCode();

    /**
     * Returns the human-readable service category name.
     *
     * @return service type display name
     */
    public abstract String serviceType();

    /**
     * Computes the un-discounted base cost for this specific laundry service in PHP.
     *
     * @return base cost in PHP
     */
    public abstract double computeBaseCost();

    /**
     * Returns a concise display string describing the subclass-specific detail (e.g., "5.5 kg").
     *
     * @return formatted specification summary
     */
    public abstract String specSummary();

    /**
     * Updates the subclass-specific attribute from raw string input.
     *
     * @param rawSpec raw specification value
     * @throws InvalidOrderDataException    if specification input is invalid
     * @throws OrderAlreadyClaimedException if order is already claimed
     */
    public abstract void setSpec(String rawSpec)
            throws InvalidOrderDataException, OrderAlreadyClaimedException;

    /**
     * Returns the raw specification value formatted for CSV persistence.
     *
     * @return CSV-safe spec token
     */
    public abstract String toCsvSpec();

    /**
     * Computes the final order total in PHP (amount paid if settled, otherwise base cost).
     *
     * @return total amount rounded to 2 decimal places
     */
    @Override
    public double computeTotal() {
        double raw = paid ? amountPaid : computeBaseCost();
        return Math.round(raw * 100.0) / 100.0;
    }

    /**
     * Transitions the order from RECEIVED to READY for pickup.
     *
     * @throws InvalidStatusTransitionException if order is not in RECEIVED state
     */
    public void markReady() throws InvalidStatusTransitionException {
        if (this.status != OrderStatus.RECEIVED) {
            throw new InvalidStatusTransitionException(
                "Only RECEIVED orders can be marked READY (current status: " + this.status + ")."
            );
        }
        this.status = OrderStatus.READY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markPaid() throws InvalidOrderDataException, OrderAlreadyClaimedException {
        markPaid(0.0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markPaid(double discountPercent)
            throws InvalidOrderDataException, OrderAlreadyClaimedException {
        if (this.status == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(this.orderId);
        }
        double validDiscount = Validator.requireDiscountPercent(discountPercent);
        double base = computeBaseCost();
        double net = Math.round(base * (1.0 - (validDiscount / 100.0)) * 100.0) / 100.0;
        this.discountPercent = validDiscount;
        this.amountPaid = net;
        this.paid = true;
    }

    /**
     * Transitions a READY, paid order to CLAIMED.
     *
     * @throws InvalidStatusTransitionException if not READY or not yet paid
     */
    public void markClaimed() throws InvalidStatusTransitionException {
        if (this.status != OrderStatus.READY) {
            throw new InvalidStatusTransitionException(
                "Order '" + this.orderId + "' must be marked READY before it can be claimed."
            );
        }
        if (!this.paid) {
            throw new InvalidStatusTransitionException(
                "Order '" + this.orderId + "' must be paid before claiming."
            );
        }
        this.status = OrderStatus.CLAIMED;
    }

    /**
     * Restores persisted lifecycle and payment attributes when loading from CSV.
     *
     * @param status          loaded lifecycle status
     * @param paid            loaded payment flag
     * @param discountPercent loaded discount percentage
     * @param amountPaid      loaded paid amount
     * @throws InvalidOrderDataException if persisted state invariants are violated
     */
    public void restorePersistedState(OrderStatus status, boolean paid, double discountPercent, double amountPaid)
            throws InvalidOrderDataException {
        if (status == null) {
            throw new InvalidOrderDataException("Status cannot be null.");
        }
        double validDiscount = Validator.requireDiscountPercent(discountPercent);
        if (Double.isNaN(amountPaid) || Double.isInfinite(amountPaid) || amountPaid < 0.0) {
            throw new InvalidOrderDataException("Amount paid cannot be negative.");
        }
        if (status == OrderStatus.CLAIMED && !paid) {
            throw new InvalidOrderDataException("Claimed order must have paid=true.");
        }
        if (!paid && amountPaid > 0.0) {
            throw new InvalidOrderDataException("Unpaid order cannot have non-zero amountPaid.");
        }
        this.status = status;
        this.paid = paid;
        this.discountPercent = validDiscount;
        this.amountPaid = Math.round(amountPaid * 100.0) / 100.0;
    }

    /**
     * Serializes this order into a 9-column CSV line.
     *
     * @return CSV representation of this order
     */
    public String toCsv() {
        return String.format(
            Locale.US,
            "%s,%s,%s,%s,%s,%s,%.1f,%.2f,%s",
            typeCode(),
            orderId,
            customerName,
            toCsvSpec(),
            status.name(),
            paid,
            discountPercent,
            amountPaid,
            createdDate.toString()
        );
    }

    /**
     * Returns a formatted summary string suitable for reports and top-order lists.
     *
     * @return human-readable order summary
     */
    public String describe() {
        return String.format(
            Locale.US,
            "%s | %s (%s) | %s | PHP %.2f [%s]",
            orderId,
            serviceType(),
            specSummary(),
            customerName,
            computeTotal(),
            status.name()
        );
    }

    /**
     * Compares orders in descending order of total amount, breaking ties by Order ID ascending.
     *
     * @param other another LaundryOrder to compare against
     * @return negative if this order ranks higher, positive if lower
     */
    @Override
    public int compareTo(LaundryOrder other) {
        int byTotalDesc = Double.compare(other.computeTotal(), this.computeTotal());
        if (byTotalDesc != 0) {
            return byTotalDesc;
        }
        return this.orderId.compareTo(other.orderId);
    }
}
