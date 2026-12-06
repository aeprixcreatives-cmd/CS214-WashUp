package storage;

import exceptions.DuplicateOrderIdException;
import exceptions.LaundryException;
import exceptions.OrderNotFoundException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import model.LaundryOrder;
import model.OrderStatus;

/**
 * In-memory implementation of OrderStore backed by an ArrayList.
 */
public class MemoryOrderStore implements OrderStore {

    /** Active list of orders held in memory. */
    protected final List<LaundryOrder> orders = new ArrayList<>();
    /** Warnings collected when loading persisted records. */
    protected final List<String> loadWarnings = new ArrayList<>();

    /**
     * Creates an empty MemoryOrderStore.
     */
    public MemoryOrderStore() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(LaundryOrder order) throws DuplicateOrderIdException, LaundryException {
        if (order == null) {
            throw new LaundryException("Cannot add a null order.");
        }
        if (containsId(order.getOrderId())) {
            throw new DuplicateOrderIdException(order.getOrderId());
        }
        orders.add(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LaundryOrder findById(String orderId) throws OrderNotFoundException {
        if (orderId != null) {
            String target = orderId.trim();
            for (LaundryOrder order : orders) {
                if (order.getOrderId().equalsIgnoreCase(target)) {
                    return order;
                }
            }
        }
        throw new OrderNotFoundException(orderId == null ? "" : orderId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<LaundryOrder> findAll() {
        return new ArrayList<>(orders);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<LaundryOrder> search(String query, OrderStatus status) {
        String q = (query == null) ? "" : query.trim().toLowerCase(Locale.US);
        List<LaundryOrder> matches = new ArrayList<>();
        for (LaundryOrder order : orders) {
            if (status != null && order.getStatus() != status) {
                continue;
            }
            if (q.isEmpty()
                    || order.getOrderId().toLowerCase(Locale.US).contains(q)
                    || order.getCustomerName().toLowerCase(Locale.US).contains(q)
                    || order.serviceType().toLowerCase(Locale.US).contains(q)
                    || order.typeCode().toLowerCase(Locale.US).contains(q)) {
                matches.add(order);
            }
        }
        return matches;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void update(LaundryOrder order) throws OrderNotFoundException, LaundryException {
        if (order == null) {
            throw new LaundryException("Cannot update a null order.");
        }
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equalsIgnoreCase(order.getOrderId())) {
                orders.set(i, order);
                return;
            }
        }
        throw new OrderNotFoundException(order.getOrderId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LaundryOrder delete(String orderId) throws OrderNotFoundException, LaundryException {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equalsIgnoreCase(orderId)) {
                return orders.remove(i);
            }
        }
        throw new OrderNotFoundException(orderId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save() throws LaundryException {
        // No-op for pure in-memory store.
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> getLoadWarnings() {
        return Collections.unmodifiableList(loadWarnings);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void exportBackup(Path destination) throws LaundryException {
        if (destination == null) {
            throw new LaundryException("Backup destination cannot be null.");
        }
        try {
            Path parent = destination.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
                for (LaundryOrder order : orders) {
                    writer.write(order.toCsv());
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            throw new LaundryException("Failed to export backup CSV: " + ex.getMessage(), ex);
        }
    }

    /**
     * Checks whether an order with the given ID already exists in memory.
     *
     * @param orderId order ID to check
     * @return true if present
     */
    protected final boolean containsId(String orderId) {
        if (orderId == null) {
            return false;
        }
        for (LaundryOrder order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return true;
            }
        }
        return false;
    }
}
