package ir.aut.todolist.service;

import ir.aut.todolist.model.Deadline;
import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskTitle;
import java.time.LocalDate;

public final class TaskDraft {
    private final String title;
    private final Priority priority;
    private final LocalDate deadline;

    public TaskDraft(String title, Priority priority) {
        this(title, priority, null);
    }

    private TaskDraft(String title, Priority priority, LocalDate deadline) {
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    public TaskDraft withDeadline(LocalDate deadline) {
        return new TaskDraft(title, priority, deadline);
    }

    TaskDetails toDetails(LocalDate today) {
        TaskDetails details = new TaskDetails(new TaskTitle(title), priority);
        if (deadline == null) {
            return details;
        }
        return details.withDeadline(Deadline.of(deadline, today));
    }
}
