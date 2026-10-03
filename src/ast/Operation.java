package ast;

public class Operation extends Node {
    // operador binario ( + , - , * , / , := , = )

    private Node left;
    private Node right;

    public Operation(String op, Node left, Node right) {
        super(op);
        this.left = left;
        this.right = right;
    }

    public Node getLeft() { 
        return left; 
    }
    public Node getRight() {
         return right; 
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "OpBinaria (" + getLexeme() + ")" + (getType() != null ? " [" + getType() + "]" : ""));
        if (left != null) left.print(indent + "  ├─ Izquierda: ");
        if (right != null) right.print(indent + "  └─ Derecha: ");
    }
}