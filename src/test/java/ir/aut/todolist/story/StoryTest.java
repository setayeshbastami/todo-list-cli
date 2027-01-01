package ir.aut.todolist.story;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.TestInfo;

abstract class StoryTest {
    static final String REGISTER = "1";
    static final String LOGIN = "2";
    static final String LOGOUT = "3";
    static final String CREATE_LIST = "4";
    static final String VIEW_LISTS = "5";
    static final String DELETE_LIST = "6";
    static final String ADD_TASK = "7";
    static final String VIEW_TASKS = "8";
    static final String EDIT_TASK = "9";
    static final String CHANGE_STATUS = "10";
    static final String DELETE_TASK = "11";
    static final String VIEW_OVERDUE = "12";

    static final String LOW = "1";
    static final String MEDIUM = "2";
    static final String HIGH = "3";
    static final String DONE = "1";
    static final String NOT_DONE = "2";
    static final String YES = "1";
    static final String NO = "2";
    static final String NO_CHANGE = "";
    static final String NO_DEADLINE = "";
    static final String REMOVE_DEADLINE = "-";

    static final String PASSWORD = "secret12";
    static final String NOT_FOUND = "مورد یافت نشد";
    static final String LOGIN_REQUIRED = "ابتدا وارد حساب شوید";
    static final String INVALID_ID = "شناسه نامعتبر است";
    static final String NO_TASKS = "این فهرست کاری ندارد";
    static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    private static final String TRANSCRIPT_FOLDER = System.getProperty("transcripts");

    final Scenario scenario = new Scenario(TODAY);

    void registerAndLogin(String username) {
        scenario.given(REGISTER, username, PASSWORD);
        scenario.given(LOGIN, username, PASSWORD);
    }

    void switchTo(String username) {
        scenario.given(LOGOUT);
        scenario.given(LOGIN, username, PASSWORD);
    }

    void createList(String name) {
        scenario.given(CREATE_LIST, name);
    }

    void addTask(String listId, String title, String deadline) {
        scenario.given(ADD_TASK, listId, title, LOW, deadline);
    }

    static String lines(String... lines) {
        return String.join("\n", lines);
    }

    void assertResults(String... expected) {
        assertEquals(List.of(expected), scenario.run());
    }

    @AfterEach
    void saveTranscript(TestInfo test) throws IOException {
        if (TRANSCRIPT_FOLDER == null) {
            return;
        }
        Path folder = Path.of(TRANSCRIPT_FOLDER, getClass().getSimpleName());
        Files.createDirectories(folder);
        String fileName = test.getTestMethod().orElseThrow().getName() + ".txt";
        Files.writeString(folder.resolve(fileName), scenario.transcript());
    }
}
