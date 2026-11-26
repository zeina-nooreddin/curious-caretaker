
package curiouscaretaker.core;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class InputHandler {
    
    public boolean wPressed = false; // Up
    public boolean aPressed = false; // Left
    public boolean sPressed = false; // Down
    public boolean dPressed = false; // Right
    public boolean jPressed = false; // Pick up
    public boolean spacePressed = false; // Continue dialogue
    
    // This is the constructor, we pass the scene we want to handle inputs in
    public InputHandler(Scene scene) {
        
        // Triggers the moment a key is pushed down
        scene.setOnKeyPressed((KeyEvent event) -> {
            KeyCode code = event.getCode();
            if (code == KeyCode.W) wPressed = true;
            if (code == KeyCode.A) aPressed = true;
            if (code == KeyCode.S) sPressed = true;
            if (code == KeyCode.D) dPressed = true;
            if (code == KeyCode.J) jPressed = true;
            if (code == KeyCode.SPACE) spacePressed = true;
        });

        // Triggers the moment a key is let go
        scene.setOnKeyReleased((KeyEvent event) -> {
            KeyCode code = event.getCode();
            if (code == KeyCode.W) wPressed = false;
            if (code == KeyCode.A) aPressed = false;
            if (code == KeyCode.S) sPressed = false;
            if (code == KeyCode.D) dPressed = false;
            if (code == KeyCode.J) jPressed = false;
            if (code == KeyCode.SPACE) spacePressed = false;
        });
    }
    
}
