package curiouscaretaker.core;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Everything the game saves about players, in one class: the accounts (login) and every finished run (scores)
// Both live in text files in a folder inside the player's home folder (not inside the project), because
// the game runs from a temporary copy of the .jar and anything saved next to it would be thrown away:
//   Mac:  /Users/<you>/CuriousCaretaker/users.txt    (one line per account:  username,salt,passwordHash)
//   Mac:  /Users/<you>/CuriousCaretaker/scores.txt   (one line per run:      username,level,seconds,whenItHappened)
//
// Passwords are never saved as text. We save a "hash" (a scrambled version that can't be turned back
// into the password) and a random "salt", so two players with the same password get different hashes
// A lower time is a better score. "Level" is the level's number (0 = the first level)
public class PlayerData {

    // One finished run
    public static class Run {
        public final String user;
        public final int level;
        public final double seconds;
        public final long when;       // Date and time as a number (milliseconds), so runs can be sorted by newest

        public Run(String user, int level, double seconds, long when) {
            this.user = user;
            this.level = level;
            this.seconds = seconds;
            this.when = when;
        }
    }

    private final File folder;
    private final File usersFile;
    private final File scoresFile;

    // username -> {salt, passwordHash}
    private final Map<String, String[]> accounts = new HashMap<>();
    private final ArrayList<Run> runs = new ArrayList<>(); // Every run in the file, oldest first

    private String currentUser = null; // The player who is logged in (null = nobody yet)

    public PlayerData() {
        folder = new File(System.getProperty("user.home"), "CuriousCaretaker");
        usersFile = new File(folder, "users.txt");
        scoresFile = new File(folder, "scores.txt");
        loadAccounts();
        loadRuns();
    }

    // =====================================================
    //  LOGIN
    // =====================================================

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    // The name of the player who is logged in ("" if nobody is)
    public String getCurrentUser() {
        return (currentUser == null) ? "" : currentUser;
    }

    // Makes a new account and logs in with it
    // Returns null if it worked, or a short message saying what is wrong
    public String register(String username, String password) {
        String name = username.trim().toUpperCase();

        if (name.isEmpty() || password.isEmpty()) {
            return "ENTER A USERNAME AND PASSWORD";
        }
        if (!name.matches("[A-Z0-9_]{3,12}")) {
            return "USERNAME: 3-12 LETTERS OR NUMBERS";
        }
        if (password.length() < 4) {
            return "PASSWORD: AT LEAST 4 CHARACTERS";
        }
        if (accounts.containsKey(name)) {
            return "THAT USERNAME IS TAKEN";
        }

        String salt = makeSalt();
        String hash = hash(salt, password);
        accounts.put(name, new String[] {salt, hash});
        saveLine(usersFile, name + "," + salt + "," + hash);

        currentUser = name;
        return null;
    }

    // Logs in to an existing account
    // Returns null if it worked, or a short message saying what is wrong
    public String login(String username, String password) {
        String name = username.trim().toUpperCase();

        if (name.isEmpty() || password.isEmpty()) {
            return "ENTER A USERNAME AND PASSWORD";
        }

        // No account with this name: tell the player to sign up instead
        String[] account = accounts.get(name);
        if (account == null) {
            return "ACCOUNT DOESN'T EXIST, PLEASE SIGN UP INSTEAD";
        }
        if (!account[1].equals(hash(account[0], password))) {
            return "WRONG PASSWORD";
        }

        currentUser = name;
        return null;
    }

    public void logout() {
        currentUser = null;
    }

    // ---- Passwords ----

