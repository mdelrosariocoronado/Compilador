package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;

public class ASErr5 implements SemanticAction {

    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        String lexeme = lexer.getLexeme();
        String description = "Cadena de texto no cerrada antes del salto de línea cerca de '" + lexeme + "'";
        lexer.registerError(description, lexeme);
        lexer.clearLexeme();
        lexer.unread(c);
        return null;
    }
}