package curiouscaretaker.ui;

import curiouscaretaker.level.Level;
import java.util.ArrayList;
import java.util.Random;

import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

// The start menu: the logo and buttons, the level select screen, the scoreboard and the history
// Everything here is in WINDOW coordinates, and Main draws it instead of the level while the menu is open
//
// Screens:  MAIN (logo + buttons)  ->  LEVELS (pick a level)
//                                  ->  SCORES (best time of every level)
//                                  ->  HISTORY (every run, newest first)
public class StartMenu {

    private enum Screen { MAIN, LEVELS, SCORES, HISTORY }

    // ---- Sizes (change these numbers to adjust the layout) ----
    private static final double LOGO_WIDTH = 520;     // How wide the logo is drawn (the height follows)
    private static final double LOGO_Y = 20;          // Gap above the logo

    // The four picture buttons on the main screen (startButton.png, scoreboardButton.png, ...)
    // BUTTON_SCALE is how big they are drawn compared to their PNG: 0.30 = 30% of its size
    // CHANGE IT to make all four bigger or smaller (they all change together, so the letters stay the same size)
    private static final double BUTTON_SCALE = 0.30;
    private static final double BUTTON_GAP = 12;      // Space between the buttons

    // BACK and MAIN MENU are drawn at this scale (smaller than the four big buttons)
    public static final double SMALL_BUTTON_SCALE = 0.20;

    private static final double CARD_WIDTH = 230;     // One level card on the level select screen
    private static final double CARD_GAP = 20;        // Space between cards
    private static final double CARD_TOP = 150;       // Where the cards start from the top of the window
    // The preview keeps the shape of the level background (768 x 432)
    private static final double PREVIEW_HEIGHT = CARD_WIDTH * Level.HEIGHT / Level.WIDTH;
    private static final double CARD_HEIGHT = PREVIEW_HEIGHT + 60; // Preview + name + best time

    // ---- Colours (the same ones the dialogue box uses) ----
    private static final Color BACKGROUND = Color.rgb(18, 14, 40);
    private static final Color PANEL = Color.rgb(45, 45, 55);
    private static final Color GREEN = Color.rgb(170, 255, 136);
    private static final Color PURPLE = Color.rgb(168, 3, 242);
    private static final Color GREY = Color.rgb(120, 120, 135);

    private final double windowWidth, windowHeight;

    private final String[] levelNames;  // For example CYBER, PLANTS, HOSPITAL
    private final Image[] previews;     // The background of each level (null = level not made yet)
    private final Image logo;
    private final double logoHeight; // How tall the logo is drawn

    private Screen screen = Screen.MAIN;
    private double mouseX = -1, mouseY = -1; // Where the mouse is, so buttons can light up

    // ---- Progress ----
    // For now this only lives while the game is open.
    // Later it should be loaded from / saved to a file for each logged-in player
    private int unlockedLevels = 1;                        // Level 1 is open, the rest wait to be won
    private final double[] bestTimes;                      // Best time of each level in seconds (-1 = none yet)
    private final ArrayList<String> history = new ArrayList<>(); // Every finished run, newest first

    // Where the buttons are (for drawing and for clicking)
    private final PictureButton startButton, scoresButton, historyButton, exitButton, backButton;

    // Little background stars, made once so they don't flicker
    private final double[] starX = new double[70];
    private final double[] starY = new double[70];
    private final double[] starAlpha = new double[70];

    // Takes the window size, the level names, and one preview picture per level (null if not built yet)
    public StartMenu(double windowWidth, double windowHeight, String[] levelNames, Image[] previews) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.levelNames = levelNames;
        this.previews = previews;

        bestTimes = new double[levelNames.length];
        for (int i = 0; i < bestTimes.length; i++) {
            bestTimes[i] = -1;
        }

        // Load the logo once at its real size only to learn its shape, then again at the wanted size
        Image original = new Image(Hud.findImage("logo.png"));
        logoHeight = LOGO_WIDTH * original.getHeight() / original.getWidth();
        logo = new Image(Hud.findImage("logo.png"), LOGO_WIDTH * Hud.SHARPNESS, logoHeight * Hud.SHARPNESS, false, true);

        startButton = PictureButton.withScale("startButton.png", BUTTON_SCALE);
        scoresButton = PictureButton.withScale("scoreboardButton.png", BUTTON_SCALE);
        historyButton = PictureButton.withScale("historyButton.png", BUTTON_SCALE);
        exitButton = PictureButton.withScale("exitButton.png", BUTTON_SCALE);

