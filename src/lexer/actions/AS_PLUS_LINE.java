package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_PLUS_LINE implements SemanticAction{
    // Incrementa el contador de líneas 
    
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.increaseCurrentLine();
        return null;
    }
}