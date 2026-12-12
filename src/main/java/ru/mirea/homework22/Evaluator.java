package ru.mirea.homework22;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;

final class Evaluator extends ConfigBaseVisitor<Value> {
    private final Map<String, Value> constants = new LinkedHashMap<>();

    private void define(ConfigParser.DeclarationContext declaration) {
        String name = declaration.name().getText();
        if (constants.containsKey(name)) {
            throw new ConfigError(declaration.name().getStart(),
                    "константа уже объявлена — " + name);
        }
        constants.put(name, visit(declaration.value()));
    }

    @Override
    public Value visitReference(ConfigParser.ReferenceContext context) {
        String name = context.name().getText();
        Value value = constants.get(name);
        if (value == null) {
            throw new ConfigError(context.getStart(), "неизвестная константа — " + name);
        }
        return value;
    }

    Value evaluate(ConfigParser.ProgramContext program) {
        for (var declaration : program.declaration()) define(declaration);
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
