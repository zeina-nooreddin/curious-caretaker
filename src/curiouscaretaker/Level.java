package curiouscaretaker;

import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Player;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.ArrayList;

/**
 *
 * @author Zeina Noor Eddin
 */

// One playable level: its background, everything placed in it, and its rules
// LevelBuilder decides WHAT goes in a level, this class decides HOW it behaves
public class Level {

    // Size of every level in pixels (matches the background images)
    public static final double WIDTH = 768;
    public static final double HEIGHT = 432;

    // Collision tuning (top-down 3/4 view):
    // only the player's feet collide, and only the bottom part of each object is solid,
    // so the player can walk close to things instead of bumping into empty space
    private static final double FEET_HEIGHT = 12;     // Height of the player's feet hitbox
    private static final double SOLID_PART = 0.6;     // Bottom 60% of an object is solid
    private static final double SIDE_INSET = 3;       // Trim a few pixels off each side

    private Image background;

    // Everything in the level: furniture (Item), files (Collectable), bins (DropZone)
    private ArrayList<Item> objects = new ArrayList<>();

    // Empty list given to Player.update, because Level now handles blocking itself
    private ArrayList<Item> noObstacles = new ArrayList<>();

    // Where the player appears, and the area inside the walls they can walk in
    private double startX = 0, startY = 0;
    private double minX = 0, maxX = WIDTH, minY = 0, maxY = HEIGHT;

    private Player player; // The player in this level (needed to draw what they carry)

    private boolean previousJ = false; // Was J held last frame? So one press = one action
    private int mistakes = 0;          // How many times something went to the wrong zone

    public Level(String backgroundPath) {
        background = new Image(getClass().getResource(backgroundPath).toExternalForm());
    }

    // ---- Building the level (used by LevelBuilder) ----

    public void add(Item object) {
        objects.add(object);
    }

    public void setPlayerStart(double x, double y) {
        startX = x;
        startY = y;
    }

    public void setWalkArea(double minX, double maxX, double minY, double maxY) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    // Puts the player at the start point and tells them where they may walk
    public void start(Player player) {
        this.player = player;
        player.setPosition(startX, startY);
        player.setBounds(minX, maxX, minY, maxY);
    }

    // ---- Every frame ----

    public void update(Player player, InputHandler input) {
        double oldX = player.getX();
        double oldY = player.getY();

        // Player moves and handles the walls; we pass no obstacles,
        // so collectables can be walked through
        player.update(input, noObstacles);

        double newX = player.getX();
        double newY = player.getY();

        // If the feet hit something solid, keep whichever part of the move is allowed,
        // so the player slides along furniture instead of getting stuck on it
        if (isBlocked(player)) {
            player.setPosition(newX, oldY);         // Try keeping only the sideways move
            if (isBlocked(player)) {
                player.setPosition(oldX, newY);     // Try keeping only the up/down move
                if (isBlocked(player)) {
                    player.setPosition(oldX, oldY); // Neither works: don't move
                }
            }
        }

        updatePrompts(player);

        // J was pressed this frame (not held down from before)
        if (input.jPressed && !previousJ) {
            interact(player);
        }
        previousJ = input.jPressed;
    }

    // True if the player's feet overlap the solid part of any furniture or bin
    private boolean isBlocked(Player player) {
        Rectangle2D feet = getFeet(player);
        for (Item object : objects) {
            if (!(object instanceof Collectable) && getSolidPart(object).intersects(feet)) {
                return true;
            }
        }
        return false;
    }

    // A thin box at the bottom of the player's body
    private Rectangle2D getFeet(Player player) {
        Rectangle2D body = player.getBodyBounds();
        return new Rectangle2D(body.getMinX(), body.getMaxY() - FEET_HEIGHT,
                body.getWidth(), FEET_HEIGHT);
    }

    // The bottom part of an object's picture, slightly narrower than the picture
    private Rectangle2D getSolidPart(Item object) {
        Rectangle2D b = object.getBounds();
        double solidHeight = b.getHeight() * SOLID_PART;
        return new Rectangle2D(b.getMinX() + SIDE_INSET, b.getMaxY() - solidHeight,
                b.getWidth() - SIDE_INSET * 2, solidHeight);
    }

    // Shows "Press J" over the one collectable that J would pick up right now
    private void updatePrompts(Player player) {
        boolean promptShown = false;
        for (Item object : objects) {
            if (object instanceof Collectable) {
                Collectable collectable = (Collectable) object;
                boolean show = !promptShown && !player.isHolding() && collectable.isTouching(player);
                collectable.setShowPrompt(show);
                if (show) {
                    promptShown = true;
                }
            }
        }
    }

    // J: pick up a file, or deliver the held file to a zone
    private void interact(Player player) {
        // Hands empty: pick up the first Collectable within reach
        if (!player.isHolding()) {
            for (Item object : objects) {
                if (object instanceof Collectable && object.isTouching(player)) {
                    player.pickUp(object);
                    return;
                }
            }
            return;
        }

        // Holding something: deliver it to the DropZone the player is next to
        for (Item object : objects) {
            if (object instanceof DropZone) {
                DropZone zone = (DropZone) object;
                if (zone.isTouching(player)) {
                    if (!zone.tryDeliver(player)) {
                        mistakes++; // Wrong zone: it stays in the player's hands
                    }
                    return;
                }
            }
        }
    }

    // Complete when every DropZone has received everything it needs
    public boolean isComplete() {
        for (Item object : objects) {
            if (object instanceof DropZone) {
                DropZone zone = (DropZone) object;
                if (!zone.isComplete()) {
                    return false;
                }
            }
        }
        return true;
    }

    // Background first, then every object in the order it was added,
    // then the carried file (Main draws the player right after this)
    public void draw(GraphicsContext gc) {
        gc.drawImage(background, 0, 0, WIDTH, HEIGHT);
        for (Item object : objects) {
            object.draw(gc);
        }
        drawHeldItem(gc);
    }

    // The file the player is carrying floats just above their head
    private void drawHeldItem(GraphicsContext gc) {
        if (player == null || !(player.getHeldItem() instanceof Collectable)) {
            return; // Not carrying anything
        }
        Collectable held = (Collectable) player.getHeldItem();
        Rectangle2D body = player.getBodyBounds();
        Rectangle2D size = held.getBounds();

        double drawX = body.getMinX() + body.getWidth() / 2 - size.getWidth() / 2;
        double drawY = body.getMinY() - size.getHeight() + 2;
        held.drawHeld(gc, drawX, drawY);
    }

    public int getMistakes() {
        return mistakes;
    }
}
