package ir.aut.todolist.model;

public enum Rejection {
    CREDENTIALS_REQUIRED,
    PASSWORD_TOO_SHORT,
    INVALID_LIST_NAME,
    INVALID_TASK_TITLE,
    PAST_DEADLINE,
    TASK_ALREADY_DONE,
    SAME_STATUS
}
