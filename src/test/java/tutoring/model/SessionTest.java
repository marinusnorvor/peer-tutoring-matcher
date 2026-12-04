package tutoring.model;

import org.junit.jupiter.api.Test;
import tutoring.exception.SessionFullException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests for the three kinds of session.
public class SessionTest {

    private final Tutor tutor = new Tutor(1, "Kofi", "kofi@example.com", "pass");
    private final Subject oop = new Subject("CS213", "Object-Oriented Programming");

    private TimeSlot slot() {
        return new TimeSlot("Monday", "10:00", "11:00");
    }

    @Test
    public void oneToOneTakesOnlyOneTutee() {
        Session s = new OneToOneSession(1, "BOOKED", tutor, oop, slot());
        assertFalse(s.validate());
        s.addTutee(new Tutee(2, "Ama", "ama@example.com", "pass"));
        assertTrue(s.validate());
        assertThrows(SessionFullException.class,
                () -> s.addTutee(new Tutee(3, "Kwame", "kwame@example.com", "pass")));
    }

    @Test
    public void groupSessionUsesItsMaxSize() {
        GroupSession s = new GroupSession(1, "BOOKED", tutor, oop, slot(), 2);
        s.addTutee(new Tutee(2, "Ama", "ama@example.com", "pass"));
        s.addTutee(new Tutee(3, "Kwame", "kwame@example.com", "pass"));
        assertEquals(2, s.maxParticipants());
        assertTrue(s.validate());
        assertThrows(SessionFullException.class,
                () -> s.addTutee(new Tutee(4, "Abena", "abena@example.com", "pass")));
    }

    @Test
    public void examPrepSessionDetails() {
        ExamPrepSession s = new ExamPrepSession(1, "BOOKED", tutor, oop, slot(),
                LocalDate.of(2026, 12, 10), List.of("Inheritance"));
        assertEquals(10, s.maxParticipants());
        assertEquals(30, s.durationMinutes());
        assertEquals("Exam prep", s.getTypeName());
        assertEquals("Inheritance", s.getTopics().get(0));
    }

    @Test
    public void cancelFreesTheSlot() {
        TimeSlot t = slot();
        t.book();
        Session s = new OneToOneSession(1, "BOOKED", tutor, oop, t);
        s.cancel();
        assertTrue(s.isCancelled());
        assertFalse(t.isBooked());
    }

    @Test
    public void badTimesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot("Monday", "11:00", "10:00"));
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot("Monday", "ten", "11:00"));
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot("Monday", "25:00", "26:00"));
    }

    @Test
    public void tutorCannotHaveOverlappingFreeTimes() {
        tutor.addSlot(new TimeSlot("Monday", "10:00", "11:00"));
        assertThrows(IllegalArgumentException.class,
                () -> tutor.addSlot(new TimeSlot("Monday", "10:30", "11:30")));
    }

    @Test
    public void timeSlotsOverlapOnlyWhenTimesCross() {
        TimeSlot a = new TimeSlot("Monday", "10:00", "11:00");
        assertTrue(a.overlaps(new TimeSlot("monday", "10:30", "11:30")));
        assertFalse(a.overlaps(new TimeSlot("Monday", "11:00", "12:00")));
        assertFalse(a.overlaps(new TimeSlot("Tuesday", "10:00", "11:00")));
    }

    @Test
    public void freeTimeIsCutIntoThirtyMinuteSlots() {
        tutor.addFreeTime("Monday", "10:00", "11:30");
        assertEquals(3, tutor.getSlots().size());
        assertEquals("Monday 10:00-10:30", tutor.getSlots().get(0).toString());
        assertEquals("Monday 11:00-11:30", tutor.getSlots().get(2).toString());
    }

    @Test
    public void freeTimeMustBeInStepsOfThirtyMinutes() {
        assertThrows(IllegalArgumentException.class, () -> tutor.addFreeTime("Monday", "10:00", "10:45"));
        assertEquals(0, tutor.getSlots().size());
    }

    @Test
    public void overlappingFreeTimeAddsNothing() {
        tutor.addFreeTime("Monday", "10:00", "11:00");
        assertThrows(IllegalArgumentException.class, () -> tutor.addFreeTime("Monday", "09:00", "10:30"));
        assertEquals(2, tutor.getSlots().size());
    }
}
