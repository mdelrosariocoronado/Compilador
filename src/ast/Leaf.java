package ast;

import model.SymbolTableEntry;

public class Leaf extends Node {
    private SymbolTableEntry entry;

    public Leaf(SymbolTableEntry entry) {
        super(entry != null ? entry.getLexeme() : "null");
        this.entry = entry;
    }

    public SymbolTableEntry getEntry() {
        return entry;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "Hoja: " + getLexeme() + (getType() != null ? " [" + getType() + "]" : ""));
    }
}