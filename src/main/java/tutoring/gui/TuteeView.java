package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.service.Matcher;

import java.util.ArrayList;
import java.util.List;

/**
 * The screen a tutee sees after logging in. A tutee can:
 *   1. Search for tutors by subject code
 *   2. Pick one of a tutor's free times and book a one-to-one session
 *   3. Join a group or exam prep session that still has space
 *   4. See their bookings and cancel one (or leave a group)
 */
public class TuteeView {

    private Tutee tutee;
    private Matcher matcher;
    private Runnable onLogOut;

    // 1. Search
    private TextField subjectField = new TextField();
    private ListView<String> tutorList = new ListView<>();
    private List<Tutor> foundTutors = new ArrayList<>();     // same order as tutorList

    // 2. One-to-one booking
    private ListView<TimeSlot> freeTimeList = new ListView<>();

    // 3. Group / exam prep sessions
    private ListView<String> openList = new ListView<>();
    private List<Session> openSessions = new ArrayList<>();  // same order as openList

    // 4. My bookings
    private ListView<String> bookingList = new ListView<>();
    private List<Session> myBookings = new ArrayList<>();    // same order as bookingList

    private Label messageLabel = new Label();

    /**
     * @param tutee    the tutee who logged in
     * @param matcher  where all the booking rules are
     * @param onLogOut what to do when Log Out is clicked (LoginView passes in "show the login screen")
     */
    public TuteeView(Tutee tutee, Matcher matcher, Runnable onLogOut) {
        this.tutee = tutee;
        this.matcher = matcher;
        this.onLogOut = onLogOut;
    }

    /** Builds the screen and shows it in the window. */
    public void show(Stage stage) {
        // --- 1. Search ---
        subjectField.setPromptText("Subject code, e.g. CS213");
        Button findButton = new Button("Find Tutors");
        findButton.setOnAction(e -> findTutors());
        subjectField.setOnAction(e -> findTutors());
        tutorList.setPrefHeight(90);
        // When a tutor is picked, show their free times.
        tutorList.getSelectionModel().selectedIndexProperty().addListener((obs, oldIndex, newIndex) -> showFreeTimes());

        // --- 2. One-to-one ---
        freeTimeList.setPrefHeight(90);
        Button bookButton = new Button("Book One-to-One Session");
        bookButton.setOnAction(e -> bookSession());

        // --- 3. Group / exam prep ---
        openList.setPrefHeight(90);
        Button joinButton = new Button("Join Selected Session");
        joinButton.setOnAction(e -> joinSession());

        // --- 4. My bookings ---
        bookingList.setPrefHeight(110);
        Button cancelButton = new Button("Cancel Selected Booking");
        cancelButton.setOnAction(e -> cancelBooking());

        Button logOutButton = new Button("Log Out");
        logOutButton.setOnAction(e -> onLogOut.run());

        VBox root = new VBox(8,
                new HBox(10, new Label("Welcome, " + tutee.getName()), logOutButton),
                new Separator(),
                new Label("1. Find a tutor"), new HBox(10, subjectField, findButton), tutorList,
                new Label("2. Pick one of their free times"), freeTimeList, bookButton,
                new Separator(),
                new Label("3. Or join a group / exam prep session for this subject"), openList, joinButton,
                new Separator(),
                new Label("4. My bookings"), bookingList, cancelButton,
                messageLabel);
        root.setPadding(new Insets(15));

        refreshBookings();

        stage.setTitle("Peer Tutoring - Tutee");
        stage.setScene(new Scene(new ScrollPane(root), 560, 720));
        stage.show();
    }

    /** Shows the tutors and the open group sessions for the subject typed in. */
    private void findTutors() {
        String code = subjectField.getText().trim();
        if (code.isEmpty()) {
            messageLabel.setText("Please type a subject code.");
            return;
        }

        Subject subject = new Subject(code, "");
        foundTutors = matcher.findTutors(subject);
        tutorList.getItems().clear();
        for (Tutor tutor : foundTutors) {
            tutorList.getItems().add(tutor.getName() + " (" + tutor.getEmail() + ")");
        }
        freeTimeList.getItems().clear();
        refreshOpenSessions();

        if (foundTutors.isEmpty()) {
            messageLabel.setText("No tutors found for " + code + ".");
        } else {
            messageLabel.setText(foundTutors.size() + " tutor(s) found. Pick one to see their free times.");
        }
    }

