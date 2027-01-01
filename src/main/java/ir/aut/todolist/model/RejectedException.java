package ir.aut.todolist.model;

public class RejectedException extends RuntimeException {
    private final Rejection reason;

    public RejectedException(Rejection reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Rejection getReason() {
        return reason;
    }
}
