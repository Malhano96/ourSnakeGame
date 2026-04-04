package snakeplus.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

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

    // Background colors
    public static final Color BG_LIGHT_GREEN = new Color(220, 252, 231);
    public static final Color BG_LIGHT_BLUE  = new Color(224, 242, 254);
    public static final Color BG_PURPLE   = new Color(126, 34, 206);
    public static final Color BG_LIGHT_PURPLE= new Color(243, 232, 255);
    public static final Color BG_LIGHT_GRAY   = new Color(243, 244, 246);

    // Button colors
    public static final Color BTN_LEFT  = new Color(72,  199, 116);
    public static final Color BTN_RIGHT = new Color(56,  189, 248);
    public static final Color BTN_GREEN = new Color(34,  197, 94);
    public static final Color BTN_BLUE    = new Color(99, 102, 241);
    public static final Color BTN_HOV   = new Color(22,  163, 74);

    // This one has a gradient
    public static final Color BTN_GREEN_START = new Color(72, 199, 116);
    public static final Color BTN_GREEN_END   = new Color(56, 189, 248);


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

    //DImensions
    public static final int BTN_HEIGHT = 75;

    /********* UI factory helpers ****************/

    // Solid rounded primary button (custom color with hover effect)
    public static JButton primaryBtn(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(BTN_HOV);
                } else {
                    g2.setColor(color);
                }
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

    // Alternate constructor for primaryBtn with default green color
    public static JButton primaryBtn(String text) {
        return primaryBtn(text, BTN_GREEN);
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

        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return d;
            }
        };

        //JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        lbl.setBorder(new EmptyBorder(25, 0, 2, 0));//prevent top emojis clipping - increased for larger emojis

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
                
                g2.drawString(emoji, getWidth() - efm.stringWidth(emoji) - 16, (getHeight() + efm.getAscent() - efm.getDescent()) / 2 + 2);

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

    // Helper: small white dialog panel with title + subtitle
    public static JPanel dialogPanel(String titleText, String subtitle) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 16, 8, 16));
        JLabel t = centred(titleText, 16, Font.BOLD, TEXT_DARK);
        //JLabel t = new JLabel(titleText);
        t.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        t.setForeground(TEXT_DARK);
        t.setBorder(new EmptyBorder(6, 0, 2, 0));//prevents clipping
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(TEXT_GRAY);
        s.setBorder(new EmptyBorder(2, 0, 4, 0));//clipping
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

    // Text field with placeholder text (light gray, disappears on focus)
    public static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBorder(new CompoundBorder(new LineBorder(GRAY_BORDER,1,true), new EmptyBorder(7,10,7,10)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.setColor(new Color(180, 185, 195));
                Insets ins = getInsets();
                g2.drawString(placeholder, ins.left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                g2.dispose();
            }
        }
    }

    // Styles the order button (used in HistoryPanel) with gray background and hover effect
    public static void styleOrderBtn(JButton btn) {
        btn.setBackground(new Color(229,231,235)); btn.setForeground(new Color(55,65,81));
        btn.setFont(new Font("Segoe UI",Font.BOLD,13)); btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(6,12,6,12)); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        table.getTableHeader().setBackground(new Color(238,242,255));
        table.getTableHeader().setForeground(new Color(55,65,81));
        table.setRowHeight(32);
        table.setGridColor(new Color(226,232,240));
        table.setSelectionBackground(new Color(238,242,255));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0,1));

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col) {
                Component c = super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                if (!sel) c.setBackground(row%2==0?Color.WHITE:new Color(248,250,252));
                setBorder(new EmptyBorder(0,8,0,8));
                return c;
            }
        });

        // Color badges for difficulty and maze type columns
        for (int ci : new int[]{4,5}) {
            if (model.getColumnCount()>ci) {
                table.getColumnModel().getColumn(ci).setCellRenderer((tbl,val,sel,foc,row,col2)->{
                    String txt = val!=null?val.toString():"";

                    // Updated code with Hard in red
                    Color bg;
                    Color fg;
                    String txtLower = txt.toLowerCase();

                    switch (txtLower) {
                        case "easy":
                            bg = new Color(220, 252, 231);  // light green
                            fg = new Color(21, 128, 61);    // dark green
                            break;
                        case "normal":
                            bg = new Color(254, 243, 199);  // light amber/yellow
                            fg = new Color(180, 83, 9);     // dark amber
                            break;
                        case "hard":
                            bg = new Color(254, 226, 226);  // light red
                            fg = new Color(185, 28, 28);    // dark red
                            break;
                        case "empty":
                            bg = new Color(219, 234, 254);  // light blue
                            fg = new Color(29, 78, 216);    // dark blue
                            break;
                        case "obstacles":
                            bg = new Color(243, 232, 255);  // light purple
                            fg = new Color(126, 34, 206);   // dark purple
                            break;
                        default:
                            bg = Color.WHITE;
                            fg = new Color(55, 65, 81);
                    }

                    JLabel lbl = new JLabel(txt.substring(0,1).toUpperCase()+txt.substring(txt.isEmpty()?0:1), SwingConstants.CENTER);
                    lbl.setFont(new Font("Segoe UI",Font.BOLD,11)); lbl.setForeground(fg);
                    lbl.setOpaque(true); lbl.setBackground(bg); lbl.setBorder(new EmptyBorder(3,8,3,8));
                    JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER,0,4)); wrap.setBackground(sel?new Color(238,242,255):Color.WHITE);
                    wrap.add(lbl); return wrap;
                });
            }
        }
        return table;
    }

    // Admin table col indices are different (Player at 0, cols shift)
    public static JTable buildAdminTable(DefaultTableModel model) {
        JTable t = buildTable(model);
        // Override for cols 5 (difficulty) and 6 (mazeType) in admin table
        for (int ci : new int[]{5,6}) {
            if (model.getColumnCount()>ci) {
                t.getColumnModel().getColumn(ci).setCellRenderer((tbl,val,sel,foc,row,col2)->{
                    String txt = val!=null?val.toString():"";

                    // Updated code with Hard in red
                    Color bg;
                    Color fg;
                    String txtLower = txt.toLowerCase();

                    switch (txtLower) {
                        case "easy":
                            bg = new Color(220, 252, 231);  // light green
                            fg = new Color(21, 128, 61);    // dark green
                            break;
                        case "normal":
                            bg = new Color(254, 243, 199);  // light amber/yellow
                            fg = new Color(180, 83, 9);     // dark amber
                            break;
                        case "hard":
                            bg = new Color(254, 226, 226);  // light red
                            fg = new Color(185, 28, 28);    // dark red
                            break;
                        case "empty":
                            bg = new Color(219, 234, 254);  // light blue
                            fg = new Color(29, 78, 216);    // dark blue
                            break;
                        case "obstacles":
                            bg = new Color(243, 232, 255);  // light purple
                            fg = new Color(126, 34, 206);   // dark purple
                            break;
                        default:
                            bg = Color.WHITE;
                            fg = new Color(55, 65, 81);
                    }

                    JLabel lbl = new JLabel(txt.isEmpty()?txt:txt.substring(0,1).toUpperCase()+txt.substring(1), SwingConstants.CENTER);
                    lbl.setFont(new Font("Segoe UI",Font.BOLD,11)); lbl.setForeground(fg); lbl.setOpaque(true); lbl.setBackground(bg);
                    lbl.setBorder(new EmptyBorder(3,8,3,8));
                    JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER,0,4)); wrap.setBackground(sel?new Color(238,242,255):Color.WHITE);
                    wrap.add(lbl); return wrap;
                });
            }
        }
        return t;
    }

    /**
     * Scrollable list selection dialog.
     * Returns selected index, or -1 if cancelled.
     */
    public static int listDialog(JFrame parent, String title, String subtitle, String[] options, int currentIndex) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setResizable(false);

        JPanel panel = dialogPanel(title, subtitle);

        JList<String> list = new JList<>(options);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        list.setSelectedIndex(currentIndex >= 0 ? currentIndex : 0);
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(300, 180));
        scroll.setBorder(new LineBorder(GRAY_BORDER, 1));
        panel.add(scroll);

        panel.add(Box.createVerticalStrut(12));
        JButton ok = primaryBtn("Select");
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        final int[] result = {-1};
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
        dialog.setContentPane(panel);
        dialog.setSize(380, 340);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }
}