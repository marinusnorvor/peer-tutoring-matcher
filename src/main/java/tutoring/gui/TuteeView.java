package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
 *   1. Choose a subject from a drop-down (no need to know the code)
 *   2. Choose one of the tutors who teach it
 *   3. Pick one of that tutor's free 30-minute times and book a one-to-one session
 *   4. Or join a group / exam prep session for that subject that still has space
 *   5. See their bookings and cancel one (or leave a group)
 */
public class TuteeView {

    private Tutee tutee;
    private Matcher matcher;
    private Runnable onLogOut;

    // 1. Subject
    private ComboBox<Subject> subjectBox = new ComboBox<>();

    // 2. Tutors
    private ListView<String> tutorList = new ListView<>();
    private List<Tutor> foundTutors = new ArrayList<>();     // same order as tutorList

    // 3. One-to-one booking
    private ListView<TimeSlot> freeTimeList = new ListView<>();

    // 4. Group / exam prep sessions
    private ListView<String> openList = new ListView<>();
    private List<Session> openSessions = new ArrayList<>();  // same order as openList

    // 5. My bookings
    private ListView<String> bookingList = new ListView<>();
    private List<Session> myBookings = new ArrayList<>();    // same order as bookingList

    /** Shown at the top: green when something worked, red when it didn't. */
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
        // --- 1. Subject ---
        subjectBox.getItems().setAll(matcher.getSubjects());
        subjectBox.setPromptText("Choose a subject");
        subjectBox.setMaxWidth(Double.MAX_VALUE);
        subjectBox.setOnAction(e -> findTutors());

        // --- 2. Tutors --- when a tutor is picked, show their free times
        tutorList.setPrefHeight(90);
        tutorList.setPlaceholder(new Label("Choose a subject above to see its tutors."));
        tutorList.getSelectionModel().selectedIndexProperty().addListener((obs, oldIndex, newIndex) -> showFreeTimes());

        // --- 3. One-to-one ---
        freeTimeList.setPrefHeight(90);
        freeTimeList.setPlaceholder(new Label("Choose a tutor to see their free times."));
        Button bookButton = new Button("Book One-to-One Session");
        bookButton.setOnAction(e -> bookSession());

        // --- 4. Group / exam prep ---
        openList.setPrefHeight(90);
        openList.setPlaceholder(new Label("No open group or exam prep sessions for this subject."));
        Button joinButton = new Button("Join Selected Session");
        joinButton.setOnAction(e -> joinSession());

        // --- 5. My bookings ---
        bookingList.setPrefHeight(110);
        bookingList.setPlaceholder(new Label("You have no bookings yet."));
        Button cancelButton = new Button("Cancel / Leave Selected");
        cancelButton.setOnAction(e -> cancelBooking());

        // Top bar: welcome on the left, Log Out on the right
        Button logOutButton = new Button("Log Out");
        logOutButton.setOnAction(e -> onLogOut.run());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox topBar = new HBox(10, new Label("Welcome, " + tutee.getName()), gap, logOutButton);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        VBox root = new VBox(8,
                topBar,
                messageLabel,
                new Separator(),
                heading("1. Choose a subject"), subjectBox,
                heading("2. Choose a tutor"), tutorList,
                heading("3. Choose a free time (30 minutes)"), freeTimeList, bookButton,
                new Separator(),
                heading("4. Or join a group / exam prep session"), openList, joinButton,
                new Separator(),
                heading("5. My bookings"), bookingList, cancelButton);
        root.setPadding(new Insets(15));

        refreshBookings();