        // The four buttons sit in a column under the logo, each one centred
        // (each button is as wide as its own picture, so START is narrower than SCOREBOARD)
        double y = LOGO_Y + logoHeight + 30;
        startButton.setPosition((windowWidth - startButton.getWidth()) / 2, y);
        y += startButton.getHeight() + BUTTON_GAP;
        scoresButton.setPosition((windowWidth - scoresButton.getWidth()) / 2, y);
        y += scoresButton.getHeight() + BUTTON_GAP;
        historyButton.setPosition((windowWidth - historyButton.getWidth()) / 2, y);
        y += historyButton.getHeight() + BUTTON_GAP;
        exitButton.setPosition((windowWidth - exitButton.getWidth()) / 2, y);

        // The BACK button is the same on every other screen
        backButton = PictureButton.withScale("backButton.png", SMALL_BUTTON_SCALE);
        backButton.setPosition((windowWidth - backButton.getWidth()) / 2, windowHeight - backButton.getHeight() - 24);

        // Same seed = the same stars every time
        Random random = new Random(7);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextDouble() * windowWidth;
            starY[i] = random.nextDouble() * windowHeight;
            starAlpha[i] = 0.2 + random.nextDouble() * 0.6;
        }
    }

    // ---- Called by Main ----

    // Goes back to the first screen (logo + buttons)
    public void show() {
        screen = Screen.MAIN;
    }

    // Opens the level select screen (used after winning a level)
    public void showLevels() {
        screen = Screen.LEVELS;
    }

    // Main tells us where the mouse is so the buttons can light up
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    // Main tells us a level was won: save the time, and open the next level
    public void levelCompleted(int levelIndex, double seconds) {
        if (bestTimes[levelIndex] < 0 || seconds < bestTimes[levelIndex]) {
            bestTimes[levelIndex] = seconds;
        }
        unlockedLevels = Math.max(unlockedLevels, Math.min(levelIndex + 2, levelNames.length));
        history.add(0, levelNames[levelIndex] + "  " + Hud.formatTime(seconds));
    }

    // Handles a mouse click at (x, y)
    // Returns the number of the level the player picked (0 = first level), or -1 if no level was picked
    public int click(double x, double y) {
        switch (screen) {
            case MAIN:
                if (startButton.contains(x, y)) {
                    screen = Screen.LEVELS;
                } else if (scoresButton.contains(x, y)) {
                    screen = Screen.SCORES;
                } else if (historyButton.contains(x, y)) {
                    screen = Screen.HISTORY;
                } else if (exitButton.contains(x, y)) {
                    Platform.exit();
                }
                break;

            case LEVELS:
                if (backButton.contains(x, y)) {
                    screen = Screen.MAIN;
                }
                for (int i = 0; i < levelNames.length; i++) {
                    if (isUnlocked(i) && cardArea(i).contains(x, y)) {
                        return i; // Main starts this level
                    }
                }
                break;

            default: // SCORES and HISTORY only have a BACK button
                if (backButton.contains(x, y)) {
                    screen = Screen.MAIN;
                }
                break;
        }
        return -1;
    }

    // ---- Locked or open ----

    // The level exists (has a preview picture)
    private boolean isAvailable(int i) {
        return previews[i] != null;
    }

    // The level exists AND the player has won the one before it
    private boolean isUnlocked(int i) {
        return isAvailable(i) && i < unlockedLevels;
    }

    // ---- Drawing ----

    public void draw(GraphicsContext gc) {
        gc.save();

        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, windowWidth, windowHeight);

        for (int i = 0; i < starX.length; i++) {
            gc.setFill(Color.rgb(255, 255, 255, starAlpha[i]));
            gc.fillRect(starX[i], starY[i], 2, 2);
        }

        switch (screen) {
            case MAIN:
                drawMain(gc);
                break;
            case LEVELS:
                drawLevels(gc);
                break;
            case SCORES:
                drawScores(gc);
                break;
            case HISTORY:
                drawHistory(gc);
                break;
        }

        gc.restore();
    }

    private void drawMain(GraphicsContext gc) {
        gc.drawImage(logo, (windowWidth - LOGO_WIDTH) / 2, LOGO_Y, LOGO_WIDTH, logoHeight);

        drawPictureButton(gc, startButton);
        drawPictureButton(gc, scoresButton);
        drawPictureButton(gc, historyButton);
        drawPictureButton(gc, exitButton);
    }

    private void drawLevels(GraphicsContext gc) {
        drawTitle(gc, "SELECT LEVEL", 80);

        for (int i = 0; i < levelNames.length; i++) {
            drawCard(gc, i);
        }

        drawPictureButton(gc, backButton);
    }

    // Where the card of level i is (including its frame)
    private Rectangle2D cardArea(int i) {
        double total = levelNames.length * CARD_WIDTH + (levelNames.length - 1) * CARD_GAP;
        double firstX = (windowWidth - total) / 2;
        double x = firstX + i * (CARD_WIDTH + CARD_GAP);
        return new Rectangle2D(x - 4, CARD_TOP - 4, CARD_WIDTH + 8, CARD_HEIGHT);
    }

    // One level: the preview picture, a padlock if it is locked, the name and the best time
    private void drawCard(GraphicsContext gc, int i) {
        Rectangle2D area = cardArea(i);
        double x = area.getMinX() + 4;
        double y = CARD_TOP;
        boolean unlocked = isUnlocked(i);
        boolean hovered = unlocked && area.contains(mouseX, mouseY);

        // Frame
        gc.setFill(PANEL);
        gc.fillRect(area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight());
        gc.setStroke(hovered ? Color.WHITE : (unlocked ? GREEN : GREY));
        gc.setLineWidth(hovered ? 3 : 2);
        gc.strokeRect(area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight());

        // Preview picture of the level
        if (isAvailable(i)) {
            gc.drawImage(previews[i], x, y, CARD_WIDTH, PREVIEW_HEIGHT);
        } else {
            gc.setFill(Color.rgb(25, 25, 35));
            gc.fillRect(x, y, CARD_WIDTH, PREVIEW_HEIGHT);
            drawText(gc, "COMING SOON", x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT / 2, 10, GREY, TextAlignment.CENTER);
        }

        // Dark layer and padlock over a level that exists but is not won yet
        if (isAvailable(i) && !unlocked) {
            gc.setFill(Color.rgb(0, 0, 0, 0.7));
            gc.fillRect(x, y, CARD_WIDTH, PREVIEW_HEIGHT);
            drawPadlock(gc, x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT / 2 + 6);
            drawText(gc, "LOCKED", x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT - 14, 8, Color.rgb(200, 200, 210), TextAlignment.CENTER);
        }

        // Name and best time under the picture
        drawText(gc, levelNames[i], x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT + 20, 12,
                unlocked ? GREEN : GREY, TextAlignment.CENTER);
        if (bestTimes[i] >= 0) {
            drawText(gc, "BEST " + Hud.formatTime(bestTimes[i]), x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT + 42, 8,
                    Color.WHITE, TextAlignment.CENTER);
        }
    }

    // A simple padlock drawn with shapes, centred on (cx, cy)
    private void drawPadlock(GraphicsContext gc, double cx, double cy) {
        gc.setStroke(Color.rgb(200, 200, 210));
        gc.setLineWidth(4);
        gc.strokeArc(cx - 9, cy - 30, 18, 20, 0, 180, ArcType.OPEN); // The curved top
        gc.strokeLine(cx - 9, cy - 20, cx - 9, cy - 6);              // The two legs
        gc.strokeLine(cx + 9, cy - 20, cx + 9, cy - 6);

        gc.setFill(Color.rgb(200, 200, 210));
        gc.fillRect(cx - 14, cy - 6, 28, 22);                        // The body
        gc.setFill(Color.rgb(45, 45, 55));
        gc.fillRect(cx - 2, cy + 3, 4, 8);                           // The keyhole
    }

    private void drawScores(GraphicsContext gc) {
        drawTitle(gc, "SCOREBOARD", 80);
        drawText(gc, "BEST TIME OF EVERY LEVEL", windowWidth / 2, 125, 10, Color.WHITE, TextAlignment.CENTER);

        for (int i = 0; i < levelNames.length; i++) {
            double y = 190 + i * 50;
            String time = (bestTimes[i] >= 0) ? Hud.formatTime(bestTimes[i]) : "--:--.-";
            drawText(gc, levelNames[i], 200, y, 14, GREEN, TextAlignment.LEFT);
            drawText(gc, time, windowWidth - 200, y, 14, Color.WHITE, TextAlignment.RIGHT);
        }

        drawText(gc, "SCORES ARE ONLY KEPT WHILE THE GAME IS OPEN FOR NOW", windowWidth / 2, windowHeight - 120, 8,
                GREY, TextAlignment.CENTER);
        drawPictureButton(gc, backButton);
    }

    private void drawHistory(GraphicsContext gc) {
        drawTitle(gc, "HISTORY", 80);

        if (history.isEmpty()) {
            drawText(gc, "NO RUNS YET", windowWidth / 2, windowHeight / 2 - 20, 14, GREY, TextAlignment.CENTER);
        } else {
            // The 10 newest runs fit on the screen
            for (int i = 0; i < history.size() && i < 10; i++) {
                drawText(gc, history.get(i), 200, 140 + i * 32, 14, i == 0 ? Color.WHITE : GREEN, TextAlignment.LEFT);
            }
        }

        drawText(gc, "HISTORY IS ONLY KEPT WHILE THE GAME IS OPEN FOR NOW", windowWidth / 2, windowHeight - 120, 8,
                GREY, TextAlignment.CENTER);
        drawPictureButton(gc, backButton);
    }

    // ---- Small drawing helpers ----

    // A big title: green letters with a purple outline (like the dialogue box)
    private void drawTitle(GraphicsContext gc, String title, double y) {
        gc.setFont(Font.font("Press Start 2P", 26));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineWidth(3);
        gc.setStroke(PURPLE);
        gc.strokeText(title, windowWidth / 2, y);
        gc.setFill(GREEN);
        gc.fillText(title, windowWidth / 2, y);
    }

    // Plain text centred up and down on y
    private void drawText(GraphicsContext gc, String text, double x, double y, double size, Color color, TextAlignment align) {
        gc.setFont(Font.font("Press Start 2P", size));
        gc.setFill(color);
        gc.setTextAlign(align);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(text, x, y);
    }

    // Draws a button picture. It grows a little while the mouse is over it
    private void drawPictureButton(GraphicsContext gc, PictureButton button) {
        button.update(mouseX, mouseY);
        button.draw(gc);
    }

    // A button that is just a picture. It is also used by the Hud (the MENU and MAIN MENU buttons)
    // It grows a little while the mouse is over it, and shrinks back smoothly when the mouse leaves
    public static class PictureButton {

        private static final double GROWTH = 0.07;  // How much bigger it gets under the mouse: 0.07 = 7% bigger
        private static final double SPEED = 0.2;    // How fast it grows and shrinks (higher = faster)

        private final Image image;
        private final double width, height;  // The size it is drawn at normally
        private double x, y;                 // Its top-left corner
        private double grow = 0;             // 0 = normal size, 1 = fully grown

        private PictureButton(String fileName, double drawWidth, double drawHeight) {
            width = drawWidth;
            height = drawHeight;
            // Loaded SHARPNESS times bigger than it is drawn, so it stays sharp on Retina screens
            image = new Image(Hud.findImage(fileName), width * Hud.SHARPNESS, height * Hud.SHARPNESS, false, true);
        }

        // A button drawn at a fraction of its PNG's size (0.30 = 30% of it)
        public static PictureButton withScale(String fileName, double scale) {
            Image original = new Image(Hud.findImage(fileName));
            return new PictureButton(fileName, original.getWidth() * scale, original.getHeight() * scale);
        }

        // A button drawn at a chosen width (the height follows the picture's shape)
        public static PictureButton withWidth(String fileName, double drawWidth) {
            Image original = new Image(Hud.findImage(fileName));
            return new PictureButton(fileName, drawWidth, drawWidth * original.getHeight() / original.getWidth());
        }

        public double getWidth() { return width; }
        public double getHeight() { return height; }

        public void setPosition(double x, double y) {
            this.x = x;
            this.y = y;
        }

        // True if (px, py) is on the button. Its normal size is used, so the button
        // doesn't flicker on and off when the mouse is at its edge while it grows
        public boolean contains(double px, double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }

        // Moves the grow animation one step towards "grown" (mouse over) or "normal" (mouse away)
        public void update(double mouseX, double mouseY) {
            double target = contains(mouseX, mouseY) ? 1 : 0;
            if (grow < target) {
                grow = Math.min(target, grow + SPEED);
            } else if (grow > target) {
                grow = Math.max(target, grow - SPEED);
            }
        }

        // Draws the button, bigger by the current grow amount, growing from its centre
        public void draw(GraphicsContext gc) {
            double scale = 1 + GROWTH * grow;
            double w = width * scale;
            double h = height * scale;
            gc.drawImage(image, x - (w - width) / 2, y - (h - height) / 2, w, h);
        }
    }
}
