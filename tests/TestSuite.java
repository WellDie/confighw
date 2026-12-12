package ru.mirea.homework22;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class TestSuite {
    private static final int ERROR_EXIT = 2;
    private int checks;

    public static void main(String[] args) throws Exception {
        new TestSuite().run();
    }

    private void run() throws Exception {
        checkLiterals();
        checkConstants();
        checkExpressions();
        checkErrors();
        checkCli();
        System.out.println("Пройдено проверок: " + checks);
    }

    private void checkLiterals() {
        expectJson("1", "1");
        expectJson("123456789012345678901234567890", "123456789012345678901234567890");
        expectJson("{}", "{}");
        expectJson("\uFEFF{x=>12}", "{\"x\":12}");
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

    private void checkErrors() {
        expectError("", "неожиданный конец");
        expectError("01", "недопустимый символ");
        expectError("{_bad => 1}", "недопустимый символ");
        expectError("{a => 1,}", "неожиданная лексема");
        expectError("{a => 1 b => 2}", "неожиданная лексема");
        expectError("1 2", "неожиданная лексема");
        expectError("(comment\nнезакрытый\n{a => 1}", "строка 1, столбец 1");
        expectError("|+ 1|", "строка 1");
        expectError("|min 1|", "строка 1");
        expectError("|* 1 2", "неожиданный конец");
        expectError("{a => \n0}", "строка 2, столбец 1");
        expectError("{a => \r0}", "строка 2, столбец 1");
        expectError("{a => \uFEFF1}", "недопустимый символ");
        expectError("{a => absent}", "неизвестная константа");
        expectError("9 // конец\n)", "строка 2, столбец 1");
    }

    private void checkCli() throws Exception {
        var path = Files.createTempFile("вход файла ", ".cfg");
        try {
            Files.writeString(path, "let used = 3\n{result => |* used 7|}");
            var result = cli("--input", path.toString());
            check(result.status() == 0, "CLI завершился с ошибкой");
            check(result.out().strip().equals("{\"result\":21}"), result.out());
            check(result.err().isEmpty(), result.err());

            Files.writeString(path, "{result => 0}");
            var syntax = cli("-i", path.toString());
            check(syntax.status() == ERROR_EXIT, "Код при ошибке синтаксиса");
            check(syntax.out().isEmpty(), "Диагностика в stdout");
            check(syntax.err().contains("строка 1"), syntax.err());

            var missing = cli("-i", path.resolve("absent").toString());
            check(missing.status() == ERROR_EXIT && missing.out().isEmpty(), "Ошибка чтения файла");
            check(cli("--input").status() == ERROR_EXIT, "Пропущено имя файла");
            check(cli("--unknown", path.toString()).status() == ERROR_EXIT,
                    "Не обнаружен неизвестный ключ");
            check(cli("--help").out().contains("--input"), "Справка отсутствует");
        } finally {
            Files.delete(path);
        }
    }

    private CliResult cli(String... args) {
        var out = new ByteArrayOutputStream();
        var err = new ByteArrayOutputStream();
        try (var stdout = new PrintStream(out, true, StandardCharsets.UTF_8);
             var stderr = new PrintStream(err, true, StandardCharsets.UTF_8)) {
            int status = Main.run(args, stdout, stderr);
            return new CliResult(status, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
        }
    }

    private record CliResult(int status, String out, String err) {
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
