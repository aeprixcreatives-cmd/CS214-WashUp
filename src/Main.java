import exceptions.LaundryException;
import gui.MainWindow;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.LaundryService;
import storage.ActivityLog;
import storage.FileOrderStore;
import storage.OrderStore;

/**
 * Application entry point for WashUp - Laundry Order and Pickup Manager.
 */
public final class Main {

    private Main() {
        // Entry-point class; prevent instantiation.
    }

    /**
     * Launches the WashUp desktop application on the Swing Event Dispatch Thread.
     *
     * @param args unused CLI arguments
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel cleanly.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                OrderStore store = new FileOrderStore(Path.of("data", "orders.csv"));
                ActivityLog activityLog = new ActivityLog(Path.of("data", "activity_log.csv"));
                LaundryService service = new LaundryService(store, activityLog);

                MainWindow window = new MainWindow(service);
                window.setVisible(true);
                window.showDamagedFileWarningsIfAny();
            } catch (LaundryException ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "Unable to start WashUp:\n" + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
