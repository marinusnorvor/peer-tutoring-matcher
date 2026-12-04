package tutoring.service;

import tutoring.exception.BookingConflictException;
import tutoring.model.OneToOneSession;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Finds tutors that fit what a tutee needs, and books and cancels sessions.
public class Matcher {

    // Map: look up the tutors for a subject in one step.
    private Map<Subject, List<Tutor>> tutorsBySubject = new HashMap<>();

    // List: every session, kept in the order it was made.
    private List<Session> sessions = new ArrayList<>();

    // Set: every time slot that is currently booked (no duplicates).
    private Set<TimeSlot> bookedSlots = new HashSet<>();

    // Adds a tutor under every subject they can teach.
    public void registerTutor(Tutor t) {
        for (Subject s : t.getSubjects()) {
            List<Tutor> tutors = tutorsBySubject.get(s);
            if (tutors == null) {
                tutors = new ArrayList<>();
                tutorsBySubject.put(s, tutors);
            }
            if (!tutors.contains(t)) {
                tutors.add(t);
            }
        }
    }

    // All tutors who teach this subject (an empty list if none).
    public List<Tutor> findTutors(Subject s) {
        List<Tutor> tutors = tutorsBySubject.get(s);
        if (tutors == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(tutors);
    }

    // Books a one-to-one session. Fails if the tutor does not teach the subject,
    // or if the tutor or the tutee already has a session at an overlapping time.
    public Session bookSession(Tutee tutee, Tutor tutor, Subject subject, TimeSlot slot)
            throws BookingConflictException {
        if (!tutor.canTeach(subject)) {
            throw new BookingConflictException(tutor.getName() + " does not teach " + subject.getCode());
        }
        for (Session s : sessions) {
            if (s.isCancelled() || !s.getSlot().overlaps(slot)) {
                continue;
            }
            if (s.getTutor().equals(tutor)) {
                throw new BookingConflictException(tutor.getName() + " is already booked at " + s.getSlot());
            }
            if (s.getTutees().contains(tutee)) {
                throw new BookingConflictException("You already have a session at " + s.getSlot());
            }
        }

        Session session = new OneToOneSession(nextId(), "BOOKED", tutor, subject, slot);
        session.addTutee(tutee);
        addSession(session);
        return session;
    }

    // Cancels a session and frees its time slot.
    public void cancelSession(Session s) {
        s.cancel();
        bookedSlots.remove(s.getSlot());
    }

    // Adds an existing session, e.g. one loaded from a file by DataStore.
    public void addSession(Session s) {
        sessions.add(s);
        if (!s.isCancelled()) {
            s.getSlot().book();
            bookedSlots.add(s.getSlot());
        }
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public Set<TimeSlot> getBookedSlots() {
        return bookedSlots;
    }

    // One more than the biggest session ID so far.
    private int nextId() {
        int max = 0;
        for (Session s : sessions) {
            max = Math.max(max, s.getId());
        }
        return max + 1;
    }
}
