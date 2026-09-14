package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS_OP_OR_ASSIG implements SemanticAction {
    // Consulta la Tabla de Palabras Reservadas (TPR). Si el lexema es una palabra reservada, retorna el Token de la TPR.

    private static final SemanticAction AS_ADD_LEX = new AS_ADD_LEX();
    private static final SemanticAction AS_UNREAD = new AS_UNREAD();
    private static final SemanticAction AS_TPR_TOKEN = new AS_TPR_TOKEN();
    private static final SemanticAction AS_OP_TOKEN = new AS_OP_TOKEN();
    private static final SemanticAction AS_CL_LEX = new AS_CL_LEX();


    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        // camino -> viene de leer '<'' o '>' o '=' solo toma valido si les sigue el '=' o el otro camino es que sea solo '='
        if (c == '=') {
            AS_ADD_LEX.doSemanticActions(c, lexer);
        } else {
            AS_UNREAD.doSemanticActions(c, lexer);
        }

        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)) {  //lexema presentes en TPR <= , >= e ==
            return AS_TPR_TOKEN.doSemanticActions(c, lexer);
        }

        //si no esta en TPR es solo el = y despues leyo otra cosa que corto el token

        if (lexeme.length() == 1) {
            c = lexeme.charAt(0);
            if (c == '<' || c == '>' || c == '=') { 
                AS_CL_LEX.doSemanticActions(c, lexer);
                return AS_OP_TOKEN.doSemanticActions(c,lexer); // Retorna el código ASCII
            }
        }
    
        // si no es los otros casos registra el error en su objeto de LexError 
        lexer.registerError("Operador o símbolo no reconocido o incompleto", lexeme);
        
        return null;
    }    
    
}