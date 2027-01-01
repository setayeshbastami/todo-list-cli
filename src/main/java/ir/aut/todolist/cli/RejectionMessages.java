package ir.aut.todolist.cli;

import ir.aut.todolist.model.Rejection;

final class RejectionMessages {
    private RejectionMessages() {
    }

    static String of(Rejection reason) {
        return switch (reason) {
            case CREDENTIALS_REQUIRED -> "نام کاربری و رمز عبور الزامی‌اند";
            case PASSWORD_TOO_SHORT -> "رمز عبور باید دست‌کم ۸ نویسه داشته باشد";
            case USERNAME_TAKEN -> "این نام کاربری قبلا گرفته شده است";
            case WRONG_CREDENTIALS -> "نام کاربری یا رمز عبور درست نیست";
            case LOGIN_REQUIRED -> "ابتدا وارد حساب شوید";
            case NOT_FOUND -> "مورد یافت نشد";
            case INVALID_LIST_NAME -> "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد";
            case LIST_NAME_TAKEN -> "فهرست دیگری با این نام دارید";
            case LIST_NOT_EMPTY -> "فهرست کار دارد و فقط فهرست خالی حذف می‌شود";
            case INVALID_TASK_TITLE -> "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد";
            case PAST_DEADLINE -> "مهلت باید امروز یا بعد از آن باشد";
            case TASK_ALREADY_DONE -> "کار انجام‌شده قابل ویرایش نیست";
            case SAME_STATUS -> "کار همین وضعیت را دارد";
        };
    }
}
