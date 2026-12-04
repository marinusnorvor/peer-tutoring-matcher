package tutoring.exception;

/**
 * Thrown when a booking can't go ahead: the tutor doesn't teach the subject,
 * isn't free at that time, or the tutee already has a session then.
 * It's a checked exception, so the booking code has to handle it.
 */
public class BookingConflictException extends Exception {
    public BookingConflictException(String message) {
        super(message);
    }
}