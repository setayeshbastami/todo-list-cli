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
            4. ایجاد فهرست
            5. مشاهده فهرست‌ها
            6. حذف فهرست
            7. افزودن کار
            8. مشاهده کارهای یک فهرست
            9. ویرایش کار
            10. تغییر وضعیت کار
            11. حذف کار
            12. مشاهده کارهای عقب‌افتاده
            0. پایان برنامه""";

    private final Terminal terminal;
    private final UserService userService;
    private final AccountCli accountCli;
    private final ListCli listCli;
    private final TaskCli taskCli;

    public MainMenuCli(
            Terminal terminal, UserService userService,
            AccountCli accountCli, ListCli listCli, TaskCli taskCli) {
        this.terminal = terminal;
        this.userService = userService;
        this.accountCli = accountCli;
        this.listCli = listCli;
        this.taskCli = taskCli;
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
        } catch (InvalidInputException e) {
            terminal.show(e.getMessage());
        }
    }

    private void handleGuestChoice(String choice) {
        switch (choice) {
            case "1" -> accountCli.register();
            case "2" -> accountCli.login();
            case "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" ->
                    throw new RejectedException(Rejection.LOGIN_REQUIRED);
            default -> showInvalidChoice();
        }
    }

    private void handleUserChoice(String choice) {
        switch (choice) {
            case "3" -> accountCli.logout();
            case "4" -> listCli.create();
            case "5" -> listCli.showAll();
            case "6" -> listCli.delete();
            case "7" -> taskCli.add();
            case "8" -> taskCli.showList();
            case "9" -> taskCli.edit();
            case "10" -> taskCli.changeStatus();
            case "11" -> taskCli.delete();
            case "12" -> taskCli.showOverdue();
            default -> showInvalidChoice();
        }
    }

    private void showInvalidChoice() {
        terminal.show("گزینه نامعتبر است");
    }
}
