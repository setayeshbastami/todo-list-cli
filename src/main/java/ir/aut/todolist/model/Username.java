package ir.aut.todolist.model;

public record Username(String value) {
    public Username {
        value = value.strip();
        if (value.isEmpty()) {
            throw new RejectedException(Rejection.CREDENTIALS_REQUIRED);
        }
    }
}
