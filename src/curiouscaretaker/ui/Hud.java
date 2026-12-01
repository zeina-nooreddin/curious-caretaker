package curiouscaretaker.ui;

import curiouscaretaker.ui.StartMenu;
import curiouscaretaker.entities.Player;
import curiouscaretaker.level.Level;

import java.net.URL;

import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

// The bar along the top of the window: the hearts on the left and the MENU button on the right
// It also draws the big PAUSED / GAME OVER message over the whole window
// Everything here is in WINDOW coordinates, so Main calls it after gc.restore()
// The one exception is the [J] key hints at the bottom (drawKeyPrompt): they are drawn INSIDE the level,
// so the levels call them, in LEVEL coordinates (0,0 = the level's top-left corner)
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

    // The game-style key hint shown above things you can use:  [J] Pick up,  [J] Fill,  [J] Water ...
    private static final double PROMPT_FONT_SIZE = 7;   // Pixel font: every letter is this many pixels wide
    private static final double PROMPT_KEY_SIZE = 11;   // The white "J" key square
    private static final double PROMPT_PAD_X = 4;       // Space left/right inside the box
    private static final double PROMPT_PAD_Y = 3;       // Space above/below inside the box
    private static final double PROMPT_GAP = 8;         // Space between the box and the thing it hangs over
    private static final double PROMPT_TOP_LIMIT = 2;   // Never drawn higher than this (keeps it inside the level)

    // Where the pictures live (the uiSprites folder, next to playerSprites and itemSprites)
    private static final String UI = "/curiouscaretaker/uiSprites/";

    private final double windowWidth, windowHeight;
    private final double barHeight; // Height of the top bar (the space above the level)

    private final Image heartFull;        // heartFull.png: a heart the player still has
    private final Image heartEmpty;       // heartEmpty.png: a heart the player lost

    private final StartMenu.PictureButton menuButton;      // menuButton.png: drawn BUTTON_WIDTH wide, top-right
    private final StartMenu.PictureButton returnButton;    // returnButton.png: PAUSED screen, closes the pause
    private final StartMenu.PictureButton restartButton;   // restartButton.png: PAUSED screen, starts the level again
    private final StartMenu.PictureButton mainMenuButton;  // mainMenuButton.png: PAUSED screen, back to the start menu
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

        // The three buttons of the PAUSED screen, one under the other (PAUSED and its description are above them):
        //   RETURN, then RESTART (its top edge is at the middle of the window), then MAIN MENU near the bottom of the level
        returnButton = StartMenu.PictureButton.withScale("returnButton.png", StartMenu.SMALL_BUTTON_SCALE);
        restartButton = StartMenu.PictureButton.withScale("restartButton.png", StartMenu.SMALL_BUTTON_SCALE);
        mainMenuButton = StartMenu.PictureButton.withScale("mainMenuButton.png", StartMenu.SMALL_BUTTON_SCALE);

        double pauseGap = 10;                               // Space between RETURN and RESTART
        double levelBottom = barHeight + Level.HEIGHT;      // The level starts under the top bar
        double bottomGap = 17;                              // Space between MAIN MENU and the bottom of the level

        double restartY = windowHeight / 2;
        restartButton.setPosition((windowWidth - restartButton.getWidth()) / 2, restartY);
        returnButton.setPosition((windowWidth - returnButton.getWidth()) / 2,
                restartY - pauseGap - returnButton.getHeight());
        mainMenuButton.setPosition((windowWidth - mainMenuButton.getWidth()) / 2,
                levelBottom - bottomGap - mainMenuButton.getHeight());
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

    // True if a mouse click at (x, y) landed on the RETURN button (only shown while paused)
    public boolean isReturnClicked(double x, double y) {
        return returnButton.contains(x, y);
    }

    // True if a mouse click at (x, y) landed on the RESTART button (only shown while paused)
    public boolean isRestartClicked(double x, double y) {
        return restartButton.contains(x, y);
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

    // The three buttons of the PAUSED screen: RETURN, RESTART and MAIN MENU (draw them right after drawMessage)
    public void drawPauseButtons(GraphicsContext gc) {
        returnButton.update(mouseX, mouseY);
        returnButton.draw(gc);
        restartButton.update(mouseX, mouseY);
        restartButton.draw(gc);
        drawMainMenuButton(gc);
    }

    // The MAIN MENU button of the PAUSED screen
    public void drawMainMenuButton(GraphicsContext gc) {
        mainMenuButton.update(mouseX, mouseY);
        mainMenuButton.draw(gc);
    }

    // The PAUSED message: the same, but higher up than the middle of the window,
    // so the three buttons fit under it (CHANGE the 120 to move it up or down)
    public void drawPauseMessage(GraphicsContext gc, String title, String subtitle) {
        drawMessage(gc, title, subtitle, windowHeight / 2 - 120);
    }

    // Darkens the whole window and shows a big message in the middle, for example GAME OVER
    public void drawMessage(GraphicsContext gc, String title, String subtitle) {
        drawMessage(gc, title, subtitle, windowHeight / 2);
    }

    // The same, with the message centred at the height centreY
    private void drawMessage(GraphicsContext gc, String title, String subtitle, double centreY) {
        gc.save();

        gc.setFill(Color.rgb(0, 0, 0, 0.65));
        gc.fillRect(0, 0, windowWidth, windowHeight);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Press Start 2P", 28));
        gc.fillText(title, windowWidth / 2, centreY - 10);

        gc.setFont(Font.font("Press Start 2P", 10));
        gc.fillText(subtitle, windowWidth / 2, centreY + 25);

        gc.restore();
    }

    // ---- The [J] key hints (drawn inside the level, in level coordinates) ----
    // Every level uses these two methods, so all the hints look the same

    // Draws "[J] text" centred above the given box
    public static void drawKeyPrompt(GraphicsContext gc, String text, Rectangle2D over) {
        double boxY = Math.max(PROMPT_TOP_LIMIT, over.getMinY() - keyPromptHeight() - PROMPT_GAP);
        drawKeyPromptAt(gc, text, over.getMinX() + over.getWidth() / 2, boxY);
    }

    // Same hint, but centred BELOW the given box
    // (used when something else, like a speech bubble, already sits above it)
    public static void drawKeyPromptBelow(GraphicsContext gc, String text, Rectangle2D under) {
        drawKeyPromptAt(gc, text, under.getMinX() + under.getWidth() / 2, under.getMaxY() + PROMPT_GAP);
    }

    private static double keyPromptHeight() {
        return PROMPT_KEY_SIZE + PROMPT_PAD_Y * 2;
    }

    // Draws the hint with its top edge at boxY, centred on centerX
    private static void drawKeyPromptAt(GraphicsContext gc, String text, double centerX, double boxY) {
        // Box size: padding + key + gap + text + padding
        double textWidth = text.length() * PROMPT_FONT_SIZE;
        double boxWidth = PROMPT_PAD_X + PROMPT_KEY_SIZE + PROMPT_PAD_X + textWidth + PROMPT_PAD_X;
        double boxX = centerX - boxWidth / 2;

        double keyX = boxX + PROMPT_PAD_X;
        double keyY = boxY + PROMPT_PAD_Y;
        double textBaseline = keyY + PROMPT_KEY_SIZE - 2;

        gc.save();
        gc.setFont(Font.font("Press Start 2P", PROMPT_FONT_SIZE));

        // Dark see-through rounded box
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRoundRect(boxX, boxY, boxWidth, keyPromptHeight(), 6, 6);

        // White key cap with a dark "J"
        gc.setFill(Color.WHITE);
        gc.fillRoundRect(keyX, keyY, PROMPT_KEY_SIZE, PROMPT_KEY_SIZE, 3, 3);
        gc.setFill(Color.rgb(20, 24, 36));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("J", keyX + PROMPT_KEY_SIZE / 2 + 0.5, textBaseline);

        // White label next to the key
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(text, keyX + PROMPT_KEY_SIZE + PROMPT_PAD_X, textBaseline);

        gc.restore();
    }
}
