package ir.aut.todolist.story;

import ir.aut.todolist.TodoApplication;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Scenario {
    private static final String MENU_START = "\n\n";

    private final AdjustableClock clock;
    private final List<String> lines = new ArrayList<>();
    private final Map<Integer, LocalDate> dateChanges = new HashMap<>();
    private final List<Integer> checkedLines = new ArrayList<>();
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final List<String> outputParts = new ArrayList<>();

    Scenario(LocalDate today) {
        clock = new AdjustableClock(today);
    }

    void moveTo(LocalDate date) {
        dateChanges.put(lines.size(), date);
    }

    void given(String... answers) {
        lines.addAll(List.of(answers));
    }

    void when(String... answers) {
        given(answers);
        checkedLines.add(lines.size() - 1);
    }

    List<String> run() {
        PrintStream printer = new PrintStream(output, true, StandardCharsets.UTF_8);
        new TodoApplication(new ScriptedInput(lines, this::beforeLine), printer, clock).run();
        keepOutputPart();
        return checkedLines.stream().map(this::resultOf).toList();
    }

    String programOutput() {
        return String.join("", outputParts);
    }

    String transcript() {
        StringBuilder transcript = new StringBuilder(outputParts.get(0));
        for (int line = 0; line < outputParts.size() - 1; line++) {
            transcript.append(lines.get(line)).append('\n');
            if (dateChanges.containsKey(line)) {
                transcript.append('[').append(dateChanges.get(line)).append("]\n");
            }
            transcript.append(outputParts.get(line + 1));
        }
        return transcript.toString();
    }

    private void beforeLine(int line) {
        keepOutputPart();
        if (dateChanges.containsKey(line)) {
            clock.moveTo(dateChanges.get(line));
        }
    }

    private void keepOutputPart() {
        outputParts.add(output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
        output.reset();
    }

    private String resultOf(int line) {
        return outputParts.get(line + 1).split(MENU_START, 2)[0];
    }
}
