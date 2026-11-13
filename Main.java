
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
import java.util.List;


public class Main extends Application {
    
    // Window width and height
    private final int WIDTH = 800;
    private final int HEIGHT = 600;
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Curious Caretaker");
        
        // Creating the window for the game
        Group root = new Group();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        
        // Creating an InputHandler object to get inputs
        InputHandler input = new InputHandler(scene);
        
        // Creating our canvas so that we can use GraphicsContext to render our images
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);
        
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // THIS IS ALL TEMPORARY: stand-in for the level until the real Level class exists
        double levelWidth = 550;
        double levelHeight = 400; 
        double wallHeight = 70;

        // Centered in the window, then pushed down 40px
        double levelX = (WIDTH - levelWidth) / 2.0;
        double levelY = (HEIGHT - levelHeight) / 2.0 + 40;
        // END OF TEMPORARY CODE
        
        Player player = new Player(levelWidth / 2 - 32, wallHeight + 100);
        player.setBounds(0, levelWidth, wallHeight, levelHeight);
        
        // Setting up the game loop
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            
            public void handle(long currentNanoTime) {

                // Clearing the whole window in normal window coordinates
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                // Moving the origin to where the level sits in the window
                gc.save();
                gc.translate(levelX, levelY);
                
                // TEMPORARY CODE STAND-IN FOR LEVEL!!
                gc.setFill(Color.WHITE);
                gc.fillRect(0, 0, levelWidth, levelHeight);
                gc.setFill(Color.GRAY);
                gc.fillRect(0, 0, levelWidth, wallHeight);
                // END OF TEMPORARY CODE STAND-IN!!
                
                // level.draw(gc);        <- the level, once it exists
                player.update(input, null);
                player.draw(gc);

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
