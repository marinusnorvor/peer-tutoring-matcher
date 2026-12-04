package tutoring.storage;

import tutoring.model.ExamPrepSession;
import tutoring.model.GroupSession;
import tutoring.model.OneToOneSession;
import tutoring.model.Session;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.model.User;
import tutoring.service.Matcher;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves and loads the program data from text files, using the Savable interface.
 *
 * Two files are used, inside one folder:
 *   users.txt    -> one line per user    (written by User.toFileString())
 *   sessions.txt -> one line per session (written by Session.toFileString())
 *
 * Each line starts with a word that says what it is (TUTOR, TUTEE, ONE_TO_ONE, GROUP,
 * EXAM_PREP). When loading, DataStore looks that word up in a map to find an object of
 * the right class, and asks it to build a new object from the line with fromFileString().
 * DataStore does not need to know how any class lays out its fields: each class
 * saves and reads itself.
 */
public class DataStore {

    private static final String USERS_FILE = "users.txt";
    private static final String SESSIONS_FILE = "sessions.txt";

    /** One "reader" object per kind of line. Only fromFileString() is called on them. */
    private static final Map<String, Savable> USER_READERS = new HashMap<>();
    private static final Map<String, Savable> SESSION_READERS = new HashMap<>();

    static {
        USER_READERS.put("TUTOR", new Tutor(0, "", "", ""));
        USER_READERS.put("TUTEE", new Tutee(0, "", "", ""));
        SESSION_READERS.put("ONE_TO_ONE", new OneToOneSession(0, "", null, null, null));
        SESSION_READERS.put("GROUP", new GroupSession(0, "", null, null, null, 2));
        SESSION_READERS.put("EXAM_PREP", new ExamPrepSession(0, "", null, null, null, null, null));
    }

    private String folder;

    /** After loadAll() runs, this holds every user that was loaded. */
    private List<User> loadedUsers = new ArrayList<>();

    /** @param folder the folder that holds users.txt and sessions.txt, e.g. "data" */
    public DataStore(String folder) {
        this.folder = folder;
    }

    /** Returns the users that were read by the last call to loadAll(). */
    public List<User> getUsers() {
        return loadedUsers;
    }

    // ===================== SAVING =====================

    /**
     * Writes all users and all sessions to their files, replacing what was there.
     * Each object writes its own line with toFileString().
     * If the files cannot be written, a message is printed and the program carries on.
     */
    public void saveAll(List<User> users, List<Session> sessions) {
        new File(folder).mkdirs();

        // try-with-resources closes the files even if something goes wrong.
        try (PrintWriter userWriter = new PrintWriter(new FileWriter(new File(folder, USERS_FILE)));
             PrintWriter sessionWriter = new PrintWriter(new FileWriter(new File(folder, SESSIONS_FILE)))) {
            for (Savable user : users) {
                userWriter.println(user.toFileString());
            }
            for (Savable session : sessions) {
                sessionWriter.println(session.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // ===================== LOADING =====================

    /**
     * Reads both files and returns a Matcher filled with the tutors and sessions.
     * All users (tutors and tutees) can be got afterwards with getUsers().
     * If the files do not exist yet (first run), you get an empty Matcher.
     */
    public Matcher loadAll() {
        Matcher matcher = new Matcher();
        loadedUsers = new ArrayList<>();

        // A map from ID to user, so sessions can find their tutor and tutees.
        Map<Integer, User> usersById = new HashMap<>();

        // 1. Load users first, because sessions need them.
        for (String line : readLines(USERS_FILE)) {
            try {
                User user = (User) readerFor(line, USER_READERS).fromFileString(line);
                loadedUsers.add(user);
                usersById.put(user.getId(), user);
                if (user instanceof Tutor) {
                    matcher.registerTutor((Tutor) user);
                }
            } catch (Exception e) {
                // A broken line should not crash the whole program, so we skip it.
                System.out.println("Skipping bad user line: " + line);
            }
        }

        // 2. Then load sessions, which link back to the users by ID.
        Session.setKnownUsers(usersById);
        for (String line : readLines(SESSIONS_FILE)) {
            try {
                Session session = (Session) readerFor(line, SESSION_READERS).fromFileString(line);
                matcher.addSession(session);
            } catch (Exception e) {
                System.out.println("Skipping bad session line: " + line);
            }
        }

        return matcher;
    }

    /** Picks the reader for a line by the word before the first "|". */
    private Savable readerFor(String line, Map<String, Savable> readers) {
        String type = line.split("\\|", 2)[0];
        Savable reader = readers.get(type);
        if (reader == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        return reader;
    }

    /**
     * Reads every line of a file in our folder.
     * Blank lines and lines starting with # (comments) are skipped.
     * If the file does not exist, an empty list is returned.
     */
    private List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(folder, fileName);
        if (!file.exists()) {
            return lines;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while (line != null) {
                line = line.trim();
                if (!line.equals("") && !line.startsWith("#")) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }
}
