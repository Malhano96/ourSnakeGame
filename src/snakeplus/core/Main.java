package snakeplus.core;

import javax.swing.JFrame;

/**
 * ORIGINAL FILE from hexadeciman/Snake
 * Only change: added package declaration.
 * Phase 0 will replace this with snakeplus.Main (new entry point with CardLayout).
 */
public class Main {

	public static void main(String[] args) {

		//Creating the window with all its awesome snaky features
		Window f1= new Window();
		
		//Setting up the window settings
		f1.setTitle("Snake");
		f1.setSize(300,300);
		f1.setVisible(true);
		f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);             

	}
}
