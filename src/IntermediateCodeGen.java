import java.util.ArrayList;
import java.util.Objects;
import java.util.Stack;

public class IntermediateCodeGen {
    private ArrayList<Token> tokens;
    public ArrayList<String> tacCode = new ArrayList<>();
    private int tempCounter = 1;

    public IntermediateCodeGen(ArrayList<Token> tokens) {
        this.tokens = tokens;
    }

    public void generate() {
        tacCode.add("    Three Address Code (TAC)    ");
        ArrayList<Token> expressionTokens = new ArrayList<>();
        
        for (Token t : tokens) {
            if (Objects.equals(t.tokenName, "ID") || Objects.equals(t.tokenName, "IV") || 
                Objects.equals(t.lexeme, "+") || Objects.equals(t.lexeme, "-") || 
                Objects.equals(t.lexeme, "*") || Objects.equals(t.lexeme, "/") ||
                Objects.equals(t.lexeme, "(") || Objects.equals(t.lexeme, ")")) {
                expressionTokens.add(t);
            } else if (Objects.equals(t.lexeme, ";") && !expressionTokens.isEmpty()) {
                processExpression(expressionTokens);
                expressionTokens.clear();
            }
        }
        if (!expressionTokens.isEmpty()) {
            processExpression(expressionTokens);
        }
    }

    private void processExpression(ArrayList<Token> expr) {
        // Shunting-yard algorithm to get Postfix
        Stack<Token> opStack = new Stack<>();
        ArrayList<Token> postfix = new ArrayList<>();

        for (Token t : expr) {
            if (Objects.equals(t.tokenName, "ID") || Objects.equals(t.tokenName, "IV")) {
                postfix.add(t);
            } else if (Objects.equals(t.lexeme, "(")) {
                opStack.push(t);
            } else if (Objects.equals(t.lexeme, ")")) {
                while (!opStack.isEmpty() && !Objects.equals(opStack.peek().lexeme, "(")) {
                    postfix.add(opStack.pop());
                }
                if (!opStack.isEmpty()) opStack.pop();
            } else { // Operator
                while (!opStack.isEmpty() && precedence(opStack.peek().lexeme) >= precedence(t.lexeme)) {
                    postfix.add(opStack.pop());
                }
                opStack.push(t);
            }
        }
        while (!opStack.isEmpty()) postfix.add(opStack.pop());

        // Evaluate Postfix to TAC
        Stack<String> valStack = new Stack<>();
        for (Token t : postfix) {
            if (Objects.equals(t.tokenName, "ID") || Objects.equals(t.tokenName, "IV")) {
                valStack.push(t.lexeme);
            } else {
                if (valStack.size() >= 2) {
                    String right = valStack.pop();
                    String left = valStack.pop();
                    String temp = "t" + tempCounter++;
                    tacCode.add(temp + " = " + left + " " + t.lexeme + " " + right);
                    valStack.push(temp);
                }
            }
        }
    }

    private int precedence(String op) {
        if (op.equals("*") || op.equals("/")) return 2;
        if (op.equals("+") || op.equals("-")) return 1;
        return 0;
    }

    public String getTAC() {
        StringBuilder sb = new StringBuilder();
        for (String line : tacCode) {
            sb.append(line).append("\n");
        }
        return sb.toString();
    }
}