package curiouscaretaker;

import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.DropZone;
import curiouscaretaker.entities.Item;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 *
 * @author Zeina Noor Eddin
 */

// Builds each level: decides what goes where. The rules live in Level
    public class LevelBuilder {

    private static final String CYBER = "/curiouscaretaker/levelSprites/cyber/";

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
        level.add(bin("saveBin.png", 496, 18, 36, 48, "save", "Save", 2));
        level.add(bin("recycleBin.png", 45, 188, 42, 55, "recycle", "Recycle", 1));
        level.add(bin("biohazardBin.png", 680, 179, 45, 56, "biohazard", "Biohazard", 4));

        // Files: the ID is the bin category they belong to
        level.add(new Collectable("save", CYBER + "filePhoto.png", 347, 119));
        level.add(new Collectable("save", CYBER + "fileDocuments.png", 596, 308));
        level.add(new Collectable("recycle", CYBER + "fileBinder.png", 462, 256));
        level.add(new Collectable("biohazard", CYBER + "fileCorrupted.png", 245, 153));
        level.add(new Collectable("biohazard", CYBER + "fileSecret.png", 548, 149));
        level.add(new Collectable("biohazard", CYBER + "fileInfected.png", 127, 235));
        level.add(new Collectable("biohazard", CYBER + "fileEmail.png", 236, 349));

        return level;
    }
}