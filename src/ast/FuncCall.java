package ast;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import model.SymbolTableEntry;

public class FuncCall extends Node {
    private SymbolTableEntry funcEntry;
    private List<Node> arguments;
    private List<Integer> evaluationOrder; // tema 20:  orden de parametros [1, 3, 2]

    public FuncCall(SymbolTableEntry funcEntry, List<Node> arguments, List<Integer> evaluationOrder) {
        super(funcEntry != null ? funcEntry.getLexeme() : "CALL");
        this.funcEntry = funcEntry;
        this.arguments = (arguments != null) ? arguments : new ArrayList<>();
        this.evaluationOrder = (evaluationOrder != null) ? evaluationOrder : new ArrayList<>();
    }

    public SymbolTableEntry getFuncEntry() { return funcEntry; }
    public List<Node> getArguments() { return arguments; }
    public List<Integer> getEvaluationOrder() { return evaluationOrder; }

    @Override
    public void print(PrintStream salida,String indent) {
        String orderStr = evaluationOrder.isEmpty() ? "" : " " + evaluationOrder.toString();
        String tipo = (getType() != null) ? " [" + getType() + "]" : "";
        salida.println(indent + "LlamadaFuncion: " + getLexeme() + orderStr + tipo);
        
        for (int i = 0; i < arguments.size(); i++) {
            Node arg = arguments.get(i);
            if (arg != null) {
                arg.print(salida, indent + "  |- Param[" + (i + 1) + "]: ");
            }
        }
    }

    @Override
    public void accept(AstVisitorPattern visitor) {
        visitor.visit(this);
    }

}