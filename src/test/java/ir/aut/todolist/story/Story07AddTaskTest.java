package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story07AddTaskTest extends StoryTest {
    private static final String TASK_ADDED = "کار اضافه شد";
    private static final String INVALID_TITLE = "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد";
    private static final String INVALID_PRIORITY = "اولویت باید 1 یا 2 یا 3 باشد";
    private static final String PAST_DEADLINE = "مهلت باید امروز یا بعد از آن باشد";
    private static final String INVALID_DATE = "تاریخ نامعتبر است و باید مثل 2027-01-31 باشد";

    @Test
    void addsNotDoneTaskWithTrimmedTitle() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", "  نان ", HIGH, "2027-01-31");
        scenario.when(VIEW_TASKS, "1");
        assertResults(TASK_ADDED,
                "شناسه: 1 | عنوان: نان | اولویت: زیاد | مهلت: 2027-01-31 | وضعیت: انجام‌نشده");
    }

    @Test
    void acceptsEveryPriority() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(ADD_TASK, "1", "نان", LOW, NO_DEADLINE);
        scenario.given(ADD_TASK, "1", "شیر", MEDIUM, NO_DEADLINE);
        scenario.given(ADD_TASK, "1", "میوه", HIGH, NO_DEADLINE);
        scenario.when(VIEW_TASKS, "1");
        assertResults(lines(
                "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده",
                "شناسه: 2 | عنوان: شیر | اولویت: متوسط | مهلت: بدون مهلت | وضعیت: انجام‌نشده",
                "شناسه: 3 | عنوان: میوه | اولویت: زیاد | مهلت: بدون مهلت | وضعیت: انجام‌نشده"));
    }

    @Test
    void acceptsRepeatedTitle() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", "نان", LOW, NO_DEADLINE);
        scenario.when(ADD_TASK, "1", "نان", LOW, NO_DEADLINE);
        assertResults(TASK_ADDED, TASK_ADDED);
    }

    @Test
    void checksTitleLengthAfterTrimming() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", " " + "ک".repeat(80) + " ", LOW, NO_DEADLINE);
        scenario.when(ADD_TASK, "1", "ک".repeat(81), LOW, NO_DEADLINE);
        scenario.when(ADD_TASK, "1", "", LOW, NO_DEADLINE);
        scenario.when(ADD_TASK, "1", "   ", LOW, NO_DEADLINE);
        assertResults(TASK_ADDED, INVALID_TITLE, INVALID_TITLE, INVALID_TITLE);
    }

    @Test
    void rejectsInvalidPriority() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", "نان", "4");
        scenario.when(ADD_TASK, "1", "نان", "");
        scenario.when(ADD_TASK, "1", "نان", "high");
        assertResults(INVALID_PRIORITY, INVALID_PRIORITY, INVALID_PRIORITY);
    }

    @Test
    void acceptsDeadlineFromTodayOnly() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", "نان", LOW, "2027-01-10");
        scenario.when(ADD_TASK, "1", "نان", LOW, "2027-01-09");
        assertResults(TASK_ADDED, PAST_DEADLINE);
    }

    @Test
    void rejectsInvalidDate() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(ADD_TASK, "1", "نان", LOW, "2027-02-30");
        scenario.when(ADD_TASK, "1", "نان", LOW, "2027-2-3");
        scenario.when(ADD_TASK, "1", "نان", LOW, "فردا");
        assertResults(INVALID_DATE, INVALID_DATE, INVALID_DATE);
    }

    @Test
    void addsNothingWhenRejected() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(ADD_TASK, "1", "", LOW, NO_DEADLINE);
        scenario.given(ADD_TASK, "1", "نان", "4");
        scenario.given(ADD_TASK, "1", "نان", LOW, "2027-01-09");
        scenario.given(ADD_TASK, "1", "نان", LOW, "2027-02-30");
        scenario.when(VIEW_TASKS, "1");
        assertResults(NO_TASKS);
    }

    @Test
    void doesNotFindUnknownList() {
        registerAndLogin("sara");
        scenario.when(ADD_TASK, "1", "نان", LOW, NO_DEADLINE);
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindListOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(ADD_TASK, "1", "نان", LOW, NO_DEADLINE);
        switchTo("sara");
        scenario.when(VIEW_TASKS, "1");
        assertResults(NOT_FOUND, NO_TASKS);
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(ADD_TASK, "abc");
        assertResults(INVALID_ID);
    }
}
