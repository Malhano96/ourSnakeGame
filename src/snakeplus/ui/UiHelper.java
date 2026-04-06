package snakeplus.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class UiHelper {

    // -------------------- Palette --------------------
    // Primary colors
    public static final Color RED = new Color(239, 68, 68);
    public static final Color GREEN = new Color(34, 197, 94);
    public static final Color BLUE = new Color(99, 102, 241);
    public static final Color PURPLE = new Color(126, 34, 206);
    public static final Color AMBER = new Color(245, 158, 11);
    public static final Color GRAY = new Color(107, 114, 128);
    public static final Color CYAN = new Color(6, 182, 212);             // Dark cyan/teal

    // Background gradients
    public static final Color BG_START = new Color(72, 199, 116);
    public static final Color BG_END = new Color(56, 189, 248);

    // Background colors
    public static final Color BG_LIGHT_RED = new Color(254, 226, 226);
    public static final Color BG_LIGHT_GREEN = new Color(220, 252, 231);
    public static final Color BG_LIGHT_BLUE = new Color(224, 242, 254);
    public static final Color BG_LIGHT_PURPLE = new Color(243, 232, 255);
    public static final Color BG_LIGHT_AMBER = new Color(254, 243, 199);
    public static final Color BG_LIGHT_GRAY = new Color(243, 244, 246);
    public static final Color BG_LIGHT_CYAN = new Color(207, 250, 254);  // Light cyan 
    public static final Color BG_DARK_CYAN = new Color(8, 145, 178);     // Dark cyan 

    // Alternate lighter BG for alternating table rows
    // Alternate lighter BG for alternating table rows
    public static final Color BG_LIGHTER_RED = new Color(255, 240, 240);
    public static final Color BG_LIGHTER_GREEN = new Color(240, 255, 240);
    public static final Color BG_LIGHTER_PURPLE = new Color(250, 245, 255);
    public static final Color BG_LIGHTER_AMBER = new Color(255, 250, 230);
    public static final Color BG_LIGHTER_GRAY = new Color(250, 250, 250);
    public static final Color BG_LIGHTER_BLUE = new Color(240, 242, 255);

    // Button colors
    public static final Color BTN_GREEN = GREEN;
    public static final Color BTN_BLUE = BLUE;
    public static final Color BTN_HOV = new Color(22, 163, 74);

    // Text colors
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_GRAY = GRAY;
    public static final Color TEXT_PURPLE = PURPLE;
    public static final Color TEXT_GREEN = GREEN;

    // Border & UI elements
    public static final Color GRAY_BORDER = new Color(209, 213, 219);
    public static final Color BLUE_LINK = BLUE;

    // Status colors
    public static final Color ERROR_RED = new Color(239, 68, 68);
    public static final Color SUCCESS_GRN = new Color(22, 163, 74);

    // Table colors
    public static final Color TABLE_SELECT = BG_LIGHT_BLUE;
    public static final Color TABLE_ALT_ROW = BG_LIGHTER_BLUE;
    public static final Color TEXT_DEFAULT = TEXT_DARK;

    // Dimensions
    public static final int BTN_HEIGHT = 75;

    public static Color tableRowBg(int row, boolean sel) {
        if (sel) return TABLE_SELECT;
        return row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW;
    }
    // -------------------- Color badges --------------------

    private static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean sel, boolean foc, int row, int col) {

            String txt = value != null ? value.toString() : "";
            String lower = txt.toLowerCase();

            Color bg;
            Color fg;

            switch (lower) {
                case "easy":
                    bg = BG_LIGHT_GREEN;
                    fg = GREEN;
                    break;
                case "normal":
                    txt = "MEDIUM";
                    bg = BG_LIGHT_AMBER;
                    fg = AMBER;
                    break;
                case "hard":
                    bg = BG_LIGHT_RED;
                    fg = RED;
                    break;
                case "empty":
                    bg = BG_LIGHT_BLUE;
                    fg = BLUE;
                    break;
                case "obstacles":
                    txt = "OBSTACLES";
                    bg = BG_LIGHT_PURPLE;
                    fg = PURPLE;
                    break;
                case "cross":
                    bg = BG_LIGHT_CYAN;
                    fg = CYAN;
                    break;
                default:
                    bg = Color.WHITE;
                    fg = TEXT_DEFAULT;
            }

            String display = txt.isEmpty() ? txt : txt.substring(0, 1).toUpperCase() + txt.substring(1);
            JLabel lbl = new JLabel(display, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(fg);
            lbl.setOpaque(true);
            lbl.setBackground(bg);
            lbl.setBorder(new EmptyBorder(3, 8, 3, 8));

            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
            wrap.setBackground(tableRowBg(row, sel));
            wrap.add(lbl);
            return wrap;
        }
    }

    // -------------------- Labels --------------------

    // Centred label with Segoe UI Emoji font
    public static JLabel centred(String text, int size, int style, Color color) {

        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return d;
            }
        };

        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        lbl.setBorder(new EmptyBorder(25, 0, 2, 0));//prevent top emojis clipping - increased for larger emojis

        return lbl;
    }
    /**
     * Creates a coloured info tile and adds it to {@code parent}.
     * Returns the value JLabel so updateHUD() can update it.
     * Matches GameEngine.infoTile() in the perfect reference.
     */
    public static JLabel infoTile(JPanel parent, String header, String initVal,
            Color bg, Color fg) {
        JPanel tile = new JPanel();
        tile.setBackground(bg);
        tile.setBorder(new EmptyBorder(10, 12, 10, 12));
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        tile.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hdr = new JLabel(header);
        hdr.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hdr.setForeground(BLUE);

        JLabel val = new JLabel(initVal);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(fg);

        tile.add(hdr);
        tile.add(val);
        parent.add(tile);
        parent.add(Box.createVerticalStrut(8));
        return val;
    }

    // -------------------- Buttons --------------------

    // Solid rounded primary button (custom color with hover effect)
    public static JButton primaryBtn(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(BTN_HOV);
                } else {
                    g2.setColor(color);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    // Alternate constructor for primaryBtn with default green color
    public static JButton primaryBtn(String text) {
        return primaryBtn(text, BTN_GREEN);
    }

    /**
     * Gradient menu button — matches MainMenuScreen.menuButton() in SnakePlus.java.
     * Label on the left, emoji on the right, painted via Graphics2D.
     */
    public static JButton menuButton(String label, String emoji) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient fill
                boolean hov = getModel().isRollover();
                g2.setPaint(new GradientPaint(0, 0,
                        hov ? BG_START.darker() : BG_START,
                        getWidth(), 0,
                        hov ? BG_END.darker() : BG_END));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Emoji (right side)
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2.setColor(Color.WHITE);
                FontMetrics efm = g2.getFontMetrics();

                g2.drawString(emoji, getWidth() - efm.stringWidth(emoji) - 16,
                        (getHeight() + efm.getAscent() - efm.getDescent()) / 2 + 2);

                // Label text (left side)
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 16, getHeight() / 2 + fm.getAscent() / 2 - 2);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(320, BTN_HEIGHT); }
        };
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, BTN_HEIGHT));
        return btn;
    }

    // Invisible text link (indigo colour)
    public static JButton linkBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(UiHelper.BLUE_LINK);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    // Button for ordering/sorting columns in HistoryPanel (gray with hover effect)
    public static JButton orderBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BG_LIGHT_GRAY);
        btn.setForeground(GRAY);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Small opaque button for the control bar (Restart / Menu). */
    public static JButton smallBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(5, 14, 5, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // --------------------- Input Fields --------------------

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

    public static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBorder(new CompoundBorder(new LineBorder(GRAY_BORDER, 1, true), new EmptyBorder(7, 10, 7, 10)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.setColor(BLUE);
                Insets ins = getInsets();
                g2.drawString(placeholder, ins.left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                g2.dispose();
            }
        }
    }

    // Styled JComboBox with white background and gray border
    public static JComboBox<String> styledCb(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new LineBorder(GRAY_BORDER, 1));
        return cb;
    }

    // -------------------- Panels --------------------

    // White card with rounded border + vertical BoxLayout
    public static JPanel makeCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
                new LineBorder(BG_LIGHT_BLUE, 1, true),
                new EmptyBorder(32, 36, 32, 36)));
        return p;
    }

    // Helper: small white dialog panel with title + subtitle
    public static JPanel dialogPanel(String titleText, String subtitle) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 16, 8, 16));

        JLabel t = centred(titleText, 16, Font.BOLD, TEXT_DARK);
        t.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        t.setForeground(TEXT_DARK);
        t.setBorder(new EmptyBorder(6, 0, 2, 0));// prevents clipping
        t.setAlignmentX(Component.CENTER_ALIGNMENT); 

        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(TEXT_GRAY);
        s.setBorder(new EmptyBorder(2, 0, 4, 0));// clipping
        s.setAlignmentX(Component.CENTER_ALIGNMENT); 
        
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        p.add(Box.createVerticalStrut(12));
        return p;
    }

    // Label above + field below, white background
    public static JPanel fieldBlock(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(UiHelper.TEXT_GRAY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    // --------------------- Dialogs --------------------

    public static int radioDialog(JFrame parent, String title, String subtitle, String[] options, int currentIndex) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setResizable(true);

        JPanel panel = dialogPanel(title, subtitle);

        // Use buttons instead of radios for better styling
        JButton[] buttons = new JButton[options.length];
        for (int i = 0; i < options.length; i++) {
            String text = options[i];
            String emoji = "";
            if (text.equals("PLAYER")) {
                text = "Player";
                emoji = "\uD83C\uDFAE"; // Game controller emoji
            } else if (text.equals("ADMIN")) {
                text = "Admin";
                emoji = "\uD83D\uDC51"; // Crown emoji
            }
            buttons[i] = menuButton(text, emoji);
            buttons[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, BTN_HEIGHT));
            buttons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        for (JButton btn : buttons) {
            buttonPanel.add(btn);
            buttonPanel.add(Box.createVerticalStrut(8));
        }

        panel.add(buttonPanel);

        final int[] result = { -1 };
        for (int i = 0; i < buttons.length; i++) {
            int idx = i;
            buttons[i].addActionListener(e -> {
                result[0] = idx;
                dialog.dispose();
            });
        }

        dialog.setContentPane(panel);
        dialog.setSize(420, 90 + options.length * (BTN_HEIGHT + 8));
        dialog.setMinimumSize(new Dimension(350, 150));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }


    public static int listDialog(JFrame parent, String title, String subtitle, String[] options, int currentIndex) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setResizable(false);

        JPanel panel = dialogPanel(title, subtitle);

        JList<String> list = new JList<>(options);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        list.setSelectedIndex(currentIndex >= 0 ? currentIndex : 0);
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(420, 300));
        scroll.setBorder(new LineBorder(GRAY_BORDER, 1));
        panel.add(scroll);

        panel.add(Box.createVerticalStrut(12));
        JButton ok = primaryBtn("Select");
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        final int[] result = { -1 };
        ok.addActionListener(e -> {
            result[0] = list.getSelectedIndex();
            dialog.dispose();
        });

        // Double-click also selects
        list.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    result[0] = list.getSelectedIndex();
                    dialog.dispose();
                }
            }
        });

        panel.add(ok);
        panel.add(Box.createVerticalStrut(12));
        dialog.setContentPane(panel);
        dialog.setMinimumSize(new Dimension(460, 460));
        dialog.setSize(460, 560);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    // ----------------------------- Tables --------------------

    public static JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(BG_LIGHTER_BLUE);
        table.getTableHeader().setForeground(BLUE);
        table.setRowHeight(32);
        table.setGridColor(GRAY_BORDER);
        table.setSelectionBackground(BG_LIGHT_BLUE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row,
                    int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                c.setBackground(tableRowBg(row, sel));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        // Color badges for difficulty and maze type columns
        BadgeCellRenderer badge = new BadgeCellRenderer();
        for (int ci : new int[] { 4, 5 }) {
            if (model.getColumnCount() > ci) {
                table.getColumnModel().getColumn(ci).setCellRenderer(badge);
            }
        }
        return table;
    }

    // Admin table col indices are different (Player at 0, cols shift)
    public static JTable buildAdminTable(DefaultTableModel model) {
        JTable t = buildTable(model);
        // Override for cols 5 (difficulty) and 6 (mazeType) in admin table
        BadgeCellRenderer badge = new BadgeCellRenderer();
        for (int ci : new int[] { 5, 6 }) {
            if (model.getColumnCount() > ci) {
                t.getColumnModel().getColumn(ci).setCellRenderer(badge);
            }
        }



        // FIX: Also apply alternating row colors to the Length column (index 4)
    t.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            c.setBackground(tableRowBg(row, isSelected));
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return c;
        }
    });




        // Player column (index 0) — purple text with person icon
        t.getColumnModel().getColumn(0).setCellRenderer((tbl, val, sel, foc, row, col) -> {
            JLabel lbl = new JLabel("\uD83D\uDC64 " + val);
            lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
            lbl.setForeground(BLUE);
            lbl.setBorder(new EmptyBorder(2, 6, 2, 6));
            lbl.setOpaque(true);
            lbl.setBackground(tableRowBg(row, sel));

            return lbl;
        });

        return t;
    }

    // -------------------- Misc Helpers --------------------

    // DocumentListener that runs a Runnable on any text change (insert, remove, or
    // style change)
    public static javax.swing.event.DocumentListener docListener(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                r.run();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                r.run();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                r.run();
            }
        };
    }

    public static String formatTime(int sec) {
        return sec / 60 + ":" + String.format("%02d", sec % 60);
    }

    public static String cap(String s) {
        if (s == null || s.isEmpty())
            return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}