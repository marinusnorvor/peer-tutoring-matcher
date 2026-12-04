package tutoring.model;

// A session where one tutor helps a small group of tutees.
public class GroupSession extends Session {
    private int maxSize;

    public GroupSession(int id, String status, Tutor tutor, Subject subject, TimeSlot slot, int maxSize) {
        super(id, status, tutor, subject, slot);
        this.maxSize = maxSize;
    }

    public int getMaxSize() {
        return maxSize;
    }

    @Override
    public int maxParticipants() {
        return getMaxSize();
    }

    // At least one tutee, and not more than maxSize.
    @Override
    public boolean validate() {
        return getTutees().size() >= 1 && getTutees().size() <= getMaxSize();
    }

    @Override
    public int durationMinutes() {
        return 60;
    }
}
