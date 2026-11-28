package curiouscaretaker.ui;

import curiouscaretaker.ui.StartMenu;
import curiouscaretaker.entities.Player;

import java.net.URL;

import javafx.geometry.VPos;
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

    // Pictures are loaded this many times BIGGER than they are drawn
    // On a Retina / high-resolution screen the game is shown at twice the pixels, so a picture that is only
    // 1x gets stretched and looks soft. At 2x each screen pixel has a real picture pixel behind it
    // (StartMenu and Level use this number too)
    public static final double SHARPNESS = 2;

    // How wide the MENU button is drawn, in pixels. CHANGE THIS NUMBER to resize the button:
    // smaller number = smaller button (the height follows automatically, so it never looks squashed)
    private static final double BUTTON_WIDTH = 80;

    // The timer sits just left of the MENU button
    private static final double TIMER_GAP = 16;   // Space between the timer and the MENU button
    private static final double TIMER_SIZE = 14;  // Font size of the timer

    // Where the pictures live (the uiSprites folder, next to playerSprites and itemSprites)
    private static final String UI = "/curiouscaretaker/uiSprites/";

    private final double windowWidth, windowHeight;
    private final double barHeight; // Height of the top bar (the space above the level)

    private final Image heartFull;        // heartFull.png: a heart the player still has
    private final Image heartEmpty;       // heartEmpty.png: a heart the player lost

    private final StartMenu.PictureButton menuButton;      // menuButton.png: drawn BUTTON_WIDTH wide, top-right
    private final StartMenu.PictureButton mainMenuButton;  // mainMenuButton.png: shown on the PAUSED screen
    private final double menuButtonX;                      // Where the MENU button starts (the timer sits left of it)

    private double mouseX = -1, mouseY = -1; // Where the mouse is, so the buttons can grow under it

    // Takes the window size and the height of the top bar so everything can centre itself in the bar
    public Hud(double windowWidth, double windowHeight, double barHeight) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.barHeight = barHeight;

        // The hearts are scaled to the heart size (smoothing off, so pixel art stays sharp)
        // (loaded SHARPNESS times bigger, and drawn at HEART_SIZE: see SHARPNESS above)
        heartFull = new Image(findImage("heartFull.png"), HEART_SIZE * SHARPNESS, HEART_SIZE * SHARPNESS, false, false);
        heartEmpty = new Image(findImage("heartEmpty.png"), HEART_SIZE * SHARPNESS, HEART_SIZE * SHARPNESS, false, false);

        // Top-right corner, centred in the bar
        menuButton = StartMenu.PictureButton.withWidth("menuButton.png", BUTTON_WIDTH);
        menuButtonX = windowWidth - MARGIN - menuButton.getWidth();
        menuButton.setPosition(menuButtonX, (barHeight - menuButton.getHeight()) / 2);

        // Centred under the PAUSED message
        mainMenuButton = StartMenu.PictureButton.withScale("mainMenuButton.png", StartMenu.SMALL_BUTTON_SCALE);
        mainMenuButton.setPosition((windowWidth - mainMenuButton.getWidth()) / 2, windowHeight / 2 + 50);
    }

    // Main tells us where the mouse is
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    // Finds a picture in uiSprites and returns its address
    // If the file is missing, the error says which one, instead of a confusing NullPointerException
    // (static, so StartMenu can use it too)
    static String findImage(String fileName) {
        URL url = Hud.class.getResource(UI + fileName);
        if (url == null) {
            throw new IllegalStateException("Missing image: " + UI + fileName);
        }
        return url.toExternalForm();
    }

    // True if a mouse click at (x, y) landed on the MENU button
    public boolean isMenuClicked(double x, double y) {
        return menuButton.contains(x, y);
    }

    // True if a mouse click at (x, y) landed on the MAIN MENU button (only shown while paused)
    public boolean isMainMenuClicked(double x, double y) {
        return mainMenuButton.contains(x, y);
    }

    // Turns seconds into text like 01:23.4 (minutes:seconds.tenths)
    // Written by hand (not String.format) so the digits always look the same on every computer
    public static String formatTime(double seconds) {
        int tenths = (int) (seconds * 10);
        int minutes = tenths / 600;
        int secs = (tenths / 10) % 60;
        return (minutes < 10 ? "0" : "") + minutes + ":" + (secs < 10 ? "0" : "") + secs + "." + (tenths % 10);
    }

    // Draws the hearts, the timer and the MENU button
    public void draw(GraphicsContext gc, Player player, double seconds) {
        drawHearts(gc, player);
        drawTimer(gc, seconds);
        menuButton.update(mouseX, mouseY); // The grow animation moves one step per frame
        drawMenuButton(gc);
    }

    // The level timer, right next to the MENU button
    private void drawTimer(GraphicsContext gc, double seconds) {
        gc.save();
        gc.setFont(Font.font("Press Start 2P", TIMER_SIZE));
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(formatTime(seconds), menuButtonX - TIMER_GAP, barHeight / 2);
        gc.restore();
    }

    // Draws only the hearts
    public void drawHearts(GraphicsContext gc, Player player) {

        // One heart per life: full ones first, then the empty ones the player lost
        double heartY = (barHeight - HEART_SIZE) / 2;
        for (int i = 0; i < player.getMaxHearts(); i++) {
            double x = MARGIN + i * (HEART_SIZE + HEART_GAP);
            Image picture = (i < player.getHearts()) ? heartFull : heartEmpty;
            gc.drawImage(picture, x, heartY, HEART_SIZE, HEART_SIZE);
        }
    }

    // Draws only the MENU button
    // Main calls this AGAIN after the dark PAUSED / GAME OVER layer, so the button is never darkened
    public void drawMenuButton(GraphicsContext gc) {
        menuButton.draw(gc);
    }

    // The MAIN MENU button of the PAUSED screen (draw it right after drawMessage)
    public void drawMainMenuButton(GraphicsContext gc) {
        mainMenuButton.update(mouseX, mouseY);
        mainMenuButton.draw(gc);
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
