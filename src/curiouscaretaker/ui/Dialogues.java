package curiouscaretaker.ui;

import java.util.Arrays;
import java.util.List;
import curiouscaretaker.ui.DialogueManager.Line;
import curiouscaretaker.entities.Patient;

public class Dialogues {

    // DialogueManager displays these lines; this class keeps the conversation writing together.
    // DialogueManager draws these lines; this class keeps the written conversations together.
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
    // Match each patient's conversation to the supply the hospital level expects.
    // Pick a request and thank-you that match the patient's actual supply requirement.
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
        // The patient's current sprite supplies the sick face before help or healed face after.
        // The portrait follows the patient's current state: sick before care, healed afterward.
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

    // Introductions explain each place and give the player its basic goal.
    // Opening conversations introduce each place and its main task.
    public static final List<Line> CYBER_INTRO = Arrays.asList(
            alien("Woahhh! Where am I? So many glowing boxes!", "surprised"),

            system("Welcome, little alien! You have entered the corrupted mainframe!!"),

            alien("Corrupted?! Oh no! What happened here?", "sad"),

            system("Harmful files have disrupted the system..."),

            alien("Ooo! Can I help sort these files and fix everything?", "happy"),

            system("Certainly! Follow these instructions to restore the mainframe."),
            
            system("You must collect all the files and place them in the correct bins."),

            file("Safe files should be placed in the SAVE BIN.",
                    "SafeFile.png"),

            file("Corrupted files should be placed in the RECYCLE BIN.",
                    "DamagedFile.png"),

            file("Harmful files should be placed in the BIOHAZARD BIN.",
                    "CorruptedFile.png"),

            system("You must use WASD to move and J to interact."),

            system("Be careful! Wrong deliveries cost one heart."),

            alien("Hehe! I'm ready to save the day!", "happy")
    );
    
        // =====================================================
    //  SECRET LEVEL (space): the alien's thoughts
    // =====================================================

    // In the final scene, the alien reflects on what it learned while helping others.
    // In the last scene, the alien reflects on what it learned by helping others.
    public static final List<Line> SPACE_INTRO = Arrays.asList(
            alien("Hmm... So that's what helping others is like!", "surprised"),
            alien("In the mainframe, I fixed something broken. It felt wonderful!", "happy"),
            alien("In the garden, the plants grew again, like they were saying thank you.", "happy"),
            alien("And the patients... they smiled at me.", "happy"),
            alien("I'm only this big, hehe! But I was big enough to help!", "happy"),
            alien("I only came to see what humanity was like..."),
            alien("But every little thing I did made someone's day a bit brighter.", "happy"),
            alien("I felt my own heart get brighter too!", "happy"),
            alien("Turns out, a thank you is the best treasure in the galaxy!", "surprised"),
            alien("Maybe that's why I'm so curious about this place!", "surprised"),
            alien("I came to learn about life, and I learned about kindness instead.", "happy"),
            alien("It's time for me to float home... I can't wait to tell all of my friends!", "happy")
    );

    // Main uses this reaction for the first Cyber mistake that costs a heart.
    // Main uses this short reaction after the first Cyber heart loss.
    public static final List<Line> CYBER_WRONG_BIN = Arrays.asList(
            system("Incorrect bin! One heart has been lost."),
            alien("Aww, my little heart! I'll be more careful.", "sad")
    );

    public static final List<Line> CYBER_DONE = Arrays.asList(
            system("The mainframe has been restored! All files are now sorted."),
            alien("Yippee! We made this place safe again!", "happy"),
            alien("Even a tiny alien can make a big difference, hahas!", "happy")
    );

    // These lines introduce the garden's watering task and oil-spill hazard.
    // These lines introduce the garden's watering task and oil-spill hazard.
    public static final List<Line> GARDEN_INTRO = Arrays.asList(
            alien("Ooo! Pretty plants! Wait... why so gloomy?", "surprised"),

            system("Welcome to the Garden Dimension, cute little alien!"),

            system("Pollution has damaged this beautiful garden..."),

            alien("Oh nooo! Poor little plant babies!", "sad"),

            system("You must help restore the garden by following these instructions."),

            system("Find the thirsty plants that need water."),

            system("Fill up your water bucket and bring it to the thirsty plants."),

            system("Be careful! Avoid the oil spills, they will cost you one heart."),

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

    public static final List<Line> GARDEN_OIL = Arrays.asList(
            alien("Eek! Sticky stuff! That was a bad idea!", "sad")
    );

    public static final List<Line> GARDEN_DONE = Arrays.asList(
            system("The garden is recovering! Balance has been restored."),
            alien("Hehe! Look at all these happy plants!", "happy"),
            alien("Taking care of a world makes my heart grow too!", "happy")
    );

    // The doctor explains how to hear each patient's need and deliver the right supply.
    // The doctor explains how to hear each patient's need and bring the right supply.
    public static final List<Line> HOSPITAL_INTRO = Arrays.asList(
            alien("Woahhh! Why are so many humans lying down?", "surprised"),

            doctor("Welcome to our clinic, little traveler!"),

            doctor("We've had so many patients today..."),

            alien("Oh no! Are they all feeling yucky?", "sad"),

            doctor("I'm afraid so. We could use some help."),

            alien("I have two tiny hands! Will those work? Hehe!", "happy"),

            doctor("Of course! Every little bit of help matters."),

            doctor("Follow these instructions to help our patients."),

            doctor("Approach each patient and listen to their needs."),

            doctor("Find the medical supplies assigned to them."),

            doctor("Bring the correct supplies to each patient."),

            doctor("Be careful! Wrong deliveries cost one heart."),

            alien("Helper Alien reporting for duty!", "happy")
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
