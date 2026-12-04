package tutoring.model;

/** A course students can get help with, like CS213. */
public class Subject {
    private String code;
    private String name;

    /**
     * @param code course code, like CS213
     * @param name full name, like Object-Oriented Programming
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
     * Two subjects are equal if their codes match, ignoring case, so "cs213"
     * finds the CS213 tutors. Matcher's HashMap depends on this.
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
