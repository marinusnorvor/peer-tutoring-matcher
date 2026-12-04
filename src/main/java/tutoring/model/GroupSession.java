package tutoring.model;

/** One tutor with a small group of tutees (2 to 5). */
public class GroupSession extends Session {
    public static final int LARGEST_GROUP = 5;

    private int maxSize;

    /**
     * @param maxSize how many tutees can join, 2 to 5 as in our proposal
     * @throws IllegalArgumentException if maxSize is outside 2-5
     */
    public GroupSession(int id, String status, Tutor tutor, Subject subject, TimeSlot slot, int maxSize) {
        super(id, status, tutor, subject, slot);
        if (maxSize < 2 || maxSize > LARGEST_GROUP) {
            throw new IllegalArgumentException("A group must allow 2 to " + LARGEST_GROUP + " tutees");
        }
        this.maxSize = maxSize;
    }

    public int getMaxSize() {
        return maxSize;
    }

    @Override
    public int maxParticipants() {
        return getMaxSize();
    }

    /** Valid with at least one tutee and no more than maxSize. */
    @Override
    public boolean validate() {
        return getTutees().size() >= 1 && getTutees().size() <= getMaxSize();
    }

    @Override
    public int durationMinutes() {
        return TimeSlot.SESSION_MINUTES;
    }

    @Override
    public String getTypeName() {
        return "Group";
    }

    // Saving
    // GROUP|id|status|tutorId|subjectCode|subjectName|day|start|end|tuteeIds|maxSize

    @Override
    protected String typeCode() {
        return "GROUP";
    }

    @Override
    protected String extraFields() {
        return "|" + maxSize;
    }

    @Override
    public GroupSession fromFileString(String line) {
        String[] f = fields(line);
        Tutor tutor = tutorFrom(f);
        GroupSession s = new GroupSession(idFrom(f), f[2], tutor, subjectFrom(f), slotFrom(f, tutor),
                Integer.parseInt(f[10]));
        s.addTuteesFrom(f);
        return s;
    }
}
