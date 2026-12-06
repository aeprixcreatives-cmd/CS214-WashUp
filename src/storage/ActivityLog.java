package storage;

import exceptions.LaundryException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.LaundryOrder;
import model.Validator;

/**
 * Append-only CSV logger recording CREATE, EDIT, READY, CLAIM, and DELETE order actions.
 */
public class ActivityLog {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Path logFile;

    /**
     * Creates an ActivityLog writing to and reading from the specified CSV file.
     *
     * @param logFile path to activity_log.csv
     * @throws LaundryException if logFile is null
     */
    public ActivityLog(Path logFile) throws LaundryException {
        if (logFile == null) {
            throw new LaundryException("Activity log path cannot be null.");
        }
        this.logFile = logFile;
    }

    /**
     * Appends one timestamped event row to the activity log file.
     *
     * @param action action verb (CREATE, EDIT, READY, CLAIM, DELETE)
     * @param order  associated LaundryOrder
     * @param note   short human-readable note
     * @throws LaundryException if appending fails
     */
    public void record(String action, LaundryOrder order, String note) throws LaundryException {
        if (order == null) {
            throw new LaundryException("Cannot log activity for a null order.");
        }
        String timestamp = LocalDateTime.now().format(TS_FORMAT);
        String cleanAction = Validator.sanitizeNote(action).toUpperCase(Locale.US);
        String cleanNote = Validator.sanitizeNote(note);
        String line = String.format(
            Locale.US,
            "%s,%s,%s,%s,%s,%.2f,%s",
            timestamp,
            cleanAction,
            order.getOrderId(),
            order.serviceType(),
            order.getCustomerName(),
            order.computeTotal(),
            cleanNote
        );

        try {
            Path parent = logFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    logFile,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new LaundryException("Failed to write activity log: " + ex.getMessage(), ex);
        }
    }

    /**
     * Reads all valid 7-column entries from the activity log in chronological order.
     *
     * @return list of 7-element string arrays representing log rows
     * @throws LaundryException if reading fails
     */
    public List<String[]> readAll() throws LaundryException {
        List<String[]> entries = new ArrayList<>();
        if (!Files.exists(logFile)) {
            return entries;
        }
        try (BufferedReader reader = Files.newBufferedReader(logFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split(",", 7);
                if (parts.length == 7) {
                    entries.add(parts);
                }
            }
        } catch (IOException ex) {
            throw new LaundryException("Failed to read activity log: " + ex.getMessage(), ex);
        }
        return entries;
    }
}
