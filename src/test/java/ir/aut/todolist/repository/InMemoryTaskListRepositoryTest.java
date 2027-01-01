package ir.aut.todolist.repository;

import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.storage.InMemoryTaskListRepository;

class InMemoryTaskListRepositoryTest extends TaskListRepositoryContract {
    @Override
    TaskListRepository createRepository() {
        return new InMemoryTaskListRepository();
    }
}
