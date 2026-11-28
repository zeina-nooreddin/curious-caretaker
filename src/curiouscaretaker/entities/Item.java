package curiouscaretaker.entities;

import curiouscaretaker.ui.Hud;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

// This is the blueprint for anything the player can pick up
// Position is in level-local coordinates (0,0 = the level's top-left corner)

public class Item {

    private String id; // Stores what the item is
    private double x, y; // Stores its position inside the level
    private double width, height; // Stores the item's width and height

    private Image sprite; // The item's image (null while we only have a placeholder)
    private Color placeholder; // PLACEHOLDER CODE: creates a colored box drawn when there is no image yet

    private static final double REACH = 10; // How many pixels away the player can still grab it

    private boolean pickedUp = false; // Checks if the item has been picked up
    private boolean delivered = false; // Checks if the item was dropped in a drop zone

    // Item constructor: takes the id name, image path, and x, y coordinates
    public Item(String id, String imagePath, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.sprite = new Image(getClass().getResource(imagePath).toExternalForm());
        this.width = sprite.getWidth();
        this.height = sprite.getHeight();
    }

    // Same, but you choose how wide the item is DRAWN (the height follows the picture's shape)
    // Use this with a big, detailed PNG: it is loaded at twice the size it is drawn,
    // so it stays sharp on Retina screens (see Hud.SHARPNESS)
    public Item(String id, String imagePath, double x, double y, double displayWidth) {
        this.id = id;
        this.x = x;
        this.y = y;

        String url = getClass().getResource(imagePath).toExternalForm();
        Image original = new Image(url); // Only used to learn the picture's shape
        this.width = displayWidth;
        this.height = displayWidth * original.getHeight() / original.getWidth();

        // Smoothing on (the last "true"), because we shrink a big picture down
        this.sprite = new Image(url, width * Hud.SHARPNESS, height * Hud.SHARPNESS, false, true);
    }

    // PLACEHOLDER CONSTRUCTOR FOR IF THE IMAGE IS NOT YET READY
    // Creates a colorful box instead
    public Item(String id, double x, double y, double width, double height, Color placeholder) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.placeholder = placeholder;
    }
    // END OF PLACEHOLDER CODE

    // Draws the item, unless the player is carrying it
    public void draw(GraphicsContext gc) {
        if (pickedUp) return;

        if (sprite != null) {
            gc.drawImage(sprite, x, y, width, height); // Drawn at width x height (the picture's own size unless chosen)
        } else { // PLACEHOLDER CODE AGAIN
            gc.setFill(placeholder);
            gc.fillRect(x, y, width, height);
        }
    }

    // Hitbox for collision checks
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    // Creating a reach bound so the player can pick it up while standing next to it
    public Rectangle2D getReachBounds() {
        return new Rectangle2D(x - REACH, y - REACH, width + REACH * 2, height + REACH * 2);
    }

    // True if the player is close enough to grab it and it is still on the ground
    public boolean isTouching(Player player) {
        return !pickedUp && player.getBodyBounds().intersects(getReachBounds());
    }

    // Called when the player picks it up: hides it and returns the ID
    // Used so the player can store it (player.pickUp(item.pickUp()))
    public String pickUp() {
        pickedUp = true;
        return id;
    }

    // Called by a drop zone when it accepts the item
    public void deliver() {
        delivered = true;
        pickedUp = true; // We keep it true so its hidden and un-grabbable
    }

    // Puts the item back on the floor where it started
    // Used when the player puts it in the wrong zone (the position never changes, so it reappears in its original spot)
    public void returnToStart() {
        pickedUp = false;
        delivered = false;
    }

    // The item's picture (Collectable uses it to draw the file above the player's head)
    public Image getSprite() { return sprite; }

    // Getter & helper methods
    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isPickedUp() { return pickedUp; }
    public boolean isDelivered() { return delivered; }

}
