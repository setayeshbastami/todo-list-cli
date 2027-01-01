package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story11DeleteTaskTest extends StoryTest {
    private static final String TASK_DELETED = "کار حذف شد";
    private static final String DELETE_CANCELED = "حذف لغو شد";
    private static final String INVALID_ANSWER = "پاسخ باید 1 یا 2 باشد";

    @Test
    void deletesNotDoneTaskAfterConfirmation() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(DELETE_TASK, "1", YES);
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_DELETED, NO_TASKS);
    }

    @Test
    void deletesDoneTaskAfterConfirmation() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.given(CHANGE_STATUS, "1", DONE);
        scenario.when(DELETE_TASK, "1", YES);
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_DELETED, NO_TASKS);
    }

    @Test
    void keepsTaskWhenUserCancels() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(DELETE_TASK, "1", NO);
        scenario.when(VIEW_TASKS, "1");
        assertResults(DELETE_CANCELED,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
    }

    @Test
    void keepsTaskWhenAnswerIsInvalid() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(DELETE_TASK, "1", "");
        scenario.when(VIEW_TASKS, "1");
        assertResults(INVALID_ANSWER,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
    }

    @Test
    void neverReusesIdOfDeletedTask() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.given(DELETE_TASK, "1", YES);
        addTask("1", "شیر", NO_DEADLINE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(
                "شناسه: 2 | عنوان: شیر | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
    }

    @Test
    void doesNotFindUnknownTask() {
        registerAndLogin("sara");
        scenario.when(DELETE_TASK, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindTaskOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(DELETE_TASK, "1");
        switchTo("sara");
        scenario.when(VIEW_LISTS);
        assertResults(NOT_FOUND, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 1");
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(DELETE_TASK, "abc");
        assertResults(INVALID_ID);
    }
}