    /** Lists the selected tutor's free times that are not booked yet. */
    private void showFreeTimes() {
        freeTimeList.getItems().clear();
        int index = tutorList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            return;
        }
        for (TimeSlot slot : foundTutors.get(index).getSlots()) {
            if (!slot.isBooked()) {
                freeTimeList.getItems().add(slot);
            }
        }
        if (freeTimeList.getItems().isEmpty()) {
            messageLabel.setText("This tutor has no free times left.");
        }
    }

    /** Books a one-to-one session with the selected tutor at the selected free time. */
    private void bookSession() {
        int index = tutorList.getSelectionModel().getSelectedIndex();
        TimeSlot slot = freeTimeList.getSelectionModel().getSelectedItem();
        if (index < 0 || slot == null) {
            messageLabel.setText("Please select a tutor and one of their free times.");
            return;
        }

        Tutor tutor = foundTutors.get(index);
        Subject subject = findTutorSubject(tutor, subjectField.getText().trim());
        try {
            tutee.requestSession(matcher, tutor, subject, slot);
            messageLabel.setText("Session booked with " + tutor.getName() + " on " + slot + ".");
            showFreeTimes();
            refreshBookings();
        } catch (Exception ex) {
            // e.g. a BookingConflictException if you already have a session at that time
            messageLabel.setText("Could not book: " + ex.getMessage());
        }
    }

    /** Joins the selected group or exam prep session. */
    private void joinSession() {
        int index = openList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            messageLabel.setText("Please select a session to join.");
            return;
        }
        try {
            tutee.joinSession(matcher, openSessions.get(index));
            messageLabel.setText("You joined the session.");
            refreshOpenSessions();
            refreshBookings();
        } catch (Exception ex) {
            // e.g. a SessionFullException if the last place was just taken
            messageLabel.setText("Could not join: " + ex.getMessage());
        }
    }

    /** Cancels a one-to-one booking, or leaves a group / exam prep session. */
    private void cancelBooking() {
        int index = bookingList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            messageLabel.setText("Please select a booking to cancel.");
            return;
        }
        tutee.cancelBooking(matcher, myBookings.get(index));
        messageLabel.setText("Booking cancelled.");
        showFreeTimes();
        refreshOpenSessions();
        refreshBookings();
    }

    /** Group and exam prep sessions for the searched subject that still have space. */
    private void refreshOpenSessions() {
        openSessions.clear();
        openList.getItems().clear();
        String code = subjectField.getText().trim();
        if (code.isEmpty()) {
            return;
        }
        for (Session s : matcher.findOpenSessions(new Subject(code, ""))) {
            if (!s.getTutees().contains(tutee)) {
                openSessions.add(s);
                openList.getItems().add(describe(s));
            }
        }
    }

    /** Fills the bookings list with this tutee's active sessions. */
    private void refreshBookings() {
        myBookings.clear();
        bookingList.getItems().clear();
        for (Session s : tutee.viewBookings()) {
            myBookings.add(s);
            bookingList.getItems().add(describe(s));
        }
    }

    /** e.g. "GroupSession - CS213 with Kofi Mensah - Tuesday 14:00-15:00 (60 min) - 2/5 places" */
    private String describe(Session s) {
        return s.getClass().getSimpleName() + " - " + s.getSubject().getCode()
                + " with " + s.getTutor().getName() + " - " + s.getSlot()
                + " (" + s.durationMinutes() + " min) - " + s.getTutees().size() + "/" + s.maxParticipants() + " places";
    }

    /** Gets the tutor's own Subject object (with its full name) for the code typed in. */
    private Subject findTutorSubject(Tutor tutor, String code) {
        for (Subject subject : tutor.getSubjects()) {
            if (subject.getCode().equalsIgnoreCase(code)) {
                return subject;
            }
        }
        return new Subject(code, "");
    }
}
