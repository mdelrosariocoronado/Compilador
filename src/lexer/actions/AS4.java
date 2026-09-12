package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS4 implements SemanticAction {
    // Maneja operadores de un solo símbolo o caracteres individuales entregando su valor ASCII al sintáctico

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.clearLexeme();
        lexer.addCharToLexeme(c);
        String lexeme = lexer.getLexeme();

        int idASCIIvalue = (int) c;

        return new Token (idASCIIvalue, lexeme, lexer.getCurrentLine(), null);
    }
}    