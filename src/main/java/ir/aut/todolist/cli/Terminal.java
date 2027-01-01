package ir.aut.todolist.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Terminal {
    private final Scanner input;
    private final PrintStream output;

    public Terminal(InputStream input, PrintStream output) {
        this.input = new Scanner(input, StandardCharsets.UTF_8);
        this.output = output;
    }

    public void show(String message) {
        output.println(message);
    }

    public String ask(String question) {
        output.print(question + ": ");
        output.flush();
        if (!input.hasNextLine()) {
            throw new EndOfInputException();
        }
        return input.nextLine();
    }
}
