// actua como consumidor de tokens de prueba (todavia sin implementar Yacc)

import java.util.ArrayList;
import java.util.List;

import lexer.Lexer;
<<<<<<< HEAD
import model.*;
//import tables.symbolTable;
=======

import model.Token;
>>>>>>> 6e4ecaa6d8e63d37f7d3c112a6e61796988a9a60

public class Main {

    public static void main(String[] args){
        

        if (args.length == 0) {
                System.out.println("Error: No se proporcionó el archivo de entrada.");
                System.out.println("Forma de uso: java Main <ruta/al/archivo.txt>");
                return; // Cortamos la ejecución aquí
        }

        String pathFile = args[0];
<<<<<<< HEAD
        //List<Token> tokensReconocidos = new ArrayList<>();

        try {
            Lexer myLexer = new Lexer(pathFile);
            for (int i=0; i<1000;i++){
                Token tokenObtenido = myLexer.getNextToken();
                //tokensReconocidos.add(tokenObtenido);
                System.out.println("Token obtenido del lexer: " + tokenObtenido);
            }
        } catch (Exception e) {
                System.out.println("Ocurrió un error al cargar el lexer: " + e.getMessage());
        }
        //System.out.println(tokensReconocidos);
=======
        List<Token> tokensReconocidos = new ArrayList<>();

        try {
            Lexer myLexer = new Lexer(pathFile);
            Token tokenObtenido = myLexer.getNextToken();
            tokensReconocidos.add(tokenObtenido);
            System.out.println("Token obtenido del lexer: " + tokenObtenido);

            // recorre hasta que termine el archivo para imprimir las salidas obligatorias hasta q termine
        } catch (Exception e) {
                System.out.println("Ocurrió un error al cargar el lexer: " + e.getMessage());
        }


        System.out.println(tokensReconocidos);
>>>>>>> 6e4ecaa6d8e63d37f7d3c112a6e61796988a9a60
    }
}
