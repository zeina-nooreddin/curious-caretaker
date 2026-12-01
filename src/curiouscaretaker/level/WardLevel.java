package curiouscaretaker.level;

import curiouscaretaker.entities.Collectable;
import curiouscaretaker.entities.Item;
import curiouscaretaker.entities.Patient;
import curiouscaretaker.entities.Player;
import curiouscaretaker.ui.Hud;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.ArrayList;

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

    // How much faster the patients' clocks run while NOBODY needs help (everyone left is still resting)
    // The patients call at fixed moments (see LevelBuilder.buildWard), which used to make the level take
    // at least ~56 seconds however fast you were. Now a fast player doesn't have to wait for the schedule:
    // whenever the ward is quiet, the next call comes IDLE_SPEEDUP times sooner
    //  1  = the old fixed schedule (no speed-up)
    //  4  = a quiet ward waits 4x less (good for a fast run that is still not instant)
    //  10 = almost no waiting
    // The level's own timer (your score) and every waiting patient's timer always run at normal speed
    private static final double IDLE_SPEEDUP = 4;

    // The bubble over each station (uiSprites/speechBubble.png) with the supply's icon inside, its tail pointing down
    private static final String BUBBLE_PICTURE = "/curiouscaretaker/uiSprites/speechBubble.png";
    private static final double BUBBLE_WIDTH = 44;         // How wide a bubble is drawn
    private static final double BUBBLE_ICON = 0.45;        // The icon is this fraction of the bubble's width
    private static final double BUBBLE_ICON_CENTRE = 0.42; // Middle of the white area, as a fraction of the bubble's height (measured on speechBubble.png)
    private static final double TIP_INSIDE = 14;           // The bubble's tail points this far down into the station
    private static final double BOUNCE_HEIGHT = 3;         // Same bounce as the folders in level 1
    private static final double BOUNCE_SPEED = 0.1;
    private static final double STATION_REACH = 14;        // How close to the station the player has to stand

    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Station> stations = new ArrayList<>();
    private final Image bubble; // Loaded once, bigger than it is drawn so it stays sharp (see Hud.SHARPNESS)
    private Item disposalBin; // The biohazard bin: drop a supply here to get rid of it

    // The J hint shown right now (null = none), what it is about, and whether it goes below its box
    private String promptText = null;
    private Rectangle2D promptBox = null;
    private boolean promptBelow = false;

    // The patient the player just talked to, so the dialogue can show what they say (see takeTalkedPatient)
    private Patient talkedTo = null;
    private Patient treatedPatient = null;

    public WardLevel(String backgroundPath) {
        super(backgroundPath);
        // Smoothing on (the last "true"), because we shrink a big picture down
        bubble = new Image(WardLevel.class.getResource(BUBBLE_PICTURE).toExternalForm(),
                BUBBLE_WIDTH * Hud.SHARPNESS, 0, true, true);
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

    // A supply is a normal Collectable, and its station is a piece of furniture (added to the level separately)
    // Supplies are NOT in the object list: their bubbles are drawn last (in drawPrompts) so nothing covers them
    public void addSupply(Collectable supply, Item station) {
        stations.add(new Station(supply, station));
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

    public Patient takeTreatedPatient() {
        Patient patient = treatedPatient;
        treatedPatient = null;
        return patient;
    }

    // ---- The patients' timers ----

    // Main calls addTime only while the game is really running (not paused, not in a dialogue),
    // so the patients' timers wait during conversations too
    @Override
    public void addTime(double seconds) {
        if (!isComplete() && !isFailed()) {
            // While somebody is calling or waiting for treatment the clocks run normally (so a patient's
            // timer bar is never rushed). While nobody is, the resting patients' clocks run faster,
            // so a quick player doesn't have to wait for the next call
            double speed = anyoneNeedsHelp() ? 1 : IDLE_SPEEDUP;
            for (Patient patient : patients) {
                if (patient.tick(seconds * speed)) {
                    registerMistake(); // The timer just ran out: lose a heart
                }
            }
        }
        super.addTime(seconds); // The score timer always runs at normal speed
    }

    // True if any patient is calling for help, or already talked to and waiting for a supply
    // (so only patients who are still resting, or already healed/lost, are left out)
    private boolean anyoneNeedsHelp() {
        for (Patient patient : patients) {
            if (!patient.isComplete() && (patient.isCalling() || patient.isAsked())) {
                return true;
            }
        }
        return false;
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

        Station station = stationInReach(player);
        if (station != null) {
            player.pickUp(station.supply);
        }
    }

    // Gives the held supply to the patient. Either way the supply goes back to its station
    private void treat(Patient patient, Player player) {
        Item held = player.getHeldItem();
        player.clearHeldItem();
        if (!patient.deliver(held)) {
            registerMistake(); // Wrong supply: lose a heart
        } else {
            treatedPatient = patient;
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
        Station station = stationInReach(player);
        if (station != null) {
            showPrompt("Take", station.getBounds(), true);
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
        for (Station station : stations) {
            station.drawBubble(gc);
        }
        for (Patient patient : patients) {
            patient.drawTimer(gc);
        }
        if (promptText != null) {
            if (promptBelow) {
                Hud.drawKeyPromptBelow(gc, promptText, promptBox);
            } else {
                Hud.drawKeyPrompt(gc, promptText, promptBox);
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
    private Station stationInReach(Player player) {
        Station closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Station station : stations) {
            if (station.isTouching(player)) {
                double distance = distanceToFeet(player, station.getBounds());
                if (distance < closestDistance) {
                    closest = station;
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

    // ---- Stations ----

    // A piece of furniture (the station) that holds one supply: a normal Collectable that the alien picks up
    // and carries like any other. It is shown as a bouncing speech bubble on top of the station
    // The station never runs out: once the supply is used (or put back) it reappears in its bubble
    private class Station {

        private final Collectable supply;
        private final Item furniture;
        private int bounceTimer = 0;

        private Station(Collectable supply, Item furniture) {
            this.supply = supply;
            this.furniture = furniture;
        }

        private Rectangle2D getBounds() {
            return furniture.getBounds();
        }

        // You reach the supply by standing next to its STATION, not next to the small bubble
        private boolean isTouching(Player player) {
            Rectangle2D b = furniture.getBounds();
            Rectangle2D reach = new Rectangle2D(b.getMinX() - STATION_REACH, b.getMinY() - STATION_REACH,
                    b.getWidth() + STATION_REACH * 2, b.getHeight() + STATION_REACH * 2);
            return !supply.isPickedUp() && reach.intersects(player.getBodyBounds());
        }

        // Draws the bouncing bubble on the station (nothing while the alien is carrying the supply)
        private void drawBubble(GraphicsContext gc) {
            if (supply.isPickedUp()) {
                return;
            }
            bounceTimer++;
            double offset = Math.sin(bounceTimer * BOUNCE_SPEED) * BOUNCE_HEIGHT;

            double width = BUBBLE_WIDTH;
            double height = width * bubble.getHeight() / bubble.getWidth();
            Rectangle2D b = furniture.getBounds();
            double centerX = b.getMinX() + b.getWidth() / 2;
            // The tip of the tail: a little inside the station. Kept low enough that the whole bubble
            // stays inside the level, even for stations against the top wall
            double tipY = Math.max(b.getMinY() + TIP_INSIDE, height + 4) + offset;
            double top = tipY - height;

            // The bubble picture (its tail tip is at the bottom middle)
            gc.drawImage(bubble, centerX - width / 2, top, width, height);

            // The supply's icon, centred in the white part
            double iconSize = width * BUBBLE_ICON;
            double iconCentreY = top + height * BUBBLE_ICON_CENTRE;
            gc.drawImage(supply.getSprite(), centerX - iconSize / 2, iconCentreY - iconSize / 2, iconSize, iconSize);
        }
    }
}
