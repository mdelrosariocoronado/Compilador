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
        
        //RO: adicion para corregir si incrementa la linea o no depende lo que lea en caracter, lo siguiente, sino se ahce bucle
        if (c == '\n') {
            lexer.increaseCurrentLine();
        } else if (c != '\r') {
            lexer.unread(c);
        }

        return null;
    }
}