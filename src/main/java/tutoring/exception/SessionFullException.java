package tutoring.exception;

/**
 * Thrown when a tutee tries to join a session with no places left.
 * It's unchecked because the screens only list sessions that aren't full,
 * so it should rarely happen.
 */
public class SessionFullException extends RuntimeException {
    public SessionFullException(String message) {
        super(message);
    }
}