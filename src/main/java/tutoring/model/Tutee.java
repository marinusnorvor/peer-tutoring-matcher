package tutoring.model;

import tutoring.exception.BookingConflictException;
import tutoring.service.Matcher;

import java.util.ArrayList;
import java.util.List;

/** A student who books sessions. */
public class Tutee extends User {
    private List<Session> bookings = new ArrayList<>();

    /** A new tutee has no bookings. */
    public Tutee(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getRole() {
        return "Tutee";
    }

    /** Books a one-to-one session through the matcher. */
    public Session requestSession(Matcher matcher, Tutor tutor, Subject subject, TimeSlot slot)
            throws BookingConflictException {
        return matcher.bookSession(this, tutor, subject, slot);
    }

    /** Joins a group or exam prep session a tutor has opened. */
    public void joinSession(Matcher matcher, Session s) throws BookingConflictException {
        matcher.joinSession(this, s);
    }

    /** Cancels a one-to-one booking or leaves a group session. */
    public void cancelBooking(Matcher matcher, Session s) {
        matcher.cancelBooking(this, s);
    }

    /** This tutee's sessions that aren't cancelled. */
    public List<Session> viewBookings() {
        List<Session> active = new ArrayList<>();
        for (Session s : bookings) {
            if (!s.isCancelled()) {
                active.add(s);
            }
        }
        return active;
    }

    // Saving
    // TUTEE|id|name|email|passwordHash
    // Bookings aren't saved here, because each session saves its tutee IDs.

    @Override
    public String toFileString() {
        return commonFields();
    }

    @Override
    public Tutee fromFileString(String line) {
        String[] f = fields(line);
        return new Tutee(Integer.parseInt(f[1]), f[2], f[3], f[4]);
    }

    /** Used by Session.addTutee() so both sides know about the booking. */
    void addBooking(Session s) {
        if (!bookings.contains(s)) {
            bookings.add(s);
        }
    }

    /** Used by Session.removeTutee(). */
    void removeBooking(Session s) {
        bookings.remove(s);
    }
}
