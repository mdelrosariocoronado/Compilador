package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS1 implements SemanticAction{
    // Limpia el buffer de lexemas y agrega el primer caracter recibido
    
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.clearLexeme();
        lexer.addCharToLexeme(c);
        return null;
    }
    
}