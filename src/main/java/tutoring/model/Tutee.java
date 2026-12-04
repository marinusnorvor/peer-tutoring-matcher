package tutoring.model;

import tutoring.exception.BookingConflictException;
import tutoring.service.Matcher;

import java.util.ArrayList;
import java.util.List;

/** A tutee is a student who books sessions. */
public class Tutee extends User {
    private List<Session> bookings = new ArrayList<>();

    /** Makes a tutee. They start with no bookings. */
    public Tutee(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getRole() {
        return "Tutee";
    }

    /** Asks the matcher to book a one-to-one session with this tutor. */
    public Session requestSession(Matcher matcher, Tutor tutor, Subject subject, TimeSlot slot)
            throws BookingConflictException {
        return matcher.bookSession(this, tutor, subject, slot);
    }

    /** Joins a group or exam prep session that a tutor has opened. */
    public void joinSession(Matcher matcher, Session s) throws BookingConflictException {
        matcher.joinSession(this, s);
    }

    /** Cancels a one-to-one booking, or leaves a group / exam prep session. */
    public void cancelBooking(Matcher matcher, Session s) {
        matcher.cancelBooking(this, s);
    }

    /** The sessions this tutee is booked on that are not cancelled. */
    public List<Session> viewBookings() {
        List<Session> active = new ArrayList<>();
        for (Session s : bookings) {
            if (!s.isCancelled()) {
                active.add(s);
            }
        }
        return active;
    }

    // ===================== Savable =====================
    // TUTEE|id|name|email|passwordHash
    // Bookings are not saved here: each session saves its tutee IDs instead.

    @Override
    public String toFileString() {
        return commonFields();
    }

    @Override
    public Tutee fromFileString(String line) {
        String[] f = fields(line);
        return new Tutee(Integer.parseInt(f[1]), f[2], f[3], f[4]);
    }

    /** Called by Session.addTutee() so both sides know about the booking. */
    void addBooking(Session s) {
        if (!bookings.contains(s)) {
            bookings.add(s);
        }
    }

    /** Called by Session.removeTutee(). */
    void removeBooking(Session s) {
        bookings.remove(s);
    }
}
