package gui;

import exceptions.LaundryException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import service.LaundryService;

/**
 * Read-only modal dialog displaying the append-only WashUp activity log in a styled sortable JTable.
 */
public final class ActivityLogDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Creates and populates the ActivityLogDialog.
     *
     * @param owner   parent frame
     * @param service laundry service
     */
    public ActivityLogDialog(Frame owner, LaundryService service) {
        super(owner, "WashUp - Activity Log", true);
        setIconImage(WashUpTheme.createAppIcon(32));

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WashUpTheme.BG_CANVAS);
        outer.add(
            WashUpTheme.createHeaderBanner("Activity Log", "Complete counter audit history (newest first)", null),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        String[] columns = {"Timestamp", "Action", "Order ID", "Service", "Customer", "Amount (PHP)", "Note"};
        ReadOnlyTableModel model = new ReadOnlyTableModel(columns);

        try {
            List<String[]> rows = service.getActivityHistory();
            for (int i = rows.size() - 1; i >= 0; i--) {
                String[] row = rows.get(i);
                model.addRow(new Object[] {
                    row[0], row[1], row[2], row[3], row[4], "PHP " + row[5], row[6]
                });
            }
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Activity Log Error", JOptionPane.ERROR_MESSAGE);
        }

        JTable historyTable = new JTable(model);
        WashUpTheme.styleTable(historyTable);
        historyTable.setRowHeight(28);
        historyTable.setAutoCreateRowSorter(true);
        historyTable.setDefaultRenderer(Object.class, new ZebraRenderer());

        historyTable.getColumnModel().getColumn(0).setPreferredWidth(125);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(85);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(135);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(210);

        JButton closeButton = WashUpTheme.createSecondaryButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel countLbl = new JLabel(model.getRowCount() + " recorded event(s)");
        countLbl.setFont(WashUpTheme.FONT_SMALL);
        countLbl.setForeground(WashUpTheme.TEXT_MUTED);
        footer.add(countLbl, BorderLayout.WEST);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(closeButton);
        footer.add(btnWrap, BorderLayout.EAST);

        content.add(WashUpTheme.wrapTableScroll(historyTable), BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        outer.add(content, BorderLayout.CENTER);

        setContentPane(outer);
        setPreferredSize(new Dimension(900, 450));
        pack();
        setLocationRelativeTo(owner);

        getRootPane().setDefaultButton(closeButton);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeLog");
        getRootPane().getActionMap().put("closeLog", new CloseAction(this));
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

    private static final class ZebraRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(WashUpTheme.cellPaddingBorder());
            setHorizontalAlignment(column == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(column == 1 || column == 2 ? WashUpTheme.FONT_BOLD : WashUpTheme.FONT_SMALL);
            if (!isSelected) {
                setBackground((row % 2 == 1) ? WashUpTheme.TABLE_ZEBRA : WashUpTheme.BG_SURFACE);
                setForeground(column == 2 ? WashUpTheme.TEAL_DARK : WashUpTheme.TEXT_PRIMARY);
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
