package curiouscaretaker.entities;

import curiouscaretaker.ui.Hud;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Something the player can pick up and carry to a DropZone
// (cyber: data files, garden: the watering bucket, ward: medical supplies)
// All the pick-up behavior is inherited from Item
// This class adds: a small bounce so players notice it, a "J Pick up" hint,
// a way to draw itself above the player's head while it is being carried,
// and (for the garden's bucket) an optional second picture for when it is full
public class Collectable extends Item {

    private static final double BOUNCE_HEIGHT = 3;    // How many pixels it moves up and down
    private static final double BOUNCE_SPEED = 0.1;   // How fast it bounces (bigger = faster)

    // The text of the pick-up hint (Hud.drawKeyPrompt draws it as  [J] Pick up)
    private static final String PROMPT_TEXT = "Pick up";

    private int bounceTimer = 0;        // Counts frames, used to calculate the bounce
    private boolean showPrompt = false; // True when the player can pick it up right now

    private Image fullSprite = null;    // Optional second picture, shown while carried and full (null = this collectable has none)
    private boolean full = false;       // Is it full right now? (only matters if it has a full picture)

    public Collectable(String id, String imagePath, double x, double y) {
        super(id, imagePath, x, y); // Item's constructor does all the work
    }

    // Same, but you choose how wide the picture is drawn (use this with a big, detailed PNG)
    public Collectable(String id, String imagePath, double x, double y, double displayWidth) {
        super(id, imagePath, x, y, displayWidth);
    }

    // ---- Empty / full (the garden's bucket) ----

    // Gives this collectable a second picture for when it is full (the bucket with water in it)
    // It is drawn at the same size as the normal picture, and loaded SHARPNESS times bigger like every Item
    public void setFullPicture(String imagePath) {
        Rectangle2D size = getBounds();
        fullSprite = new Image(getClass().getResource(imagePath).toExternalForm(),
                size.getWidth() * Hud.SHARPNESS, size.getHeight() * Hud.SHARPNESS, false, true);
    }

    public boolean isFull() { return full; }
    public void setFull(boolean full) { this.full = full; } // true at the well, false after watering a plant

    // ---- Drawing ----

    // Draws the file at any position (used by Level while the player carries it)
    // Shows the full picture instead when it is full (and has one)
    public void drawHeld(GraphicsContext gc, double drawX, double drawY) {
        // Item hides its picture once it is picked up, so we draw the picture ourselves here
        Rectangle2D size = getBounds();
        Image picture = (full && fullSprite != null) ? fullSprite : getSprite();
        gc.drawImage(picture, drawX, drawY, size.getWidth(), size.getHeight());
    }

    // Level turns the pick-up hint on and off
    public void setShowPrompt(boolean showPrompt) {
        this.showPrompt = showPrompt;
    }

    // Overrides Item's draw: same picture, but moved up and down a little every frame
    // The "J Pick up" hint is NOT drawn here: Level calls drawPrompt() last,
    // so nothing (furniture, the player) can cover it
    @Override
    public void draw(GraphicsContext gc) {
        if (isPickedUp()) {
            return; // Carried or delivered: nothing to draw
        }

        // Math.sin goes smoothly between -1 and 1, so the offset goes between -3 and 3 pixels
        bounceTimer++;
        double offset = Math.sin(bounceTimer * BOUNCE_SPEED) * BOUNCE_HEIGHT;

        gc.save();
        gc.translate(0, offset); // Shift only the drawing, the real position never changes
        super.draw(gc);          // Let Item draw the picture as usual
        gc.restore();
    }

    // Draws a game-style hint above the item:  [J] Pick up
    // Level calls this after everything else is drawn, so it is always on top
    // The drawing itself lives in Hud, so every hint in the game looks the same
    public void drawPrompt(GraphicsContext gc) {
        if (!showPrompt || isPickedUp()) {
            return; // Nothing to show
        }
        Hud.drawKeyPrompt(gc, PROMPT_TEXT, getBounds());
    }
}
