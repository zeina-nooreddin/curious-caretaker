package curiouscaretaker;

import curiouscaretaker.entities.Player;

import java.net.URL;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

// The bar along the top of the window: the hearts on the left and the MENU button on the right
// It also draws the big PAUSED / GAME OVER message over the whole window
// Everything here is in WINDOW coordinates, so Main calls it after gc.restore()
public class Hud {

    private static final double MARGIN = 16;      // Gap from the window edges (matches the level's left edge)
    private static final double HEART_SIZE = 32;  // Hearts are drawn at this size
    private static final double HEART_GAP = 8;    // Space between hearts

    // How wide the MENU button is drawn, in pixels. CHANGE THIS NUMBER to resize the button:
    // smaller number = smaller button (the height follows automatically, so it never looks squashed)
    private static final double BUTTON_WIDTH = 80;

    // Where the pictures live (the uiSprites folder, next to playerSprites and itemSprites)
    private static final String UI = "/curiouscaretaker/uiSprites/";

    private final double windowWidth, windowHeight;
    private final double barHeight; // Height of the top bar (the space above the level)

    private final Image heartFull;        // heartFull.png: a heart the player still has
    private final Image heartEmpty;       // heartEmpty.png: a heart the player lost
    private final Image menuButtonImage;  // menuButton.png: scaled to BUTTON_WIDTH

    private final Rectangle2D menuButton; // Where the MENU button is (for drawing and clicking)

    // Takes the window size and the height of the top bar so everything can centre itself in the bar
    public Hud(double windowWidth, double windowHeight, double barHeight) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.barHeight = barHeight;

        // The hearts are scaled to the heart size (smoothing off, so pixel art stays sharp)
        heartFull = new Image(findImage("heartFull.png"), HEART_SIZE, HEART_SIZE, false, false);
        heartEmpty = new Image(findImage("heartEmpty.png"), HEART_SIZE, HEART_SIZE, false, false);

        // Load the button once at its real size, only to find out its shape (width : height)
        Image original = new Image(findImage("menuButton.png"));
        double buttonWidth = BUTTON_WIDTH;
        double buttonHeight = BUTTON_WIDTH * original.getHeight() / original.getWidth();

        // Load it again scaled to the wanted size (smoothing on, so the soft edges stay clean)
        menuButtonImage = new Image(findImage("menuButton.png"), buttonWidth, buttonHeight, false, true);

        // Top-right corner, centred in the bar
        menuButton = new Rectangle2D(windowWidth - MARGIN - buttonWidth,
                (barHeight - buttonHeight) / 2, buttonWidth, buttonHeight);
    }

    // Finds a picture in uiSprites and returns its address
    // If the file is missing, the error says which one, instead of a confusing NullPointerException
    private String findImage(String fileName) {
        URL url = getClass().getResource(UI + fileName);
        if (url == null) {
            throw new IllegalStateException("Missing image: " + UI + fileName);
        }
        return url.toExternalForm();
    }

    // True if a mouse click at (x, y) landed on the MENU button
    public boolean isMenuClicked(double x, double y) {
        return menuButton.contains(x, y);
    }

    // Draws the hearts and the MENU button
    public void draw(GraphicsContext gc, Player player) {
        drawHearts(gc, player);
        drawMenuButton(gc);
    }

    // Draws only the hearts
    public void drawHearts(GraphicsContext gc, Player player) {

        // One heart per life: full ones first, then the empty ones the player lost
        double heartY = (barHeight - HEART_SIZE) / 2;
        for (int i = 0; i < player.getMaxHearts(); i++) {
            double x = MARGIN + i * (HEART_SIZE + HEART_GAP);
            Image picture = (i < player.getHearts()) ? heartFull : heartEmpty;
            gc.drawImage(picture, x, heartY);
        }
    }

    // Draws only the MENU button
    // Main calls this AGAIN after the dark PAUSED / GAME OVER layer, so the button is never darkened
    public void drawMenuButton(GraphicsContext gc) {
        gc.drawImage(menuButtonImage, menuButton.getMinX(), menuButton.getMinY());
    }

    // Darkens the whole window and shows a big message, for example PAUSED or GAME OVER
    public void drawMessage(GraphicsContext gc, String title, String subtitle) {
        gc.save();

        gc.setFill(Color.rgb(0, 0, 0, 0.65));
        gc.fillRect(0, 0, windowWidth, windowHeight);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Press Start 2P", 28));
        gc.fillText(title, windowWidth / 2, windowHeight / 2 - 10);

        gc.setFont(Font.font("Press Start 2P", 10));
        gc.fillText(subtitle, windowWidth / 2, windowHeight / 2 + 25);

        gc.restore();
    }
}
