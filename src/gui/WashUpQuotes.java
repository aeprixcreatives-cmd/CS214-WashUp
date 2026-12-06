package gui;

import java.util.Locale;
import java.util.Random;
import model.LaundryOrder;

/**
 * Provides light, non-intrusive startup quotes and single-line status feedback notes for WashUp.
 */
public final class WashUpQuotes {

    private static final String[] STARTUP_QUOTES = {
        "Pa-laba na! That chair pile is not going to wash itself.",
        "WashUp! Turning your 'bukas na lang' basket into fresh folds.",
        "New shift started. Goal for today: zero missing socks.",
        "Another day, another laundry bag. Pa-laba na!",
        "Clean clothes, clear mind. Ready to log orders.",
        "Less basket stress, more fresh folds. Pa-laba na!"
    };

    private static final Random RANDOM = new Random();

    private WashUpQuotes() {
        // Utility class; prevent instantiation.
    }

    /**
     * Picks one startup quote at random for the MainWindow header.
     *
     * @return lighthearted laundry quote
     */
    public static String randomStartupQuote() {
        return STARTUP_QUOTES[RANDOM.nextInt(STARTUP_QUOTES.length)];
    }

    /**
     * Returns status-bar feedback after adding a new order.
     *
     * @param order newly created order
     * @return concise status note
     */
    public static String addedNote(LaundryOrder order) {
        return String.format(
            Locale.US,
            "Added %s (PHP %.2f) - fresh load on deck.",
            order.getOrderId(),
            order.computeTotal()
        );
    }

    /**
     * Returns status-bar feedback after editing an existing order.
     *
     * @param order updated order
     * @return concise status note
     */
    public static String editedNote(LaundryOrder order) {
        return String.format(
            Locale.US,
            "Updated %s (PHP %.2f) - saved neatly.",
            order.getOrderId(),
            order.computeTotal()
        );
    }

    /**
     * Returns status-bar feedback after marking an order READY.
     *
     * @param order ready order
     * @return concise status note
     */
    public static String readyNote(LaundryOrder order) {
        return order.getOrderId() + " marked READY - folded and waiting on the pickup rack.";
    }

    /**
     * Returns status-bar feedback after paying and claiming an order.
     *
     * @param order claimed order
     * @return concise status note
     */
    public static String claimedNote(LaundryOrder order) {
        return String.format(
            Locale.US,
            "%s claimed (PHP %.2f) - clean clothes, clean slate.",
            order.getOrderId(),
            order.getAmountPaid()
        );
    }

    /**
     * Returns status-bar feedback after deleting an order.
     *
     * @param orderId removed Order ID
     * @return concise status note
     */
    public static String deletedNote(String orderId) {
        return "Removed " + orderId + " from the active list.";
    }

    /**
     * Returns status-bar feedback when a search produces zero matches.
     *
     * @return concise empty-search note
     */
    public static String emptySearchNote() {
        return "0 results found - maybe they actually washed it at home?";
    }

    /**
     * Returns status-bar feedback after exporting a CSV backup.
     *
     * @param fileName exported file name
     * @return concise backup confirmation
     */
    public static String backupSavedNote(String fileName) {
        return "Backup saved (" + fileName + "). Your logbook is safe.";
    }
}
