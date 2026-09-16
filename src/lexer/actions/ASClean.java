package lexer.actions;

import lexer.Lexer;
import model.Token;

public class ASClean implements SemanticAction { 

    @Override 
    public Token doSemanticActions(char c, Lexer lexer) { 
        lexer.clearLexeme(); // Limpia el buffer
        return null;         // Indica al Lexer que continúe la lectura 
    } 
}