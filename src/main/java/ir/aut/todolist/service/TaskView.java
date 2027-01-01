package ir.aut.todolist.service;

import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskStatus;

public record TaskView(Long id, TaskDetails details, TaskStatus status) {
    static TaskView of(Task task) {
        return new TaskView(task.getId(), task.getDetails(), task.getStatus());
    }
}
