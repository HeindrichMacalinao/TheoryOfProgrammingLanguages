import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.StringTokenizer;

/**
 * Demonstrates the three compiler front-end phases on simple declarations
 * such as:  int x = 5;   String s = "hi";   double d = 3.14;
 *
 * Phase 1 - Lexical Analysis : splits input into tokens (StringTokenizer) and tags each one.
 * Phase 2 - Syntax Analysis  : checks the ORDER of token tags. Ignores type meaning.
 * Phase 3 - Semantic Analysis: checks the assigned value matches the declared data type.
 *
 * No regex is used anywhere.
 */
public class CompilerPhasesStringTokenizer {

    // ---------- Token definitions ----------
    enum TokenType { DATA_TYPE, ID, ASSIGNMENT_OPERATOR, DELIMITER, VALUE, UNKNOWN }

    enum ValueKind { INTEGER, DECIMAL, STRING, CHAR, BOOLEAN, NONE }

    static class Token {
        final TokenType type;
        final String text;
        final ValueKind kind; // only meaningful for VALUE tokens

        Token(TokenType type, String text, ValueKind kind) {
            this.type = type;
            this.text = text;
            this.kind = kind;
        }

        String tag() {
            return "<" + type.name().toLowerCase() + ">";
        }
    }

    // ---------- Character helpers (no regex) ----------
    static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    static boolean isDataTypeKeyword(String w) {
        return w.equals("int") || w.equals("double") || w.equals("String")
                || w.equals("boolean") || w.equals("char");
    }

