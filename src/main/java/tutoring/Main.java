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
 * The main JavaFX class. It loads the saved data, shows the login screen,
 * and saves everything again when the window is closed.
 */
public class Main extends Application {

    /** Folder where the data is saved between runs. */
    private static final String DATA_FOLDER = "data";

    /** Example data, used the first time the program runs. */
    private static final String SAMPLE_FOLDER = "sample-data";

    private DataStore dataStore;
    private Matcher matcher;
    private List<User> users;

    /** launch() starts JavaFX, which then calls start(). */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // No saved data yet, so start from the sample data.
        String loadFolder = DATA_FOLDER;
        if (!new File(DATA_FOLDER, "users.txt").exists()) {
            loadFolder = SAMPLE_FOLDER;
        }

        DataStore loader = new DataStore(loadFolder);
        matcher = loader.loadAll();
        users = loader.getUsers();

        // We always save into the data folder.
        dataStore = new DataStore(DATA_FOLDER);

        LoginView loginView = new LoginView(users, matcher);
        loginView.show(stage);
    }

    /** JavaFX calls this when the window is closed. */
    @Override
    public void stop() {
        dataStore.saveAll(users, matcher.getSessions());
    }
}
