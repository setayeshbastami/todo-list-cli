package ir.aut.todolist.model;

public record TaskTitle(String value) {
    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value.strip();
        if (!TextLength.isBetween(value, MIN_LENGTH, MAX_LENGTH)) {
            throw new RejectedException(Rejection.INVALID_TASK_TITLE);
        }
    }
}
