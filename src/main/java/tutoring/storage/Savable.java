package tutoring.storage;

// Anything that can be saved to and loaded from a file.
// Each object is saved as ONE line of text, with the fields separated by "|".
// Example: TUTEE|3|Ama Owusu|ama@example.com|pass123|
public interface Savable {

    // Turns this object into one line of text so it can be written to a file.
    String toFileString();

    // Builds an object back from one line of text that was read from a file.
    Savable fromFileString(String line);
}
