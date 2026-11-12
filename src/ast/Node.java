package ast;

import java.io.PrintStream;

public abstract class Node {
    //clase base para todos los nodos del arbol sintactico

    private String lexeme;
    private String type; // en nivel semantico se completa
    

    public Node(String lexeme){
        this.lexeme = lexeme;
        this.type= null; //inicializa
    }

    public Node(String lexeme,String type){
        this.lexeme = lexeme;
        this.type= type;
    }

    public String getLexeme() {
        return lexeme;
    }

    public String getType() {
        return type;
    }

    public void setType(String tipoDato) {
        this.type = tipoDato;
    }

    // IMprimir recursivamente
    public abstract void print(PrintStream salida, String indent);


    public void print(String indent){
        print(System.out, indent);
    }


    

public abstract void accept(AstVisitorPattern visitor);


}