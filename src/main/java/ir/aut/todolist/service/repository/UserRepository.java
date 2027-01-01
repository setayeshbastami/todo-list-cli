package ir.aut.todolist.service.repository;

import ir.aut.todolist.model.User;
import ir.aut.todolist.model.Username;
import java.util.Optional;

public interface UserRepository {
    Long nextId();

    void save(User user);

    Optional<User> findByUsername(Username username);
}
