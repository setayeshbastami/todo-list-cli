package ir.aut.todolist.model;

public class User {
    private final Long id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(Long id, Username username, PasswordHash passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public boolean hasPassword(String password) {
        return passwordHash.matches(password);
    }

    public Long getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }
}
