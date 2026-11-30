package curiouscaretaker.level;

import curiouscaretaker.level.Level;
import curiouscaretaker.entities.Bucket;
import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Hazard;
import curiouscaretaker.entities.Item;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Builds each level: decides what goes where. The rules live in Level
    public class LevelBuilder {

    private static final String CYBER = "/curiouscaretaker/levelSprites/cyber/";
    private static final String GARDEN = "/curiouscaretaker/levelSprites/garden/";
    private static final String WARD = "/curiouscaretaker/levelSprites/ward/";

    // Every plant in the garden sits in a box this size; its picture is drawn bottom-centred in it
    // (the wilted and bloomed pictures are slightly different sizes, so this keeps them standing on the same spot)
    private static final double PLANT_WIDTH = 58;
    private static final double PLANT_HEIGHT = 64;

    // How wide the three folder icons are drawn in the cyber level (the height follows)
    // CHANGE THIS to make the folders bigger or smaller
    private static final double FILE_WIDTH = 32;

    // Loads an image from a path (DropZone takes images instead of paths)
    private static Image image(String path) {
        return new Image(LevelBuilder.class.getResource(path).toExternalForm());
    }

    // Creates a bin that is drawn as just its picture.
    // It's an anonymous subclass of DropZone (Ch 15) that overrides draw(),
    // so the outline and label DropZone normally draws don't appear
    private static DropZone bin(String file, double x, double y, double w, double h,
                                String acceptedType, String label, int count) {
        final Image sprite = image(CYBER + file);
        return new DropZone(x, y, w, h, acceptedType, label, count) {
            @Override
            public void draw(GraphicsContext gc) {
                Rectangle2D b = getBounds();
                gc.drawImage(sprite, b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
            }
        };
    }

    public static Level buildCyber() {
        Level level = new Level(CYBER + "background.png");
        level.setWalkArea(30, 738, 30, 400);
        level.setPlayerStart(370, 240);

        // Furniture: plain Items, never picked up, so they block the player
        level.add(new Item("furniture", CYBER + "cryoTube.png", 292, 9));
        level.add(new Item("furniture", CYBER + "cryoTube.png", 437, 11));
        level.add(new Item("furniture", CYBER + "serverRack.png", 666, 7));
        level.add(new Item("furniture", CYBER + "serverCabinet.png", 87, 77));
        level.add(new Item("furniture", CYBER + "serverRack.png", 403, 103));
        level.add(new Item("furniture", CYBER + "computerUnit.png", 468, 132));
        level.add(new Item("furniture", CYBER + "mainframe.png", 172, 194));
        level.add(new Item("furniture", CYBER + "serverCabinet.png", 256, 201));
        level.add(new Item("furniture", CYBER + "lightPillar.png", 328, 193));
        level.add(new Item("furniture", CYBER + "serverCabinet.png", 594, 230));
        level.add(new Item("furniture", CYBER + "mainframe.png", 514, 260));
        level.add(new Item("furniture", CYBER + "serverCabinet.png", 45, 316));
        level.add(new Item("furniture", CYBER + "lightPillar.png", 115, 311));
        level.add(new Item("furniture", CYBER + "cryoTube.png", 292, 312));
        level.add(new Item("furniture", CYBER + "cryoTube.png", 436, 314));
        level.add(new Item("furniture", CYBER + "lightPillar.png", 680, 305));

        // Bins: each accepts one category and needs a certain number of files
        level.add(bin("saveBin.png", 496, 18, 36, 48, "save", "Save", 4));
        level.add(bin("recycleBin.png", 45, 188, 42, 55, "recycle", "Recycle", 3));
        level.add(bin("biohazardBin.png", 680, 179, 45, 56, "biohazard", "Biohazard", 5));

        // Files: the ID is the bin category they belong to
        // There are three kinds of folder, one for each bin:
        //   SafeFile.png      -> Save bin (the green check)
        //   DamagedFile.png   -> Recycle bin
        //   CorruptedFile.png -> Biohazard bin
        // The last number is how wide the folder is drawn (see FILE_WIDTH)
        // 12 folders in total: 4 safe, 3 damaged, 5 corrupted (the bins above need exactly these numbers)
        // Each kind is spread across the level, and many lie far from their own bin, so every trip is a long walk
        // To make the level easier or harder: add or remove a line AND change the matching bin's number above

        // Safe -> Save bin (top middle)
        level.add(new Collectable("save", CYBER + "SafeFile.png", 347, 119, FILE_WIDTH));
        level.add(new Collectable("save", CYBER + "SafeFile.png", 596, 308, FILE_WIDTH));
        level.add(new Collectable("save", CYBER + "SafeFile.png", 60, 275, FILE_WIDTH));
        level.add(new Collectable("save", CYBER + "SafeFile.png", 380, 340, FILE_WIDTH));

        // Damaged -> Recycle bin (left side)
        level.add(new Collectable("recycle", CYBER + "DamagedFile.png", 462, 256, FILE_WIDTH));
        level.add(new Collectable("recycle", CYBER + "DamagedFile.png", 620, 195, FILE_WIDTH));
        level.add(new Collectable("recycle", CYBER + "DamagedFile.png", 600, 100, FILE_WIDTH));

        // Corrupted -> Biohazard bin (right side)
        level.add(new Collectable("biohazard", CYBER + "CorruptedFile.png", 245, 153, FILE_WIDTH));
        level.add(new Collectable("biohazard", CYBER + "CorruptedFile.png", 548, 149, FILE_WIDTH));
        level.add(new Collectable("biohazard", CYBER + "CorruptedFile.png", 127, 235, FILE_WIDTH));
        level.add(new Collectable("biohazard", CYBER + "CorruptedFile.png", 236, 349, FILE_WIDTH));
        level.add(new Collectable("biohazard", CYBER + "CorruptedFile.png", 110, 150, FILE_WIDTH));

        return level;
    }

    // ================= GARDEN (level 2) =================

    // A plant: wilted until the player waters it, then it shows its bloomed picture
    // It is a DropZone that accepts the bucket once, so Level counts it as complete when watered
    // Like the bins, it's an anonymous subclass (Ch 15) that overrides draw()
    private static DropZone plant(double x, double y, String wiltedFile, String bloomedFile) {
        final Image wilted = image(GARDEN + wiltedFile + ".png");
        final Image bloomed = image(GARDEN + bloomedFile + ".png");
        return new DropZone(x, y, PLANT_WIDTH, PLANT_HEIGHT, "bucket", "Plant", 1) {
            @Override
            public void draw(GraphicsContext gc) {
                Image sprite = isComplete() ? bloomed : wilted;
                Rectangle2D b = getBounds();
                gc.drawImage(sprite, b.getMinX() + (b.getWidth() - sprite.getWidth()) / 2,
                        b.getMaxY() - sprite.getHeight());
            }
        };
    }

    // A puddle (oil or sludge): stepping in it costs a heart (Level handles that)
    // Its hitbox is a bit smaller than the picture, so only the real puddle hurts, not the empty corners
    private static Hazard puddle(String file, double x, double y) {
        Image sprite = image(GARDEN + file + ".png");
        return new Hazard(x, y, sprite.getWidth(), sprite.getHeight(), sprite) {
            @Override
            public Rectangle2D getBounds() {
                return new Rectangle2D(getX() + getWidth() * 0.15, getY() + getHeight() * 0.2,
                        getWidth() * 0.7, getHeight() * 0.6);
            }
        };
    }

    public static Level buildGarden() {
        // The bucket the alien carries over their head (36 = how wide it is drawn)
        Bucket bucket = new Bucket(GARDEN + "bucketEmpty.png", GARDEN + "bucketFull.png", 36);

        GardenLevel level = new GardenLevel(GARDEN + "background.png", bucket);
        level.setWalkArea(40, 728, 30, 400);
        level.setPlayerStart(360, 265);

        // The well: walk up to it with an empty bucket and press J to fill it
        level.setWell(new Item("well", GARDEN + "well.png", 393, 0, 140)); // 140 = how wide it is drawn

        // Barrels: plain furniture, they only block the player
        level.add(new Item("furniture", GARDEN + "barrelSkull.png", 154, 51, 44));
        level.add(new Item("furniture", GARDEN + "barrelDrop.png", 400, 179, 46));

        // Puddles: oil and glowing sludge, each step into one costs a heart
        level.add(puddle("oilSpill2", 241, 66));
        level.add(puddle("oilSpill1", 121, 124));
        level.add(puddle("oilSpill1", 613, 202));
        level.add(puddle("oilSpill2", 410, 325));
        level.add(puddle("sludge", 551, 79));
        level.add(puddle("sludge", 300, 215)); // Centre pool: kept away from the plant on its left so you can walk between them
        level.add(puddle("sludge", 103, 321));

        // Plants: x, y, wilted picture, bloomed picture
        // The level is complete when all 9 have been watered
        level.add(plant(63, 155, "plantWilted1", "flowerPurple"));
        level.add(plant(215, 133, "plantWilted2", "flowerWhite"));
        level.add(plant(63, 234, "plantWiltedBrown", "grassBlue"));
        level.add(plant(480, 198, "plantWilted3", "flowerPurple"));
        level.add(plant(667, 114, "plantWilted1", "mushrooms"));
        level.add(plant(214, 298, "plantWilted2", "mushrooms"));
        level.add(plant(298, 318, "plantWiltedBrown", "grassBlue"));
        level.add(plant(565, 299, "plantWilted3", "flowerWhite"));
        level.add(plant(650, 298, "plantWiltedBrown", "grassBlue")); // Bottom-right corner

        return level;
    }

    // ================= WARD (level 3) =================

    // The base of the hospital ward: the room and its furniture only, no patients or supplies yet
    // Every piece is a plain Item (it blocks the player). The last number is how wide it is drawn
    // NOTE: a level with no DropZones is never complete, so this one can be explored but not won yet
    public static Level buildWard() {
        Level level = new Level(WARD + "background.png");
        level.setWalkArea(40, 728, 35, 390);
        level.setPlayerStart(350, 250);

        // Along the top wall
        level.add(new Item("furniture", WARD + "ivStand.png", 60, 11, 38));
        level.add(new Item("furniture", WARD + "sofa.png", 196, 5, 118));
        level.add(new Item("furniture", WARD + "medicineShelf.png", 447, 2, 87));
        level.add(new Item("furniture", WARD + "firstAidCabinet.png", 545, 0, 61));
        level.add(new Item("furniture", WARD + "wardrobe.png", 619, 0, 69));

        // Beds: three along the left wall (pillow on the left), three along the right wall (pillow on the right)
        level.add(new Item("furniture", WARD + "bedLeft.png", 45, 90, 115));
        level.add(new Item("furniture", WARD + "bedLeft.png", 45, 201, 115));
        level.add(new Item("furniture", WARD + "bedLeft.png", 45, 312, 115));
        level.add(new Item("furniture", WARD + "bedRight.png", 609, 78, 115));
        level.add(new Item("furniture", WARD + "bedRight.png", 609, 188, 115));
        level.add(new Item("furniture", WARD + "bedRight.png", 609, 299, 115));
        level.add(new Item("furniture", WARD + "officeChair.png", 642, 123, 51));

        // The middle of the room
        level.add(new Item("furniture", WARD + "doctorDesk.png", 227, 156, 112));
        level.add(new Item("furniture", WARD + "computerConsole.png", 357, 164, 90));
        level.add(new Item("furniture", WARD + "heartMonitor.png", 467, 147, 56));

        // Along the bottom
        level.add(new Item("furniture", WARD + "supplyCart.png", 178, 307, 81));
        level.add(new Item("furniture", WARD + "biohazardBin.png", 499, 317, 47));

        return level;
    }
}
