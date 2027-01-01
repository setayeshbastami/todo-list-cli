package ir.aut.todolist.story;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.IntConsumer;

class ScriptedInput extends InputStream {
    private final List<String> lines;
    private final IntConsumer beforeLine;
    private int nextLine;
    private byte[] buffer = {};
    private int position;

    ScriptedInput(List<String> lines, IntConsumer beforeLine) {
        this.lines = lines;
        this.beforeLine = beforeLine;
    }

    @Override
    public int read() {
        return hasByte() ? buffer[position++] & 0xff : -1;
    }

    @Override
    public int read(byte[] target, int offset, int length) {
        if (!hasByte()) {
            return -1;
        }
        int count = Math.min(length, buffer.length - position);
        System.arraycopy(buffer, position, target, offset, count);
        position += count;
        return count;
    }

    private boolean hasByte() {
        if (position == buffer.length && nextLine < lines.size()) {
            loadNextLine();
        }
        return position < buffer.length;
    }

    private void loadNextLine() {
        beforeLine.accept(nextLine);
        buffer = (lines.get(nextLine) + "\n").getBytes(StandardCharsets.UTF_8);
        position = 0;
        nextLine++;
    }
}
