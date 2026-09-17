package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS_CHECK_US implements SemanticAction {
    // Verifica el rango especificado (0 < NUM < 255) para las constantes tipo USHORTINT

    private static final SemanticAction AS_ADD_LEX = new AS_ADD_LEX();
    private static final SemanticAction AS_TS_US = new AS_TS_US();

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        //Dependiendo del camino en que se llama (si viene de un error(err3) que corrigio el lexema, revalida, da de alta en ts ...)
        if (lexer.getLexeme().endsWith("$u")){                // sino,  es un lexema que esta construyendo agrega la s leida y proccede con el chequeo
            AS_ADD_LEX.doSemanticActions(c, lexer);
        }

        String lexeme = lexer.getLexeme();

        try {
            String number_lexeme = lexeme.replace("$us", ""); // Aisla la parte numérico removiendo el sufijo $us
            long value = Long.parseLong(number_lexeme); // Tomo la cadena de texto y la parseo a un num entero
            
            long upper_limit = (long) Math.pow(2, 8) - 1; // 255
            
            if (value >= 0 && value <= upper_limit) {
                return AS_TS_US.doSemanticActions(c, lexer);
            } else {
                lexer.registerError( value + " es una constante entera fuera del rango permitido. El limite es de o a " + upper_limit, lexeme);
                return null;
            }
        } catch (NumberFormatException e) {
            lexer.registerError("Formato de constante entera inválido", lexeme);
        }

        return null;
    }
}