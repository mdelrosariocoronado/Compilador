package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS3 implements SemanticAction{
    // Devuelve el último caracter al estado 0, valida y trunca a 22 caracteres (emitiendo Warning), consulta la TPR,
    // valida minúsculas e invoca el alta en la TS
    
    private final SemanticAction AS_TS_ID = new AS_TS_ID();
    private static final SemanticAction ASTPR = new ASTPR();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.unread(c);
        
        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)){
            return ASTPR.doSemanticActions(c, lexer);
        }

        if (lexeme.length() > 22) {
            String lexeme1 = lexeme.substring(0, 22);
            lexer.registerWarning("El identificador '" + lexeme + "' supera los 22 caracteres. Fue truncado a: '" + lexeme1 + "'", lexeme);
            lexer.setLexeme(lexeme1);
        }

        if (!idValid(lexeme)) {
            lexer.registerError("Identificador inválido '" + lexeme + "'. Los identificadores solo admiten letras minúsculas, dígitos y '_'.", lexeme);
            return null;
        }

        // Si es minúscula válida -> TS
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