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

public class DialogueManager {

    // Each line packages the speaker, words, expression and optional picture together.
    public static class Line {

        public final String speaker;
        public final String text;
        public final String expression;  // Which alien face to show ("happy", "sad", "surprised")
        public final String iconPath;    // A small picture next to the text (used for the file explanations)
        public final Image portrait;     // A patient's face (null = none)

        public Line(String speaker, String text) {
            this(speaker, text, "happy", null);
        }

        public Line(String speaker, String text, String expression) {
            this(speaker, text, expression, null);
        }

        public Line(String speaker, String text, String expression, String iconPath) {
            this(speaker, text, expression, iconPath, null);
        }

        public Line(String speaker, String text, String expression, String iconPath, Image portrait) {
            this.speaker = speaker;
            this.text = text;
            this.expression = expression == null ? "happy" : expression.toLowerCase();
            this.iconPath = iconPath;
            this.portrait = portrait;
        }
    }

    // Track the conversation that's open and the line currently displayed.
    private List<Line> lines;
    private int currentLine = 0;
    private boolean active = false;

    // Keep portraits and icons in memory so they can be reused between frames.
    private final Map<String, Image> portraits = new HashMap<>();
    private final Map<String, Image> icons = new HashMap<>();

    private Font nameFont;
    private Font dialogueFont;
    private Font nextFont;

    // The colors of the box. The speaker's name AND the "NEXT >" hint share the same two colors
    // (purple with a green outline), so change them here and both change together
    private static final Color NAME_FILL = Color.rgb(168, 3, 242);
    private static final Color NAME_STROKE = Color.rgb(170, 255, 136);

    // The sentence is the other way around (green with a purple outline)
    private static final Color TEXT_FILL = Color.rgb(170, 255, 136);
    private static final Color TEXT_STROKE = Color.rgb(168, 3, 242);

    private final double BOX_X;
    private final double BOX_Y;
    private final double BOX_WIDTH;
    private final double BOX_HEIGHT;

    private final double BOX_MARGIN = 16;

    // 1.0 = the alien's face is drawn at its real size (the biggest it can be while fitting in the box)
    // Make it smaller (like 0.75) for a smaller face
    private final double PORTRAIT_SCALE = 1.0;

    // The biggest a patient's face is drawn, in pixels (width or height, whichever is larger)
    // Kept a little smaller than the alien's face so the two look about the same size next to each other
    private final double PATIENT_FACE_SIZE = 84;

    private double portraitWidth;
    private double portraitHeight;

    // Load the character art and font, then size the dialogue box to the window.
    public DialogueManager(double windowWidth, double windowHeight) {

        loadPortrait("happy", "alienSmile.png");
        loadPortrait("sad", "alienSad.png");
        loadPortrait("surprised", "alienSurprise.png");

        Image happy = portraits.get("happy");

        double maxPortraitHeight = 100;

        double scale = Math.min(
                PORTRAIT_SCALE,
                maxPortraitHeight / happy.getHeight()
        );

        portraitWidth = happy.getWidth() * scale;
        portraitHeight = happy.getHeight() * scale;

        // The box sits at the bottom of the window, BELOW the level (the level ends at y = 496)
        // Its height is fixed at 110 so it never covers the map: 640 - 110 - 16 = 514
        // (A taller box would start above 496 and hide the bottom of the level)
        BOX_X = BOX_MARGIN;
        BOX_WIDTH = windowWidth - BOX_MARGIN * 2;
        BOX_HEIGHT = 110;
        BOX_Y = windowHeight - BOX_HEIGHT - BOX_MARGIN;

        // Loads the pixel font from the uiSprites folder (the name below is what the font calls itself)
        try (InputStream fontFile = getClass().getResourceAsStream(
                "/curiouscaretaker/uiSprites/PressStart2P-Regular.ttf")) {

            if (fontFile != null) {
                Font.loadFont(fontFile, 12);
            }

        } catch (Exception e) {
            System.out.println("Could not load dialogue font.");
        }

        nameFont = Font.font("Press Start 2P", 12);
        dialogueFont = Font.font("Press Start 2P", 12);
        nextFont = Font.font("Press Start 2P", 12);
    }

    // Loads one alien face. If the file is missing we fall back to the standing sprite
    private void loadPortrait(String expression, String fileName) {

        URL url = getClass().getResource(
                "/curiouscaretaker/playerSprites/" + fileName);

        if (url == null) {
            url = getClass().getResource(
                    "/curiouscaretaker/playerSprites/frontStand.png");
        }

        if (url == null) {
            throw new IllegalStateException("Missing alien portrait: " + fileName);
        }

        portraits.put(expression, new Image(url.toExternalForm()));
    }

    // Loads a small picture the first time it is needed, then remembers it
    private Image loadIcon(String path) {

        if (!icons.containsKey(path)) {

            URL url = getClass().getResource(path);

            if (url == null) {
                System.out.println("Missing file icon: " + path);
                return null;
            }

            icons.put(path, new Image(url.toExternalForm()));
        }

        return icons.get(path);
    }

    // Opens a conversation at its first line (does nothing if there are no lines)
    public void startDialogue(List<Line> newLines) {

        if (newLines == null || newLines.isEmpty()) {
            return;
        }

        // Start every new conversation from its first line.
        lines = newLines;
        currentLine = 0;
        active = true;
    }

