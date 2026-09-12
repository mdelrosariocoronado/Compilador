package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.SymbolTable;
import tables.SymbolTableEntry;

public class AS7 implements SemanticAction {
    // Alta / Búsqueda en la Tabla de Símbolos (TS)

    // Método por defecto si se invoca como SemanticAction directa (para identificadores)
    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        return guardarEnTS(lexer, "ID", 257); // ID Token por defecto para Identificadores
    }

    // Método centralizado para dar de alta en TS y retornar el Token
    public static Token guardarEnTS(Lexer lexer, String tokenType, int idToken) {
        String lexeme = lexer.getLexeme();

        SymbolTableEntry entry = SymbolTable.lookupOrInsert(lexeme, tokenType);

        Integer pointerST = entry.hashCode();

        return new Token(idToken, lexeme, lexer.getCurrentLine(), pointerST);
    }
}