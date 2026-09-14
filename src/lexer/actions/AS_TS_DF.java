package lexer.actions;

import lexer.Lexer;
import model.Token;
import tables.SymbolTable;

public class AS_TS_DF implements SemanticAction {
    // Alta de DOUBLEF en la Tabla de Símbolos (TS)

    @Override
    public Token doSemanticActions(char c, Lexer lexer) {
        return SymbolTable.saveInTS(lexer, "DOUBLEF", 278);
    }
}