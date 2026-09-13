package lexer.actions;

import lexer.Lexer;
import model.Token;

public class AS5 implements SemanticAction {
    // Verifica el rango especificado (0 < NUM < 255) para las constantes tipo USHORTINT

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.addCharToLexeme(c);
        String lexeme = lexer.getLexeme();

        try {
            String number_lexeme = lexeme.replace("$us", ""); // Aisla la parte numérico removiendo el sufijo $us
            long value = Long.parseLong(number_lexeme); // Tomo la cadena de texto y la parseo a un num entero
            
            long upper_limit = (long) Math.pow(2, 8) - 1; // 255
            
            if (value >= 0 && value < upper_limit) {
                int idToken = 278;
                return AS7.saveInTS(lexer, "USHORTINT", idToken);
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