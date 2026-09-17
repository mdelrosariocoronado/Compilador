package lexer.actions;

import lexer.Lexer;
import model.LexError;
import model.Token;

public class ASErr1 implements SemanticAction {
    // Se ejecuta al leer un símbolo que no pertenece al alfabeto del lenguaje
    // Agrega un error léxico con la descripción del símbolo no permitido
    
    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        String description = "Caracter o símbolo no permitido en el lenguaje: '" + c + "'";
        
        lexer.registerError(description, String.valueOf(c));
        lexer.clearLexeme();

        return null;
    }
}