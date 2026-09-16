package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;

public class ASErr3 implements SemanticAction {

    private final SemanticAction as5; // Inyecta la AS5 que procesa enteros USHORTINT
    
    public ASErr3(SemanticAction as5) {
        this.as5 = as5;
    }

    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        lexer.unread(c);
        
        String originalLexeme = lexer.getLexeme();
        String missing;

        // Evalúa qué parte del sufijo se alcanzó a leer
        if (originalLexeme.endsWith("$u")) {
            missing = "s";
        } else if (originalLexeme.endsWith("$")) {
            missing = "us";
        } else {
            missing = "$us";
        }

        String fixedLexeme = originalLexeme + missing;

        // Registra Warning
        String description = "Sufijo de constante entera incompleto en '" + originalLexeme + "'. Se esperaba '" + missing + "'. Se auto-corrige a '" + fixedLexeme + "'.";

        lexer.registerWarning(description, originalLexeme);
        
        // Completa los caracteres faltantes en el buffer del lexer
        for (char ch : missing.toCharArray()) {
            lexer.addCharToLexeme(ch);
        }

        // Delega a AS5 para validar el valor numérico
        return as5.doSemanticActions(c, lexer);
    }
}