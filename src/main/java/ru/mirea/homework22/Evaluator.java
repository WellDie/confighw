package ru.mirea.homework22;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;

final class Evaluator extends ConfigBaseVisitor<Value> {
    Value evaluate(ConfigParser.ProgramContext program) {
        return visit(program.value());
    }

    @Override
    public Value visitNumber(ConfigParser.NumberContext context) {
        return new Value.IntegerValue(new BigInteger(context.NUMBER().getText()));
    }

    @Override
    public Value visitObject(ConfigParser.ObjectContext context) {
        Map<String, Value> fields = new LinkedHashMap<>();
        for (var entry : context.dictionary().entry()) {
            String name = entry.name().getText();
            if (fields.containsKey(name)) {
                throw new ConfigError(entry.getStart(), "повторяющийся ключ — " + name);
            }
            fields.put(name, visit(entry.value()));
        }
        return new Value.ObjectValue(fields);
    }
}
