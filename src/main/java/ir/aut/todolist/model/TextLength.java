package ir.aut.todolist.model;

final class TextLength {
    private TextLength() {
    }

    static int of(String text) {
        return text.codePointCount(0, text.length());
    }

    static boolean isBetween(String text, int min, int max) {
        int length = of(text);
        return length >= min && length <= max;
    }
}
