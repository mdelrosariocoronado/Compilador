package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class ASTPR implements SemanticAction {
    // Crear y devuelve Token de palabra reservada

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        int idToken = TPR.getTokenID(lexer.getLexeme());
        return new Token(idToken, lexer.getLexeme(), lexer.getCurrentLine(), null);
    }
}