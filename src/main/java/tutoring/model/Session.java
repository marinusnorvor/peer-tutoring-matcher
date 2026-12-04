package tutoring.model;

import tutoring.exception.SessionFullException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A tutoring session between one tutor and one or more tutees.
// Each kind of session decides its own size, rules and length.
public abstract class Session {
    private int id;
    private String status;
    private Tutor tutor;
    private Subject subject;
    private TimeSlot slot;
    private List<Tutee> participants = new ArrayList<>();

    public Session(int id, String status, Tutor tutor, Subject subject, TimeSlot slot) {
        this.id = id;
        this.status = status;
        this.tutor = tutor;
        this.subject = subject;
        this.slot = slot;
    }

    public abstract int maxParticipants();

    public abstract boolean validate();

    public abstract int durationMinutes();

    // Adds a tutee, unless the session already has as many as it allows.
    public void addTutee(Tutee t) {
        if (participants.size() >= maxParticipants()) {
            throw new SessionFullException("Session is full");
        }
        participants.add(t);
        t.addBooking(this);
    }

    // Marks the session as cancelled and frees its time slot.
    public void cancel() {
        status = "CANCELLED";
        if (slot != null) {
            slot.release();
        }
    }

    public boolean isCancelled() {
        return "CANCELLED".equals(status);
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

    // Read-only, so tutees can only be added through addTutee().
    public List<Tutee> getTutees() {
        return Collections.unmodifiableList(participants);
    }
}
