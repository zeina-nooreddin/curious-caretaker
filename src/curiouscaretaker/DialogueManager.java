package curiouscaretaker;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LayanAlia
 */
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class DialogueManager {

    private String[] speakers;
    private String[] dialogues;

    private int currentLine = 0;
    private boolean active = false;

    private Image alienPortrait;
    private Font nameFont;
    private Font dialogueFont;
    private Font nextFont;

    private final double BOX_X = 125;
    private final double BOX_Y = 550;
    private final double BOX_WIDTH = 550;
    private final double BOX_HEIGHT = 115;

    public DialogueManager() {

        alienPortrait = new Image(getClass()
                .getResource("/curiouscaretaker/playerSprites/frontStand.png")
                .toExternalForm());

        Font.loadFont(getClass()
                .getResourceAsStream("/curiouscaretaker/fonts/PressStart2P-Regular.ttf"), 12);

        nameFont = Font.font("Press Start 2P", 12);
        dialogueFont = Font.font("Press Start 2P", 12);
        nextFont = Font.font("Press Start 2P", 9);
    }

    public void startDialogue(String[] speakers, String[] dialogues) {

        if (speakers == null || dialogues == null ||
                speakers.length == 0 ||
                speakers.length != dialogues.length) {
            return;
        }

        this.speakers = speakers;
        this.dialogues = dialogues;

        currentLine = 0;
        active = true;
    }

    public void nextDialogue() {

        if (!active) {
            return;
        }

        currentLine++;

        if (currentLine >= dialogues.length) {
            active = false;
        }
    }

    public boolean isActive() {
        return active;
    }

    public void draw(GraphicsContext gc) {

        if (!active) {
            return;
        }

        gc.save();

        gc.setFill(Color.rgb(45, 45, 55));
        gc.fillRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);
        gc.strokeRect(BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT);

        boolean alienSpeaking = speakers[currentLine].equalsIgnoreCase("Alien");

        double textX = BOX_X + 20;

        if (alienSpeaking) {

            gc.setFill(Color.rgb(90, 90, 100));
            gc.fillRect(BOX_X + 10, BOX_Y + 15, 75, 85);

            gc.drawImage(alienPortrait, BOX_X + 15, BOX_Y + 25, 65, 65);

            textX = BOX_X + 100;
        }

        gc.setFont(nameFont);
        gc.setFill(Color.rgb(168, 3, 242));
        gc.setStroke(Color.rgb(170, 255, 136));
        gc.setLineWidth(1.5);

        gc.strokeText(speakers[currentLine], textX, BOX_Y + 28);
        gc.fillText(speakers[currentLine], textX, BOX_Y + 28);

        gc.setFont(dialogueFont);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        String[] words = dialogues[currentLine].split(" ");
        String line = "";
        double textY = BOX_Y + 53;
        double maxWidth = BOX_X + BOX_WIDTH - textX - 20;

        for (String word : words) {

            String testLine = line + word + " ";

            Text testText = new Text(testLine);
            testText.setFont(dialogueFont);

            if (testText.getLayoutBounds().getWidth() > maxWidth
                    && !line.isEmpty()) {

                gc.strokeText(line, textX, textY);
                gc.fillText(line, textX, textY);

                line = word + " ";
                textY += 22;

            } else {
                line = testLine;
            }
        }

        gc.strokeText(line, textX, textY);
        gc.fillText(line, textX, textY);

        gc.setFont(nextFont);
        gc.setFill(Color.rgb(170, 255, 136));
        gc.setStroke(Color.rgb(168, 3, 242));
        gc.setLineWidth(1.5);

        gc.strokeText("NEXT ▶", BOX_X + BOX_WIDTH - 95,
                BOX_Y + BOX_HEIGHT - 12);

        gc.fillText("NEXT ▶", BOX_X + BOX_WIDTH - 95,
                BOX_Y + BOX_HEIGHT - 12);

        gc.restore();
    }
}