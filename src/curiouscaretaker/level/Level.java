package curiouscaretaker.level;

import curiouscaretaker.ui.Hud;
import curiouscaretaker.core.InputHandler;
import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Hazard;
import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Player;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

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
    private static final double FEET_FRACTION = 0.25;     // The feet hitbox is this fraction of the body height (so it scales with the alien)
    private static final double SOLID_PART = 0.6;     // Bottom 60% of an object is solid
    private static final double SIDE_INSET = 3;       // Trim a few pixels off each side

    private Image background;

    // Everything in the level: furniture (Item), files (Collectable), bins (DropZone)
    private ArrayList<Item> objects = new ArrayList<>();

    // Empty list given to Player.update, because Level now handles blocking itself
    private ArrayList<Item> noObstacles = new ArrayList<>();

    // Hazards (oil spills...): stepping on one costs the player a heart
    private ArrayList<Hazard> hazards = new ArrayList<>();

    // The hazards the player is standing on right now, so each one hurts once per step-on
    private HashSet<Hazard> touchingHazards = new HashSet<>();

    // Where the player appears, and the area inside the walls they can walk in
    private double startX = 0, startY = 0;
    private double minX = 0, maxX = WIDTH, minY = 0, maxY = HEIGHT;

    private Player player; // The player in this level (needed to draw what they carry)

    private boolean previousJ = false; // Was J held last frame? So one press = one action
    private int mistakes = 0;          // How many times something went to the wrong zone
    private double time = 0;           // Seconds spent in this level (see addTime)

    public Level(String backgroundPath) {
        // Loaded at twice the size it is drawn, so it stays sharp on Retina screens (see Hud.SHARPNESS)
        // If the background PNG is bigger than 768x432 (say 1536x864) it keeps all of its detail
        background = new Image(getClass().getResource(backgroundPath).toExternalForm(),
                WIDTH * Hud.SHARPNESS, HEIGHT * Hud.SHARPNESS, false, true);
    }

    // ---- Building the level (used by LevelBuilder) ----

    public void add(Item object) {
        objects.add(object);
    }

    // Adds a hazard such as an oil spill: the player loses a heart every time they step on it
    public void add(Hazard hazard) {
        hazards.add(hazard);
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

        // Sort by bottom edge once, so overlapping furniture is drawn back-to-front
        objects.sort(Comparator.comparingDouble(o -> o.getBounds().getMaxY()));

        player.setPosition(startX, startY);
        player.setBounds(minX, maxX, minY, maxY);
        player.resetHearts(); // Every level starts with full hearts
        time = 0;             // ...and a fresh timer
    }

    // The background picture (the level select screen shows it as a preview)
    public Image getBackground() {
        return background;
    }

    // ---- The timer ----

    // Main calls this every frame while the game is really running (not paused, not in a dialogue)
    // The clock stops by itself once the level is won or lost
    public void addTime(double seconds) {
        if (!isComplete() && !isFailed()) {
            time += seconds;
        }
    }

    // Seconds spent so far (this is the player's score for the level)
    public double getTime() {
        return time;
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

        checkHazards(player);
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
        return new Rectangle2D(body.getMinX(), body.getMaxY() - body.getHeight() * FEET_FRACTION,
                body.getWidth(), body.getHeight() * FEET_FRACTION);
    }

    // The bottom part of an object's picture, slightly narrower than the picture
    private Rectangle2D getSolidPart(Item object) {
        Rectangle2D b = object.getBounds();
        double solidHeight = b.getHeight() * SOLID_PART;
        return new Rectangle2D(b.getMinX() + SIDE_INSET, b.getMaxY() - solidHeight,
                b.getWidth() - SIDE_INSET * 2, solidHeight);
    }

    // Shows "Press J" over the one collectable that J would pick up right now
    // protected: a level with different rules (GardenLevel) replaces this with its own hints
    protected void updatePrompts(Player player) {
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
    // protected: a level with different rules (GardenLevel) replaces this with its own J action
    protected void interact(Player player) {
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
                        // Wrong zone (or wrong medicine): the file goes back to where it started
                        // and the player loses a heart. Every level uses this same code
                        Item wrong = player.getHeldItem();
                        player.clearHeldItem();
                        wrong.returnToStart();
                        registerMistake();
                    }
                    return;
                }
            }
        }
    }

    // Complete when every DropZone has received everything it needs
    // A level with no DropZones at all is never complete (for example while it is still being built),
    // otherwise it would count as won the moment it opens
    public boolean isComplete() {
        boolean hasZones = false;
        for (Item object : objects) {
            if (object instanceof DropZone) {
                hasZones = true;
                DropZone zone = (DropZone) object;
                if (!zone.isComplete()) {
                    return false;
                }
            }
        }
        return hasZones;
    }

    /* Background first, then the files lying on the floor (the player always walks over them),
    then furniture and bins split around the player by depth:
    - objects whose bottom edge is above the player's feet are behind the player, so they are drawn first
    - objects whose bottom edge is below the player's feet are in front, so they are drawn after the player
    The level draws the player itself now, so Main should NOT call player.draw(gc) */
    public void draw(GraphicsContext gc) {
        gc.drawImage(background, 0, 0, WIDTH, HEIGHT);

        // Hazards (oil spills...) lie flat on the floor, under everything
        for (Hazard hazard : hazards) {
            hazard.draw(gc);
        }

        // Files lie flat on the floor, so they are always under everything
        for (Item object : objects) {
            if (object instanceof Collectable) {
                object.draw(gc);
            }
        }

        // Where the player's feet are (if there is no player yet, everything counts as behind)
        double feetY = (player != null) ? player.getBodyBounds().getMaxY() : Double.MAX_VALUE;

        // Furniture and bins that are behind the player
        for (Item object : objects) {
            if (!(object instanceof Collectable) && object.getBounds().getMaxY() <= feetY) {
                object.draw(gc);
            }
        }

        // The player, and the file they are carrying
        if (player != null) {
            player.draw(gc);
            drawHeldItem(gc);
        }

        // Furniture and bins that are in front of the player: their top covers the player
        for (Item object : objects) {
            if (!(object instanceof Collectable) && object.getBounds().getMaxY() > feetY) {
                object.draw(gc);
            }
        }

        // The "Press J" prompts go last, so nothing can cover them
        drawPrompts(gc);
    }

    // Draws the J hints over the files that can be picked up right now
    // protected: GardenLevel draws its own hints ("Fill" at the well, "Water" at a plant) instead
    protected void drawPrompts(GraphicsContext gc) {
        for (Item object : objects) {
            if (object instanceof Collectable) {
                ((Collectable) object).drawPrompt(gc);
            }
        }
    }

    // Everything in the level (subclasses such as GardenLevel look through it to find plants)
    protected ArrayList<Item> getObjects() {
        return objects;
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

    // Counts a mistake and takes a heart away
    // This is the one place every kind of mistake goes through (wrong bin, wrong medicine, oil...)
    public void registerMistake() {
        mistakes++;
        player.loseHeart();
    }

    // Each hazard hurts once every time the player steps onto it (standing still doesn't drain hearts)
    private void checkHazards(Player player) {
        Rectangle2D feet = getFeet(player);
        for (Hazard hazard : hazards) {
            boolean standingOn = hazard.collidesWith(feet);
            if (standingOn && !touchingHazards.contains(hazard)) {
                touchingHazards.add(hazard); // Just stepped on it
                registerMistake();
            } else if (!standingOn) {
                touchingHazards.remove(hazard); // Stepped off, so it can hurt again next time
            }
        }
    }

    // True when the player has run out of hearts
    public boolean isFailed() {
        return player != null && player.isDead();
    }

    public int getMistakes() {
        return mistakes;
    }
}
