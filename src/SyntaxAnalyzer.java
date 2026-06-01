import java.util.ArrayList;
import java.util.Objects;
import java.util.Stack;

class SyntaxAnalyzer {
    private final ArrayList<Token> tokenList;
    public LexicalAnalyzer la;
    private final Stack<String> parseTree = new Stack<>();
    public String error;
    
    private final String[] productionRules = {"E -> E + T", "E -> T", "T -> T * F", "T -> F", "F -> ( E )", "F -> id"};
    private final String[][] slrTable = {
            {"s5", "", "", "s4", "", "", "1", "2", "3"},
            {"", "s6", "", "", "", "accept", "", "", ""},
            {"", "r2", "s7", "", "r2", "r2", "", "", ""},
            {"", "r4", "r4", "", "r4", "r4", "", "", ""},
            {"s5", "", "", "s4", "", "", "8", "2", "3"},
            {"", "r6", "r6", "", "r6", "r6", "", "", ""},
            {"s5", "", "", "s4", "", "", "", "9", "3"},
            {"s5", "", "", "s4", "", "", "", "", "10"},
            {"", "s6", "", "", "s11", "", "", "", ""},
            {"", "r1", "s7", "", "r1", "r1", "", "", ""},
            {"", "r3", "r3", "", "r3", "r3", "", "", ""},
            {"", "r5", "r5", "", "r5", "r5", "", "", ""}
    };
    public Token EOF_TOKEN = new Token("-", "$", "EOF", "$", "-", Integer.MAX_VALUE);

    public SyntaxAnalyzer(String sourceCode) {
        la = new LexicalAnalyzer(sourceCode);
        tokenList = la.tokens;
    }

    public boolean recognizeSyntax() {
        if (!la.errorsList.isEmpty()) {
            String invalid = la.errorsList.get(0).lexeme;
            String type = la.errorsList.get(0).errorType;
            if (Objects.equals(type, "Invalid Identifier")) {
                error = "Error found at line " + la.errorsList.get(0).lineNumber + "\nError Occurred due to invalid identifier found: " + invalid + "\nCannot parse expression.";
            } else if (Objects.equals(type, "Multiline Comment")) {
                error = "Error found at line " + la.errorsList.get(0).lineNumber + "\nError Occurred due to unclosed multiline comment found.\nCannot parse expression.";
            } else {
                error = "Error found at line " + la.errorsList.get(0).lineNumber + "\nError Occurred due to invalid lexeme found: " + invalid + "\nCannot parse expression.";
            }
            return false;
        }

        // Break the code into individual statements based on ';'
        ArrayList<Token> currentStatement = new ArrayList<>();
        for (Token t : tokenList) {
            currentStatement.add(t);
            if (Objects.equals(t.lexeme, ";")) {
                if (!parseStatement(currentStatement)) {
                    return false; 
                }
                currentStatement.clear();
            }
        }
        
        if (!currentStatement.isEmpty()) {
            error = "Syntax Error: Missing semicolon ';' at the end of statement.";
            return false;
        }

        return true;
    }

    private boolean parseStatement(ArrayList<Token> stmtTokens) {
        // 1. Check for Variable Declaration: TYPE ID ;
        if (stmtTokens.size() == 3) {
            String t1 = stmtTokens.get(0).tokenName;
            String t2 = stmtTokens.get(1).tokenName;
            if ((Objects.equals(t1, "INT") || Objects.equals(t1, "CHAR") || Objects.equals(t1, "STRING")) 
                && Objects.equals(t2, "ID")) {
                return true; // Valid Declaration passed!
            }
        }

        // 2. Check for Assignment: ID = Expression ;
        if (stmtTokens.size() >= 4 && Objects.equals(stmtTokens.get(0).tokenName, "ID") && Objects.equals(stmtTokens.get(1).lexeme, "=")) {
            // Extract the right hand side and send it to existing SLR parser
            ArrayList<Token> exprTokens = new ArrayList<>(stmtTokens.subList(2, stmtTokens.size() - 1));
            return parseExpressionWithSLR(exprTokens);
        }

        // 3. Standalone Expression: Expression ;
        if (stmtTokens.size() >= 2) {
            ArrayList<Token> exprTokens = new ArrayList<>(stmtTokens.subList(0, stmtTokens.size() - 1));
            return parseExpressionWithSLR(exprTokens);
        }

        error = "Syntax Error found at line " + stmtTokens.get(0).lineNumber + "\nInvalid statement format.";
        return false;
    }

