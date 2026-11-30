package curiouscaretaker.level;

import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Patient;
import curiouscaretaker.entities.Player;
import curiouscaretaker.entities.Supply;
import curiouscaretaker.ui.KeyPrompt;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;

/**
 *
 * @author Zeina Noor Eddin
 */

// The hospital ward. Patients call for help at different times (they glow), so several can be waiting at once.
// After the player talks to one, a timer bar starts above them. J does one of four things, depending on where the alien stands:
//  - next to a calling patient you haven't talked to -> Talk:    their bubble shows what they need
//  - next to a waiting patient, holding a supply     -> Treat:   right supply = healed, wrong one = lose a heart
//  - next to a station, hands empty                  -> Take:    the supply goes over the alien's head
//  - next to the biohazard bin, holding a supply     -> Discard: the only way to get rid of the wrong supply
// You can only carry one supply, and you can't swap it: throw it away first, then take the next one
// A patient whose timer runs out turns grey and costs a heart
// The level is complete when every patient is either healed or lost (Patient.isComplete)
public class WardLevel extends Level {

    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Supply> supplies = new ArrayList<>();
    private Item disposalBin; // The biohazard bin: drop a supply here to get rid of it

    // The J hint shown right now (null = none), what it is about, and whether it goes below its box
    private String promptText = null;
    private Rectangle2D promptBox = null;
    private boolean promptBelow = false;

    // The patient the player just talked to, so the dialogue can show what they say (see takeTalkedPatient)
    private Patient talkedTo = null;

    public WardLevel(String backgroundPath) {
        super(backgroundPath);
    }

    // A patient is a DropZone, so it also goes in the level's object list (it blocks the player and is drawn by depth)
    public void addPatient(Patient patient) {
        patients.add(patient);
        add(patient);
    }

    // The bin where supplies are thrown away (it is normal furniture too, added separately)
    public void setDisposalBin(Item bin) {
        this.disposalBin = bin;
    }

    // Supplies are NOT in the object list: their bubbles are drawn last (in drawPrompts) so nothing covers them
    // Their station is added separately, as normal furniture
    public void addSupply(Supply supply) {
        supplies.add(supply);
    }

    // ---- For the dialogue ----

    // Returns the patient the player talked to since the last call, or null
    // Main can call this every frame and open that patient's conversation, for example:
    //   Patient p = ward.takeTalkedPatient();
    //   if (p != null) { dialogue.startDialogue(...lines for p.getNeed()...); }
    public Patient takeTalkedPatient() {
        Patient patient = talkedTo;
        talkedTo = null;
        return patient;
    }

    // ---- The patients' timers ----

    // Main calls addTime only while the game is really running (not paused, not in a dialogue),
    // so the patients' timers wait during conversations too
    @Override
    public void addTime(double seconds) {
        if (!isComplete() && !isFailed()) {
            for (Patient patient : patients) {
                if (patient.tick(seconds)) {
                    registerMistake(); // The timer just ran out: lose a heart
                }
            }
        }
        super.addTime(seconds);
    }

    // ---- J ----

    @Override
    protected void interact(Player player) {
        Patient patient = patientInReach(player);
        if (patient != null) {
            if (!patient.isAsked()) {
                patient.ask();
                talkedTo = patient;
                return;
            }
            if (player.isHolding()) {
                treat(patient, player);
                return;
            }
            // Already talked to, and hands empty: nothing to do with this patient,
            // so J goes on to the station they are lying next to (the IV stand, the wardrobe...)
        }

        if (player.isHolding()) {
            if (isAtDisposalBin(player)) {
                Item held = player.getHeldItem();
                player.clearHeldItem();
                held.returnToStart(); // Back in its station's bubble
            }
            return; // Hands full: you can't take another supply until you throw this one away
        }

        Supply supply = supplyInReach(player);
        if (supply != null) {
            player.pickUp(supply);
        }
    }

    // Gives the held supply to the patient. Either way the supply goes back to its station
    private void treat(Patient patient, Player player) {
        Item held = player.getHeldItem();
        player.clearHeldItem();
        if (!patient.deliver(held)) {
            registerMistake(); // Wrong supply: lose a heart
        }
        held.returnToStart();
    }

    // ---- Hints ----

    @Override
    protected void updatePrompts(Player player) {
        promptText = null;

        Patient patient = patientInReach(player);
        if (patient != null) {
            if (!patient.isAsked()) {
                showPrompt("Talk", patient.getHeadBounds(), false);
                return;
            }
            if (player.isHolding()) {
                showPrompt("Treat", patient.getHeadBounds(), false);
                return;
            }
            // Otherwise fall through, exactly like interact()
        }

        if (player.isHolding()) {
            if (isAtDisposalBin(player)) {
                showPrompt("Discard", disposalBin.getBounds(), false);
            }
            return;
        }

        // Station hints go BELOW the station, because its bubble is already on top
        Supply supply = supplyInReach(player);
        if (supply != null) {
            showPrompt("Take", supply.getStationBounds(), true);
        }
    }

    private void showPrompt(String text, Rectangle2D box, boolean below) {
        promptText = text;
        promptBox = box;
        promptBelow = below;
    }

    // Drawn after everything else: station bubbles, patient bubbles, then the J hint on top
    @Override
    protected void drawPrompts(GraphicsContext gc) {
        for (Supply supply : supplies) {
            supply.drawBubble(gc);
        }
        for (Patient patient : patients) {
            patient.drawTimer(gc);
        }
        if (promptText != null) {
            if (promptBelow) {
                KeyPrompt.drawBelow(gc, promptText, promptBox);
            } else {
                KeyPrompt.draw(gc, promptText, promptBox);
            }
        }
    }

    // ---- Finding things near the player ----

    // The calling patient within reach who is CLOSEST to the alien's feet (null if none)
    // (beds are close together, so the alien can be in reach of two patients at once:
    //  the closest one is the one the player is walking up to)
    // Patients who are still resting can't be talked to yet
    private Patient patientInReach(Player player) {
        Patient closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Patient patient : patients) {
            if (patient.isCalling() && patient.isTouching(player)) {
                double distance = distanceToFeet(player, patient.getBounds());
                if (distance < closestDistance) {
                    closest = patient;
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }

    // The station within reach (with its supply in its bubble) that is CLOSEST to the alien's feet (null if none)
    private Supply supplyInReach(Player player) {
        Supply closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Supply supply : supplies) {
            if (supply.isTouching(player)) {
                double distance = distanceToFeet(player, supply.getStationBounds());
                if (distance < closestDistance) {
                    closest = supply;
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }

    // Distance from the middle of the alien's feet to the middle of a box
    private double distanceToFeet(Player player, Rectangle2D box) {
        Rectangle2D body = player.getBodyBounds();
        double feetX = body.getMinX() + body.getWidth() / 2;
        double feetY = body.getMaxY();
        double boxX = box.getMinX() + box.getWidth() / 2;
        double boxY = box.getMinY() + box.getHeight() / 2;
        return Math.hypot(feetX - boxX, feetY - boxY);
    }

    private boolean isAtDisposalBin(Player player) {
        return disposalBin != null && disposalBin.isTouching(player);
    }
}
