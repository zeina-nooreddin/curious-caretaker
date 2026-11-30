package curiouscaretaker.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 *
 * @author Zeina Noor Eddin
 */

// A speech bubble (uiSprites/speechBubble.png) with an icon inside, its tail pointing down
// Used for the supply bubbles on the ward stations, and for what a patient needs
// It can also show a timer bar under the icon (green -> orange -> red as it runs out)
public class SpeechBubble {

    private static final String PICTURE = "/curiouscaretaker/uiSprites/speechBubble.png";

    private static final double WIDTH = 44;           // How wide a plain bubble is drawn
    private static final double WIDTH_WITH_BAR = 48;  // A bit wider when it has a timer bar, so both fit
    private static final double ICON = 0.45;          // The icon is this fraction of the bubble's width

    // Where things sit inside the picture, as a fraction of its height (measured on speechBubble.png)
    private static final double ICON_CENTRE = 0.42;          // Middle of the white area
    private static final double ICON_CENTRE_WITH_BAR = 0.36; // Moved up a little to make room for the bar
    private static final double BAR_TOP = 0.60;
    private static final double BAR_WIDTH = 0.5;            // Fraction of the bubble's width
    private static final double BAR_HEIGHT = 4;

    private static final Color BAR_BACK = Color.rgb(60, 64, 80);

    private static Image picture; // Loaded the first time a bubble is drawn

    private static Image picture() {
        if (picture == null) {
            // Loaded bigger than it is drawn (smoothing on), so it stays sharp (see Hud.SHARPNESS)
            picture = new Image(SpeechBubble.class.getResource(PICTURE).toExternalForm(),
                    WIDTH_WITH_BAR * Hud.SHARPNESS, 0, true, true);
        }
        return picture;
    }

    private static double width(boolean withBar) {
        return withBar ? WIDTH_WITH_BAR : WIDTH;
    }

    // How tall a bubble is from its top to the tip of its tail (so callers can keep it inside the level)
    public static double heightWithTail(boolean withBar) {
        Image p = picture();
        return width(withBar) * p.getHeight() / p.getWidth();
    }

    // Draws a bubble with an icon inside, whose tail tip is at (centerX, tipY)
    // progress: how much of the timer is left, from 1 (full) to 0 (empty); use -1 for no timer bar
    public static void draw(GraphicsContext gc, Image icon, double centerX, double tipY, double progress) {
        boolean withBar = progress >= 0;
        double width = width(withBar);
        double height = heightWithTail(withBar);
        double left = centerX - width / 2;
        double top = tipY - height;

        gc.save();

        // The bubble picture (its tail tip is at the bottom middle)
        gc.drawImage(picture(), left, top, width, height);

        // The icon, centred in the white part
        double iconSize = width * ICON;
        double iconCentreY = top + height * (withBar ? ICON_CENTRE_WITH_BAR : ICON_CENTRE);
        gc.drawImage(icon, centerX - iconSize / 2, iconCentreY - iconSize / 2, iconSize, iconSize);

        // The timer bar under the icon
        if (withBar) {
            double barWidth = width * BAR_WIDTH;
            double barX = centerX - barWidth / 2;
            double barY = top + height * BAR_TOP;
            gc.setFill(BAR_BACK);
            gc.fillRect(barX, barY, barWidth, BAR_HEIGHT);
            gc.setFill(barColour(progress));
            gc.fillRect(barX, barY, barWidth * Math.max(0, Math.min(1, progress)), BAR_HEIGHT);
        }

        gc.restore();
    }

    // Green while there is plenty of time, orange when it gets low, red at the end
    private static Color barColour(double progress) {
        if (progress > 0.5) {
            return Color.rgb(90, 200, 90);
        }
        if (progress > 0.25) {
            return Color.rgb(240, 170, 40);
        }
        return Color.rgb(230, 70, 60);
    }
}
