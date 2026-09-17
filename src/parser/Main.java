package parser;
// actua como consumidor de tokens de prueba (todavia sin implementar Yacc)

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import lexer.Lexer;
import model.*;
import tables.SymbolTable;

public class Main {
    public static void main(String[] args){
        SymbolTable TS = new SymbolTable();

        // control de archivo enviado por parametro
        if (args.length == 0) {
                System.out.println("Error: No se proporcionó el archivo de entrada.");
                System.out.println("Forma de uso: java Main <ruta/al/archivo.txt>");
                return; //cortar ejecucion
        }
        String pathFile = args[0];


        try {
            //PRUEBA PARA VER LEXEMAS RECONOCIDOS
            Lexer lexer = new Lexer(pathFile, TS);
            Token token;

            System.out.println("_________ INICIO ANÁLISIS LÉXICO _________");

            // Bucle que lee hasta llegar a Fin de Archivo (EOF devuelve null)
            while ((token = lexer.getNextToken()) != null) {
                System.out.println(String.format(
                    "Línea %-3d | Token ID: %-4d | Lexema: '%s'",
                    token.getLine(),
                    token.getIdToken(),
                    token.getLexeme()
                ));
            }

            System.out.println("_________ FIN ANÁLISIS LÉXICO _________");

            // imprimir errores y warnings detectados 
            if (lexer.haveErrors()) {
                System.out.println("\n[ERRORES Y ADVERTENCIAS LÉXICAS]");
                lexer.getErrors().forEach(err -> System.out.println(err));
            }

            lexer.closeTokensFile();

        } catch (IOException e) {
            System.err.println("Error al leer el archivo de entrada: " + e.getMessage());
            e.printStackTrace();
        }




        System.out.println("________________________________________________");
        System.out.println(" COMPILACION (TP1 - LEXICO / TP2 - SINTACTICO");
        System.out.println("________________________________________________");

        //lectura de tokens del parser e impresion de errores lexicos
        try {
            Lexer myLexer = new Lexer(pathFile, TS); 
            Parser parser = new Parser(myLexer);

            int resultSintacticAnalyse= parser.yyparse();
            myLexer.closeTokensFile();

            System.out.println(" Resultado del analisis SINTACTICO - PARSER Y YACC");
            System.out.println("________________________________________________");
        
            if (resultSintacticAnalyse == 0 && !myLexer.haveErrors()){
                System.out.println("PARSER --- Compilación sintáctica sin errores");
            } else {
                System.err.println("[ATENCIÓN] La compilación finalizó con errores.");
            }

            //manejo de errores lexicos
            if(myLexer.haveErrors()){
                System.out.println("\n -----------ERRORES LEXICOS DETECTADOS ---------------");
                try (PrintWriter writerErrors = new PrintWriter(new FileWriter("salidas/lexErrors.txt")))  {
                    for(LexError error: myLexer.getErrors())  {
                        System.err.println(error); //muestra por consola (el err hace que se muestre en rojo)
                        writerErrors.println(error);
                    }
                } catch (Exception e) {
                    System.err.println("Error al escribir errores_lexicos.txt: " + e.getMessage());
                }
            } else {
                System.out.println("\n[OK] No se detectaron errores léxicos.");
            }            
        } catch (Exception e) {
                System.err.println("Error al escribir tokensRead: " + e.getMessage());
        }

        // REPORTE DE TABLA DE SÍMBOLOS
        System.out.println("\n________________________________________________");
        System.out.println("  REPORTE FINAL: TABLA DE SÍMBOLOS");
        System.out.println("\n________________________________________________");
        SymbolTable.printTableContents();


    }
}
