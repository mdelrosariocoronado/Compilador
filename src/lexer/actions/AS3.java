package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS3 implements SemanticAction{
    // Devuelve el último caracter al estado 0, valida y trunca a 22 caracteres (emitiendo Warning), consulta la TPR,
    // valida minúsculas e invoca el alta en la TS (A.S. 7)
    
    private static final SemanticAction AS7 = new AS7();
    private static final SemanticAction AS8 = new AS8();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.unread(c);
        
        String lexeme = lexer.getLexeme();

        if (TPR.isPR(lexeme)){
            int idToken = TPR.getTokenID(lexeme);
            return new Token (idToken, lexeme, lexer.getCurrentLine(), null);
        }

        if (lexeme.length() > 22) {
            String lexeme1 = lexeme.substring(0, 22);
            lexer.reportWarning("El identificador '" + lexeme + "' supera los 22 caracteres. Fue truncado a: '" + lexeme1 + "'");
            lexer.setLexeme(lexeme1);
        }

        if (!idValid(lexeme)) {
            lexer.reportError("Identificador inválido '" + lexeme + "'. Los identificadores solo admiten letras minúsculas, dígitos y '_'.");
            return null;
        }

        // Si es minúscula válida -> AS7
        return AS7.doSemanticActions(c, lexer);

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