    private boolean parseExpressionWithSLR(ArrayList<Token> exprTokens) {
        parseTree.clear();
        parseTree.push("0");
        exprTokens.add(EOF_TOKEN);
        int index = 0;
        String str = exprTokens.get(index).lexeme;

        while (true) {
            String s = check(parseTree.peek(), str, exprTokens);
            if (Objects.equals(s, "NULL") || (Objects.equals(s, ""))) {
                if (Objects.equals(str, "$") && index > 0) {
                    str = exprTokens.get(index - 1).lexeme;
                }
                error = "Error found near: " + str + "\nProvided expression is not part of the grammar. Cannot parse expression.";
                return false;
            }

            String findResultOp = String.valueOf(s.charAt(0));
            String findResultID = s.substring(1);

            if (findResultOp.equals("s")) {
                shift(findResultID, String.valueOf(exprTokens.get(index).lexeme));
                index++;
                if (index < exprTokens.size()) {
                    str = exprTokens.get(index).lexeme;
                }
            } else if (findResultOp.equals("r")) {
                reduce(findResultID, exprTokens);
            } else if (findResultOp.equals("a")) {
                return true;
            }
        }
    }

    private void shift(String TextID, String ShiftText) {
        int ID = Integer.parseInt(TextID);
        parseTree.push(ShiftText);
        parseTree.push(String.valueOf(ID));
    }

    private void reduce(String TextID, ArrayList<Token> exprTokens) {
        int ID = Integer.parseInt(TextID);
        for (int j = 0; j < (getBodyLength(productionRules[ID - 1])) * 2; j++) {
            parseTree.pop();
        }
        parseTree.push(getHead(productionRules[ID - 1]));
        String num = check(stackSecondTop(), parseTree.peek(), exprTokens);
        parseTree.push(num);
    }

    private String getHead(String rule) {
        return rule.split(" -> ")[0];
    }

    private int getBodyLength(String prod) {
        String[] parts = prod.split(" -> ");
        if (parts.length < 2) return 0;
        return parts[1].split(" ").length;
    }

    private String stackSecondTop() {
        String temp = parseTree.pop();
        String secondTop = parseTree.peek();
        parseTree.push(temp);
        return secondTop;
    }

    private boolean isIdentifier(String s, ArrayList<Token> exprTokens) {
        for (Token token : exprTokens) {
            // Also mapping IV (Integer Values) to ID so SLR doesn't crash on numbers like b + 5
            if (Objects.equals(token.lexeme, s) && (Objects.equals(token.tokenName, "ID") || Objects.equals(token.tokenName, "IV"))) {
                return true;
            }
        }
        return false;
    }

    private String check(String Top, String secondTop, ArrayList<Token> exprTokens) {
        if (isIdentifier(secondTop, exprTokens)) {
            secondTop = "ID"; 
        }
        
        int col;
        int ID = Integer.parseInt(Top);
        switch (secondTop) {
            case "ID": col = 0; break;
            case "+":  col = 1; break;
            case "*":  col = 2; break;
            case "(":  col = 3; break;
            case ")":  col = 4; break;
            case "$":  col = 5; break;
            case "E":  col = 6; break;
            case "T":  col = 7; break;
            case "F":  col = 8; break;
            default:   return "NULL";
        }
        return slrTable[ID][col];
    }
}