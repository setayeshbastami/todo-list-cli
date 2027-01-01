package ir.aut.todolist.service;

import ir.aut.todolist.model.PasswordHash;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.User;
import ir.aut.todolist.model.Username;
import java.util.Map;
import java.util.Optional;

public class UserService {
    private final Map<Long, User> users;
    private final Session session;
    private long lastId;

    public UserService(Map<Long, User> users, Session session) {
        this.users = users;
        this.session = session;
    }

    public void register(String username, String password) {
        Username newUsername = new Username(username);
        if (findByUsername(newUsername).isPresent()) {
            throw new RejectedException(Rejection.USERNAME_TAKEN);
        }
        PasswordHash passwordHash = PasswordHash.of(password);
        lastId++;
        users.put(lastId, new User(lastId, newUsername, passwordHash));
    }

    public void login(String username, String password) {
        User user = findByUsername(new Username(username))
                .filter(found -> found.hasPassword(password))
                .orElseThrow(() -> new RejectedException(Rejection.WRONG_CREDENTIALS));
        session.open(user.getId());
    }

    public void logout() {
        session.requireUserId();
        session.close();
    }

    public boolean isLoggedIn() {
        return session.isOpen();
    }

    private Optional<User> findByUsername(Username username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }
}
