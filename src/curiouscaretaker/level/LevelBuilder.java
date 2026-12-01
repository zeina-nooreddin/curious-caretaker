package curiouscaretaker.level;

import curiouscaretaker.level.Level;
import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Hazard;
import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Patient;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Builds each level: decides what goes where. The rules live in Level
    public class LevelBuilder {

    private static final String CYBER = "/curiouscaretaker/levelSprites/cyber/";
    private static final String GARDEN = "/curiouscaretaker/levelSprites/garden/";
    private static final String WARD = "/curiouscaretaker/levelSprites/ward/";
    private static final String SPACE = "/curiouscaretaker/levelSprites/space/";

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
        // It is a normal Collectable with a second picture for when it is full of water
        // (it never lies on the floor, so its position doesn't matter)
        Collectable bucket = new Collectable("bucket", GARDEN + "bucketEmpty.png", 0, 0, 36);
        bucket.setFullPicture(GARDEN + "bucketFull.png");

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

    private static final double BED_WIDTH = 115;   // How wide every bed is drawn
    private static final double SUPPLY_SIZE = 24;  // How wide a supply is drawn over the alien's head

    // Adds a piece of furniture and returns it (stations need it, so the ward knows where each supply sits)
    private static Item furniture(Level level, String name, double x, double y, double width) {
        Item item = new Item("furniture", WARD + name + ".png", x, y, width);
        level.add(item);
        return item;
    }

    // The same, but you give the y its BOTTOM edge stands on instead of the y of its top
    // Pieces of different heights then all touch the floor on the same line (the top follows from the picture's shape)
    private static Item furnitureStandingOn(Level level, String name, double x, double width, double bottomY) {
        Image picture = image(WARD + name + ".png"); // Only used to learn the picture's shape
        double height = width * picture.getHeight() / picture.getWidth();
        return furniture(level, name, x, bottomY - height, width);
    }

    // A supply waiting at a station. It is a normal Collectable: id = what it is = the name of its icon file
    // The ward shows it as a bubble on the station, and the alien picks it up from there
    private static void supply(WardLevel level, String id, Item station) {
        level.addSupply(new Collectable(id, WARD + id + ".png", station.getX(), station.getY(), SUPPLY_SIZE), station);
    }

    // A patient in a bed. need = the supply that heals them (it is also the name of its icon file)
    // rightWall = the bed is against the right wall, so the bed and the patient are drawn the other way round
    // callAt = how many seconds after the level starts they call for help
    private static Patient patient(double x, double y, boolean rightWall, int number, String need, double callAt) {
        Image bed = image(WARD + (rightWall ? "bedRight" : "bedLeft") + ".png");
        double height = BED_WIDTH * bed.getHeight() / bed.getWidth();
        return new Patient(x, y, BED_WIDTH, height, need, bed,
                image(WARD + "patient" + number + "_sick.png"),
                image(WARD + "patient" + number + "_healed.png"),
                image(WARD + need + ".png"),
                rightWall, callAt);
    }

    // The hospital ward: 6 patients, 6 stations, one supply each
    // Talk to a patient, fetch what they need from its station, and bring it back before their timer runs out
    public static Level buildWard() {
        WardLevel level = new WardLevel(WARD + "background.png");
        level.setWalkArea(40, 728, 35, 390);
        level.setPlayerStart(350, 250);

        // Furniture. The ones kept in a variable are also stations (they hold a supply)
        // These four stand side by side along the wall. They are different heights, so they are lined up by
        // their BOTTOM edges (where they touch the floor): the first-aid cabinet is the tallest and sits at the
        // top of the level, and the sofa, the shelf and the wardrobe stand on the same line as it
        Item firstAidCabinet = furniture(level, "firstAidCabinet", 443, 0, 60);
        double cabinetLine = firstAidCabinet.getBounds().getMaxY();
        furnitureStandingOn(level, "sofa", 196, 118, cabinetLine);
        Item medicineShelf = furnitureStandingOn(level, "medicineShelf", 345, 87, cabinetLine);
        Item wardrobe = furnitureStandingOn(level, "wardrobe", 517, 68, cabinetLine);
        furniture(level, "officeChair", 642, 123, 51);
        Item doctorDesk = furniture(level, "doctorDesk", 227, 156, 112);
        furniture(level, "computerConsole", 357, 164, 90);
        furniture(level, "heartMonitor", 467, 147, 56);
        Item supplyCart = furniture(level, "supplyCart", 178, 307, 81);
        Item ivStand = furniture(level, "ivStand", 274, 296, 38); // Next to the cart (a gap of ~15 between them), away from the beds
        Item biohazardBin = furniture(level, "biohazardBin", 499, 317, 47);
        level.setDisposalBin(biohazardBin); // Throw a supply away here to take a different one

        // Supplies: ID (= icon file name), and the station they sit on
        supply(level, "IV", ivStand);
        supply(level, "medicine", medicineShelf);
        supply(level, "ointment", firstAidCabinet);
        supply(level, "icePack", wardrobe);
        supply(level, "water", doctorDesk);
        supply(level, "vaccine", supplyCart);

        // Patients: x, y, right wall?, patient number (picture), what they need, when they call for help (seconds)
        // A calling patient glows until you talk to them; then you have Patient.TREAT_SECONDS to heal them.
        // The calls overlap,
        // so a few patients can be waiting at once. They alternate sides, so you keep crossing the room
        // CHANGE "what they need" to match the dialogue (it must be a supply ID above)
        // CHANGE the call times to make the level easier (further apart) or harder (closer together)
        level.addPatient(patient(45, 97, false, 1, "IV", 2));
        level.addPatient(patient(609, 78, true, 4, "ointment", 10));
        level.addPatient(patient(45, 207, false, 2, "icePack", 20));
        level.addPatient(patient(609, 299, true, 6, "water", 30));
        level.addPatient(patient(45, 317, false, 3, "medicine", 40));
        level.addPatient(patient(609, 188, true, 5, "vaccine", 50));

        return level;
    }

    // ================= SPACE (level 4, the secret level) =================

    // No furniture, no bins, nothing to do: just the background and the alien floating in the middle
    // (SpaceLevel centres the alien itself, so there is no start point to set)
    public static Level buildSpace() {
        return new SpaceLevel(SPACE + "background.png");
    }
}
