package gui;

import exceptions.LaundryException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.LaundryOrder;
import model.OrderStatus;
import service.LaundryService;

/**
 * Main application window for WashUp displaying the Fresh Laundry Teal header,
 * search/filter strip, sortable order table, action bar, and status feedback bar.
 */
public final class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String[] TABLE_COLUMNS = {
        "Order ID", "Service Type", "Customer Name", "Details", "Total (PHP)", "Status"
    };

    private final transient LaundryService service;
    private final ReadOnlyTableModel tableModel = new ReadOnlyTableModel(TABLE_COLUMNS);
    private final JTable orderTable = new JTable(tableModel);

    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(
            new String[] {"All Orders", "RECEIVED", "READY", "CLAIMED"}
    );
    private final JButton searchButton = WashUpTheme.createSecondaryButton("Search");
    private final JButton showAllButton = WashUpTheme.createSecondaryButton("Show All");
    private final JLabel inlineSummaryLabel = new JLabel();

    private final JButton newOrderButton = WashUpTheme.createPrimaryButton("+ New Order");
    private final JButton editButton = WashUpTheme.createSecondaryButton("Edit");
    private final JButton deleteButton = WashUpTheme.createDangerButton("Delete");
    private final JButton markReadyButton = WashUpTheme.createSecondaryButton("Mark Ready");
    private final JButton claimButton = WashUpTheme.createSuccessButton("Pay & Claim");
    private final JButton summaryButton = WashUpTheme.createSecondaryButton("Summary");
    private final JButton historyButton = WashUpTheme.createSecondaryButton("Activity Log");

    private final JLabel statusBarLabel = new JLabel("Ready.");
    private final JButton backupButton = WashUpTheme.createSecondaryButton("Backup CSV");

    /**
     * Creates and initializes the WashUp MainWindow.
     *
     * @param service laundry business service
     */
    public MainWindow(LaundryService service) {
        super("WashUp - Laundry Order & Pickup Manager");
        this.service = service;

        setIconImage(WashUpTheme.createAppIcon(32));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        buildUi();
        wireEvents();
        refreshTable();

        setPreferredSize(new Dimension(1000, 610));
        setMinimumSize(new Dimension(880, 520));
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Reloads the order table using the active search text and status filter,
     * and updates the summary readout and bottom status bar.
     */
    public void refreshTable() {
        refreshTable(null);
    }

    /**
     * Reloads the order table and displays an optional brief feedback note in the status bar.
     *
     * @param actionNote optional note appended to the status summary (may be null)
     */
    public void refreshTable(String actionNote) {
        String query = searchField.getText();
        OrderStatus filterStatus = selectedFilterStatus();
        List<LaundryOrder> rows = service.search(query, filterStatus);

        tableModel.setRowCount(0);
        for (LaundryOrder order : rows) {
            tableModel.addRow(new Object[] {
                order.getOrderId(),
                order.serviceType(),
                order.getCustomerName(),
                order.specSummary(),
                String.format(Locale.US, "PHP %.2f", order.computeTotal()),
                order.getStatus().name()
            });
        }

        int totalCount = service.findAll().size();
        int readyCount = service.countByStatus(OrderStatus.READY);
        double pending = service.totalPendingBalance();

        inlineSummaryLabel.setText(String.format(
            Locale.US,
            "%d Orders  |  %d Ready  |  Pending: PHP %.2f",
            totalCount,
            readyCount,
            pending
        ));

        String baseSummary = String.format(
            Locale.US,
            "Showing %d of %d order(s). Double-click any row to edit.",
            rows.size(),
            totalCount
        );

        if (actionNote != null && !actionNote.isEmpty()) {
            statusBarLabel.setText(actionNote);
        } else if (rows.isEmpty() && ((query != null && !query.trim().isEmpty()) || filterStatus != null)) {
            statusBarLabel.setText(WashUpQuotes.emptySearchNote());
        } else {
            statusBarLabel.setText(baseSummary);
        }
    }

    /**
     * Displays a non-blocking warning dialog listing any damaged CSV lines skipped on startup.
     */
    public void showDamagedFileWarningsIfAny() {
        List<String> warnings = service.getLoadWarnings();
        if (warnings.isEmpty()) {
            return;
        }
        StringBuilder sb = new StringBuilder("Some lines in data/orders.csv were skipped:\n\n");
        int limit = Math.min(warnings.size(), 15);
        for (int i = 0; i < limit; i++) {
            sb.append(warnings.get(i)).append('\n');
        }
        if (warnings.size() > limit) {
            sb.append("...and ").append(warnings.size() - limit).append(" more line(s).");
        }
        JOptionPane.showMessageDialog(
            this,
            sb.toString(),
            "Damaged Records Skipped",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private void buildUi() {
        JPanel outer = new JPanel(new BorderLayout(0, 12));
        outer.setBackground(WashUpTheme.BG_CANVAS);

        JPanel banner = WashUpTheme.createHeaderBanner(
            "WashUp",
            WashUpQuotes.randomStartupQuote(),
            "Laundry Order & Pickup Manager"
        );
        outer.add(banner, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 14, 12, 14));

        // Filter & inline summary strip
        WashUpTheme.styleTextField(searchField);
        WashUpTheme.styleComboBox(statusFilterCombo);

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterLeft.setOpaque(false);
        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(WashUpTheme.FONT_BOLD);
        searchLbl.setForeground(WashUpTheme.TEXT_PRIMARY);
        JLabel statusLbl = new JLabel("Status:");
        statusLbl.setFont(WashUpTheme.FONT_BOLD);
        statusLbl.setForeground(WashUpTheme.TEXT_PRIMARY);

        filterLeft.add(searchLbl);
        filterLeft.add(searchField);
        filterLeft.add(statusLbl);
        filterLeft.add(statusFilterCombo);
        filterLeft.add(searchButton);
        filterLeft.add(showAllButton);

        inlineSummaryLabel.setFont(WashUpTheme.FONT_BOLD);
        inlineSummaryLabel.setForeground(WashUpTheme.TEAL_PRIMARY);

        JPanel filterCard = WashUpTheme.createCardPanel(new BorderLayout(10, 0));
        filterCard.add(filterLeft, BorderLayout.WEST);
        filterCard.add(inlineSummaryLabel, BorderLayout.EAST);

        // Center table
        WashUpTheme.styleTable(orderTable);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setDefaultRenderer(Object.class, new OrderTableCellRenderer());

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        sorter.setComparator(4, new PhpAmountComparator());
        orderTable.setRowSorter(sorter);

        orderTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(125);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(190);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(145);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(105);

        // Bottom actions & status footer
        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        leftActions.add(newOrderButton);
        leftActions.add(editButton);
        leftActions.add(deleteButton);
        leftActions.add(new JLabel("  "));
        leftActions.add(markReadyButton);
        leftActions.add(claimButton);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(summaryButton);
        rightActions.add(historyButton);

        actionRow.add(leftActions, BorderLayout.WEST);
        actionRow.add(rightActions, BorderLayout.EAST);

        JPanel statusCard = WashUpTheme.createCardPanel(new BorderLayout(10, 0));
        statusCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WashUpTheme.BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        statusBarLabel.setFont(WashUpTheme.FONT_SMALL);
        statusBarLabel.setForeground(WashUpTheme.TEXT_MUTED);
        statusCard.add(statusBarLabel, BorderLayout.CENTER);
        statusCard.add(backupButton, BorderLayout.EAST);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(actionRow, BorderLayout.NORTH);
        south.add(statusCard, BorderLayout.SOUTH);

        body.add(filterCard, BorderLayout.NORTH);
        body.add(WashUpTheme.wrapTableScroll(orderTable), BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        outer.add(body, BorderLayout.CENTER);
        setContentPane(outer);
    }

    private void wireEvents() {
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        statusFilterCombo.addActionListener(e -> refreshTable());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            statusFilterCombo.setSelectedIndex(0);
            refreshTable();
        });

        newOrderButton.addActionListener(e -> onNewOrder());
        editButton.addActionListener(e -> onEditOrder());
        deleteButton.addActionListener(e -> onDeleteOrder());
        markReadyButton.addActionListener(e -> onMarkReady());
        claimButton.addActionListener(e -> onClaimOrder());
        summaryButton.addActionListener(e -> new SummaryReportDialog(this, service).setVisible(true));
        historyButton.addActionListener(e -> new ActivityLogDialog(this, service).setVisible(true));
        backupButton.addActionListener(e -> onBackupCsv());

        orderTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && orderTable.getSelectedRow() >= 0) {
                    onEditOrder();
                }
            }
        });
    }

    private OrderStatus selectedFilterStatus() {
        Object selected = statusFilterCombo.getSelectedItem();
        if (selected == null || "All Orders".equals(selected.toString())) {
            return null;
        }
        return OrderStatus.valueOf(selected.toString());
    }

    private String selectedOrderId() {
        int viewRow = orderTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = orderTable.convertRowIndexToModel(viewRow);
        return String.valueOf(tableModel.getValueAt(modelRow, 0));
    }

    private LaundryOrder requireSelectedOrder() {
        String id = selectedOrderId();
        if (id == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an order from the table first.",
                "No Order Selected",
                JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }
        try {
            return service.findById(id);
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Lookup Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void onNewOrder() {
        OrderDialog dialog = new OrderDialog(this, service, null);
        dialog.setVisible(true);
        LaundryOrder saved = dialog.getSavedOrder();
        if (saved != null) {
            refreshTable(WashUpQuotes.addedNote(saved));
        }
    }

    private void onEditOrder() {
        LaundryOrder selected = requireSelectedOrder();
        if (selected == null) {
            return;
        }
        if (selected.getStatus() == OrderStatus.CLAIMED) {
            JOptionPane.showMessageDialog(
                this,
                "Order '" + selected.getOrderId() + "' has already been claimed and cannot be edited.",
                "Order Already Claimed",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        OrderDialog dialog = new OrderDialog(this, service, selected);
        dialog.setVisible(true);
        LaundryOrder saved = dialog.getSavedOrder();
        if (saved != null) {
            refreshTable(WashUpQuotes.editedNote(saved));
        }
    }

    private void onDeleteOrder() {
        LaundryOrder selected = requireSelectedOrder();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete order " + selected.getOrderId() + " (" + selected.getCustomerName() + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String deletedId = selected.getOrderId();
            service.deleteOrder(deletedId);
            refreshTable(WashUpQuotes.deletedNote(deletedId));
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onMarkReady() {
        LaundryOrder selected = requireSelectedOrder();
        if (selected == null) {
            return;
        }
        try {
            LaundryOrder updated = service.markReady(selected.getOrderId());
            refreshTable(WashUpQuotes.readyNote(updated));
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Mark Ready", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onClaimOrder() {
        LaundryOrder selected = requireSelectedOrder();
        if (selected == null) {
            return;
        }
        if (selected.getStatus() == OrderStatus.CLAIMED) {
            JOptionPane.showMessageDialog(
                this,
                "Order '" + selected.getOrderId() + "' has already been claimed.",
                "Already Claimed",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        if (selected.getStatus() != OrderStatus.READY) {
            JOptionPane.showMessageDialog(
                this,
                "Order '" + selected.getOrderId() + "' must be marked READY before Pay & Claim.",
                "Not Ready Yet",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        ClaimPaymentDialog dialog = new ClaimPaymentDialog(this, service, selected);
        dialog.setVisible(true);
        LaundryOrder claimed = dialog.getClaimedOrder();
        if (claimed != null) {
            refreshTable(WashUpQuotes.claimedNote(claimed));
        }
    }

    private void onBackupCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export WashUp Orders Backup");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("orders_backup_" + LocalDate.now() + ".csv"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase(Locale.US).endsWith(".csv")) {
            target = new File(target.getParentFile(), target.getName() + ".csv");
        }
        try {
            service.exportBackup(target.toPath());
            statusBarLabel.setText(WashUpQuotes.backupSavedNote(target.getName()));
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Backup Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class ReadOnlyTableModel extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        private ReadOnlyTableModel(String[] columnNames) {
            super(columnNames, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private static final class OrderTableCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(WashUpTheme.cellPaddingBorder());
            setHorizontalAlignment(column == 4 ? SwingConstants.RIGHT : (column == 5 ? SwingConstants.CENTER : SwingConstants.LEFT));
            setFont(column == 0 || column == 5 ? WashUpTheme.FONT_BOLD : WashUpTheme.FONT_BODY);

            if (!isSelected) {
                Color rowBg = (row % 2 == 1) ? WashUpTheme.TABLE_ZEBRA : WashUpTheme.BG_SURFACE;
                if (column == 5 && value != null) {
                    String statusText = value.toString();
                    switch (statusText) {
                        case "RECEIVED":
                            setBackground(WashUpTheme.STATUS_RECEIVED_BG);
                            setForeground(WashUpTheme.STATUS_RECEIVED_FG);
                            break;
                        case "READY":
                            setBackground(WashUpTheme.STATUS_READY_BG);
                            setForeground(WashUpTheme.STATUS_READY_FG);
                            break;
                        case "CLAIMED":
                            setBackground(WashUpTheme.STATUS_CLAIMED_BG);
                            setForeground(WashUpTheme.STATUS_CLAIMED_FG);
                            break;
                        default:
                            setBackground(rowBg);
                            setForeground(WashUpTheme.TEXT_PRIMARY);
                            break;
                    }
                } else {
                    setBackground(rowBg);
                    setForeground(column == 0 ? WashUpTheme.TEAL_DARK : WashUpTheme.TEXT_PRIMARY);
                }
            }
            return this;
        }
    }

    private static final class PhpAmountComparator implements Comparator<String> {
        @Override
        public int compare(String a, String b) {
            return Double.compare(parsePhp(a), parsePhp(b));
        }

        private static double parsePhp(String text) {
            if (text == null) {
                return 0.0;
            }
            String cleaned = text.replace("PHP", "").trim();
            try {
                return Double.parseDouble(cleaned);
            } catch (NumberFormatException ex) {
                return 0.0;
            }
        }
    }
}
