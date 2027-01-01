package ir.aut.todolist.story;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class Story01RegisterTest extends StoryTest {
    private static final String REGISTERED = "حساب ساخته شد";
    private static final String USERNAME_TAKEN = "این نام کاربری قبلا گرفته شده است";
    private static final String CREDENTIALS_REQUIRED = "نام کاربری و رمز عبور الزامی‌اند";
    private static final String PASSWORD_TOO_SHORT = "رمز عبور باید دست‌کم ۸ نویسه داشته باشد";
    private static final String LOGGED_IN = "وارد حساب شدید";
    private static final String WRONG_CREDENTIALS = "نام کاربری یا رمز عبور درست نیست";

    @Test
    void registersAndStaysGuest() {
        scenario.when(REGISTER, "sara", PASSWORD);
        scenario.when(VIEW_LISTS);
        assertResults(REGISTERED, LOGIN_REQUIRED);
    }

    @Test
    void rejectsTakenUsernameAfterTrimming() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.when(REGISTER, "  sara ", PASSWORD);
        assertResults(USERNAME_TAKEN);
    }

    @Test
    void acceptsUsernameWithDifferentCase() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.when(REGISTER, "Sara", PASSWORD);
        assertResults(REGISTERED);
    }

    @Test
    void rejectsMissingUsername() {
        scenario.when(REGISTER, "", PASSWORD);
        scenario.when(REGISTER, "   ", PASSWORD);
        assertResults(CREDENTIALS_REQUIRED, CREDENTIALS_REQUIRED);
    }

    @Test
    void rejectsMissingPassword() {
        scenario.when(REGISTER, "sara", "");
        assertResults(CREDENTIALS_REQUIRED);
    }

    @Test
    void checksPasswordLengthWithoutTrimming() {
        scenario.when(REGISTER, "sara", "1234567");
        scenario.when(REGISTER, "sara", "12345678");
        scenario.when(REGISTER, "ali", "        ");
        assertResults(PASSWORD_TOO_SHORT, REGISTERED, REGISTERED);
    }

    @Test
    void createsNoAccountWhenRejected() {
        scenario.given(REGISTER, "sara", "short");
        scenario.when(LOGIN, "sara", "short");
        scenario.when(REGISTER, "sara", PASSWORD);
        assertResults(WRONG_CREDENTIALS, REGISTERED);
    }

    @Test
    void keepsFirstPasswordWhenUsernameIsTaken() {
        scenario.given(REGISTER, "sara", PASSWORD);
        scenario.given(REGISTER, "sara", "another12");
        scenario.when(LOGIN, "sara", "another12");
        scenario.when(LOGIN, "sara", PASSWORD);
        assertResults(WRONG_CREDENTIALS, LOGGED_IN);
    }

    @Test
    void neverPrintsPassword() {
        registerAndLogin("sara");
        scenario.run();
        assertFalse(scenario.programOutput().contains(PASSWORD));
    }
}
