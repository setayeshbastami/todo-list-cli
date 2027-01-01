package ir.aut.todolist.story;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WrongInputTest extends StoryTest {
    private static final String INVALID_CHOICE = "گزینه نامعتبر است";

    @Test
    void rejectsUnknownChoiceOfGuest() {
        scenario.when("abc");
        scenario.when("");
        scenario.when("99");
        assertResults(INVALID_CHOICE, INVALID_CHOICE, INVALID_CHOICE);
    }

    @Test
    void rejectsUnknownChoiceOfUser() {
        registerAndLogin("sara");
        scenario.when("abc");
        scenario.when(REGISTER);
        assertResults(INVALID_CHOICE, INVALID_CHOICE);
    }

    @Test
    void rejectsTooLargeId() {
        registerAndLogin("sara");
        scenario.when(VIEW_TASKS, "99999999999999999999");
        assertResults(INVALID_ID);
    }

    @Test
    void endsWhenInputEnds() {
        scenario.given(REGISTER, "sara");
        scenario.run();
        assertTrue(scenario.programOutput().endsWith("خدانگهدار\n"));
    }

    @Test
    void endsWhenUserExits() {
        scenario.given("0");
        scenario.run();
        assertTrue(scenario.programOutput().endsWith("خدانگهدار\n"));
    }
}
