package ir.aut.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todolist.model.PasswordHash;
import ir.aut.todolist.model.User;
import ir.aut.todolist.model.Username;
import ir.aut.todolist.service.repository.UserRepository;
import org.junit.jupiter.api.Test;

abstract class UserRepositoryContract {
    private static final PasswordHash PASSWORD_HASH = PasswordHash.of("secret12");

    private final UserRepository users = createRepository();

    abstract UserRepository createRepository();

    @Test
    void givesNewIdEveryTime() {
        assertNotEquals(users.nextId(), users.nextId());
    }

    @Test
    void findsSavedUserByUsername() {
        Long saraId = save("sara");
        Long aliId = save("ali");

        assertEquals(saraId, findId("sara"));
        assertEquals(aliId, findId("ali"));
    }

    @Test
    void returnsEmptyForUnknownUsername() {
        save("sara");

        assertTrue(users.findByUsername(new Username("ali")).isEmpty());
    }

    private Long save(String username) {
        Long id = users.nextId();
        users.save(new User(id, new Username(username), PASSWORD_HASH));
        return id;
    }

    private Long findId(String username) {
        return users.findByUsername(new Username(username)).orElseThrow().getId();
    }
}
