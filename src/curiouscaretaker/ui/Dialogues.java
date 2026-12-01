package curiouscaretaker.ui;

import java.util.Arrays;
import java.util.List;
import curiouscaretaker.ui.DialogueManager.Line;
import curiouscaretaker.entities.Patient;

public class Dialogues {

    private Dialogues() {
    }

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

    private static Line grandma(String text) {
        return new Line("Grandma", text);
    }

    private static Line kid(String text) {
        return new Line("Kid", text);
    }

    private static Line man(String text) {
        return new Line("Man", text);
    }

    private static Line file(String text, String imageName) {
        return new Line(
                "System",
                text,
                "happy",
                "/curiouscaretaker/levelSprites/cyber/" + imageName
        );
    }

    // Supply IDs match the six patients created in LevelBuilder.buildWard().
    // Keep the request tied to getNeed(), so the story and delivery rules agree.
    public static List<Line> patientConversation(Patient patient, boolean thanks) {
        String name;
        String greeting;
        String request;
        String thankYou;
        switch (patient.getNeed()) {
            case "IV":
                name = "Grandma";
                greeting = "Oh, hello, sweetheart. Such a lovely little visitor!";
                request = "Could you fetch my IV from the IV stand, dear? The doctor is expecting it.";
                thankYou = "Thank you, darling. You have such a caring heart!";
                break;
            case "icePack":
                name = "Kid";
                greeting = "Whoa! A real alien! Are you here to rescue me?";
                request = "My arm is all ouchy. Please bring an ice pack from the wardrobe!";
                thankYou = "Brrr! That's better! You're my favorite space hero!";
                break;
            case "medicine":
                name = "Student";
                greeting = "Hi! I was studying when I started feeling unwell.";
                request = "The doctor asked for my medicine. Could you get it from the medicine shelf?";
                thankYou = "Thanks! You're getting an A-plus in kindness from me.";
                break;
            case "ointment":
                name = "Coach";
                greeting = "Hey, little teammate. I could use an assist!";
                request = "Bring the ointment from the first-aid cabinet. That's our next play.";
                thankYou = "Great teamwork! Best assist of the day, little champ.";
                break;
            case "vaccine":
                name = "Traveler";
                greeting = "Hello, fellow traveler! Is this your first visit to our world?";
                request = "Please fetch the vaccine from the supply cart for the doctor.";
                thankYou = "Thank you! May your next adventure be full of kind people.";
                break;
            default:
                name = "Dad";
                greeting = "Hey, space buddy. Got a minute for a thirsty dad?";
                request = "Some water from the doctor's desk, please. My jokes are dry enough already!";
                thankYou = "Ahh, much better! That was out-of-this-world service.";
                break;
        }
        if (thanks) {
            return Arrays.asList(
                    new Line(name, thankYou, "happy", null, patient.getDialoguePortrait()),
                    alien("Hehe! Happy to help!", "happy"));
        }
        return Arrays.asList(
                new Line(name, greeting, "happy", null, patient.getDialoguePortrait()),
                new Line(name, request, "happy", null, patient.getDialoguePortrait()),
                alien("On my way! I'll bring it right back.", "happy"));
    }

