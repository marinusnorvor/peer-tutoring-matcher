package tutoring.service;

import tutoring.exception.BookingConflictException;
import tutoring.model.ExamPrepSession;
import tutoring.model.GroupSession;
import tutoring.model.OneToOneSession;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds all the booking rules, so they're in one place and can be tested without the GUI.
 *
 * Every booking goes through the two steps from our use case diagram:
 *   1. Check availability: the tutor teaches the subject and has that slot free,
 *      and the tutee has nothing else at that time.
 *   2. Validate booking: the session's own validate() rule passes.
 */
public class Matcher {

    /** Tutors for each subject, so finding tutors is one get() instead of a loop. */
    private Map<Subject, List<Tutor>> tutorsBySubject = new HashMap<>();

    /** All sessions in the order they were made, which is also the save order. */
    private List<Session> sessions = new ArrayList<>();

    /** Slots that are taken right now. A set can't hold the same slot twice. */
    private Set<TimeSlot> bookedSlots = new HashSet<>();

    // Tutors

    /** Adds the tutor under each subject they teach. */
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

    /** Re-adds the tutor under their current subjects after they change. */
    public void updateTutor(Tutor t) {
        for (List<Tutor> tutors : tutorsBySubject.values()) {
            tutors.remove(t);
        }
        registerTutor(t);
    }

