package tutoring;

/**
 * Run this class to start the program from an IDE (e.g. the Run button in VS Code).
 *
 * Why it exists: when the class with main() extends JavaFX's Application (like Main does),
 * Java checks for JavaFX before the program starts and stops with
 * "JavaFX runtime components are missing". Starting from a plain class avoids that check.
 */
public class Launcher {
    /** Just hands over to Main. */
    public static void main(String[] args) {
        Main.main(args);
    }
}
