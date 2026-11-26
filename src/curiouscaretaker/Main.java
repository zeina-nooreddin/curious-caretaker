package curiouscaretaker;

import curiouscaretaker.entities.Player;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    // Window width and height
    private final int WIDTH = 800;
    private final int HEIGHT = 640;

    // Space kept free above the level for the hearts and the MENU button
    private final double LEVEL_TOP = 64;

    // These are fields (not local variables) so the level can be rebuilt to restart it
    private Level level;
    private Player player;
    private boolean paused = false;

    // Builds a fresh level with a fresh player (full hearts, files back in place)
    private void startLevel() {
        level = LevelBuilder.buildCyber();
        player = new Player(0, 0);
        level.start(player); // puts the player at the level's start point
        paused = false;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Curious Caretaker");

        // Creating the window for the game
        Group root = new Group();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        // Creating an InputHandler object to handle inputs
        InputHandler input = new InputHandler(scene);

        // The dialogue box places itself along the bottom of the window
        DialogueManager dialogue = new DialogueManager(WIDTH, HEIGHT);

        // The hearts and the MENU button along the top of the window
        Hud hud = new Hud(WIDTH, HEIGHT, LEVEL_TOP);

        // Creating our canvas so that we can use GraphicsContext to render our images
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Centre the 768x432 level horizontally, below the top bar
        double levelX = (WIDTH - Level.WIDTH) / 2.0;
        double levelY = LEVEL_TOP;

        startLevel();

        // Mouse clicks: after a game over any click restarts, otherwise MENU pauses / resumes
        // (the MENU button only pauses for now, the real menu screen can replace this later)
        scene.setOnMouseClicked(event -> {
            if (level.isFailed()) {
                startLevel();
            } else if (hud.isMenuClicked(event.getX(), event.getY())) {
                paused = !paused;
            }
        });

        // To start a conversation for real, call (for example when the level starts):
        // dialogue.startDialogue(Dialogues.CYBER_INTRO);

        // Setting up the game loop
        AnimationTimer gameLoop = new AnimationTimer() {

            private boolean previousSpace = false; // So one tap of Space = one line

            @Override
            public void handle(long currentNanoTime) {

                // The game is frozen while paused or after a game over
                boolean frozen = paused || level.isFailed();

                // TEMPORARY TEST: Space opens a dialogue, and then moves to the next line
                // (delete this block when real characters start their own dialogue)
                if (!frozen && input.spacePressed && !previousSpace) {
                    if (dialogue.isActive()) {
                        dialogue.nextDialogue();
                    } else {
                        dialogue.startDialogue(Dialogues.CYBER_INTRO);
                    }
                }
                previousSpace = input.spacePressed;

                // Clearing the whole window in normal window coordinates
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                // Moving the origin to where the level sits in the window
                gc.save();
                gc.translate(levelX, levelY);

                if (frozen) {
                    // Nothing moves
                } else if (dialogue.isActive()) {
                    player.stop();                 // Stand still while someone is talking
                } else {
                    level.update(player, input);   // Movement, pick-ups, deliveries and hazards
                }

                level.draw(gc); // Draws the level AND the player, sorted by depth

                // Put the origin back
                gc.restore();

                // Everything below is drawn in window coordinates, so it comes after restore
                hud.draw(gc, player);
                dialogue.draw(gc);

                if (level.isFailed()) {
                    hud.drawMessage(gc, "GAME OVER", "Click anywhere to try again");
                } else if (paused) {
                    hud.drawMessage(gc, "PAUSED", "Click MENU to resume");
                    hud.drawMenuButton(gc); // Drawn again on top of the dark layer, so MENU keeps its normal colour
                }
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
