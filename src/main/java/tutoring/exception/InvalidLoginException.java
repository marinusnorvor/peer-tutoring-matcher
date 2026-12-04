package tutoring.exception;

/** Thrown when the email or password is wrong. */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
