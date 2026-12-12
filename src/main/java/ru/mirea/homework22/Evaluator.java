package ru.mirea.homework22;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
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

    @Override
    public Value visitComputation(ConfigParser.ComputationContext context) {
        return visit(context.expression());
    }

    @Override
    public Value visitBinaryExpression(ConfigParser.BinaryExpressionContext context) {
        BigInteger left = numberOf(context.value().get(0));
        BigInteger right = numberOf(context.value().get(1));
        BigInteger result = switch (context.arithmetic().getText()) {
            case "+" -> left.add(right);
            case "-" -> left.subtract(right);
            case "*" -> left.multiply(right);
            default -> throw new IllegalStateException("Неизвестная операция");
        };
        return new Value.IntegerValue(result);
    }

    @Override
    public Value visitMinimumExpression(ConfigParser.MinimumExpressionContext context) {
        List<ConfigParser.ValueContext> operands = context.value();
        BigInteger minimum = numberOf(operands.get(0));
        for (var operand : operands.subList(1, operands.size())) {
            minimum = minimum.min(numberOf(operand));
        }
        return new Value.IntegerValue(minimum);
    }

    private BigInteger numberOf(ConfigParser.ValueContext context) {
        if (visit(context) instanceof Value.IntegerValue number) return number.number();
        throw new ConfigError(context.getStart(), "операнд должен быть числом");
    }
}
