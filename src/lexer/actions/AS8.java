package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;
import tables.TPR;

public class AS8 implements SemanticAction {
    // Consulta la Tabla de Palabras Reservadas (TPR). Si el lexema es una palabra reservada, retorna el Token de la TPR.

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        if (c == '=') {
            lexer.addCharToLexeme(c);
        } else {
            lexer.unread(c);
        }

        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)) {
            int idToken = TPR.getTokenID(lexeme);
            return new Token (idToken, lexeme, lexer.getCurrentLine(), null);
        }

        if (lexeme.length() == 1) {
            char op = lexeme.charAt(0);

            if (op == '<' || op == '>' || op == '=') {
                return new Token((int) op, lexeme, lexer.getCurrentLine(), null); // Retorna el código ASCII
            }
        }
        
        // si no es los otros casos registra el error en su objeto de LexError 

        lexer.registerError("Operador o símbolo no reconocido o incompleto", lexeme);
        

        return null;
    }    
    
}