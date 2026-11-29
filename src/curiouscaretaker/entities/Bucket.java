package curiouscaretaker.entities;

import curiouscaretaker.ui.Hud;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 *
 * @author Zeina Noor Eddin
 */

// The watering bucket in the garden level
// The alien carries it over their head for the whole level: it is either empty or full of water
// It extends Collectable, so Level already knows how to draw it above the player's head (drawHeld)
public class Bucket extends Collectable {

    private final Image fullSprite; // The picture with water in it (the empty picture is the normal Item picture)
    private boolean full = false;

    // displayWidth = how wide the bucket is drawn above the head (the height follows the picture)
    public Bucket(String emptyPath, String fullPath, double displayWidth) {
        super("bucket", emptyPath, 0, 0, displayWidth); // It never lies on the floor, so its position doesn't matter

        // Loaded at the same size as the empty picture (SHARPNESS times bigger, like every Item)
        Rectangle2D size = getBounds();
        fullSprite = new Image(getClass().getResource(fullPath).toExternalForm(),
                size.getWidth() * Hud.SHARPNESS, size.getHeight() * Hud.SHARPNESS, false, true);
    }

    public boolean isFull() { return full; }
    public void fill() { full = true; }   // At the well
    public void empty() { full = false; } // After watering a plant

    // Overrides Collectable's drawHeld: shows the full picture when there is water in it
    @Override
    public void drawHeld(GraphicsContext gc, double drawX, double drawY) {
        if (full) {
            Rectangle2D size = getBounds();
            gc.drawImage(fullSprite, drawX, drawY, size.getWidth(), size.getHeight());
        } else {
            super.drawHeld(gc, drawX, drawY); // The empty picture
        }
    }
}
