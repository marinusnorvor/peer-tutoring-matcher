package tutoring.model;

import tutoring.storage.Savable;

/**
 * Anyone who can log in. A user is saved as one line that starts with
 * ROLE|id|name|email|passwordHash, and Tutor adds its own fields after that.
 */
public abstract class User implements Savable {
    private final int id;
    private String name;
    private String email;
    private String passwordHash;

    /**
     * @param id           unique user number
     * @param name         full name, like Ama Owusu
     * @param email        used to log in, unique per user
     * @param passwordHash the password, kept as plain text since hashing was out of scope
     */
    public User(int id, String name, String email, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /** True if the password matches. */
    public boolean login(String password) {
        return passwordHash != null && passwordHash.equals(password);
    }

    /** "Tutor" or "Tutee". */
    public abstract String getRole();

    /** Fields every user saves, like TUTEE|4|Ama|ama@x.com|pass123 */
    protected String commonFields() {
        return getRole().toUpperCase() + "|" + id + "|" + name + "|" + email + "|" + passwordHash;
    }

    /** Splits a line on "|". The -1 keeps empty fields at the end. */
    protected static String[] fields(String line) {
        return line.split("\\|", -1);
    }
}
