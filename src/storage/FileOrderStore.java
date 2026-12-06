package storage;

import exceptions.DuplicateOrderIdException;
import exceptions.InvalidOrderDataException;
import exceptions.LaundryException;
import exceptions.OrderNotFoundException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import model.LaundryOrder;
import model.OrderFactory;

/**
 * File-backed OrderStore persisting laundry orders to a CSV file with damaged-line recovery
 * and atomic file replacement on save.
 */
public class FileOrderStore extends MemoryOrderStore implements OrderStore {

    private final Path ordersFile;

    /**
     * Creates a FileOrderStore bound to the specified CSV path and loads existing records.
     *
     * @param ordersFile path to orders CSV file
     * @throws LaundryException if an unrecoverable file read error occurs
     */
    public FileOrderStore(Path ordersFile) throws LaundryException {
        if (ordersFile == null) {
            throw new LaundryException("Orders file path cannot be null.");
        }
        this.ordersFile = ordersFile;
        loadInternal();
    }

    /**
     * Loads orders from the CSV file using BufferedReader and try-with-resources.
     * Missing files start cleanly with an empty list; damaged lines are skipped and recorded.
     *
     * @return list of damaged-line warning messages (empty if all lines loaded cleanly)
     * @throws LaundryException if an I/O error prevents reading the file
     */
    public List<String> load() throws LaundryException {
        return loadInternal();
    }

    private List<String> loadInternal() throws LaundryException {
        orders.clear();
        loadWarnings.clear();

        if (!Files.exists(ordersFile)) {
            return new ArrayList<>();
        }

        try (BufferedReader reader = Files.newBufferedReader(ordersFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (lineNumber == 1 && trimmed.toLowerCase().startsWith("servicetype,orderid")) {
                    continue;
                }
                try {
                    LaundryOrder parsed = OrderFactory.fromCsv(trimmed);
                    if (hasOrderId(orders, parsed.getOrderId())) {
                        loadWarnings.add("Line " + lineNumber + ": Duplicate Order ID '"
                                + parsed.getOrderId() + "' was skipped.");
                    } else {
                        orders.add(parsed);
                    }
                } catch (InvalidOrderDataException ex) {
                    loadWarnings.add("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            throw new LaundryException("Could not read orders file: " + ex.getMessage(), ex);
        }

        return new ArrayList<>(loadWarnings);
    }

    private static boolean hasOrderId(List<LaundryOrder> list, String orderId) {
        if (orderId == null) {
            return false;
        }
        String target = orderId.trim();
        for (LaundryOrder order : list) {
            if (order.getOrderId().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(LaundryOrder order) throws DuplicateOrderIdException, LaundryException {
        super.add(order);
        save();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void update(LaundryOrder order) throws OrderNotFoundException, LaundryException {
        super.update(order);
        save();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LaundryOrder delete(String orderId) throws OrderNotFoundException, LaundryException {
        LaundryOrder removed = super.delete(orderId);
        save();
        return removed;
    }

    /**
     * Saves all orders safely via a temporary file and atomic move using BufferedWriter
     * inside try-with-resources.
     *
     * @throws LaundryException if writing or replacing the file fails
     */
    @Override
    public void save() throws LaundryException {
        Path absTarget = ordersFile.toAbsolutePath();
        Path parent = absTarget.getParent();
        Path tempFile = (parent != null)
                ? parent.resolve(absTarget.getFileName().toString() + ".tmp")
                : Path.of(absTarget.getFileName().toString() + ".tmp");

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                for (LaundryOrder order : orders) {
                    writer.write(order.toCsv());
                    writer.newLine();
                }
            }
            try {
                Files.move(tempFile, absTarget, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tempFile, absTarget, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new LaundryException("Failed to save orders file: " + ex.getMessage(), ex);
        } finally {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
                // Best-effort temp cleanup.
            }
        }
    }

    /**
     * Returns the backing CSV file path.
     *
     * @return path to orders CSV
     */
    public Path getOrdersFile() {
        return ordersFile;
    }
}
