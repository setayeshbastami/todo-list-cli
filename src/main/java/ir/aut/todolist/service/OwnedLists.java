package ir.aut.todolist.service;

import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.service.repository.TaskListRepository;
import java.util.List;

public class OwnedLists {
    private final TaskListRepository listRepository;
    private final CurrentUser currentUser;

    public OwnedLists(TaskListRepository listRepository, CurrentUser currentUser) {
        this.listRepository = listRepository;
        this.currentUser = currentUser;
    }

    public List<TaskList> findAll() {
        return listRepository.findByOwner(currentUser.requireUserId());
    }

    public TaskList require(Long listId) {
        Long userId = currentUser.requireUserId();
        return listRepository.findById(listId)
                .filter(list -> list.belongsTo(userId))
                .orElseThrow(() -> new RejectedException(Rejection.NOT_FOUND));
    }
}
