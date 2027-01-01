package ir.aut.todolist;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public class Main {
    public static void main(String[] args) {
        PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        new TodoApplication(System.in, output, Clock.systemDefaultZone()).run();
    }
}
