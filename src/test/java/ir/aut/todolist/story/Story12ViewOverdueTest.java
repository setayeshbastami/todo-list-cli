package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story12ViewOverdueTest extends StoryTest {
    private static final String NO_OVERDUE = "کار عقب‌افتاده‌ای ندارید";

    @Test
    void sortsTasksOfAllListsByDeadlineAndId() {
        registerAndLogin("sara");
        createList("خرید");
        createList("درس");
        addTask("2", "تمرین", "2027-01-12");
        addTask("1", "نان", "2027-01-11");
        addTask("1", "شیر", "2027-01-12");
        scenario.moveTo(TODAY.plusDays(5));
        scenario.when(VIEW_OVERDUE);
        assertResults(lines(
                "فهرست: خرید | شناسه: 2 | عنوان: نان | "
                        + "اولویت: کم | مهلت: 2027-01-11 | وضعیت: انجام‌نشده",
                "فهرست: درس | شناسه: 1 | عنوان: تمرین | "
                        + "اولویت: کم | مهلت: 2027-01-12 | وضعیت: انجام‌نشده",
                "فهرست: خرید | شناسه: 3 | عنوان: شیر | "
                        + "اولویت: کم | مهلت: 2027-01-12 | وضعیت: انجام‌نشده"));
    }

    @Test
    void startsOnTheDayAfterDeadline() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-11");
        scenario.moveTo(TODAY.plusDays(1));
        scenario.when(VIEW_OVERDUE);
        scenario.moveTo(TODAY.plusDays(2));
        scenario.when(VIEW_OVERDUE);
        assertResults(NO_OVERDUE,
                "فهرست: خرید | شناسه: 1 | عنوان: نان | "
                        + "اولویت: کم | مهلت: 2027-01-11 | وضعیت: انجام‌نشده");
    }

    @Test
    void hidesDoneTasksAndTasksWithoutDeadline() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-10");
        addTask("1", "شیر", NO_DEADLINE);
        scenario.given(CHANGE_STATUS, "1", DONE);
        scenario.moveTo(TODAY.plusDays(5));
        scenario.when(VIEW_OVERDUE);
        assertResults(NO_OVERDUE);
    }

    @Test
    void hidesTasksOfOtherUsers() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", "2027-01-10");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.moveTo(TODAY.plusDays(5));
        scenario.when(VIEW_OVERDUE);
        assertResults(NO_OVERDUE);
    }
}
