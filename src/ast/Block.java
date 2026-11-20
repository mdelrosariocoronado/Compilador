
package ast;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class Block extends Node {
    private List<Node> sentences;

    public Block() {
        super("CUERPO");
        this.sentences = new ArrayList<>();
    }

    public void addSentence(Node node) {
        if (node != null) {
            this.sentences.add(node);
        }
    }

    public List<Node> getSentences() {
        return sentences;
    }

    @Override
    public void print(PrintStream salida, String indent) {
       salida.println(indent + "Bloque: " + getLexeme());
        for (Node n : sentences) {
            n.print(salida, indent + "  |- ");
        }
    }
    @Override
    public void accept(AstVisitorPattern visitor) {
        visitor.visit(this);
    }

}