package ir.aut.todolist.cli;

public record MenuOption(String number, String title, Runnable action) {
}
