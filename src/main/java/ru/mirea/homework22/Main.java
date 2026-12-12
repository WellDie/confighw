package ru.mirea.homework22;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Main {
    private static final int SUCCESS = 0;
    private static final int ERROR = 2;
    private static final int HELP_ARGUMENT_COUNT = 1;
    private static final int INPUT_ARGUMENT_COUNT = 2;

    private Main() {
    }

    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != SUCCESS) System.exit(status);
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == HELP_ARGUMENT_COUNT && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
            out.println("Использование: run --input ПУТЬ");
            return SUCCESS;
        }
        try {
            Path input = inputPath(args);
            String text = Files.readString(input, StandardCharsets.UTF_8);
            out.println(new Translator().translate(text));
            return SUCCESS;
        } catch (IllegalArgumentException | ConfigError | IOException exception) {
            err.println("Ошибка: " + exception.getMessage());
            return ERROR;
        } catch (StackOverflowError error) {
            err.println("Ошибка: слишком глубокая вложенность.");
            return ERROR;
        }
    }

    private static Path inputPath(String[] args) {
        if (args.length != INPUT_ARGUMENT_COUNT || !isInputKey(args[0]) || args[1].isBlank()) {
            throw new IllegalArgumentException(
                    "Укажите входной файл через --input ПУТЬ или -i ПУТЬ.");
        }
        return Path.of(args[1]);
    }

    private static boolean isInputKey(String flag) {
        return flag.equals("--input") || flag.equals("-i");
    }
}
