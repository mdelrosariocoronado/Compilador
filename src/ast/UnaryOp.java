
package ast;

import java.io.PrintStream;

public class UnaryOp extends Node {
    private Node child;

    public UnaryOp(String op, Node child) {
        super(op);
        this.child = child;
    }

    public UnaryOp(String op, String type, Node child) {
        super(op,type);
        this.child = child;
    }

    public Node getChild() { return child; }

    @Override
    public void print(PrintStream salida, String indent) {
        salida.println(indent + "Operacion Unaria (" + getLexeme() + ")" + (getType() != null ? " [" + getType() + "]" : ""));
        if (child != null) child.print(salida, indent + "  \\- ");
    }

    @Override
    public void accept(AstVisitorPattern visitor) {
        visitor.visit(this);
    }

}