package service;

import exceptions.LaundryException;
import exceptions.OrderAlreadyClaimedException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.LaundryOrder;
import model.OrderFactory;
import model.OrderStatus;
import storage.ActivityLog;
import storage.OrderStore;

/**
 * Business service coordinating order workflows, activity logging, and polymorphic reporting.
 * Depends only on the OrderStore interface so storage implementations remain swappable.
 */
public class LaundryService {

    private final OrderStore store;
    private final ActivityLog activityLog;

    /**
     * Creates a LaundryService using the given OrderStore and ActivityLog.
     *
     * @param store       order persistence interface
     * @param activityLog activity history logger
     * @throws LaundryException if store or activityLog is null
     */
    public LaundryService(OrderStore store, ActivityLog activityLog) throws LaundryException {
        if (store == null || activityLog == null) {
            throw new LaundryException("Store and activity log are required.");
        }
        this.store = store;
        this.activityLog = activityLog;
    }

    /**
     * Creates, stores, and logs a new laundry order.
     *
     * @param serviceTypeOrCode service type name or code (WDF, DCN, CMF)
     * @param orderId           unique Order ID
     * @param customerName      customer name
     * @param rawSpec           type-specific detail
     * @return created LaundryOrder
     * @throws LaundryException if validation, duplicate ID check, or persistence fails
     */
    public LaundryOrder createOrder(
            String serviceTypeOrCode,
            String orderId,
            String customerName,
            String rawSpec) throws LaundryException {
        LaundryOrder order = OrderFactory.create(serviceTypeOrCode, orderId, customerName, rawSpec);
        store.add(order);
        activityLog.record("CREATE", order, order.specSummary() + " drop-off");
        return order;
    }

    /**
     * Updates the customer name and type-specific detail of a non-claimed order.
     * Rolls back the customer name if the new specification fails validation.
     *
     * @param orderId      identifier of the order to edit
     * @param customerName updated customer name
     * @param rawSpec      updated type-specific detail
     * @return updated LaundryOrder
     * @throws LaundryException if not found, already claimed, or invalid data
     */
    public LaundryOrder updateOrder(String orderId, String customerName, String rawSpec)
            throws LaundryException {
        LaundryOrder order = store.findById(orderId);
        if (order.getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(order.getOrderId());
        }
        String previousName = order.getCustomerName();
        order.setCustomerName(customerName);
        try {
            order.setSpec(rawSpec);
        } catch (LaundryException ex) {
            order.setCustomerName(previousName);
            throw ex;
        }
        store.update(order);
        activityLog.record("EDIT", order, "Updated details (" + order.specSummary() + ")");
        return order;
    }

    /**
     * Marks a RECEIVED order as READY for pickup.
     *
     * @param orderId identifier of the order
     * @return updated LaundryOrder
     * @throws LaundryException if not found or invalid status transition
     */
    public LaundryOrder markReady(String orderId) throws LaundryException {
        LaundryOrder order = store.findById(orderId);
        order.markReady();
        store.update(order);
        activityLog.record("READY", order, "Marked ready for pickup");
        return order;
    }

    /**
     * Pays and claims a READY order with 0% discount (overloaded convenience method).
     *
     * @param orderId identifier of the order
     * @return claimed LaundryOrder
     * @throws LaundryException if not found, already claimed, or not READY
     */
    public LaundryOrder claimOrder(String orderId) throws LaundryException {
        return claimOrder(orderId, 0.0);
    }

    /**
     * Pays and claims a READY order with an optional discount percentage.
     *
     * @param orderId         identifier of the order
     * @param discountPercent discount percentage (0.0 to 50.0)
     * @return claimed LaundryOrder
     * @throws LaundryException if not found, already claimed, not READY, or invalid discount
     */
    public LaundryOrder claimOrder(String orderId, double discountPercent) throws LaundryException {
        LaundryOrder order = store.findById(orderId);
        if (order.getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyClaimedException(order.getOrderId());
        }
        if (order.getStatus() != OrderStatus.READY) {
            // Let markClaimed produce the consistent InvalidStatusTransitionException message
            // without marking the order paid first.
            order.markClaimed();
        }
        if (discountPercent == 0.0) {
            order.markPaid();
        } else {
            order.markPaid(discountPercent);
        }
        order.markClaimed();
        store.update(order);
        String note = (discountPercent > 0.0)
                ? String.format(Locale.US, "Claimed with %.1f%% discount", discountPercent)
                : "Claimed in full";
        activityLog.record("CLAIM", order, note);
        return order;
    }

