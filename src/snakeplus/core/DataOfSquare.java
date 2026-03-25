package snakeplus.core;

import java.util.ArrayList;
import java.awt.Color;

/**
 * ORIGINAL FILE from hexadeciman/Snake
 * Only change: added package declaration.
 *
 * Phase 0 TODO: add index 3 (obstacle color, e.g. Color.GRAY) to support MazeType.OBSTACLES.
 * Currently: 0=darkGray (snake), 1=blue (food), 2=white (empty).
 */
public class DataOfSquare {

	
	//ArrayList that'll contain the colors
	ArrayList<Color> C =new ArrayList<Color>();
	int color; //2: snake , 1: food, 0:empty 
	SquarePanel square;
	public DataOfSquare(int col){
		
		//Lets add the color to the arrayList
		C.add(Color.darkGray);//0
		C.add(Color.BLUE);    //1
		C.add(Color.white);   //2
		C.add(Color.GRAY);   //3 (for obstacles)
		color=col;
		square = new SquarePanel(C.get(color));
	}
	public void lightMeUp(int c){
		square.ChangeColor(C.get(c));
	}
}
