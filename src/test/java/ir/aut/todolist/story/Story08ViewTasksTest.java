package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story08ViewTasksTest extends StoryTest {
    @Test
    void showsTasksOfOneList() {
        registerAndLogin("sara");
        createList("خرید");
        createList("درس");
        addTask("1", "نان", "2027-01-31");
        addTask("2", "تمرین", NO_DEADLINE);
        addTask("1", "شیر", NO_DEADLINE);
        scenario.given(CHANGE_STATUS, "3", DONE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(lines(
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده",
                "شناسه: 3 | عنوان: شیر | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌شده"));
    }

    @Test
    void showsMessageForEmptyList() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(VIEW_TASKS, "1");
        assertResults(NO_TASKS);
    }

    @Test
    void doesNotFindUnknownList() {
        registerAndLogin("sara");
        scenario.when(VIEW_TASKS, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindListOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(VIEW_TASKS, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(VIEW_TASKS, "abc");
        assertResults(INVALID_ID);
    }
}
