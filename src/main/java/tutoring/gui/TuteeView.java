package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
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

// The screen a tutee sees after logging in.
// A tutee can:
//   1. Search for tutors by subject code
//   2. Book a session with a tutor at a chosen time
//   3. See their bookings and cancel one
public class TuteeView {

    private Tutee tutee;
    private Matcher matcher;

    // Search area
    private TextField subjectField = new TextField();
    private ListView<String> tutorList = new ListView<>();
    private List<Tutor> foundTutors = new ArrayList<>();   // same order as tutorList

    // Booking area
    private TextField dayField = new TextField();
    private TextField startField = new TextField();
    private TextField endField = new TextField();

    // My bookings area
    private ListView<String> bookingList = new ListView<>();
    private List<Session> myBookings = new ArrayList<>();  // same order as bookingList

    private Label messageLabel = new Label();

    public TuteeView(Tutee tutee, Matcher matcher) {
        this.tutee = tutee;
        this.matcher = matcher;
    }

    // Builds the screen and shows it in the window.
    public void show(Stage stage) {
        Label title = new Label("Welcome, " + tutee.getName());

        // --- Search for tutors ---
        subjectField.setPromptText("Subject code, e.g. CS213");
        Button findButton = new Button("Find Tutors");
        findButton.setOnAction(e -> findTutors());
        HBox searchRow = new HBox(10, subjectField, findButton);
        tutorList.setPrefHeight(120);

        // --- Book a session ---
        dayField.setPromptText("Day, e.g. Monday");
        startField.setPromptText("Start, e.g. 10:00");
        endField.setPromptText("End, e.g. 11:00");
        Button bookButton = new Button("Book Session");
        bookButton.setOnAction(e -> bookSession());
        HBox bookRow = new HBox(10, dayField, startField, endField);

        // --- My bookings ---
        bookingList.setPrefHeight(150);
        Button cancelButton = new Button("Cancel Selected Booking");
        cancelButton.setOnAction(e -> cancelBooking());

        VBox root = new VBox(10,
                title,
                new Label("1. Find a tutor"), searchRow, tutorList,
                new Label("2. Pick a time and book"), bookRow, bookButton,
                new Label("3. My bookings"), bookingList, cancelButton,
                messageLabel);
        root.setPadding(new Insets(15));

        refreshBookings();

        stage.setTitle("Peer Tutoring - Tutee");
        stage.setScene(new Scene(root, 520, 620));
        stage.show();
    }

    // Shows all tutors who teach the subject typed in the box.
    private void findTutors() {
        String code = subjectField.getText().trim();
        if (code.equals("")) {
            messageLabel.setText("Please type a subject code.");
            return;
        }

        foundTutors = matcher.findTutors(new Subject(code, ""));
        tutorList.getItems().clear();
        for (Tutor tutor : foundTutors) {
            tutorList.getItems().add(tutor.getName() + " (" + tutor.getEmail() + ")");
        }

        if (foundTutors.isEmpty()) {
            messageLabel.setText("No tutors found for " + code + ".");
        } else {
            messageLabel.setText(foundTutors.size() + " tutor(s) found.");
        }
    }

    // Books a session with the selected tutor at the time typed in.
    private void bookSession() {
        int index = tutorList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            messageLabel.setText("Please select a tutor first.");
            return;
        }

        String day = dayField.getText().trim();
        String start = startField.getText().trim();
        String end = endField.getText().trim();
        if (day.equals("") || start.equals("") || end.equals("")) {
            messageLabel.setText("Please fill in the day, start time and end time.");
            return;
        }

        Tutor tutor = foundTutors.get(index);
        Subject subject = findTutorSubject(tutor, subjectField.getText().trim());
        TimeSlot slot = new TimeSlot(day, start, end);

        try {
            matcher.bookSession(tutee, tutor, subject, slot);
            messageLabel.setText("Session booked with " + tutor.getName() + ".");
            refreshBookings();
        } catch (Exception ex) {
            // For example a BookingConflictException if the time is already taken.
            messageLabel.setText("Could not book: " + ex.getMessage());
        }
    }

    // Cancels the booking selected in the bookings list.
    private void cancelBooking() {
        int index = bookingList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            messageLabel.setText("Please select a booking to cancel.");
            return;
        }

        Session session = myBookings.get(index);
        matcher.cancelSession(session);
        messageLabel.setText("Booking cancelled.");
        refreshBookings();
    }

    // Fills the bookings list with this tutee's active sessions.
    private void refreshBookings() {
        myBookings.clear();
        bookingList.getItems().clear();

        for (Session session : matcher.getSessions()) {
            boolean isMine = session.getTutees().contains(tutee);
            boolean isActive = !session.getStatus().equals("CANCELLED");
            if (isMine && isActive) {
                myBookings.add(session);
                bookingList.getItems().add(
                        session.getSubject().getCode() + " with " + session.getTutor().getName()
                        + " - " + session.getSlot().getDay()
                        + " " + session.getSlot().getStartTime()
                        + "-" + session.getSlot().getEndTime());
            }
        }
    }

    // Gets the tutor's own Subject object (with its full name) for the code typed in.
    private Subject findTutorSubject(Tutor tutor, String code) {
        for (Subject subject : tutor.getSubjects()) {
            if (subject.getCode().equalsIgnoreCase(code)) {
                return subject;
            }
        }
        return new Subject(code, "");
    }
}
