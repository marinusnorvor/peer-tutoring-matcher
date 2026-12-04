package tutoring.model;

import tutoring.exception.SessionFullException;
import tutoring.storage.Savable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A tutoring session between one tutor and one or more tutees.
 * Each kind of session decides its own size, rules and length.
 *
 * Saved as one line (see Savable):
 *   TYPE|id|status|tutorId|subjectCode|subjectName|day|startTime|endTime|tuteeIds[|extra fields]
 * The tutor and tutees are saved by ID only, so loading can link the session
 * back to the same Tutor and Tutee objects.
 */
public abstract class Session implements Savable {
    private int id;
    private String status;
    private Tutor tutor;
    private Subject subject;
    private TimeSlot slot;
    private List<Tutee> participants = new ArrayList<>();

    /** Users that have been loaded, by ID. DataStore fills this before loading sessions. */
    private static Map<Integer, User> knownUsers = new HashMap<>();

    /**
     * @param id      a number that is unique among all sessions
     * @param status  "BOOKED" or "CANCELLED"
     * @param tutor   the tutor running the session
     * @param subject what the session is about
     * @param slot    the tutor's own free slot the session uses
     */
    public Session(int id, String status, Tutor tutor, Subject subject, TimeSlot slot) {
        this.id = id;
        this.status = status;
        this.tutor = tutor;
        this.subject = subject;
        this.slot = slot;
    }

    /** How many tutees this kind of session allows. Each subclass gives its own answer. */
    public abstract int maxParticipants();

    /**
     * Whether the session follows its own rules, e.g. a one-to-one session must have
     * exactly one tutee. Matcher calls this before it accepts a booking.
     */
    public abstract boolean validate();

    /** The length of this kind of session, in minutes. */
    public abstract int durationMinutes();

    /** The name shown on screen, e.g. "One-to-one". Each subclass gives its own. */
    public abstract String getTypeName();

    /** Adds a tutee, unless the session already has as many as it allows. */
    public void addTutee(Tutee t) {
        if (participants.size() >= maxParticipants()) {
            throw new SessionFullException("Session is full");
        }
        participants.add(t);
        t.addBooking(this);
    }

    /** Takes a tutee out of the session (used when they leave a group). */
    public void removeTutee(Tutee t) {
        participants.remove(t);
        t.removeBooking(this);
    }

    /** Marks the session as cancelled and frees its time slot. */
    public void cancel() {
        status = "CANCELLED";
        if (slot != null) {
            slot.release();
        }
    }

    /** True once cancel() has been called. */
    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }

    /** True when no more tutees can join. */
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

    /** Read-only, so tutees can only be added through addTutee(). */
    public List<Tutee> getTutees() {
        return Collections.unmodifiableList(participants);
    }

    // ===================== Savable =====================

    /** The word saved at the start of the line, e.g. GROUP. */
    protected abstract String typeCode();

    /** Fields only some session types have. Empty unless a subclass overrides it. */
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
     * Gives the session classes the users that were just loaded, so fromFileString()
     * can turn the IDs in a saved line back into the real Tutor and Tutee objects.
     * DataStore calls this after loading users and before loading sessions.
     */
    public static void setKnownUsers(Map<Integer, User> users) {
        knownUsers = users;
    }

    // ---- Helpers the subclasses use in fromFileString() ----

    /** Splits a saved line on "|". The -1 keeps empty fields at the end. */
    protected static String[] fields(String line) {
        return line.split("\\|", -1);
    }

    /** The session ID, which is the 2nd field. */
    protected static int idFrom(String[] f) {
        return Integer.parseInt(f[1]);
    }

    /** Finds the tutor whose ID is in the 4th field. */
    protected static Tutor tutorFrom(String[] f) {
        User user = knownUsers.get(Integer.parseInt(f[3]));
        if (!(user instanceof Tutor)) {
            throw new IllegalArgumentException("No tutor with ID " + f[3]);
        }
        return (Tutor) user;
    }

    /** Rebuilds the subject from the code and name fields. */
    protected static Subject subjectFrom(String[] f) {
        return new Subject(f[4], f[5]);
    }

    /** Uses the tutor's own TimeSlot object if they have it, so both share one slot. */
    protected static TimeSlot slotFrom(String[] f, Tutor tutor) {
        TimeSlot slot = new TimeSlot(f[6], f[7], f[8]);
        TimeSlot own = tutor.findSlot(slot);
        return (own != null) ? own : slot;
    }

    /** Adds the tutees listed in the line (e.g. "4,5") back into this session. */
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
