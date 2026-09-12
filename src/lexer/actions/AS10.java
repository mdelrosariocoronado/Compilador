package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.TPR;

public class AS10 implements SemanticAction {

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        // Obtener el ID de CADENA
        int idCadena = TPR.getTokenID("CADENA");
        return AS7.guardarEnTS(lexer, "CADENA", idCadena);
    }
}