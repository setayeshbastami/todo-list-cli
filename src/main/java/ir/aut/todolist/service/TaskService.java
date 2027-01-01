package ir.aut.todolist.service;

import ir.aut.todolist.model.Deadline;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.model.TaskStatus;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TaskService {
    private final Map<Long, Task> tasks;
    private final ListService listService;
    private final CurrentUser currentUser;
    private final Clock clock;
    private long lastId;

    public TaskService(
            Map<Long, Task> tasks, ListService listService, CurrentUser currentUser, Clock clock) {
        this.tasks = tasks;
        this.listService = listService;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public void add(Long listId, TaskDraft draft) {
        TaskList list = listService.requireOwnList(listId);
        TaskDetails details = draft.toDetails(today());
        lastId++;
        tasks.put(lastId, new Task(lastId, list.getId(), details));
    }

    public List<TaskView> findByList(Long listId) {
        TaskList list = listService.requireOwnList(listId);
        return tasks.values().stream()
                .filter(task -> task.belongsTo(list.getId()))
                .sorted(Comparator.comparing(Task::getId))
                .map(TaskView::of)
                .toList();
    }

    public List<OverdueTask> findOverdue() {
        Map<Long, String> listNames = listService.findOwnListNames();
        LocalDate today = today();
        return tasks.values().stream()
                .filter(task -> listNames.containsKey(task.getListId()))
                .filter(task -> task.isOverdue(today))
                .sorted(Comparator.comparing(TaskService::dueDate).thenComparing(Task::getId))
                .map(task -> new OverdueTask(listNames.get(task.getListId()), TaskView.of(task)))
                .toList();
    }

    public TaskView find(Long taskId) {
        return TaskView.of(requireOwnTask(taskId));
    }

    public TaskDetails findEditableDetails(Long taskId) {
        Task task = requireOwnTask(taskId);
        if (task.isDone()) {
            throw new RejectedException(Rejection.TASK_ALREADY_DONE);
        }
        return task.getDetails();
    }

    public void edit(Long taskId, TaskDraft draft) {
        Task task = requireOwnTask(taskId);
        task.edit(draft.toDetails(today()));
    }

    public void editKeepingDeadline(Long taskId, TaskDraft draft) {
        Task task = requireOwnTask(taskId);
        TaskDetails details = draft.toDetails(today());
        task.edit(task.getDetails().getDeadline()
                .map(details::withDeadline)
                .orElse(details));
    }

    public void changeStatus(Long taskId, TaskStatus newStatus) {
        requireOwnTask(taskId).changeStatus(newStatus);
    }

    public void delete(Long taskId) {
        tasks.remove(requireOwnTask(taskId).getId());
    }

    private static LocalDate dueDate(Task task) {
        return task.getDetails().getDeadline().map(Deadline::date).orElseThrow();
    }

    private Task requireOwnTask(Long taskId) {
        currentUser.requireUserId();
        Task task = Optional.ofNullable(tasks.get(taskId))
                .orElseThrow(() -> new RejectedException(Rejection.NOT_FOUND));
        listService.requireOwnList(task.getListId());
        return task;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
