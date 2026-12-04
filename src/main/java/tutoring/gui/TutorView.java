package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.service.Matcher;

import java.util.ArrayList;
import java.util.List;

// The screen a tutor sees after logging in:
// the subjects they teach, and their sessions, which they can cancel.
public class TutorView {

    private Tutor tutor;
    private Matcher matcher;

    private ListView<String> sessionList = new ListView<>();
    private List<Session> mySessions = new ArrayList<>();  // same order as sessionList
    private Label messageLabel = new Label();

    public TutorView(Tutor tutor, Matcher matcher) {
        this.tutor = tutor;
        this.matcher = matcher;
    }

    public void show(Stage stage) {
        ListView<String> subjectList = new ListView<>();
        for (Subject s : tutor.getSubjects()) {
            subjectList.getItems().add(s.toString());
        }
        subjectList.setPrefHeight(100);

        sessionList.setPrefHeight(200);
        Button cancelButton = new Button("Cancel Selected Session");
        cancelButton.setOnAction(e -> cancelSession());

        VBox root = new VBox(10,
                new Label("Welcome, " + tutor.getName()),
                new Label("Subjects I teach"), subjectList,
                new Label("My sessions"), sessionList, cancelButton,
                messageLabel);
        root.setPadding(new Insets(15));

        refreshSessions();

        stage.setTitle("Peer Tutoring - Tutor");
        stage.setScene(new Scene(root, 520, 500));
        stage.show();
    }

    private void cancelSession() {
        int index = sessionList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            messageLabel.setText("Please select a session to cancel.");
            return;
        }
        matcher.cancelSession(mySessions.get(index));
        messageLabel.setText("Session cancelled.");
        refreshSessions();
    }

    // Shows this tutor's sessions that are not cancelled.
    private void refreshSessions() {
        mySessions.clear();
        sessionList.getItems().clear();
        for (Session s : matcher.getSessions()) {
            if (s.getTutor().equals(tutor) && !s.isCancelled()) {
                mySessions.add(s);
                String names = "";
                for (Tutee t : s.getTutees()) {
                    names = names.isEmpty() ? t.getName() : names + ", " + t.getName();
                }
                sessionList.getItems().add(s.getSubject().getCode() + " - " + s.getSlot()
                        + " (" + s.getClass().getSimpleName() + ") with " + names);
            }
        }
    }
}
