package gui;

import exceptions.LaundryException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.LaundryOrder;
import model.OrderFactory;
import service.LaundryService;

/**
 * Modal dialog for creating a new laundry order or editing an existing non-claimed order.
 * Styled with the Fresh Laundry Teal theme while keeping validation and pricing in the model.
 */
public final class OrderDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final String CARD_TEXT = "TEXT";
    private static final String CARD_TIER = "TIER";

    private final transient LaundryService service;
    private final transient LaundryOrder existingOrder;
    private transient LaundryOrder savedOrder;

    private final JComboBox<String> serviceTypeCombo = new JComboBox<>(
            new String[] {"Wash-Dry-Fold", "Dry Clean", "Comforter"}
    );
    private final JTextField orderIdField = new JTextField(18);
    private final JTextField customerNameField = new JTextField(18);
    private final JLabel specLabel = new JLabel("Weight (kg):");
    private final CardLayout specCardLayout = new CardLayout();
    private final JPanel specInputPanel = new JPanel(specCardLayout);
    private final JTextField specField = new JTextField(18);
    private final JComboBox<String> sizeTierCombo = new JComboBox<>(
            new String[] {"SINGLE", "QUEEN", "KING"}
    );
    private final JLabel estimatedTotalLabel = new JLabel("PHP 0.00");
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton saveButton = WashUpTheme.createPrimaryButton("Save Order");
    private final JButton cancelButton = WashUpTheme.createSecondaryButton("Cancel");

    /**
     * Creates an OrderDialog in Add mode (existingOrder == null) or Edit mode.
     *
     * @param owner         parent frame
     * @param service       laundry business service
     * @param existingOrder order to edit, or null to add a new order
     */
    public OrderDialog(Frame owner, LaundryService service, LaundryOrder existingOrder) {
        super(owner, existingOrder == null ? "New Laundry Order" : "Edit Laundry Order - " + existingOrder.getOrderId(), true);
        this.service = service;
        this.existingOrder = existingOrder;

        setIconImage(WashUpTheme.createAppIcon(32));
        buildUi();
        populateIfEditing();
        wireEvents();
        updateSpecInputMode();
        updateLivePreview();

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    /**
     * Returns the saved order after confirmation, or null if cancelled.
     *
     * @return saved LaundryOrder or null
     */
    public LaundryOrder getSavedOrder() {
        return savedOrder;
    }

    private void buildUi() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WashUpTheme.BG_CANVAS);

        String titleText = existingOrder == null ? "New Laundry Order" : "Edit Order " + existingOrder.getOrderId();
        String subText = existingOrder == null
                ? "Enter drop-off details below."
                : "Order ID and service type are locked.";
        outer.add(WashUpTheme.createHeaderBanner(titleText, subText, null), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        WashUpTheme.styleComboBox(serviceTypeCombo);
        WashUpTheme.styleTextField(orderIdField);
        WashUpTheme.styleTextField(customerNameField);
        WashUpTheme.styleTextField(specField);
        WashUpTheme.styleComboBox(sizeTierCombo);

        specInputPanel.setOpaque(false);
        specInputPanel.add(specField, CARD_TEXT);
        specInputPanel.add(sizeTierCombo, CARD_TIER);

        JPanel formCard = WashUpTheme.createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formCard, gbc, 0, "Service Type:", serviceTypeCombo);
        addRow(formCard, gbc, 1, "Order ID (e.g. WDF-001):", orderIdField);
        addRow(formCard, gbc, 2, "Customer Name:", customerNameField);
        addRow(formCard, gbc, 3, specLabel, specInputPanel);

        JPanel previewBox = new JPanel(new BorderLayout(8, 0));
        previewBox.setBackground(WashUpTheme.TEAL_SOFT);
        previewBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WashUpTheme.BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JLabel previewCap = new JLabel("Estimated Base Total:");
        previewCap.setFont(WashUpTheme.FONT_BOLD);
        previewCap.setForeground(WashUpTheme.TEXT_PRIMARY);
        estimatedTotalLabel.setFont(WashUpTheme.FONT_BOLD);
        estimatedTotalLabel.setForeground(WashUpTheme.TEAL_PRIMARY);
        previewBox.add(previewCap, BorderLayout.WEST);
        previewBox.add(estimatedTotalLabel, BorderLayout.EAST);

        errorLabel.setFont(WashUpTheme.FONT_SMALL);
        errorLabel.setForeground(WashUpTheme.DANGER_TEXT);
        errorLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(previewBox, BorderLayout.NORTH);
        south.add(errorLabel, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        content.add(formCard, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        outer.add(content, BorderLayout.CENTER);

        setContentPane(outer);
        getRootPane().setDefaultButton(saveButton);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(WashUpTheme.FONT_BOLD);
        lbl.setForeground(WashUpTheme.TEXT_PRIMARY);
        addRow(panel, gbc, row, lbl, field);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JComponent field) {
        label.setFont(WashUpTheme.FONT_BOLD);
        label.setForeground(WashUpTheme.TEXT_PRIMARY);
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void populateIfEditing() {
        if (existingOrder == null) {
            return;
        }
        serviceTypeCombo.setSelectedItem(existingOrder.serviceType());
        serviceTypeCombo.setEnabled(false);

        orderIdField.setText(existingOrder.getOrderId());
        orderIdField.setEditable(false);
        orderIdField.setBackground(WashUpTheme.BG_CANVAS);

        customerNameField.setText(existingOrder.getCustomerName());
        if ("Comforter".equals(existingOrder.serviceType())) {
            sizeTierCombo.setSelectedItem(existingOrder.toCsvSpec());
        } else {
            specField.setText(existingOrder.toCsvSpec());
        }
    }

    private void wireEvents() {
        serviceTypeCombo.addActionListener(e -> {
            updateSpecInputMode();
            updateLivePreview();
        });
        sizeTierCombo.addActionListener(e -> updateLivePreview());
        specField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateLivePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateLivePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateLivePreview();
            }
        });

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> dispose());

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelDialog");
        getRootPane().getActionMap().put("cancelDialog", new CancelAction(this));
    }

    private void updateSpecInputMode() {
        String selected = String.valueOf(serviceTypeCombo.getSelectedItem());
        switch (selected) {
            case "Dry Clean":
                specLabel.setText("Garment Count:");
                specCardLayout.show(specInputPanel, CARD_TEXT);
                break;
            case "Comforter":
                specLabel.setText("Comforter Size:");
                specCardLayout.show(specInputPanel, CARD_TIER);
                break;
            default:
                specLabel.setText("Weight (kg):");
                specCardLayout.show(specInputPanel, CARD_TEXT);
                break;
        }
    }

    private String currentRawSpec() {
        String selected = String.valueOf(serviceTypeCombo.getSelectedItem());
        if ("Comforter".equals(selected)) {
            return String.valueOf(sizeTierCombo.getSelectedItem());
        }
        return specField.getText().trim();
    }

    private void updateLivePreview() {
        String selected = String.valueOf(serviceTypeCombo.getSelectedItem());
        String rawSpec = currentRawSpec();
        if (rawSpec.isEmpty()) {
            estimatedTotalLabel.setText("Enter details to preview");
            return;
        }
        try {
            LaundryOrder preview = OrderFactory.create(selected, "TMP-000", "Preview", rawSpec);
            String note = "Wash-Dry-Fold".equals(selected) ? " (min PHP 105.00)" : "";
            estimatedTotalLabel.setText(String.format(Locale.US, "PHP %.2f%s", preview.computeBaseCost(), note));
        } catch (LaundryException ex) {
            estimatedTotalLabel.setText("Waiting for valid input...");
        }
    }

    private void onSave() {
        String selected = String.valueOf(serviceTypeCombo.getSelectedItem());
        String id = orderIdField.getText();
        String customer = customerNameField.getText();
        String rawSpec = currentRawSpec();

        try {
            if (existingOrder == null) {
                savedOrder = service.createOrder(selected, id, customer, rawSpec);
            } else {
                savedOrder = service.updateOrder(existingOrder.getOrderId(), customer, rawSpec);
            }
            dispose();
        } catch (LaundryException ex) {
            errorLabel.setText(ex.getMessage());
            pack();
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
