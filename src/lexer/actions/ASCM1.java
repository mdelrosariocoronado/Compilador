package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;

public class ASCM1 implements SemanticAction {

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.unread(c);
        String description = "Símbolo '{' aislado (se esperaba '{{' para iniciar comentario multilínea)";
        lexer.registerError(description, String.valueOf(c));
        lexer.clearLexeme();
        return null;
    }
}