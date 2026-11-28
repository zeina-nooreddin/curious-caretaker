package curiouscaretaker.entities;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

// Something the player can pick up and carry to a DropZone
// (cyber: data files, garden: water/waste, ward: medical supplies)
// All the pick-up behavior is inherited from Item
// This class adds: a small bounce so players notice it, a "J Pick up" hint,
// and a way to draw itself above the player's head while it is being carried
public class Collectable extends Item {

    private static final double BOUNCE_HEIGHT = 3;    // How many pixels it moves up and down
    private static final double BOUNCE_SPEED = 0.1;   // How fast it bounces (bigger = faster)

    // Pick-up hint: a key cap with "J" followed by this text, on a dark rounded box
    private static final String PROMPT_TEXT = "Pick up";
    private static final double FONT_SIZE = 7;   // Pixel font: every letter is this many pixels wide
    private static final double KEY_SIZE = 11;   // The white "J" key square
    private static final double PAD_X = 4;       // Space left/right inside the box
    private static final double PAD_Y = 3;       // Space above/below inside the box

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
    public void drawPrompt(GraphicsContext gc) {
        if (!showPrompt || isPickedUp()) {
            return; // Nothing to show
        }

        Rectangle2D bounds = getBounds();

        // Box size: padding + key + gap + text + padding
        double textWidth = PROMPT_TEXT.length() * FONT_SIZE;
        double boxWidth = PAD_X + KEY_SIZE + PAD_X + textWidth + PAD_X;
        double boxHeight = KEY_SIZE + PAD_Y * 2;
        double boxX = bounds.getMinX() + bounds.getWidth() / 2 - boxWidth / 2;
        double boxY = bounds.getMinY() - boxHeight - 8;

        double keyX = boxX + PAD_X;
        double keyY = boxY + PAD_Y;
        double textBaseline = keyY + KEY_SIZE - 2;

        gc.save();
        gc.setFont(Font.font("Press Start 2P", FONT_SIZE));

        // Dark see-through rounded box
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 6, 6);

        // White key cap with a dark "J"
        gc.setFill(Color.WHITE);
        gc.fillRoundRect(keyX, keyY, KEY_SIZE, KEY_SIZE, 3, 3);
        gc.setFill(Color.rgb(20, 24, 36));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("J", keyX + KEY_SIZE / 2 + 0.5, textBaseline);

        // White label next to the key
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(PROMPT_TEXT, keyX + KEY_SIZE + PAD_X, textBaseline);

        gc.restore();
    }
}