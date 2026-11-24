package curiouscaretaker;

import curiouscaretaker.entities.Player;
import curiouscaretaker.entities.Item;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.ArrayList;

public class Main extends Application {

    // Window width and height
    private final int WIDTH = 800;
    private final int HEIGHT = 700;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Curious Caretaker");

        // Creating the window for the game
        Group root = new Group();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        // Creating an InputHandler object to handle inputs
        InputHandler input = new InputHandler(scene);
        DialogueManager dialogue = new DialogueManager();

        // Creating our canvas so that we can use GraphicsContext to render our images
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // TEST: centre the 768x432 level in the window
        double levelX = (WIDTH - Level.WIDTH) / 2.0;
        double levelY = (HEIGHT - Level.HEIGHT) / 2.0 - 40;
        Level level = LevelBuilder.buildCyber();

        Player player = new Player(0, 0);
        level.start(player); // puts the player at the level's start point
        
        // TEMPORARY CODE TO TEST DIALOGUE
        String[] speakers = {
            "Alien",
            "Doctor",
            "Alien",
            "Doctor"
        };

        String[] lines = {
            "Where am I? This place looks strange...",
            "Welcome to the clinic! We need your help.",
            "What can I do to help?",
            "Please deliver the correct medicine to each patient."
        };
        // END OF TEMPORARY CODE

        // Setting up the game loop
        AnimationTimer gameLoop = new AnimationTimer() {

            private boolean previousJ = false;
            private boolean previousSpace = false;

            @Override
            public void handle(long currentNanoTime) {

                /* if (input.jPressed && !previousJ && !dialogue.isActive()) {
                    dialogue.startDialogue(speakers, lines);
                }
                */

                if (input.spacePressed && !previousSpace) {
                    dialogue.nextDialogue();
                }

                previousJ = input.jPressed;
                previousSpace = input.spacePressed;

                // Clearing the whole window in normal window coordinates
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                // Moving the origin to where the level sits in the window
                gc.save();
                gc.translate(levelX, levelY);

                if (!dialogue.isActive()) {
                    level.update(player, input);   // was: player.update(input, items);
                }

                level.draw(gc);
                player.draw(gc);
                dialogue.draw(gc);

                // TEST: show progress in the window title
                primaryStage.setTitle(level.isComplete()
                        ? "Level complete!"
                        : "Curious Caretaker - mistakes: " + level.getMistakes());

                // Put the origin back
                gc.restore();
            }
        };

        // Starting the game loop and showing the stage
        gameLoop.start();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
