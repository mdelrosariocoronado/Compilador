package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS7 implements SemanticAction {
    // Consulta la Tabla de Palabras Reservadas (TPR). Si el lexema es una palabra reservada, retorna el Token de la TPR.

    private static final SemanticAction ASTPR = new ASTPR();
    private static final SemanticAction ASClean = new ASClean();
    
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        if (c == '=') {
            lexer.addCharToLexeme(c);
        } else {
            lexer.unread(c);
        }

        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)) {
            return ASTPR.doSemanticActions(c, lexer);
        }

        if (lexeme.length() == 1) {
            char op = lexeme.charAt(0);

            if (op == '<' || op == '>' || op == '=') {
                ASClean.doSemanticActions(c, lexer);
                return new AS4().doSemanticActions(c, lexer); // Retorna el código ASCII
            }
        }
        
        lexer.registerError("Operador o símbolo no reconocido o incompleto '" + lexeme + "'.", lexeme);
        return null;
    }    
    
}
    