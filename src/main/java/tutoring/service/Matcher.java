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
 * The Matcher holds all the booking rules. The screens only call these methods,
 * so every rule lives in one place and can be tested without the GUI.
 *
 * Booking a session always does two checks (from our use case diagram):
 *   1. Check availability - the tutor teaches the subject, has that free slot,
 *      and the slot is not already booked; the tutee has no clash at that time.
 *   2. Validate booking   - the session's own validate() rule must pass.
 */
public class Matcher {

    /** Map: subject -> the tutors who teach it. Finding tutors is one get(), no looping through everyone. */
    private Map<Subject, List<Tutor>> tutorsBySubject = new HashMap<>();

    /** List: every session in the order it was made, which is also the order they are saved in. */
    private List<Session> sessions = new ArrayList<>();

    /** Set: the slots that are taken right now. A slot can only be in here once. */
    private Set<TimeSlot> bookedSlots = new HashSet<>();

    // ===================== Tutors =====================

    /** Adds a tutor under every subject they can teach. */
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

    /** Call this after a tutor adds or removes a subject, so searches stay correct. */
    public void updateTutor(Tutor t) {
        for (List<Tutor> tutors : tutorsBySubject.values()) {
            tutors.remove(t);
        }
        registerTutor(t);
    }

    /**
     * All tutors who teach this subject.
     *
     * @param s the subject to search for; only the code matters, so new Subject("CS213", "") works
     * @return a new list (empty if nobody teaches it), so changing it does not change the Matcher
     */
    public List<Tutor> findTutors(Subject s) {
        List<Tutor> tutors = tutorsBySubject.get(s);
        if (tutors == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(tutors);
    }

    /**
     * Every subject that at least one tutor teaches, sorted by code.
     * The tutee screen shows these in a drop-down, so tutees don't need to know the codes.
     */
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
     * A tutor can remove a free time, but not one that is already booked.
     *
     * @throws BookingConflictException if a session is using that slot
     */
    public void removeFreeSlot(Tutor tutor, TimeSlot slot) throws BookingConflictException {
        TimeSlot own = tutor.findSlot(slot);
        if (own != null && bookedSlots.contains(own)) {
            throw new BookingConflictException("You cannot remove " + own + " because it is booked.");
        }
        tutor.removeSlot(slot);
    }

    // ===================== Booking =====================

    /**
     * A tutee books a one-to-one session in one of the tutor's free slots.
     * This is the main booking journey: check availability, make the session,
     * validate it, then save it in the list and mark the slot as booked.
     *
     * @param slot the time wanted; it is matched to the tutor's own slot with the same time
     * @return the new session
     * @throws BookingConflictException if the tutor does not teach the subject, is not free
     *         or already booked then, or if the tutee already has a session at that time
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
     * A tutor opens a group session in one of their free slots. Tutees join it later.
     *
     * @param maxSize how many tutees can join (2-5)
     * @return the new, empty group session
     * @throws BookingConflictException if the tutor does not teach the subject or the slot is not free
     */
    public Session createGroupSession(Tutor tutor, Subject subject, TimeSlot slot, int maxSize)
            throws BookingConflictException {
        TimeSlot freeSlot = checkTutorIsFree(tutor, subject, slot);
        Session session = new GroupSession(nextId(), "BOOKED", tutor, subject, freeSlot, maxSize);
        addSession(session);
        return session;
    }

    /**
     * A tutor opens an exam prep session in one of their free slots.
     *
     * @return the new, empty exam prep session
     * @throws BookingConflictException if the tutor does not teach the subject or the slot is not free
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
     * A tutee joins a group or exam prep session.
     *
     * @throws BookingConflictException if the session was cancelled, the tutee is already in it,
     *         or the tutee has another session at that time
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

    /**
     * Group and exam prep sessions that still have space, for one subject
     * (or for every subject if subject is null).
     */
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

    // ===================== Cancelling =====================

    /**
     * A tutee cancels: a one-to-one session is cancelled completely,
     * but leaving a group only takes that tutee out, so the group still runs.
     */
    public void cancelBooking(Tutee tutee, Session session) {
        if (session.maxParticipants() == 1) {
            cancelSession(session);
        } else {
            session.removeTutee(tutee);
        }
    }

    /** Cancels a whole session (used by the tutor) and frees its time slot. */
    public void cancelSession(Session s) {
        s.cancel();
        bookedSlots.remove(s.getSlot());
    }

    // ===================== Other =====================

    /** Adds an existing session, e.g. one loaded from a file by DataStore. */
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

    /** The active session that is using this slot, or null if the slot is free. */
    public Session findSessionAt(TimeSlot slot) {
        for (Session s : sessions) {
            if (s.getSlot() == slot && !s.isCancelled()) {
                return s;
            }
        }
        return null;
    }

    /** Check availability for the tutor. Returns the tutor's own slot object. */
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

    /** Check availability for the tutee: no other session of theirs at an overlapping time. */
    private void checkTuteeIsFree(Tutee tutee, TimeSlot slot) throws BookingConflictException {
        for (Session s : tutee.viewBookings()) {
            if (s.getSlot().overlaps(slot)) {
                throw new BookingConflictException("You already have a session at " + s.getSlot() + ".");
            }
        }
    }

    /** One more than the biggest session ID so far. */
    private int nextId() {
        int max = 0;
        for (Session s : sessions) {
            max = Math.max(max, s.getId());
        }
        return max + 1;
    }
}
