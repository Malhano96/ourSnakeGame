package snakeplus.core;

/**
 * ORIGINAL FILE from hexadeciman/Snake
 * Only change: added package declaration.
 * Could be replaced with java.awt.Point, but keeping it for traceability.
 * Note: xf/yf fields are unused in the original code.
 */
public class Tuple { 
	  public  int x; 
	  public  int y; 
	  public int xf;
	  public int yf;
	  
	  public Tuple(int x, int y) { 
	    this.x = x; 
	    this.y = y; 
	  } 
	  public void ChangeData(int x, int y){
		    this.x = x; 
		    this.y = y; 
	  }
	  public int getX(){
		  return x;
	  }
	  public int getY(){
		  return y;
	  }
	  public int getXf(){
		  return xf;
	  }
	  public int getYf(){
		  return yf;
	  }
		  
		  
}
