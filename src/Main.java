// actua como consumidor de tokens de prueba (todavia sin implementar Yacc)

import java.util.ArrayList;
import java.util.List;

import lexer.Lexer;
import model.*;
import tables.SymbolTable;

public class Main {

    public static void main(String[] args){
        

        if (args.length == 0) {
                System.out.println("Error: No se proporcionó el archivo de entrada.");
                System.out.println("Forma de uso: java Main <ruta/al/archivo.txt>");
                return; // Cortamos la ejecución aquí
        }

        String pathFile = args[0];
        List<Token> tokensReconocidos = new ArrayList<>();
        SymbolTable tablaSimbolos = new SymbolTable();

        try {
            Lexer myLexer = new Lexer(pathFile, tablaSimbolos);
                Token tokenObtenido ;
                while ((tokenObtenido = myLexer.getNextToken()) != null){
                    tokensReconocidos.add(tokenObtenido);
                    System.out.println("Token obtenido del lexer:" + tokenObtenido.toString());
                }
        } catch (Exception e) {
                System.out.println("Ocurrió un error al cargar el lexer:" + e.getMessage());
        }
        

        System.out.println("\nTOKENS RECONOCIDOS:");
        for (Token t: tokensReconocidos){
            System.out.println(t.toString());
        }

        // Imprimir el estado final de la Tabla de Símbolos tras procesar el archivo
        System.out.println("\nTABLA DE SÍMBOLOS:");
        tables.SymbolTable.printTableContents();

    }
}
