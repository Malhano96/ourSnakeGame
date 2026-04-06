package snakeplus;

import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.JLabel;

import snakeplus.extension.GameEngine;

public class TestHelper {
    public static KeyEvent keyEvent(int keyCode) {
        return new KeyEvent(
                new java.awt.Component() {
                },
                KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(),
                0,
                keyCode,
                KeyEvent.CHAR_UNDEFINED);
    }

    /** initSession + clear the wait-for-first-key gate so updateMovement works */
    public static void initForTest(GameEngine engine) {
        engine.initSession();
        engine.clearWaitForTest();
    }

    // ── Utility: recursive component finder ──────────────────────────────────
    @SuppressWarnings("unchecked")
    public static <T extends java.awt.Component> T findComponent(java.awt.Container parent, Class<T> type) {
        for (java.awt.Component c : parent.getComponents()) {
            if (type.isInstance(c))
                return (T) c;
            if (c instanceof java.awt.Container) {
                T found = findComponent((java.awt.Container) c, type);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    public static JButton findButtonByText(java.awt.Container parent, String text) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JButton btn) {
                if (btn.getText() != null && btn.getText().toLowerCase().contains(text.toLowerCase())) {
                    return btn;
                }
            }
            if (child instanceof java.awt.Container container) {
                JButton found = findButtonByText(container, text);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    public static JLabel findLabelByText(java.awt.Container parent, String text) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JLabel label) {
                if (text.equals(label.getText()))
                    return label;
            }
            if (child instanceof java.awt.Container container) {
                JLabel found = findLabelByText(container, text);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

}
