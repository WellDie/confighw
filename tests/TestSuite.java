package ru.mirea.homework22;


public final class TestSuite {
    private int checks;

    public static void main(String[] args) throws Exception {
        new TestSuite().run();
    }

    private void run() throws Exception {
        checkLiterals();
        checkConstants();
        checkExpressions();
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

    private void checkConstants() {
        expectJson("let base = 5 {value => base}", "{\"value\":5}");
        expectJson("let base = 7 let copy = base {value => copy}", "{\"value\":7}");
        expectJson("let section = {value => 6} {child => section}", "{\"child\":{\"value\":6}}");
        expectJson("let named = {nested => {value => 3}} named", "{\"nested\":{\"value\":3}}");
        expectJson("let let = 3 {let => let}", "{\"let\":3}");
        expectError("let a = 1 let a = 2 a", "константа уже объявлена");
        expectError("let a = b let b = 1 a", "неизвестная константа");
    }

    private void checkExpressions() {
        expectJson("let base = 4 |+ base 1|", "5");
        expectJson("|- 1 4|", "-3");
        expectJson("|- 2 2|", "0");
        expectJson("|* 8 7|", "56");
        expectJson("|min 8 9 2|", "2");
        expectJson("let a = |* 2 |+ 3 4|| {value => |min a |- 20 3||}", "{\"value\":14}");
        expectJson("let min = 5 {min => |min min |+ 1 2||}", "{\"min\":3}");
        expectJson("let config = {empty => {}, n => |+ 1 2|} config", "{\"empty\":{},\"n\":3}");
        expectError("|+ 1 {}|", "операнд должен быть числом");
        expectError("|min 7 {n => 1}|", "операнд должен быть числом");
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
