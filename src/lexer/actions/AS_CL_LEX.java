package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_CL_LEX implements SemanticAction {

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        // Limpiamos el buffer del Lexer para empezar un lexema en blanco.
        lexer.clearLexeme();
        return null; 
    }
}