package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.SymbolTable;

public class AS_TS_CHAIN implements SemanticAction {
    // Alta de CHAIN en la Tabla de Símbolos (TS)

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        return SymbolTable.saveInTS(lexer, "CHAIN", 279);
    }
}