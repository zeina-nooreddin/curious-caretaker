package curiouscaretaker.level;

import curiouscaretaker.core.InputHandler;
import curiouscaretaker.entities.Player;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Final scene: speech, portal opening, alien entering, then the portal closing.
public class SpaceLevel extends Level {

    // Each timer controls one step: portal appears, alien travels and fades, portal closes.
    private static final double OPEN_SECONDS = 1.2;   // The portal grows open (the alien keeps floating meanwhile)
    private static final double MOVE_SECONDS = 1.8;   // The alien glides over to the portal, shrinking and fading as it goes in
    private static final double HOLD_SECONDS = 0.4;   // The empty portal stays open for a moment
    private static final double CLOSE_SECONDS = 0.8;  // The portal shrinks shut
    private static final double END_SECONDS = OPEN_SECONDS + MOVE_SECONDS
            + HOLD_SECONDS + CLOSE_SECONDS;

    // The floating of the alien (the same in the speech and during the ending)
    private static final double BOB_HEIGHT = 8;       // How far the alien floats up and down, in pixels
    private static final double BOB_SECONDS = 2.5;    // How long one full float (up, down, and back up) takes

    private static final double PORTAL_HEIGHT = 180;  // How tall the portal is drawn when fully open
    private static final double PORTAL_X = WIDTH / 2 + 120;

    // The dark inside of the portal picture sits about 14 pixels LOWER than the middle of the picture,
    // so the picture is raised by that much. The alien flies to the middle of the level's height,
    // which is then exactly the middle of the dark part (so it is fully inside, not touching the glowing edge)
    // Raise it more for a higher portal, lower the number for a lower one
    private static final double PORTAL_RAISE = 14;
    private static final double PORTAL_Y = HEIGHT / 2 - PORTAL_RAISE; // Where the middle of the PICTURE is
    private static final double ALIEN_END_Y = HEIGHT / 2;             // Where the middle of the ALIEN ends up

    // Load the galaxy portal once so each animation frame can reuse the same image.
    private final Image portal = new Image(getClass().getResource(
            "/curiouscaretaker/levelSprites/space/portal.png").toExternalForm());
    private Player player;
    private double centreX, centreY;
    private long startNanos;
    private double floatSeconds;   // How long the alien has been floating, so the float carries on smoothly in the ending
    private boolean endingStarted;
    private double endingSeconds;

    public SpaceLevel(String backgroundPath) {
        super(backgroundPath);
    }

    @Override
    public void start(Player player) {
        super.start(player);
        this.player = player;
        endingStarted = false;
        endingSeconds = 0;
        floatSeconds = 0;
        startNanos = System.nanoTime();

        // Centre the visible alien (not the whole picture, which has empty space around the alien)
        Rectangle2D body = player.getBodyBounds();
        centreX = (WIDTH - body.getWidth()) / 2 - (body.getMinX() - player.getX());
        centreY = (HEIGHT - body.getHeight()) / 2 - (body.getMinY() - player.getY());
        player.setPosition(centreX, centreY);
    }

    @Override
    public void update(Player player, InputHandler input) {
        // The ending moves the alien automatically; normal controls stay disabled.
    }

    // Main calls this after the final speech; later game frames must not restart the ending.
    public void finish() {
    // Keep the alien's current position so the change from floating to travel feels continuous.
        endingStarted = true;
    }

    @Override
    public void addTime(double seconds) {
        super.addTime(seconds);
    // Main stops adding time during dialogue and pause screens, so this animation pauses too.
        if (endingStarted && !isComplete()) {
            endingSeconds = Math.min(END_SECONDS, endingSeconds + Math.max(0, seconds));
        }
    }

    @Override
    public boolean isComplete() {
        return endingStarted && endingSeconds >= END_SECONDS;
    }

    // Turn elapsed seconds into progress from 0 (not started) to 1 (finished).
    private double progress(double elapsed, double duration) {
        return Math.max(0, Math.min(1, elapsed / duration));
    }

    // Makes a 0-to-1 value start and stop gently instead of at full speed (still 0 at 0 and 1 at 1)
    // Without it the alien would jerk into motion and stop dead, which looks wonky
    private double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    // How far up or down the floating alien is at this moment (a sine wave goes smoothly up and down)
    private double bobAt(double seconds) {
        return Math.sin(seconds * 2 * Math.PI / BOB_SECONDS) * BOB_HEIGHT;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.drawImage(getBackground(), 0, 0, WIDTH, HEIGHT);
        if (player == null || isComplete()) return;

        // Keep the alien gently floating in space while the final conversation plays.
        if (!endingStarted) {
            floatSeconds = (System.nanoTime() - startNanos) / 1e9;
            player.setPosition(centreX, centreY + bobAt(floatSeconds));
            player.draw(gc);
            return;
        }

        // How far along each part of the ending is (0 to 1)
        double opening = smooth(progress(endingSeconds, OPEN_SECONDS));
        double glide = progress(endingSeconds - OPEN_SECONDS, MOVE_SECONDS);
        double moving = smooth(glide);                       // Where the alien is on its way to the portal
        double entering = smooth(progress(glide - 0.4, 0.6)); // The last part of the glide: the alien shrinks and fades
        double closing = smooth(progress(endingSeconds - OPEN_SECONDS - MOVE_SECONDS
                - HOLD_SECONDS, CLOSE_SECONDS));

        // Draw the portal behind the alien. Keep the image's original proportions.
        double portalSize = opening * (1 - closing);
        double height = PORTAL_HEIGHT * portalSize;
        double width = height * portal.getWidth() / portal.getHeight();
        gc.save();
        gc.setGlobalAlpha(portalSize);
        gc.drawImage(portal, PORTAL_X - width / 2, PORTAL_Y - height / 2, width, height);
        gc.restore();

        // Continue the float during the trip so the alien does not suddenly freeze.
        // the closer the alien is to the portal, so it settles down smoothly instead of freezing in place
        double bob = bobAt(floatSeconds + endingSeconds) * (1 - moving);

        // Where the middle of the alien is when it floats in place
        player.setPosition(centreX, centreY);
        Rectangle2D body = player.getBodyBounds();
        double bodyX = body.getMinX() + body.getWidth() / 2;
        double bodyY = body.getMinY() + body.getHeight() / 2;

        // Glide from there to the middle of the portal's dark part
        double x = centreX + (PORTAL_X - bodyX) * moving;
        double y = centreY + (ALIEN_END_Y - bodyY) * moving + bob;
        player.setPosition(x, y);

        // Shrink (to half size) and fade out around the middle of the alien, as if it flies into the portal
        double alpha = 1 - entering;
        if (alpha > 0) {
            double scale = 1 - 0.5 * entering;
            double pivotX = bodyX + (x - centreX);
            double pivotY = bodyY + (y - centreY);
            gc.save();
            gc.translate(pivotX, pivotY);
            gc.scale(scale, scale);
            gc.translate(-pivotX, -pivotY);
            gc.setGlobalAlpha(alpha);
            player.draw(gc);
            gc.restore();
        }
    }
}
