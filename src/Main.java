// actua como consumidor de tokens de prueba (todavia sin implementar Yacc)

import lexer.Lexer;
//import tables.symbolTable;

public class Main {

    public static void main(String[] args){

        if (args.length == 0) {
                System.out.println("Error: No se proporcionó el archivo de entrada.");
                System.out.println("Forma de uso: java Main <ruta/al/archivo.txt>");
                return; // Cortamos la ejecución aquí
        }

        String pathFile = args[0];

        try {
            Lexer myLexer = new Lexer(pathFile);
            int tokenObtenido = myLexer.getNextToken();
            System.out.println("Token obtenido del lexer: " + tokenObtenido);

            // recorre hasta que termine el archivo para imprimir las salidas obligatorias hasta q termine
        } catch (Exception e) {
                System.out.println("Ocurrió un error al cargar el lexer: " + e.getMessage());
        }
    }
}
