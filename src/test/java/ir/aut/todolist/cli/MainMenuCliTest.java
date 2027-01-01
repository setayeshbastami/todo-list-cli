package ir.aut.todolist.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todolist.service.BrokenRepository;
import ir.aut.todolist.service.ListService;
import ir.aut.todolist.service.OwnedLists;
import ir.aut.todolist.service.Session;
import ir.aut.todolist.service.UserService;
import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.service.repository.TaskRepository;
import ir.aut.todolist.service.repository.UserRepository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainMenuCliTest {
    private static final String DATA_ACCESS_FAILED =
            "خطا در دسترسی به داده‌ها. لطفا دوباره تلاش کنید";
    private static final String NO_LISTS = "هنوز فهرستی ندارید";
    private static final String END = "خدانگهدار";

    private final Session session = new Session();
    private final UserService userService = new UserService(
            BrokenRepository.of(UserRepository.class), session);
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void showsDataAccessFailureAndContinuesAsGuest() {
        Terminal terminal = terminal("2", "sara", "secret12", "0");
        AccountCli accountCli = new AccountCli(terminal, userService);

        runMenu(terminal, List.of(new MenuOption("2", "ورود", accountCli::login)), List.of());

        assertShown(DATA_ACCESS_FAILED);
        assertShown(END);
    }

    @Test
    void doesNotShowDataAccessFailureAsEmptyResult() {
        session.open(1L);
        Terminal terminal = terminal("5", "0");
        ListCli listCli = new ListCli(terminal, brokenListService());

        runMenu(terminal, List.of(), List.of(new MenuOption("5", "فهرست‌ها", listCli::showAll)));

        assertShown(DATA_ACCESS_FAILED);
        assertFalse(shownText().contains(NO_LISTS));
        assertShown(END);
    }

    @Test
    void showsAndRunsGivenOption() {
        Terminal terminal = terminal("13", "0");
        MenuOption option = new MenuOption("13", "گزینه تازه", () -> terminal.show("اجرا شد"));

        runMenu(terminal, List.of(option), List.of());

        assertShown("13. گزینه تازه");
        assertShown("اجرا شد");
    }

    private Terminal terminal(String... lines) {
        byte[] input = String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
        return new Terminal(
                new ByteArrayInputStream(input),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private ListService brokenListService() {
        TaskListRepository lists = BrokenRepository.of(TaskListRepository.class);
        TaskRepository tasks = BrokenRepository.of(TaskRepository.class);
        return new ListService(lists, tasks, new OwnedLists(lists, session), session);
    }

    private void runMenu(
            Terminal terminal, List<MenuOption> guestOptions, List<MenuOption> userOptions) {
        new MainMenuCli(terminal, userService, guestOptions, userOptions).run();
    }

    private void assertShown(String text) {
        assertTrue(shownText().contains(text));
    }

    private String shownText() {
        return output.toString(StandardCharsets.UTF_8);
    }
}
