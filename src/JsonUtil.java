import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonUtil {
    private JsonUtil() {
    }

    public static String quote(String value) {
        return "\"" + escape(value == null ? "" : value) + "\"";
    }

    public static List<Map<String, String>> parseArrayOfObjects(String json) {
        Parser parser = new Parser(json);
        return parser.parseArray();
    }

    private static String escape(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            switch (current) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> escaped.append(current);
            }
        }
        return escaped.toString();
    }

    private static final class Parser {
        private final String json;
        private int index;

        private Parser(String json) {
            this.json = json == null ? "" : json;
        }

        private List<Map<String, String>> parseArray() {
            List<Map<String, String>> objects = new ArrayList<>();
            skipWhitespace();
            expect('[');
            skipWhitespace();

            if (peek(']')) {
                index++;
                return objects;
            }

            while (index < json.length()) {
                objects.add(parseObject());
                skipWhitespace();
                if (peek(',')) {
                    index++;
                    continue;
                }
                expect(']');
                skipWhitespace();
                if (index != json.length()) {
                    throw error("Unexpected content after JSON array.");
                }
                return objects;
            }

            throw error("JSON array was not closed.");
        }

        private Map<String, String> parseObject() {
            Map<String, String> object = new LinkedHashMap<>();
            skipWhitespace();
            expect('{');
            skipWhitespace();

            if (peek('}')) {
                index++;
                return object;
            }

            while (index < json.length()) {
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                object.put(key, parseValue());
                skipWhitespace();

                if (peek(',')) {
                    index++;
                    skipWhitespace();
                    continue;
                }

                expect('}');
                return object;
            }

            throw error("JSON object was not closed.");
        }

        private String parseValue() {
            skipWhitespace();
            if (peek('"')) {
                return parseString();
            }

            int start = index;
            while (index < json.length()) {
                char current = json.charAt(index);
                if (current == ',' || current == '}' || Character.isWhitespace(current)) {
                    break;
                }
                index++;
            }

            String rawValue = json.substring(start, index).trim();
            if (rawValue.equals("null")) {
                return "";
            }
            if (rawValue.isEmpty()) {
                throw error("Missing JSON value.");
            }
            return rawValue;
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();

            while (index < json.length()) {
                char current = json.charAt(index++);
                if (current == '"') {
                    return value.toString();
                }

                if (current == '\\') {
                    if (index >= json.length()) {
                        throw error("Invalid JSON escape sequence.");
                    }
                    char escape = json.charAt(index++);
                    switch (escape) {
                        case '"' -> value.append('"');
                        case '\\' -> value.append('\\');
                        case '/' -> value.append('/');
                        case 'b' -> value.append('\b');
                        case 'f' -> value.append('\f');
                        case 'n' -> value.append('\n');
                        case 'r' -> value.append('\r');
                        case 't' -> value.append('\t');
                        case 'u' -> value.append(parseUnicodeEscape());
                        default -> throw error("Unsupported JSON escape sequence.");
                    }
                } else {
                    value.append(current);
                }
            }

            throw error("JSON string was not closed.");
        }

        private char parseUnicodeEscape() {
            if (index + 4 > json.length()) {
                throw error("Invalid unicode escape sequence.");
            }
            String code = json.substring(index, index + 4);
            index += 4;
            try {
                return (char) Integer.parseInt(code, 16);
            } catch (NumberFormatException exception) {
                throw error("Invalid unicode escape sequence.");
            }
        }

        private void expect(char expected) {
            skipWhitespace();
            if (index >= json.length() || json.charAt(index) != expected) {
                throw error("Expected '" + expected + "'.");
            }
            index++;
        }

        private boolean peek(char expected) {
            return index < json.length() && json.charAt(index) == expected;
        }

        private void skipWhitespace() {
            while (index < json.length() && Character.isWhitespace(json.charAt(index))) {
                index++;
            }
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " Position: " + index);
        }
    }
}
