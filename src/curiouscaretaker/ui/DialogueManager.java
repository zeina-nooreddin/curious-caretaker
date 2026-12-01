package curiouscaretaker.ui;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

// Shows conversations in a text box at the bottom of the screen
// Main starts a conversation with startDialogue(...), advances it with nextDialogue(),
// and draws it every frame with draw(...)
public class DialogueManager {

    // One line of dialogue: who says it, what they say, and which face the alien shows
    // You rarely write "new Line(...)" yourself: Dialogues.java has shortcuts for it
    public static class Line {

        public final String speaker;     // Name shown above the text, e.g. "Alien" or "Doctor"
        public final String text;        // The sentence itself
        public final String expression;  // "happy" (the default), "sad" or "surprised"

        // Normal line: the alien shows its happy face
        public Line(String speaker, String text) {
            this(speaker, text, "happy");
        }

        // Line with a chosen face. Only matters when the speaker is the Alien
        public Line(String speaker, String text, String expression) {
            this.speaker = speaker;
            this.text = text;
            this.expression = expression.toLowerCase(); // So "Happy" and "happy" both work
        }
    }

    // The conversation that is currently playing, and which line we are on
    private List<Line> lines;
    private int currentLine = 0;

    // True while a conversation is on screen. Main uses this to freeze the player
    private boolean active = false;

    // The alien's faces, looked up by expression name ("happy", "sad", ...)
    private Map<String, Image> portraits = new HashMap<>();

    // The one pixel font used for all text in the box (name, sentence and NEXT hint)
    private Font font;

    // Where the box sits, in WINDOW coordinates (not level coordinates)
    // The constructor works these out from the window size, so the box
    // always sits along the bottom edge and follows any window size
    private final double BOX_X;
    private final double BOX_Y;
    private final double BOX_WIDTH;
    private final double BOX_HEIGHT; // At least 110, and taller if the portrait needs more room

    // How big the alien's face is drawn: 1.0 = the PNG at its own size (sharpest)
    // CHANGE THIS to make the face bigger or smaller; the box grows taller to fit it
    private final double PORTRAIT_SCALE = 1.0;

    // Size of the face on screen (worked out from the PNG when the portraits load)
    private double portraitWidth, portraitHeight;

    private final double BOX_MARGIN = 16; // Gap between the box and the window edges

    // Where the font file lives (inside the fonts folder next to playerSprites)
    private final String FONT_PATH = "/curiouscaretaker/uiSprites/PressStart2P-Regular.ttf";

    // Takes the window size so the box can place itself along the bottom
    // Example: new DialogueManager(800, 600)
    public DialogueManager(double windowWidth, double windowHeight) {

        // Connecting each expression name to its image file
        // "happy" is the default face: it is used when a line doesn't pick one
        // (the portraits load first, because the box height depends on how tall the face is)
        loadPortrait("happy", "alienSmile.png");
        loadPortrait("sad", "alienSad.png");
        loadPortrait("surprised", "alienSurprise.png");

        // The faces are all the same size, so the happy one tells us the size for the layout
        Image happy = portraits.get("happy");
        portraitWidth = happy.getWidth();
        portraitHeight = happy.getHeight();

        BOX_X = BOX_MARGIN;
        BOX_WIDTH = windowWidth - BOX_MARGIN * 2;
        BOX_HEIGHT = Math.max(110, portraitHeight + 16); // 8 pixels of space above and below the face
        BOX_Y = windowHeight - BOX_HEIGHT - BOX_MARGIN;

        font = loadFont(12);
    }

    // Helper: loads one portrait from playerSprites and stores it under its expression name
    private void loadPortrait(String expression, String fileName) {
        String wanted = "/curiouscaretaker/playerSprites/" + fileName;
        URL url = getClass().getResource(wanted);

        // If the file is missing, name it in the Output window and use the front-facing
        // sprite instead, so the game still starts (and you can see exactly what is missing)
        if (url == null) {
            System.out.println("MISSING PORTRAIT FILE: " + wanted);
            url = getClass().getResource("/curiouscaretaker/playerSprites/frontStand.png");
        }
        String path = url.toExternalForm();

        // The face keeps its own shape (the old code squashed it into a 65x65 square, which made it blurry)
        // At scale 1.0 the PNG is used exactly as it is, which is the sharpest it can look
        Image image = new Image(path);
        if (PORTRAIT_SCALE != 1.0) {
            // Other sizes: same shape (true = keep proportions), with smoothing so it isn't jagged
            image = new Image(path, image.getWidth() * PORTRAIT_SCALE,
                    image.getHeight() * PORTRAIT_SCALE, true, true);
        }
        portraits.put(expression, image);
    }

