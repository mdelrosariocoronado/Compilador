package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_PLUS_LINE implements SemanticAction {
    // Incrementa el contador de líneas

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        if (c == '\n') { // Chequea que el caracter es un salto de línea
            lexer.increaseCurrentLine();
        }
        return null; // Indica al lexer que continúe la lectura
    }
}