package ir.aut.todolist.storage;

import ir.aut.todolist.model.User;
import ir.aut.todolist.model.Username;
import ir.aut.todolist.service.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private long lastId;

    @Override
    public Long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }
}
