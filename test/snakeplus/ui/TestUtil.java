package snakeplus.ui;

public class TestUtil {
    @SuppressWarnings("unchecked")
    static <T extends java.awt.Component> T findComponent(java.awt.Container parent, Class<T> type) {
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
}
