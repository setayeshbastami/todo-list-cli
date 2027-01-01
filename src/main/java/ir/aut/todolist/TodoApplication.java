package ir.aut.todolist;

import ir.aut.todolist.cli.AccountCli;
import ir.aut.todolist.cli.InputReader;
import ir.aut.todolist.cli.ListCli;
import ir.aut.todolist.cli.MainMenuCli;
import ir.aut.todolist.cli.Terminal;
import ir.aut.todolist.service.ListService;
import ir.aut.todolist.service.Session;
import ir.aut.todolist.service.UserService;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.Clock;
import java.util.HashMap;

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
        UserService userService = new UserService(new HashMap<>(), session);
        ListService listService = new ListService(new HashMap<>(), new HashMap<>(), session);
        Terminal terminal = new Terminal(input, output);
        InputReader inputReader = new InputReader(terminal);
        AccountCli accountCli = new AccountCli(terminal, userService);
        ListCli listCli = new ListCli(terminal, inputReader, listService);
        new MainMenuCli(terminal, userService, accountCli, listCli).run();
    }
}
