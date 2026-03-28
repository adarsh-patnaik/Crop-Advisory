package com.cropadvisory.util.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleJsonParser {
    private String text;
    private int index;

    public Object parse(String json) {
        this.text = json;
        this.index = 0;
        skipWhitespace();
        Object value = parseValue();
        skipWhitespace();
        if (index != text.length()) {
            throw error("Unexpected trailing content");
        }
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        if (index >= text.length()) {
            throw error("Unexpected end of input");
        }

        char current = text.charAt(index);
        return switch (current) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseLiteral("true", Boolean.TRUE);
            case 'f' -> parseLiteral("false", Boolean.FALSE);
            case 'n' -> parseLiteral("null", null);
            default -> {
                if (current == '-' || Character.isDigit(current)) {
                    yield parseNumber();
                }
                throw error("Unexpected character '" + current + "'");
            }
        };
    }

    private Map<String, Object> parseObject() {
        expect('{');
        skipWhitespace();
        Map<String, Object> result = new LinkedHashMap<>();
        if (peek('}')) {
            expect('}');
            return result;
        }

        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            result.put(key, parseValue());
            skipWhitespace();
            if (peek('}')) {
                expect('}');
                return result;
            }
            expect(',');
        }
    }

    private List<Object> parseArray() {
        expect('[');
        skipWhitespace();
        List<Object> result = new ArrayList<>();
        if (peek(']')) {
            expect(']');
            return result;
        }

        while (true) {
            result.add(parseValue());
            skipWhitespace();
            if (peek(']')) {
                expect(']');
                return result;
            }
            expect(',');
        }
    }

    private String parseString() {
        expect('"');
        StringBuilder builder = new StringBuilder();

        while (index < text.length()) {
            char current = text.charAt(index++);
            if (current == '"') {
                return builder.toString();
            }
            if (current == '\\') {
                if (index >= text.length()) {
                    throw error("Unterminated escape sequence");
                }
                char escaped = text.charAt(index++);
                switch (escaped) {
                    case '"', '\\', '/' -> builder.append(escaped);
                    case 'b' -> builder.append('\b');
                    case 'f' -> builder.append('\f');
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case 't' -> builder.append('\t');
                    case 'u' -> builder.append(parseUnicodeEscape());
                    default -> throw error("Invalid escape character '\\" + escaped + "'");
                }
            } else {
                builder.append(current);
            }
        }

        throw error("Unterminated string literal");
    }

    private Character parseUnicodeEscape() {
        if (index + 4 > text.length()) {
            throw error("Invalid unicode escape");
        }
        String hex = text.substring(index, index + 4);
        index += 4;
        try {
            return (char) Integer.parseInt(hex, 16);
        } catch (NumberFormatException exception) {
            throw error("Invalid unicode escape");
        }
    }

    private Object parseLiteral(String literal, Object value) {
        if (text.startsWith(literal, index)) {
            index += literal.length();
            return value;
        }
        throw error("Expected literal " + literal);
    }

    private Number parseNumber() {
        int start = index;
        if (text.charAt(index) == '-') {
            index++;
        }
        consumeDigits();
        if (peek('.')) {
            index++;
            consumeDigits();
        }
        if (peek('e') || peek('E')) {
            index++;
            if (peek('+') || peek('-')) {
                index++;
            }
            consumeDigits();
        }

        String numberText = text.substring(start, index);
        try {
            if (numberText.contains(".") || numberText.contains("e") || numberText.contains("E")) {
                return Double.parseDouble(numberText);
            }
            return Long.parseLong(numberText);
        } catch (NumberFormatException exception) {
            throw error("Invalid number");
        }
    }

    private void consumeDigits() {
        int start = index;
        while (index < text.length() && Character.isDigit(text.charAt(index))) {
            index++;
        }
        if (start == index) {
            throw error("Expected digit");
        }
    }

    private void expect(char expected) {
        if (index >= text.length() || text.charAt(index) != expected) {
            throw error("Expected '" + expected + "'");
        }
        index++;
    }

    private boolean peek(char expected) {
        return index < text.length() && text.charAt(index) == expected;
    }

    private void skipWhitespace() {
        while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
    }

    private JsonParseException error(String message) {
        return new JsonParseException(message + " at position " + index);
    }
}
