
package ast;

import java.io.PrintStream;

public class UnaryOP extends Node {
    private Node child;

    public UnaryOP(String op, Node child) {
        super(op);
        this.child = child;
    }

    public Node getChild() { return child; }

    @Override
    public void print(PrintStream salida, String indent) {
        salida.println(indent + "Operacion Unaria (" + getLexeme() + ")" + (getType() != null ? " [" + getType() + "]" : ""));
        if (child != null) child.print(salida, indent + "  └─ Hijo: ");
    }
}