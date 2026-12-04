package tutoring.model;

// A private session: one tutor and exactly one tutee.
public class OneToOneSession extends Session {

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
        return 60;
    }
}
