package ir.aut.todolist;

import ir.aut.todolist.cli.AccountCli;
import ir.aut.todolist.cli.ListCli;
import ir.aut.todolist.cli.MainMenuCli;
import ir.aut.todolist.cli.MenuOption;
import ir.aut.todolist.cli.TaskCli;
import ir.aut.todolist.cli.Terminal;
import ir.aut.todolist.service.ListService;
import ir.aut.todolist.service.OwnedLists;
import ir.aut.todolist.service.Session;
import ir.aut.todolist.service.TaskService;
import ir.aut.todolist.service.UserService;
import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.service.repository.TaskRepository;
import ir.aut.todolist.storage.InMemoryTaskListRepository;
import ir.aut.todolist.storage.InMemoryTaskRepository;
import ir.aut.todolist.storage.InMemoryUserRepository;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.Clock;
import java.util.List;

public class TodoApplication {
    private final InputStream input;
    private final PrintStream output;
    private final Clock clock;

    public TodoApplication(InputStream input, PrintStream output, Clock clock) {
        this.input = input;
        this.output = output;
        this.clock = clock;
    }

    public void run() {
        Session session = new Session();
        TaskListRepository listRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();
        OwnedLists ownedLists = new OwnedLists(listRepository, session);
        UserService userService = new UserService(new InMemoryUserRepository(), session);
        ListService listService = new ListService(
                listRepository, taskRepository, ownedLists, session);
        TaskService taskService = new TaskService(taskRepository, ownedLists, session, clock);
        Terminal terminal = new Terminal(input, output);
        AccountCli accountCli = new AccountCli(terminal, userService);
        ListCli listCli = new ListCli(terminal, listService);
        TaskCli taskCli = new TaskCli(terminal, taskService);
        new MainMenuCli(
                terminal, userService,
                guestOptions(accountCli), userOptions(accountCli, listCli, taskCli)).run();
    }

    private static List<MenuOption> guestOptions(AccountCli accountCli) {
        return List.of(
                new MenuOption("1", "ثبت‌نام", accountCli::register),
                new MenuOption("2", "ورود", accountCli::login));
    }

    private static List<MenuOption> userOptions(
            AccountCli accountCli, ListCli listCli, TaskCli taskCli) {
        return List.of(
                new MenuOption("3", "خروج از حساب", accountCli::logout),
                new MenuOption("4", "ایجاد فهرست", listCli::create),
                new MenuOption("5", "مشاهده فهرست‌ها", listCli::showAll),
                new MenuOption("6", "حذف فهرست", listCli::delete),
                new MenuOption("7", "افزودن کار", taskCli::add),
                new MenuOption("8", "مشاهده کارهای یک فهرست", taskCli::showList),
                new MenuOption("9", "ویرایش کار", taskCli::edit),
                new MenuOption("10", "تغییر وضعیت کار", taskCli::changeStatus),
                new MenuOption("11", "حذف کار", taskCli::delete),
                new MenuOption("12", "مشاهده کارهای عقب‌افتاده", taskCli::showOverdue));
    }
}
