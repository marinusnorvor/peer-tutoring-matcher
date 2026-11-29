package tutoring.storage;

import tutoring.model.ExamPrepSession;
import tutoring.model.GroupSession;
import tutoring.model.OneToOneSession;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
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

// Saves and loads the program data from text files.
//
// Two files are used, inside one folder:
//   users.txt    -> one line per user
//   sessions.txt -> one line per session
//
// users.txt line format:
//   ROLE|id|name|email|passwordHash|subjects
//   subjects is only filled for tutors, e.g. CS213:Object-Oriented Programming;MATH141:Calculus
//
// sessions.txt line format:
//   TYPE|id|status|tutorId|subjectCode|subjectName|day|startTime|endTime|tuteeIds|extra...
//   tuteeIds is a list like 3,4
//   GROUP sessions add:     |maxSize
//   EXAM_PREP sessions add: |examDate|topic1;topic2
//
// Sessions save the tutor and tutees by their ID only (not the whole person),
// so that when we load, we can link the session back to the same User objects.
public class DataStore {

    private static final String USERS_FILE = "users.txt";
    private static final String SESSIONS_FILE = "sessions.txt";

    private String folder;

    // After loadAll() runs, this holds every user that was loaded.
    private List<User> loadedUsers = new ArrayList<>();

    public DataStore(String folder) {
        this.folder = folder;
    }

    // Returns the users that were read by the last call to loadAll().
    public List<User> getUsers() {
        return loadedUsers;
    }

    // ===================== SAVING =====================

