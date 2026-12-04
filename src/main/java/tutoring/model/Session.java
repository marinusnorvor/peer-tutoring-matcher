package tutoring.model;

import tutoring.exception.SessionFullException;
import tutoring.storage.Savable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A tutoring session with one tutor and one or more tutees.
 * Each subclass sets its own size, rule and length.
 *
 * Saved as one line:
 *   TYPE|id|status|tutorId|subjectCode|subjectName|day|startTime|endTime|tuteeIds[|extra fields]
 * The tutor and tutees are saved by ID, so loading can link back to the same objects.
 */
public abstract class Session implements Savable {
    private int id;
    private String status;
    private Tutor tutor;
    private Subject subject;
    private TimeSlot slot;
    private List<Tutee> participants = new ArrayList<>();

    /** Loaded users by ID. DataStore sets this before it loads sessions. */
    private static Map<Integer, User> knownUsers = new HashMap<>();

    /**
     * @param id      unique session number
     * @param status  "BOOKED" or "CANCELLED"
     * @param tutor   tutor running the session
     * @param subject subject of the session
     * @param slot    one of the tutor's own free slots
     */
    public Session(int id, String status, Tutor tutor, Subject subject, TimeSlot slot) {
        this.id = id;
        this.status = status;
        this.tutor = tutor;
        this.subject = subject;
        this.slot = slot;
    }

    /** Most tutees this type of session allows. */
    public abstract int maxParticipants();

    /**
     * Checks the session's own rule, e.g. a one-to-one session needs exactly one tutee.
     * Matcher checks this before accepting a booking.
     */
    public abstract boolean validate();

    /** Length of the session in minutes. */
    public abstract int durationMinutes();

    /** Name shown on screen, like "One-to-one". */
    public abstract String getTypeName();

    /** Adds a tutee if there is still a place. */
    public void addTutee(Tutee t) {
        if (participants.size() >= maxParticipants()) {
            throw new SessionFullException("Session is full");
        }
        participants.add(t);
        t.addBooking(this);
    }

    /** Removes a tutee, e.g. when they leave a group. */
    public void removeTutee(Tutee t) {
        participants.remove(t);
        t.removeBooking(this);
    }

    /** Marks the session as cancelled and frees its slot. */
    public void cancel() {
        status = "CANCELLED";
        if (slot != null) {
            slot.release();
        }
    }

    /** True after cancel(). */
    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }

    /** True when there are no places left. */
    public boolean isFull() {
        return participants.size() >= maxParticipants();
    }

    public int getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public Subject getSubject() {
        return subject;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    /** Read-only, so tutees only get added through addTutee(). */
    public List<Tutee> getTutees() {
        return Collections.unmodifiableList(participants);
    }

    // Saving and loading

    /** First word of the saved line, like GROUP. */
    protected abstract String typeCode();

    /** Extra fields for some session types. Empty by default. */
    protected String extraFields() {
        return "";
    }

    @Override
    public String toFileString() {
        List<String> ids = new ArrayList<>();
        for (Tutee t : participants) {
            ids.add(String.valueOf(t.getId()));
        }
        return typeCode() + "|" + id + "|" + status + "|" + tutor.getId() + "|"
                + subject.getCode() + "|" + subject.getName() + "|"
                + slot.getDay() + "|" + slot.getStartTime() + "|" + slot.getEndTime() + "|"
                + String.join(",", ids) + extraFields();
    }

    /**
     * Stores the loaded users so fromFileString() can turn the saved IDs back into
     * Tutor and Tutee objects. DataStore sets this after loading users.
     */
    public static void setKnownUsers(Map<Integer, User> users) {
        knownUsers = users;
    }

    // Helpers for fromFileString() in the subclasses

    /** Splits a line on "|". The -1 keeps empty fields at the end. */
    protected static String[] fields(String line) {
        return line.split("\\|", -1);
    }

    /** Session ID (2nd field). */
    protected static int idFrom(String[] f) {
        return Integer.parseInt(f[1]);
    }

    /** Tutor whose ID is in the 4th field. */
    protected static Tutor tutorFrom(String[] f) {
        User user = knownUsers.get(Integer.parseInt(f[3]));
        if (!(user instanceof Tutor)) {
            throw new IllegalArgumentException("No tutor with ID " + f[3]);
        }
        return (Tutor) user;
    }

    /** Subject from the code and name fields. */
    protected static Subject subjectFrom(String[] f) {
        return new Subject(f[4], f[5]);
    }

    /** Reuses the tutor's own TimeSlot so the session and tutor share it. */
    protected static TimeSlot slotFrom(String[] f, Tutor tutor) {
        TimeSlot slot = new TimeSlot(f[6], f[7], f[8]);
        TimeSlot own = tutor.findSlot(slot);
        return (own != null) ? own : slot;
    }

    /** Adds back the tutees listed in the line, like "4,5". */
    protected void addTuteesFrom(String[] f) {
        if (f[9].isEmpty()) {
            return;
        }
        for (String idText : f[9].split(",")) {
            User user = knownUsers.get(Integer.parseInt(idText));
            if (user instanceof Tutee && !isFull()) {
                addTutee((Tutee) user);
            }
        }
    }
}
