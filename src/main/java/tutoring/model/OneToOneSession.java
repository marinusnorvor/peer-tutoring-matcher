package tutoring.model;

/** A private session: one tutor and exactly one tutee. */
public class OneToOneSession extends Session {

    /** Makes a one-to-one session. The tutee is added afterwards with addTutee(). */
    public OneToOneSession(int id, String status, Tutor tutor, Subject subject, TimeSlot slot) {
        super(id, status, tutor, subject, slot);
    }

    @Override
    public int maxParticipants() {
        return 1;
    }

    @Override
    public boolean validate() {
        return getTutees().size() == 1;
    }

    @Override
    public int durationMinutes() {
        return TimeSlot.SESSION_MINUTES;
    }

    @Override
    public String getTypeName() {
        return "One-to-one";
    }

    // ===================== Savable =====================
    // ONE_TO_ONE|id|status|tutorId|subjectCode|subjectName|day|start|end|tuteeId

    @Override
    protected String typeCode() {
        return "ONE_TO_ONE";
    }

    @Override
    public OneToOneSession fromFileString(String line) {
        String[] f = fields(line);
        Tutor tutor = tutorFrom(f);
        OneToOneSession s = new OneToOneSession(idFrom(f), f[2], tutor, subjectFrom(f), slotFrom(f, tutor));
        s.addTuteesFrom(f);
        return s;
    }
}
