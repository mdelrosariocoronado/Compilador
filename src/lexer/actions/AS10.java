package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS10 implements SemanticAction {

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        // Obtener el ID de CHAIN
        int idToken = 279;
        return AS7.saveInTS(lexer, "CHAIN", idToken);
    }
}