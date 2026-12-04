package tutoring.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A revision session before an exam, covering a list of topics. Up to 10 tutees can join. */
public class ExamPrepSession extends Session {
    private static final int MAX_PARTICIPANTS = 10;
    private LocalDate examDate;
    private List<String> topics;

    /**
     * @param examDate the day of the exam the session prepares for
     * @param topics   what the session will cover, e.g. Inheritance, Polymorphism
     */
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
        return TimeSlot.SESSION_MINUTES;
    }

    @Override
    public String getTypeName() {
        return "Exam prep";
    }

    // ===================== Savable =====================
    // EXAM_PREP|id|status|tutorId|subjectCode|subjectName|day|start|end|tuteeIds|examDate|topic1;topic2

    @Override
    protected String typeCode() {
        return "EXAM_PREP";
    }

    @Override
    protected String extraFields() {
        return "|" + examDate + "|" + String.join(";", topics);
    }

    @Override
    public ExamPrepSession fromFileString(String line) {
        String[] f = fields(line);
        Tutor tutor = tutorFrom(f);
        List<String> topicList = new ArrayList<>();
        if (!f[11].isEmpty()) {
            topicList.addAll(Arrays.asList(f[11].split(";")));
        }
        ExamPrepSession s = new ExamPrepSession(idFrom(f), f[2], tutor, subjectFrom(f), slotFrom(f, tutor),
                LocalDate.parse(f[10]), topicList);
        s.addTuteesFrom(f);
        return s;
    }
}
