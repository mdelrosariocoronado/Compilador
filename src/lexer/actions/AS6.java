package lexer.actions;

import javax.print.DocFlavor.STRING;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS6 implements SemanticAction {
    // Constantes de punto flotante de 64 bits

    // Defino los rangos
    private static final double minPos = 2.2250738585072014e-308;
    private static final double maxPos = 1.7976931348623157e+308;

    private static final double minNeg = -1.7976931348623157e+308;
    private static final double maxNeg = -2.2250738585072014e-308;

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.unread(c);

        String lexeme = lexer.getLexeme();

        try {
            String lexemeJava = lexeme.replace ('d', 'E').replace('D', 'E');
            double x = Double.parseDouble(lexemeJava);

            if (esValido(x)) {
                int idToken = TPR.getTokenID("DOUBLEF");
                return AS7.guardarEnTS(lexer, "CTE_DOUBLEF", idToken);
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