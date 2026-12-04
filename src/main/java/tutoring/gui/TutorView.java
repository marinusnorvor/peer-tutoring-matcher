package tutoring.gui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * The screen a tutor sees after logging in. A tutor can:
 *   1. Add and remove the subjects they teach
 *   2. Add and remove their free times (each one is cut into 30-minute slots)
 *   3. Open a group or exam prep session in one of their free times
 *   4. See their sessions and cancel one
 */
public class TutorView {

    private static final String[] DAYS =
            {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    private Tutor tutor;
    private Matcher matcher;
    private Runnable onLogOut;

    // 1. Subjects
    private ListView<Subject> subjectList = new ListView<>();
    private TextField codeField = new TextField();
    private TextField nameField = new TextField();

    // 2. Free times
    private ListView<String> slotList = new ListView<>();
    private ChoiceBox<String> dayBox = new ChoiceBox<>();
    private TextField startField = new TextField();
    private TextField endField = new TextField();

    // 3. New group / exam prep session
    private ChoiceBox<String> typeBox = new ChoiceBox<>();
    private ComboBox<Subject> sessionSubjectBox = new ComboBox<>();
    private ComboBox<TimeSlot> sessionSlotBox = new ComboBox<>();
    private TextField maxSizeField = new TextField();
    private TextField examDateField = new TextField();
    private TextField topicsField = new TextField();

    // 4. My sessions
    private ListView<String> sessionList = new ListView<>();
    private List<Session> mySessions = new ArrayList<>();  // same order as sessionList

    /** Shown at the top: green when something worked, red when it didn't. */
    private Label messageLabel = new Label();

    /**
     * @param tutor    the tutor who logged in
     * @param matcher  where all the booking rules are
     * @param onLogOut what to do when Log Out is clicked (LoginView passes in "show the login screen")
     */
    public TutorView(Tutor tutor, Matcher matcher, Runnable onLogOut) {
        this.tutor = tutor;
        this.matcher = matcher;
        this.onLogOut = onLogOut;
    }

    /** Builds the tutor screen and puts it in the window. */
    public void show(Stage stage) {
        // --- 1. Subjects ---
        subjectList.setPrefHeight(90);
        subjectList.setPlaceholder(new Label("No subjects yet. Add one below."));
        codeField.setPromptText("Code, e.g. CS213");
        nameField.setPromptText("Name, e.g. Object-Oriented Programming");
        Button addSubjectButton = new Button("Add Subject");
        addSubjectButton.setOnAction(e -> addSubject());
        Button removeSubjectButton = new Button("Remove Selected Subject");
        removeSubjectButton.setOnAction(e -> removeSubject());

        // --- 2. Free times ---
        slotList.setPrefHeight(130);
        slotList.setPlaceholder(new Label("No free times yet. Add one below."));
        dayBox.getItems().addAll(DAYS);
        dayBox.setValue("Monday");
        startField.setPromptText("Start, e.g. 10:00");
        endField.setPromptText("End, e.g. 12:00");
        Button addSlotButton = new Button("Add Free Time");
        addSlotButton.setOnAction(e -> addSlot());
        Button removeSlotButton = new Button("Remove Selected Time");
        removeSlotButton.setOnAction(e -> removeSlot());

        // --- 3. New group / exam prep session ---
        typeBox.getItems().addAll("Group", "Exam prep");
        typeBox.setValue("Group");
        sessionSubjectBox.setPromptText("Subject");
        sessionSlotBox.setPromptText("Free time");
        maxSizeField.setPromptText("Group size (2-5)");
        examDateField.setPromptText("Exam date, e.g. 2026-12-10");
        topicsField.setPromptText("Topics, e.g. Inheritance, Polymorphism");
        Button createButton = new Button("Open Session");
        createButton.setOnAction(e -> createSession());

        // --- 4. My sessions ---
        sessionList.setPrefHeight(120);
        sessionList.setPlaceholder(new Label("No sessions yet."));
        Button cancelButton = new Button("Cancel Selected Session");
        cancelButton.setOnAction(e -> cancelSession());

        // Top bar: welcome on the left, Log Out on the right
        Button logOutButton = new Button("Log Out");
        logOutButton.setOnAction(e -> onLogOut.run());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox topBar = new HBox(10, new Label("Welcome, " + tutor.getName()), gap, logOutButton);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        VBox root = new VBox(8,
                topBar,
                messageLabel,
                new Separator(),
                heading("1. Subjects I teach"), subjectList,
                new HBox(10, codeField, nameField),
                new HBox(10, addSubjectButton, removeSubjectButton),
                new Separator(),
                heading("2. My free times (each one is a 30-minute session)"), slotList,
                new HBox(10, dayBox, startField, endField),
                new HBox(10, addSlotButton, removeSlotButton),
                new Separator(),
                heading("3. Open a group or exam prep session"),
                new HBox(10, typeBox, sessionSubjectBox, sessionSlotBox),
                new HBox(10, maxSizeField, examDateField, topicsField),
                createButton,
                new Separator(),
                heading("4. My sessions"), sessionList, cancelButton);
        root.setPadding(new Insets(15));

        refreshAll();

        // fitToWidth makes the lists stretch to the width of the window
        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        stage.setTitle("Peer Tutoring - Tutor");
        stage.setScene(new Scene(scroll, 640, 720));
        stage.show();
    }

    // ===================== 1. Subjects =====================

    private void addSubject() {
        String code = codeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        if (code.isEmpty() || name.isEmpty()) {
            showMessage("Please type the subject code and name.", false);
            return;
        }
        tutor.addSubject(new Subject(code, name));
        matcher.updateTutor(tutor);
        codeField.clear();
        nameField.clear();
        showMessage(code + " added. Tutees can now choose it.", true);
        refreshAll();
    }

    private void removeSubject() {
        Subject selected = subjectList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a subject to remove.", false);
            return;
        }
        tutor.removeSubject(selected);
        matcher.updateTutor(tutor);
        showMessage(selected.getCode() + " removed.", true);
        refreshAll();
    }

