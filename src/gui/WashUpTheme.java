package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared Fresh Laundry Teal visual theme, custom icon renderer, and Swing styling helpers
 * for WashUp. Keeps visual styling isolated from business logic and file persistence.
 */
public final class WashUpTheme {

    /** Soft cool off-white window background. */
    public static final Color BG_CANVAS = new Color(243, 246, 248);
    /** Crisp white card and table surface. */
    public static final Color BG_SURFACE = Color.WHITE;
    /** Subtle 1px card border. */
    public static final Color BORDER_SUBTLE = new Color(216, 225, 232);
    /** Input border color. */
    public static final Color BORDER_INPUT = new Color(203, 213, 225);

    /** Primary Fresh Laundry Teal accent. */
    public static final Color TEAL_PRIMARY = new Color(15, 118, 110);
    /** Hover Fresh Laundry Teal shade. */
    public static final Color TEAL_HOVER = new Color(17, 94, 89);
    /** Pressed dark teal shade. */
    public static final Color TEAL_DARK = new Color(19, 78, 74);
    /** Soft mint-teal tint for highlight boxes. */
    public static final Color TEAL_SOFT = new Color(240, 253, 250);
    /** Subtle mint-white text on teal banners. */
    public static final Color TEAL_BANNER_SUB = new Color(204, 251, 241);

    /** Calm forest green for Pay and Claim action. */
    public static final Color GREEN_PRIMARY = new Color(21, 128, 61);
    /** Hover forest green. */
    public static final Color GREEN_HOVER = new Color(22, 101, 52);

    /** Muted red text for Delete and inline errors. */
    public static final Color DANGER_TEXT = new Color(185, 28, 28);
    /** Soft red hover background for Delete. */
    public static final Color DANGER_BG_HOVER = new Color(254, 242, 242);
    /** Soft red border for Delete. */
    public static final Color DANGER_BORDER = new Color(254, 202, 202);

    /** Dark slate primary ink. */
    public static final Color TEXT_PRIMARY = new Color(16, 42, 67);
    /** Muted slate secondary ink. */
    public static final Color TEXT_MUTED = new Color(82, 96, 109);

    /** Table header background. */
    public static final Color TABLE_HEADER_BG = new Color(235, 241, 245);
    /** Table header text ink. */
    public static final Color TABLE_HEADER_FG = new Color(51, 78, 104);
    /** Subtle zebra row tint. */
    public static final Color TABLE_ZEBRA = new Color(248, 250, 252);
    /** Soft teal row selection tint. */
    public static final Color TABLE_SELECT_BG = new Color(230, 244, 241);
    /** Deep teal text for selected rows. */
    public static final Color TABLE_SELECT_FG = new Color(15, 61, 57);
    /** Horizontal hairline grid color. */
    public static final Color TABLE_GRID = new Color(230, 236, 240);

    /** Soft status background color for RECEIVED. */
    public static final Color STATUS_RECEIVED_BG = new Color(235, 244, 255);
    /** Soft status ink color for RECEIVED. */
    public static final Color STATUS_RECEIVED_FG = new Color(30, 64, 175);
    /** Soft status background color for READY. */
    public static final Color STATUS_READY_BG = new Color(254, 243, 199);
    /** Soft status ink color for READY. */
    public static final Color STATUS_READY_FG = new Color(146, 64, 14);
    /** Soft status background color for CLAIMED. */
    public static final Color STATUS_CLAIMED_BG = new Color(220, 252, 231);
    /** Soft status ink color for CLAIMED. */
    public static final Color STATUS_CLAIMED_FG = new Color(22, 101, 52);

    private static final String UI_FONT_NAME = "Segoe UI";
    /** Banner title font. */
    public static final Font FONT_TITLE = new Font(UI_FONT_NAME, Font.BOLD, 18);
    /** Banner subtitle font. */
    public static final Font FONT_SUBTITLE = new Font(UI_FONT_NAME, Font.PLAIN, 12);
    /** Section heading font. */
    public static final Font FONT_SECTION = new Font(UI_FONT_NAME, Font.BOLD, 13);
    /** Standard body font. */
    public static final Font FONT_BODY = new Font(UI_FONT_NAME, Font.PLAIN, 13);
    /** Standard bold font. */
    public static final Font FONT_BOLD = new Font(UI_FONT_NAME, Font.BOLD, 13);
    /** Compact helper/status font. */
    public static final Font FONT_SMALL = new Font(UI_FONT_NAME, Font.PLAIN, 12);
    /** Monospaced report font. */
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private WashUpTheme() {
        // Theme utility; prevent instantiation.
    }

    /**
     * Draws a crisp Fresh Laundry Teal app icon showing a minimalist washer drum and bubble arc.
     *
     * @param size square icon dimension in pixels
     * @return rendered icon image
     */
    public static Image createAppIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = Math.max(6, size / 4);
        g2.setColor(TEAL_PRIMARY);
        g2.fillRoundRect(0, 0, size, size, arc, arc);

        // Subtle inner highlight border
        g2.setColor(new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(Math.max(1f, size / 28f)));
        g2.drawRoundRect(1, 1, size - 2, size - 2, arc, arc);

        // Minimalist washer drum circle
        int margin = Math.max(5, Math.round(size * 0.22f));
        int drumSize = size - margin * 2;
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1.8f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(margin, margin, drumSize, drumSize);

