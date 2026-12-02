package curiouscaretaker;

import curiouscaretaker.ui.Dialogues;
import curiouscaretaker.ui.DialogueManager;
import curiouscaretaker.ui.Hud;
import curiouscaretaker.ui.StartMenu;
import curiouscaretaker.level.LevelBuilder;
import curiouscaretaker.level.Level;
import curiouscaretaker.level.SpaceLevel;
import curiouscaretaker.level.WardLevel;
import curiouscaretaker.core.PlayerData;
import curiouscaretaker.core.SoundManager;
import curiouscaretaker.core.InputHandler;
import curiouscaretaker.entities.Player;
import curiouscaretaker.entities.Patient;

import java.net.URL;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    // Window width and height
    private final int WIDTH = 800;
    private final int HEIGHT = 640;

    // Space kept free above the level for the hearts, the timer and the MENU button
    private final double LEVEL_TOP = 64;

    // The names shown on the level select screen, in order
    // (to add a level: add its name here and a case for it in buildLevel)
    // The level named "???" is the secret one: it unlocks after every other level is won
    private final String[] LEVEL_NAMES = {"CYBER", "GARDEN", "HOSPITAL", "???"};

    // What the game is showing right now: the start menu, or a level being played
    private enum State {
        MENU, PLAYING
    }

    private State state = State.MENU;

    // These are fields (not local variables) so the level can be rebuilt to restart it
    private Level level;
    private Player player;

    private int currentLevel = 0; // Which level is being played (0 = the first)

    private boolean paused = false;
    private boolean resultSaved = false;   // So a win is only saved to the menu once
    private int lastHearts;                // The player's hearts last frame, to notice when one is lost (hurt sound)
    // Prevent the level-complete conversation from opening more than once.
    private boolean endingShown = false;
    // Remember whether this level has already shown its first-mistake reaction.
    private boolean mistakeShown = false;

    private StartMenu menu;
    private DialogueManager dialogue;

    private SoundManager sound = new SoundManager(); // Background music

    // The folder (inside levelSprites) of each level, in the same order as LEVEL_NAMES (null = no pictures yet)
    // Only used for the menu preview of levels that are not built yet: it looks for background.png in that folder
    private final String[] LEVEL_FOLDERS = {"cyber", "garden", "ward", null};

    // The picture shown on a level's card in the menu
    // A built level gives its own background. For a level that is not built yet we load background.png
    // from its folder instead (null = no picture, the card says COMING SOON)
    private Image previewFor(int index) {
        Level built = buildLevel(index);
        if (built != null) {
            return built.getBackground();
        }
        if (LEVEL_FOLDERS[index] == null) {
            return null;
        }
        URL url = Main.class.getResource("/curiouscaretaker/levelSprites/" + LEVEL_FOLDERS[index] + "/background.png");
        if (url == null) {
            return null; // No background.png in that folder yet
        }
        // Loaded SHARPNESS times bigger than the level is drawn, so it stays sharp (the height follows)
        return new Image(url.toExternalForm(), Level.WIDTH * Hud.SHARPNESS, 0, true, true);
    }

    // Makes the level with this number. Returns null for levels that are not made yet
    private Level buildLevel(int index) {

        switch (index) {

            case 0:
                return LevelBuilder.buildCyber();
            case 1:
                return LevelBuilder.buildGarden();
            case 2:
                return LevelBuilder.buildWard();
            case 3:
                return LevelBuilder.buildSpace(); // The secret level ("???")
            default:
                return null;
        }
    }

    // The conversation that plays when a level opens (null = this level has none yet)
    // The text itself lives in Dialogues.java
    private List<DialogueManager.Line> introFor(int index) {

        switch (index) {

            case 0:
                return Dialogues.CYBER_INTRO;
            case 1:
                return Dialogues.GARDEN_INTRO;
            case 2:
                return Dialogues.HOSPITAL_INTRO;
            case 3:
                return Dialogues.SPACE_INTRO;
            default:
                return null;
        }
    }

    // The conversation that plays when a level is won, before the LEVEL COMPLETE message (null = none)
    // The text itself lives in Dialogues.java
    private List<DialogueManager.Line> endingFor(int index) {

        switch (index) {

            case 0:
                return Dialogues.CYBER_DONE;

            case 1:
                return Dialogues.GARDEN_DONE;

            case 2:
                return Dialogues.HOSPITAL_DONE;

            default:
                return null;
        }
    }

    // The conversation that plays when the player makes a mistake and loses a heart (null = none)
    // Cyber: wrong bin. Garden: stepping in oil. Hospital: wrong supply
    // The text itself lives in Dialogues.java
    // Pick the short heart-loss reaction that matches this level.
    private List<DialogueManager.Line> mistakeFor(int index) {

        switch (index) {

            case 0:
                return Dialogues.CYBER_WRONG_BIN;

            case 1:
                return Dialogues.GARDEN_OIL;

            case 2:
                return Dialogues.HOSPITAL_WRONG_ITEM;

            default:
                return null;
        }
    }

    // Builds a fresh level with a fresh player (full hearts, files back in place, timer at zero)
    // playIntro = true opens the level's opening dialogue (false for "try again" after a game over)
    private void startLevel(int index, boolean playIntro) {

        Level newLevel = buildLevel(index);

        if (newLevel == null) {
            return; // This level is not built yet: clicking its card does nothing
        }

        currentLevel = index;
        level = newLevel;

        player = new Player(0, 0);
        level.start(player); // puts the player at the level's start point
        lastHearts = player.getHearts();

        paused = false;
        resultSaved = false;
        endingShown = false;
        mistakeShown = false;

        dialogue.close(); // No leftover conversation from before

        sound.playLevel(index); // This level's music (keeps playing if it is a restart)

        state = State.PLAYING;

        // The opening dialogue pops up as soon as the level opens
        // The player stands still and the timer waits until the last line is closed
        if (playIntro) {
            dialogue.startDialogue(introFor(index)); // Does nothing if there is no intro
        }
    }

    // Starts the level that is being played again: full hearts, timer at zero, everything back in place
    // No opening dialogue (you have heard it), except in the last level, which is nothing BUT dialogue
    private void restartLevel() {
        startLevel(currentLevel, level instanceof SpaceLevel);
    }

    // Back to the start menu (the level is thrown away)
    private void goToMenu(boolean showLevels) {

        state = State.MENU;
        paused = false;

        dialogue.close();

        sound.playMenu();

        if (showLevels) {
            menu.showLevels();
        } else {
            menu.show();
        }
    }

    @Override
    public void start(Stage primaryStage) {

        primaryStage.setTitle("Curious Caretaker");

        // Creating the window for the game
        Group root = new Group();
        Scene scene = new Scene(root);

        primaryStage.setScene(scene);
        // The layout is fixed (it is not dynamic), so the window can not be resized
        primaryStage.setResizable(false);

        // Creating an InputHandler object to handle inputs
        InputHandler input = new InputHandler(scene);

        // Keyboard shortcuts while a level is being played: M opens / closes the pause screen, R restarts the level
        // (KEY_RELEASED, so holding the key down does not flicker. addEventHandler adds to the InputHandler
        // above instead of replacing it. In the menu these keys do nothing, so typing in the login boxes is safe)
        scene.addEventHandler(KeyEvent.KEY_RELEASED, event -> {
            if (state != State.PLAYING) {
                return;
            }
            if (event.getCode() == KeyCode.M && !level.isFailed() && !level.isComplete()) {
                paused = !paused;
            } else if (event.getCode() == KeyCode.R) {
                restartLevel();
            }
        });

        // The dialogue box places itself along the bottom of the window
        // (made before the menu, because it also loads the pixel font the menu uses)
        // DialogueManager draws the conversation box, faces, and styled text.
        dialogue = new DialogueManager(WIDTH, HEIGHT);

        // The hearts, the timer and the MENU button along the top of the window
        Hud hud = new Hud(WIDTH, HEIGHT, LEVEL_TOP);

        // The start menu needs a preview picture for each level: the level's own background
        Image[] previews = new Image[LEVEL_NAMES.length];

        for (int i = 0; i < LEVEL_NAMES.length; i++) {
            previews[i] = previewFor(i);
        }
        // Creating our canvas so that we can use GraphicsContext to render our images
        // (added to root BEFORE the menu, because the menu adds its login text boxes to root and they must be on top)
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Accounts and scores are read from (and saved to) files in the player's home folder
        menu = new StartMenu(root, WIDTH, HEIGHT, LEVEL_NAMES, previews, new PlayerData());

        // Centre the 768x432 level horizontally, below the top bar
        double levelX = (WIDTH - Level.WIDTH) / 2.0;
        double levelY = LEVEL_TOP;

        // The mouse moving makes the buttons grow when it is over them
        scene.setOnMouseMoved(event -> {

            menu.mouseMoved(event.getX(), event.getY());
            hud.mouseMoved(event.getX(), event.getY());
        });

        // Mouse clicks
        scene.setOnMouseClicked(event -> {

            double x = event.getX();
            double y = event.getY();

            if (state == State.MENU) {

                // The menu returns the level the player picked (or -1 if they clicked something else)
                int picked = menu.click(x, y);

                if (picked >= 0) {
                    startLevel(picked, true);
                }

            } else if (dialogue.isActive()) {
                // A conversation is open: clicks do nothing (Space moves it on)

                return;

            } else if (level.isFailed()) {
                // Game over: any click tries again (no intro this time)

                restartLevel();

            } else if (level.isComplete()) {
                goToMenu(true);                 // Level won: any click goes to the level select
            } else if (paused) {
                // The PAUSED screen: only its three buttons work (the MENU button is greyed out)
                if (hud.isReturnClicked(x, y)) {
                    paused = false;             // RETURN: back to the game
                } else if (hud.isRestartClicked(x, y)) {
                    restartLevel();             // RESTART: the level starts again
                } else if (hud.isMainMenuClicked(x, y)) {
                    goToMenu(false);
                }
            } else if (hud.isMenuClicked(x, y)) {
                paused = true;                  // MENU opens the PAUSED screen
            }
        });

        sound.playMenu(); // The game opens on the start menu, so its music starts now

        // Setting up the game loop
        AnimationTimer gameLoop = new AnimationTimer() {

            private boolean previousSpace = false; // So one tap of Space = one line
            private long lastNanos = 0; // When the last frame happened (for the timer)

            @Override
            public void handle(long currentNanoTime) {

                // Seconds since the last frame (capped, so a long freeze doesn't add a huge jump to the timer)
                double seconds = (lastNanos == 0)
                        ? 0
                        : Math.min((currentNanoTime - lastNanos) / 1e9, 0.1);

                lastNanos = currentNanoTime;

                // Count a fresh Space press once so holding it won't skip all the lines.
                boolean spaceJustPressed =
                        input.spacePressed && !previousSpace;

                previousSpace = input.spacePressed;

                // Clearing the whole window in normal window coordinates
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                // The music gets quieter while the game is paused
                sound.setQuiet(state == State.PLAYING && paused);

                // In the menu there is no level at all: just draw the menu
                if (state == State.MENU) {

                    menu.draw(gc);
                    return;
                }

                // When the final speech closes, the secret level begins the portal animation.
                if (level instanceof SpaceLevel && !paused && !dialogue.isActive()) {
                    ((SpaceLevel) level).finish();
                }

                // The game is frozen while paused, after a game over, or after winning
                boolean failed = level.isFailed();
                boolean complete = !failed && level.isComplete();

                // The first frame of a win: tell the menu the time (it unlocks the next level)
                if (complete && !resultSaved) {

                    resultSaved = true;
                    if (!(level instanceof SpaceLevel)) {
                        menu.levelCompleted(currentLevel, level.getTime()); // The secret level has no time to save
                    }
                }

                // A win opens the ending conversation first: the LEVEL COMPLETE message waits until it is closed
                // Let any conversation already on screen finish before showing the level ending.
                if (complete && !endingShown && !dialogue.isActive()) {

                    endingShown = true;
                    dialogue.startDialogue(endingFor(currentLevel));
                }

                // Space moves a conversation on to its next line (and closes it after the last line)
                if (!paused && !failed
                        && spaceJustPressed && dialogue.isActive()) {

                    dialogue.nextDialogue();
                }

                boolean frozen = paused || failed || complete;

                // Moving the origin to where the level sits in the window
                gc.save();
                gc.translate(levelX, levelY);

                // Nothing moves while the game is frozen or someone is talking (the timer waits too)
                if (frozen || dialogue.isActive()) {

                    player.stop();

                } else {
                    // Remember the mistakes before the update, so we can tell if the PLAYER just caused a new one
                    // (a patient's clock running out is a mistake too, but it is counted later, in addTime)
                    int mistakesBefore = level.getMistakes();

                    level.update(player, input);   // Movement, pick-ups, deliveries and hazards

                    boolean hurtByPlayer = level.getMistakes() > mistakesBefore;

                    // Hospital: a conversation opens when the player talks to a patient or finishes treating one
                    // The hospital reports who spoke or was treated; Main chooses their dialogue.
                    if (level instanceof WardLevel) {
                        WardLevel ward = (WardLevel) level;
                        Patient talkedTo = ward.takeTalkedPatient();
                        Patient treated = ward.takeTreatedPatient();
                        if (!level.isFailed()) {
                            if (talkedTo != null) {
                                dialogue.startDialogue(Dialogues.patientConversation(talkedTo, false));
                            } else if (treated != null) {
                                dialogue.startDialogue(Dialogues.patientConversation(treated, true));
                            }
                        }
                    }

                    // Fewer hearts than last frame = the player was just hurt: play the hurt sound once
                    if (player.getHearts() < lastHearts) {
                        sound.playHurt();
                    }
                    lastHearts = player.getHearts();
                    // The timer only runs while the game is really being played
                    if (!dialogue.isActive()) {
                        level.addTime(seconds); // Patient clocks wait while their conversation is open.
                    }
                    // Show one short reaction for the first mistake in each level, unless it is game over.
                    // Not on the last heart (the GAME OVER message takes over) and not over another conversation
                    // To show it for EVERY mistake, remove the "!mistakeShown" part
                    if (hurtByPlayer && !mistakeShown && !level.isFailed() && !dialogue.isActive()) {

                        mistakeShown = true;

                        dialogue.startDialogue(mistakeFor(currentLevel)); // Does nothing if this level has none
                    }
                }

                level.draw(gc); // Draws the level AND the player, sorted by depth

                // Put the origin back
                gc.restore();

                // Everything below is drawn in window coordinates, so it comes after restore
                hud.draw(gc, player, level.getTime());

                dialogue.draw(gc);

                if (level.isFailed()) {
                    hud.drawMessage(gc, "GAME OVER", "Click anywhere to try again");
                } else if (complete && !dialogue.isActive() && level instanceof SpaceLevel) {
                    hud.drawMessage(gc, "THE END", "Thank you for playing - click to continue");
                } else if (complete && !dialogue.isActive()) {
                    hud.drawMessage(gc, "LEVEL COMPLETE", "Time " + Hud.formatTime(level.getTime()) + " - click to continue");
                } else if (paused) {
                    hud.drawPauseMessage(gc, "PAUSED", "Click RETURN or press M to resume");
                    hud.drawPauseButtons(gc); // The MENU button is NOT drawn again here, so the dark layer greys it out
                }
            }
        };

        // Starting the game loop and showing the stage
        gameLoop.start();
        primaryStage.show();
    }

    // JavaFX calls this when the window closes
    @Override
    public void stop() {
        sound.stopAll();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
