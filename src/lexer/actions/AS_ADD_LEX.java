package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_ADD_LEX implements SemanticAction{
    // Concatena los caracteres leídos en el buffer
    
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.addCharToLexeme(c);
        return null;
    }
    
}