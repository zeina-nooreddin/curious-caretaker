package curiouscaretaker.ui;

import curiouscaretaker.core.PlayerData;
import curiouscaretaker.level.Level;

import java.util.List;
import java.util.Random;

import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

// The start menu: the login screen, the logo and buttons, the level select screen, the scoreboard and the history
// Everything here is in WINDOW coordinates, and Main draws it instead of the level while the menu is open
//
// Screens:  LOGIN (the game opens here)  ->  MAIN (logo + buttons)  ->  LEVELS (pick a level)
//                                                                   ->  SCORES (best time of every level)
//                                                                   ->  HISTORY (every run, newest first)
// LOG OUT (top right of MAIN) goes back to LOGIN
public class StartMenu {

    private enum Screen { LOGIN, MAIN, LEVELS, SCORES, HISTORY }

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

    // The login screen: two text boxes (real JavaFX controls, drawn on top of the canvas)
    // and the LOG IN / SIGN UP picture buttons (drawn on the canvas like all the other buttons)
    private static final double FIELD_WIDTH = 300;
    private static final double FIELD_HEIGHT = 38;
    private static final double LOGIN_BUTTON_SCALE = 0.25; // Size of LOG IN and SIGN UP compared to their PNGs
    private static final double LOGIN_BUTTON_GAP = 20;     // Space between the two
    private static final double CHECKBOX_SIZE = 22;        // The "I AM AN ALIEN" tick box

    // The alien test: a 3x3 grid of pictures (in uiSprites/captcha). The player must click EVERY picture that has the alien
    // There are TWO banks of pictures. Each time the test opens, a few pictures are picked at random from the
    // alien bank (MIN_ALIENS to MAX_ALIENS of them) and the rest of the grid is filled from the empty bank, then shuffled
    // (to add a picture: put the PNG in the folder and add its name to the right bank. Keep at least
    //  MAX_ALIENS pictures in the alien bank and 9 - MIN_ALIENS in the empty bank)
    // THESE NAMES MUST MATCH THE FILES in uiSprites/captcha: if you delete a picture, delete its name here too
    // (a name with no file makes the game stop with "Missing image")
    private static final String[] ALIEN_BANK = {
        "alienStoreroom", "alienForest", "alienJunkyard", "alienSwamp"
    };
    private static final String[] EMPTY_BANK = {
        "emptyPipes", "emptyShop", "emptyRuins", "emptyPlayground",
        "emptyDesert", "emptySubway", "emptySnow", "emptyStreet"
    };
    private static final int MIN_ALIENS = 2;
    private static final int MAX_ALIENS = 4;
    private static final double TILE_SIZE = 110; // One picture of the grid
    private static final double TILE_GAP = 8;    // Space between pictures
    private static final double VERIFY_BUTTON_WIDTH = 180; // The VERIFY button under the grid (its height follows the picture's shape)

    // Style of the text boxes (CSS written as text), in the same colours as the rest of the game
    private static final String FIELD_STYLE = "-fx-background-color: #2d2d37; -fx-text-fill: #aaff88; "
            + "-fx-prompt-text-fill: #787887; -fx-border-color: #aaff88; -fx-border-width: 2; "
            + "-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px;";

    private static final String SECRET_NAME = "???"; // The level with this name is the secret one

    private static final double CARD_WIDTH = 230;     // One level card on the level select screen
    private static final double CARD_GAP = 20;        // Space between cards
    private static final double CARD_TOP = 110;       // Where the cards start from the top of the window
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

    private Screen screen = Screen.LOGIN; // The game opens on the login screen
    private double mouseX = -1, mouseY = -1; // Where the mouse is, so buttons can light up

    // ---- Players and progress ----
    // Accounts, scores, history and which levels are open all come from this object, which reads and saves them in files
    private final PlayerData data;

    // ---- Login screen ----
    private final TextField userField = new TextField();
    private final PasswordField passField = new PasswordField(); // Shows dots instead of the letters
    private final PictureButton loginButton, signUpButton;
    private final double fieldX, userY, passY, checkY, buttonsY; // Where the boxes and buttons sit (the canvas writes the labels next to them)

