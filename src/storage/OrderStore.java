package storage;

import exceptions.DuplicateOrderIdException;
import exceptions.LaundryException;
import exceptions.OrderNotFoundException;
import java.nio.file.Path;
import java.util.List;
import model.LaundryOrder;
import model.OrderStatus;

/**
 * Storage contract for managing and persisting LaundryOrder records.
 */
public interface OrderStore {

    /**
     * Adds a new laundry order to the store.
     *
     * @param order order to add
     * @throws DuplicateOrderIdException if an order with the same ID already exists
     * @throws LaundryException          if persistence fails
     */
    void add(LaundryOrder order) throws DuplicateOrderIdException, LaundryException;

    /**
     * Finds an order by its unique Order ID.
     *
     * @param orderId order identifier
     * @return matching LaundryOrder
     * @throws OrderNotFoundException if no order has that ID
     */
    LaundryOrder findById(String orderId) throws OrderNotFoundException;

    /**
     * Returns a snapshot list of all stored orders.
     *
     * @return list of all orders
     */
    List<LaundryOrder> findAll();

    /**
     * Searches orders case-insensitively by ID, customer name, or service type,
     * optionally filtered by status.
     *
     * @param query  search text (blank matches all)
     * @param status optional status filter (null matches all statuses)
     * @return matching orders
     */
    List<LaundryOrder> search(String query, OrderStatus status);

    /**
     * Persists updates to an existing order.
     *
     * @param order modified order
     * @throws OrderNotFoundException if the order does not exist in this store
     * @throws LaundryException       if persistence fails
     */
    void update(LaundryOrder order) throws OrderNotFoundException, LaundryException;

    /**
     * Removes an order by ID.
     *
     * @param orderId order identifier
     * @return removed LaundryOrder
     * @throws OrderNotFoundException if no order matches the ID
     * @throws LaundryException       if persistence fails
     */
    LaundryOrder delete(String orderId) throws OrderNotFoundException, LaundryException;

    /**
     * Saves the current collection of orders to backing storage.
     *
     * @throws LaundryException if writing fails
     */
    void save() throws LaundryException;

    /**
     * Returns any damaged-line warnings encountered during the most recent load.
     *
     * @return list of warning strings
     */
    List<String> getLoadWarnings();

    /**
     * Exports a CSV backup copy of all stored orders to the given destination path.
     *
     * @param destination target CSV file path
     * @throws LaundryException if exporting fails
     */
    void exportBackup(Path destination) throws LaundryException;
}
