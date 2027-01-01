package ir.aut.todolist.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public final class TaskDetails {
    private final TaskTitle title;
    private final Priority priority;
    private final Deadline deadline;

    public TaskDetails(TaskTitle title, Priority priority) {
        this(title, priority, null);
    }

    private TaskDetails(TaskTitle title, Priority priority, Deadline deadline) {
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    public TaskDetails withDeadline(Deadline deadline) {
        return new TaskDetails(title, priority, deadline);
    }

    public boolean isDueBefore(LocalDate day) {
        return deadline != null && deadline.isBefore(day);
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<Deadline> getDeadline() {
        return Optional.ofNullable(deadline);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskDetails that
                && title.equals(that.title)
                && priority == that.priority
                && Objects.equals(deadline, that.deadline);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, priority, deadline);
    }
}
