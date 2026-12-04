package tutoring.exception;

/** Thrown when an email or password is wrong. */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
