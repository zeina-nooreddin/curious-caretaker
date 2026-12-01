package curiouscaretaker.entities;

import curiouscaretaker.core.InputHandler;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.List;

public class Player {

    // Position & speed of our player (level-local coordinates)
    private double x, y;
    private double speed = 4.0;

    // The item the player is carrying (null = nothing)
    private Item heldItem = null;

    // Health: every level uses these hearts (call loseHeart() for any mistake)
    private final int MAX_HEARTS = 3;
    private int hearts = MAX_HEARTS;
    private int hurtFrames = 0;                 // Counts down after losing a heart, makes the alien blink
    private final int HURT_FRAMES = 75;         // How long the blinking lasts (45 frames = about 0.75 seconds)
                                                // It is also the PROTECTION time: while it is running, puddles can't hurt again
                                                // Make the number smaller for a shorter blink and protection, bigger for longer
    private boolean frozen = false;             // True while the game is paused or a dialogue is open (the blink waits too)

    // How big the alien is drawn: 1.0 = the PNG at its own size, 1.3 = 30% bigger
    private final double SCALE = 1.3;

    // Size of the player sprite on screen - useful for setting boundaries
    // It is read from the image in the constructor, so it is always correct
    // no matter how the PNG files or SCALE change
    private double spriteWidth, spriteHeight;

    // Keeping track of the transparent pixels around the alien inside each image
    // We use this to make the boundaries more exact
    // They are FRACTIONS of the image size (measured on the 64x64 frontStand sprite: 7px top, 9px bottom, 18px left, 23px right),
    // so they stay correct when the alien is scaled
    private final double PAD_TOP_FRAC    = 7.0 / 64;
    private final double PAD_BOTTOM_FRAC = 9.0 / 64;
    private final double PAD_LEFT_FRAC   = 18.0 / 64;
    private final double PAD_RIGHT_FRAC  = 23.0 / 64;

    // The same padding in pixels at the current size (worked out in the constructor)
    private double padTop, padBottom, padLeft, padRight;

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

        // The size on screen comes from the real image (all sprites must be the same size)
        spriteWidth  = frontStand.getWidth()  * SCALE;
        spriteHeight = frontStand.getHeight() * SCALE;

        // Turn the padding fractions into pixels at this size
        padTop    = PAD_TOP_FRAC    * spriteHeight;
        padBottom = PAD_BOTTOM_FRAC * spriteHeight;
        padLeft   = PAD_LEFT_FRAC   * spriteWidth;
        padRight  = PAD_RIGHT_FRAC  * spriteWidth;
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
        return new Rectangle2D(x, y, spriteWidth, spriteHeight);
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

        frozen = false; // update only runs while the game is really being played
        if (hurtFrames > 0) hurtFrames--; // The blinking (and the protection) after losing a heart slowly runs out

        // One if-statement per key: Each one checks that the next step stays inside the walkable area
        // It also checks that the player is not being blocked by an item by using the isBlocked() method
        // Then, it moves and changes the facing direction
        if (input.wPressed && y - speed >= minY - padTop && !isBlocked(x, y - speed, items)) {
            y -= speed;
            facing = "BACK";
            isMoving = true;
        }
        if (input.sPressed && y + speed <= maxY - spriteHeight + padBottom && !isBlocked(x, y + speed, items)) {
            y += speed;
            facing = "FRONT";
            isMoving = true;
        }
        if (input.aPressed && x - speed >= minX - padLeft && !isBlocked(x - speed, y, items)) {
            x -= speed;
            facing = "LEFT";
            isMoving = true;
        }
        if (input.dPressed && x + speed <= maxX - spriteWidth + padRight && !isBlocked(x + speed, y, items)) {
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

    // Stops the walking animation and shows the standing sprite in the direction we are facing
    // Used while a dialogue is open, so the alien isn't frozen mid-stride
    public void stop() {
        walkTimer = 0;
        stepState = 1;
        setIdleSprite();
        frozen = true; // The alien stays fully visible meanwhile, and the blink carries on afterwards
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

    // The alien's actual body at its current position, without the transparent padding
    public Rectangle2D getBodyBounds() {
        return bodyAt(x, y);
    }

    // Builds the alien's body rectangle as if it were standing at (px, py)
    private Rectangle2D bodyAt(double px, double py) {
        return new Rectangle2D(px + padLeft, py + padTop,
                spriteWidth - padLeft - padRight,
                spriteHeight - padTop - padBottom);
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

    // Health helper methods
    public int getHearts() { return hearts; } // How many hearts the player has left
    public int getMaxHearts() { return MAX_HEARTS; } // How many hearts the player starts with
    public boolean isDead() { return hearts <= 0; } // True when every heart is gone

    // Takes away one heart and makes the alien blink for a moment
    // Any level can call this: wrong bin, wrong medicine, stepping on oil...
    public void loseHeart() {
        if (hearts > 0) {
            hearts--;
        }
        hurtFrames = HURT_FRAMES;
    }

    // True for a short time after losing a heart (HURT_FRAMES): the level doesn't let puddles take another heart meanwhile
    // (the alien blinks during this time, so you can see it is protected)
    public boolean isProtected() {
        return hurtFrames > 0;
    }

    // Gives back one heart (never above the maximum), for a pick-up that heals
    public void gainHeart() {
        if (hearts < MAX_HEARTS) {
            hearts++;
        }
    }

    // Full hearts again (used when a level starts)
    public void resetHearts() {
        hearts = MAX_HEARTS;
        hurtFrames = 0;
    }

    // Inventory helper methods
    public boolean isHolding() { return heldItem != null; } // Checks if the player is holding something
    public Item getHeldItem() { return heldItem; } // Returns held item
    public void pickUp(Item item) { heldItem = item; item.pickUp(); } // Used to pick up items, updates heldItem
    public void clearHeldItem() { heldItem = null; } // To remove held item from player

    // Creating a "draw" method to render our player
    public void draw(GraphicsContext gc) {
        // While hurt, skip drawing every few frames so the alien blinks
        // (not while the game is paused or a dialogue is open: then the alien must always be visible)
        if (hurtFrames > 0 && !frozen && (hurtFrames / 5) % 2 == 0) {
            return;
        }
        gc.drawImage(currentSprite, x, y, spriteWidth, spriteHeight);
    }
}
