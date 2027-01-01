package ir.aut.todolist.cli;

public class InputReader {
    private final Terminal terminal;

    public InputReader(Terminal terminal) {
        this.terminal = terminal;
    }

    public Long readId(String question) {
        try {
            return Long.valueOf(terminal.ask(question).strip());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("شناسه نامعتبر است");
        }
    }
}
