import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Demonstrates the three compiler front-end phases on simple declarations
 * such as:  int x = 5;   String s = "hi";   double d = 3.14;
 *
 * Phase 1 - Lexical Analysis : splits input into tokens and tags each one. Ignores order.
 * Phase 2 - Syntax Analysis  : checks the ORDER of token tags. Ignores type meaning.
 * Phase 3 - Semantic Analysis: checks the assigned value matches the declared data type.
 *
 * No regex is used anywhere; everything is done with character checks.
 */
public class CompilerPhases {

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

    static boolean isWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    static boolean isDataTypeKeyword(String w) {
        return w.equals("int") || w.equals("double") || w.equals("String")
                || w.equals("boolean") || w.equals("char");
    }

    // ---------- Phase 1: Lexical Analysis ----------
    static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int n = input.length();

        while (i < n) {
            char c = input.charAt(i);

            if (isWhitespace(c)) {
                i++;
            } else if (c == '=') {
                tokens.add(new Token(TokenType.ASSIGNMENT_OPERATOR, "=", ValueKind.NONE));
                i++;
            } else if (c == ';') {
                tokens.add(new Token(TokenType.DELIMITER, ";", ValueKind.NONE));
                i++;
            } else if (c == '"') {
                // String literal: read until closing quote
                int start = i;
                i++;
                while (i < n && input.charAt(i) != '"') i++;
                if (i < n) {
                    i++; // consume closing quote
                    tokens.add(new Token(TokenType.VALUE, input.substring(start, i), ValueKind.STRING));
                } else {
                    tokens.add(new Token(TokenType.UNKNOWN, input.substring(start), ValueKind.NONE));
                }
            } else if (c == '\'') {
                // Char literal: 'a'
                if (i + 2 < n && input.charAt(i + 2) == '\'') {
                    tokens.add(new Token(TokenType.VALUE, input.substring(i, i + 3), ValueKind.CHAR));
                    i += 3;
                } else {
                    int start = i;
                    i++;
                    while (i < n && !isWhitespace(input.charAt(i)) && input.charAt(i) != ';') i++;
                    tokens.add(new Token(TokenType.UNKNOWN, input.substring(start, i), ValueKind.NONE));
                }
            } else if (isDigit(c) || (c == '-' && i + 1 < n && isDigit(input.charAt(i + 1)))) {
                // Number literal: integer or decimal
                int start = i;
                i++;
                int dots = 0;
                while (i < n && (isDigit(input.charAt(i)) || input.charAt(i) == '.')) {
                    if (input.charAt(i) == '.') dots++;
                    i++;
                }
                // Something like 5abc is a malformed word, not a number
                if ((i < n && isLetter(input.charAt(i))) || dots > 1) {
                    while (i < n && !isWhitespace(input.charAt(i))
                            && input.charAt(i) != ';' && input.charAt(i) != '=') i++;
                    tokens.add(new Token(TokenType.UNKNOWN, input.substring(start, i), ValueKind.NONE));
                } else {
                    String text = input.substring(start, i);
                    ValueKind kind = (dots == 0) ? ValueKind.INTEGER : ValueKind.DECIMAL;
                    tokens.add(new Token(TokenType.VALUE, text, kind));
                }
            } else if (isLetter(c)) {
                // Word: keyword, boolean literal, or identifier
                int start = i;
                while (i < n && (isLetter(input.charAt(i)) || isDigit(input.charAt(i)))) i++;
                String word = input.substring(start, i);

                if (isDataTypeKeyword(word)) {
                    tokens.add(new Token(TokenType.DATA_TYPE, word, ValueKind.NONE));
                } else if (word.equals("true") || word.equals("false")) {
                    tokens.add(new Token(TokenType.VALUE, word, ValueKind.BOOLEAN));
                } else {
                    tokens.add(new Token(TokenType.ID, word, ValueKind.NONE));
                }
            } else {
                // Any other character is not recognised
                tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(c), ValueKind.NONE));
                i++;
            }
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
        Token value = tokens.get(3);
        ValueKind kind = value.kind;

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
