package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS5 implements SemanticAction {
    // Verifica el rango especificado (0 < NUM < 255) para las constantes tipo USHORTINT

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        lexer.addCharToLexeme(c);
        String lexeme = lexer.getLexeme();

        try {
            String numStr = lexeme.replace("$us", ""); // Aisla la parte numérico removiendo el sufijo $us
            long valor = Long.parseLong(numStr); // Tomo la cadena de texto y la parseo a un num entero
            
            long limSup = (long) Math.pow(2, 8) - 1; // 255
            
            if (valor > 0 && valor < limSup) {
                int idToken = TPR.getTokenID("USHORTINT");
                return AS7.guardarEnTS(lexer, "CTE_USHORTINT", idToken);
            } else {
                lexer.registerError("Contante entera fuera del rango permitido con limite " + limSup, lexeme);
                return null;
            }
        } catch (NumberFormatException e) {
            lexer.registerError("Formato de constante entera inválido", lexeme);
        }

        return null;
    }
}