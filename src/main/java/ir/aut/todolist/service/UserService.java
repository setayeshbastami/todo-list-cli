package ir.aut.todolist.service;

import ir.aut.todolist.model.PasswordHash;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.User;
import ir.aut.todolist.model.Username;
import ir.aut.todolist.service.repository.UserRepository;

public class UserService {
    private final UserRepository userRepository;
    private final Session session;

    public UserService(UserRepository userRepository, Session session) {
        this.userRepository = userRepository;
        this.session = session;
    }

    public void register(String username, String password) {
        Username newUsername = new Username(username);
        if (userRepository.findByUsername(newUsername).isPresent()) {
            throw new RejectedException(Rejection.USERNAME_TAKEN);
        }
        PasswordHash passwordHash = PasswordHash.of(password);
        userRepository.save(new User(userRepository.nextId(), newUsername, passwordHash));
    }

    public void login(String username, String password) {
        User user = userRepository.findByUsername(new Username(username))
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
}
