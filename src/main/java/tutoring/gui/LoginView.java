package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tutoring.exception.InvalidLoginException;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.model.User;
import tutoring.service.Matcher;

import java.util.List;

/**
 * The first screen: log in, or register a new tutor or tutee account.
 * Tutors then go to TutorView and tutees to TuteeView.
 */
public class LoginView {

    private List<User> users;
    private Matcher matcher;

    // Log in
    private TextField emailField = new TextField();
    private PasswordField passwordField = new PasswordField();

    // Register
    private TextField newNameField = new TextField();
    private TextField newEmailField = new TextField();
    private PasswordField newPasswordField = new PasswordField();
    private ChoiceBox<String> roleBox = new ChoiceBox<>();

    private Label messageLabel = new Label();

    /**
     * @param users   every user loaded at start-up; new accounts are added to this list
     * @param matcher the matcher shared by the whole app
     */
    public LoginView(List<User> users, Matcher matcher) {
        this.users = users;
        this.matcher = matcher;
    }

    /** Builds the login and register form and puts it in the window. */
    public void show(Stage stage) {
        // --- Log in ---
        emailField.setPromptText("Email");
        passwordField.setPromptText("Password");
        Button loginButton = new Button("Log In");
        loginButton.setOnAction(e -> handleLogin(stage));
        passwordField.setOnAction(e -> handleLogin(stage));

        // --- Register ---
        newNameField.setPromptText("Full name");
        newEmailField.setPromptText("Email");
        newPasswordField.setPromptText("Password");
        roleBox.getItems().addAll("Tutee", "Tutor");
        roleBox.setValue("Tutee");
        Button registerButton = new Button("Register");
        registerButton.setOnAction(e -> handleRegister(stage));

        VBox root = new VBox(10,
                new Label("Peer Tutoring Matcher"),
                new Label("Log in"), emailField, passwordField, loginButton,
                new Separator(),
                new Label("New here? Register"), newNameField, newEmailField, newPasswordField,
                roleBox, registerButton,
                messageLabel);
        root.setPadding(new Insets(20));

        stage.setTitle("Peer Tutoring - Log In");
        stage.setScene(new Scene(root, 380, 520));
        stage.show();
    }

    private void handleLogin(Stage stage) {
        try {
            User user = login(emailField.getText().trim(), passwordField.getText());
            openHomeScreen(stage, user);
        } catch (InvalidLoginException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    private void handleRegister(Stage stage) {
        try {
            User user = register(newNameField.getText().trim(), newEmailField.getText().trim(),
                    newPasswordField.getText(), roleBox.getValue());
            openHomeScreen(stage, user);
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    /**
     * Tutors see the tutor screen, tutees see the tutee screen.
     * Log Out on either screen brings back a fresh login screen.
     */
    private void openHomeScreen(Stage stage, User user) {
        Runnable logOut = () -> new LoginView(users, matcher).show(stage);
        if (user instanceof Tutor) {
            new TutorView((Tutor) user, matcher, logOut).show(stage);
        } else {
            new TuteeView((Tutee) user, matcher, logOut).show(stage);
        }
    }

    /** Finds the user with this email and checks the password. */
    public User login(String email, String password) throws InvalidLoginException {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                if (user.login(password)) {
                    return user;
                }
                throw new InvalidLoginException("Wrong password.");
            }
        }
        throw new InvalidLoginException("No account with that email.");
    }

    /** Makes a new account. The email must not be used already. */
    public User register(String name, String email, String password, String role) {
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Please fill in your name, email and password.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email.");
        }
        int biggestId = 0;
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("An account with that email already exists.");
            }
            biggestId = Math.max(biggestId, user.getId());
        }

        User newUser;
        if (role.equals("Tutor")) {
            newUser = new Tutor(biggestId + 1, name, email, password);
            matcher.registerTutor((Tutor) newUser);
        } else {
            newUser = new Tutee(biggestId + 1, name, email, password);
        }
        users.add(newUser);
        return newUser;
    }
}