    // A random text that is mixed into the password before scrambling it
    private String makeSalt() {
        byte[] bytes = new byte[8];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    // Scrambles salt + password with SHA-256 into a long text of letters and numbers
    private String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest((salt + password).getBytes("UTF-8")));
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e); // Every Java has SHA-256 and UTF-8
        }
    }

    // Bytes -> text such as "3fa9..." (written by hand, so it is the same on every computer)
    private String toHex(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (byte b : bytes) {
            text.append(Character.forDigit((b >> 4) & 0xF, 16));
            text.append(Character.forDigit(b & 0xF, 16));
        }
        return text.toString();
    }

    // =====================================================
    //  SCORES
    // =====================================================

    // Records a finished run for the logged-in player: remembers it AND adds a line to the file
    public void addRun(int level, double seconds) {
        if (currentUser == null) {
            return; // Nobody is logged in, so there is nobody to give the score to
        }
        Run run = new Run(currentUser, level, seconds, System.currentTimeMillis());
        runs.add(run);
        saveLine(scoresFile, run.user + "," + run.level + "," + run.seconds + "," + run.when);
    }

    // The logged-in player's best time on a level, or -1 if they have not finished it yet
    public double getBestTime(int level) {
        double best = -1;
        for (Run run : runs) {
            if (run.user.equals(currentUser) && run.level == level && (best < 0 || run.seconds < best)) {
                best = run.seconds;
            }
        }
        return best;
    }

    // The fastest runs on a level, ONE per player (their best), fastest first
    // Example: getTopRuns(0, 3) = the 3 best players of the first level
    public List<Run> getTopRuns(int level, int howMany) {
        ArrayList<Run> bestPerPlayer = new ArrayList<>();
        for (Run run : runs) {
            if (run.level != level) {
                continue;
            }
            boolean found = false;
            for (int i = 0; i < bestPerPlayer.size(); i++) {
                if (bestPerPlayer.get(i).user.equals(run.user)) {
                    found = true;
                    if (run.seconds < bestPerPlayer.get(i).seconds) {
                        bestPerPlayer.set(i, run); // This player did better
                    }
                }
            }
            if (!found) {
                bestPerPlayer.add(run);
            }
        }

        Collections.sort(bestPerPlayer, new Comparator<Run>() {
            @Override
            public int compare(Run a, Run b) {
                return Double.compare(a.seconds, b.seconds);
            }
        });

        return new ArrayList<>(bestPerPlayer.subList(0, Math.min(howMany, bestPerPlayer.size())));
    }

    // Every run of the logged-in player, newest first
    public List<Run> getHistory() {
        ArrayList<Run> mine = new ArrayList<>();
        for (Run run : runs) {
            if (run.user.equals(currentUser)) {
                mine.add(0, run); // Adding at the front turns "oldest first" into "newest first"
            }
        }
        return mine;
    }

    // How many levels the logged-in player may open: level 1 always, and each level after one they have won
    public int getUnlockedLevels(int totalLevels) {
        int unlocked = 1;
        for (Run run : runs) {
            if (run.user.equals(currentUser)) {
                unlocked = Math.max(unlocked, run.level + 2); // Winning level 0 opens levels 0 and 1
            }
        }
        return Math.min(unlocked, totalLevels);
    }

    // =====================================================
    //  READING AND WRITING THE FILES
    // =====================================================

    // Adds one line to the end of a file (and makes the folder the first time)
    private void saveLine(File file, String line) {
        try {
            folder.mkdirs();

            // true = add to the end of the file instead of erasing it
            PrintWriter out = new PrintWriter(new FileWriter(file, true));
            out.println(line);
            out.close();
        } catch (IOException e) {
            // The game keeps working even if the file can't be written
            System.out.println("DATA: could not save to " + file + ": " + e);
        }
    }

    // Reads the accounts once, when the game starts
    private void loadAccounts() {
        for (String line : readLines(usersFile)) {
            String[] parts = line.split(",");
            if (parts.length == 3) {
                accounts.put(parts[0], new String[] {parts[1], parts[2]});
            }
        }
    }

    // Reads every saved run once, when the game starts
    private void loadRuns() {
        for (String line : readLines(scoresFile)) {
            String[] parts = line.split(",");
            if (parts.length != 4) {
                continue; // Skip a broken line instead of crashing
            }
            try {
                runs.add(new Run(parts[0], Integer.parseInt(parts[1]),
                        Double.parseDouble(parts[2]), Long.parseLong(parts[3])));
            } catch (NumberFormatException e) {
                // A line with a bad number: skip it too
            }
        }
    }

    // Reads a whole text file into a list of lines (an empty list if the file does not exist yet)
    private List<String> readLines(File file) {
        ArrayList<String> lines = new ArrayList<>();
        if (!file.exists()) {
            return lines; // First time playing
        }
        try {
            BufferedReader in = new BufferedReader(new FileReader(file));
            String line;
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }
            in.close();
        } catch (IOException e) {
            System.out.println("DATA: could not read " + file + ": " + e);
        }
        return lines;
    }
}
