package ir.aut.todolist.service.repository;

import ir.aut.todolist.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Long nextId();

    void save(Task task);

    Optional<Task> findById(Long id);

    List<Task> findByList(Long listId);

    void delete(Long id);
}
