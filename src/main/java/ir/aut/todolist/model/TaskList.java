package ir.aut.todolist.model;

public class TaskList {
    private final Long id;
    private final Long ownerId;
    private final ListName name;

    public TaskList(Long id, Long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public boolean belongsTo(Long userId) {
        return ownerId.equals(userId);
    }

    public Long getId() {
        return id;
    }

    public ListName getName() {
        return name;
    }
}