    // Helper: loads the pixel font at a given size
    // If the font file can't be found, falls back to a normal font so the game still runs
    private Font loadFont(double size) {
        InputStream stream = getClass().getResourceAsStream(FONT_PATH);
        if (stream != null) {
            Font font = Font.loadFont(stream, size);
            if (font != null) {
                return font;
            }
        }
        return Font.font("Monospaced", size);
    }

    // Starts a conversation from the first line
    // Example: dialogue.startDialogue(Dialogues.HOSPITAL_INTRO);
    public void startDialogue(List<Line> newLines) {

        // Ignore empty conversations
        if (newLines == null || newLines.isEmpty()) {
            return;
        }

        lines = newLines;
        currentLine = 0;
        active = true;
    }

    // Moves to the next line. When the last line is done, the box closes
    public void nextDialogue() {

        if (!active) {
            return;
        }

        currentLine++;

        if (currentLine >= lines.size()) {
            active = false;
        }
    }

    // Closes the box right away (used when the player leaves the level)
    public void close() {
        active = false;
    }

    // True while a conversation is open
    public boolean isActive() {
        return active;
    }

    // Draws the box. Call this AFTER gc.restore() in Main so it stays fixed on the screen
    public void draw(GraphicsContext gc) {

        if (!active) {
            return;
        }

        // The line we are showing right now
        Line line = lines.get(currentLine);

        // save/restore so our fonts and colors don't leak into other drawing
        gc.save();

        // The box: dark background with a green border
        gc.setFill(Color.rgb(45, 45, 55));
        gc.fillRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);
        gc.strokeRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        // Text starts near the left edge, unless there is a portrait to make room for
        double textX = BOX_X + 20;

        // The portrait only shows when the alien is speaking
        if (line.speaker.equalsIgnoreCase("Alien")) {

            // Pick the face for this line. Unknown names fall back to happy
            Image portrait = portraits.getOrDefault(line.expression, portraits.get("happy"));

            // No background behind the face now: the picture's own see-through edges show the box
            // It sits on the left, centred up and down in the box
            gc.drawImage(portrait, BOX_X + 15, BOX_Y + (BOX_HEIGHT - portraitHeight) / 2);

            // Push the text to the right so it doesn't overlap the face
            textX = BOX_X + 15 + portraitWidth + 15;
        }

        // The speaker's name (purple with a green outline)
        gc.setFont(font);
        gc.setFill(Color.rgb(168, 3, 242));
        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);

        gc.strokeText(line.speaker, textX, BOX_Y + 28);
        gc.fillText(line.speaker, textX, BOX_Y + 28);

        // The sentence (green with a purple outline)
        gc.setFont(font);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        // Word wrapping: add words one at a time to the current row.
        // When the row would get wider than the box, draw it and start a new row
        String[] words = line.text.split(" ");
        String row = "";
        double textY = BOX_Y + 53;
        double maxWidth = BOX_X + BOX_WIDTH - textX - 20;

        for (String word : words) {

            // What the row would look like with this word added
            String testRow = row + word + " ";

            // A Text object can measure how wide the row would be in our font
            Text measure = new Text(testRow);
            measure.setFont(font);

            if (measure.getLayoutBounds().getWidth() > maxWidth && !row.isEmpty()) {
                // Too wide: draw the row we had, then start a new one with this word
                gc.strokeText(row, textX, textY);
                gc.fillText(row, textX, textY);

                row = word + " ";
                textY += 22; // Move down for the next row
            } else {
                row = testRow; // Still fits, keep building the row
            }
        }

        // Draw the last row (the loop only draws a row when the next one starts)
        gc.strokeText(row, textX, textY);
        gc.fillText(row, textX, textY);

        // The "NEXT" hint in the bottom-right corner of the box
        gc.setFont(font);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        gc.strokeText("NEXT >", BOX_X + BOX_WIDTH - 95, BOX_Y + BOX_HEIGHT - 12);
        gc.fillText("NEXT >", BOX_X + BOX_WIDTH - 95, BOX_Y + BOX_HEIGHT - 12);

        gc.restore();
    }
}
