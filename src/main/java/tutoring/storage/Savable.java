package tutoring.storage;

/**
 * Something that can be saved to a file and loaded back.
 * Each object is one line with fields separated by "|", like
 * TUTEE|3|Ama Owusu|ama@example.com|pass123
 * User and Session implement it.
 */
public interface Savable {

    /**
     * Turns the object into one line of text for the file.
     *
     * @return the line, without a line break at the end
     */
    String toFileString();

    /**
     * Builds a new object of the same class from a saved line.
     * The object it's called on stays the same.
     *
     * @param line a line from toFileString()
     * @return the new object
     */
    Savable fromFileString(String line);
}
