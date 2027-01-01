package ir.aut.todolist.service;

import ir.aut.todolist.model.Deadline;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.model.TaskStatus;
import ir.aut.todolist.service.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class TaskService {
    private final TaskRepository taskRepository;
    private final OwnedLists ownedLists;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(
            TaskRepository taskRepository, OwnedLists ownedLists,
            CurrentUser currentUser, Clock clock) {
        this.taskRepository = taskRepository;
        this.ownedLists = ownedLists;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public void add(Long listId, TaskDraft draft) {
        TaskList list = ownedLists.require(listId);
        TaskDetails details = draft.toDetails(today());
        taskRepository.save(new Task(taskRepository.nextId(), list.getId(), details));
    }

    public List<TaskView> findByList(Long listId) {
        TaskList list = ownedLists.require(listId);
        return taskRepository.findByList(list.getId()).stream().map(TaskView::of).toList();
    }

    public List<OverdueTask> findOverdue() {
        LocalDate today = today();
        return ownedLists.findAll().stream()
                .flatMap(list -> findOverdue(list, today))
                .sorted(Comparator.comparing(TaskService::dueDate)
                        .thenComparing(overdue -> overdue.task().id()))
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
        taskRepository.save(task);
    }

    public void editKeepingDeadline(Long taskId, TaskDraft draft) {
        Task task = requireOwnTask(taskId);
        TaskDetails details = draft.toDetails(today());
        task.edit(task.getDetails().getDeadline()
                .map(details::withDeadline)
                .orElse(details));
        taskRepository.save(task);
    }

    public void changeStatus(Long taskId, TaskStatus newStatus) {
        Task task = requireOwnTask(taskId);
        task.changeStatus(newStatus);
        taskRepository.save(task);
    }

    public void delete(Long taskId) {
        taskRepository.delete(requireOwnTask(taskId).getId());
    }

    private Stream<OverdueTask> findOverdue(TaskList list, LocalDate today) {
        return taskRepository.findByList(list.getId()).stream()
                .filter(task -> task.isOverdue(today))
                .map(task -> new OverdueTask(list.getName().value(), TaskView.of(task)));
    }

    private static LocalDate dueDate(OverdueTask overdue) {
        return overdue.task().details().getDeadline().map(Deadline::date).orElseThrow();
    }

    private Task requireOwnTask(Long taskId) {
        currentUser.requireUserId();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RejectedException(Rejection.NOT_FOUND));
        ownedLists.require(task.getListId());
        return task;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
