package model;

import exceptions.InvalidOrderDataException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Centralized input validation helpers for WashUp domain objects and CSV records.
 */
public final class Validator {

    private static final Pattern ORDER_ID_PATTERN = Pattern.compile("^[A-Z]{3}-[0-9]{3}$");

    private Validator() {
        // Utility class; prevent instantiation.
    }

    /**
     * Validates an Order ID matching 3 uppercase letters, a hyphen, and 3 digits (e.g., WDF-001).
     *
     * @param raw raw Order ID string
     * @return normalized trimmed Order ID
     * @throws InvalidOrderDataException if null, blank, or invalid format
     */
    public static String requireOrderId(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Order ID is required.");
        }
        String trimmed = raw.trim();
        if (!ORDER_ID_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidOrderDataException(
                "Order ID must look like WDF-001 (3 uppercase letters, a dash, and 3 digits)."
            );
        }
        return trimmed;
    }

    /**
     * Validates a customer name (non-blank, 2 to 60 characters, and comma-free for CSV safety).
     *
     * @param raw raw customer name
     * @return trimmed customer name
     * @throws InvalidOrderDataException if blank, out of length bounds, or contains a comma
     */
    public static String requireName(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Customer name is required.");
        }
        String trimmed = raw.trim();
        if (trimmed.contains(",")) {
            throw new InvalidOrderDataException("Customer name cannot contain commas (,).");
        }
        if (trimmed.length() < 2 || trimmed.length() > 60) {
            throw new InvalidOrderDataException("Customer name must be between 2 and 60 characters.");
        }
        return trimmed;
    }

    /**
     * Validates a Wash-Dry-Fold weight in kilograms.
     *
     * @param kg weight in kg
     * @return validated weight
     * @throws InvalidOrderDataException if NaN, infinite, below 0.5, or above 100.0
     */
    public static double requireWeight(double kg) throws InvalidOrderDataException {
        if (Double.isNaN(kg) || Double.isInfinite(kg) || kg < 0.5 || kg > 100.0) {
            throw new InvalidOrderDataException("Weight must be between 0.5 kg and 100.0 kg.");
        }
        return Math.round(kg * 100.0) / 100.0;
    }

    /**
     * Parses and validates a Wash-Dry-Fold weight string.
     *
     * @param raw string input
     * @return validated weight in kg
     * @throws InvalidOrderDataException if not a valid number or out of range
     */
    public static double parseWeight(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Weight (kg) is required.");
        }
        try {
            double val = Double.parseDouble(raw.trim());
            return requireWeight(val);
        } catch (NumberFormatException ex) {
            throw new InvalidOrderDataException("Weight (kg) must be a valid number.");
        }
    }

    /**
     * Validates a Dry Clean garment count.
     *
     * @param count number of garments
     * @return validated count
     * @throws InvalidOrderDataException if less than 1 or greater than 100
     */
    public static int requireGarments(int count) throws InvalidOrderDataException {
        if (count < 1 || count > 100) {
            throw new InvalidOrderDataException("Garment count must be a whole number from 1 to 100.");
        }
        return count;
    }

    /**
     * Parses and validates a Dry Clean garment count string.
     *
     * @param raw string input
     * @return validated garment count
     * @throws InvalidOrderDataException if not a whole number or out of range
     */
    public static int parseGarments(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Garment count is required.");
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return requireGarments(val);
        } catch (NumberFormatException ex) {
            throw new InvalidOrderDataException("Garment count must be a whole number.");
        }
    }

    /**
     * Validates a Comforter size tier (SINGLE, QUEEN, or KING).
     *
     * @param raw raw tier string
     * @return normalized uppercase size tier
     * @throws InvalidOrderDataException if null, blank, or not SINGLE/QUEEN/KING
     */
    public static String requireSizeTier(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Comforter size tier is required.");
        }
        String norm = raw.trim().toUpperCase(Locale.US);
        if (!"SINGLE".equals(norm) && !"QUEEN".equals(norm) && !"KING".equals(norm)) {
            throw new InvalidOrderDataException("Comforter size must be SINGLE, QUEEN, or KING.");
        }
        return norm;
    }

    /**
     * Validates a discount percentage (0.0 to 50.0).
     *
     * @param pct discount percentage
     * @return validated percentage rounded to 2 decimals
     * @throws InvalidOrderDataException if NaN, infinite, or outside 0.0 to 50.0
     */
    public static double requireDiscountPercent(double pct) throws InvalidOrderDataException {
        if (Double.isNaN(pct) || Double.isInfinite(pct) || pct < 0.0 || pct > 50.0) {
            throw new InvalidOrderDataException("Discount percentage must be between 0% and 50%.");
        }
        return Math.round(pct * 100.0) / 100.0;
    }

    /**
     * Parses an ISO-8601 date string (yyyy-MM-dd).
     *
     * @param raw raw date string
     * @return parsed LocalDate
     * @throws InvalidOrderDataException if null or malformed date
     */
    public static LocalDate requireDate(String raw) throws InvalidOrderDataException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidOrderDataException("Created date is required.");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new InvalidOrderDataException("Invalid date format (expected yyyy-MM-dd): " + raw);
        }
    }

    /**
     * Sanitizes a free-text note so it cannot break CSV column parsing.
     *
     * @param note raw note text
     * @return trimmed note with commas replaced by semicolons
     */
    public static String sanitizeNote(String note) {
        if (note == null) {
            return "";
        }
        return note.trim().replace(',', ';');
    }
}
