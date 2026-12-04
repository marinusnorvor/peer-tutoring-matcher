package tutoring.exception;

/**
 * Thrown when a tutee tries to join a session that has no places left.
 * It is unchecked (extends RuntimeException), because the screens check isFull()
 * before offering a session, so normally it never happens.
 */
public class SessionFullException extends RuntimeException {
    public SessionFullException(String message) {
        super(message);
    }
}