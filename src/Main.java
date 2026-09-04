// actua como consumidor de tokens de prueba (todavia sin implementar Yacc)

import lexer.Lexer;
import tables.symbolTable;

public class Main {

public static void Main(String[] args){

    Lexer miLexer = new Lexer("test/casos_prueba.txt");
    int tokenObtenido = miLexer.getNextToken();
    System.out.println("Token obtenido del lexer: " + tokenObtenido);

    // recorre hasta que termine el archivo para imprimir las salidas obligatorias hasta q termine


}



}
