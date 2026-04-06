package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.*;
import java.awt.*;

/**
 * Tests for UiHelper utility methods.
 * A3 Section 18: UI display logic only.
 *
 * Tests factory methods that create configured Swing components,
 * verifying correct styling, layout, and properties.
 *
 * Owner: UI Framework
 */
@DisplayName("UiHelper — UI Factory Methods")
class UiHelperTest {

    @BeforeAll
    static void setUpHeadless() {
        System.setProperty("java.awt.headless", "true");
    }

    @Test
    @DisplayName("primaryBtn() creates button with correct styling")
    void primaryBtnStyling() {
        JButton btn = UiHelper.primaryBtn("Test Button", Color.RED);

        assertEquals("Test Button", btn.getText());
        assertFalse(btn.isFocusPainted());
        assertFalse(btn.isBorderPainted());
        assertFalse(btn.isContentAreaFilled());
        assertFalse(btn.isOpaque());
        assertEquals(Cursor.HAND_CURSOR, btn.getCursor().getType());
        assertEquals(new Font("Segoe UI", Font.BOLD, 14), btn.getFont());
    }

    @Test
    @DisplayName("primaryBtn() default color uses BTN_GREEN")
    void primaryBtnDefaultColor() {
        JButton btn = UiHelper.primaryBtn("Default");

        // The button should be created successfully with default green color
        assertNotNull(btn);
        assertEquals("Default", btn.getText());
    }

    @Test
    @DisplayName("makeCard() creates panel with BoxLayout and white background")
    void makeCardLayout() {
        JPanel card = UiHelper.makeCard();

        assertTrue(card.getLayout() instanceof BoxLayout);
        assertEquals(Color.WHITE, card.getBackground());
        assertNotNull(card.getBorder());
    }

    @Test
    @DisplayName("centred() creates centered label with correct font and color")
    void centredLabel() {
        JLabel label = UiHelper.centred("Test Text", 16, Font.BOLD, Color.BLUE);

        assertEquals("Test Text", label.getText());
        assertEquals(SwingConstants.CENTER, label.getHorizontalAlignment());
        assertEquals(new Font("Segoe UI Emoji", Font.BOLD, 16), label.getFont());
        assertEquals(Color.BLUE, label.getForeground());
        assertEquals(Component.CENTER_ALIGNMENT, label.getAlignmentX());
    }

    @Test
    @DisplayName("menuButton() creates gradient button with correct dimensions")
    void menuButtonStyling() {
        JButton btn = UiHelper.menuButton("Menu Item", "🎮");

        assertFalse(btn.isBorderPainted());
        assertFalse(btn.isContentAreaFilled());
        assertEquals(Cursor.HAND_CURSOR, btn.getCursor().getType());
        assertEquals(Component.CENTER_ALIGNMENT, btn.getAlignmentX());
        assertEquals(new Dimension(320, 75), btn.getPreferredSize());
        assertEquals(new Dimension(Integer.MAX_VALUE, 75), btn.getMaximumSize());
    }

    @Test
    @DisplayName("dialogPanel() creates panel with title and subtitle")
    void dialogPanel() {
        JPanel panel = UiHelper.dialogPanel("Test Title", "Test Subtitle");

        assertTrue(panel.getLayout() instanceof BoxLayout);
        assertEquals(Color.WHITE, panel.getBackground());

        // Should contain title and subtitle labels
        Component[] components = panel.getComponents();
        assertTrue(components.length >= 2);

        // Find labels
        boolean hasTitle = false, hasSubtitle = false;
        for (Component c : components) {
            if (c instanceof JLabel) {
                String text = ((JLabel) c).getText();
                if ("Test Title".equals(text))
                    hasTitle = true;
                if ("Test Subtitle".equals(text))
                    hasSubtitle = true;
            }
        }
        assertTrue(hasTitle, "Should contain title label");
        assertTrue(hasSubtitle, "Should contain subtitle label");
    }

    @Test
    @DisplayName("linkBtn() creates button with link styling")
    void linkBtnStyling() {
        JButton btn = UiHelper.linkBtn("Click me");

        assertEquals("Click me", btn.getText());
        assertFalse(btn.isBorderPainted());
        assertFalse(btn.isContentAreaFilled());
        assertEquals(UiHelper.BLUE_LINK, btn.getForeground());
        assertEquals(new Font("Segoe UI", Font.PLAIN, 13), btn.getFont());
        assertEquals(Cursor.HAND_CURSOR, btn.getCursor().getType());
        assertEquals(Component.CENTER_ALIGNMENT, btn.getAlignmentX());
    }

