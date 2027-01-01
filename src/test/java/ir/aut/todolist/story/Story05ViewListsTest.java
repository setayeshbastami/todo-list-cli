package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story05ViewListsTest extends StoryTest {
    private static final String NO_LISTS = "هنوز فهرستی ندارید";

    @Test
    void showsMessageWithoutLists() {
        registerAndLogin("sara");
        scenario.when(VIEW_LISTS);
        assertResults(NO_LISTS);
    }

    @Test
    void showsRemainingTasksOfEveryList() {
        registerAndLogin("sara");
        createList("خرید");
        createList("درس");
        addTask("1", "نان", NO_DEADLINE);
        addTask("1", "شیر", NO_DEADLINE);
        addTask("1", "میوه", NO_DEADLINE);
        scenario.given(CHANGE_STATUS, "2", DONE);
        scenario.when(VIEW_LISTS);
        assertResults(lines(
                "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 2",
                "شناسه: 2 | نام: درس | کارهای انجام‌نشده: 0"));
    }

    @Test
    void hidesListsOfOtherUsers() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(VIEW_LISTS);
        assertResults(NO_LISTS);
    }
}
