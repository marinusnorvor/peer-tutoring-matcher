package tutoring;

import javafx.application.Application;
import javafx.stage.Stage;
import tutoring.gui.LoginView;
import tutoring.model.User;
import tutoring.service.Matcher;
import tutoring.storage.DataStore;

import java.io.File;
import java.util.List;

/**
 * Starts the Peer Tutoring Matcher program.
 * 1. Loads the saved data when the app opens.
 * 2. Shows the login screen.
 * 3. Saves the data again when the app closes.
 */
public class Main extends Application {

    /** Where the program keeps its data between runs. */
    private static final String DATA_FOLDER = "data";

    /** Example data used the very first time the program runs. */
    private static final String SAMPLE_FOLDER = "sample-data";

    private DataStore dataStore;
    private Matcher matcher;
    private List<User> users;

    /** launch() starts JavaFX, which then calls start() below. */
    public static void main(String[] args) {
        // launch() starts JavaFX, which then calls start() below.
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // If there is no saved data yet, start from the sample data instead.
        String loadFolder = DATA_FOLDER;
        if (!new File(DATA_FOLDER, "users.txt").exists()) {
            loadFolder = SAMPLE_FOLDER;
        }

        DataStore loader = new DataStore(loadFolder);
        matcher = loader.loadAll();
        users = loader.getUsers();

        // From now on we always save into the data folder.
        dataStore = new DataStore(DATA_FOLDER);

        LoginView loginView = new LoginView(users, matcher);
        loginView.show(stage);
    }

    /** JavaFX calls stop() automatically when the window is closed. */
    @Override
    public void stop() {
        dataStore.saveAll(users, matcher.getSessions());
    }
}
