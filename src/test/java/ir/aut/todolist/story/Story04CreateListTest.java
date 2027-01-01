package ir.aut.todolist.story;

import org.junit.jupiter.api.Test;

class Story04CreateListTest extends StoryTest {
    private static final String LIST_CREATED = "فهرست ساخته شد";
    private static final String NAME_TAKEN = "فهرست دیگری با این نام دارید";
    private static final String INVALID_NAME = "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد";

    @Test
    void createsListWithTrimmedName() {
        registerAndLogin("sara");
        scenario.when(CREATE_LIST, "  خرید ");
        scenario.when(VIEW_LISTS);
        assertResults(LIST_CREATED, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0");
    }

    @Test
    void acceptsNamesFromOneToFortyCharacters() {
        registerAndLogin("sara");
        scenario.when(CREATE_LIST, "ک");
        scenario.when(CREATE_LIST, " " + "ک".repeat(40) + " ");
        assertResults(LIST_CREATED, LIST_CREATED);
    }

    @Test
    void rejectsNamesOutsideTheLimit() {
        registerAndLogin("sara");
        scenario.when(CREATE_LIST, "");
        scenario.when(CREATE_LIST, "   ");
        scenario.when(CREATE_LIST, "ک".repeat(41));
        assertResults(INVALID_NAME, INVALID_NAME, INVALID_NAME);
    }

    @Test
    void rejectsRepeatedNameOfSameUser() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.when(CREATE_LIST, " خرید ");
        scenario.when(VIEW_LISTS);
        assertResults(NAME_TAKEN, "شناسه: 1 | نام: خرید | کارهای انجام‌نشده: 0");
    }

    @Test
    void acceptsSameNameForAnotherUser() {
        registerAndLogin("sara");
        createList("خرید");
        scenario.given(LOGOUT);
        registerAndLogin("ali");
        scenario.when(CREATE_LIST, "خرید");
        assertResults(LIST_CREATED);
    }

    @Test
    void acceptsNameWithDifferentCase() {
        registerAndLogin("sara");
        createList("work");
        scenario.when(CREATE_LIST, "Work");
        assertResults(LIST_CREATED);
    }
}