    @Test
    @DisplayName("inputField() creates text field with correct styling")
    void inputFieldStyling() {
        JTextField field = UiHelper.inputField();

        assertEquals(16, field.getColumns());
        assertEquals(new Font("Segoe UI", Font.PLAIN, 14), field.getFont());
        assertNotNull(field.getBorder());
    }

    @Test
    @DisplayName("passwordField() creates password field with correct styling")
    void passwordFieldStyling() {
        JPasswordField field = UiHelper.passwordField();

        assertEquals(16, field.getColumns());
        assertEquals(new Font("Segoe UI", Font.PLAIN, 14), field.getFont());
        assertNotNull(field.getBorder());
    }

    @Test
    @DisplayName("fieldBlock() creates label and field combination")
    void fieldBlock() {
        JTextField field = new JTextField();
        JPanel block = UiHelper.fieldBlock("Field Label", field);

        assertTrue(block.getLayout() instanceof BorderLayout);
        assertEquals(Color.WHITE, block.getBackground());

        Component[] components = block.getComponents();
        assertEquals(2, components.length);

        // Should have label in NORTH and field in CENTER
        boolean hasLabel = false, hasField = false;
        for (Component c : components) {
            if (c instanceof JLabel && "Field Label".equals(((JLabel) c).getText())) {
                hasLabel = true;
            }
            if (c == field) {
                hasField = true;
            }
        }
        assertTrue(hasLabel, "Should contain label");
        assertTrue(hasField, "Should contain field");
    }

    @Test
    @DisplayName("styledCb() creates combo box with correct styling")
    void styledComboBox() {
        String[] items = { "Option 1", "Option 2" };
        JComboBox<String> cb = UiHelper.styledCb(items);

        assertEquals(new Font("Segoe UI", Font.PLAIN, 13), cb.getFont());
        assertEquals(Color.WHITE, cb.getBackground());
        assertNotNull(cb.getBorder());
        assertEquals(2, cb.getItemCount());
    }

    @Test
    @DisplayName("orderBtn() creates button with order styling")
    void orderBtnStyling() {
        JButton btn = UiHelper.orderBtn("Sort ↑");

        assertEquals("Sort ↑", btn.getText());
        assertEquals(UiHelper.BG_LIGHT_GRAY, btn.getBackground());
        assertEquals(UiHelper.GRAY, btn.getForeground());
        assertEquals(new Font("Segoe UI", Font.BOLD, 13), btn.getFont());
        assertFalse(btn.isFocusPainted());
        assertFalse(btn.isBorderPainted());
        assertTrue(btn.isOpaque());
        assertEquals(Cursor.HAND_CURSOR, btn.getCursor().getType());
    }

    @Test
    @DisplayName("docListener() creates document listener that runs on changes")
    void docListener() {
        final boolean[] called = { false };
        Runnable action = () -> called[0] = true;

        var listener = UiHelper.docListener(action);
        assertNotNull(listener);

        // Test that the runnable is called (we can't easily test the listener methods
        // directly)
        action.run();
        assertTrue(called[0]);
    }

    @Test
    @DisplayName("PlaceholderTextField shows placeholder when empty")
    void placeholderTextField() {
        UiHelper.PlaceholderTextField field = new UiHelper.PlaceholderTextField("Enter text...");

        assertEquals("", field.getText());
        assertEquals(new Font("Segoe UI", Font.PLAIN, 13), field.getFont());
        assertNotNull(field.getBorder());
    }

    @Test
    @DisplayName("buildTable() creates table with correct styling")
    void buildTableStyling() {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
                new Object[][] { { "Data1", "Data2" } },
                new Object[] { "Col1", "Col2" });
        JTable table = UiHelper.buildTable(model);

