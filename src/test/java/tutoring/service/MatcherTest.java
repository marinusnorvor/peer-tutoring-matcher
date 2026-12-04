package tutoring.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tutoring.exception.BookingConflictException;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests for finding tutors and the booking journey.
public class MatcherTest {

    private Matcher matcher;
    private Tutor kofi;
    private Tutee ama;
    private Tutee kwame;
    private final Subject oop = new Subject("CS213", "Object-Oriented Programming");

    @BeforeEach
    public void setUp() {
        matcher = new Matcher();
        kofi = new Tutor(1, "Kofi", "kofi@example.com", "pass");
        kofi.addSubject(oop);
        matcher.registerTutor(kofi);
        ama = new Tutee(2, "Ama", "ama@example.com", "pass");
        kwame = new Tutee(3, "Kwame", "kwame@example.com", "pass");
    }

    @Test
    public void findTutorsBySubjectCode() {
        assertEquals(1, matcher.findTutors(new Subject("cs213", "")).size());
        assertEquals(0, matcher.findTutors(new Subject("MATH141", "")).size());
    }

    @Test
    public void bookAndCancelASession() throws Exception {
        Session s = ama.requestSession(matcher, kofi, oop, new TimeSlot("Monday", "10:00", "11:00"));
        assertEquals(1, ama.viewBookings().size());
        assertTrue(s.getSlot().isBooked());

        ama.cancelBooking(matcher, s);
        assertEquals(0, ama.viewBookings().size());
        assertEquals(0, matcher.getBookedSlots().size());
    }

    @Test
    public void tutorCannotBeDoubleBooked() throws Exception {
        matcher.bookSession(ama, kofi, oop, new TimeSlot("Monday", "10:00", "11:00"));
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(kwame, kofi, oop, new TimeSlot("Monday", "10:30", "11:30")));
    }

    @Test
    public void cannotBookASubjectTheTutorDoesNotTeach() {
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(ama, kofi, new Subject("MATH141", "Calculus"),
                        new TimeSlot("Monday", "10:00", "11:00")));
    }
}