    /**
     * Tutors who teach this subject.
     *
     * @param s the subject; only the code is compared
     * @return a copy of the list, empty if nobody teaches it
     */
    public List<Tutor> findTutors(Subject s) {
        List<Tutor> tutors = tutorsBySubject.get(s);
        if (tutors == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(tutors);
    }

    /** Subjects that at least one tutor teaches, sorted by code. Used for the tutee's drop-down. */
    public List<Subject> getSubjects() {
        List<Subject> subjects = new ArrayList<>();
        for (Subject s : tutorsBySubject.keySet()) {
            if (!tutorsBySubject.get(s).isEmpty()) {
                subjects.add(s);
            }
        }
        subjects.sort((a, b) -> a.getCode().compareTo(b.getCode()));
        return subjects;
    }

    /**
     * Removes a tutor's free slot, unless it's booked.
     *
     * @throws BookingConflictException if a session is using the slot
     */
    public void removeFreeSlot(Tutor tutor, TimeSlot slot) throws BookingConflictException {
        TimeSlot own = tutor.findSlot(slot);
        if (own != null && bookedSlots.contains(own)) {
            throw new BookingConflictException("You cannot remove " + own + " because it is booked.");
        }
        tutor.removeSlot(slot);
    }

    // Booking

    /**
     * Main booking journey: check availability, create the session, validate it,
     * then add it and mark the slot as booked.
     *
     * @param slot the time wanted, matched to the tutor's own slot
     * @return the new session
     * @throws BookingConflictException if the tutor doesn't teach the subject or isn't free,
     *         or the tutee already has a session then
     */
    public Session bookSession(Tutee tutee, Tutor tutor, Subject subject, TimeSlot slot)
            throws BookingConflictException {
        TimeSlot freeSlot = checkTutorIsFree(tutor, subject, slot);
        checkTuteeIsFree(tutee, freeSlot);

        Session session = new OneToOneSession(nextId(), "BOOKED", tutor, subject, freeSlot);
        session.addTutee(tutee);
        if (!session.validate()) {
            session.removeTutee(tutee);
            throw new BookingConflictException("This booking is not valid.");
        }
        addSession(session);
        return session;
    }

    /**
     * Opens an empty group session in one of the tutor's free slots.
     *
     * @param maxSize places in the group (2-5)
     * @return the new session
     * @throws BookingConflictException if the tutor doesn't teach the subject or the slot isn't free
     */
    public Session createGroupSession(Tutor tutor, Subject subject, TimeSlot slot, int maxSize)
            throws BookingConflictException {
        TimeSlot freeSlot = checkTutorIsFree(tutor, subject, slot);
        Session session = new GroupSession(nextId(), "BOOKED", tutor, subject, freeSlot, maxSize);
        addSession(session);
        return session;
    }

    /**
     * Opens an empty exam prep session in one of the tutor's free slots.
     *
     * @return the new session
     * @throws BookingConflictException if the tutor doesn't teach the subject or the slot isn't free
     */
    public Session createExamPrepSession(Tutor tutor, Subject subject, TimeSlot slot,
                                         LocalDate examDate, List<String> topics)
            throws BookingConflictException {
        TimeSlot freeSlot = checkTutorIsFree(tutor, subject, slot);
        Session session = new ExamPrepSession(nextId(), "BOOKED", tutor, subject, freeSlot, examDate, topics);
        addSession(session);
        return session;
    }

    /**
     * Adds a tutee to a group or exam prep session.
     *
     * @throws BookingConflictException if the session is cancelled, the tutee already joined,
     *         or they have another session then
     * @throws tutoring.exception.SessionFullException if there are no places left
     */
    public void joinSession(Tutee tutee, Session session) throws BookingConflictException {
        if (session.isCancelled()) {
            throw new BookingConflictException("This session has been cancelled.");
        }
        if (session.getTutees().contains(tutee)) {
            throw new BookingConflictException("You have already joined this session.");
        }
        checkTuteeIsFree(tutee, session.getSlot());

        session.addTutee(tutee);
        if (!session.validate()) {
            session.removeTutee(tutee);
            throw new BookingConflictException("This booking is not valid.");
        }
    }

    /** Group and exam prep sessions with places left. A null subject means all subjects. */
    public List<Session> findOpenSessions(Subject subject) {
        List<Session> open = new ArrayList<>();
        for (Session s : sessions) {
            boolean forThisSubject = (subject == null) || s.getSubject().equals(subject);
            if (forThisSubject && s.maxParticipants() > 1 && !s.isCancelled() && !s.isFull()) {
                open.add(s);
            }
        }
        return open;
    }

    // Cancelling

    /**
     * A one-to-one session is cancelled completely. Leaving a group only removes
     * that tutee, and the group carries on.
     */
    public void cancelBooking(Tutee tutee, Session session) {
        if (session.maxParticipants() == 1) {
            cancelSession(session);
        } else {
            session.removeTutee(tutee);
        }
    }

    /** Cancels the whole session and frees its slot. */
    public void cancelSession(Session s) {
        s.cancel();
        bookedSlots.remove(s.getSlot());
    }

    // Other

    /** Adds an existing session, e.g. one loaded by DataStore. */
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

    /** The active session using this slot, or null if it's free. */
    public Session findSessionAt(TimeSlot slot) {
        for (Session s : sessions) {
            if (s.getSlot() == slot && !s.isCancelled()) {
                return s;
            }
        }
        return null;
    }

    /** Availability check for the tutor. Returns the tutor's own slot. */
    private TimeSlot checkTutorIsFree(Tutor tutor, Subject subject, TimeSlot slot)
            throws BookingConflictException {
        if (!tutor.canTeach(subject)) {
            throw new BookingConflictException(tutor.getName() + " does not teach " + subject.getCode() + ".");
        }
        TimeSlot own = tutor.findSlot(slot);
        if (own == null) {
            throw new BookingConflictException(tutor.getName() + " is not free at " + slot + ".");
        }
        if (bookedSlots.contains(own)) {
            throw new BookingConflictException(tutor.getName() + " is already booked at " + own + ".");
        }
        return own;
    }

    /** Availability check for the tutee: nothing else at an overlapping time. */
    private void checkTuteeIsFree(Tutee tutee, TimeSlot slot) throws BookingConflictException {
        for (Session s : tutee.viewBookings()) {
            if (s.getSlot().overlaps(slot)) {
                throw new BookingConflictException("You already have a session at " + s.getSlot() + ".");
            }
        }
    }

    /** Next free session ID. */
    private int nextId() {
        int max = 0;
        for (Session s : sessions) {
            max = Math.max(max, s.getId());
        }
        return max + 1;
    }
}
