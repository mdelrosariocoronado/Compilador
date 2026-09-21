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
                System.out.println("Error: No se proporciono el archivo de entrada.");
                System.out.println("Forma de uso: java Main <ruta/al/archivo.txt>");
                return; //cortar ejecucion
        }
        String pathFile = args[0];

        System.out.println("________________________________________________");
        System.out.println(" COMPILACION (TP1 - LEXICO / TP2 - SINTACTICO");
        System.out.println("________________________________________________");

        //lectura de tokens del parser e impresion de errores lexicos
        try {
            Lexer myLexer = new Lexer(pathFile, TS); 
            Parser parser = new Parser(myLexer);

            int resultSintacticAnalyse= parser.yyparse();
            
            myLexer.closeTokensFile();
            parser.saveSyntaxErrors("salidas/syntaxErrors.txt");
            

            System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
            System.out.println("\n> RESULTADOS ");
            System.out.println("________________________________________________");
        
            //manejo de errores lexicos
            if(myLexer.haveErrors()){
                System.out.println("\n> ERRORES LEXICOS DETECTADOS ("+myLexer.getErrors().size() +") \n");
                try (PrintWriter writerErrors = new PrintWriter(new FileWriter("salidas/lexErrors.txt")))  {
                    for(LexError error: myLexer.getErrors())  {
                        System.err.println(error); //muestra por consola (el err hace que se muestre en rojo)
                        writerErrors.println(error);
                    }
                } catch (Exception e) {
                    System.err.println("Error al escribir errores_lexicos.txt: " + e.getMessage());
                }
            } else {
                System.out.println("\n[OK] No se detectaron errores lexicos.");
            }  

            // muestra de errores sintacticos
    
            if (resultSintacticAnalyse==0 && !parser.hasErrors()){
                System.out.println("\n[EXITO] La compilacion finalizo sin errores sintacticos.");
            } else {
                System.out.println("\n> ERRORES SINTACTICOS DETECTADOS ("+parser.getSyntaxErrors().size()  +") \n");
                for (String err : parser.getSyntaxErrors()) {
                    System.err.println(err);
        }
            }    
            
            

        } catch (Exception e) 
        {
                System.err.println("Error al escribir tokensRead: " + e.getMessage());
        }

        // REPORTE DE TABLA DE SÍMBOLOS
        System.out.println("\n________________________________________________");
        System.out.println("  REPORTE FINAL: TABLA DE SÍMBOLOS");
        System.out.println("\n________________________________________________");
        SymbolTable.printTableContents();


    }

}
