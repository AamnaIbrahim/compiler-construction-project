import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class SemanticAnalyzer {
    private ArrayList<Token> tokens;
    public ArrayList<String> semanticErrors = new ArrayList<>();
    private HashMap<String, String> declaredVariables = new HashMap<>();

    public SemanticAnalyzer(ArrayList<Token> tokens) {
        this.tokens = tokens;
    }

    public boolean analyze() {
        boolean isValid = true;
        for (int i = 0; i < tokens.size(); i++) {
            Token current = tokens.get(i);

            // Check for variable declarations (e.g., int x)
            if (Objects.equals(current.tokenName, "INT") || Objects.equals(current.tokenName, "CHAR") || Objects.equals(current.tokenName, "STRING")) {
                if (i + 1 < tokens.size() && Objects.equals(tokens.get(i + 1).tokenName, "ID")) {
                    String varName = tokens.get(i + 1).lexeme;
                    if (declaredVariables.containsKey(varName)) {
                        semanticErrors.add("Line " + current.lineNumber + ": Variable '" + varName + "' is already declared.");
                        isValid = false;
                    } else {
                        declaredVariables.put(varName, current.tokenName);
                    }
                }
            }

            // Check for undeclared variable usage
            if (Objects.equals(current.tokenName, "ID")) {
                // If the previous token is not a type declaration, it's a usage
                if (i == 0 || (!Objects.equals(tokens.get(i - 1).tokenName, "INT") && 
                               !Objects.equals(tokens.get(i - 1).tokenName, "CHAR") && 
                               !Objects.equals(tokens.get(i - 1).tokenName, "STRING"))) {
                    
                    if (!declaredVariables.containsKey(current.lexeme)) {
                        semanticErrors.add("Line " + current.lineNumber + ": Undeclared variable '" + current.lexeme + "' used.");
                        isValid = false;
                    }
                }
            }
        }
        return isValid;
    }

    public String getErrors() {
        StringBuilder sb = new StringBuilder("Semantic Errors:\n");
        for (String err : semanticErrors) {
            sb.append(err).append("\n");
        }
        return sb.toString();
    }
}