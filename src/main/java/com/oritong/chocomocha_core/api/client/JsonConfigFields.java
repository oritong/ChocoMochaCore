package com.oritong.chocomocha_core.api.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure-Java reflection, formatting, and parsing helpers backing {@link JsonConfigScreen}.
 * Contains no Minecraft client references so it remains server-safe and unit-testable.
 */
final class JsonConfigFields {
    private JsonConfigFields() {
    }

    enum FieldKind {
        BOOLEAN,
        INT,
        LONG,
        FLOAT,
        DOUBLE,
        STRING,
        ENUM,
        STRING_LIST
    }

    record FieldDescriptor(Field field, String name, FieldKind kind, Class<?> type) {
        Object read(Object instance) {
            try {
                return field.get(instance);
            } catch (IllegalAccessException ex) {
                throw new IllegalStateException("Unable to read config field '" + name + "'", ex);
            }
        }

        void write(Object instance, Object value) {
            try {
                field.set(instance, value);
            } catch (IllegalAccessException ex) {
                throw new IllegalStateException("Unable to write config field '" + name + "'", ex);
            }
        }
    }

    static final class InvalidValueException extends RuntimeException {
        private final boolean integerField;
        private final String rawValue;

        InvalidValueException(boolean integerField, String rawValue) {
            super(rawValue);
            this.integerField = integerField;
            this.rawValue = rawValue;
        }

        boolean isIntegerField() {
            return integerField;
        }

        String rawValue() {
            return rawValue;
        }
    }

    static List<FieldDescriptor> discover(Class<?> configClass) {
        List<FieldDescriptor> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        List<Class<?>> hierarchy = new ArrayList<>();
        for (Class<?> current = configClass; current != null && current != Object.class; current = current.getSuperclass()) {
            hierarchy.add(current);
        }
        for (int i = hierarchy.size() - 1; i >= 0; i--) {
            for (Field field : hierarchy.get(i).getDeclaredFields()) {
                int mods = field.getModifiers();
                if (!Modifier.isPublic(mods)
                    || Modifier.isStatic(mods)
                    || Modifier.isTransient(mods)
                    || Modifier.isFinal(mods)) {
                    continue;
                }
                if (field.isSynthetic() || !seen.add(field.getName())) {
                    continue;
                }
                FieldKind kind = classify(field);
                if (kind == null) {
                    continue;
                }
                result.add(new FieldDescriptor(field, field.getName(), kind, field.getType()));
            }
        }
        return result;
    }

    static FieldKind classify(Field field) {
        Class<?> type = field.getType();
        if (type == boolean.class || type == Boolean.class) {
            return FieldKind.BOOLEAN;
        }
        if (type == int.class || type == Integer.class) {
            return FieldKind.INT;
        }
        if (type == long.class || type == Long.class) {
            return FieldKind.LONG;
        }
        if (type == float.class || type == Float.class) {
            return FieldKind.FLOAT;
        }
        if (type == double.class || type == Double.class) {
            return FieldKind.DOUBLE;
        }
        if (type == String.class) {
            return FieldKind.STRING;
        }
        if (type.isEnum()) {
            return FieldKind.ENUM;
        }
        if (List.class.isAssignableFrom(type) && isStringListType(field.getGenericType())) {
            return FieldKind.STRING_LIST;
        }
        return null;
    }

    private static boolean isStringListType(Type genericType) {
        if (genericType instanceof ParameterizedType parameterized) {
            Type[] args = parameterized.getActualTypeArguments();
            return args.length == 1 && args[0] == String.class;
        }
        return false;
    }

