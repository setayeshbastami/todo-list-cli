package ir.aut.todolist.cli;

import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.TaskStatus;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

final class InputParser {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private InputParser() {
    }

    static Long parseId(String text) {
        try {
            return Long.valueOf(text.strip());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("شناسه نامعتبر است");
        }
    }

    static Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new InvalidInputException("اولویت باید 1 یا 2 یا 3 باشد");
        };
    }

    static TaskStatus parseStatus(String text) {
        return switch (text.strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.NOT_DONE;
            default -> throw new InvalidInputException("وضعیت باید 1 یا 2 باشد");
        };
    }

    static boolean parseConfirmation(String text) {
        return switch (text.strip()) {
            case "1" -> true;
            case "2" -> false;
            default -> throw new InvalidInputException("پاسخ باید 1 یا 2 باشد");
        };
    }

    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("تاریخ نامعتبر است و باید مثل 2027-01-31 باشد");
        }
    }
}
