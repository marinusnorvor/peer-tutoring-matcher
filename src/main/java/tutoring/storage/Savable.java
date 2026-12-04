package tutoring.storage;

/**
 * Anything that can be saved to and loaded from a file.
 * Each object is saved as ONE line of text, with the fields separated by "|".
 * Example: TUTEE|3|Ama Owusu|ama@example.com|pass123
 * Implemented by User (Tutor, Tutee) and Session (the three session types).
 */
public interface Savable {

    /**
     * Turns this object into one line of text so it can be written to a file.
     *
     * @return the line, with fields separated by "|" and no line break at the end
     */
    String toFileString();

    /**
     * Builds a NEW object of the same class from one line of text read from a file.
     * The object it is called on is not changed.
     *
     * @param line a line written earlier by toFileString()
     * @return the new object
     */
    Savable fromFileString(String line);
}
