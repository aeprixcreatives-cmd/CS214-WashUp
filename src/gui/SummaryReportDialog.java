package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.LaundryOrder;
import service.LaundryService;

/**
 * Modal report dialog showing polymorphic revenue totals per service type,
 * collected vs. pending balances, and the top 5 highest-value orders sorted via Comparable.
 */
public final class SummaryReportDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Creates and populates the SummaryReportDialog.
     *
     * @param owner   parent frame
     * @param service laundry service
     */
    public SummaryReportDialog(Frame owner, LaundryService service) {
        super(owner, "WashUp - Summary & Revenue Report", true);
        setIconImage(WashUpTheme.createAppIcon(32));

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WashUpTheme.BG_CANVAS);
        outer.add(
            WashUpTheme.createHeaderBanner(
                "Summary & Revenue Report",
                "Computed polymorphically across Wash-Dry-Fold, Dry Clean, and Comforter orders",
                null
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // Category breakdown table
        JPanel topSection = new JPanel(new BorderLayout(0, 8));
        topSection.setOpaque(false);
        JLabel categoryHdr = new JLabel("Service Category Breakdown");
        categoryHdr.setFont(WashUpTheme.FONT_SECTION);
        categoryHdr.setForeground(WashUpTheme.TEXT_PRIMARY);
        topSection.add(categoryHdr, BorderLayout.NORTH);

        String[] cols = {"Service Type", "Orders", "Expected Total (PHP)", "Average / Order (PHP)"};
        ReadOnlyTableModel model = new ReadOnlyTableModel(cols);
        Map<String, double[]> summary = service.buildCategorySummary();
        for (Map.Entry<String, double[]> entry : summary.entrySet()) {
            int count = (int) entry.getValue()[0];
            double total = entry.getValue()[1];
            double avg = count > 0 ? (total / count) : 0.0;
            model.addRow(new Object[] {
                entry.getKey(),
                count,
                String.format(Locale.US, "PHP %.2f", total),
                String.format(Locale.US, "PHP %.2f", avg)
            });
        }

        JTable categoryTable = new JTable(model);
        WashUpTheme.styleTable(categoryTable);
        categoryTable.setRowHeight(30);
        categoryTable.setDefaultRenderer(Object.class, new SummaryCellRenderer());
        JScrollPane tableScroll = WashUpTheme.wrapTableScroll(categoryTable);
        tableScroll.setPreferredSize(new Dimension(640, 128));
        topSection.add(tableScroll, BorderLayout.CENTER);

        JPanel totalsBar = new JPanel(new BorderLayout());
        totalsBar.setBackground(WashUpTheme.TEAL_SOFT);
        totalsBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WashUpTheme.BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JLabel totalsSummaryLabel = new JLabel(String.format(
            Locale.US,
            "Collected (Claimed): PHP %.2f    |    Pending Balance: PHP %.2f    |    Grand Total: PHP %.2f",
            service.totalCollectedRevenue(),
            service.totalPendingBalance(),
            service.totalExpectedRevenue()
        ));
        totalsSummaryLabel.setFont(WashUpTheme.FONT_BOLD);
        totalsSummaryLabel.setForeground(WashUpTheme.TEAL_DARK);
        totalsBar.add(totalsSummaryLabel, BorderLayout.CENTER);
        topSection.add(totalsBar, BorderLayout.SOUTH);

        // Top 5 orders via Comparable
        JPanel centerSection = new JPanel(new BorderLayout(0, 6));
        centerSection.setOpaque(false);
        JLabel topHdr = new JLabel("Top 5 Orders by Value (Sorted via Comparable)");
        topHdr.setFont(WashUpTheme.FONT_SECTION);
        topHdr.setForeground(WashUpTheme.TEXT_PRIMARY);
        centerSection.add(topHdr, BorderLayout.NORTH);

        JTextArea topOrdersArea = new JTextArea(6, 62);
        topOrdersArea.setEditable(false);
        topOrdersArea.setFont(WashUpTheme.FONT_MONO);
        topOrdersArea.setBackground(WashUpTheme.BG_SURFACE);
        topOrdersArea.setForeground(WashUpTheme.TEXT_PRIMARY);
        topOrdersArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        List<LaundryOrder> top = service.topOrders(5);
        if (top.isEmpty()) {
            topOrdersArea.setText("No orders recorded yet.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < top.size(); i++) {
                sb.append(i + 1).append(". ").append(top.get(i).describe()).append('\n');
            }
            topOrdersArea.setText(sb.toString());
        }
        topOrdersArea.setCaretPosition(0);
        JScrollPane topScroll = new JScrollPane(topOrdersArea);
        topScroll.setBorder(BorderFactory.createLineBorder(WashUpTheme.BORDER_SUBTLE, 1));
        centerSection.add(topScroll, BorderLayout.CENTER);

        JButton closeButton = WashUpTheme.createSecondaryButton("Close");
        closeButton.addActionListener(e -> dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(closeButton);

        content.add(topSection, BorderLayout.NORTH);
        content.add(centerSection, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        outer.add(content, BorderLayout.CENTER);

        setContentPane(outer);
        pack();
        setMinimumSize(new Dimension(680, 440));
        setLocationRelativeTo(owner);

        getRootPane().setDefaultButton(closeButton);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeSummary");
        getRootPane().getActionMap().put("closeSummary", new CloseAction(this));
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

    private static final class SummaryCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(WashUpTheme.cellPaddingBorder());
            setHorizontalAlignment(column >= 1 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(column == 0 ? WashUpTheme.FONT_BOLD : WashUpTheme.FONT_BODY);
            if (!isSelected) {
                setBackground((row % 2 == 1) ? WashUpTheme.TABLE_ZEBRA : WashUpTheme.BG_SURFACE);
                setForeground(WashUpTheme.TEXT_PRIMARY);
            }
            return this;
        }
    }

    private static final class CloseAction extends AbstractAction {
        private static final long serialVersionUID = 1L;
        private final JDialog dialog;

        private CloseAction(JDialog dialog) {
            this.dialog = dialog;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            dialog.dispose();
        }
    }
}
