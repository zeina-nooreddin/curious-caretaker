package curiouscaretaker.entities;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 *
 * @author Zeina Noor Eddin
 */

// A patient lying in a hospital bed. It is a DropZone that accepts one supply (its "need")
//  1. At their own time they call for help: they glow green (just the patient, not the bed)
//     (patients call at different times, so several of them can be waiting at once)
//  2. The player talks to them (J): the glow stops and a timer bar appears above them
//  3. The player brings the right supply (J): the patient is healed and shows the healed picture
//  4. If the timer runs out first, the patient turns grey and the player loses a heart
// There is no timer before talking: a calling patient waits (glowing) until the player gets to them
// The DropZone box is the bed; the patient is drawn on top of it
public class Patient extends DropZone {

    // How long the player has to bring the right supply after talking to them
    // CHANGE THIS to make the level easier (bigger) or harder (smaller)
    public static final double TREAT_SECONDS = 25;

    // The glow around a patient who is calling for help
    private static final Color GLOW = Color.rgb(168, 230, 29);
    private static final double GLOW_SIZE = 16;     // How far the glow reaches (at its biggest)
    private static final double GLOW_SPREAD = 0.6;  // How solid the glow is near the patient (0 to 1)
    private static final double GLOW_SPEED = 0.12;  // How fast it pulses

    // The timer bar above a patient (no bubble, to keep it small)
    // The dialogue says what they need; the small icon next to the bar is a reminder (set to false to hide it)
    private static final boolean SHOW_NEED_ICON = true;
    private static final double BAR_WIDTH = 36;
    private static final double BAR_HEIGHT = 5;
    private static final double NEED_ICON_SIZE = 36;  // The icon of what they need, next to the bar
    private static final double ICON_GAP = 4;         // Space between the icon and the bar
    private static final Color BAR_OUTLINE = Color.rgb(40, 44, 60);
    private static final Color BAR_BACK = Color.rgb(90, 96, 115);

    private static final double PERSON_WIDTH = 84;  // How wide the patient is drawn on the bed
    private static final double PERSON_INSET = 4;   // Space between the pillow end of the bed and the patient
    private static final double PERSON_RAISE = 14;  // How far the patient's picture starts above the bed
    private static final double PERSON_TILT = 14;   // Degrees the picture is turned, so they lie flatter on the bed

    private final Image bed;
    private final Image sick;
    private final Image healed;
    private final Image needIcon;   // Shown in the bubble once the player has talked to them
    private final boolean mirrored; // Beds on the right wall face the other way

    private double callIn;          // Seconds until they start calling for help
    private boolean asked = false;  // Has the player talked to them yet?
    private boolean failed = false; // Did the timer run out?
    private double treatLeft = TREAT_SECONDS; // Time left to bring the supply (only counts after talking)
    private int glowTimer = 0;                // Counts frames, for the pulsing glow

    // callAt = how many seconds after the level starts this patient calls for help
    public Patient(double x, double y, double width, double height, String need,
                   Image bed, Image sick, Image healed, Image needIcon, boolean mirrored, double callAt) {
        super(x, y, width, height, need, "Patient", 1);
        this.callIn = callAt;
        this.bed = bed;
        this.sick = sick;
        this.healed = healed;
        this.needIcon = needIcon;
        this.mirrored = mirrored;
    }

    // ---- State ----

    public String getNeed() { return getAcceptedType(); }
    public Image getDialoguePortrait() { return isHealed() ? healed : sick; }
    public boolean isAsked() { return asked; }
    public boolean isFailed() { return failed; }
    public boolean isHealed() { return super.isComplete(); } // DropZone: the one supply was delivered

    // True once they have started calling for help (and are still waiting)
    public boolean isCalling() {
        return callIn <= 0 && !isComplete();
    }

    // The player talked to them: their bubble now shows what they need
    public void ask() {
        if (isCalling()) {
            asked = true;
        }
    }

    // Overrides DropZone: a patient is "done" when healed OR when the timer ran out,
    // so the level can still be finished after losing a patient
    @Override
    public boolean isComplete() {
        return isHealed() || failed;
    }

    // Overrides DropZone: only accepts the supply after the player has talked to them
    @Override
    public boolean accepts(Item item) {
        return asked && super.accepts(item);
    }

