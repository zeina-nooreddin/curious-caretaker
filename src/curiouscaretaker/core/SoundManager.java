package curiouscaretaker.core;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

// Plays the background music: one track for the menu and one for each level
// Main only says WHAT should play (playMenu / playLevel), this class does the rest
// Needs the mp3 files in the sounds folder (next to uiSprites and fonts)
public class SoundManager {

    // Where the music files live
    private static final String SOUNDS = "/curiouscaretaker/sounds/";

    // The music of each screen. The level tracks are in the SAME ORDER as LEVEL_NAMES in Main:
    // CYBER, PLANTS, HOSPITAL
    private static final String MENU_TRACK = "MenuTrack.mp3";
    private static final String[] LEVEL_TRACKS = {"CyberTrack.mp3", "GardenTrack.wav", "MedicTrack.mp3"};

    // How loud the music is: 0.0 = silent, 1.0 = full volume. CHANGE THIS to make the music louder or quieter
    private static final double VOLUME = 0.5;

    // While the game is paused the music gets this much quieter (0.4 = 40% of the normal volume)
    private static final double QUIET_FACTOR = 0.4;

    // Every track that has been loaded, so it only loads once (null = the file could not be loaded)
    // The players are kept in this map on purpose: if nothing holds on to a MediaPlayer,
    // Java can delete it in the middle of the song
    private final Map<String, MediaPlayer> players = new HashMap<>();

    private MediaPlayer current; // The track that is playing now
    private boolean quiet = false;

    // Music for the start menu
    public void playMenu() {
        play(MENU_TRACK);
    }

    // Music for a level (0 = the first level)
    public void playLevel(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < LEVEL_TRACKS.length) {
            play(LEVEL_TRACKS[levelIndex]);
        }
    }

    // Makes the music quieter (true) or normal (false), for example while the game is paused
    public void setQuiet(boolean quiet) {
        if (this.quiet != quiet) {
            this.quiet = quiet;
            if (current != null) {
                current.setVolume(volume());
            }
        }
    }

    // Stops all music (Main calls this when the game closes)
    public void stopAll() {
        for (MediaPlayer player : players.values()) {
            if (player != null) {
                player.stop();
            }
        }
        current = null;
    }

    private double volume() {
        return quiet ? VOLUME * QUIET_FACTOR : VOLUME;
    }

    // Switches to this track. If it is already playing nothing happens,
    // so restarting a level doesn't restart its song
    private void play(String fileName) {
        MediaPlayer next = getPlayer(fileName);
        if (next == current) {
            return;
        }
        if (current != null) {
            current.stop(); // stop() also rewinds, so the song starts from the beginning next time
        }
        current = next;
        System.out.println("MUSIC: switching to " + fileName + (next == null ? " (could not be loaded)" : ""));
        if (current != null) {
            current.setVolume(volume());
            current.play();
        }
    }

    // Loads a track the first time it is needed
    // If anything goes wrong the game keeps running without that music, and the Output window says why
    private MediaPlayer getPlayer(String fileName) {
        if (players.containsKey(fileName)) {
            return players.get(fileName);
        }

        MediaPlayer player = null;
        try {
            // JavaFX's music player cannot always read a file from inside the game's .jar,
            // so the mp3 is first copied to a temporary file, and that file is played
            InputStream stream = getClass().getResourceAsStream(SOUNDS + fileName);
            if (stream == null) {
                System.out.println("MISSING SOUND FILE: " + SOUNDS + fileName);
            } else {
                // The temporary file keeps the track's own ending (.mp3 or .wav), so JavaFX knows how to read it
                String ending = fileName.substring(fileName.lastIndexOf('.'));
                File temp = File.createTempFile("curiouscaretaker", ending);
                temp.deleteOnExit();
                Files.copy(stream, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                stream.close();

                System.out.println("MUSIC: loaded " + fileName + " (" + temp.length() + " bytes)");

                final String name = fileName;
                Media media = new Media(temp.toURI().toString());
                media.setOnError(() -> System.out.println("MUSIC ERROR (media) in " + name + ": " + media.getError()));

                player = new MediaPlayer(media);
                player.setCycleCount(MediaPlayer.INDEFINITE); // Loops forever
                final MediaPlayer thePlayer = player;
                player.setOnReady(() -> System.out.println("MUSIC: ready to play " + name));
                player.setOnError(() -> System.out.println("MUSIC ERROR (player) in " + name + ": " + thePlayer.getError()));
            }
        } catch (Exception e) {
            System.out.println("COULD NOT LOAD SOUND " + fileName + ": " + e);
            player = null;
        }

        players.put(fileName, player);
        return player;
    }
}