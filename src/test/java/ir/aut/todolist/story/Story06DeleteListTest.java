package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story06DeleteListTest extends StoryTest {
    private static final String LIST_DELETED = "فهرست حذف شد";
    private static final String LIST_NOT_EMPTY = "فهرست کار دارد و فقط فهرست خالی حذف می‌شود";

    @Test
    void deletesEmptyList() {
        registerAndLogin("sara");
        createList("خرید");
        createList("درس");
        scenario.when(DELETE_LIST, "1");
        scenario.when(VIEW_LISTS);
        assertResults(LIST_DELETED, "شناسه: 2 | نام: درس | کارهای انجام‌نشده: 0");
    }

    @Test
    void rejectsListWithRemainingTask() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.when(DELETE_LIST, "1");
        scenario.when(VIEW_LISTS);
        assertResults(LIST_NOT_EMPTY, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 1");
    }

    @Test
    void rejectsListWithOneDoneTask() {
        registerAndLogin("sara");
        createList("خرید");
        addTask("1", "نان", NO_DEADLINE);
        scenario.given(CHANGE_STATUS, "1", DONE);
        scenario.when(DELETE_LIST, "1");
        scenario.when(VIEW_LISTS);
        assertResults(LIST_NOT_EMPTY, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0");
    }

    @Test
    void doesNotFindUnknownList() {
        registerAndLogin("sara");
        scenario.when(DELETE_LIST, "1");
        assertResults(NOT_FOUND);
    }

    @Test
    void doesNotFindListOfAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(DELETE_LIST, "1");
        switchTo("sara");
        scenario.when(VIEW_LISTS);
        assertResults(NOT_FOUND, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0");
    }

    @Test
    void rejectsInvalidId() {
        registerAndLogin("sara");
        scenario.when(DELETE_LIST, "abc");
        scenario.when(DELETE_LIST, "");
        assertResults(INVALID_ID, INVALID_ID);
    }

    @Test
    void neverReusesIdOfDeletedList() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(DELETE_LIST, "1");
        createList("درس");
        scenario.when(VIEW_LISTS);
        assertResults("شناسه: 2 | نام: درس | کارهای انجام‌نشده: 0");
    }
}
