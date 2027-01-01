package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story03LogoutTest extends StoryTest {
    private static final String LOGGED_OUT = "از حساب خارج شدید";

    @Test
    void requiresLoginAgainForStoriesFourToTwelve() {
        registerAndLogin("sara");
        scenario.when(LOGOUT);
        scenario.when(LOGOUT);
        scenario.when(CREATE_LIST);
        scenario.when(VIEW_LISTS);
        scenario.when(DELETE_LIST);
        scenario.when(ADD_TASK);
        scenario.when(VIEW_TASKS);
        scenario.when(EDIT_TASK);
        scenario.when(CHANGE_STATUS);
        scenario.when(DELETE_TASK);
        scenario.when(VIEW_OVERDUE);
        assertResults(LOGGED_OUT, LOGIN_REQUIRED, LOGIN_REQUIRED, LOGIN_REQUIRED, LOGIN_REQUIRED,
                LOGIN_REQUIRED, LOGIN_REQUIRED, LOGIN_REQUIRED, LOGIN_REQUIRED, LOGIN_REQUIRED,
                LOGIN_REQUIRED);
    }

    @Test
    void keepsDataForNextLogin() {
        registerAndLogin("sara");
        createList("خرید");
        switchTo("sara");
        scenario.when(VIEW_LISTS);
        assertResults("شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0");
    }
}