    public static final List<Line> CYBER_INTRO = Arrays.asList(
            alien("Woahhh! Where am I? So many glowing boxes!", "surprised"),

            system("Welcome, little alien!! You have entered the corrupted mainframe!!"),

            alien("Corrupted?! Oh no! What happened here?", "sad"),

            system("Harmful files have disrupted the system..."),

            alien("Ooo! Can I help sort these files and fix everything?", "happy"),

            system("Certainly! Follow these steps to restore the mainframe."),

            file("STEP 1: Collect important files and place them in the SAVE BIN.",
                    "filePhoto.png"),

            file("STEP 2: Collect unneeded files and place them in the RECYCLE BIN.",
                    "fileBinder.png"),

            file("STEP 3: Collect harmful files and place them in the BIOHAZARD BIN.",
                    "fileCorrupted.png"),

            system("STEP 4: Use the WASD to move and J to interact."),

            system("Be careful! Wrong deliveries cost one heart."),

            alien("Hehe! I'm ready to save the day!", "happy")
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

    public static final List<Line> CYBER_WRONG_BIN = Arrays.asList(
            system("Incorrect bin! One heart has been lost."),
            alien("Aww, my little heart! I'll be more careful.", "sad")
    );

    public static final List<Line> CYBER_DONE = Arrays.asList(
            system("Mainframe restored! All files have been sorted."),
            alien("Yippee! We made this place safe again!", "happy"),
            alien("Even a tiny alien can make a big difference hahaS!", "happy")
    );

    public static final List<Line> GARDEN_INTRO = Arrays.asList(
            alien("Ooo! Pretty plants! Wait... why so gloomy?", "surprised"),

            system("Welcome to the Garden Dimension, cute little alien!"),

            system("Pollution has damaged this beautiful garden..."),

            alien("Oh nooo! Poor little plant babies!", "sad"),

            system("You must help restore the garden by following these steps."),

            system("STEP 1: Find the thirsty plants that need water."),

            system("STEP 2: Collect water and bring it to the thirsty plants."),

            system("STEP 3: Collect waste and place it in the recycling bins."),

            system("STEP 4: Use the WASD to move and J to interact."),

            system("STEP 5: Avoid oil spills! They will cost you one heart."),

            alien("Don't worry, little leaves! I'm here!", "happy")
    );

    public static final List<Line> GARDEN_PLANT = Arrays.asList(
            alien("Aww, this little plant looks thirsty!", "sad"),
            alien("Let's find it some water!", "happy")
    );

    public static final List<Line> GARDEN_WATERED = Arrays.asList(
            alien("Look at youuu! You're growing again!", "happy"),
            alien("Hehe! Such a happy little plant!", "happy")
    );

    public static final List<Line> GARDEN_WASTE = Arrays.asList(
            alien("Huh? Trash in such a pretty place?", "surprised"),
            alien("Not on my watch! Recycle time!", "happy")
    );

    public static final List<Line> GARDEN_OIL = Arrays.asList(
            alien("Eek! Sticky stuff! That was a bad idea!", "sad")
    );

    public static final List<Line> GARDEN_DONE = Arrays.asList(
            system("The garden is recovering! Balance has been restored."),
            alien("Hehe! Look at all these happy plants!", "happy"),
            alien("Taking care of a world makes my heart grow too!", "happy")
    );

    public static final List<Line> HOSPITAL_INTRO = Arrays.asList(
            alien("Woahhh! Why are so many humans lying down?", "surprised"),

            doctor("Welcome to our clinic, little traveler!"),

            doctor("We've had so many patients today..."),

            alien("Oh no! Are they all feeling yucky?", "sad"),

            doctor("I'm afraid so. We could use some help."),

            alien("I have two tiny hands! Will those work? Hehe!", "happy"),

            doctor("Of course! Every little bit of help matters."),

            doctor("Follow these steps to help our patients."),

            doctor("STEP 1: Approach each patient and listen to their needs."),

            doctor("STEP 2: Find the medical supplies assigned to them."),

            doctor("STEP 3: Bring the correct supplies to each patient."),

            doctor("STEP 4: Use the WASD to move and J to interact."),

            doctor("STEP 5: Be careful! Wrong deliveries cost one heart."),

            alien("Helper Alien reporting for duty!", "happy")
    );

    public static final List<Line> GRANDMA_ASK = Arrays.asList(
            grandma("Oh, hello, sweetheart! Aren't you a curious little thing?"),
            alien("Hehe! Hello, Grandma! Are you okay?", "happy"),
            grandma("Oh dear, my throat feels terribly dry."),
            grandma("The doctor said I could have some water."),
            alien("Oh nooo! I'll bring you some right away!", "surprised"),
            grandma("Thank you, darling. You're very thoughtful.")
    );

    public static final List<Line> GRANDMA_THANKS = Arrays.asList(
            grandma("Oh, that's much better, dear. Thank you!"),
            alien("Yayyy! Grandma smiles are the best!", "happy")
    );

    public static final List<Line> KID_ASK = Arrays.asList(
            kid("Owww! I fell while playing!"),
            alien("Eeeek! What's wrong, tiny human?!", "surprised"),
            kid("My arm hurts! I don't like hospitals!"),
            alien("Aww! Don't worry, I'll help you!", "sad"),
            kid("Are you really an alien? Do you have magic?"),
            alien("Hehe! No magic! Just two helpful hands!", "happy"),
            kid("The doctor said I need an ice pack."),
            alien("One chilly ice pack coming right up!", "happy")
    );

    public static final List<Line> KID_THANKS = Arrays.asList(
            kid("Yay! Thank you, little alien!"),
            alien("Hehe! Another happy little human!", "happy")
    );

    public static final List<Line> MAN_ASK = Arrays.asList(
            man("Hey, little guy. You work here?"),
            alien("Kind of! I'm the clinic's newest helper!", "happy"),
            man("Well, I could really use your help."),
            man("The doctor has my treatment instructions."),
            alien("Ooo! What supplies do you need?", "surprised"),
            man("Could you check with the doctor for me?"),
            alien("Mission accepted! One special delivery!", "happy")
    );

    public static final List<Line> MAN_THANKS = Arrays.asList(
            man("Thanks, buddy. You've been a great help."),
            alien("Hehe! Helping humans is my new favorite hobby!", "happy")
    );

    public static final List<Line> HOSPITAL_WRONG_ITEM = Arrays.asList(
            doctor("Hmm, that's not the correct supply."),
            alien("Oopsie! Let me try again!", "surprised")
    );

    public static final List<Line> HOSPITAL_DONE = Arrays.asList(
            doctor("Wonderful work! Every patient received help."),
            alien("Really?! I helped all of them?", "surprised"),
            doctor("You certainly did. You have a very kind heart."),
            alien("Hehe! Helping others makes me so happy!", "happy"),
            alien("Maybe being a caretaker is what I'm meant to be!", "happy")
    );
}
