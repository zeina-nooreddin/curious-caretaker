package curiouscaretaker.ui;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 *
 * @author Zeina Noor Eddin
 */

// The game-style key hint shown above things you can use:  [J] Pick up,  [J] Fill,  [J] Water ...
// Every level uses this one method, so all the hints look the same
public class KeyPrompt {

    private static final double FONT_SIZE = 7;   // Pixel font: every letter is this many pixels wide
    private static final double KEY_SIZE = 11;   // The white "J" key square
    private static final double PAD_X = 4;       // Space left/right inside the box
    private static final double PAD_Y = 3;       // Space above/below inside the box
    private static final double GAP = 8;         // Space between the box and the thing it hangs over
    private static final double TOP_LIMIT = 2;   // Never drawn higher than this (keeps it inside the level)

    // Draws "[J] text" centred above the given box (level coordinates)
    public static void draw(GraphicsContext gc, String text, Rectangle2D over) {
        double boxY = Math.max(TOP_LIMIT, over.getMinY() - boxHeight() - GAP);
        drawAt(gc, text, over.getMinX() + over.getWidth() / 2, boxY);
    }

    // Same hint, but centred BELOW the given box
    // (used when something else, like a speech bubble, already sits above it)
    public static void drawBelow(GraphicsContext gc, String text, Rectangle2D under) {
        drawAt(gc, text, under.getMinX() + under.getWidth() / 2, under.getMaxY() + GAP);
    }

    private static double boxHeight() {
        return KEY_SIZE + PAD_Y * 2;
    }

    // Draws the hint with its top edge at boxY, centred on centerX
    private static void drawAt(GraphicsContext gc, String text, double centerX, double boxY) {
        // Box size: padding + key + gap + text + padding
        double textWidth = text.length() * FONT_SIZE;
        double boxWidth = PAD_X + KEY_SIZE + PAD_X + textWidth + PAD_X;
        double boxX = centerX - boxWidth / 2;

        double keyX = boxX + PAD_X;
        double keyY = boxY + PAD_Y;
        double textBaseline = keyY + KEY_SIZE - 2;

        gc.save();
        gc.setFont(Font.font("Press Start 2P", FONT_SIZE));

        // Dark see-through rounded box
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRoundRect(boxX, boxY, boxWidth, boxHeight(), 6, 6);

        // White key cap with a dark "J"
        gc.setFill(Color.WHITE);
        gc.fillRoundRect(keyX, keyY, KEY_SIZE, KEY_SIZE, 3, 3);
        gc.setFill(Color.rgb(20, 24, 36));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("J", keyX + KEY_SIZE / 2 + 0.5, textBaseline);

        // White label next to the key
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(text, keyX + KEY_SIZE + PAD_X, textBaseline);

        gc.restore();
    }
}
