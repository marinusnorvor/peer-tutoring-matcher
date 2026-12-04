package tutoring.model;

import java.util.ArrayList;
import java.util.List;

/** A tutor is a student who teaches sessions. */
public class Tutor extends User {
    private List<Subject> subjects = new ArrayList<>();
    private List<TimeSlot> availability = new ArrayList<>();

    /** Makes a tutor. Subjects and free times are added afterwards. */
    public Tutor(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getRole() {
        return "Tutor";
    }

    /** Adds a subject the tutor can teach. Adding the same subject twice does nothing. */
    public void addSubject(Subject s) {
        if (!subjects.contains(s)) {
            subjects.add(s);
        }
    }

    /** Stops teaching a subject. Call Matcher.updateTutor() after this so searches stay right. */
    public void removeSubject(Subject s) {
        subjects.remove(s);
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    /** True if the tutor has this subject (compared by code, see Subject.equals()). */
    public boolean canTeach(Subject s) {
        return subjects.contains(s);
    }

    /**
     * Adds a free time. A tutor cannot be free twice at the same moment,
     * so a slot that overlaps one they already have is refused.
     */
    public void addSlot(TimeSlot slot) {
        for (TimeSlot own : availability) {
            if (own.overlaps(slot)) {
                throw new IllegalArgumentException("You already have " + own + ", which overlaps that time.");
            }
        }
        availability.add(slot);
    }

    /**
     * Adds a block of free time, cut into 30-minute slots.
     * For example, Monday 10:00 to 11:00 becomes Monday 10:00-10:30 and Monday 10:30-11:00,
     * and tutees can book each one separately.
     *
     * @throws IllegalArgumentException if a time is badly written, the block is not in steps
     *         of 30 minutes, or it overlaps a free time the tutor already has
     */
    public void addFreeTime(String day, String start, String end) {
        TimeSlot block = new TimeSlot(day, start, end);   // this checks the times are written correctly
        if (block.lengthMinutes() % TimeSlot.SESSION_MINUTES != 0) {
            throw new IllegalArgumentException("Free time must be in steps of 30 minutes, e.g. 10:00 to 11:30.");
        }
        // Check the whole block first, so we never add only half of it.
        for (TimeSlot own : availability) {
            if (own.overlaps(block)) {
                throw new IllegalArgumentException("You already have " + own + ", which overlaps that time.");
            }
        }
        int from = TimeSlot.toMinutes(start);
        int to = TimeSlot.toMinutes(end);
        for (int m = from; m < to; m += TimeSlot.SESSION_MINUTES) {
            availability.add(new TimeSlot(day, TimeSlot.toTime(m), TimeSlot.toTime(m + TimeSlot.SESSION_MINUTES)));
        }
    }

    /** Removes the free time with the same day and times, if the tutor has it. */
    public void removeSlot(TimeSlot slot) {
        TimeSlot own = findSlot(slot);
        if (own != null) {
            availability.remove(own);
        }
    }

    public List<TimeSlot> getSlots() {
        return availability;
    }

    /**
     * Returns the tutor's own slot with the same time as the one given, or null if they have none.
     */
    public TimeSlot findSlot(TimeSlot slot) {
        for (TimeSlot own : availability) {
            if (own.sameTime(slot)) {
                return own;
            }
        }
        return null;
    }

    // ===================== Savable =====================
    // TUTOR|id|name|email|passwordHash|subjects|slots
    //   subjects: CS213:Object-Oriented Programming;MATH141:Calculus I
    //   slots:    Monday,10:00,11:00;Tuesday,14:00,15:00

    @Override
    public String toFileString() {
        List<String> subjectTexts = new ArrayList<>();
        for (Subject s : subjects) {
            subjectTexts.add(s.getCode() + ":" + s.getName());
        }
        List<String> slotTexts = new ArrayList<>();
        for (TimeSlot t : availability) {
            slotTexts.add(t.getDay() + "," + t.getStartTime() + "," + t.getEndTime());
        }
        return commonFields() + "|" + String.join(";", subjectTexts) + "|" + String.join(";", slotTexts);
    }

    @Override
    public Tutor fromFileString(String line) {
        String[] f = fields(line);
        Tutor tutor = new Tutor(Integer.parseInt(f[1]), f[2], f[3], f[4]);

        if (f.length > 5 && !f[5].isEmpty()) {
            for (String text : f[5].split(";")) {
                String[] codeAndName = text.split(":", 2);
                tutor.addSubject(new Subject(codeAndName[0], codeAndName[1]));
            }
        }
        if (f.length > 6 && !f[6].isEmpty()) {
            for (String text : f[6].split(";")) {
                String[] parts = text.split(",");
                tutor.addSlot(new TimeSlot(parts[0], parts[1], parts[2]));
            }
        }
        return tutor;
    }
}
