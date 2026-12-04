package tutoring.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// A longer revision session before an exam, covering a list of topics.
public class ExamPrepSession extends Session {
    private static final int MAX_PARTICIPANTS = 10;
    private LocalDate examDate;
    private List<String> topics;

    public ExamPrepSession(int id, String status, Tutor tutor, Subject subject, TimeSlot slot,
                           LocalDate examDate, List<String> topics) {
        super(id, status, tutor, subject, slot);
        this.examDate = examDate;
        this.topics = (topics == null) ? new ArrayList<>() : topics;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public List<String> getTopics() {
        return topics;
    }

    @Override
    public int maxParticipants() {
        return MAX_PARTICIPANTS;
    }

    @Override
    public boolean validate() {
        return getTutees().size() >= 1 && getTutees().size() <= maxParticipants();
    }

    @Override
    public int durationMinutes() {
        return 90;
    }
}
