package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS1 implements SemanticAction{
    // Concatena los caracteres leídos en el buffer
    
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        //lexer.clearLexeme();
        lexer.addCharToLexeme(c);
        return null;
    }
    
}