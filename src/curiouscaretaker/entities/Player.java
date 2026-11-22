
package curiouscaretaker.entities;

import curiouscaretaker.InputHandler;
import curiouscaretaker.InputHandler;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;


/* IMPORTANT (for Zeina): 

Level.java must call setBounds(double minX, double maxX, double minY, double maxY)
(Make minY equal to the wall height, not the full level height)

Can use:

double levelWidth = 550;
double levelHeight = 400; 
ouble wallHeight = 70;

In main method for level dimentions

*/

public class Player {

    // Position & speed of our player (level-local coordinates)
    private double x, y;
    private double speed = 4.0;
    
    // The item the player is carrying (null = nothing)
    private Item heldItem = null;
    
    // Size of the player sprite - useful for setting boundaries
    private final double SPRITE_SIZE = 64;
    
    // Keeping track of the transparent pixels around the alien inside each 64x64 image
    // We use this to make the boundaries more exact
    private final double PAD_TOP = 6;
    private final double PAD_BOTTOM = 9;
    private final double PAD_LEFT = 17;
    private final double PAD_RIGHT = 20;

    // Sprites of our player
    private Image frontStand, frontWalk1, frontWalk2;
    private Image backStand, backWalk1, backWalk2;
    private Image leftStand, leftWalk1, leftWalk2;
    private Image rightStand, rightWalk1, rightWalk2;
    
    private Image currentSprite; // To keep track of the current sprite
    private int walkTimer = 0; // Used to swap leg sprites once it reaches 15
    private int stepState = 1; // 1 = Left Leg, 2 = Right Leg
    private String facing = "FRONT"; // To remember which way we are looking

    // Walkable area - The level file will define it later
    // By default it is the window size only for testing purposes
    private double minX = 0, maxX = 800;
    private double minY = 0, maxY = 600;

    // Constructor for our player including all of our sprites and x,y positions
    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;

        // Connecting the sprite names to the images
        frontStand = load("frontStand");
        frontWalk1 = load("frontWalk1");
        frontWalk2 = load("frontWalk2");

        backStand = load("backStand");
        backWalk1 = load("backWalk1");
        backWalk2 = load("backWalk2");

        leftStand = load("leftStand");
        leftWalk1 = load("leftWalk1");
        leftWalk2 = load("leftWalk2");

        rightStand = load("rightStand");
        rightWalk1 = load("rightWalk1");
        rightWalk2 = load("rightWalk2");

        currentSprite = frontStand; // Default starting sprite
    }

    // Small method helper so we don't repeat the long path for every sprite
    private Image load(String name) {
        return new Image(getClass()
                .getResource("/curiouscaretaker/playerSprites/" + name + ".png")
                .toExternalForm());
    }

    // The level calls this to tell the player where it is allowed to walk
    public void setBounds(double minX, double maxX, double minY, double maxY) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    // Setter method to move the player directly (for spawning or switching levels)
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    // The player's hitbox, for collision checks:
    // Used for player.getBounds().intersects(item.getBounds())
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, SPRITE_SIZE, SPRITE_SIZE);
    }
    
    // Getter Methods to get x, y, and facing direction
    public double getX() { return x; }
    public double getY() { return y; }
    public String getFacing() { return facing; }

    // Update is used to update the player movement:
    // It takes the inputHandler to get the inputs from the player
    // It also takes the itemList to make sure the player is not moving on top of an item
    public void update(InputHandler input, List<Item> items) {
        boolean isMoving = false; // By default, the player is idle
        String oldFacing = facing; // Making note of the previous direction

        // One if-statement per key: Each one checks that the next step stays inside the walkable area
        // It also checks that the player is not being blocked by an item by using the isBlocked() method
        // Then, it moves and changes the facing direction
        if (input.wPressed && y - speed >= minY - PAD_TOP && !isBlocked(x, y - speed, items)) {
            y -= speed;
            facing = "BACK";
            isMoving = true;
        }
        if (input.sPressed && y + speed <= maxY - SPRITE_SIZE + PAD_BOTTOM && !isBlocked(x, y + speed, items)) {
            y += speed;
            facing = "FRONT";
            isMoving = true;
        }
        if (input.aPressed && x - speed >= minX - PAD_LEFT && !isBlocked(x - speed, y, items)) {
            x -= speed;
            facing = "LEFT";
            isMoving = true;
        }
        if (input.dPressed && x + speed <= maxX - SPRITE_SIZE + PAD_RIGHT && !isBlocked(x + speed, y, items)) {
            x += speed;
            facing = "RIGHT";
            isMoving = true;
        }

        // Checks if the player is moving
        if (isMoving) { // If the player is moving, animate sprite

            // If we just started moving or changed direction, update the sprite immediately
            if (walkTimer == 0 || !facing.equals(oldFacing)) {
                swapWalkingSprite();
                walkTimer = 1; // We start the timer for switching sprites
            } else {
                walkTimer++; // If still moving in the same direction, increment timer
            }

            if (walkTimer >= 15) { // Used to swap walking sprites every 15 frames
                swapWalkingSprite();
                walkTimer = 1; // Reset timer after swapping
            }
            
        } else { // If the player is not moving, set idle
            walkTimer = 0;
            stepState = 1;
            setIdleSprite();
        }
    }

    // Swaps between the left and right leg sprites while walking
    private void swapWalkingSprite() {
        if (facing.equals("BACK")) {
            currentSprite = (stepState == 1) ? backWalk1 : backWalk2;
        } else if (facing.equals("FRONT")) {
            currentSprite = (stepState == 1) ? frontWalk1 : frontWalk2;
        } else if (facing.equals("LEFT")) {
            currentSprite = (stepState == 1) ? leftWalk1 : leftWalk2;
        } else if (facing.equals("RIGHT")) {
            currentSprite = (stepState == 1) ? rightWalk1 : rightWalk2;
        }

        // Flip the step state for next time
        stepState = (stepState == 1) ? 2 : 1;
    }

    // Used to set back the sprite when it is not moving
    private void setIdleSprite() {
        if (facing.equals("BACK")) currentSprite = backStand;
        if (facing.equals("FRONT")) currentSprite = frontStand;
        if (facing.equals("LEFT")) currentSprite = leftStand;
        if (facing.equals("RIGHT")) currentSprite = rightStand;
    }
    
    public Rectangle2D getBodyBounds() {
        return bodyAt(x, y);
    }
    
    private Rectangle2D bodyAt(double px, double py) {
        return new Rectangle2D(px + PAD_LEFT, py + PAD_TOP,
                SPRITE_SIZE - PAD_LEFT - PAD_RIGHT,
                SPRITE_SIZE - PAD_TOP - PAD_BOTTOM);
    }
    
    // This is used to check if the path is blocked by an item - used for movement boundaries
    // It takes x,y and the items list as parameters
    // It returns true if standing at (px, py) would overlap an item that is still on the ground
    private boolean isBlocked(double px, double py, List<Item> items) {
        Rectangle2D body = bodyAt(px, py);
        for (Item item : items) {
            if (!item.isPickedUp() && body.intersects(item.getBounds())) {
                return true;
            }
        }
        return false;
    }
    
    // Inventory helper methods
    public boolean isHolding() { return heldItem != null; } // Checks if the player is holding something
    public Item getHeldItem() { return heldItem; } // Returns held item
    public void pickUp(Item item) { heldItem = item; item.pickUp(); } // Used to pick up items, updates heldItem
    public void clearHeldItem() { heldItem = null; } // To remove held item from player

    // Creating a "draw" method to render our player
    public void draw(GraphicsContext gc) {
        gc.drawImage(currentSprite, x, y);
    }
}