package tutoring.model;

public class Tutee {
    private int id;
    private String name;
    private String email;
    private String password;

    public Tutee(int id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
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

    public boolean login(String pw) {
        return this.password != null && this.password.equals(pw);
    }
}