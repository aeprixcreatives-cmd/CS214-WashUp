package model;

import exceptions.InvalidOrderDataException;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Factory for creating concrete LaundryOrder subclass instances from user inputs or CSV rows.
 */
public final class OrderFactory {

    private OrderFactory() {
        // Factory utility; prevent instantiation.
    }

    /**
     * Creates a new LaundryOrder dated today for the specified service type or code.
     *
     * @param serviceTypeOrCode "WDF" / "Wash-Dry-Fold", "DCN" / "Dry Clean", or "CMF" / "Comforter"
     * @param orderId           order identifier
     * @param customerName      customer name
     * @param rawSpec           type-specific input string
     * @return concrete LaundryOrder subclass
     * @throws InvalidOrderDataException if service type or any field is invalid
     */
    public static LaundryOrder create(
            String serviceTypeOrCode,
            String orderId,
            String customerName,
            String rawSpec) throws InvalidOrderDataException {
        return createWithDate(serviceTypeOrCode, orderId, customerName, rawSpec, LocalDate.now());
    }

    /**
     * Creates a concrete LaundryOrder subclass with an explicit creation date.
     *
     * @param serviceTypeOrCode service type name or 3-letter code
     * @param orderId           order identifier
     * @param customerName      customer name
     * @param rawSpec           type-specific value
     * @param createdDate       creation date
     * @return concrete LaundryOrder subclass
     * @throws InvalidOrderDataException if service type or any field is invalid
     */
    public static LaundryOrder createWithDate(
            String serviceTypeOrCode,
            String orderId,
            String customerName,
            String rawSpec,
            LocalDate createdDate) throws InvalidOrderDataException {
        if (serviceTypeOrCode == null || serviceTypeOrCode.trim().isEmpty()) {
            throw new InvalidOrderDataException("Service type is required.");
        }
        String norm = serviceTypeOrCode.trim().toUpperCase(Locale.US);
        switch (norm) {
            case "WDF":
            case "WASH-DRY-FOLD":
                return new WashDryFoldOrder(orderId, customerName, Validator.parseWeight(rawSpec), createdDate);
            case "DCN":
            case "DRY CLEAN":
                return new DryCleanOrder(orderId, customerName, Validator.parseGarments(rawSpec), createdDate);
            case "CMF":
            case "COMFORTER":
                return new ComforterOrder(orderId, customerName, rawSpec, createdDate);
            default:
                throw new InvalidOrderDataException("Unknown service type: " + serviceTypeOrCode.trim());
        }
    }

    /**
     * Parses a 9-column CSV row from orders.csv into a concrete LaundryOrder.
     *
     * @param csvLine raw CSV line
     * @return reconstructed LaundryOrder with restored status and payment state
     * @throws InvalidOrderDataException if column count, format, or domain values are invalid
     */
    public static LaundryOrder fromCsv(String csvLine) throws InvalidOrderDataException {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            throw new InvalidOrderDataException("Blank line cannot be parsed.");
        }
        String[] cols = csvLine.split(",", -1);
        if (cols.length != 9) {
            throw new InvalidOrderDataException("Expected 9 fields but found " + cols.length + ".");
        }
        String typeCode = cols[0].trim();
        String orderId = cols[1].trim();
        String customerName = cols[2].trim();
        String specValue = cols[3].trim();
        String statusRaw = cols[4].trim().toUpperCase(Locale.US);
        String paidRaw = cols[5].trim().toLowerCase(Locale.US);
        String discountRaw = cols[6].trim();
        String amountPaidRaw = cols[7].trim();
        String dateRaw = cols[8].trim();

        OrderStatus status;
        try {
            status = OrderStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException ex) {
            throw new InvalidOrderDataException("Invalid order status: " + cols[4].trim());
        }

        boolean paid;
        if ("true".equals(paidRaw)) {
            paid = true;
        } else if ("false".equals(paidRaw)) {
            paid = false;
        } else {
            throw new InvalidOrderDataException("Paid flag must be true or false: " + cols[5].trim());
        }

        double discountPct;
        double amountPaid;
        try {
            discountPct = Double.parseDouble(discountRaw);
            amountPaid = Double.parseDouble(amountPaidRaw);
        } catch (NumberFormatException ex) {
            throw new InvalidOrderDataException("Invalid numeric discount or amountPaid value.");
        }

        LocalDate createdDate = Validator.requireDate(dateRaw);
        LaundryOrder order = createWithDate(typeCode, orderId, customerName, specValue, createdDate);
        order.restorePersistedState(status, paid, discountPct, amountPaid);
        return order;
    }
}
