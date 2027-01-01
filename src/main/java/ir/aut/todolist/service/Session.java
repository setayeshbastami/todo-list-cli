package ir.aut.todolist.service;

import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;

public class Session implements CurrentUser {
    private Long userId;

    public void open(Long userId) {
        this.userId = userId;
    }

    public void close() {
        userId = null;
    }

    public boolean isOpen() {
        return userId != null;
    }

    @Override
    public Long requireUserId() {
        if (!isOpen()) {
            throw new RejectedException(Rejection.LOGIN_REQUIRED);
        }
        return userId;
    }
}
