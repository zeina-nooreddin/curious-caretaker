package curiouscaretaker.entities;

import curiouscaretaker.ui.KeyPrompt;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

// Something the player can pick up and carry to a DropZone
// (cyber: data files, garden: water/waste, ward: medical supplies)
// All the pick-up behavior is inherited from Item
// This class adds: a small bounce so players notice it, a "J Pick up" hint,
// and a way to draw itself above the player's head while it is being carried
public class Collectable extends Item {

    private static final double BOUNCE_HEIGHT = 3;    // How many pixels it moves up and down
    private static final double BOUNCE_SPEED = 0.1;   // How fast it bounces (bigger = faster)

    // The text of the pick-up hint (KeyPrompt draws it as  [J] Pick up)
    private static final String PROMPT_TEXT = "Pick up";

    private int bounceTimer = 0;        // Counts frames, used to calculate the bounce
    private boolean showPrompt = false; // True when the player can pick it up right now

    public Collectable(String id, String imagePath, double x, double y) {
        super(id, imagePath, x, y); // Item's constructor does all the work
    }

    // Same, but you choose how wide the picture is drawn (use this with a big, detailed PNG)
    public Collectable(String id, String imagePath, double x, double y, double displayWidth) {
        super(id, imagePath, x, y, displayWidth);
    }

    // Draws the file at any position (used by Level while the player carries it)
    public void drawHeld(GraphicsContext gc, double drawX, double drawY) {
        // Item hides its picture once it is picked up, so we draw the same picture ourselves here
        Rectangle2D size = getBounds();
        gc.drawImage(getSprite(), drawX, drawY, size.getWidth(), size.getHeight());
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
    // The drawing itself lives in KeyPrompt, so every hint in the game looks the same
    public void drawPrompt(GraphicsContext gc) {
        if (!showPrompt || isPickedUp()) {
            return; // Nothing to show
        }
        KeyPrompt.draw(gc, PROMPT_TEXT, getBounds());
    }
}
