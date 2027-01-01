package ir.aut.todolist;

import ir.aut.todolist.cli.AccountCli;
import ir.aut.todolist.cli.ListCli;
import ir.aut.todolist.cli.MainMenuCli;
import ir.aut.todolist.cli.TaskCli;
import ir.aut.todolist.cli.Terminal;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.service.ListService;
import ir.aut.todolist.service.Session;
import ir.aut.todolist.service.TaskService;
import ir.aut.todolist.service.UserService;
import ir.aut.todolist.storage.InMemoryUserRepository;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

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
        Map<Long, Task> tasks = new HashMap<>();
        UserService userService = new UserService(new InMemoryUserRepository(), session);
        ListService listService = new ListService(new HashMap<>(), tasks, session);
        TaskService taskService = new TaskService(tasks, listService, session, clock);
        Terminal terminal = new Terminal(input, output);
        AccountCli accountCli = new AccountCli(terminal, userService);
        ListCli listCli = new ListCli(terminal, listService);
        TaskCli taskCli = new TaskCli(terminal, taskService);
        new MainMenuCli(terminal, userService, accountCli, listCli, taskCli).run();
    }
}
