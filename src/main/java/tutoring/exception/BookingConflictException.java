package tutoring.exception;

/**
 * Thrown when a booking cannot go ahead: the tutor is busy or not free at that time,
 * they do not teach the subject, or the tutee already has a session then.
 * It is a checked exception, so the code that books has to deal with it.
 */
public class BookingConflictException extends Exception {
    public BookingConflictException(String message) {
        super(message);
    }
}