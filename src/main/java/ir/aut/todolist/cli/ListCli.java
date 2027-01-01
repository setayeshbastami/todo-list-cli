package ir.aut.todolist.cli;

import ir.aut.todolist.service.ListService;
import ir.aut.todolist.service.ListSummary;
import java.util.List;

public class ListCli {
    private final Terminal terminal;
    private final InputReader inputReader;
    private final ListService listService;

    public ListCli(Terminal terminal, InputReader inputReader, ListService listService) {
        this.terminal = terminal;
        this.inputReader = inputReader;
        this.listService = listService;
    }

    public void create() {
        listService.create(terminal.ask("نام فهرست"));
        terminal.show("فهرست ساخته شد");
    }

    public void showAll() {
        List<ListSummary> summaries = listService.findSummaries();
        if (summaries.isEmpty()) {
            terminal.show("هنوز فهرستی ندارید");
        }
        summaries.forEach(this::show);
    }

    public void delete() {
        listService.delete(inputReader.readId("شناسه فهرست"));
        terminal.show("فهرست حذف شد");
    }

    private void show(ListSummary summary) {
        terminal.show("شناسه: %d | نام: %s | کارهای انجام‌نشده: %d".formatted(
                summary.id(), summary.name(), summary.remainingTasks()));
    }
}
