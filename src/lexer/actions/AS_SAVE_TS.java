package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.SymbolTable;


public class AS_SAVE_TS implements SemanticAction {
    // Alta de identificador en la Tabla de Símbolos (TS)

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        return SymbolTable.saveInTS(lexer, "ID", 277); // 277 ID Token por defecto para Identificadores
    }
}