package ir.aut.todolist.repository;

import ir.aut.todolist.service.repository.TaskRepository;
import ir.aut.todolist.storage.InMemoryTaskRepository;

class InMemoryTaskRepositoryTest extends TaskRepositoryContract {
    @Override
    TaskRepository createRepository() {
        return new InMemoryTaskRepository();
    }
}
