package lexer;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.PushbackReader;
import java.util.ArrayList;
import java.util.List;

import model.*;
import parser.ParserVal;

public class Lexer{
    private final List<LexError> lexErrors = new ArrayList<>();
    private PrintWriter tokenWriter;


    public ParserVal yylval;

    private final PushbackReader input;
    private final StringBuilder lexemeBuffer;

    private int currentState;
    private int currentLine;     

    private Token recognizedToken;

    //Constructor
    public Lexer(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        this.input = new PushbackReader(reader, 5); // El segundo parámetro al constructor del PushbackReader representa el tamaño del búfer de retroceso (pushback buffer size).
        this.lexemeBuffer = new StringBuilder();
        
        this.currentLine = 1;
        this.currentState = 0;
        this.recognizedToken = null;

        this.tokenWriter = new PrintWriter(new FileWriter("salidas/tokensRead.txt"));

    }

    public Token getNextToken() throws IOException {
        this.recognizedToken = null;

        while(this.recognizedToken == null){
            this.resetState();
            this.clearLexeme();

            while (!TransitionMatrix.isFinalState(this.currentState) && !TransitionMatrix.isErrorState(this.currentState)) {
                
                int nextSymbol = this.input.read(); // Devuelve el caracter leido como un int

                // Control final del archivo:(pushbackreader devuelve -1 al final)
                if (nextSymbol == -1) {
                    if (this.lexemeBuffer.length()==0) {
                        return null;    // Termino el archivo y no hay nada en el buffer de lexema
                    }
                    nextSymbol = 32;    // Remplaza el simbolo por " " para ir al estado final y procesar el lexema acumulado. 
                }

                char nextChar = (char) nextSymbol; //casteo el numero ascii de nextSymbol a un char
                
                // ACCION SEMANTICA
                if (nextChar == '\n') {
                    this.currentLine++;
                }

                int charRead = CharacterClassifier.getCharColumn(nextChar);

                if (charRead == CharacterClassifier.INVALID) { //no es reconocido por nuestro alfabeto
                    this.registerError(currentLine, getLexeme(), nextChar);
                    
                    this.resetState();
                    this.clearLexeme();
                
                    break; //corta y pasa al siguiente token
                }
                
                // ACCION SEMANTICA
                this.accumulateCharacter(nextChar);
                
                //semanticActionMatrix.doSemanticActions(this.currentState, charRead); //CODIFICAR
                this.currentState = TransitionMatrix.getNextState(this.currentState,charRead);  
            } 
            recognizedToken = new Token(1, getLexeme(), currentLine, null);
        }
        return this.recognizedToken;
    }

    //Adaptacion para el uso de YACC 
    public int yylex(){
        try{
            Token t = getNextToken(); //solo entrega tokens validos

            if (t == null){
                return 0;  // 0 o negativo indica Fin de Archivo (EOF) para Yacc
            }

            //imprimir y guardar

            System.out.println("[LEXER] Token enviado al Parser: " + t);
            
            if (tokenWriter != null) {
                tokenWriter.println(t.toString()); //escribe en archivo
                tokenWriter.flush();
            }
            
            this.yylval = new ParserVal(t); //guarda el objeto token completo dentro 

            return t.getIdToken();

        } catch (IOException e){
            System.out.println("Error de lectura en yylex: "+ e.getMessage());
            return 0;
        }
    }


    //getters y metodos

    public int getCurrentLine() {
        return currentLine;
    }

    public void clearLexeme() {
        this.lexemeBuffer.setLength(0);
    }

    public String getLexeme() {
        return this.lexemeBuffer.toString();
    }

    public void accumulateCharacter(char c) {
        this.lexemeBuffer.append(c);
    }

    //State methods

    public void resetState(){
        this.currentState = 0;
    }

    public void registerError(int lineError, String lexeme, char nextChar){
        String lexemeError = "Se leyo " + lexeme + " y seguido '"+ nextChar+"'";
        LexError error = new LexError(currentLine,"ERROR LEXICO", lexemeError);
        // devuelva el error
        this.lexErrors.add(error);
    }

    public List<LexError> getErrors(){
        return lexErrors;
    }

    public boolean haveErrors() {
        return !lexErrors.isEmpty();
    }

    //cerrar archivo de tokens al finalizar la compilación

    public void closeTokensFile() {
        if (tokenWriter != null) {
            tokenWriter.close();
        }
    }

}