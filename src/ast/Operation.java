package ast;

import java.io.PrintStream;

public class Operation extends Node {
    // operador binario ( + , - , * , / , := , = )

    private Node left;
    private Node right;

    public Operation(String op, Node left, Node right) {
        super(op);
        this.left = left;
        this.right = right;
    }

    public Operation(String op,String type, Node left, Node right) {
        super(op,type);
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
    public void print(PrintStream salida, String indent) {
        String tipo = (getType() != null) ? " [" + getType() + "]" : "";
        salida.println(indent + "Nodo Operacion (" + getLexeme() + ")" + tipo);
        if (left != null) left.print(salida, indent + "  |- Hijo izquierdo: ");
        if (right != null) right.print(salida, indent + "  \\- Hijo derecho: ");
    }


    @Override
    public void accept(AstVisitorPattern visitor) {
        visitor.visit(this);
    }

}