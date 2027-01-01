package ir.aut.todolist.repository;

import ir.aut.todolist.service.repository.UserRepository;
import ir.aut.todolist.storage.InMemoryUserRepository;

class InMemoryUserRepositoryTest extends UserRepositoryContract {
    @Override
    UserRepository createRepository() {
        return new InMemoryUserRepository();
    }
}
