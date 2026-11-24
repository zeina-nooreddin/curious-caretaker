/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */

package curiouscaretaker.entities;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;
import java.util.function.Predicate;

/* An area where the player delivers items
Cybersecurity: phishing and safe bins, each accepting one data type
Sustainability: wilted plants that accept water, recycling bins that accept waste
Healthcare: patients that accept the supply matching their symptom
Items are matched by their id ({@link Item#getId()})
Use {@link #tryDeliver(Player)} from the level when the player presses J */

public class DropZone extends Item {

    // How far (in pixels) around the zone the player may stand and still interact
    private static final double INTERACT_MARGIN = 16;

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    private final String acceptedType;
    private final String label;
    private final int requiredCount;

    private int deliveredCount = 0;

    private Image idleSprite;       // example: wilted plant
    private Image completedSprite;  // example: revived plant

    private Predicate<Item> validator;       // optional custom rule, overrides type match
    private Consumer<Item> onDelivery;       // called after each accepted delivery
    private Runnable onComplete;             // called once when requiredCount is reached

    public DropZone(double x, double y, double width, double height,
                    String acceptedType, String label) {
        this(x, y, width, height, acceptedType, label, 1);
    }

    public DropZone(double x, double y, double width, double height,
                    String acceptedType, String label, int requiredCount) {
        super(label, x, y, width, height, null);        
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.acceptedType = acceptedType;
        this.label = label;
        this.requiredCount = Math.max(1, requiredCount);
    }

    // Logic
    
    // True if the item is valid for this zone and the zone still needs deliveries
    public boolean accepts(Item item) {
        if (item == null || isComplete()) {
            return false;
        }
        if (validator != null) {
            return validator.test(item);
        }
        return acceptedType != null && acceptedType.equals(item.getId());
    }

    /* Attempts to deliver an item. Returns true if it was accepted, the caller (example: Player/InputHandler) should then remove the item from the inventory
    Returns false if rejected, so the item stays with the player and the level can apply a penalty or show dialogue */
    
    public boolean deliver(Item item) {
        if (!accepts(item)) {
            return false;
        }

        item.deliver(); // marks the item as delivered (hidden and ungrabbable)
        deliveredCount++;

        if (onDelivery != null) {
            onDelivery.accept(item);
        }
        if (isComplete() && onComplete != null) {
            onComplete.run();
        }
        return true;
    }

    // True if the player's bounds are close enough to interact with this zone
    public boolean isPlayerInRange(Rectangle2D playerBounds) {
        return getInteractionBounds().intersects(playerBounds);
    }

    // True if the player's body is close enough to this zone (mirrors Item.isTouching)
    public boolean isTouching(Player player) {
        return isPlayerInRange(player.getBodyBounds());
    }

    /* Call when the player presses J. If the player is holding an item, is next to this zone, and the zone accepts the item,
    the item is delivered and removed from the player's hands. Returns true if a delivery happened
    Returning false means nothing changed (not holding, too far, or wrong item), so the level can show dialogue or apply a penalty */
    
    public boolean tryDeliver(Player player) {
        if (!player.isHolding() || !isTouching(player)) {
            return false;
        }
        if (!deliver(player.getHeldItem())) {
            return false;
        }
        player.clearHeldItem();
        return true;
    }

    public boolean isComplete() {
        return deliveredCount >= requiredCount;
    }

    public void reset() {
        deliveredCount = 0;
    }

    // Rendering

    public void draw(GraphicsContext gc) {
        Image sprite = isComplete() ? completedSprite : idleSprite;

        if (sprite != null) {
            gc.drawImage(sprite, x, y, width, height);
        } else {
            // Placeholder: translucent box, green when complete
            gc.setFill(isComplete() ? Color.web("#4caf50", 0.45) : Color.web("#ffffff", 0.18));
            gc.fillRect(x, y, width, height);
        }

        gc.setStroke(isComplete() ? Color.LIMEGREEN : Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, width, height);

        // Label above the zone, with progress when more than one delivery is needed
        String text = requiredCount > 1
                ? label + " " + deliveredCount + "/" + requiredCount
                : label;
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font(12));
        gc.fillText(text, x + width / 2, y - 6);
    }

    // Bounds

    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    public Rectangle2D getInteractionBounds() {
        return new Rectangle2D(x - INTERACT_MARGIN, y - INTERACT_MARGIN,
                width + 2 * INTERACT_MARGIN, height + 2 * INTERACT_MARGIN);
    }

    // Configuration setters

    public void setSprites(Image idleSprite, Image completedSprite) {
        this.idleSprite = idleSprite;
        this.completedSprite = completedSprite;
    }

    // Custom acceptance rule (example: patient needs the supply matching a symptom)
    public void setValidator(Predicate<Item> validator) {
        this.validator = validator;
    }

    public void setOnDelivery(Consumer<Item> onDelivery) {
        this.onDelivery = onDelivery;
    }

    public void setOnComplete(Runnable onComplete) {
        this.onComplete = onComplete;
    }

    // Getters

    public String getAcceptedType() {
        return acceptedType;
    }

    public String getLabel() {
        return label;
    }

    public int getDeliveredCount() {
        return deliveredCount;
    }

    public int getRequiredCount() {
        return requiredCount;
    }
}
