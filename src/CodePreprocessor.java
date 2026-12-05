import java.util.*;
import java.util.regex.*;

public class CodePreprocessor {

    private static final Pattern TOKEN_PATTERN =
        Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*|\\d+\\.?\\d*|[^\\s]");

    private static final Set<String> JAVA_KEYWORDS = new HashSet<>(Arrays.asList(
        "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
        "class", "const", "continue", "default", "do", "double", "else", "enum",
        "extends", "final", "finally", "float", "for", "goto", "if", "implements",
        "import", "instanceof", "int", "interface", "long", "native", "new",
        "package", "private", "protected", "public", "return", "short", "static",
        "strictfp", "super", "switch", "synchronized", "this", "throw", "throws",
        "transient", "try", "void", "volatile", "while",
        "true", "false", "null"
    ));

    public List<String> preprocess(String code) {
        String noComments = removeComments(code);
        String cleaned = removeBlankLinesAndExtraSpaces(noComments);
        List<String> tokens = tokenize(cleaned);
        return replaceIdentifiers(tokens);
    }

    public String removeComments(String code) {
        StringBuilder sb = new StringBuilder();
        int i = 0, len = code.length();

        while (i < len) {
            if (code.charAt(i) == '"') {
                int end = findEndOfLiteral(code, i, '"');
                sb.append(code, i, end);
                i = end;
            } else if (code.charAt(i) == '\'') {
                int end = findEndOfLiteral(code, i, '\'');
                sb.append(code, i, end);
                i = end;
            } else if (i + 1 < len && code.charAt(i) == '/' && code.charAt(i + 1) == '/') {
                while (i < len && code.charAt(i) != '\n') i++;
            } else if (i + 1 < len && code.charAt(i) == '/' && code.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < len && !(code.charAt(i) == '*' && code.charAt(i + 1) == '/')) i++;
                i = (i + 1 < len) ? i + 2 : len;
                sb.append(' ');
            } else {
                sb.append(code.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    public String removeBlankLinesAndExtraSpaces(String code) {
        StringBuilder sb = new StringBuilder();
        for (String line : code.split("\\r?\\n")) {
            String trimmed = line.trim().replaceAll("\\s+", " ");
            if (!trimmed.isEmpty()) sb.append(trimmed).append('\n');
        }
        return sb.toString();
    }

    public List<String> tokenize(String code) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(code);
        while (matcher.find()) tokens.add(matcher.group());
        return tokens;
    }

    public List<String> replaceIdentifiers(List<String> tokens) {
        List<String> result = new ArrayList<>(tokens.size());
        for (String token : tokens) {
            boolean isWord = !token.isEmpty() && (Character.isLetter(token.charAt(0)) || token.charAt(0) == '_');
            result.add(isWord && !JAVA_KEYWORDS.contains(token) ? "ID" : token);
        }
        return result;
    }

    private int findEndOfLiteral(String code, int start, char quote) {
        int i = start + 1;
        while (i < code.length()) {
            if (code.charAt(i) == '\\') { i += 2; continue; }
            if (code.charAt(i) == quote) return i + 1;
            i++;
        }
        return code.length();
    }
}
