package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_UNREAD implements SemanticAction{
    // Devuelve el último caracter al input (PushBackReader)

    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.unread(c);
        return null;
    }
}
