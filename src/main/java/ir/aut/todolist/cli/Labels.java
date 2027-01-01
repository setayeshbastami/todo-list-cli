package ir.aut.todolist.cli;

import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskStatus;

final class Labels {
    private Labels() {
    }

    static String of(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    static String of(TaskStatus status) {
        return switch (status) {
            case NOT_DONE -> "انجام‌نشده";
            case DONE -> "انجام‌شده";
        };
    }

    static String ofDeadline(TaskDetails details) {
        return details.getDeadline()
                .map(deadline -> deadline.date().toString())
                .orElse("بدون مهلت");
    }
}
