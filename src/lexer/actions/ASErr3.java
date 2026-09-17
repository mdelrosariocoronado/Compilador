package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;

public class ASErr3 implements SemanticAction {

    private final SemanticAction as5; // Inyecta la AS5(CHECK_US) que procesa enteros USHORTINT
    
    public ASErr3(SemanticAction as5) {
        this.as5 = as5;
    }

    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        lexer.unread(c); //SE VUELVE A LEER LO QUE HABIA DESPUES (lo que estaba mal escrito)
        
        String originalLexeme = lexer.getLexeme();
        StringBuilder fixedLexeme = new StringBuilder(originalLexeme);
        String missing;

        // Evalúa qué parte del sufijo se alcanzó a leer
        String lower = originalLexeme.toLowerCase();
        if (lower.endsWith("$u")) {
            fixedLexeme.append("s");
            missing = "s";
        } else if (lower.endsWith("$")) {
            fixedLexeme.append("us");
            missing = "us";
        } else {
            fixedLexeme.append("$us");
            missing = "$us";
        }

        // Registra Warning
        String description = "Sufijo de constante entera incompleto en '" + originalLexeme + "'. Se esperaba '" + missing + "'. Se auto-corrige a '" + fixedLexeme + "'.";

        lexer.registerWarning(description, originalLexeme);
        
        // Completa los caracteres faltantes en el buffer del lexer
        lexer.clearLexeme();
        for (char ch : fixedLexeme.toString().toCharArray()) {
            lexer.addCharToLexeme(ch);
        }

        // Delega a AS5 para validar el valor numérico
        return as5.doSemanticActions(c, lexer);
    }
}