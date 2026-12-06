package model;

import exceptions.InvalidOrderDataException;
import exceptions.OrderAlreadyClaimedException;

/**
 * Represents a billable entity capable of computing a total and accepting payment.
 */
public interface Payable {

    /**
     * Computes the total payable or already-paid amount in PHP.
     *
     * @return computed amount rounded to 2 decimal places
     */
    double computeTotal();

    /**
     * Checks whether this payable item has been settled.
     *
     * @return true if paid, false otherwise
     */
    boolean isPaid();

    /**
     * Returns the recorded payment amount in PHP.
     *
     * @return amount paid, or 0.0 if unpaid
     */
    double getAmountPaid();

    /**
     * Returns the discount percentage applied during payment.
     *
     * @return discount percentage from 0.0 to 50.0
     */
    double getDiscountPercent();

    /**
     * Marks this item as paid in full with 0% discount.
     *
     * @throws InvalidOrderDataException    if computed cost is invalid
     * @throws OrderAlreadyClaimedException if already settled and claimed
     */
    void markPaid() throws InvalidOrderDataException, OrderAlreadyClaimedException;

    /**
     * Marks this item as paid after applying a discount percentage.
     *
     * @param discountPercent discount percentage between 0.0 and 50.0
     * @throws InvalidOrderDataException    if the discount percentage is out of range
     * @throws OrderAlreadyClaimedException if already settled and claimed
     */
    void markPaid(double discountPercent) throws InvalidOrderDataException, OrderAlreadyClaimedException;
}
