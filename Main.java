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

    private final int WIDTH = 800;
    private final int HEIGHT = 700;

    @Override
    public void start(Stage primaryStage) {

        primaryStage.setTitle("Curious Caretaker");

        Group root = new Group();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        InputHandler input = new InputHandler(scene);
        DialogueManager dialogue = new DialogueManager();

        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();

        double levelWidth = 550;
        double levelHeight = 400;
        double wallHeight = 70;

        double levelX = (WIDTH - levelWidth) / 2.0;
        double levelY = (HEIGHT - levelHeight) / 2.0 - 40;

        Player player = new Player(levelWidth / 2 - 32, wallHeight + 100);
        player.setBounds(0, levelWidth, wallHeight, levelHeight);

        ArrayList<Item> items = new ArrayList<>();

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

        AnimationTimer gameLoop = new AnimationTimer() {

            private boolean previousJ = false;
            private boolean previousSpace = false;

            @Override
            public void handle(long currentNanoTime) {

                if (input.jPressed && !previousJ && !dialogue.isActive()) {
                    dialogue.startDialogue(speakers, lines);
                }

                if (input.spacePressed && !previousSpace) {
                    dialogue.nextDialogue();
                }

                previousJ = input.jPressed;
                previousSpace = input.spacePressed;

                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                gc.save();
                gc.translate(levelX, levelY);

                gc.setFill(Color.WHITE);
                gc.fillRect(0, 0, levelWidth, levelHeight);

                gc.setFill(Color.GRAY);
                gc.fillRect(0, 0, levelWidth, wallHeight);

                if (!dialogue.isActive()) {
                    player.update(input, items);
                }

                player.draw(gc);

                gc.restore();

                dialogue.draw(gc);
            }
        };

        gameLoop.start();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
