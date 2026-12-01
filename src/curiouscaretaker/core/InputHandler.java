package curiouscaretaker.core;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class InputHandler {

    public boolean wPressed = false;
    public boolean aPressed = false;
    public boolean sPressed = false;
    public boolean dPressed = false;
    public boolean jPressed = false;
    public boolean spacePressed = false;

    public InputHandler(Scene scene) {

        scene.setOnKeyPressed((KeyEvent event) -> {
            KeyCode code = event.getCode();

            if (code == KeyCode.W) wPressed = true;
            if (code == KeyCode.A) aPressed = true;
            if (code == KeyCode.S) sPressed = true;
            if (code == KeyCode.D) dPressed = true;
            if (code == KeyCode.J) jPressed = true;
            if (code == KeyCode.SPACE) spacePressed = true;
        });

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