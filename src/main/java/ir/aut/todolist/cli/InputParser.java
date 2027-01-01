package ir.aut.todolist.cli;

final class InputParser {
    private InputParser() {
    }

    static Long parseId(String text) {
        try {
            return Long.valueOf(text.strip());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("شناسه نامعتبر است");
        }
    }
}
