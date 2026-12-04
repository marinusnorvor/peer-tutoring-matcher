package tutoring;

/**
 * Starts the program from an IDE like VS Code.
 * Main extends Application, and running it directly gives the error
 * "JavaFX runtime components are missing". Starting from this plain class gets around that.
 */
public class Launcher {
    /** Passes straight on to Main. */
    public static void main(String[] args) {
        Main.main(args);
    }
}
