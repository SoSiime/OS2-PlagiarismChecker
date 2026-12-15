import java.util.*;

public class Tokenizer {
    enum State {
        NORMAL,
        IDENTIFIER,
        NUMBER,
        STRING_LITERAL,
        CHAR_LITERAL,
        TEXT_BLOCK,
    }

    private static final Set<String> JAVA_KEYWORDS = Set.of(
            "abstract", "assert", "boolean", "break", "byte",
            "case", "catch", "char", "class", "const",
            "continue", "default", "do", "double", "else",
            "enum", "extends", "final", "finally", "float",
            "for", "goto", "if", "implements", "import",
            "instanceof", "int", "interface", "long", "native",
            "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super",
            "switch", "synchronized", "this", "throw", "throws",
            "transient", "try", "void", "volatile", "while",
            "true", "false", "null", "var", "yield", "record", "sealed",
            "permits", "non-sealed", "when");

    private static final Set<String> TWO_CHAR_OPERATORS = Set.of(
            "==", "!=", ">=", "<=",
            "++", "--",
            "+=", "-=", "*=", "/=", "%=",
            "&&", "||",
            "&=", "|=", "^=",
            "<<", ">>",
            "->", "::");

    public List<String> Tokenize(String sourceCode) {
        State state = State.NORMAL;
        List<String> result = new ArrayList<>();
        StringBuilder token = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < sourceCode.length(); i++) {
            char current = sourceCode.charAt(i);
            switch (state) {

                case NORMAL:
                    // Check whether the character is:
                    // - Whitespace
                    if (Character.isWhitespace(current)) {
                        continue;
                    }
                    // - Beginning of an identifier
                    else if (Character.isJavaIdentifierStart(current)) {
                        state = State.IDENTIFIER;
                        token.append(current);
                    }
                    // - Beginning of a number
                    else if (Character.isDigit(current)) {
                        state = State.NUMBER;
                        token.append(current);
                    }
                    // - Beginning of a text block
                    else if (current == '"' && i + 2 < sourceCode.length()
                            && sourceCode.substring(i, i + 3).equals("\"\"\"")) {
                        state = State.TEXT_BLOCK;
                        token.append("\"\"\"");
                        i += 2;
                    }
                    // - Beginning of a string
                    else if (current == '"') {
                        state = State.STRING_LITERAL;
                        token.append(current);
                    }
                    // - Beginning of a character literal
                    else if (current == '\'') {
                        state = State.CHAR_LITERAL;
                        token.append(current);
                    } else {
                        String symbol = String.valueOf(current);

                        if (i + 1 < sourceCode.length()) {
                            String nextTwo = sourceCode.substring(i, i + 2);

                            if (TWO_CHAR_OPERATORS.contains(nextTwo)) {
                                symbol = nextTwo;
                                i++;
                            }
                        }

                        result.add(symbol);
                    }
                    // - A symbol or operator
                    break;

                case IDENTIFIER:
                    // Continue reading identifier characters
                    if (Character.isJavaIdentifierPart(current)) {
                        token.append(current);
                    } else {
                        String word = token.toString();

                        if (JAVA_KEYWORDS.contains(word)) {
                            result.add(word);
                        } else {
                            result.add("ID");
                        }
                        token.setLength(0);
                        state = State.NORMAL;
                        i--;
                    }
                    break;

                case NUMBER:
                    // Continue reading numeric literal
                    if (Character.isDigit(current)) {
                        token.append(current);
                    } else if (current == '.') {
                        token.append(current);
                    } else {
                        result.add(token.toString());

                        token.setLength(0);
                        state = State.NORMAL;

                        i--;
                    }
                    break;

                case STRING_LITERAL:
                    token.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '"') {
                        result.add(token.toString());
                        token.setLength(0);
                        state = State.NORMAL;
                        escaped = false;
                    }
                    // Read until the closing double quote
                    break;

                case CHAR_LITERAL:
                    token.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '\'') {
                        result.add(token.toString());
                        token.setLength(0);
                        state = State.NORMAL;
                        escaped = false;
                    }
                    // Read until the closing single quote
                    break;

                case TEXT_BLOCK:
                    token.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '"' && i + 2 < sourceCode.length()
                            && sourceCode.substring(i, i + 3).equals("\"\"\"")) {
                        token.append("\"\"");
                        i += 2;
                        result.add(token.toString());
                        token.setLength(0);
                        state = State.NORMAL;
                        escaped = false;
                    }
                    // Read until the closing triple quotes
                    break;
            }
        }
        if (state == State.IDENTIFIER) {
            String word = token.toString();

            if (JAVA_KEYWORDS.contains(word)) {
                result.add(word);
            } else {
                result.add("ID");
            }
        } else if (state == State.NUMBER) {
            result.add(token.toString());
        }

        return result;
    }
}