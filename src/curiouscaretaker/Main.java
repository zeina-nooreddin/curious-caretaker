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

    private final int WIDTH = 800;
    private final int HEIGHT = 640;

    private final double LEVEL_TOP = 64;

    // The names shown on the level select screen, in order
    // (to add a level: add its name here and a case for it in buildLevel)
    // The level named "???" is the secret one: it unlocks after every other level is won
    private final String[] LEVEL_NAMES = {"CYBER", "GARDEN", "HOSPITAL", "???"};

    private enum State {
        MENU, PLAYING
    }

    private State state = State.MENU;

    private Level level;
    private Player player;

    private int currentLevel = 0;

    private boolean paused = false;
    private boolean resultSaved = false;   // So a win is only saved to the menu once
    private int lastHearts;                // The player's hearts last frame, to notice when one is lost (hurt sound)
    private boolean endingShown = false;
    private int previousMistakes = 0;

    private StartMenu menu;
    private DialogueManager dialogue;

    private SoundManager sound = new SoundManager();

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

    private void startLevel(int index, boolean playIntro) {

        Level newLevel = buildLevel(index);

        if (newLevel == null) {
            return;
        }

        currentLevel = index;
        level = newLevel;

        player = new Player(0, 0);
        level.start(player);
        lastHearts = player.getHearts();

        paused = false;
        resultSaved = false;
        endingShown = false;
        previousMistakes = level.getMistakes();

        dialogue.close();

        sound.playLevel(index);

        state = State.PLAYING;

        if (playIntro) {
            dialogue.startDialogue(introFor(index));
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

        Group root = new Group();
        Scene scene = new Scene(root);

        primaryStage.setScene(scene);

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
        dialogue = new DialogueManager(WIDTH, HEIGHT);

        Hud hud = new Hud(WIDTH, HEIGHT, LEVEL_TOP);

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

        scene.setOnMouseMoved(event -> {

            menu.mouseMoved(event.getX(), event.getY());
            hud.mouseMoved(event.getX(), event.getY());
        });

        scene.setOnMouseClicked(event -> {

            double x = event.getX();
            double y = event.getY();

            if (state == State.MENU) {

                int picked = menu.click(x, y);

                if (picked >= 0) {
                    startLevel(picked, true);
                }

            } else if (dialogue.isActive()) {

                return;

            } else if (level.isFailed()) {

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

        sound.playMenu();

        AnimationTimer gameLoop = new AnimationTimer() {

            private boolean previousSpace = false;
            private long lastNanos = 0;

            @Override
            public void handle(long currentNanoTime) {

                double seconds = (lastNanos == 0)
                        ? 0
                        : Math.min((currentNanoTime - lastNanos) / 1e9, 0.1);

                lastNanos = currentNanoTime;

                boolean spaceJustPressed =
                        input.spacePressed && !previousSpace;

                previousSpace = input.spacePressed;

                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                sound.setQuiet(state == State.PLAYING && paused);

                if (state == State.MENU) {

                    menu.draw(gc);
                    return;
                }

                // The secret level is only a conversation: once the last line is closed, the level ends
                if (level instanceof SpaceLevel && !paused && !dialogue.isActive()) {
                    ((SpaceLevel) level).finish();
                }

                // The game is frozen while paused, after a game over, or after winning
                boolean failed = level.isFailed();
                boolean complete = !failed && level.isComplete();

                if (complete && !resultSaved) {

                    resultSaved = true;
                    if (!(level instanceof SpaceLevel)) {
                        menu.levelCompleted(currentLevel, level.getTime()); // The secret level has no time to save
                    }
                }

                if (complete && !endingShown && !dialogue.isActive()) {

                    endingShown = true;
                    dialogue.startDialogue(endingFor(currentLevel));
                }

                if (!paused && !failed
                        && spaceJustPressed && dialogue.isActive()) {

                    dialogue.nextDialogue();
                }

                boolean frozen = paused || failed || complete;

                gc.save();
                gc.translate(levelX, levelY);

                if (frozen || dialogue.isActive()) {

                    player.stop();

                } else {
                    level.update(player, input);   // Movement, pick-ups, deliveries and hazards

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
                    if (!dialogue.isActive()) {
                        level.addTime(seconds); // Patient clocks wait while their conversation is open.
                    }
                    if (level.getMistakes() > previousMistakes) {

                        previousMistakes = level.getMistakes();

                        if (currentLevel == 0 && previousMistakes == 1 && !level.isFailed()) {

                            dialogue.startDialogue(
                                    Dialogues.CYBER_WRONG_BIN
                            );
                        }
                    }
                }

                level.draw(gc);

                gc.restore();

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

        gameLoop.start();
        primaryStage.show();
    }

    @Override
    public void stop() {
        sound.stopAll();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
