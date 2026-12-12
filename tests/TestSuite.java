package ru.mirea.homework22;


public final class TestSuite {
    private int checks;

    public static void main(String[] args) throws Exception {
        new TestSuite().run();
    }

    private void run() throws Exception {
        checkLiterals();
        System.out.println("Пройдено проверок: " + checks);
    }

    private void checkLiterals() {
        expectJson("1", "1");
        expectJson("123456789012345678901234567890", "123456789012345678901234567890");
        expectJson("{}", "{}");
        expectJson("{Z_a7 => 42, nested => {B => 19}}", "{\"Z_a7\":42,\"nested\":{\"B\":19}}");
        expectJson("// строка\r\n{a => 1, (comment\nмного строк\n)b => 2}", "{\"a\":1,\"b\":2}");
        expectJson("{ \n (comment) a => 1 // конец строки\n }", "{\"a\":1}");
        expectError("0", "строка 1, столбец 1");
        expectError("{a => }", "строка 1, столбец 7");
        expectError("{a => 1, a => 2}", "повторяющийся ключ");
    }

    private void expectJson(String input, String expected) {
        String actual = new Translator().translate(input);
        check(actual.equals(expected), expected + " != " + actual);
    }

    private void expectError(String input, String message) {
        try {
            new Translator().translate(input);
            throw new AssertionError("Ожидалась ошибка для " + input);
        } catch (ConfigError error) {
            check(error.getMessage().contains(message), error.getMessage());
        }
    }

    private void check(boolean condition, String details) {
        if (!condition) throw new AssertionError(details);
        checks++;
    }
}
