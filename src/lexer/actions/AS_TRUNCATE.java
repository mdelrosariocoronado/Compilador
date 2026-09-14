package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_TRUNCATE implements SemanticAction {
    // Si tamaño > 22, trunca a 22 caracteres, lanza Warning.

    public Token doSemanticActions(char c, Lexer lexer) {
        String lexeme = lexer.getLexeme();
        String short_lexeme = lexeme.substring(0, 22);
        lexer.registerWarning("El identificador '" + lexeme + "' supera los 22 caracteres. Fue truncado.",short_lexeme);
        lexer.setLexeme(short_lexeme);
        return null;
    }
}