    // Counts down: first until they call for help, then their waiting time
    // Returns true on the one frame the waiting time runs out
    public boolean tick(double seconds) {
        if (isComplete()) {
            return false;
        }
        if (callIn > 0) {
            callIn -= seconds; // Still resting
            return false;
        }
        // Calling but not talked to yet: they just wait (and glow). The timer only runs after talking
        if (!asked) {
            return false;
        }
        treatLeft -= seconds;
        if (treatLeft <= 0) {
            treatLeft = 0;
            failed = true;
            return true;
        }
        return false;
    }

    // ---- Where things are drawn ----

    // The patient's picture (left side of the bed, or right side when mirrored)
    private double personX() {
        Rectangle2D b = getBounds();
        return mirrored ? b.getMaxX() - PERSON_INSET - PERSON_WIDTH : b.getMinX() + PERSON_INSET;
    }

    private double personY() {
        return getBounds().getMinY() - PERSON_RAISE;
    }

    // The area around the patient's head (the "[J] Talk" hint goes above it)
    public Rectangle2D getHeadBounds() {
        double headWidth = 30;
        double x = mirrored ? personX() + PERSON_WIDTH - headWidth : personX();
        return new Rectangle2D(x, personY(), headWidth, 20);
    }

    // ---- Drawing ----

    // Overrides DropZone's draw: the bed, then the patient on it (greyed out if we lost them)
    @Override
    public void draw(GraphicsContext gc) {
        Rectangle2D b = getBounds();
        gc.save();

        if (failed) {
            gc.setEffect(new ColorAdjust(0, -1, -0.25, 0)); // No colour and a bit darker (bed and patient)
        }

        gc.drawImage(bed, b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());

        if (isCalling() && !asked) {
            // Calling for help: a soft glow that pulses, so the player notices them
            // It is set AFTER the bed is drawn, so only the patient glows, not the bed
            glowTimer++;
            double pulse = (Math.sin(glowTimer * GLOW_SPEED) + 1) / 2; // Goes smoothly between 0 and 1
            DropShadow glow = new DropShadow(BlurType.GAUSSIAN, GLOW, GLOW_SIZE * (0.5 + 0.5 * pulse), GLOW_SPREAD, 0, 0);
            gc.setEffect(glow);
        }

        // The patient: turned a little so they lie flatter, and flipped on the right-wall beds
        // (move the origin to the middle of the picture, flip/turn around that point, then draw it centred)
        Image person = isHealed() ? healed : sick;
        double personHeight = PERSON_WIDTH * person.getHeight() / person.getWidth();
        gc.translate(personX() + PERSON_WIDTH / 2, personY() + personHeight / 2);
        if (mirrored) {
            gc.scale(-1, 1); // Flip left-right (the turn below is flipped with it, which is what we want)
        }
        gc.rotate(-PERSON_TILT); // Negative = anticlockwise: lowers the head onto the pillow
        gc.drawImage(person, -PERSON_WIDTH / 2, -personHeight / 2, PERSON_WIDTH, personHeight);

        gc.restore();
    }

    // The timer bar above a patient the player has talked to (with a small icon of what they need)
    public void drawTimer(GraphicsContext gc) {
        if (!asked || isComplete()) {
            return;
        }
        double progress = treatLeft / TREAT_SECONDS;
        double totalWidth = BAR_WIDTH + (SHOW_NEED_ICON ? NEED_ICON_SIZE + ICON_GAP : 0);
        double x = personX() + PERSON_WIDTH / 2 - totalWidth / 2;
        // The bar's middle line; the icon is centred on it. Kept low enough that the icon stays inside the level
        double y = Math.max(NEED_ICON_SIZE / 2 + 2, personY() - 10);

        gc.save();
        if (SHOW_NEED_ICON) {
            gc.drawImage(needIcon, x, y + BAR_HEIGHT / 2 - NEED_ICON_SIZE / 2, NEED_ICON_SIZE, NEED_ICON_SIZE);
            x += NEED_ICON_SIZE + ICON_GAP;
        }
        gc.setFill(BAR_OUTLINE);
        gc.fillRect(x - 1, y - 1, BAR_WIDTH + 2, BAR_HEIGHT + 2);
        gc.setFill(BAR_BACK);
        gc.fillRect(x, y, BAR_WIDTH, BAR_HEIGHT);
        gc.setFill(barColour(progress));
        gc.fillRect(x, y, BAR_WIDTH * progress, BAR_HEIGHT);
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