    /**
     * Deletes an order by ID and appends a DELETE entry to the activity log.
     *
     * @param orderId identifier of the order to delete
     * @throws LaundryException if not found or persistence fails
     */
    public void deleteOrder(String orderId) throws LaundryException {
        LaundryOrder removed = store.delete(orderId);
        activityLog.record("DELETE", removed, "Removed from active list");
    }

    /**
     * Returns all stored orders.
     *
     * @return list of all orders
     */
    public List<LaundryOrder> findAll() {
        return store.findAll();
    }

    /**
     * Finds a single order by its Order ID.
     *
     * @param orderId order ID
     * @return matching LaundryOrder
     * @throws LaundryException if not found
     */
    public LaundryOrder findById(String orderId) throws LaundryException {
        return store.findById(orderId);
    }

    /**
     * Searches orders by query text and optional lifecycle status.
     *
     * @param query  search text
     * @param status optional status filter (null for all)
     * @return matching orders
     */
    public List<LaundryOrder> search(String query, OrderStatus status) {
        return store.search(query, status);
    }

    /**
     * Returns any damaged-line warnings detected when loading from disk.
     *
     * @return list of warning strings
     */
    public List<String> getLoadWarnings() {
        return store.getLoadWarnings();
    }

    /**
     * Reads all activity log entries.
     *
     * @return list of 7-column log arrays
     * @throws LaundryException if reading fails
     */
    public List<String[]> getActivityHistory() throws LaundryException {
        return activityLog.readAll();
    }

    /**
     * Exports a CSV backup copy to the specified file path.
     *
     * @param destination target CSV path
     * @throws LaundryException if export fails
     */
    public void exportBackup(Path destination) throws LaundryException {
        store.exportBackup(destination);
    }

    /**
     * Polymorphically sums the total value of all orders in the store.
     *
     * @return total expected/collected revenue in PHP
     */
    public double totalExpectedRevenue() {
        double sum = 0.0;
        for (LaundryOrder order : store.findAll()) {
            sum += order.computeTotal();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    /**
     * Polymorphically sums revenue already collected from paid orders.
     *
     * @return collected revenue in PHP
     */
    public double totalCollectedRevenue() {
        double sum = 0.0;
        for (LaundryOrder order : store.findAll()) {
            if (order.isPaid()) {
                sum += order.computeTotal();
            }
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    /**
     * Polymorphically sums pending balances across all unpaid orders.
     *
     * @return unpaid balance in PHP
     */
    public double totalPendingBalance() {
        double sum = 0.0;
        for (LaundryOrder order : store.findAll()) {
            if (!order.isPaid()) {
                sum += order.computeTotal();
            }
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    /**
     * Counts how many orders currently have the given lifecycle status.
     *
     * @param status target status
     * @return count of matching orders
     */
    public int countByStatus(OrderStatus status) {
        int count = 0;
        for (LaundryOrder order : store.findAll()) {
            if (order.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    /**
     * Computes a polymorphic per-category summary map:
     * key = serviceType(), value = [orderCount, totalRevenue].
     *
     * @return ordered map of category breakdown metrics
     */
    public Map<String, double[]> buildCategorySummary() {
        Map<String, double[]> summary = new LinkedHashMap<>();
        summary.put("Wash-Dry-Fold", new double[] {0.0, 0.0});
        summary.put("Dry Clean", new double[] {0.0, 0.0});
        summary.put("Comforter", new double[] {0.0, 0.0});

        for (LaundryOrder order : store.findAll()) {
            double[] bucket = summary.computeIfAbsent(order.serviceType(), k -> new double[] {0.0, 0.0});
            bucket[0] += 1.0;
            bucket[1] = Math.round((bucket[1] + order.computeTotal()) * 100.0) / 100.0;
        }
        return summary;
    }

    /**
     * Returns the top N highest-value orders sorted via LaundryOrder.compareTo().
     *
     * @param limit maximum number of orders to return
     * @return sorted list of top orders
     */
    public List<LaundryOrder> topOrders(int limit) {
        List<LaundryOrder> sorted = store.findAll();
        Collections.sort(sorted);
        if (limit <= 0 || limit >= sorted.size()) {
            return sorted;
        }
        return sorted.subList(0, limit);
    }
}
