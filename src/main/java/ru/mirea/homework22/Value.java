package ru.mirea.homework22;

import java.math.BigInteger;
import java.util.Map;

sealed interface Value {
    void appendJson(StringBuilder json);

    record IntegerValue(BigInteger number) implements Value {
        @Override
        public void appendJson(StringBuilder json) {
            json.append(number);
        }
    }

    record ObjectValue(Map<String, Value> entries) implements Value {
        @Override
        public void appendJson(StringBuilder json) {
            json.append('{');
            boolean first = true;
            for (var entry : entries.entrySet()) {
                if (!first) json.append(',');
                json.append('"').append(entry.getKey()).append("\":");
                entry.getValue().appendJson(json);
                first = false;
            }
            json.append('}');
        }
    }
}
