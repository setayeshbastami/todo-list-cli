package ir.aut.todolist.model;

public record ListName(String value) {
    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 40;

    public ListName {
        value = value.strip();
        if (!TextLength.isBetween(value, MIN_LENGTH, MAX_LENGTH)) {
            throw new RejectedException(Rejection.INVALID_LIST_NAME);
        }
    }
}
