package snakeplus.core;

import snakeplus.extension.Direction;
import snakeplus.extension.GameEngine;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Refactored keyboard listener for SnakePlus.
 * Replaces core/KeyboardListener — uses Direction enum + GameEngine.setDirection().
 * Adds P key for pause toggle (TC-23). R5 mitigation.
 *
 * Owner: Part 5 (Youcef)
 */
public class KeyboardListenerNew extends KeyAdapter {

    private final GameEngine engine;

    public KeyboardListenerNew(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_RIGHT: engine.setDirection(Direction.RIGHT); break;
            case KeyEvent.VK_LEFT:  engine.setDirection(Direction.LEFT);  break;
            case KeyEvent.VK_UP:    engine.setDirection(Direction.UP);    break;
            case KeyEvent.VK_DOWN:  engine.setDirection(Direction.DOWN);  break;
            case KeyEvent.VK_P:     engine.pauseGame();                   break;
            default: break;
        }
    }
}
