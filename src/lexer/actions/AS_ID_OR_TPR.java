package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.*;

public class AS_ID_OR_TPR implements SemanticAction{
    // Devuelve el último caracter al estado 0, valida y trunca a 22 caracteres (emitiendo Warning), consulta la TPR,
    // valida minúsculas e invoca el alta en la TS (A.S. 7)
    
    private static final SemanticAction AS_TS_ID = new AS_TS_ID();
    private static final SemanticAction AS_UNREAD = new AS_UNREAD();
    private static final SemanticAction AS_TRUNCATE = new AS_TRUNCATE();
    private static final SemanticAction AS_TPR_TOKEN = new AS_TPR_TOKEN();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {

        AS_UNREAD.doSemanticActions(c, lexer);
        
        // Si es palabra reservada -> devuelve token en AS_TPR_TOKEN
        if (TPR.isPR(lexer.getLexeme())) {
            lexer.setLexeme(lexer.getLexeme().toUpperCase());
            return AS_TPR_TOKEN.doSemanticActions(c, lexer);
        }
        
        if (!idValid(lexer.getLexeme())) {
            lexer.registerError("Identificador inválido. Los identificadores solo admiten letras minúsculas, dígitos y '_'.", lexer.getLexeme());
            return null;
        }

        if (lexer.getLexemeSize() > 22) {
            AS_TRUNCATE.doSemanticActions(c, lexer);
        }
        
        // Si es minúscula válida -> AS_TS_ID
        return AS_TS_ID.doSemanticActions(c, lexer);
    }

    private boolean idValid(String lexeme) {
        for (char c : lexeme.toCharArray()) {
            if (!Character.isLowerCase(c) && !Character.isDigit(c) && c != '_') {
                return false;
            }
        }
        return true;
    }

}