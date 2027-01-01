package ir.aut.todolist.service;

import ir.aut.todolist.model.ListName;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.service.repository.TaskRepository;
import java.util.List;

public class ListService {
    private final TaskListRepository listRepository;
    private final TaskRepository taskRepository;
    private final OwnedLists ownedLists;
    private final CurrentUser currentUser;

    public ListService(
            TaskListRepository listRepository, TaskRepository taskRepository,
            OwnedLists ownedLists, CurrentUser currentUser) {
        this.listRepository = listRepository;
        this.taskRepository = taskRepository;
        this.ownedLists = ownedLists;
        this.currentUser = currentUser;
    }

    public void create(String name) {
        Long userId = currentUser.requireUserId();
        ListName newName = new ListName(name);
        if (ownedLists.findAll().stream().anyMatch(list -> list.getName().equals(newName))) {
            throw new RejectedException(Rejection.LIST_NAME_TAKEN);
        }
        listRepository.save(new TaskList(listRepository.nextId(), userId, newName));
    }

    public List<ListSummary> findSummaries() {
        return ownedLists.findAll().stream().map(this::summarize).toList();
    }

    public void delete(Long listId) {
        TaskList list = ownedLists.require(listId);
        if (!taskRepository.findByList(list.getId()).isEmpty()) {
            throw new RejectedException(Rejection.LIST_NOT_EMPTY);
        }
        listRepository.delete(list.getId());
    }

    private ListSummary summarize(TaskList list) {
        long remainingTasks = taskRepository.findByList(list.getId()).stream()
                .filter(task -> !task.isDone())
                .count();
        return new ListSummary(list.getId(), list.getName().value(), remainingTasks);
    }
}
