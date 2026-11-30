package curiouscaretaker.entities;

import curiouscaretaker.ui.SpeechBubble;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

/**
 *
 * @author Zeina Noor Eddin
 */

// A medical supply waiting at a station in the ward (IV, ice pack, medicine...)
// It is shown as a bouncing speech bubble on top of its station (a piece of furniture)
// Pick it up with J: it goes over the alien's head like every other Collectable
// The station never runs out: once the supply is used (or put back) it reappears in its bubble
public class Supply extends Collectable {

    private static final double REACH = 14;           // How close to the station the player has to stand
    private static final double TIP_INSIDE = 14;      // The bubble's tail points this far down into the station
    private static final double BOUNCE_HEIGHT = 3;    // Same bounce as the folders in level 1
    private static final double BOUNCE_SPEED = 0.1;

    private final Item station; // The furniture this supply sits on
    private int bounceTimer = 0;

    // iconWidth = how wide the icon is drawn over the alien's head
    public Supply(String id, String iconPath, Item station, double iconWidth) {
        super(id, iconPath, station.getX(), station.getY(), iconWidth);
        this.station = station;
    }

    // Overrides Item: you reach the supply by standing next to its STATION, not next to the small bubble
    @Override
    public boolean isTouching(Player player) {
        return !isPickedUp() && isAtStation(player);
    }

    // True if the player is next to the station (used to put a supply back)
    public boolean isAtStation(Player player) {
        return getStationReach().intersects(player.getBodyBounds());
    }

    public Rectangle2D getStationBounds() {
        return station.getBounds();
    }

    private Rectangle2D getStationReach() {
        Rectangle2D b = station.getBounds();
        return new Rectangle2D(b.getMinX() - REACH, b.getMinY() - REACH,
                b.getWidth() + REACH * 2, b.getHeight() + REACH * 2);
    }

    // Draws the bouncing bubble on the station (nothing while the alien is carrying it)
    public void drawBubble(GraphicsContext gc) {
        if (isPickedUp()) {
            return;
        }
        bounceTimer++;
        double offset = Math.sin(bounceTimer * BOUNCE_SPEED) * BOUNCE_HEIGHT;

        Rectangle2D b = station.getBounds();
        // Keep the whole bubble inside the level, even for stations against the top wall
        double tipY = Math.max(b.getMinY() + TIP_INSIDE, SpeechBubble.heightWithTail(false) + 4);
        SpeechBubble.draw(gc, getSprite(), b.getMinX() + b.getWidth() / 2, tipY + offset, -1);
    }
}
