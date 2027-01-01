package ir.aut.todolist.service.repository;

import ir.aut.todolist.model.TaskList;
import java.util.List;
import java.util.Optional;

public interface TaskListRepository {
    Long nextId();

    void save(TaskList list);

    Optional<TaskList> findById(Long id);

    List<TaskList> findByOwner(Long ownerId);

    void delete(Long id);
}
