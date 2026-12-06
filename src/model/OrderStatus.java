package model;

/**
 * Lifecycle states for a laundry order in WashUp.
 */
public enum OrderStatus {
    /** Order has been dropped off at the counter and is awaiting or undergoing wash. */
    RECEIVED,
    /** Laundry is finished, folded, and waiting on the pickup rack. */
    READY,
    /** Customer has paid and claimed the order. */
    CLAIMED
}