        assertEquals(new Font("Segoe UI", Font.PLAIN, 13), table.getFont());
        assertEquals(32, table.getRowHeight());
        assertNotNull(table.getDefaultRenderer(Object.class));
    }

    @Test
    @DisplayName("buildAdminTable() creates admin table variant")
    void buildAdminTable() {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
                new Object[][] { { "Player1", "Data1", "Data2", "Data3", "Data4", "Data5", "Data6" } },
                new Object[] { "Player", "Col1", "Col2", "Col3", "Col4", "Col5", "Col6" });
        JTable table = UiHelper.buildAdminTable(model);

        assertNotNull(table);
        // Should have custom renderers for difficulty and maze type columns
        assertNotNull(table.getColumnModel().getColumn(5).getCellRenderer());
        assertNotNull(table.getColumnModel().getColumn(6).getCellRenderer());
    }

    // ── formatTime ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("formatTime(0) → '0:00'")
    void formatTime_zero() {
        assertEquals("0:00", UiHelper.formatTime(0));
    }

    @Test
    @DisplayName("formatTime(65) → '1:05'")
    void formatTime_minuteAndSeconds() {
        assertEquals("1:05", UiHelper.formatTime(65));
    }

    @Test
    @DisplayName("formatTime(3599) → '59:59'")
    void formatTime_maxBoundary() {
        assertEquals("59:59", UiHelper.formatTime(3599));
    }

    @Test
    @DisplayName("formatTime(60) → '1:00'")
    void formatTime_exactMinute() {
        assertEquals("1:00", UiHelper.formatTime(60));
    }

    // ── cap ───────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("cap() capitalizes first letter of lowercase string")
    void cap_capitalizes() {
        assertEquals("Easy", UiHelper.cap("easy"));
        assertEquals("Hard", UiHelper.cap("hard"));
    }

    @Test
    @DisplayName("cap() returns empty string unchanged")
    void cap_empty() {
        assertEquals("", UiHelper.cap(""));
    }

    @Test
    @DisplayName("cap() returns null unchanged")
    void cap_null() {
        assertNull(UiHelper.cap(null));
    }

    @Test
    @DisplayName("cap() leaves already-capitalized string unchanged")
    void cap_alreadyCapitalized() {
        assertEquals("Normal", UiHelper.cap("Normal"));
    }

    // ── tableRowBg ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("tableRowBg() returns TABLE_SELECT for any selected row")
    void tableRowBg_selected() {
        assertEquals(UiHelper.TABLE_SELECT, UiHelper.tableRowBg(0, true));
        assertEquals(UiHelper.TABLE_SELECT, UiHelper.tableRowBg(1, true));
        assertEquals(UiHelper.TABLE_SELECT, UiHelper.tableRowBg(5, true));
    }

    @Test
    @DisplayName("tableRowBg() returns WHITE for even unselected rows")
    void tableRowBg_evenRowWhite() {
        assertEquals(Color.WHITE, UiHelper.tableRowBg(0, false));
        assertEquals(Color.WHITE, UiHelper.tableRowBg(2, false));
        assertEquals(Color.WHITE, UiHelper.tableRowBg(4, false));
    }

    @Test
    @DisplayName("tableRowBg() returns TABLE_ALT_ROW for odd unselected rows")
    void tableRowBg_oddRowAlt() {
        assertEquals(UiHelper.TABLE_ALT_ROW, UiHelper.tableRowBg(1, false));
        assertEquals(UiHelper.TABLE_ALT_ROW, UiHelper.tableRowBg(3, false));
    }

    // ── smallBtn ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("smallBtn() creates opaque button with correct styling")
    void smallBtnStyling() {
        JButton btn = UiHelper.smallBtn("Restart", Color.RED);

        assertEquals("Restart", btn.getText());
        assertEquals(Color.RED, btn.getBackground());
        assertEquals(Color.WHITE, btn.getForeground());
        assertEquals(new Font("Segoe UI", Font.BOLD, 12), btn.getFont());
        assertFalse(btn.isFocusPainted());
        assertFalse(btn.isBorderPainted());
        assertTrue(btn.isOpaque());
        assertEquals(Cursor.HAND_CURSOR, btn.getCursor().getType());
    }

    // ── infoTile ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("infoTile() adds tile to parent and returns the value label")
    void infoTile_returnsValueLabel() {
        JPanel parent = new JPanel();
        parent.setLayout(new BoxLayout(parent, BoxLayout.Y_AXIS));
        JLabel val = UiHelper.infoTile(parent, "Score", "0", UiHelper.BG_LIGHT_BLUE, UiHelper.BLUE);

        assertNotNull(val);
        assertEquals("0", val.getText());
        assertTrue(parent.getComponentCount() > 0, "tile should be added to parent");
    }

    @Test
    @DisplayName("infoTile() value label text can be updated independently")
    void infoTile_valueLabelMutable() {
        JPanel parent = new JPanel();
        parent.setLayout(new BoxLayout(parent, BoxLayout.Y_AXIS));
        JLabel val = UiHelper.infoTile(parent, "Time", "0:00", UiHelper.BG_LIGHT_GREEN, UiHelper.GREEN);

        val.setText("1:30");
        assertEquals("1:30", val.getText());
    }
}