package ir.aut.todolist.model;

import java.time.LocalDate;

public class Task {
    private final Long id;
    private final Long listId;
    private TaskDetails details;
    private TaskStatus status;

    public Task(Long id, Long listId, TaskDetails details) {
        this.id = id;
        this.listId = listId;
        this.details = details;
        this.status = TaskStatus.NOT_DONE;
    }

    public void edit(TaskDetails details) {
        if (isDone()) {
            throw new RejectedException(Rejection.TASK_ALREADY_DONE);
        }
        this.details = details;
    }

    public void changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new RejectedException(Rejection.SAME_STATUS);
        }
        status = newStatus;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue(LocalDate today) {
        return !isDone() && details.isDueBefore(today);
    }

    public boolean belongsTo(Long listId) {
        return this.listId.equals(listId);
    }

    public Long getId() {
        return id;
    }

    public Long getListId() {
        return listId;
    }

    public TaskDetails getDetails() {
        return details;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
