package curiouscaretaker.level;

import curiouscaretaker.core.InputHandler;
import curiouscaretaker.entities.Player;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

// The last level: no walking, no items, no hearts lost. The alien just floats in the middle of space
// while a conversation plays (the alien's thoughts). When the conversation is over, Main calls finish()
// and the level ends. Everything else (background, drawing the player) comes from Level
public class SpaceLevel extends Level {

    private static final double BOB_HEIGHT = 8;     // How far the alien floats up and down, in pixels
    private static final double BOB_SECONDS = 2.5;  // How long one full float (up, down, and back up) takes

    private Player player;
    private double centreX, centreY;  // Where the alien floats around (the middle of the level)
    private long startNanos;          // When the level started, so the floating always begins at the middle
    private boolean finished = false; // True once the conversation is over

    public SpaceLevel(String backgroundPath) {
        super(backgroundPath);
    }

    // Puts the alien in the exact middle of the level and starts the floating clock
    @Override
    public void start(Player player) {
        super.start(player);
        this.player = player;
        finished = false;
        startNanos = System.nanoTime();

        // Centre the visible alien (not the whole picture, which has empty space around the alien)
        Rectangle2D body = player.getBodyBounds();
        centreX = (WIDTH - body.getWidth()) / 2 - (body.getMinX() - player.getX());
        centreY = (HEIGHT - body.getHeight()) / 2 - (body.getMinY() - player.getY());
        player.setPosition(centreX, centreY);
    }

    // Nothing to do each frame: the alien can't move and there is nothing to pick up
    @Override
    public void update(Player player, InputHandler input) {
    }

    // The level is complete as soon as Main says the conversation is over
    @Override
    public boolean isComplete() {
        return finished;
    }

    // Main calls this when the last line of the conversation is closed
    public void finish() {
        finished = true;
    }

    // The floating is done here, in draw, because draw runs every frame, even while the conversation is open
    // (Main only calls update when no conversation is open). A sine wave goes smoothly up and down
    @Override
    public void draw(GraphicsContext gc) {
        if (player != null) {
            double seconds = (System.nanoTime() - startNanos) / 1e9;
            double bob = Math.sin(seconds * 2 * Math.PI / BOB_SECONDS) * BOB_HEIGHT;
            player.setPosition(centreX, centreY + bob);
        }
        super.draw(gc);
    }
}