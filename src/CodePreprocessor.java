
public class CodePreprocessor {
    public enum State {
        NORMAL,
        STRING,
        CHAR,
        TEXT_BLOCK,
        SINGLE_COMMENT,
        MULTI_COMMENT
    }

    public String removeComments(String sourceCode) {
        State state = State.NORMAL;
        StringBuilder result = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < sourceCode.length(); i++) {
            char current = sourceCode.charAt(i);

            switch (state) {
                case NORMAL:
                    // Detect strings, chars and comments
                    if (current == '"' && i + 2 < sourceCode.length()
                            && sourceCode.substring(i, i + 3).equals("\"\"\"")) {
                        state = State.TEXT_BLOCK;
                        result.append("\"\"\"");
                        i += 2;
                    } else if (current == '"') {
                        result.append(current);
                        state = State.STRING;
                    } else if (current == '\'') {
                        result.append(current);
                        state = State.CHAR;
                    } else if (current == '/' && i + 1 < sourceCode.length() && sourceCode.charAt(i + 1) == '/') {
                        state = State.SINGLE_COMMENT;
                        i++; // Skip the second char
                    } else if (current == '/' && i + 1 < sourceCode.length() && sourceCode.charAt(i + 1) == '*') {
                        state = State.MULTI_COMMENT; // Javadoc comments included
                        i++; // Skip *
                    } else {
                        result.append(current);
                    }
                    break;
                case STRING:
                    result.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '"') {
                        state = State.NORMAL;
                        escaped = false;
                    }
                    break;

                case CHAR:
                    // Preserve character contents
                    result.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '\'') {
                        state = State.NORMAL;
                        escaped = false;
                    }
                    break;

                case SINGLE_COMMENT:
                    // Ignore characters until newline
                    if (current == '\n' || current == '\r') {
                        state = State.NORMAL;
                        result.append(current);
                    }
                    break;

                case MULTI_COMMENT:
                    // Ignore characters until */
                    if (current == '*' && i + 1 < sourceCode.length() && sourceCode.charAt(i + 1) == '/') {
                        state = State.NORMAL;
                        i++; // Skip the /
                    }
                    break;
                case TEXT_BLOCK:
                    // Ignore characters until """
                    result.append(current);
                    if (escaped) {
                        escaped = false;
                    } else if (current == '\\') {
                        escaped = true;
                    } else if (current == '"' && i + 2 < sourceCode.length() && sourceCode.charAt(i + 1) == '"'
                            && sourceCode.charAt(i + 2) == '"') {
                        state = State.NORMAL;
                        result.append("\"\"");
                        i += 2;
                        escaped = false;
                    }
                    break;
            }
        }

        return result.toString();
    }

}