package ir.aut.todolist.cli;

import ir.aut.todolist.service.UserService;

public class AccountCli {
    private static final String USERNAME_QUESTION = "نام کاربری";
    private static final String PASSWORD_QUESTION = "رمز عبور";

    private final Terminal terminal;
    private final UserService userService;

    public AccountCli(Terminal terminal, UserService userService) {
        this.terminal = terminal;
        this.userService = userService;
    }

    public void register() {
        String username = terminal.ask(USERNAME_QUESTION);
        String password = terminal.ask(PASSWORD_QUESTION);
        userService.register(username, password);
        terminal.show("حساب ساخته شد");
    }

    public void login() {
        String username = terminal.ask(USERNAME_QUESTION);
        String password = terminal.ask(PASSWORD_QUESTION);
        userService.login(username, password);
        terminal.show("وارد حساب شدید");
    }

    public void logout() {
        userService.logout();
        terminal.show("از حساب خارج شدید");
    }
}
