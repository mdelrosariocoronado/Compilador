
package ast;

public class UnaryOP extends Node {
    private Node child;

    public UnaryOP(String op, Node child) {
        super(op);
        this.child = child;
    }

    public Node getChild() { return child; }

    @Override
    public void print(String indent) {
        System.out.println(indent + "Operacion Unaria (" + getLexeme() + ")" + (getType() != null ? " [" + getType() + "]" : ""));
        if (child != null) child.print(indent + "  └─ Hijo: ");
    }
}