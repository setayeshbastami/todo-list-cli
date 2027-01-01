package ir.aut.todolist.storage;

import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.service.repository.TaskListRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public Long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.getId(), list);
    }

    @Override
    public Optional<TaskList> findById(Long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwner(Long ownerId) {
        return lists.values().stream()
                .filter(list -> list.belongsTo(ownerId))
                .toList();
    }

    @Override
    public void delete(Long id) {
        lists.remove(id);
    }
}
