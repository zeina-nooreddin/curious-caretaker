package curiouscaretaker.level;

import curiouscaretaker.level.Level;
import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Item;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Builds each level: decides what goes where. The rules live in Level
    public class LevelBuilder {

    private static final String CYBER = "/curiouscaretaker/levelSprites/cyber/";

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
}