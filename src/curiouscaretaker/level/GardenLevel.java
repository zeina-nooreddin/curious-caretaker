package curiouscaretaker.level;

import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Player;
import curiouscaretaker.ui.Hud;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

// The garden level: the alien carries a bucket over their head the whole time
//  - empty bucket + next to the well  -> J fills it
//  - full bucket  + next to a wilted plant -> J waters it and the bucket is empty again
//    (a plant needs several waterings: LevelBuilder.WATERINGS. It blooms after the last one)
// The level is complete when every plant has bloomed (each plant is a DropZone, so Level's isComplete() works as is)
// Everything else (walking, furniture, puddles that cost hearts, the timer, drawing by depth) comes from Level
public class GardenLevel extends Level {

    private final Collectable bucket; // A normal Collectable with a second picture for when it is full
    private Item well;

    // The J hint shown right now: its text, and what it hangs over (null = no hint)
    private String promptText = null;
    private Rectangle2D promptOver = null;

    public GardenLevel(String backgroundPath, Collectable bucket) {
        super(backgroundPath);
        this.bucket = bucket;
    }

    // The well is furniture (it blocks the player) that also fills the bucket
    public void setWell(Item well) {
        this.well = well;
        add(well);
    }

    // Same start as every level, plus: the alien starts holding the empty bucket
    @Override
    public void start(Player player) {
        super.start(player);
        bucket.setFull(false);
        player.pickUp(bucket);
    }

    // Decides which hint to show: "Fill" at the well, or "Water" at a wilted plant
    @Override
    protected void updatePrompts(Player player) {
        promptText = null;
        promptOver = null;

        if (!bucket.isFull()) {
            if (isAtWell(player)) {
                promptText = "Fill";
                promptOver = well.getBounds();
            }
            return;
        }

        DropZone plant = wiltedPlantInReach(player);
        if (plant != null) {
            promptText = "Water";
            promptOver = plant.getBounds();
        }
    }

    // J: fill the bucket at the well, or water the wilted plant the player is next to
    @Override
    protected void interact(Player player) {
        if (!bucket.isFull()) {
            if (isAtWell(player)) {
                bucket.setFull(true);
            }
            return;
        }

        DropZone plant = wiltedPlantInReach(player);
        if (plant != null) {
            plant.deliver(bucket);  // The plant takes the water: one more watering counted (after the last one it blooms)
            bucket.setFull(false);  // Back to the well for more
        }
    }

    private boolean isAtWell(Player player) {
        return well != null && well.isTouching(player);
    }

    // The first plant within reach that still needs water (null if there is none)
    private DropZone wiltedPlantInReach(Player player) {
        for (Item object : getObjects()) {
            if (object instanceof DropZone) {
                DropZone plant = (DropZone) object;
                if (!plant.isComplete() && plant.isTouching(player)) {
                    return plant;
                }
            }
        }
        return null;
    }

    // Draws this level's hint instead of the "Pick up" hints (there are no files on the floor here)
    // Not once the level is complete: the last watering would otherwise leave its "Water" hint on the screen
    @Override
    protected void drawPrompts(GraphicsContext gc) {
        if (promptText != null && !isComplete()) {
            Hud.drawKeyPrompt(gc, promptText, promptOver);
        }
    }
}
