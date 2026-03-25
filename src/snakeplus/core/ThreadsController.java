package snakeplus.core;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.Timer;

/**
 * ORIGINAL FILE from hexadeciman/Snake
 * Only change: added package declaration.
 *
 * KEY ISSUES for Phase 0 / Part 5 refactoring:
 * - [R1 FIXED] Now uses javax.swing.Timer instead of Thread + sleep
 * - Updates Swing components safely on the EDT via Timer
 * - Snake wraps at edges (modulo) — A3 requires wall collision = game over
 * - stopTheGame() stops the timer — needs to become processGameOver() with data pipeline
 * - x/y coordinate usage is inconsistent between checkCollision and spawnFood
 * - No pause, no restart, no score tracking, no obstacle support
 */
//Controls all the game logic .. most important class in this project.
public class ThreadsController {
	 ArrayList<ArrayList<DataOfSquare>> Squares= new ArrayList<ArrayList<DataOfSquare>>();
	 Tuple headSnakePos;
	 int sizeSnake=3;
	 long speed = 50;
	 public static int directionSnake ;

	 ArrayList<Tuple> positions = new ArrayList<Tuple>();
	 Tuple foodPosition;

	 private Timer gameTimer;
	 private boolean running;

	 //Constructor of ControlleurThread
	 ThreadsController(Tuple positionDepart){
		//Get all the threads
		Squares=Window.Grid;

		headSnakePos=new Tuple(positionDepart.x,positionDepart.y);
		directionSnake = 1;

		//!!! Pointer !!!!
		Tuple headPos = new Tuple(headSnakePos.getX(),headSnakePos.getY());
		positions.add(headPos);

		foodPosition= new Tuple(Window.height-1,Window.width-1);
		spawnFood(foodPosition);

		// javax.swing.Timer replaces the while(true)/sleep(50) loop (R1).
		// The ActionListener fires on the EDT, so all Swing calls are safe.
		gameTimer = new Timer((int) speed, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				gameTick();
			}
		});
	 }

	 /** One iteration of the game loop — called by Timer on the EDT. */
	 private void gameTick() {
		 moveInterne(directionSnake);
		 checkCollision();
		 moveExterne();
		 deleteTail();
	 }

	 /** Start the game loop. Replaces Thread.start(). */
	 public void start() {
		 running = true;
		 gameTimer.start();
	 }

	 /** Pause the game loop. */
	 public void pause() {
		 if (running) {
			 gameTimer.stop();
			 running = false;
		 }
	 }

	 /** Resume the game loop after pause. */
	 public void resume() {
		 if (!running) {
			 gameTimer.start();
			 running = true;
		 }
	 }

	 /** Check if the game is currently running. */
	 public boolean isRunning() {
		 return running;
	 }

	 //Checking if the snake bites itself or is eating
	 private void checkCollision() {
		 Tuple posCritique = positions.get(positions.size()-1);
		 for(int i = 0;i<=positions.size()-2;i++){
			 boolean biteItself = posCritique.getX()==positions.get(i).getX() && posCritique.getY()==positions.get(i).getY();
			 if(biteItself){
				stopTheGame();
				return;
			 }
		 }

		 boolean eatingFood = posCritique.getX()==foodPosition.y && posCritique.getY()==foodPosition.x;
		 if(eatingFood){
			 System.out.println("Yummy!");
			 sizeSnake=sizeSnake+1;
			 	foodPosition = getValAleaNotInSnake();

			 spawnFood(foodPosition);
		 }
	 }

	 //Stops The Game — now cleanly stops the timer instead of infinite loop (R1)
	 private void stopTheGame(){
		 System.out.println("COLISION! \n");
		 gameTimer.stop();
		 running = false;
	 }

	 //Put food in a position and displays it
	 private void spawnFood(Tuple foodPositionIn){
		 	Squares.get(foodPositionIn.x).get(foodPositionIn.y).lightMeUp(1);
	 }

	 //return a position not occupied by the snake
	 private Tuple getValAleaNotInSnake(){
		 Tuple p ;
		 int ranX= 0 + (int)(Math.random()*19);
		 int ranY= 0 + (int)(Math.random()*19);
		 p=new Tuple(ranX,ranY);
		 for(int i = 0;i<=positions.size()-1;i++){
			 if(p.getY()==positions.get(i).getX() && p.getX()==positions.get(i).getY()){
				 ranX= 0 + (int)(Math.random()*19);
				 ranY= 0 + (int)(Math.random()*19);
				 p=new Tuple(ranX,ranY);
				 i=0;
			 }
		 }
		 return p;
	 }

	 //Moves the head of the snake and refreshes the positions in the arraylist
	 //1:right 2:left 3:top 4:bottom 0:nothing
	 private void moveInterne(int dir){
		 switch(dir){
		 	case 4:
				 headSnakePos.ChangeData(headSnakePos.x,(headSnakePos.y+1)%20);
				 positions.add(new Tuple(headSnakePos.x,headSnakePos.y));
		 		break;
		 	case 3:
		 		if(headSnakePos.y-1<0){
		 			 headSnakePos.ChangeData(headSnakePos.x,19);
		 		 }
		 		else{
				 headSnakePos.ChangeData(headSnakePos.x,Math.abs(headSnakePos.y-1)%20);
		 		}
				 positions.add(new Tuple(headSnakePos.x,headSnakePos.y));
		 		break;
		 	case 2:
		 		 if(headSnakePos.x-1<0){
		 			 headSnakePos.ChangeData(19,headSnakePos.y);
		 		 }
		 		 else{
		 			 headSnakePos.ChangeData(Math.abs(headSnakePos.x-1)%20,headSnakePos.y);
		 		 }
		 		positions.add(new Tuple(headSnakePos.x,headSnakePos.y));

		 		break;
		 	case 1:
				 headSnakePos.ChangeData(Math.abs(headSnakePos.x+1)%20,headSnakePos.y);
				 positions.add(new Tuple(headSnakePos.x,headSnakePos.y));
		 		 break;
		 }
	 }

	 //Refresh the squares that needs to be
	 private void moveExterne(){
		 for(Tuple t : positions){
			 int y = t.getX();
			 int x = t.getY();
			 Squares.get(x).get(y).lightMeUp(0);

		 }
	 }

	 //Refreshes the tail of the snake, by removing the superfluous data in positions arraylist
	 //and refreshing the display of the things that is removed
	 private void deleteTail(){
		 int cmpt = sizeSnake;
		 for(int i = positions.size()-1;i>=0;i--){
			 if(cmpt==0){
				 Tuple t = positions.get(i);
				 Squares.get(t.y).get(t.x).lightMeUp(2);
			 }
			 else{
				 cmpt--;
			 }
		 }
		 cmpt = sizeSnake;
		 for(int i = positions.size()-1;i>=0;i--){
			 if(cmpt==0){
				 positions.remove(i);
			 }
			 else{
				 cmpt--;
			 }
		 }
	 }
}
