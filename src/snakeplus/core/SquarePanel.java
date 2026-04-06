package snakeplus.core;

import java.awt.Color;
import javax.swing.JPanel;

/**
 * ORIGINAL FILE from hexadeciman/Snake
 * Only change: added package declaration.
 * Likely stays as-is — minimal class, just setBackground + repaint.
 */
public class SquarePanel extends JPanel {

	private static final long serialVersionUID = 1L;

	public SquarePanel(Color d) {
		this.setBackground(d);
	}

	public void ChangeColor(Color d) {
		this.setBackground(d);
		this.repaint();
	}

}
