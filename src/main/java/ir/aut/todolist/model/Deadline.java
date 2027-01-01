package ir.aut.todolist.model;

import java.time.LocalDate;

public record Deadline(LocalDate date) {
    public static Deadline of(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new RejectedException(Rejection.PAST_DEADLINE);
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
