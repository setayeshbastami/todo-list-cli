package ir.aut.todolist;

import ir.aut.todolist.cli.AccountCli;
import ir.aut.todolist.cli.MainMenuCli;
import ir.aut.todolist.cli.Terminal;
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
        Terminal terminal = new Terminal(input, output);
        UserService userService = new UserService(new HashMap<>(), new Session());
        AccountCli accountCli = new AccountCli(terminal, userService);
        new MainMenuCli(terminal, userService, accountCli).run();
    }
}
