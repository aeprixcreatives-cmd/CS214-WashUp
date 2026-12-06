package gui;

import exceptions.LaundryException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import model.LaundryOrder;
import service.LaundryService;

/**
 * Modal checkout dialog for applying optional discounts, collecting payment, and claiming a READY order.
 */
public final class ClaimPaymentDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final double[] DISCOUNT_VALUES = {0.0, 10.0, 20.0};

    private final transient LaundryService service;
    private final transient LaundryOrder order;
    private transient LaundryOrder claimedOrder;

    private final JComboBox<String> discountCombo = new JComboBox<>(
            new String[] {"Regular (0%)", "Student / Loyal (10%)", "Senior / PWD (20%)"}
    );
    private final JLabel baseCostLabel = new JLabel();
    private final JLabel discountValueLabel = new JLabel();
    private final JLabel finalDueLabel = new JLabel();
    private final JButton confirmClaimButton = WashUpTheme.createSuccessButton("Confirm Pay & Claim");
    private final JButton cancelButton = WashUpTheme.createSecondaryButton("Cancel");

    /**
     * Creates a ClaimPaymentDialog for a READY order.
     *
     * @param owner   parent frame
     * @param service laundry service
     * @param order   selected order to settle and claim
     */
    public ClaimPaymentDialog(Frame owner, LaundryService service, LaundryOrder order) {
        super(owner, "Pay & Claim Order - " + order.getOrderId(), true);
        this.service = service;
        this.order = order;

        setIconImage(WashUpTheme.createAppIcon(32));
        buildUi();
        wireEvents();
        updateTotals();

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    /**
     * Returns the claimed order after confirmation, or null if cancelled.
     *
     * @return claimed LaundryOrder or null
     */
    public LaundryOrder getClaimedOrder() {
        return claimedOrder;
    }

    private void buildUi() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WashUpTheme.BG_CANVAS);

        String subtitle = String.format(
            "%s (%s, %s) - %s",
            order.getOrderId(),
            order.serviceType(),
            order.specSummary(),
            order.getCustomerName()
        );
        outer.add(WashUpTheme.createHeaderBanner("Pay & Claim Checkout", subtitle, null), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        WashUpTheme.styleComboBox(discountCombo);
        baseCostLabel.setFont(WashUpTheme.FONT_BODY);
        discountValueLabel.setFont(WashUpTheme.FONT_BODY);
        discountValueLabel.setForeground(WashUpTheme.TEXT_MUTED);

        JPanel formCard = WashUpTheme.createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formCard, gbc, 0, "Discount Preset:", discountCombo);
        addRow(formCard, gbc, 1, "Base Cost:", baseCostLabel);
        addRow(formCard, gbc, 2, "Discount Applied:", discountValueLabel);

        JPanel dueBox = new JPanel(new BorderLayout(8, 0));
        dueBox.setBackground(WashUpTheme.TEAL_SOFT);
        dueBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WashUpTheme.BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel dueCap = new JLabel("Final Amount Due:");
        dueCap.setFont(WashUpTheme.FONT_SECTION);
        dueCap.setForeground(WashUpTheme.TEXT_PRIMARY);
        finalDueLabel.setFont(WashUpTheme.FONT_TITLE);
        finalDueLabel.setForeground(WashUpTheme.TEAL_PRIMARY);
        dueBox.add(dueCap, BorderLayout.WEST);
        dueBox.add(finalDueLabel, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(confirmClaimButton);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(dueBox, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        content.add(formCard, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        outer.add(content, BorderLayout.CENTER);

        setContentPane(outer);
        getRootPane().setDefaultButton(confirmClaimButton);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent value) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(WashUpTheme.FONT_BOLD);
        lbl.setForeground(WashUpTheme.TEXT_PRIMARY);
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(value, gbc);
    }

    private void wireEvents() {
        discountCombo.addActionListener(e -> updateTotals());
        confirmClaimButton.addActionListener(e -> onConfirmClaim());
        cancelButton.addActionListener(e -> dispose());

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelClaim");
        getRootPane().getActionMap().put("cancelClaim", new CancelAction(this));
    }

    private double selectedDiscountPercent() {
        int idx = discountCombo.getSelectedIndex();
        if (idx >= 0 && idx < DISCOUNT_VALUES.length) {
            return DISCOUNT_VALUES[idx];
        }
        return 0.0;
    }

    private void updateTotals() {
        double base = order.computeBaseCost();
        double pct = selectedDiscountPercent();
        double discountAmt = Math.round(base * (pct / 100.0) * 100.0) / 100.0;
        double net = Math.round((base - discountAmt) * 100.0) / 100.0;

        baseCostLabel.setText(String.format(Locale.US, "PHP %.2f", base));
        discountValueLabel.setText(String.format(Locale.US, "- PHP %.2f (%.0f%%)", discountAmt, pct));
        finalDueLabel.setText(String.format(Locale.US, "PHP %.2f", net));
    }

    private void onConfirmClaim() {
        double pct = selectedDiscountPercent();
        try {
            if (pct == 0.0) {
                claimedOrder = service.claimOrder(order.getOrderId());
            } else {
                claimedOrder = service.claimOrder(order.getOrderId(), pct);
            }
            dispose();
        } catch (LaundryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Claim Order", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class CancelAction extends AbstractAction {
        private static final long serialVersionUID = 1L;
        private final JDialog dialog;

        private CancelAction(JDialog dialog) {
            this.dialog = dialog;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            dialog.dispose();
        }
    }
}
