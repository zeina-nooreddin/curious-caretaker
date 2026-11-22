/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */

/**
 *
 * @author Amira Shahin
 */
package curiouscaretaker.entities;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

// An obstacle the player should avoid (for example oil spills in the sustainability level)
// Hazards are drawn on the Canvas and expose a bounding box so Level and Player can run collision checks against them
public class Hazard {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    // Optional sprite. If null, a placeholder is drawn instead
    private final Image sprite;

    private boolean active = true;

    // Creates a hazard drawn with a placeholder oil spill shape
    public Hazard(double x, double y, double width, double height) {
        this(x, y, width, height, null);
    }

    // Creates a hazard drawn with a given sprite (null for placeholder)
    public Hazard(double x, double y, double width, double height, Image sprite) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprite = sprite;
    }

    // Hook for animated or moving hazards in subclasses
    // Static hazards do nothing
    public void update(double deltaSeconds) {
    }

    // Draws the hazard. Call once per frame, inside the level's translated origin
    public void draw(GraphicsContext gc) {
        if (!active) {
            return;
        }

        if (sprite != null) {
            gc.drawImage(sprite, x, y, width, height);
            return;
        }

        // Placeholder oil puddle: dark blob with a small highlight
        gc.setFill(Color.web("#1b1b1f"));
        gc.fillOval(x, y, width, height);
        gc.setFill(Color.web("#4b3f72", 0.6));
        gc.fillOval(x + width * 0.2, y + height * 0.2, width * 0.3, height * 0.2);
    }

    // Bounding box used for collision checks
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    // Convenience check: does this hazard overlap the given bounds (for example: the player's)?
    public boolean collidesWith(Rectangle2D other) {
        return active && getBounds().intersects(other);
    }

    // Checks the player's body hitbox (transparent sprite padding excluded)
    public boolean collidesWith(Player player) {
        return collidesWith(player.getBodyBounds());
    }

    // Getters and setters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
