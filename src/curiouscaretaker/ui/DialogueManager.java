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

    public static class Line {

        public final String speaker;
        public final String text;
        public final String expression;
        public final String iconPath;
        public final Image portrait;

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

    private List<Line> lines;
    private int currentLine = 0;
    private boolean active = false;

    private final Map<String, Image> portraits = new HashMap<>();
    private final Map<String, Image> icons = new HashMap<>();

    private Font nameFont;
    private Font dialogueFont;
    private Font nextFont;

    private final double BOX_X;
    private final double BOX_Y;
    private final double BOX_WIDTH;
    private final double BOX_HEIGHT;

    private final double BOX_MARGIN = 16;
    private final double PORTRAIT_SCALE = 0.75;

    private double portraitWidth;
    private double portraitHeight;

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

        BOX_X = BOX_MARGIN;
        BOX_WIDTH = windowWidth - BOX_MARGIN * 2;
        BOX_HEIGHT = Math.max(160, portraitHeight + 30);
        BOX_Y = windowHeight - BOX_HEIGHT - BOX_MARGIN;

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
        nextFont = Font.font("Press Start 2P", 9);
    }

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

    public void startDialogue(List<Line> newLines) {

        if (newLines == null || newLines.isEmpty()) {
            return;
        }

        lines = newLines;
        currentLine = 0;
        active = true;
    }

    public void nextDialogue() {

        if (!active) {
            return;
        }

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

        Line line = lines.get(currentLine);

        gc.save();

        gc.setFill(Color.rgb(45, 45, 55));
        gc.fillRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);
        gc.strokeRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        double textX = BOX_X + 20;

        if (line.portrait != null) {
            // All six patient sprites have the face in the upper-left part.
            // Reuse that face, keeping its aspect ratio, instead of adding new art.
            double faceWidth = line.portrait.getWidth() * 0.70;
            double faceHeight = line.portrait.getHeight() * 0.78;
            double scale = 96 / Math.max(faceWidth, faceHeight);
            double width = faceWidth * scale;
            double height = faceHeight * scale;
            gc.drawImage(line.portrait, 0, 0, faceWidth, faceHeight,
                    BOX_X + 20, BOX_Y + (BOX_HEIGHT - height) / 2, width, height);
            textX = BOX_X + 135;
        } else if (line.speaker.equalsIgnoreCase("Alien")) {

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

            gc.drawImage(
                    portrait,
                    BOX_X + 15,
                    BOX_Y + (BOX_HEIGHT - drawHeight) / 2,
                    drawWidth,
                    drawHeight
            );

            textX = BOX_X + 15 + Math.max(portraitWidth, drawWidth) + 15;
        }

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

        gc.setFont(nameFont);
        gc.setFill(Color.rgb(168, 3, 242));
        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);

        gc.strokeText(line.speaker, textX, BOX_Y + 28);
        gc.fillText(line.speaker, textX, BOX_Y + 28);

        gc.setFont(dialogueFont);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        String[] words = line.text.split(" ");
        String row = "";

        double textY = BOX_Y + 53;
        double maxWidth = BOX_X + BOX_WIDTH - textX - 20;
        double maxTextY = BOX_Y + BOX_HEIGHT - 38;

        for (String word : words) {

            String testRow = row + word + " ";

            Text measure = new Text(testRow);
            measure.setFont(dialogueFont);

            if (measure.getLayoutBounds().getWidth() > maxWidth
                    && !row.isEmpty()) {

                if (textY <= maxTextY) {
                    gc.strokeText(row, textX, textY);
                    gc.fillText(row, textX, textY);
                }

                row = word + " ";
                textY += 22;

            } else {
                row = testRow;
            }
        }

        if (textY <= maxTextY) {
            gc.strokeText(row, textX, textY);
            gc.fillText(row, textX, textY);
        }

        gc.setFont(nextFont);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        gc.strokeText(
                "NEXT >",
                BOX_X + BOX_WIDTH - 95,
                BOX_Y + BOX_HEIGHT - 12
        );

        gc.fillText(
                "NEXT >",
                BOX_X + BOX_WIDTH - 95,
                BOX_Y + BOX_HEIGHT - 12
        );

        gc.restore();
    }
}