        // fitToWidth makes the lists stretch to the width of the window
        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        stage.setTitle("Peer Tutoring - Tutee");
        stage.setScene(new Scene(scroll, 640, 720));
        stage.show();
    }

    /** Shows the tutors and the open group sessions for the chosen subject. */
    private void findTutors() {
        Subject subject = subjectBox.getValue();
        if (subject == null) {
            return;
        }
        foundTutors = matcher.findTutors(subject);
        tutorList.getItems().clear();
        for (Tutor tutor : foundTutors) {
            tutorList.getItems().add(tutor.getName() + " (" + tutor.getEmail() + ")");
        }
        freeTimeList.getItems().clear();
        refreshOpenSessions();
        showMessage(foundTutors.size() + " tutor(s) teach " + subject.getCode() + ". Pick one to see their free times.", true);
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
            showMessage("This tutor has no free times left.", false);
        }
    }

    /** Books a one-to-one session with the selected tutor at the selected free time. */
    private void bookSession() {
        int index = tutorList.getSelectionModel().getSelectedIndex();
        TimeSlot slot = freeTimeList.getSelectionModel().getSelectedItem();
        if (index < 0 || slot == null) {
            showMessage("Please choose a tutor and one of their free times.", false);
            return;
        }
        Tutor tutor = foundTutors.get(index);
        try {
            tutee.requestSession(matcher, tutor, subjectBox.getValue(), slot);
            showMessage("Session booked with " + tutor.getName() + " on " + slot + ".", true);
            showFreeTimes();
            refreshBookings();
        } catch (Exception ex) {
            // e.g. a BookingConflictException if you already have a session at that time
            showMessage("Could not book: " + ex.getMessage(), false);
        }
    }

    /** Joins the selected group or exam prep session. */
    private void joinSession() {
        int index = openList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showMessage("Please select a session to join.", false);
            return;
        }
        try {
            tutee.joinSession(matcher, openSessions.get(index));
            showMessage("You joined the session.", true);
            refreshOpenSessions();
            refreshBookings();
        } catch (Exception ex) {
            // e.g. a SessionFullException if the last place was just taken
            showMessage("Could not join: " + ex.getMessage(), false);
        }
    }

    /** Cancels a one-to-one booking, or leaves a group / exam prep session. Asks first. */
    private void cancelBooking() {
        int index = bookingList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showMessage("Please select a booking.", false);
            return;
        }
        Session session = myBookings.get(index);
        boolean oneToOne = session.maxParticipants() == 1;
        String question = oneToOne ? "Cancel this booking?" : "Leave this " + session.getTypeName().toLowerCase() + " session?";
        if (!askYesNo(question)) {
            return;
        }
        tutee.cancelBooking(matcher, session);
        showMessage(oneToOne ? "Booking cancelled. " + session.getSlot() + " is free again."
                             : "You left the session. It still runs for the others.", true);
        showFreeTimes();
        refreshOpenSessions();
        refreshBookings();
    }

    /** Group and exam prep sessions for the chosen subject that still have space. */
    private void refreshOpenSessions() {
        openSessions.clear();
        openList.getItems().clear();
        Subject subject = subjectBox.getValue();
        if (subject == null) {
            return;
        }
        for (Session s : matcher.findOpenSessions(subject)) {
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

    /** e.g. "Group - CS213 with Kofi Mensah - Tuesday 14:00-14:30 (30 min) - 2/5 places" */
    private String describe(Session s) {
        String text = s.getTypeName() + " - " + s.getSubject().getCode()
                + " with " + s.getTutor().getName() + " - " + s.getSlot()
                + " (" + s.durationMinutes() + " min)";
        if (s.maxParticipants() > 1) {
            text += " - " + s.getTutees().size() + "/" + s.maxParticipants() + " places";
        }
        return text;
    }

    /** A bold label for each step. */
    private Label heading(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    /** Shows a message at the top: green if it worked, red if it didn't. */
    private void showMessage(String text, boolean ok) {
        messageLabel.setText(text);
        if (ok) {
            messageLabel.setStyle("-fx-text-fill: #1d6b2a; -fx-background-color: #e3f6e5; -fx-padding: 6;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #9b1c1c; -fx-background-color: #fde8e8; -fx-padding: 6;");
        }
    }

    /** Shows an "Are you sure?" box. Returns true if the user clicks Yes. */
    private boolean askYesNo(String question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
