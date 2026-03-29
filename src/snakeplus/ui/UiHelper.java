package snakeplus.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;

public class UiHelper {

    // Palette
    // Primary colors
    public static final Color GREEN   = new Color(34,  197, 94);
    public static final Color BLUE    = new Color(99,  102, 241);
    public static final Color PURPLE  = new Color(126, 34,  206);
    public static final Color GRAY    = new Color(107, 114, 128);

    // Background gradients
    public static final Color BG_START  = new Color(72,  199, 116);
    public static final Color BG_END    = new Color(56,  189, 248);

    // Button colors
    public static final Color BTN_LEFT  = new Color(72,  199, 116);
    public static final Color BTN_RIGHT = new Color(56,  189, 248);
    public static final Color BTN_GREEN = new Color(34,  197, 94);
    public static final Color BTN_HOV   = new Color(22,  163, 74);

    // Text colors
    public static final Color TEXT_DARK   = new Color(30,  41,  59);
    public static final Color TEXT_GRAY   = new Color(107, 114, 128);
    public static final Color TEXT_PURPLE = new Color(126, 34,  206);
    public static final Color TEXT_GREEN  = new Color(34,  197, 94);

    // Border & UI elements
    public static final Color GRAY_BORDER = new Color(209, 213, 219);
    public static final Color INDIGO_LINK = new Color(99,  102, 241);

    // Status colors
    public static final Color ERROR_RED   = new Color(239, 68,  68);
    public static final Color SUCCESS_GRN = new Color(22,  163, 74);

    /********* UI factory helpers ****************/

    // Solid rounded primary button (green with hover effect)
    public static JButton primaryBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BTN_HOV : BTN_GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setFont(getFont()); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    // White card with rounded border + vertical BoxLayout
    public static JPanel makeCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(32, 36, 32, 36)));
        return p;
    }

    // Centred label with Segoe UI Emoji font
    public static JLabel centred(String text, int size, int style, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    /**
     * Gradient menu button — matches MainMenuScreen.menuButton() in SnakePlus.java.
     * Label on the left, emoji on the right, painted via Graphics2D.
     */
    public static JButton menuButton(String label, String emoji) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient fill
                boolean hov = getModel().isRollover();
                g2.setPaint(new GradientPaint(0, 0,
                    hov ? BTN_LEFT.darker()  : BTN_LEFT,
                    getWidth(), 0,
                    hov ? BTN_RIGHT.darker() : BTN_RIGHT));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // Emoji (right side)
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2.setColor(Color.WHITE);
                FontMetrics efm = g2.getFontMetrics();
                g2.drawString(emoji,
                    getWidth() - efm.stringWidth(emoji) - 16,
                    getHeight() / 2 + efm.getAscent() / 2 - 2);
                // Label text (left side)
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 16, getHeight() / 2 + fm.getAscent() / 2 - 2);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(280, 48); }
        };
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return btn;
    }

    // Helper: small white dialog panel with title + subtitle
    public static JPanel dialogPanel(String titleText, String subtitle) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 16, 8, 16));
        JLabel t = new JLabel(titleText);
        t.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        t.setForeground(TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(TEXT_GRAY);
        p.add(t); p.add(Box.createVerticalStrut(4));
        p.add(s); p.add(Box.createVerticalStrut(12));
        return p;
    }

    // Invisible text link (indigo colour)
    public static JButton linkBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setForeground(UiHelper.INDIGO_LINK);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    // Input fields with padding and light gray border
    public static JTextField inputField() {
        JTextField tf = new JTextField(16);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(new CompoundBorder(
            new LineBorder(UiHelper.GRAY_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        return tf;
    }

    // Password field with same styling as inputField()
    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField(16);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBorder(new CompoundBorder(
            new LineBorder(UiHelper.GRAY_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        return pf;
    }

    // Label above + field below, white background
    public static JPanel fieldBlock(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(UiHelper.TEXT_GRAY);
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /**
     * Reusable radio-button selection dialog.
     * Returns selected index, or -1 if cancelled.
     */
    public static int radioDialog(JFrame parent, String title, String subtitle, String[] options, int currentIndex) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setResizable(false);

        JPanel panel = dialogPanel(title, subtitle);

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] radios = new JRadioButton[options.length];
        int maxTextWidth = 0;
        for (int i = 0; i < options.length; i++) {
            radios[i] = new JRadioButton(options[i], i == currentIndex);
            radios[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            radios[i].setBackground(Color.WHITE);
            group.add(radios[i]);
            panel.add(radios[i]);
            panel.add(Box.createVerticalStrut(6));
            maxTextWidth = Math.max(maxTextWidth,
                radios[i].getFontMetrics(radios[i].getFont()).stringWidth(options[i]));
        }

        panel.add(Box.createVerticalStrut(12));
        JButton ok = primaryBtn("Save");
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        final int[] result = {-1};
        ok.addActionListener(e -> {
            for (int i = 0; i < radios.length; i++) {
                if (radios[i].isSelected()) { result[0] = i; break; }
            }
            dialog.dispose();
        });
        panel.add(ok);

        dialog.setContentPane(panel);
        int width = Math.max(300, maxTextWidth + 100);
        int height = 130 + options.length * 45;
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    // Styled JComboBox with white background and gray border
    public static JComboBox<String> styledCb(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new LineBorder(GRAY_BORDER, 1));
        return cb;
    }

    // Button for ordering/sorting columns in HistoryPanel (gray with hover effect)
    public static JButton orderBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(229, 231, 235));
        btn.setForeground(new Color(55, 65, 81));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // DocumentListener that runs a Runnable on any text change (insert, remove, or style change)
    public static javax.swing.event.DocumentListener docListener(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        };
    }
}