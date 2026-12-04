package tutoring.model;

import tutoring.storage.Savable;

/**
 * A user is anyone who can log in to the program.
 * Every user can be saved as one line of text (see Savable). The line starts with
 * the fields every user has:  ROLE|id|name|email|passwordHash
 * and Tutor adds its own fields after that.
 */
public abstract class User implements Savable {
    private final int id;
    private String name;
    private String email;
    private String passwordHash;

    /**
     * @param id           unique number for this user
     * @param name         full name, e.g. Ama Owusu
     * @param email        used to log in, so it must be unique
     * @param passwordHash the password (stored as plain text; real hashing was out of scope)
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

    /** True if the password typed in matches this user's password. */
    public boolean login(String password) {
        return passwordHash != null && passwordHash.equals(password);
    }

    /** Says what kind of user this is: "Tutor" or "Tutee". */
    public abstract String getRole();

    /** The part of the file line that every user shares, e.g. TUTEE|4|Ama|ama@x.com|pass123 */
    protected String commonFields() {
        return getRole().toUpperCase() + "|" + id + "|" + name + "|" + email + "|" + passwordHash;
    }

    /** Splits a saved line into its fields. The -1 keeps empty fields at the end. */
    protected static String[] fields(String line) {
        return line.split("\\|", -1);
    }
}
