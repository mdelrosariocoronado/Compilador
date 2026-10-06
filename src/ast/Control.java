package ast;

import java.io.PrintStream;

public class Control extends Node {
    // puede tener 3 hijos si es if-else
    private Node condition;
    private Node thenBlock;
    private Node elseBlock;

    // Constructor para IF / IF-ELSE  y REPEAT_WHILE
    public Control(String type, Node condition, Node thenBlock, Node elseBlock) {
        super(type);
        this.condition = condition;
        this.thenBlock = thenBlock;
        this.elseBlock = elseBlock;
    }

    @Override
    public void print(PrintStream salida, String indent) {
        salida.println(indent + "Control: " + getLexeme());
        if (condition != null) condition.print(salida,indent + "  ├─ Condicion: ");
        if (thenBlock != null) thenBlock.print(salida, indent + "  ├─ Cuerpo/Then: ");
        if (elseBlock != null) elseBlock.print(salida, indent + "  └─ Else: ");
    }
}