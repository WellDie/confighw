package ru.mirea.homework22;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

final class Translator {
    String translate(String source) {
        var lexer = new ConfigLexer(CharStreams.fromString(normalize(source)));
        var errorListener = new ErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        var parser = new ConfigParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);

        Value value = new Evaluator().evaluate(parser.program());
        var json = new StringBuilder();
        value.appendJson(json);
        return json.toString();
    }

    private static String normalize(String source) {
        String text = source.startsWith("\uFEFF") ? source.substring(1) : source;
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    private static final class ErrorListener extends BaseErrorListener {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object symbol, int line, int column,
                                String message, RecognitionException exception) {
            if (symbol instanceof Token token) {
                String description = token.getType() == Token.EOF
                        ? "неожиданный конец файла"
                        : "неожиданная лексема «" + token.getText() + "»";
                throw new ConfigError(line, column, description);
            }
            throw new ConfigError(line, column,
                    "недопустимый символ или незакрытый " + "комментарий");
        }
    }
}
