package tutoring.model;

import tutoring.storage.Savable;

// A user is anyone who can log in to the program.
public abstract class User {
    private final int id;
    private String name;
    private String email;
    private String passwordHash;

    public User(int id, String name, String email, String passwordHash) {
        this.id=id;
        this.name=name;
        this.email=email;
        this.passwordHash=passwordHash;
    }
     public int getId() {
        return id;}
  
     public String getName() {
        return name;
    }
     public String getEmail() {
        return email;
    }
     public String getPasswordHash() {
        return passwordHash;
    }

    // True if the password typed in matches this user's password.
    public boolean login(String password) {
        return passwordHash != null && passwordHash.equals(password);
    }
     public abstract String getRole();
}
