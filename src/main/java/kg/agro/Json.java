package kg.agro;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Json {
    private Json() {
    }

    record Raw(String json) {
    }

    static Raw raw(String json) {
        return new Raw(json);
    }

    static String object(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("JSON object requires key/value pairs");
        }

        StringBuilder out = new StringBuilder("{");
        for (int i = 0; i < pairs.length; i += 2) {
            if (i > 0) {
                out.append(',');
            }
            out.append(quote(String.valueOf(pairs[i])));
            out.append(':');
            out.append(value(pairs[i + 1]));
        }
        return out.append('}').toString();
    }

    static String array(Collection<String> jsonItems) {
        return "[" + String.join(",", jsonItems) + "]";
    }

    static String value(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Raw raw) {
            return raw.json();
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Collection<?> values) {
            List<String> items = new ArrayList<>();
            for (Object item : values) {
                items.add(value(item));
            }
            return array(items);
        }
        return quote(String.valueOf(value));
    }

    static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.append('"').toString();
    }

    static Map<String, String> parseObject(String body) {
        Parser parser = new Parser(body);
        return parser.parseObject();
    }

    private static final class Parser {
        private final String body;
        private int pos;

        private Parser(String body) {
            this.body = body == null ? "" : body.trim();
        }

        private Map<String, String> parseObject() {
            Map<String, String> values = new LinkedHashMap<>();
            skipWhitespace();
            expect('{');
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return values;
            }

            while (pos < body.length()) {
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                String value = parseValue();
                values.put(key, value);
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    skipWhitespace();
                    continue;
                }
                expect('}');
                return values;
            }
            throw new IllegalArgumentException("Invalid JSON object");
        }

        private String parseValue() {
            if (peek('"')) {
                return parseString();
            }
            int start = pos;
            while (pos < body.length()) {
                char c = body.charAt(pos);
                if (c == ',' || c == '}') {
                    break;
                }
                pos++;
            }
            return body.substring(start, pos).trim();
        }

        private String parseString() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (pos < body.length()) {
                char c = body.charAt(pos++);
                if (c == '"') {
                    return out.toString();
                }
                if (c == '\\') {
                    if (pos >= body.length()) {
                        throw new IllegalArgumentException("Invalid JSON escape");
                    }
                    char escaped = body.charAt(pos++);
                    switch (escaped) {
                        case '"', '\\', '/' -> out.append(escaped);
                        case 'b' -> out.append('\b');
                        case 'f' -> out.append('\f');
                        case 'n' -> out.append('\n');
                        case 'r' -> out.append('\r');
                        case 't' -> out.append('\t');
                        case 'u' -> out.append(parseUnicode());
                        default -> throw new IllegalArgumentException("Invalid JSON escape");
                    }
                } else {
                    out.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string");
        }

        private char parseUnicode() {
            if (pos + 4 > body.length()) {
                throw new IllegalArgumentException("Invalid unicode escape");
            }
            String hex = body.substring(pos, pos + 4);
            pos += 4;
            return (char) Integer.parseInt(hex, 16);
        }

        private void expect(char expected) {
            skipWhitespace();
            if (pos >= body.length() || body.charAt(pos) != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "'");
            }
            pos++;
        }

        private boolean peek(char expected) {
            return pos < body.length() && body.charAt(pos) == expected;
        }

        private void skipWhitespace() {
            while (pos < body.length() && Character.isWhitespace(body.charAt(pos))) {
                pos++;
            }
        }
    }
}
