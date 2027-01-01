package ir.aut.todolist.cli;

import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.service.DataAccessException;
import ir.aut.todolist.service.UserService;
import java.util.List;
import java.util.Optional;

public class MainMenuCli {
    private static final String EXIT = "0";

    private final Terminal terminal;
    private final UserService userService;
    private final List<MenuOption> guestOptions;
    private final List<MenuOption> userOptions;

    public MainMenuCli(
            Terminal terminal, UserService userService,
            List<MenuOption> guestOptions, List<MenuOption> userOptions) {
        this.terminal = terminal;
        this.userService = userService;
        this.guestOptions = guestOptions;
        this.userOptions = userOptions;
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
        terminal.show("");
        availableOptions().forEach(this::showOption);
        terminal.show(EXIT + ". پایان برنامه");
        return terminal.ask("شماره گزینه").strip();
    }

    private void showOption(MenuOption option) {
        terminal.show(option.number() + ". " + option.title());
    }

    private void handle(String choice) {
        try {
            requireOption(choice).action().run();
        } catch (RejectedException e) {
            terminal.show(RejectionMessages.of(e.getReason()));
        } catch (InvalidInputException e) {
            terminal.show(e.getMessage());
        } catch (DataAccessException e) {
            terminal.show("خطا در دسترسی به داده‌ها. لطفا دوباره تلاش کنید");
        }
    }

    private MenuOption requireOption(String choice) {
        Optional<MenuOption> option = find(availableOptions(), choice);
        if (option.isEmpty() && find(userOptions, choice).isPresent()) {
            throw new RejectedException(Rejection.LOGIN_REQUIRED);
        }
        return option.orElseThrow(() -> new InvalidInputException("گزینه نامعتبر است"));
    }

    private List<MenuOption> availableOptions() {
        return userService.isLoggedIn() ? userOptions : guestOptions;
    }

    private static Optional<MenuOption> find(List<MenuOption> options, String choice) {
        return options.stream().filter(option -> option.number().equals(choice)).findFirst();
    }
}