    // Moves on to the next line, and closes the box after the last one
    public void nextDialogue() {

        if (!active) {
            return;
        }

        // Space advances the conversation; close the box when there are no lines left.
        currentLine++;

        if (currentLine >= lines.size()) {
            close();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void close() {
        active = false;
        currentLine = 0;
        lines = null;
    }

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

        // Text starts near the left edge, unless there is a picture to make room for
        double textX = BOX_X + 20;

        // The alien's face and the patients' faces share the same column on the left,
        // so the text starts at the same spot no matter who is talking
        double faceColumn = Math.max(portraitWidth, PATIENT_FACE_SIZE);

        // Patient faces are cropped from their existing artwork and shown beside the text.
        if (line.portrait != null) {
            // All six patient sprites have the face in the upper-left part.
            // Reuse that face, keeping its aspect ratio, instead of adding new art.
            double faceWidth = line.portrait.getWidth() * 0.70;
            double faceHeight = line.portrait.getHeight() * 0.78;
            double scale = PATIENT_FACE_SIZE / Math.max(faceWidth, faceHeight);
            double width = faceWidth * scale;
            double height = faceHeight * scale;

            // Centered inside the face column, and centered vertically inside the box
            gc.drawImage(line.portrait, 0, 0, faceWidth, faceHeight,
                    BOX_X + 15 + (faceColumn - width) / 2, BOX_Y + (BOX_HEIGHT - height) / 2, width, height);
            textX = BOX_X + 15 + faceColumn + 15;
        // Match the alien portrait to the expression chosen for this line.
        } else if (line.speaker.equalsIgnoreCase("Alien")) {

            // Pick the face for this line. Unknown names fall back to happy
            Image portrait = portraits.get(line.expression);

            if (portrait == null) {
                portrait = portraits.get("happy");
            }

            double imageScale = Math.min(
                    PORTRAIT_SCALE,
                    100.0 / portrait.getHeight()
            );

            double drawWidth = portrait.getWidth() * imageScale;
            double drawHeight = portrait.getHeight() * imageScale;

            // The face is centered inside the face column, and centered vertically inside the box
            // (if a face were ever wider than the column, the column grows so the text never overlaps it)
            double column = Math.max(faceColumn, drawWidth);

            gc.drawImage(
                    portrait,
                    BOX_X + 15 + (column - drawWidth) / 2,
                    BOX_Y + (BOX_HEIGHT - drawHeight) / 2,
                    drawWidth,
                    drawHeight
            );

            // Push the text to the right so it doesn't overlap the face
            textX = BOX_X + 15 + column + 15;
        }

        // A small picture (file icon) on the left, with the text pushed to the right of it
        // Instruction lines can show an item picture next to the explanation.
        if (line.iconPath != null) {

            Image icon = loadIcon(line.iconPath);

            if (icon != null) {

                double iconSize = 48;

                gc.drawImage(
                        icon,
                        BOX_X + 25,
                        BOX_Y + (BOX_HEIGHT - iconSize) / 2,
                        iconSize,
                        iconSize
                );

                textX = BOX_X + 95;
            }
        }

        // The speaker's name (purple with a green outline)
        // Purple speaker name with a lime outline.
        gc.setFont(nameFont);
        gc.setFill(NAME_FILL);
        gc.setStroke(NAME_STROKE);
        gc.setLineWidth(1.5);

        gc.strokeText(line.speaker, textX, BOX_Y + 28);
        gc.fillText(line.speaker, textX, BOX_Y + 28);

        // The sentence (green with a purple outline)
        // Lime dialogue text with a purple outline.
        gc.setFont(dialogueFont);
        gc.setFill(TEXT_FILL);
        gc.setStroke(TEXT_STROKE);
        gc.setLineWidth(1.5);

        // Word wrapping: add words one at a time to the current row.
        // When the row would get wider than the box, draw it and start a new row
        String[] words = line.text.split(" ");
        String row = "";

        double textY = BOX_Y + 53;
        double maxWidth = BOX_X + BOX_WIDTH - textX - 20;

        // Rows below this would run out of the box (or over "NEXT >"), so they are not drawn
        // The box fits the name and TWO rows of text, so keep each line to two rows
        double maxTextY = BOX_Y + BOX_HEIGHT - 28;

        for (String word : words) {

            // What the row would look like with this word added
            String testRow = row + word + " ";

            // A Text object can measure how wide the row would be in our font
            Text measure = new Text(testRow);
            measure.setFont(dialogueFont);

            if (measure.getLayoutBounds().getWidth() > maxWidth
                    && !row.isEmpty()) {

                // Too wide: draw the row we had, then start a new one with this word
                if (textY <= maxTextY) {
                    gc.strokeText(row, textX, textY);
                    gc.fillText(row, textX, textY);
                }

                row = word + " ";
                textY += 22; // Move down for the next row

            } else {
                row = testRow; // Still fits, keep building the row
            }
        }

        // Draw the last row (the loop only draws a row when the next one starts)
        if (textY <= maxTextY) {
            gc.strokeText(row, textX, textY);
            gc.fillText(row, textX, textY);
        }

        // The "NEXT >" hint in the bottom-right corner of the box (12 px, same size as the name, so it is easy to see)
        // It uses the SAME colors as the speaker's name (purple with a green outline) on purpose
        gc.setFont(nextFont);
        gc.setFill(NAME_FILL);
        gc.setStroke(NAME_STROKE);
        gc.setLineWidth(1.5);

        gc.strokeText(
                "NEXT >",
                BOX_X + BOX_WIDTH - 100,
                BOX_Y + BOX_HEIGHT - 14
        );

        gc.fillText(
                "NEXT >",
                BOX_X + BOX_WIDTH - 100,
                BOX_Y + BOX_HEIGHT - 14
        );

        gc.restore();
    }
}
