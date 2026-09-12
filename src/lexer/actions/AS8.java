package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;
import tables.TPR;

public class AS8 implements SemanticAction {
    // Consulta la Tabla de Palabras Reservadas (TPR). Si el lexema es una palabra reservada, retorna el Token de la TPR.

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        // camino -> viene de leer '<'' o '>' o '=' solo toma valido si les sigue el '=' o el otro camino es que sea solo '='
        if (c == '=') {
            lexer.addCharToLexeme(c);
        } else {
            lexer.unread(c);
        }

        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)) {  //lexema presentes en TPR <= , >= e ==
            int idToken = TPR.getTokenID(lexeme);
            return new Token (idToken, lexeme, lexer.getCurrentLine(), null);
        }

        //si no esta en TPR es solo el = y despues leyo otra cosa que corto el token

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