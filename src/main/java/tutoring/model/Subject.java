package tutoring.model;

/** A subject is a course topic that students can get help with, e.g. CS213. */
public class Subject {
    private String code;
    private String name;

    /**
     * @param code the course code, e.g. CS213
     * @param name the full name, e.g. Object-Oriented Programming
     */
    public Subject(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    /**
     * Subjects are the same if their codes match (ignoring case),
     * so "cs213" finds tutors of "CS213". Needed for Matcher's HashMap.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Subject)) {
            return false;
        }
        return code.equalsIgnoreCase(((Subject) o).code);
    }

    @Override
    public int hashCode() {
        return code.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
