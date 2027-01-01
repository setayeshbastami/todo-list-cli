package ir.aut.todolist.cli;

import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskStatus;
import ir.aut.todolist.service.OverdueTask;
import ir.aut.todolist.service.TaskDraft;
import ir.aut.todolist.service.TaskService;
import ir.aut.todolist.service.TaskView;
import java.util.List;

public class TaskCli {
    private static final String LIST_ID_QUESTION = "شناسه فهرست";
    private static final String TASK_ID_QUESTION = "شناسه کار";
    private static final String REMOVE_DEADLINE = "-";

    private final Terminal terminal;
    private final TaskService taskService;

    public TaskCli(Terminal terminal, TaskService taskService) {
        this.terminal = terminal;
        this.taskService = taskService;
    }

    public void add() {
        Long listId = InputParser.parseId(terminal.ask(LIST_ID_QUESTION));
        taskService.add(listId, askNewTask());
        terminal.show("کار اضافه شد");
    }

    public void showList() {
        Long listId = InputParser.parseId(terminal.ask(LIST_ID_QUESTION));
        List<TaskView> tasks = taskService.findByList(listId);
        if (tasks.isEmpty()) {
            terminal.show("این فهرست کاری ندارد");
        }
        tasks.forEach(task -> terminal.show(describe(task)));
    }

    public void edit() {
        Long taskId = InputParser.parseId(terminal.ask(TASK_ID_QUESTION));
        TaskDraft draft = askChanges(taskService.findEditableDetails(taskId));
        String deadline = terminal.ask(
                "مهلت جدید (خالی یعنی بدون تغییر و - یعنی حذف مهلت)").strip();
        if (deadline.isEmpty()) {
            taskService.editKeepingDeadline(taskId, draft);
        } else if (deadline.equals(REMOVE_DEADLINE)) {
            taskService.edit(taskId, draft);
        } else {
            taskService.edit(taskId, draft.withDeadline(InputParser.parseDate(deadline)));
        }
        terminal.show("کار ویرایش شد");
    }

    public void changeStatus() {
        Long taskId = InputParser.parseId(terminal.ask(TASK_ID_QUESTION));
        TaskStatus newStatus = InputParser.parseStatus(
                terminal.ask("وضعیت جدید (1 انجام‌شده، 2 انجام‌نشده)"));
        taskService.changeStatus(taskId, newStatus);
        terminal.show("وضعیت کار تغییر کرد");
    }

    public void delete() {
        Long taskId = InputParser.parseId(terminal.ask(TASK_ID_QUESTION));
        terminal.show(describe(taskService.find(taskId)));
        if (InputParser.parseConfirmation(terminal.ask("این کار حذف شود؟ (1 بله، 2 خیر)"))) {
            taskService.delete(taskId);
            terminal.show("کار حذف شد");
        } else {
            terminal.show("حذف لغو شد");
        }
    }

    public void showOverdue() {
        List<OverdueTask> overdueTasks = taskService.findOverdue();
        if (overdueTasks.isEmpty()) {
            terminal.show("کار عقب‌افتاده‌ای ندارید");
        }
        overdueTasks.forEach(overdue -> terminal.show("فهرست: %s | %s".formatted(
                overdue.listName(), describe(overdue.task()))));
    }

    private TaskDraft askNewTask() {
        String title = terminal.ask("عنوان");
        Priority priority = InputParser.parsePriority(
                terminal.ask("اولویت (1 کم، 2 متوسط، 3 زیاد)"));
        TaskDraft draft = new TaskDraft(title, priority);
        String deadline = terminal.ask("مهلت مثل 2027-01-31 (خالی یعنی بدون مهلت)").strip();
        if (deadline.isEmpty()) {
            return draft;
        }
        return draft.withDeadline(InputParser.parseDate(deadline));
    }

    private TaskDraft askChanges(TaskDetails current) {
        String title = terminal.ask("عنوان جدید (خالی یعنی بدون تغییر)");
        String priority = terminal.ask(
                "اولویت جدید (1 کم، 2 متوسط، 3 زیاد، خالی یعنی بدون تغییر)").strip();
        return new TaskDraft(
                title.isEmpty() ? current.getTitle().value() : title,
                priority.isEmpty() ? current.getPriority() : InputParser.parsePriority(priority));
    }

    private static String describe(TaskView task) {
        TaskDetails details = task.details();
        return "شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s".formatted(
                task.id(), details.getTitle().value(), Labels.of(details.getPriority()),
                Labels.ofDeadline(details), Labels.of(task.status()));
    }
}
