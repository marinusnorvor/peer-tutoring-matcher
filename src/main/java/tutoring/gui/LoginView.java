package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tutoring.exception.InvalidLoginException;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.model.User;
import tutoring.service.Matcher;

import java.util.List;

// The screen where users log in. Tutors go to TutorView, tutees to TuteeView.
public class LoginView {

    private List<User> users;
    private Matcher matcher;

    private TextField emailField = new TextField();
    private PasswordField passwordField = new PasswordField();
    private Label messageLabel = new Label();

    public LoginView(List<User> users, Matcher matcher) {
        this.users = users;
        this.matcher = matcher;
    }

    public void show(Stage stage) {
        emailField.setPromptText("Email");
        passwordField.setPromptText("Password");
        Button loginButton = new Button("Log In");
        loginButton.setOnAction(e -> handleLogin(stage));
        passwordField.setOnAction(e -> handleLogin(stage));

        VBox root = new VBox(10,
                new Label("Peer Tutoring Matcher"),
                emailField, passwordField, loginButton, messageLabel);
        root.setPadding(new Insets(20));

        stage.setTitle("Peer Tutoring - Log In");
        stage.setScene(new Scene(root, 360, 240));
        stage.show();
    }

    private void handleLogin(Stage stage) {
        try {
            User user = login(emailField.getText().trim(), passwordField.getText());
            if (user instanceof Tutor) {
                new TutorView((Tutor) user, matcher).show(stage);
            } else {
                new TuteeView((Tutee) user, matcher).show(stage);
            }
        } catch (InvalidLoginException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    // Finds the user with this email and checks the password.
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
}
