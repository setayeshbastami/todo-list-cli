package ir.aut.todolist.service;

import ir.aut.todolist.model.ListName;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ListService {
    private final Map<Long, TaskList> lists;
    private final Map<Long, Task> tasks;
    private final CurrentUser currentUser;
    private long lastId;

    public ListService(Map<Long, TaskList> lists, Map<Long, Task> tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public void create(String name) {
        Long userId = currentUser.requireUserId();
        ListName newName = new ListName(name);
        if (ownLists().anyMatch(list -> list.getName().equals(newName))) {
            throw new RejectedException(Rejection.LIST_NAME_TAKEN);
        }
        lastId++;
        lists.put(lastId, new TaskList(lastId, userId, newName));
    }

    public List<ListSummary> findSummaries() {
        return ownLists()
                .sorted(Comparator.comparing(TaskList::getId))
                .map(this::summarize)
                .toList();
    }

    public Map<Long, String> findOwnListNames() {
        return ownLists().collect(
                Collectors.toMap(TaskList::getId, list -> list.getName().value()));
    }

    public void delete(Long listId) {
        TaskList list = requireOwnList(listId);
        if (tasksOf(list).findAny().isPresent()) {
            throw new RejectedException(Rejection.LIST_NOT_EMPTY);
        }
        lists.remove(list.getId());
    }

    public TaskList requireOwnList(Long listId) {
        Long userId = currentUser.requireUserId();
        return Optional.ofNullable(lists.get(listId))
                .filter(list -> list.belongsTo(userId))
                .orElseThrow(() -> new RejectedException(Rejection.NOT_FOUND));
    }

    private Stream<TaskList> ownLists() {
        Long userId = currentUser.requireUserId();
        return lists.values().stream().filter(list -> list.belongsTo(userId));
    }

    private Stream<Task> tasksOf(TaskList list) {
        return tasks.values().stream().filter(task -> task.belongsTo(list.getId()));
    }

    private ListSummary summarize(TaskList list) {
        long remainingTasks = tasksOf(list).filter(task -> !task.isDone()).count();
        return new ListSummary(list.getId(), list.getName().value(), remainingTasks);
    }
}
