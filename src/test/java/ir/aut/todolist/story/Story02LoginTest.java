package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story02LoginTest extends StoryTest {
    private static final String LOGGED_IN = "وارد حساب شدید";
    private static final String WRONG_CREDENTIALS = "نام کاربری یا رمز عبور درست نیست";
    private static final String CREDENTIALS_REQUIRED = "نام کاربری و رمز عبور الزامی‌اند";
    private static final String NO_LISTS = "هنوز فهرستی ندارید";

    @Test
    void opensOwnListsAfterLogin() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.when(LOGIN, "sara", PASSWORD);
        scenario.when(VIEW_LISTS);
        assertResults(LOGGED_IN, NO_LISTS);
    }

    @Test
    void trimsUsername() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.when(LOGIN, " sara  ", PASSWORD);
        assertResults(LOGGED_IN);
    }

    @Test
    void showsSameMessageForWrongUsernameAndPassword() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.when(LOGIN, "sara", "wrong123");
        scenario.when(LOGIN, "nobody", PASSWORD);
        assertResults(WRONG_CREDENTIALS, WRONG_CREDENTIALS);
    }

    @Test
    void staysGuestAfterFailedLogin() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.given(LOGIN, "sara", "wrong123");
        scenario.when(VIEW_LISTS);
        assertResults(LOGIN_REQUIRED);
    }

    @Test
    void doesNotTrimPassword() {
        scenario.given(REGISTER, "sara", " secret12 ");
        scenario.when(LOGIN, "sara", "secret12");
        scenario.when(LOGIN, "sara", " secret12 ");
        assertResults(WRONG_CREDENTIALS, LOGGED_IN);
    }

    @Test
    void rejectsMissingUsername() {
        scenario.when(LOGIN, "  ", PASSWORD);
        assertResults(CREDENTIALS_REQUIRED);
    }

    @Test
    void acceptsPersianCredentials() {
        scenario.given(REGISTER, "ستایش", "رمزعبور۱۲");
        scenario.when(LOGIN, "ستایش", "رمزعبور۱۳");
        scenario.when(LOGIN, "ستایش", "رمزعبور۱۲");
        assertResults(WRONG_CREDENTIALS, LOGGED_IN);
    }
}