    // ===================== 2. Free times =====================

    private void addSlot() {
        try {
            tutor.addFreeTime(dayBox.getValue(), startField.getText(), endField.getText());
            startField.clear();
            endField.clear();
            showMessage("Free time added and cut into 30-minute sessions.", true);
            refreshAll();
        } catch (IllegalArgumentException ex) {
            // e.g. a badly written time, or a time that overlaps another free time
            showMessage(ex.getMessage(), false);
        }
    }

    private void removeSlot() {
        int index = slotList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showMessage("Please select a free time to remove.", false);
            return;
        }
        try {
            matcher.removeFreeSlot(tutor, tutor.getSlots().get(index));
            showMessage("Free time removed.", true);
            refreshAll();
        } catch (Exception ex) {
            showMessage(ex.getMessage(), false);
        }
    }

    // ===================== 3. New session =====================

    private void createSession() {
        Subject subject = sessionSubjectBox.getValue();
        TimeSlot slot = sessionSlotBox.getValue();
        if (subject == null || slot == null) {
            showMessage("Please choose a subject and a free time.", false);
            return;
        }
        try {
            if (typeBox.getValue().equals("Group")) {
                int size = Integer.parseInt(maxSizeField.getText().trim());
                matcher.createGroupSession(tutor, subject, slot, size);
            } else {
                LocalDate examDate = LocalDate.parse(examDateField.getText().trim());
                List<String> topics = new ArrayList<>();
                for (String topic : topicsField.getText().split(",")) {
                    if (!topic.trim().isEmpty()) {
                        topics.add(topic.trim());
                    }
                }
                matcher.createExamPrepSession(tutor, subject, slot, examDate, topics);
            }
            showMessage(typeBox.getValue() + " session opened on " + slot + ". Tutees can now join it.", true);
            refreshAll();
        } catch (NumberFormatException ex) {
            showMessage("Please type the group size as a number from 2 to 5.", false);
        } catch (java.time.format.DateTimeParseException ex) {
            showMessage("Please write the exam date like 2026-12-10.", false);
        } catch (Exception ex) {
            showMessage(ex.getMessage(), false);
        }
    }

    // ===================== 4. My sessions =====================

    private void cancelSession() {
        int index = sessionList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showMessage("Please select a session to cancel.", false);
            return;
        }
        if (!askYesNo("Cancel this session for everyone in it?")) {
            return;
        }
        Session session = mySessions.get(index);
        matcher.cancelSession(session);
        showMessage("Session cancelled. " + session.getSlot() + " is free again.", true);
        refreshAll();
    }

    /** Fills every list on the screen again from the tutor's current data. */
    private void refreshAll() {
        subjectList.getItems().setAll(tutor.getSubjects());
        sessionSubjectBox.getItems().setAll(tutor.getSubjects());

        slotList.getItems().clear();
        sessionSlotBox.getItems().clear();
        for (TimeSlot slot : tutor.getSlots()) {
            Session using = matcher.findSessionAt(slot);
            if (using != null && using.maxParticipants() == 1 && !using.getTutees().isEmpty()) {
                slotList.getItems().add(slot + "  (booked by " + using.getTutees().get(0).getName() + ")");
            } else if (using != null) {
                slotList.getItems().add(slot + "  (" + using.getTypeName() + " session)");
            } else {
                slotList.getItems().add(slot + "  (free)");
                sessionSlotBox.getItems().add(slot);
            }
        }

        mySessions.clear();
        sessionList.getItems().clear();
        for (Session s : matcher.getSessions()) {
            if (s.getTutor() == tutor && !s.isCancelled()) {
                mySessions.add(s);
                sessionList.getItems().add(describe(s));
            }
        }
    }

    /** e.g. "Group - CS213 - Tuesday 14:00-14:30 (30 min) - 2/5: Ama, Kwame" */
    private String describe(Session s) {
        String names = "";
        for (Tutee t : s.getTutees()) {
            names = names.isEmpty() ? t.getName() : names + ", " + t.getName();
        }
        return s.getTypeName() + " - " + s.getSubject().getCode() + " - " + s.getSlot()
                + " (" + s.durationMinutes() + " min) - " + s.getTutees().size() + "/" + s.maxParticipants()
                + (names.isEmpty() ? "" : ": " + names);
    }

    /** A bold label for each section. */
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
