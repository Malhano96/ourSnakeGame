package snakeplus;

import javax.swing.SwingUtilities;

import snakeplus.ui.MainFrame;

/**
 * SnakePlus entry point.
 * Launches the application on the EDT.
 * Replaces core/Main.java (which is kept for reference).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setTitle("SnakePlus");
            frame.setSize(1280, 800);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(MainFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