    static boolean isWhitespaceToken(String t) {
        if (t.length() != 1) return false;
        char c = t.charAt(0);
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    /** Identifier: starts with a letter/underscore, followed by letters/digits/underscores. */
    static boolean isIdentifier(String w) {
        if (w.isEmpty() || !isLetter(w.charAt(0))) return false;
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i);
            if (!isLetter(c) && !isDigit(c)) return false;
        }
        return true;
    }

    /** Returns INTEGER, DECIMAL, or NONE if the text is not a number. */
    static ValueKind numberKind(String w) {
        int start = (!w.isEmpty() && w.charAt(0) == '-') ? 1 : 0;
        int digits = 0;
        int dots = 0;
        for (int i = start; i < w.length(); i++) {
            char c = w.charAt(i);
            if (isDigit(c)) digits++;
            else if (c == '.') dots++;
            else return ValueKind.NONE;
        }
        if (digits == 0 || dots > 1) return ValueKind.NONE;
        return (dots == 0) ? ValueKind.INTEGER : ValueKind.DECIMAL;
    }

    // ---------- Phase 1: Lexical Analysis ----------
    /** Tags a single word (a piece produced by the StringTokenizer). */
    static Token classify(String w) {
        if (isDataTypeKeyword(w)) {
            return new Token(TokenType.DATA_TYPE, w, ValueKind.NONE);
        }
        if (w.equals("true") || w.equals("false")) {
            return new Token(TokenType.VALUE, w, ValueKind.BOOLEAN);
        }
        if (w.length() >= 2 && w.charAt(0) == '"' && w.charAt(w.length() - 1) == '"') {
            return new Token(TokenType.VALUE, w, ValueKind.STRING);
        }
        if (w.length() == 3 && w.charAt(0) == '\'' && w.charAt(2) == '\'') {
            return new Token(TokenType.VALUE, w, ValueKind.CHAR);
        }
        ValueKind num = numberKind(w);
        if (num != ValueKind.NONE) {
            return new Token(TokenType.VALUE, w, num);
        }
        if (isIdentifier(w)) {
            return new Token(TokenType.ID, w, ValueKind.NONE);
        }
        return new Token(TokenType.UNKNOWN, w, ValueKind.NONE);
    }

    static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();

        // Delimiters: whitespace, '=' and ';'.
        // returnDelims = true so '=' and ';' come back as their own tokens.
        StringTokenizer st = new StringTokenizer(input, " \t\n\r=;", true);

        while (st.hasMoreTokens()) {
            String t = st.nextToken();

            if (isWhitespaceToken(t)) {
                continue; // skip spaces
            }
            if (t.equals("=")) {
                tokens.add(new Token(TokenType.ASSIGNMENT_OPERATOR, "=", ValueKind.NONE));
                continue;
            }
            if (t.equals(";")) {
                tokens.add(new Token(TokenType.DELIMITER, ";", ValueKind.NONE));
                continue;
            }

            // A quoted literal may contain spaces, '=' or ';', which the tokenizer
            // splits apart. Glue the pieces back together until the closing quote.
            char first = t.charAt(0);
            if (first == '"' || first == '\'') {
                StringBuilder sb = new StringBuilder(t);
                while (!(sb.length() >= 2 && sb.charAt(sb.length() - 1) == first) && st.hasMoreTokens()) {
                    sb.append(st.nextToken());
                }
                boolean closed = sb.length() >= 2 && sb.charAt(sb.length() - 1) == first;
                tokens.add(closed ? classify(sb.toString())
                        : new Token(TokenType.UNKNOWN, sb.toString(), ValueKind.NONE));
                continue;
            }

            tokens.add(classify(t));
        }
        return tokens;
    }

    // ---------- Phase 2: Syntax Analysis ----------
    // Valid grammar:  DATA_TYPE  ID  ASSIGNMENT_OPERATOR  VALUE  DELIMITER
    static final TokenType[] GRAMMAR = {
            TokenType.DATA_TYPE, TokenType.ID, TokenType.ASSIGNMENT_OPERATOR,
            TokenType.VALUE, TokenType.DELIMITER
    };

    /** Returns null if valid, otherwise a message explaining the first problem. */
    static String checkSyntax(List<Token> tokens) {
        for (int i = 0; i < GRAMMAR.length; i++) {
            if (i >= tokens.size()) {
                return "Expected " + tagOf(GRAMMAR[i]) + " at position " + (i + 1)
                        + " but the input ended.";
            }
            if (tokens.get(i).type != GRAMMAR[i]) {
                return "Expected " + tagOf(GRAMMAR[i]) + " at position " + (i + 1)
                        + " but found " + tokens.get(i).tag() + " ('" + tokens.get(i).text + "').";
            }
        }
        if (tokens.size() > GRAMMAR.length) {
            return "Unexpected extra token " + tokens.get(GRAMMAR.length).tag()
                    + " ('" + tokens.get(GRAMMAR.length).text + "') after the delimiter.";
        }
        return null;
    }

    static String tagOf(TokenType t) {
        return "<" + t.name().toLowerCase() + ">";
    }

    // ---------- Phase 3: Semantic Analysis ----------
    /** Returns null if valid, otherwise a message explaining the mismatch. */
    static String checkSemantics(List<Token> tokens) {
        String declared = tokens.get(0).text;
        ValueKind kind = tokens.get(3).kind;

        boolean ok;
        switch (declared) {
            case "int":
                ok = (kind == ValueKind.INTEGER);
                break;
            case "double":
                ok = (kind == ValueKind.INTEGER || kind == ValueKind.DECIMAL);
                break;
            case "String":
                ok = (kind == ValueKind.STRING);
                break;
            case "char":
                ok = (kind == ValueKind.CHAR);
                break;
            case "boolean":
                ok = (kind == ValueKind.BOOLEAN);
                break;
            default:
                ok = false;
        }

        if (ok) return null;
        return describe(kind) + " cannot be assigned to a" + (declared.equals("int") ? "n " : " ") + declared + ".";
    }

    static String describe(ValueKind kind) {
        switch (kind) {
            case INTEGER: return "An integer";
            case DECIMAL: return "A decimal number";
            case STRING:  return "A String";
            case CHAR:    return "A char";
            case BOOLEAN: return "A boolean";
            default:      return "This value";
        }
    }

    // ---------- Main driver ----------
    static void analyze(String input) {
        System.out.println();

        // Phase 1
        System.out.println("Phase 1 - Lexical Analysis");
        List<Token> tokens = tokenize(input);
        StringBuilder tagLine = new StringBuilder();
        boolean lexicalError = false;
        for (Token t : tokens) {
            tagLine.append(t.tag()).append(' ');
            if (t.type == TokenType.UNKNOWN) lexicalError = true;
        }
        System.out.println("  Tokens: " + (tokens.isEmpty() ? "(none)" : tagLine.toString().trim()));
        for (Token t : tokens) {
            System.out.println("    '" + t.text + "' -> " + t.tag());
        }
        if (lexicalError) {
            System.out.println("  Result: Lexically Invalid (unrecognised token found).");
            return;
        }
        System.out.println("  Result: Lexically Valid.");

        // Phase 2
        System.out.println("Phase 2 - Syntax Analysis");
        String syntaxError = checkSyntax(tokens);
        if (syntaxError != null) {
            System.out.println("  Result: Sequence Invalid. " + syntaxError);
            return;
        }
        System.out.println("  Result: Sequence Valid (order is right).");

        // Phase 3
        System.out.println("Phase 3 - Semantic Analysis");
        String semanticError = checkSemantics(tokens);
        if (semanticError != null) {
            System.out.println("  Result: Semantically Invalid. " + semanticError);
            return;
        }
        System.out.println("  Result: Semantically Valid (value matches the declared type).");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Compiler Phases Demo ===");
        System.out.println("Enter a declaration such as:  int x = 5;   or   int x = \"hi\";");
        System.out.println("Supported types: int, double, String, boolean, char. Type 'exit' to quit.");

        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine();
            if (line.trim().equals("exit")) break;
            analyze(line);
        }
        System.out.println("Goodbye!");
        scanner.close();
    }
}
