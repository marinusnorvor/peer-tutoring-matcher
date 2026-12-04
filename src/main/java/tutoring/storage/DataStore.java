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
 * Saves and loads all the data through the Savable interface.
 *
 * There are two files in one folder:
 *   users.txt    one line per user
 *   sessions.txt one line per session
 *
 * Each line starts with its type (TUTOR, TUTEE, ONE_TO_ONE, GROUP or EXAM_PREP).
 * When loading, we look up that word in a map to get an object of the right class and
 * call fromFileString() on it. So DataStore doesn't need to know any class's fields,
 * because each class saves and reads itself.
 */
public class DataStore {

    private static final String USERS_FILE = "users.txt";
    private static final String SESSIONS_FILE = "sessions.txt";

    /** One reader object for each type of line. We only call fromFileString() on them. */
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

    /** Every user from the last loadAll(). */
    private List<User> loadedUsers = new ArrayList<>();

    /** @param folder folder with users.txt and sessions.txt, like "data" */
    public DataStore(String folder) {
        this.folder = folder;
    }

    /** Users read by the last loadAll(). */
    public List<User> getUsers() {
        return loadedUsers;
    }

    // Saving

    /**
     * Writes every user and session to the files, replacing the old contents.
     * Each object writes its own line with toFileString(). If writing fails,
     * we print a message and carry on.
     */
    public void saveAll(List<User> users, List<Session> sessions) {
        new File(folder).mkdirs();

        // try-with-resources closes the files even if there's an error.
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

    // Loading

    /**
     * Reads both files and returns a Matcher with the tutors and sessions in it.
     * getUsers() gives all the users afterwards. On the first run there are no
     * files yet, so the Matcher is empty.
     */
    public Matcher loadAll() {
        Matcher matcher = new Matcher();
        loadedUsers = new ArrayList<>();

        // ID -> user, so sessions can find their tutor and tutees.
        Map<Integer, User> usersById = new HashMap<>();

        // Users first, because sessions point to them.
        for (String line : readLines(USERS_FILE)) {
            try {
                User user = (User) readerFor(line, USER_READERS).fromFileString(line);
                loadedUsers.add(user);
                usersById.put(user.getId(), user);
                if (user instanceof Tutor) {
                    matcher.registerTutor((Tutor) user);
                }
            } catch (Exception e) {
                // Skip a broken line instead of crashing.
                System.out.println("Skipping bad user line: " + line);
            }
        }

        // Then sessions, which link to users by ID.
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

    /** Reader for a line, chosen by the word before the first "|". */
    private Savable readerFor(String line, Map<String, Savable> readers) {
        String type = line.split("\\|", 2)[0];
        Savable reader = readers.get(type);
        if (reader == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        return reader;
    }

    /**
     * Reads the lines of a file in our folder, skipping blank lines and # comments.
     * Returns an empty list if the file doesn't exist.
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
