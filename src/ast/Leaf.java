package ast;

import java.io.PrintStream;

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
    public void print(PrintStream salida, String indent) {
        salida.println(indent + "Hoja: " + getLexeme() + (getType() != null ? " [" + getType() + "]" : ""));
    }
}