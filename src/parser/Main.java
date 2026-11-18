    package parser;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Map;

import assembler.AsmFinal;
import assembler.AssemblerGenVisitor;
import assembler.STData;
import lexer.Lexer;
import model.*;
import tables.SymbolTable;

import ast.Node;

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
        boolean debugMode = false;
        if (args.length > 1) {
            if ("-d".equals(args[1]) || "--debug".equals(args[1]) || "yydebug".equals(args[1])) {
                debugMode = true;
            }
        }

        System.out.println("________________________________________________");
        System.out.println(" COMPILACION (TP1 - LEXICO / TP2 - SINTACTICO)");
        System.out.println("________________________________________________");

        // Impresion y guardado del archivo fuente con lineas numeradas (comenzando en 1)
        System.out.println("\n> CODIGO FUENTE NUMERADO (" + pathFile + ")");
        System.out.println("________________________________________________");
        numberedFileGenerator(pathFile, "salidas/fuente_numerado.txt");
        
        System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");


        //lectura de tokens del parser e impresion de errores lexicos
        try {
            Lexer myLexer = new Lexer(pathFile, TS); 
            Parser parser = new Parser(myLexer);
            if (debugMode) {
                parser.yydebug = true;
            }

            int resultSintacticAnalyse= parser.yyparse();
            
            

            System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
            System.out.println("\n> RESULTADOS ");
            System.out.println("________________________________________________");
        
            //manejo de archivos de errores 

            myLexer.closeTokensFile();


            if (myLexer.haveErrors()){
                System.out.println("\n> ERRORES LEXICOS DETECTADOS ("+ myLexer.getErrors().size() + ") \n");
                myLexer.saveLexErrors("salidas/errores_lexicos.txt");
            }else {
                System.out.println("\n[EXITO] No se detectaron errores lexicos.");

            }
            


    
            if (resultSintacticAnalyse==0 && !parser.hasSyntaxErrors()){
                System.out.println("\n[EXITO] La compilacion finalizo sin errores sintacticos.");
            } else {
                System.out.println("\n> ERRORES SINTACTICOS DETECTADOS ("+ parser.getSyntaxErrors().size()  + ") \n");
                for (String err : parser.getSyntaxErrors()) {
                    System.err.println(err);
                }
            }  
            // manejo de errores sintacticos
            parser.saveSyntaxErrors("salidas/errores_sintacticos.txt");

            if (!parser.hasSemanticErrors()) {
                System.out.println("\n[EXITO] La compilacion finalizo sin errores semanticos.");
            } else {
                System.out.println("\n> ERRORES SEMANTICOS DETECTADOS (" + parser.getSemanticErrors().size() + ") \n");
                for (String err : parser.getSemanticErrors()) {
                    System.err.println(err);
                }
            }

            System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
            // manejo de errores semanticos
            parser.saveSemanticErrors("salidas/errores_semanticos.txt");
                
            System.out.println("________________________________________________");
            System.out.println("  CÓDIGO INTERMEDIO: ARBOL SINTACTICO (AST)");
            System.out.println("________________________________________________\n");

            
            // TP 3 - NODOS

            Node rootAST = parser.getAST();

            if(rootAST != null && resultSintacticAnalyse == 0 && !parser.hasErrors()){
                
                rootAST.print(""); //imprimir en consola
                parser.printFunctionASTs(System.out); //subarboles independientes de cada funcion
                parser.saveAST("salidas/arbol_sintactico.txt"); //cargar al txt

                System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
                    
                System.out.println("\n________________________________________________");
                System.out.println("  GENERACION DE CODIGO ASSEMBLER (TP4) ");
                System.out.println("________________________________________________");

                System.out.println("[INFO] Generando código objeto en Assembler MASM32...");

                
                AsmFinal finalAsm = new AsmFinal();

                // encabezado estándar compatible con MASM32 y Wine:
                finalAsm.append(".386\n");
                finalAsm.append(".model flat, stdcall\n");
                finalAsm.append("option casemap : none\n\n");

                // inclusiones individuales sin masm32rt.inc
                finalAsm.append("include windows.inc\n"); 
                finalAsm.append("include kernel32.inc\n"); 
                finalAsm.append("include masm32.inc\n\n"); 
                finalAsm.append("includelib kernel32.lib\n"); 
                finalAsm.append("includelib masm32.lib\n"); 
                finalAsm.append("includelib msvcrt.lib\n\n");

                finalAsm.append("printf PROTO C : VARARG\n\n");

                // .DATA desde la TS y .CODE
                finalAsm.append(STData.generateData());
                finalAsm.append("\n");
                finalAsm.append(".CODE\n");

                // visitor y recorrer el AST 
                AssemblerGenVisitor visitor = new AssemblerGenVisitor(finalAsm);
                

                getFuncAst(parser, visitor, finalAsm);

                finalAsm.append("start:\n");
                rootAST.accept(visitor);

                // cierre sin errores
                finalAsm.append("\n    invoke ExitProcess, 0\n");

                //cierre con rutinas de error
                finalAsm.append("_error_overflow_float:\n");
                finalAsm.append("   invoke StdOut, addr @msg_overflow_float\n");
                finalAsm.append("   invoke ExitProcess, 1\n\n");

                finalAsm.append("_error_div_zero:\n");
                finalAsm.append("   invoke StdOut, addr @msg_div_zero\n");
                finalAsm.append("   invoke ExitProcess, 1\n\n");

                finalAsm.append("_error_overflow_int:\n");
                finalAsm.append("    invoke StdOut, addr @msg_overflow_int\n");
                finalAsm.append("    invoke ExitProcess, 1\n\n");

                finalAsm.append("_error_loss_info:\n");
                finalAsm.append("    invoke StdOut, addr @msg_loss_info\n");
                finalAsm.append("    invoke ExitProcess, 1\n\n");

               
                finalAsm.append("_error_tous_decimal:\n");
                finalAsm.append("    invoke StdOut, addr @msg_tous_decimal\n");
                finalAsm.append("    invoke ExitProcess, 1\n\n");

                
                finalAsm.append("_error_tous_negative:\n");
                finalAsm.append("    invoke StdOut, addr @msg_tous_negative\n");
                finalAsm.append("    invoke ExitProcess, 1\n\n");

                
                finalAsm.append("_error_tous_overflow:\n");
                finalAsm.append("    invoke StdOut, addr @msg_tous_overflow\n");
                finalAsm.append("    invoke ExitProcess, 1\n\n");

                //cierre assembler
                finalAsm.append("END start\n");
                
                System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
                
                finalAsm.saveAsmFile("salidas/programa.asm");
                System.out.println("   CODIGO ASSEMBLER GENERADO (.ASM)   ");
                System.out.println(finalAsm);


            } else {
                System.out.println("\n[WARNING] No se pudo generar el AST");
                //impime cada caso por el que fallo
                if(rootAST == null){
                    System.out.println(" > Arbol vacio");
                }else {
                    System.out.println(" > Errores en la compilacion");
                }
            }


        } catch (Exception e) 
        {
            System.err.println("\n[ERROR CRÍTICO] Ocurrió una excepción no controlada en el compilador:");
            e.printStackTrace(); 
        }
        
        System.out.println("\n/////////////////////////////////////////////////////////////////////////////////////////////////////// ");
        
        // REPORTE DE TABLA DE SÍMBOLOS
        System.out.println("\n________________________________________________");
        System.out.println("  REPORTE FINAL: TABLA DE SÍMBOLOS");
        System.out.println("\n________________________________________________");
        SymbolTable.printTableContents();


    }



    public static void numberedFileGenerator(String pathFile, String path) {

        
        try (BufferedReader br = new BufferedReader(new FileReader(pathFile));
             PrintWriter numberedWriter = new PrintWriter(new FileWriter(path))) {
            String line;
            int lineNumber = 1;

            while ((line = br.readLine()) != null) {
                String numberedLine = String.format("%4d | %s", lineNumber, line);
                System.out.println(numberedLine);
                numberedWriter.println(numberedLine);
                lineNumber++;
            }

        } catch (Exception e) {
            System.err.println("Error al generar archivo fuente numerado: " + e.getMessage());
        }
    }

    public static void getFuncAst (Parser parser, AssemblerGenVisitor visitor, AsmFinal finalAsm){

        for (Map.Entry<String, Node> entry : parser.getFunctionASTs().entrySet()) {
            String nombreFuncion = entry.getKey();   // son nombes de func "sumar_orden:main"
            Node cuerpoFuncion = entry.getValue();   // nodo que contiene las sent ejecutables de la función

            
            String etiquetaAsm = "_" + nombreFuncion.replace(":", "_");
            finalAsm.append(etiquetaAsm).append(":\n");

            
            if (cuerpoFuncion != null) {
                cuerpoFuncion.accept(visitor);
            }

            String nombreBase = nombreFuncion; 
            if (nombreFuncion.contains(":")) { 
                nombreBase = nombreFuncion.substring(0, nombreFuncion.indexOf(':')); 
            }

            SymbolTableEntry funcEntry = SymbolTable.getEntry(nombreFuncion);
            if (funcEntry == null) {
                funcEntry = SymbolTable.getEntry(nombreBase);
            }

            String returnType = "";
            if (funcEntry != null) { 
                if (funcEntry.getAttribute("tipo retorno") != null) {
                     returnType = funcEntry.getAttribute("tipo retorno").toString();
                } else if (funcEntry.getAttribute("tipo") != null) {
                    returnType = funcEntry.getAttribute("tipo").toString(); 
                } else if (funcEntry.getType() != null) { 
                    returnType = funcEntry.getType();   
                } 
            }

            boolean esDouble = returnType != null 
            && ( returnType.toUpperCase().contains("DOUBLE") 
            || returnType.toUpperCase().contains("DF") ); 
            if (esDouble) { 
                finalAsm.append(" FLDZ\n");
            } else { 
                finalAsm.append(" MOV AX, 0\n"); 
            } 
            
            finalAsm.append(" RET\n\n");

        }
    }
}

