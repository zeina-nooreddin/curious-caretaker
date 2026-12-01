package curiouscaretaker.level;

import curiouscaretaker.core.InputHandler;
import curiouscaretaker.entities.Player;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Final scene: speech, portal opening, alien entering, then the portal closing.
public class SpaceLevel extends Level {
    private static final double OPEN_SECONDS = 1.2;
    private static final double MOVE_SECONDS = 1.0;
    private static final double ALIEN_FADE_SECONDS = 1.2;
    private static final double CLOSE_SECONDS = 0.8;
    private static final double END_SECONDS = OPEN_SECONDS + MOVE_SECONDS
            + ALIEN_FADE_SECONDS + CLOSE_SECONDS;
    private static final double PORTAL_X = WIDTH / 2 + 120;
    private static final double PORTAL_Y = HEIGHT / 2;

    private final Image portal = new Image(getClass().getResource(
            "/curiouscaretaker/levelSprites/space/portal.png").toExternalForm());
    private Player player;
    private double centreX, centreY;
    private long startNanos;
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
        startNanos = System.nanoTime();
        Rectangle2D body = player.getBodyBounds();
        centreX = (WIDTH - body.getWidth()) / 2 - (body.getMinX() - player.getX());
        centreY = (HEIGHT - body.getHeight()) / 2 - (body.getMinY() - player.getY());
        player.setPosition(centreX, centreY);
    }

    @Override
    public void update(Player player, InputHandler input) {
        // The ending moves the alien automatically; normal controls stay disabled.
    }

    // Main calls this after the final speech. Repeated calls must not reset it.
    public void finish() {
        if (!endingStarted) {
            endingStarted = true;
            centreY = player.getY(); // Keep the last floating position, avoiding a jump.
        }
    }

    @Override
    public void addTime(double seconds) {
        super.addTime(seconds);
        // Main does not call addTime during dialogue or pause, so this pauses too.
        if (endingStarted && !isComplete()) {
            endingSeconds = Math.min(END_SECONDS, endingSeconds + Math.max(0, seconds));
        }
    }

    @Override
    public boolean isComplete() {
        return endingStarted && endingSeconds >= END_SECONDS;
    }

    private double progress(double elapsed, double duration) {
        return Math.max(0, Math.min(1, elapsed / duration));
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.drawImage(getBackground(), 0, 0, WIDTH, HEIGHT);
        if (player == null || isComplete()) return;
        if (!endingStarted) {
            double seconds = (System.nanoTime() - startNanos) / 1e9;
            player.setPosition(centreX, centreY + Math.sin(seconds * 2 * Math.PI / 2.5) * 8);
            player.draw(gc);
            return;
        }

        double opening = progress(endingSeconds, OPEN_SECONDS);
        double moving = progress(endingSeconds - OPEN_SECONDS, MOVE_SECONDS);
        double fading = progress(endingSeconds - OPEN_SECONDS - MOVE_SECONDS, ALIEN_FADE_SECONDS);
        double closing = progress(endingSeconds - OPEN_SECONDS - MOVE_SECONDS
                - ALIEN_FADE_SECONDS, CLOSE_SECONDS);

        // Draw the portal behind the alien. Keep the image's original proportions.
        double height = 180 * opening * (1 - closing);
        double width = height * portal.getWidth() / portal.getHeight();
        gc.save();
        gc.setGlobalAlpha(opening * (1 - closing));
        gc.drawImage(portal, PORTAL_X - width / 2, PORTAL_Y - height / 2, width, height);
        gc.restore();

        player.setPosition(centreX, centreY);
        Rectangle2D body = player.getBodyBounds();
        double bodyX = body.getMinX() + body.getWidth() / 2;
        double bodyY = body.getMinY() + body.getHeight() / 2;
        player.setPosition(centreX + (PORTAL_X - bodyX) * moving,
                centreY + (PORTAL_Y - bodyY) * moving);
        if (fading < 1) {
            body = player.getBodyBounds();
            double pivotX = body.getMinX() + body.getWidth() / 2;
            double pivotY = body.getMinY() + body.getHeight() / 2;
            gc.save();
            gc.setGlobalAlpha(1 - fading);
            gc.translate(pivotX, pivotY);
            gc.scale(1 - fading, 1 - fading);
            gc.translate(-pivotX, -pivotY);
            player.draw(gc);
            gc.restore();
        }
    }
}
