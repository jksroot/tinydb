package com.tinydb;

import java.util.Map;
import java.util.function.Consumer;

public final class Operations {
    private Operations() {}

    public static Consumer<Map<String, Object>> delete(String field) {
        return doc -> doc.remove(field);
    }

    public static Consumer<Map<String, Object>> add(String field, Number n) {
        return doc -> {
            Object value = doc.get(field);
            if (value instanceof Integer i) {
                doc.put(field, i + n.intValue());
            } else if (value instanceof Long l) {
                doc.put(field, l + n.longValue());
            } else if (value instanceof Double d) {
                doc.put(field, d + n.doubleValue());
            } else if (value instanceof Float f) {
                doc.put(field, f + n.floatValue());
            } else {
                throw new IllegalArgumentException("Field " + field + " is not numeric");
            }
        };
    }

    public static Consumer<Map<String, Object>> subtract(String field, Number n) {
        return doc -> {
            Object value = doc.get(field);
            if (value instanceof Integer i) {
                doc.put(field, i - n.intValue());
            } else if (value instanceof Long l) {
                doc.put(field, l - n.longValue());
            } else if (value instanceof Double d) {
                doc.put(field, d - n.doubleValue());
            } else if (value instanceof Float f) {
                doc.put(field, f - n.floatValue());
            } else {
                throw new IllegalArgumentException("Field " + field + " is not numeric");
            }
        };
    }

    public static Consumer<Map<String, Object>> set(String field, Object val) {
        return doc -> doc.put(field, val);
    }

    public static Consumer<Map<String, Object>> increment(String field) {
        return add(field, 1);
    }

    public static Consumer<Map<String, Object>> decrement(String field) {
        return subtract(field, 1);
    }
}