    static String formatFieldName(String fieldName) {
        if (fieldName == null || fieldName.isBlank()) {
            return "";
        }
        List<String> words = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int len = fieldName.length();

        for (int i = 0; i < len; i++) {
            char c = fieldName.charAt(i);
            if (c == '_' || c == '-' || Character.isWhitespace(c)) {
                flushWord(words, current);
                continue;
            }
            if (current.length() > 0) {
                char prev = current.charAt(current.length() - 1);
                boolean hasNext = i + 1 < len;
                char next = hasNext ? fieldName.charAt(i + 1) : '\0';

                boolean boundary =
                    (Character.isLowerCase(prev) && Character.isUpperCase(c))
                        || (Character.isUpperCase(prev) && Character.isUpperCase(c) && hasNext && Character.isLowerCase(next))
                        || (Character.isLetter(prev) && Character.isDigit(c))
                        || (Character.isDigit(prev) && Character.isUpperCase(c));

                if (boundary) {
                    flushWord(words, current);
                }
            }
            current.append(c);
        }
        flushWord(words, current);

        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                formatted.append(' ');
            }
            formatted.append(capitalizeWord(words.get(i)));
        }
        return formatted.toString();
    }

    private static void flushWord(List<String> words, StringBuilder current) {
        if (current.length() > 0) {
            words.add(current.toString());
            current.setLength(0);
        }
    }

    private static String capitalizeWord(String word) {
        if (word.isEmpty()) {
            return word;
        }
        if (word.length() > 1 && isAllUpperOrDigit(word)) {
            return word;
        }
        if (Character.isDigit(word.charAt(0))) {
            return word;
        }
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }

    private static boolean isAllUpperOrDigit(String word) {
        boolean hasLetter = false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
                if (!Character.isUpperCase(c)) {
                    return false;
                }
            }
        }
        return hasLetter;
    }

    static String formatList(Object rawValue) {
        if (!(rawValue instanceof List<?> list) || list.isEmpty()) {
            return "";
        }
        List<String> items = new ArrayList<>(list.size());
        for (Object item : list) {
            if (item != null) {
                String trimmed = item.toString().trim();
                if (!trimmed.isEmpty()) {
                    items.add(trimmed);
                }
            }
        }
        return String.join(", ", items);
    }

    static List<String> parseList(String raw) {
        List<String> items = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return items;
        }
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                items.add(trimmed);
            }
        }
        return items;
    }

    static List<String> parseMultilineList(String raw) {
        List<String> items = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return items;
        }
        for (String line : raw.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                items.add(trimmed);
            }
        }
        return items;
    }

    static Object parseNumeric(FieldKind kind, String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        try {
            return switch (kind) {
                case INT -> Integer.parseInt(trimmed);
                case LONG -> Long.parseLong(trimmed);
                case FLOAT -> {
                    float value = Float.parseFloat(trimmed);
                    if (!Float.isFinite(value)) {
                        throw new InvalidValueException(false, trimmed);
                    }
                    yield value;
                }
                case DOUBLE -> {
                    double value = Double.parseDouble(trimmed);
                    if (!Double.isFinite(value)) {
                        throw new InvalidValueException(false, trimmed);
                    }
                    yield value;
                }
                default -> throw new IllegalArgumentException("Not a numeric field kind: " + kind);
            };
        } catch (NumberFormatException ex) {
            boolean isInt = kind == FieldKind.INT || kind == FieldKind.LONG;
            throw new InvalidValueException(isInt, trimmed);
        }
    }

    static Enum<?> cycleEnum(Enum<?> current, Class<?> enumType) {
        Object[] constants = enumType.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return current;
        }
        if (current == null) {
            return (Enum<?>) constants[0];
        }
        int next = (current.ordinal() + 1) % constants.length;
        return (Enum<?>) constants[next];
    }

    static String formatNumeric(Object rawValue) {
        return rawValue == null ? "" : String.valueOf(rawValue);
    }

    static boolean asBoolean(Object rawValue) {
        return Boolean.TRUE.equals(rawValue);
    }

    static Enum<?> asEnum(Object rawValue, Class<?> enumType) {
        if (rawValue instanceof Enum<?> e) {
            return e;
        }
        Object[] constants = enumType.getEnumConstants();
        return (constants != null && constants.length > 0) ? (Enum<?>) constants[0] : null;
    }
}