        // Gentle water wave arc inside drum
        int waveY = margin + (int) Math.round(drumSize * 0.56);
        int waveInset = margin + Math.max(2, drumSize / 5);
        int waveW = size - waveInset * 2;
        g2.setColor(TEAL_BANNER_SUB);
        g2.drawArc(waveInset, waveY - drumSize / 5, waveW, drumSize / 3, 190, 160);

        g2.dispose();
        return img;
    }

    /**
     * Creates a Fresh Laundry Teal primary action button.
     *
     * @param text button label
     * @return styled JButton
     */
    public static JButton createPrimaryButton(String text) {
        return new ThemedButton(text, TEAL_PRIMARY, TEAL_HOVER, TEAL_DARK, Color.WHITE, TEAL_PRIMARY);
    }

    /**
     * Creates a calm forest-green action button for Pay and Claim.
     *
     * @param text button label
     * @return styled JButton
     */
    public static JButton createSuccessButton(String text) {
        return new ThemedButton(text, GREEN_PRIMARY, GREEN_HOVER, new Color(20, 83, 45), Color.WHITE, GREEN_PRIMARY);
    }

    /**
     * Creates a crisp white-bordered secondary button.
     *
     * @param text button label
     * @return styled JButton
     */
    public static JButton createSecondaryButton(String text) {
        return new ThemedButton(
            text,
            Color.WHITE,
            new Color(241, 245, 249),
            new Color(226, 232, 240),
            TEXT_PRIMARY,
            BORDER_INPUT
        );
    }

    /**
     * Creates a subtle danger button for destructive actions such as Delete.
     *
     * @param text button label
     * @return styled JButton
     */
    public static JButton createDangerButton(String text) {
        return new ThemedButton(
            text,
            Color.WHITE,
            DANGER_BG_HOVER,
            new Color(254, 226, 226),
            DANGER_TEXT,
            DANGER_BORDER
        );
    }

    /**
     * Creates a crisp white bordered card container.
     *
     * @param layout layout manager for the card
     * @return styled JPanel
     */
    public static JPanel createCardPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG_SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return panel;
    }

    /**
     * Creates a Fresh Laundry Teal header banner with icon, title, subtitle, and optional right tag.
     *
     * @param title     main banner heading
     * @param subtitle  secondary line or startup quote
     * @param rightTag  optional muted tag shown on the right (may be null)
     * @return styled header JPanel
     */
    public static JPanel createHeaderBanner(String title, String subtitle, String rightTag) {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(TEAL_PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));

        JLabel iconLabel = new JLabel(new ImageIcon(createAppIcon(32)));

        JPanel textCol = new JPanel(new BorderLayout(0, 2));
        textCol.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SUBTITLE);
        subLbl.setForeground(TEAL_BANNER_SUB);

        textCol.add(titleLbl, BorderLayout.NORTH);
        textCol.add(subLbl, BorderLayout.SOUTH);

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(iconLabel, BorderLayout.WEST);
        left.add(textCol, BorderLayout.CENTER);
        banner.add(left, BorderLayout.CENTER);

        if (rightTag != null && !rightTag.isEmpty()) {
            JLabel tagLbl = new JLabel(rightTag);
            tagLbl.setFont(FONT_SMALL);
            tagLbl.setForeground(TEAL_BANNER_SUB);
            banner.add(tagLbl, BorderLayout.EAST);
        }
        return banner;
    }

    /**
     * Applies consistent Fresh Laundry Teal styling to a JTable and its header.
     *
     * @param table JTable to style
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(TABLE_GRID);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(TABLE_SELECT_BG);
        table.setSelectionForeground(TABLE_SELECT_FG);
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer(header.getDefaultRenderer()));
    }

    /**
     * Wraps a styled JTable in a clean borderless-interior scroll pane.
     *
     * @param table styled JTable
     * @return configured JScrollPane
     */
    public static JScrollPane wrapTableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scroll.getViewport().setBackground(BG_SURFACE);
        return scroll;
    }

    /**
     * Applies clean border and padding to a JTextField.
     *
     * @param field text field to style
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        Border outer = BorderFactory.createLineBorder(BORDER_INPUT, 1);
        Border inner = BorderFactory.createEmptyBorder(5, 8, 5, 8);
        field.setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }

    /**
     * Applies consistent body font to a JComboBox.
     *
     * @param combo combo box to style
     */
    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
    }

    /**
     * Returns standard padded table cell border (10px left/right).
     *
     * @return cell border
     */
    public static Border cellPaddingBorder() {
        return BorderFactory.createEmptyBorder(0, 10, 0, 10);
    }

    private static final class ThemedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color normalBg;
        private final Color hoverBg;
        private final Color pressBg;
        private final Color borderColor;
        private boolean hovered;
        private boolean pressed;

        private ThemedButton(
                String text,
                Color normalBg,
                Color hoverBg,
                Color pressBg,
                Color fg,
                Color borderColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.pressBg = pressBg;
            this.borderColor = borderColor;

            setFont(FONT_BOLD);
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = normalBg;
            if (!isEnabled()) {
                fill = new Color(229, 231, 235);
            } else if (pressed) {
                fill = pressBg;
            } else if (hovered) {
                fill = hoverBg;
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 6, 6);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final transient javax.swing.table.TableCellRenderer delegate;

        private HeaderRenderer(javax.swing.table.TableCellRenderer delegate) {
            this.delegate = delegate;
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = delegate.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            c.setBackground(TABLE_HEADER_BG);
            c.setForeground(TABLE_HEADER_FG);
            c.setFont(FONT_BOLD);
            if (c instanceof JLabel lbl) {
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                lbl.setOpaque(true);
            }
            return c;
        }
    }
}
