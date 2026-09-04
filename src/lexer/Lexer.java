//  Para desacoplar la logica interna de la interfaz que yacc espera
// En la especificacion de gramatica.y de yacc se hace un puente a Lexer.java
// (La especificacion es la de los %%)

package lexer;


public class Lexer{
    private String lexemaActual;

    public Lexer(String rutaArchivo){
        this.lexemaActual="";
        //como abrir el archivo ...
    }

    public int getNextToken(){
        //logica del automata


        return 0; //daria el id del token
    }

}
