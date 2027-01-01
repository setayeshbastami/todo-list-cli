package ir.aut.todolist.cli;

import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.service.UserService;

public class MainMenuCli {
    private static final String EXIT = "0";
    private static final String GUEST_MENU = """

            1. ثبت‌نام
            2. ورود
            0. پایان برنامه""";
    private static final String USER_MENU = """

            3. خروج از حساب
            0. پایان برنامه""";

    private final Terminal terminal;
    private final UserService userService;
    private final AccountCli accountCli;

    public MainMenuCli(Terminal terminal, UserService userService, AccountCli accountCli) {
        this.terminal = terminal;
        this.userService = userService;
        this.accountCli = accountCli;
    }

    public void run() {
        terminal.show("مدیریت کارهای روزانه");
        try {
            runUntilExit();
        } catch (EndOfInputException e) {
            terminal.show("");
        }
        terminal.show("خدانگهدار");
    }

    private void runUntilExit() {
        String choice = askChoice();
        while (!EXIT.equals(choice)) {
            handle(choice);
            choice = askChoice();
        }
    }

    private String askChoice() {
        terminal.show(userService.isLoggedIn() ? USER_MENU : GUEST_MENU);
        return terminal.ask("شماره گزینه").strip();
    }

    private void handle(String choice) {
        try {
            if (userService.isLoggedIn()) {
                handleUserChoice(choice);
            } else {
                handleGuestChoice(choice);
            }
        } catch (RejectedException e) {
            terminal.show(RejectionMessages.of(e.getReason()));
        }
    }

    private void handleGuestChoice(String choice) {
        switch (choice) {
            case "1" -> accountCli.register();
            case "2" -> accountCli.login();
            case "3" -> throw new RejectedException(Rejection.LOGIN_REQUIRED);
            default -> showInvalidChoice();
        }
    }

    private void handleUserChoice(String choice) {
        switch (choice) {
            case "3" -> accountCli.logout();
            default -> showInvalidChoice();
        }
    }

    private void showInvalidChoice() {
        terminal.show("گزینه نامعتبر است");
    }
}
