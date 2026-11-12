package ast;


public interface AstVisitorPattern {
    //para el recorrido del ast en la generacion de codigo
    void visit(Leaf node);
    void visit(Operation node);
    void visit(UnaryOp node);
    void visit(Block node);
    void visit(FuncCall node);
}

