package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story09EditTaskTest extends StoryTest {
    private static final String TASK_EDITED = "کار ویرایش شد";
    private static final String TASK_IS_DONE = "کار انجام‌شده قابل ویرایش نیست";
    private static final String INVALID_TITLE = "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد";
    private static final String INVALID_PRIORITY = "اولویت باید 1 یا 2 یا 3 باشد";
    private static final String PAST_DEADLINE = "مهلت باید امروز یا بعد از آن باشد";
    private static final String INVALID_DATE = "تاریخ نامعتبر است و باید مثل 2027-01-31 باشد";

    @Test
    void changesAllValues() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.when(EDIT_TASK, "1", " شیر ", HIGH, "2027-01-10");
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_EDITED,
                "شناسه: 1 | عنوان: شیر | اولویت: زیاد | مهلت: 2027-01-10 | وضعیت: انجام‌نشده");
    }

    @Test
    void changesOnlyGivenValue() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.given(EDIT_TASK, "1", "شیر", NO_CHANGE, NO_CHANGE);
        scenario.when(VIEW_TASKS, "1");
        scenario.given(EDIT_TASK, "1", NO_CHANGE, MEDIUM, NO_CHANGE);
        scenario.when(VIEW_TASKS, "1");
        scenario.given(EDIT_TASK, "1", NO_CHANGE, NO_CHANGE, "2027-02-01");
        scenario.when(VIEW_TASKS, "1");
        assertResults(
                "شناسه: 1 | عنوان: شیر | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده",
                "شناسه: 1 | عنوان: شیر | اولویت: متوسط | مهلت: 2027-01-31 | وضعیت: انجام‌نشده",
                "شناسه: 1 | عنوان: شیر | اولویت: متوسط | مهلت: 2027-02-01 | وضعیت: انجام‌نشده");
    }

    @Test
    void removesDeadline() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.when(EDIT_TASK, "1", NO_CHANGE, NO_CHANGE, REMOVE_DEADLINE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_EDITED,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
    }

    @Test
    void rejectsDoneTask() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.given(CHANGE_STATUS, "1", DONE);
        scenario.when(EDIT_TASK, "1");
        assertResults(TASK_IS_DONE);
    }

    @Test
    void savesNothingWhenTitleIsInvalid() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.when(EDIT_TASK, "1", "ک".repeat(81), HIGH, "2027-02-01");
        scenario.when(EDIT_TASK, "1", "   ", HIGH, REMOVE_DEADLINE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(INVALID_TITLE, INVALID_TITLE,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده");
    }

    @Test
    void savesNothingWhenPriorityIsInvalid() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.when(EDIT_TASK, "1", "شیر", "4");
        scenario.when(VIEW_TASKS, "1");
        assertResults(INVALID_PRIORITY,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده");
    }

    @Test
    void savesNothingWhenDeadlineIsInvalid() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.when(EDIT_TASK, "1", "شیر", HIGH, "2027-01-09");
        scenario.when(EDIT_TASK, "1", "شیر", HIGH, "2027-02-30");
        scenario.when(VIEW_TASKS, "1");
        assertResults(PAST_DEADLINE, INVALID_DATE,
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده");
    }

    @Test
    void keepsPassedDeadlineWhenUntouched() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.moveTo(TODAY.plusMonths(1));
        scenario.when(EDIT_TASK, "1", "شیر", NO_CHANGE, NO_CHANGE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_EDITED,
                "شناسه: 1 | عنوان: شیر | اولویت: کم | مهلت: 2027-01-31 | وضعیت: انجام‌نشده");
    }

    @Test
    void rejectsPassedDeadlineWhenEnteredAgain() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.moveTo(TODAY.plusMonths(1));
        scenario.when(EDIT_TASK, "1", NO_CHANGE, NO_CHANGE, "2027-01-31");
        assertResults(PAST_DEADLINE);
    }

    @Test
    void doesNotFindUnknownTask() {
        registerAndLogin("sara");
        scenario.when(EDIT_TASK, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindTaskOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-31");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(EDIT_TASK, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(EDIT_TASK, "abc");
        assertResults(INVALID_ID);
    }
}
