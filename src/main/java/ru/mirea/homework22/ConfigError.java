package ru.mirea.homework22;

import org.antlr.v4.runtime.Token;

final class ConfigError extends RuntimeException {
    ConfigError(String message) {
        super(message);
    }

    ConfigError(Token token, String message) {
        this(token.getLine(), token.getCharPositionInLine(), message);
    }

    ConfigError(int line, int column, String message) {
        super("строка " + line + ", столбец " + (column + 1) + " — " + message);
    }
}
