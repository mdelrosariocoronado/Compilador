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
import tables.SymbolTable;
import lexer.actions.SemanticAction;

public class Lexer{
    private final List<LexError> lexErrors = new ArrayList<>();
    private PrintWriter tokenWriter;


    public ParserVal yylval;

    private final PushbackReader input;
    private final StringBuilder lexemeBuffer;

    private int currentState;
    private int currentLine;     
    private int lastTokenId = -1;

    private Token recognizedToken;

    //Constructor
    public Lexer(String filePath, SymbolTable TS) throws IOException {
        FileReader reader = new FileReader(filePath);


        this.input = new PushbackReader(reader, 5); // El segundo parámetro al constructor del PushbackReader representa el tamaño del búfer de retroceso (pushback buffer size).
        this.lexemeBuffer = new StringBuilder();
        
        this.currentLine = 1;
        this.currentState = 0;
        this.recognizedToken = null;

        this.tokenWriter = new PrintWriter(new FileWriter("salidas/tokens_leidos.txt"));

    }

    public int getLastTokenId() {
        return this.lastTokenId;
    }

    public Token getNextToken() throws IOException {
        this.recognizedToken = null;

        while(this.recognizedToken == null){
            this.resetState();
            this.clearLexeme();

            while (!TransitionMatrix.isFinalState(this.currentState) && !TransitionMatrix.isErrorState(this.currentState)) {
                
                int nextSymbol = this.input.read(); // Devuelve el caracter leido como un int

                // Control de fin del archivo (EOF): (pushbackreader devuelve -1 al final)
                if (nextSymbol == -1) {
                    if (this.currentState == 10) {
                        this.registerError("No se cerro la cadena de una linea", getLexeme());
                        return null;
                    }
                    if (this.currentState == 12 || this.currentState == 13) {
                        this.registerError("No se cerro el comentario multilinea", getLexeme());
                        return null;
                    }
                    if (this.lexemeBuffer.length() == 0 && this.currentState == 0) {
                        return null;    // Termino el archivo en estado inicial y no hay lexema pendiente
                    }
                    nextSymbol = 32;    // Reemplaza por " " para transicionar y procesar el lexema o estado pendiente
                }

                char nextChar = (char) nextSymbol; //casteo el numero ascii de nextSymbol a un char                
                int charColumn = CharacterClassifier.getCharColumn(nextChar);

                if (charColumn == CharacterClassifier.INVALID) { // no es reconocido por nuestro alfabeto
                    if (this.currentState == 10 || this.currentState == 12) {
                        // En cadenas (estado 10) y comentarios (estado 12) se admite cualquier caracter
                        charColumn = CharacterClassifier.COL_L;
                    } else {
                        this.registerError("Caracter invalido", getLexeme());
                        break; // Aborta el token actual y pasa al siguiente
                    }
                }

                // Ejecutar acción semántica
                SemanticAction action = SemanticActionMatrix.getAction(this.currentState, charColumn);
                if (action != null) {
                    Token token = action.doSemanticActions(nextChar, this);
                    if (token != null) {
                        this.recognizedToken = token; // Se reconoció un token válido
                        this.lastTokenId = token.getIdToken();
                    }
                }

                // Transición de estado
                this.currentState = TransitionMatrix.getNextState(this.currentState, charColumn);

                // Si la acción semántica entregó un token, salimos del bucle interno
                if (this.recognizedToken != null) {
                    break;
                }
            } 
        }
        
        return this.recognizedToken;
    }

    //Adaptacion para el uso de YACC 
    public int yylex(){
        try{
            Token t = getNextToken(); //solo entrega tokens validos

            if (t == null){
                this.yylval = new ParserVal();
                return 0;  // 0 o negativo indica Fin de Archivo (EOF) para Yacc
            }

            // Se comenta la impresion de tokens en consola (salida de TP1)
            // System.out.println(t);
            
            if (tokenWriter != null) {
                tokenWriter.println(t.toString()); //escribe en archivo
                tokenWriter.flush();
            }
            
            this.yylval = new ParserVal(t); //guarda el objeto token completo dentro 
            // this.yylval = new ParserVal(t.getPointerST()); // si quisieramos pasar solo direcc en ts

            return t.getIdToken();

        } catch (IOException e){
            System.out.println("Error de lectura en yylex: "+ e.getMessage());
            return 0;
        }
    }

    public ParserVal getYYLVal() {
        return this.yylval; // O adaptar según el atributo que guarde el valor en tu Lexer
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

    public int getLexemeSize() {
        return this.lexemeBuffer.toString().length();
    }
    
    public void setLexeme(String lexeme) {
        this.lexemeBuffer.setLength(0);
        this.lexemeBuffer.append(lexeme);
    }

    public void addCharToLexeme(char c) {
        this.lexemeBuffer.append(c);
    }

    
    // --- Métodos de Estado y Líneas ---
    
    public void resetState(){
        this.currentState = 0;
    }

    public void increaseCurrentLine(){
        this.currentLine++;
    }

    // --- Gestión de Pushback ---

    public void unread(char c) {
        try {
            this.input.unread(c);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    public void registerError(String msg, String lexeme){
        //agrega a la lista de errores y warnings
        lexErrors.add(new LexError(this.currentLine, msg, lexeme, false));

    }

    // registra warning 
    public void registerWarning(String msg, String lexeme) {
        lexErrors.add(new LexError(this.currentLine, msg, lexeme, true));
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

    public void saveLexErrors(String path) {
        if (this.lexErrors == null || !this.haveErrors()) return;

        try (PrintWriter writerErrors = new PrintWriter(new FileWriter(path)))  {
                    for(LexError error: this.getErrors())  {
                        System.err.println(error); 
                        writerErrors.println(error);
                    }
                    System.out.println("\n[INFO] Errores lexicos guardados en: " + path);
        } catch (Exception e) {
            System.err.println("Error al escribir errores_lexicos.txt: " + e.getMessage());
        }     
    }

}    