    // ---- "Prove you are an alien" ----
    private boolean alienProven = false;       // The box is ticked: LOG IN and SIGN UP work
    private boolean testOpen = false;          // The picture window is showing
    private final Random random = new Random();
    private final Image[] alienImages = new Image[ALIEN_BANK.length]; // Every picture of the alien bank
    private final Image[] emptyImages = new Image[EMPTY_BANK.length]; // Every picture of the empty bank
    private final Image[] gridImage = new Image[9];                   // The picture shown in each slot of the grid right now
    private final boolean[] gridHasAlien = new boolean[9];            // Does that picture have the alien?
    private final boolean[] picked = new boolean[9];                  // Did the player click that slot?
    private final Rectangle2D testPanel;       // The window with the pictures
    private final PictureButton verifyButton;  // verifyButton.png, under the grid

    private String message = "";                           // The red error text under the buttons
    private final Rectangle2D logOutArea;                  // The LOG OUT link on the main screen

    // Where the buttons are (for drawing and for clicking)
    private final PictureButton startButton, scoresButton, historyButton, exitButton, backButton;

    // Little background stars, made once so they don't flicker
    private final double[] starX = new double[70];
    private final double[] starY = new double[70];
    private final double[] starAlpha = new double[70];

    // Takes the window size, the level names, and one preview picture per level (null if not built yet)
    // root is where the login text boxes are added (add the canvas to root BEFORE making the menu,
    // or the canvas would be on top of the text boxes and cover them)
    public StartMenu(Group root, double windowWidth, double windowHeight, String[] levelNames, Image[] previews, PlayerData data) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.levelNames = levelNames;
        this.previews = previews;
        this.data = data;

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
        Random starRandom = new Random(7);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = starRandom.nextDouble() * windowWidth;
            starY[i] = starRandom.nextDouble() * windowHeight;
            starAlpha[i] = 0.2 + starRandom.nextDouble() * 0.6;
        }

        // The LOG OUT link: a clickable rectangle in the top right corner of the main screen
        logOutArea = new Rectangle2D(windowWidth - 130, 12, 114, 26);

        // ---- The login controls ----
        // Under the logo: username box, password box, then the two buttons side by side
        fieldX = (windowWidth - FIELD_WIDTH) / 2;
        userY = LOGO_Y + logoHeight + 50;
        passY = userY + 70;
        checkY = passY + FIELD_HEIGHT + 20;
        buttonsY = checkY + CHECKBOX_SIZE + 22;

        // The picture window: the title and the grid, the VERIFY button under the grid, and the cancel line under that
        // (its height follows the button's, so a bigger button makes the window taller)
        verifyButton = PictureButton.withWidth("verifyButton.png", VERIFY_BUTTON_WIDTH);
        double panelHeight = 486 + verifyButton.getHeight();
        testPanel = new Rectangle2D((windowWidth - 440) / 2, (windowHeight - panelHeight) / 2, 440, panelHeight);
        verifyButton.setPosition((windowWidth - verifyButton.getWidth()) / 2, tileArea(8).getMaxY() + 18);

        // Load the pictures once, at SHARPNESS times their drawn size so they stay sharp
        for (int i = 0; i < ALIEN_BANK.length; i++) {
            alienImages[i] = loadTile(ALIEN_BANK[i]);
        }
        for (int i = 0; i < EMPTY_BANK.length; i++) {
            emptyImages[i] = loadTile(EMPTY_BANK[i]);
        }

        userField.setPromptText("NAME");
        passField.setPromptText("PASSWORD");
        for (TextField field : new TextField[] {userField, passField}) {
            field.setStyle(FIELD_STYLE);
            field.setPrefSize(FIELD_WIDTH, FIELD_HEIGHT);
        }
        userField.setLayoutX(fieldX);
        userField.setLayoutY(userY);
        passField.setLayoutX(fieldX);
        passField.setLayoutY(passY);

        // The two buttons side by side, the pair centred
        loginButton = PictureButton.withScale("loginButton.png", LOGIN_BUTTON_SCALE);
        signUpButton = PictureButton.withScale("signUpButton.png", LOGIN_BUTTON_SCALE);
        double buttonsX = (windowWidth - (loginButton.getWidth() + LOGIN_BUTTON_GAP + signUpButton.getWidth())) / 2;
        loginButton.setPosition(buttonsX, buttonsY);
        signUpButton.setPosition(buttonsX + loginButton.getWidth() + LOGIN_BUTTON_GAP, buttonsY);

        // Enter in the name box jumps to the password box. Enter in the password box logs in
        userField.setOnAction(event -> passField.requestFocus());
        passField.setOnAction(event -> logIn());

        root.getChildren().addAll(userField, passField);
        showLoginControls(true);
    }

    // Shows or hides the two login text boxes (they are only wanted on the login screen)
    // Disabled too, so a hidden box can't keep the keyboard
    private void showLoginControls(boolean shown) {
        for (javafx.scene.Node control : new javafx.scene.Node[] {userField, passField}) {
            control.setVisible(shown);
            control.setDisable(!shown);
        }
    }

    // ---- The alien test ----

    // Loads one picture of the captcha folder, SHARPNESS times bigger than it is drawn so it stays sharp
    private Image loadTile(String name) {
        return new Image(Hud.findImage("captcha/" + name + ".png"),
                TILE_SIZE * Hud.SHARPNESS, TILE_SIZE * Hud.SHARPNESS, false, true);
    }

    // A list of the numbers 0 .. count-1 in random order (used to pick pictures without picking one twice)
    private int[] shuffledNumbers(int count) {
        int[] numbers = new int[count];
        for (int i = 0; i < count; i++) {
            numbers[i] = i;
        }
        for (int i = count - 1; i > 0; i--) { // Swap each number with a random earlier one
            int j = random.nextInt(i + 1);
            int swap = numbers[i];
            numbers[i] = numbers[j];
            numbers[j] = swap;
        }
        return numbers;
    }

    // Opens the picture window with a new random grid, and nothing picked yet
    // (the text boxes hide so they don't sit on top of the window)
    private void openTest() {
        // How many of the 9 pictures have the alien this time: MIN_ALIENS to MAX_ALIENS
        int aliens = MIN_ALIENS + random.nextInt(MAX_ALIENS - MIN_ALIENS + 1);

        // The first slots get that many different pictures from the alien bank, the rest from the empty bank
        int[] alienOrder = shuffledNumbers(ALIEN_BANK.length);
        int[] emptyOrder = shuffledNumbers(EMPTY_BANK.length);
        for (int slot = 0; slot < 9; slot++) {
            if (slot < aliens) {
                gridImage[slot] = alienImages[alienOrder[slot]];
                gridHasAlien[slot] = true;
            } else {
                gridImage[slot] = emptyImages[emptyOrder[slot - aliens]];
                gridHasAlien[slot] = false;
            }
            picked[slot] = false;
        }

        // Shuffle the slots so the alien pictures are not always at the start
        for (int slot = 8; slot > 0; slot--) {
            int other = random.nextInt(slot + 1);
            Image image = gridImage[slot];
            gridImage[slot] = gridImage[other];
            gridImage[other] = image;
            boolean has = gridHasAlien[slot];
            gridHasAlien[slot] = gridHasAlien[other];
            gridHasAlien[other] = has;
        }

        testOpen = true;
        showLoginControls(false);
    }

    private void closeTest() {
        testOpen = false;
        showLoginControls(true);
    }

    // Where the picture in a slot (0-8) sits in the window
    private Rectangle2D tileArea(int slot) {
        double gridWidth = 3 * TILE_SIZE + 2 * TILE_GAP;
        double x = (windowWidth - gridWidth) / 2 + (slot % 3) * (TILE_SIZE + TILE_GAP);
        double y = testPanel.getMinY() + 90 + (slot / 3) * (TILE_SIZE + TILE_GAP);
        return new Rectangle2D(x, y, TILE_SIZE, TILE_SIZE);
    }

    // A click while the picture window is open: a picture, VERIFY, or outside the window to cancel
    private void clickTest(double x, double y) {
        for (int slot = 0; slot < 9; slot++) {
            if (tileArea(slot).contains(x, y)) {
                picked[slot] = !picked[slot]; // Click again to un-pick
                return;
            }
        }
        if (verifyButton.contains(x, y)) {
            // Right = every picture with the alien is picked and no other picture is
            boolean allRight = true;
            for (int slot = 0; slot < 9; slot++) {
                if (picked[slot] != gridHasAlien[slot]) {
                    allRight = false;
                }
            }
            alienProven = allRight;
            message = allRight ? "" : "HUMAN DETECTED! TRY AGAIN";
            closeTest();
        } else if (!testPanel.contains(x, y)) {
            closeTest(); // Clicked outside: cancel
        }
    }

    // ---- Logging in and out ----

    // LOG IN button (or Enter in the password box)
    private void logIn() {
        if (!alienProven) {
            message = "PROVE YOU ARE AN ALIEN FIRST";
            return;
        }
        finishLogin(data.login(userField.getText(), passField.getText()));
    }

    // SIGN UP button: makes a new account with what is typed in the boxes
    private void signUp() {
        if (!alienProven) {
            message = "PROVE YOU ARE AN ALIEN FIRST";
            return;
        }
        finishLogin(data.register(userField.getText(), passField.getText()));
    }

    // PlayerData answers null if it worked, or the sentence to show if it did not
    private void finishLogin(String error) {
        if (error != null) {
            message = error;
            return;
        }
        message = "";
        userField.clear();
        passField.clear(); // Never keep the password in the box
        showLoginControls(false);
        screen = Screen.MAIN;
    }

    // LOG OUT link: forgets the player and goes back to the login screen
    private void logOut() {
        data.logout();
        message = "";
        alienProven = false; // Whoever logs in next has to prove it again
        showLoginControls(true);
        screen = Screen.LOGIN;
        userField.requestFocus();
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

    // Main tells us a level was won: the time is saved in the file (and the next level opens)
    public void levelCompleted(int levelIndex, double seconds) {
        data.addRun(levelIndex, seconds);
    }

    // Handles a mouse click at (x, y)
    // Returns the number of the level the player picked (0 = first level), or -1 if no level was picked
    public int click(double x, double y) {
        switch (screen) {
            case LOGIN:
                if (testOpen) {
                    clickTest(x, y);
                } else if (checkboxArea().contains(x, y)) {
                    if (alienProven) {
                        alienProven = false;  // Clicking a ticked box un-ticks it
                    } else {
                        openTest();
                    }
                } else if (loginButton.contains(x, y)) {
                    logIn();
                } else if (signUpButton.contains(x, y)) {
                    signUp();
                }
                break;

            case MAIN:
                if (logOutArea.contains(x, y)) {
                    logOut();
                } else if (startButton.contains(x, y)) {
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
                        return i; // Main starts this level (and does nothing if it is not built yet)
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

    // The level has a preview picture (a card without one says COMING SOON)
    private boolean isAvailable(int i) {
        return previews[i] != null;
    }

    // The secret level is the one named "???" in Main's LEVEL_NAMES. It sits alone in a second row
    private boolean isSecret(int i) {
        return levelNames[i].equals(SECRET_NAME);
    }

    // A normal level opens when the player has won the one before it
    // The secret level opens only when EVERY other level has been won (its best time is not -1)
    private boolean isUnlocked(int i) {
        if (isSecret(i)) {
            for (int other = 0; other < levelNames.length; other++) {
                if (!isSecret(other) && data.getBestTime(other) < 0) {
                    return false; // Some level is still not won
                }
            }
            return true;
        }
        return i < data.getUnlockedLevels(levelNames.length);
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
            case LOGIN:
                drawLogin(gc);
                break;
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

    // The logo, the words next to the text boxes, and the error message
    // (the two text boxes are JavaFX controls, drawn by JavaFX on top of the canvas)
    private void drawLogin(GraphicsContext gc) {
        gc.drawImage(logo, (windowWidth - LOGO_WIDTH) / 2, LOGO_Y, LOGO_WIDTH, logoHeight);

        drawText(gc, "NAME", fieldX, userY - 12, 10, GREEN, TextAlignment.LEFT);
        drawText(gc, "PASSWORD", fieldX, passY - 12, 10, GREEN, TextAlignment.LEFT);

        drawCheckbox(gc);

        double textY = buttonsY + loginButton.getHeight() + 34;
        if (!message.isEmpty()) {
            drawText(gc, message, windowWidth / 2, textY, 10, Color.rgb(255, 110, 110), TextAlignment.CENTER);
        }

        drawPictureButton(gc, loginButton);
        drawPictureButton(gc, signUpButton);

        if (testOpen) {
            drawTest(gc);
        }
    }

    // The clickable row of the checkbox (the box and its words)
    private Rectangle2D checkboxArea() {
        return new Rectangle2D(fieldX, checkY, FIELD_WIDTH, CHECKBOX_SIZE);
    }

    // The "I AM AN ALIEN" tick box
    private void drawCheckbox(GraphicsContext gc) {
        boolean hovered = !testOpen && checkboxArea().contains(mouseX, mouseY);

        gc.setFill(PANEL);
        gc.fillRect(fieldX, checkY, CHECKBOX_SIZE, CHECKBOX_SIZE);
        gc.setStroke(hovered ? Color.WHITE : GREEN);
        gc.setLineWidth(2);
        gc.strokeRect(fieldX + 1, checkY + 1, CHECKBOX_SIZE - 2, CHECKBOX_SIZE - 2);

        if (alienProven) {
            // The tick
            gc.setStroke(GREEN);
            gc.setLineWidth(4);
            gc.strokeLine(fieldX + 5, checkY + 12, fieldX + 10, checkY + 17);
            gc.strokeLine(fieldX + 10, checkY + 17, fieldX + 18, checkY + 6);
        }

        drawText(gc, alienProven ? "ALIEN CONFIRMED" : "I AM AN ALIEN", fieldX + CHECKBOX_SIZE + 12,
                checkY + CHECKBOX_SIZE / 2, 10, alienProven ? GREEN : Color.WHITE, TextAlignment.LEFT);
    }

    // The picture window, drawn over the whole login screen
    private void drawTest(GraphicsContext gc) {
        gc.setFill(Color.rgb(0, 0, 0, 0.75));
        gc.fillRect(0, 0, windowWidth, windowHeight);

        gc.setFill(PANEL);
        gc.fillRect(testPanel.getMinX(), testPanel.getMinY(), testPanel.getWidth(), testPanel.getHeight());
        gc.setStroke(GREEN);
        gc.setLineWidth(3);
        gc.strokeRect(testPanel.getMinX(), testPanel.getMinY(), testPanel.getWidth(), testPanel.getHeight());

        double centre = windowWidth / 2;
        drawText(gc, "ALIEN TEST", centre, testPanel.getMinY() + 34, 20, GREEN, TextAlignment.CENTER);
        drawText(gc, "CLICK EVERY PICTURE WITH THE ALIEN", centre, testPanel.getMinY() + 66, 10, Color.WHITE, TextAlignment.CENTER);

        // The 3x3 grid. A picked picture gets a thick green frame, a green tint and a tick
        for (int slot = 0; slot < 9; slot++) {
            Rectangle2D area = tileArea(slot);
            gc.drawImage(gridImage[slot], area.getMinX(), area.getMinY(), TILE_SIZE, TILE_SIZE);

            boolean hovered = area.contains(mouseX, mouseY);
            if (picked[slot]) {
                gc.setFill(Color.rgb(170, 255, 136, 0.25));
                gc.fillRect(area.getMinX(), area.getMinY(), TILE_SIZE, TILE_SIZE);
                gc.setStroke(GREEN);
                gc.setLineWidth(4);
                gc.strokeRect(area.getMinX() + 2, area.getMinY() + 2, TILE_SIZE - 4, TILE_SIZE - 4);

                gc.setLineWidth(4); // The tick, top right
                double tx = area.getMaxX() - 26, ty = area.getMinY() + 14;
                gc.strokeLine(tx, ty + 6, tx + 5, ty + 11);
                gc.strokeLine(tx + 5, ty + 11, tx + 14, ty);
            } else {
                gc.setStroke(hovered ? Color.WHITE : Color.rgb(25, 25, 35));
                gc.setLineWidth(hovered ? 3 : 2);
                gc.strokeRect(area.getMinX() + 1, area.getMinY() + 1, TILE_SIZE - 2, TILE_SIZE - 2);
            }
        }

        // The VERIFY button (it grows a little under the mouse, like the other buttons)
        drawPictureButton(gc, verifyButton);

        drawText(gc, "CLICK OUTSIDE TO CANCEL", centre, testPanel.getMaxY() - 16, 8, GREY, TextAlignment.CENTER);
    }

    private void drawMain(GraphicsContext gc) {
        gc.drawImage(logo, (windowWidth - LOGO_WIDTH) / 2, LOGO_Y, LOGO_WIDTH, logoHeight);

        // Who is playing (top left) and the LOG OUT link (top right, white while the mouse is over it)
        drawText(gc, "PLAYER: " + data.getCurrentUser(), 16, logOutArea.getMinY() + logOutArea.getHeight() / 2, 10,
                GREEN, TextAlignment.LEFT);
        drawText(gc, "LOG OUT", windowWidth - 16, logOutArea.getMinY() + logOutArea.getHeight() / 2, 10,
                logOutArea.contains(mouseX, mouseY) ? Color.WHITE : GREY, TextAlignment.RIGHT);

        drawPictureButton(gc, startButton);
        drawPictureButton(gc, scoresButton);
        drawPictureButton(gc, historyButton);
        drawPictureButton(gc, exitButton);
    }

    private void drawLevels(GraphicsContext gc) {
        drawTitle(gc, "SELECT LEVEL", 64);

        for (int i = 0; i < levelNames.length; i++) {
            drawCard(gc, i);
        }

        drawPictureButton(gc, backButton);
    }

    // Where the card of level i is (including its frame)
    // The normal levels sit in one row. The secret level is centred in a second row, under the middle one
    private Rectangle2D cardArea(int i) {
        int inFirstRow = 0; // How many normal levels share the first row
        for (int j = 0; j < levelNames.length; j++) {
            if (!isSecret(j)) {
                inFirstRow++;
            }
        }
        double top = CARD_TOP;
        double x;
        if (isSecret(i)) {
            top += CARD_HEIGHT + CARD_GAP;
            x = (windowWidth - CARD_WIDTH) / 2;
        } else {
            double total = inFirstRow * CARD_WIDTH + (inFirstRow - 1) * CARD_GAP;
            x = (windowWidth - total) / 2 + i * (CARD_WIDTH + CARD_GAP);
        }
        return new Rectangle2D(x - 4, top - 4, CARD_WIDTH + 8, CARD_HEIGHT);
    }

    // One level: the preview picture, a padlock if it is locked, the name and the best time
    private void drawCard(GraphicsContext gc, int i) {
        Rectangle2D area = cardArea(i);
        double x = area.getMinX() + 4;
        double y = area.getMinY() + 4;
        boolean unlocked = isUnlocked(i);
        boolean hovered = unlocked && area.contains(mouseX, mouseY); // White frame under the mouse

        // Frame
        gc.setFill(PANEL);
        gc.fillRect(area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight());
        gc.setStroke(hovered ? Color.WHITE : (unlocked ? GREEN : GREY));
        gc.setLineWidth(hovered ? 3 : 2);
        gc.strokeRect(area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight());

        // Preview picture of the level
        // The secret level stays a mystery (a plain dark box) until it is unlocked
        boolean mystery = isSecret(i) && !unlocked;
        if (isAvailable(i) && !mystery) {
            gc.drawImage(previews[i], x, y, CARD_WIDTH, PREVIEW_HEIGHT);
        } else {
            gc.setFill(Color.rgb(25, 25, 35));
            gc.fillRect(x, y, CARD_WIDTH, PREVIEW_HEIGHT);
            if (!mystery) {
                drawText(gc, "COMING SOON", x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT / 2, 10, GREY, TextAlignment.CENTER);
            }
        }

        // Dark layer and padlock over a level that is not unlocked yet
        // (the secret level always shows its padlock, even though it is not built yet)
        if (!unlocked && (isAvailable(i) || isSecret(i))) {
            gc.setFill(Color.rgb(0, 0, 0, 0.7));
            gc.fillRect(x, y, CARD_WIDTH, PREVIEW_HEIGHT);
            drawPadlock(gc, x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT / 2 + 6);
            String hint = isSecret(i) ? "FINISH ALL LEVELS" : "LOCKED";
            drawText(gc, hint, x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT - 14, 8, Color.rgb(200, 200, 210), TextAlignment.CENTER);
        }

        // Name and best time under the picture
        drawText(gc, levelNames[i], x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT + 20, 12,
                unlocked ? GREEN : GREY, TextAlignment.CENTER);
        double best = data.getBestTime(i); // The current player's best time (-1 = none yet)
        if (best >= 0) {
            drawText(gc, "BEST " + Hud.formatTime(best), x + CARD_WIDTH / 2, y + PREVIEW_HEIGHT + 42, 8,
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

    // The 3 fastest players of every level
    private void drawScores(GraphicsContext gc) {
        drawTitle(gc, "SCOREBOARD", 70);
        drawText(gc, "FASTEST PLAYERS OF EVERY LEVEL", windowWidth / 2, 112, 10, Color.WHITE, TextAlignment.CENTER);

        double y = 150;
        for (int level = 0; level < levelNames.length; level++) {
            if (isSecret(level)) {
                continue; // The secret level has no times
            }
            drawText(gc, levelNames[level], 100, y, 12, GREEN, TextAlignment.LEFT);
            y += 26;

            List<PlayerData.Run> top = data.getTopRuns(level, 3);
            if (top.isEmpty()) {
                drawText(gc, "NO TIMES YET", 130, y, 10, GREY, TextAlignment.LEFT);
                y += 26;
            }
            for (int i = 0; i < top.size(); i++) {
                PlayerData.Run run = top.get(i);
                drawText(gc, (i + 1) + ". " + run.user, 130, y, 10, Color.WHITE, TextAlignment.LEFT);
                drawText(gc, Hud.formatTime(run.seconds), windowWidth - 100, y, 10, Color.WHITE, TextAlignment.RIGHT);
                y += 26;
            }
            y += 12; // Space before the next level
        }

        drawText(gc, "SAVED ON THIS COMPUTER", windowWidth / 2, windowHeight - 100, 8, GREY, TextAlignment.CENTER);
        drawPictureButton(gc, backButton);
    }

    // Every run of the current player, newest first
    private void drawHistory(GraphicsContext gc) {
        drawTitle(gc, "HISTORY", 70);
        drawText(gc, "PLAYER: " + data.getCurrentUser(), windowWidth / 2, 112, 10, Color.WHITE, TextAlignment.CENTER);

        List<PlayerData.Run> history = data.getHistory();
        if (history.isEmpty()) {
            drawText(gc, "NO RUNS YET", windowWidth / 2, windowHeight / 2 - 20, 14, GREY, TextAlignment.CENTER);
        } else {
            // The 10 newest runs fit on the screen
            for (int i = 0; i < history.size() && i < 10; i++) {
                PlayerData.Run run = history.get(i);
                String level = (run.level < levelNames.length) ? levelNames[run.level] : "LEVEL " + (run.level + 1);
                drawText(gc, level, 200, 155 + i * 30, 14, i == 0 ? Color.WHITE : GREEN, TextAlignment.LEFT);
                drawText(gc, Hud.formatTime(run.seconds), windowWidth - 200, 155 + i * 30, 14,
                        i == 0 ? Color.WHITE : GREEN, TextAlignment.RIGHT);
            }
        }

        drawText(gc, "SAVED ON THIS COMPUTER", windowWidth / 2, windowHeight - 100, 8, GREY, TextAlignment.CENTER);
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

        private static final double GROWTH = 0.10;  // How much bigger it gets under the mouse: 0.10 = 10% bigger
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