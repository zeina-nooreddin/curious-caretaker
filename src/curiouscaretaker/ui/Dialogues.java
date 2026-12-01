package curiouscaretaker.ui;

import java.util.Arrays;
import java.util.List;

import curiouscaretaker.ui.DialogueManager.Line;

// All the dialogue in the game lives here, grouped by level, so Main and the entities stay clean
// DialogueManager only DISPLAYS a conversation, this file only STORES them
//
// To play a conversation:  dialogue.startDialogue(Dialogues.CYBER_INTRO);
// To add a conversation:   copy one of the lists below, rename it, and change the lines
public class Dialogues {

    // This class only holds data, so nobody should create an object from it
    private Dialogues() {
    }

    // ---- Shortcuts so each line is short to write ----
    // alien("Hello!")            -> Alien with the default (happy) face
    // alien("Hello!", "sad")     -> Alien with a chosen face: "happy", "sad" or "surprised"
    // system("Hello!")           -> the computer / system voice (no portrait)
    // doctor("Hello!")           -> Doctor (no portrait)
    // Need another speaker? Copy one of these and change the name
    private static Line alien(String text) {
        return new Line("Alien", text);
    }

    private static Line alien(String text, String expression) {
        return new Line("Alien", text, expression);
    }

    private static Line system(String text) {
        return new Line("System", text);
    }

    private static Line doctor(String text) {
        return new Line("Doctor", text);
    }

    // =====================================================
    //  CYBER LEVEL
    // =====================================================

    // Plays when the level starts (placeholder text: replace it with your real story)
    public static final List<Line> CYBER_INTRO = Arrays.asList(
            alien("Whoa... what is this place?", "surprised"),
            system("Welcome, caretaker. The files here are a mess."),
            alien("I can sort them! Where do they go?", "happy"),
            system("Put each file in the correct bin. Wrong bins cost you a heart.")
    );
    
        // =====================================================
    //  SECRET LEVEL (space): the alien's thoughts (placeholder text: replace it with your real story)
    // =====================================================

    public static final List<Line> SPACE_INTRO = Arrays.asList(
            alien("So this is what's out here...", "surprised"),
            alien("Files, flowers, patients. I looked after all of it.", "happy"),
            alien("I only came to look around, you know."),
            alien("But everyone needed someone to care for them."),
            alien("Maybe that's why I'm so curious about this place.", "happy"),
            alien("Time to float home... for now.", "sad")
    );

    // Said when the player puts a file in the wrong bin
    public static final List<Line> CYBER_WRONG_BIN = Arrays.asList(
            system("That file doesn't belong there."),
            alien("Oops! I'll try again.", "sad")
    );

    // Plays when every file is sorted
    public static final List<Line> CYBER_DONE = Arrays.asList(
            system("All files sorted. Well done, caretaker!"),
            alien("That was fun!")
    );

    // =====================================================
    //  PLANTS LEVEL
    // =====================================================

    // (add the plants conversations here)

    // =====================================================
    //  HOSPITAL LEVEL
    // =====================================================

    // Plays when the level starts
    public static final List<Line> HOSPITAL_INTRO = Arrays.asList(
            alien("Where am I? This place looks strange...", "surprised"),
            doctor("Welcome to the clinic! We need your help."),
            alien("What can I do to help?", "happy"),
            doctor("Please deliver the correct medicine to each patient.")
    );

    // EXAMPLE patient: what they say before and after the player helps them
    // Replace the text and rename these for your real patients
    public static final List<Line> BURN_PATIENT_ASK = Arrays.asList(
            doctor("Ouch! My arm got burned."),
            alien("Oh no! I'll find something to cool it down.", "sad")
    );

    public static final List<Line> BURN_PATIENT_THANKS = Arrays.asList(
            doctor("That feels so much better. Thank you!"),
            alien("Happy to help!")
    );

    // Said when the player brings the wrong medicine
    public static final List<Line> HOSPITAL_WRONG_ITEM = Arrays.asList(
            doctor("Hmm, that doesn't seem right."),
            alien("Oops! Let me try again.", "surprised")
    );
}
