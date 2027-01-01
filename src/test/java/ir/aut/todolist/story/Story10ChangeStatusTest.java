package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story10ChangeStatusTest extends StoryTest {
    private static final String STATUS_CHANGED = "وضعیت کار تغییر کرد";
    private static final String SAME_STATUS = "کار همین وضعیت را دارد";
    private static final String INVALID_STATUS = "وضعیت باید 1 یا 2 باشد";

    @Test
    void changesStatusBothWaysAndUpdatesRemainingTasks() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(CHANGE_STATUS, "1", DONE);
        scenario.when(VIEW_LISTS);
        scenario.when(CHANGE_STATUS, "1", NOT_DONE);
        scenario.when(VIEW_LISTS);
        assertResults(
                STATUS_CHANGED, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0",
                STATUS_CHANGED, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 1");
    }

    @Test
    void rejectsCurrentStatus() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(CHANGE_STATUS, "1", NOT_DONE);
        scenario.given(CHANGE_STATUS, "1", DONE);
        scenario.when(CHANGE_STATUS, "1", DONE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(SAME_STATUS, SAME_STATUS,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌شده");
    }

    @Test
    void rejectsInvalidStatus() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(CHANGE_STATUS, "1", "3");
        scenario.when(VIEW_TASKS, "1");
        assertResults(INVALID_STATUS,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
    }

    @Test
    void doesNotFindUnknownTask() {
        registerAndLogin("sara");
        scenario.when(CHANGE_STATUS, "1", DONE);
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindTaskOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(CHANGE_STATUS, "1", DONE);
        switchTo("sara");
        scenario.when(VIEW_LISTS);
        assertResults(NOT_FOUND, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 1");
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(CHANGE_STATUS, "abc");
        assertResults(INVALID_ID);
    }
}
