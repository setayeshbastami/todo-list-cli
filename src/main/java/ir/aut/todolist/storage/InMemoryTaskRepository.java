package ir.aut.todolist.storage;

import ir.aut.todolist.model.Task;
import ir.aut.todolist.service.repository.TaskRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public Long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(Long listId) {
        return tasks.values().stream()
                .filter(task -> task.belongsTo(listId))
                .toList();
    }

    @Override
    public void delete(Long id) {
        tasks.remove(id);
    }
}
