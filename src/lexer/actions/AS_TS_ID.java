package lexer.actions;

import lexer.Lexer;
import model.SymbolTableEntry;
import model.Token;
import tables.SymbolTable;

public class AS_TS_ID implements SemanticAction {

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        return SymbolTable.saveInTS(lexer, "ID", 277); // 277 ID Token por defecto para Identificadores
    }
}