    // Writes all users and all sessions to their files.
    public void saveAll(List<User> users, List<Session> sessions) {
        // Make the folder if it does not exist yet.
        new File(folder).mkdirs();

        try {
            PrintWriter userWriter = new PrintWriter(new FileWriter(new File(folder, USERS_FILE)));
            for (User user : users) {
                userWriter.println(userToLine(user));
            }
            userWriter.close();

            PrintWriter sessionWriter = new PrintWriter(new FileWriter(new File(folder, SESSIONS_FILE)));
            for (Session session : sessions) {
                sessionWriter.println(sessionToLine(session));
            }
            sessionWriter.close();
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // Turns one user into one line of text.
    public String userToLine(User user) {
        // getRole() gives "Tutor" or "Tutee", we store it as TUTOR or TUTEE.
        String line = user.getRole().toUpperCase() + "|"
                + user.getId() + "|"
                + user.getName() + "|"
                + user.getEmail() + "|"
                + user.getPasswordHash() + "|";

        // Tutors also save the subjects they can teach.
        if (user instanceof Tutor) {
            Tutor tutor = (Tutor) user;
            String subjects = "";
            for (Subject subject : tutor.getSubjects()) {
                if (!subjects.equals("")) {
                    subjects = subjects + ";";
                }
                subjects = subjects + subject.getCode() + ":" + subject.getName();
            }
            line = line + subjects;
        }
        return line;
    }

    // Turns one session into one line of text.
    public String sessionToLine(Session session) {
        String type;
        if (session instanceof ExamPrepSession) {
            type = "EXAM_PREP";
        } else if (session instanceof GroupSession) {
            type = "GROUP";
        } else {
            type = "ONE_TO_ONE";
        }

        // Join the tutee IDs with commas, e.g. "3,4".
        String tuteeIds = "";
        for (Tutee tutee : session.getTutees()) {
            if (!tuteeIds.equals("")) {
                tuteeIds = tuteeIds + ",";
            }
            tuteeIds = tuteeIds + tutee.getId();
        }

        String line = type + "|"
                + session.getId() + "|"
                + session.getStatus() + "|"
                + session.getTutor().getId() + "|"
                + session.getSubject().getCode() + "|"
                + session.getSubject().getName() + "|"
                + session.getSlot().getDay() + "|"
                + session.getSlot().getStartTime() + "|"
                + session.getSlot().getEndTime() + "|"
                + tuteeIds;

        // Extra fields that only some session types have.
        if (session instanceof GroupSession) {
            GroupSession group = (GroupSession) session;
            line = line + "|" + group.getMaxSize();
        } else if (session instanceof ExamPrepSession) {
            ExamPrepSession exam = (ExamPrepSession) session;
            String topics = "";
            for (String topic : exam.getTopics()) {
                if (!topics.equals("")) {
                    topics = topics + ";";
                }
                topics = topics + topic;
            }
            line = line + "|" + exam.getExamDate() + "|" + topics;
        }
        return line;
    }

    // ===================== LOADING =====================

    // Reads both files and returns a Matcher filled with the tutors and sessions.
    // All users (tutors and tutees) can be got afterwards with getUsers().
    // If the files do not exist yet (first run), you get an empty Matcher.
    public Matcher loadAll() {
        Matcher matcher = new Matcher();
        loadedUsers = new ArrayList<>();

        // A map from ID to user, so sessions can quickly find their tutor and tutees.
        Map<Integer, User> usersById = new HashMap<>();

        // 1. Load users first, because sessions need them.
        for (String line : readLines(USERS_FILE)) {
            try {
                User user = lineToUser(line);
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

        // 2. Then load sessions.
        for (String line : readLines(SESSIONS_FILE)) {
            try {
                Session session = lineToSession(line, usersById);
                matcher.addSession(session);
            } catch (Exception e) {
                System.out.println("Skipping bad session line: " + line);
            }
        }

        return matcher;
    }

    // Builds a Tutor or Tutee from one line of users.txt.
    public User lineToUser(String line) {
        // The -1 keeps empty fields at the end of the line (e.g. a tutee with no subjects).
        String[] parts = line.split("\\|", -1);

        String role = parts[0];
        int id = Integer.parseInt(parts[1]);
        String name = parts[2];
        String email = parts[3];
        String passwordHash = parts[4];

        if (role.equals("TUTOR")) {
            Tutor tutor = new Tutor(id, name, email, passwordHash);
            // parts[5] looks like "CS213:Object-Oriented Programming;MATH141:Calculus"
            if (parts.length > 5 && !parts[5].equals("")) {
                String[] subjects = parts[5].split(";");
                for (String subjectText : subjects) {
                    String[] codeAndName = subjectText.split(":");
                    tutor.addSubject(new Subject(codeAndName[0], codeAndName[1]));
                }
            }
            return tutor;
        } else if (role.equals("TUTEE")) {
            return new Tutee(id, name, email, passwordHash);
        } else {
            throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    // Builds a session from one line of sessions.txt.
    public Session lineToSession(String line, Map<Integer, User> usersById) {
        String[] parts = line.split("\\|", -1);

        String type = parts[0];
        int id = Integer.parseInt(parts[1]);
        String status = parts[2];
        int tutorId = Integer.parseInt(parts[3]);
        Subject subject = new Subject(parts[4], parts[5]);
        TimeSlot slot = new TimeSlot(parts[6], parts[7], parts[8]);
        String tuteeIds = parts[9];

        User tutorUser = usersById.get(tutorId);
        if (!(tutorUser instanceof Tutor)) {
            throw new IllegalArgumentException("No tutor with ID " + tutorId);
        }
        Tutor tutor = (Tutor) tutorUser;

        // Make the right kind of session.
        Session session;
        if (type.equals("ONE_TO_ONE")) {
            session = new OneToOneSession(id, status, tutor, subject, slot);
        } else if (type.equals("GROUP")) {
            int maxSize = Integer.parseInt(parts[10]);
            session = new GroupSession(id, status, tutor, subject, slot, maxSize);
        } else if (type.equals("EXAM_PREP")) {
            String examDate = parts[10];
            List<String> topics = new ArrayList<>();
            if (!parts[11].equals("")) {
                String[] topicArray = parts[11].split(";");
                for (String topic : topicArray) {
                    topics.add(topic);
                }
            }
            session = new ExamPrepSession(id, status, tutor, subject, slot, examDate, topics);
        } else {
            throw new IllegalArgumentException("Unknown session type: " + type);
        }

        // Add the tutees back into the session.
        if (!tuteeIds.equals("")) {
            String[] idArray = tuteeIds.split(",");
            for (String idText : idArray) {
                User user = usersById.get(Integer.parseInt(idText));
                if (user instanceof Tutee) {
                    try {
                        session.addTutee((Tutee) user);
                    } catch (Exception e) {
                        System.out.println("Could not add tutee " + idText + " to session " + id);
                    }
                }
            }
        }

        // A booked session means its time slot is taken.
        if (!status.equals("CANCELLED")) {
            slot.book();
        }

        return session;
    }

    // Reads every line of a file in our folder.
    // Blank lines and lines starting with # (comments) are skipped.
    // If the file does not exist, an empty list is returned.
    private List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(folder, fileName);
        if (!file.exists()) {
            return lines;
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            while (line != null) {
                line = line.trim();
                if (!line.equals("") && !line.startsWith("#")) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }
}
