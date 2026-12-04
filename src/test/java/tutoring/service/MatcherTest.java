package tutoring.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tutoring.exception.BookingConflictException;
import tutoring.exception.SessionFullException;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests for finding tutors and the booking rules.
public class MatcherTest {

    private Matcher matcher;
    private Tutor kofi;
    private Tutor esi;
    private Tutee ama;
    private Tutee kwame;
    private final Subject oop = new Subject("CS213", "Object-Oriented Programming");

    private TimeSlot monday10() {
        return new TimeSlot("Monday", "10:00", "11:00");
    }

    @BeforeEach
    public void setUp() {
        matcher = new Matcher();

        kofi = new Tutor(1, "Kofi", "kofi@example.com", "pass");
        kofi.addSubject(oop);
        kofi.addSlot(monday10());
        kofi.addSlot(new TimeSlot("Tuesday", "14:00", "15:00"));
        matcher.registerTutor(kofi);

        esi = new Tutor(2, "Esi", "esi@example.com", "pass");
        esi.addSubject(oop);
        esi.addSlot(monday10());
        matcher.registerTutor(esi);

        ama = new Tutee(3, "Ama", "ama@example.com", "pass");
        kwame = new Tutee(4, "Kwame", "kwame@example.com", "pass");
    }

    // ---- Finding tutors ----

    @Test
    public void findTutorsBySubjectCode() {
        assertEquals(2, matcher.findTutors(new Subject("cs213", "")).size());
        assertEquals(0, matcher.findTutors(new Subject("MATH141", "")).size());
    }

    @Test
    public void removingASubjectUpdatesTheSearch() {
        kofi.removeSubject(oop);
        matcher.updateTutor(kofi);
        assertEquals(1, matcher.findTutors(oop).size());
    }

    // ---- One-to-one booking ----

    @Test
    public void bookAndCancelASession() throws Exception {
        Session s = ama.requestSession(matcher, kofi, oop, monday10());
        assertEquals(1, ama.viewBookings().size());
        assertTrue(s.getSlot().isBooked());

        ama.cancelBooking(matcher, s);
        assertEquals(0, ama.viewBookings().size());
        assertFalse(s.getSlot().isBooked());
        assertEquals(0, matcher.getBookedSlots().size());
    }

    @Test
    public void cannotBookATimeTheTutorIsNotFree() {
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(ama, kofi, oop, new TimeSlot("Friday", "10:00", "11:00")));
    }

    @Test
    public void tutorCannotBeDoubleBooked() throws Exception {
        matcher.bookSession(ama, kofi, oop, monday10());
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(kwame, kofi, oop, monday10()));
    }

    @Test
    public void twoTutorsCanBeBookedAtTheSameTime() throws Exception {
        matcher.bookSession(ama, kofi, oop, monday10());
        matcher.bookSession(kwame, esi, oop, monday10());
        assertEquals(2, matcher.getBookedSlots().size());
    }

    @Test
    public void tuteeCannotBeInTwoPlacesAtOnce() throws Exception {
        matcher.bookSession(ama, kofi, oop, monday10());
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(ama, esi, oop, monday10()));
    }

    @Test
    public void cannotBookASubjectTheTutorDoesNotTeach() {
        assertThrows(BookingConflictException.class,
                () -> matcher.bookSession(ama, kofi, new Subject("MATH141", "Calculus"), monday10()));
    }

    @Test
    public void cannotRemoveABookedSlot() throws Exception {
        matcher.bookSession(ama, kofi, oop, monday10());
        assertThrows(BookingConflictException.class, () -> matcher.removeFreeSlot(kofi, monday10()));
    }

    // ---- Group and exam prep sessions ----

    @Test
    public void tuteesJoinAGroupUntilItIsFull() throws Exception {
        Session group = matcher.createGroupSession(kofi, oop, monday10(), 2);
        assertEquals(1, matcher.findOpenSessions(oop).size());

        matcher.joinSession(ama, group);
        matcher.joinSession(kwame, group);
        assertEquals(0, matcher.findOpenSessions(oop).size());

        Tutee abena = new Tutee(5, "Abena", "abena@example.com", "pass");
        assertThrows(SessionFullException.class, () -> matcher.joinSession(abena, group));
    }

    @Test
    public void cannotJoinTheSameSessionTwice() throws Exception {
        Session group = matcher.createGroupSession(kofi, oop, monday10(), 3);
        matcher.joinSession(ama, group);
        assertThrows(BookingConflictException.class, () -> matcher.joinSession(ama, group));
    }

    @Test
    public void leavingAGroupKeepsItRunning() throws Exception {
        Session group = matcher.createGroupSession(kofi, oop, monday10(), 3);
        matcher.joinSession(ama, group);
        matcher.joinSession(kwame, group);

        ama.cancelBooking(matcher, group);
        assertFalse(group.isCancelled());
        assertEquals(1, group.getTutees().size());
        assertEquals(0, ama.viewBookings().size());
    }

    @Test
    public void groupsAreLimitedToFive() {
        assertThrows(IllegalArgumentException.class,
                () -> matcher.createGroupSession(kofi, oop, monday10(), 6));
    }

    @Test
    public void examPrepSessionCanBeCreatedAndJoined() throws Exception {
        Session exam = matcher.createExamPrepSession(kofi, oop, monday10(),
                LocalDate.of(2026, 12, 10), List.of("Inheritance"));
        matcher.joinSession(ama, exam);
        assertTrue(exam.validate());
        assertEquals(30, exam.durationMinutes());
    }

    @Test
    public void subjectListOnlyHasSubjectsSomeoneTeaches() {
        Subject maths = new Subject("MATH141", "Calculus I");
        kofi.addSubject(maths);
        matcher.updateTutor(kofi);
        assertEquals(2, matcher.getSubjects().size());
        assertEquals("CS213", matcher.getSubjects().get(0).getCode());

        kofi.removeSubject(maths);
        matcher.updateTutor(kofi);
        assertEquals(1, matcher.getSubjects().size());
    }

    @Test
    public void bookedSlotShowsItsSession() throws Exception {
        TimeSlot kofisSlot = kofi.findSlot(monday10());
        assertEquals(null, matcher.findSessionAt(kofisSlot));
        Session s = matcher.bookSession(ama, kofi, oop, monday10());
        assertEquals(s, matcher.findSessionAt(kofisSlot));
        matcher.cancelSession(s);
        assertEquals(null, matcher.findSessionAt(kofisSlot));
    }
}
