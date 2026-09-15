package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_CHECK_DF implements SemanticAction {
    // Constantes de punto flotante de 64 bits

    // Defino los rangos
    private static final double minPos = 2.2250738585072014e-308;
    private static final double maxPos = 1.7976931348623157e+308;

    private static final double minNeg = -1.7976931348623157e+308;
    private static final double maxNeg = -2.2250738585072014e-308;

    private static final SemanticAction AS_TS_DF = new AS_TS_DF();
    private static final SemanticAction AS_UNREAD = new AS_UNREAD();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        AS_UNREAD.doSemanticActions(c, lexer);

        String lexeme = lexer.getLexeme();

        try {
            String lexemeJava = lexeme.replace ('d', 'E').replace('D', 'E');
            double x = Double.parseDouble(lexemeJava);

            if (esValido(x)) {
                return AS_TS_DF.doSemanticActions(c, lexer);
            } else {
                lexer.registerError("Constante de punto flotante fuera del rango permitido", lexeme);

            }

        } catch (NumberFormatException e) {
            lexer.registerError("Formato de constante de punto flotante inválido", lexeme);
        }

        return null;
    }

    private boolean esValido(double x) {
        return (x == 0.0) || (x >= minPos && x <= maxPos) || (x >= minNeg && x <= maxNeg);
    }
}