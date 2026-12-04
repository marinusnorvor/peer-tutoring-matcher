package tutoring.model;

import java.util.ArrayList;
import java.util.List;

// A tutor is a student who teaches sessions.
public class Tutor extends User {
    private List<Subject> subjects = new ArrayList<>();
    private List<TimeSlot> availability = new ArrayList<>();

    public Tutor(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getRole() {
        return "Tutor";
    }

    public void addSubject(Subject s) {
        if (!subjects.contains(s)) {
            subjects.add(s);
        }
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public boolean canTeach(Subject s) {
        return subjects.contains(s);
    }

    public void addSlot(TimeSlot slot) {
        if (!availability.contains(slot)) {
            availability.add(slot);
        }
    }

    public void removeSlot(TimeSlot slot) {
        availability.remove(slot);
    }

    public List<TimeSlot> getSlots() {
        return availability;
    }
}
