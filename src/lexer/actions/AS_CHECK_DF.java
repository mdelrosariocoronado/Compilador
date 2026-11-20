package lexer.actions;

import java.math.BigDecimal;
import lexer.Lexer;
import model.Token;

public class AS_CHECK_DF implements SemanticAction {
    // Constantes de punto flotante de 64 bits

    // Rango estricto: (2.2250738585072014d-308, 1.7976931348623157d+308) U (-1.7976931348623157d+308, -2.2250738585072014d-308) U {0.0}
    private static final BigDecimal minPos = new BigDecimal("2.2250738585072014E-308");
    private static final BigDecimal maxPos = new BigDecimal("1.7976931348623157E+308");

    private static final BigDecimal minNeg = new BigDecimal("-1.7976931348623157E-308");
    private static final BigDecimal maxNeg = new BigDecimal("-2.2250738585072014E-308");

    private static final SemanticAction AS_TS_DF = new AS_TS_DF();
    private static final SemanticAction AS_UNREAD = new AS_UNREAD();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        AS_UNREAD.doSemanticActions(c, lexer);

        String lexeme = lexer.getLexeme();

        try {
            String lexemeJava = lexeme.replace('d', 'E').replace('D', 'E');
            BigDecimal x = new BigDecimal(lexemeJava);

            if (esValido(x)) {
                return AS_TS_DF.doSemanticActions(c, lexer);
            } else {
                lexer.registerError("Constante de punto flotante fuera del rango permitido", lexeme);
            }

        } catch (NumberFormatException e) {
            lexer.registerError("Formato de constante de punto flotante invalido", lexeme);
        }

        return null;
    }

    public static boolean esValido(BigDecimal x) {
        return (x.compareTo(BigDecimal.ZERO) == 0)
            || (x.compareTo(minPos) > 0 && x.compareTo(maxPos) < 0)
            || (x.compareTo(minNeg) > 0 && x.compareTo(maxNeg) < 0);
    }
}